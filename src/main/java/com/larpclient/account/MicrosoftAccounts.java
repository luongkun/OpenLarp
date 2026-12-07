package com.larpclient.account;

import com.larpclient.ClientLog;
import com.larpclient.LarpClient;
import com.larpclient.ProxyChannelHandler;
import com.larpclient.ProxyRoute;
import com.larpclient.ProxyValidation;
import java.io.IOException;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import net.lenni0451.commons.httpclient.HttpClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.session.Session;
import net.minecraft.util.Util;
import net.raphimc.minecraftauth.MinecraftAuth;
import net.raphimc.minecraftauth.java.JavaAuthManager;
import net.raphimc.minecraftauth.java.model.MinecraftProfile;
import net.raphimc.minecraftauth.java.model.MinecraftToken;
import net.raphimc.minecraftauth.msa.model.MsaDeviceCode;
import net.raphimc.minecraftauth.msa.service.impl.DeviceCodeMsaAuthService;

public final class MicrosoftAccounts {
   public static final MicrosoftAccounts INSTANCE = new MicrosoftAccounts();
   private AccountVault vault;
   private final ThreadPoolExecutor worker = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(4), arg -> {
      Thread thread = new Thread(arg, "Larp Microsoft accounts");
      thread.setDaemon(true);
      return thread;
   });
   private final AtomicLong generation = new AtomicLong();
   private Session launcherUser;
   private Path proxyMarker;
   private Future<?> pending;
   private Screen owner;
   private volatile boolean stopped;
   private boolean busy;
   private boolean error;
   private boolean ready;
   private boolean legacy;
   private boolean stored;
   private List<AccountVault.Entry> snapshot = List.of();
   private List<ProxyValidation> proxySnapshot = List.of();
   private UUID activeProxyId;
   private String status = "";
   private String code = "";
   private URI verification;
   private int revision;

   private MicrosoftAccounts() {
   }

   public void start(MinecraftClient client2) {
      if (this.launcherUser == null) {
         this.launcherUser = client2.getSession();
      }

      if (this.vault == null) {
         Path path = FabricLoader.getInstance().getConfigDir().resolve("larp-client/accounts");
         this.vault = new AccountVault(path);
         this.proxyMarker = path.resolve("proxy-enabled");
         if (Files.exists(this.proxyMarker, LinkOption.NOFOLLOW_LINKS)) {
            ProxyRoute.block("The saved proxy is still loading. Try again in a moment.");

            try {
               this.worker.execute(this::restoreProxy);
            } catch (RejectedExecutionException rejectedExecutionException) {
               ProxyRoute.block("The saved proxy could not be loaded. Open the account list to retry or turn the proxy off.");
            }
         }
      }
   }

   public boolean unlocked() {
      return this.ready;
   }

   public boolean exists() {
      return this.stored;
   }

   public boolean busy() {
      return this.busy;
   }

   public boolean error() {
      return this.error;
   }

   public String status() {
      return this.status;
   }

   public String code() {
      return this.code;
   }

   public int revision() {
      return this.revision;
   }

   public List<AccountVault.Entry> entries() {
      return this.snapshot;
   }

   public List<ProxyValidation> proxies() {
      return this.proxySnapshot;
   }

   public UUID activeProxyId() {
      return this.activeProxyId;
   }

   public boolean canReturn(MinecraftClient client3) {
      return this.launcherUser != null && client3.getSession() != this.launcherUser && !this.launcherUser.getAccessToken().equals("0");
   }

   public Session launcher() {
      return this.launcherUser;
   }

   public boolean legacy() {
      return this.legacy;
   }

   public void open(Screen screen2) {
      this.start(MinecraftClient.getInstance());
      this.run(screen2, "Loading saved accounts...", () -> {
         this.vault.open();
         this.syncProxy();
         return this.vault.legacyExists();
      }, arg2 -> {
         this.legacy = arg2;
         this.message(arg2 && this.snapshot.isEmpty() ? "Previous list kept. Add your accounts again." : "", false);
      });
   }

   public void add(Screen screen3) {
      if (this.unlocked()) {
         long l = this.generation.get() + 1L;
         this.run(screen3, "Requesting Microsoft sign-in...", () -> {
            if (this.generation.get() != l) {
               throw new InterruptedException();
            } else {
               HttpClient httpClient = MinecraftAuth.createHttpClient("LarpClient/" + LarpClient.VERSION + " MinecraftAuth/5.0.2");
               JavaAuthManager javaAuthManager = JavaAuthManager.create(httpClient).login(DeviceCodeMsaAuthService::new, (Consumer<MsaDeviceCode>)arg4 -> {
                  URI uRI = verificationLink(arg4.getDirectVerificationUri());
                  if (!arg4.getUserCode().matches("[A-Za-z0-9-]{4,16}")) {
                     throw new IllegalArgumentException("Unexpected Microsoft verification code");
                  } else {
                     MinecraftClient.getInstance().execute(() -> {
                        if (this.current(l, screen3)) {
                           this.code = arg4.getUserCode();
                           this.verification = uRI;
                           this.message("Approve this code on Microsoft's website.", false);
                           this.openBrowser();
                        }
                     });
                  }
               });
               interrupted();
               MinecraftProfile minecraftProfile = (MinecraftProfile)javaAuthManager.getMinecraftProfile().getUpToDate();
               javaAuthManager.getMinecraftToken().getUpToDate();
               interrupted();
               if (this.generation.get() != l) {
                  throw new InterruptedException();
               } else {
                  this.vault.put(new AccountVault.Entry(minecraftProfile.getId(), minecraftProfile.getName(), JavaAuthManager.toJson(javaAuthManager)));
                  return minecraftProfile.getId();
               }
            }
         }, arg3 -> this.message("Microsoft account saved. Select it and choose Switch.", false));
      }
   }

   public void addToken(Screen screen4, String text, Runnable task) {
      if (this.unlocked() && !this.busy) {
         String text2;
         try {
            text2 = TokenLogin.normalize(text);
         } catch (IllegalArgumentException e) {
            this.message(e.getMessage(), true);
            return;
         }

         MinecraftClient client4 = MinecraftClient.getInstance();
         Session session2 = client4.getSession();
         this.run(screen4, "Checking the access token...", () -> {
            TokenLogin.Profile profile2 = TokenLogin.profile(text2, client4.getNetworkProxy());
            interrupted();
            AccountVault.Entry entry2 = this.vault.entry(profile2.id());
            if (entry2 != null && !TokenLogin.saved(entry2.authentication())) {
               throw new AccountVault.Failure(profile2.name() + " is already saved with Microsoft sign-in. Choose Switch on that row.");
            } else {
               this.vault.put(new AccountVault.Entry(profile2.id(), profile2.name(), TokenLogin.state(text2, TokenLogin.expiry(text2))));
               interrupted();
               return ClientAccountState.prepare(client4, new Session(profile2.name(), profile2.id(), text2, Optional.empty(), Optional.empty()));
            }
         }, entry2 -> {
            task.run();
            this.apply(screen4, session2, entry2);
         });
      }
   }

   public void switchTo(Screen screen5, UUID uuid) {
      if (this.ready && !this.busy) {
         AccountVault.Entry entry3 = this.snapshot.stream().filter(arg5 -> arg5.id().equals(uuid)).findFirst().orElse(null);
         if (entry3 != null) {
            Session session3 = MinecraftClient.getInstance().getSession();
            if (TokenLogin.saved(entry3.authentication())) {
               this.run(screen5, "Checking the saved token...", () -> {
                  MinecraftClient client5 = MinecraftClient.getInstance();
                  String text3 = TokenLogin.token(entry3.authentication());
                  TokenLogin.Profile profile3 = TokenLogin.profile(text3, client5.getNetworkProxy());
                  if (!uuid.equals(profile3.id())) {
                     throw new AccountVault.Failure("This token now belongs to another account. Remove it and add it again.");
                  } else {
                     if (!profile3.name().equals(entry3.name())) {
                        this.vault.put(new AccountVault.Entry(uuid, profile3.name(), entry3.authentication()));
                     }

                     interrupted();
                     return ClientAccountState.prepare(client5, new Session(profile3.name(), uuid, text3, Optional.empty(), Optional.empty()));
                  }
               }, client5 -> this.apply(screen5, session3, client5));
            } else {
               this.run(
                  screen5,
                  "Refreshing Microsoft account...",
                  () -> {
                     HttpClient httpClient2 = MinecraftAuth.createHttpClient("LarpClient/" + LarpClient.VERSION + " MinecraftAuth/5.0.2");
                     JavaAuthManager javaAuthManager2 = JavaAuthManager.fromJson(httpClient2, entry3.authentication());

                     try {
                        javaAuthManager2.getMinecraftToken().refresh();
                        MinecraftProfile profile3 = (MinecraftProfile)javaAuthManager2.getMinecraftProfile().refresh();
                        if (!uuid.equals(profile3.getId())) {
                           throw new IOException("The saved account identity changed. Add it again.");
                        } else {
                           this.vault.put(new AccountVault.Entry(uuid, profile3.getName(), JavaAuthManager.toJson(javaAuthManager2)));
                           interrupted();
                           return ClientAccountState.prepare(
                              MinecraftClient.getInstance(),
                              new Session(
                                 profile3.getName(),
                                 profile3.getId(),
                                 ((MinecraftToken)javaAuthManager2.getMinecraftToken().getUpToDate()).getToken(),
                                 Optional.empty(),
                                 Optional.empty()
                              )
                           );
                        }
                     } catch (Exception e3) {
                        try {
                           MinecraftProfile minecraftProfile2 = (MinecraftProfile)javaAuthManager2.getMinecraftProfile().getCached();
                           if (minecraftProfile2 != null && uuid.equals(minecraftProfile2.getId())) {
                              this.vault.put(new AccountVault.Entry(uuid, minecraftProfile2.getName(), JavaAuthManager.toJson(javaAuthManager2)));
                           }
                        } catch (Exception e2) {
                           ClientLog.warn("Accounts", "Could not retain refreshed account state; sign in again if refresh fails");
                        }

                        throw e3;
                     }
                  },
                  httpClient2 -> this.apply(screen5, session3, httpClient2)
               );
            }
         }
      }
   }

   public void returnToLauncher(Screen screen6) {
      MinecraftClient client6 = MinecraftClient.getInstance();
      if (this.canReturn(client6)) {
         Session session4 = client6.getSession();
         this.run(
            screen6, "Preparing the launcher account...", () -> ClientAccountState.prepare(client6, this.launcherUser), arg6 -> this.apply(screen6, session4, arg6)
         );
      }
   }

   private void apply(Screen screen7, Session session5, ClientAccountState clientAccountState) {
      MinecraftClient client7 = MinecraftClient.getInstance();
      ClientAccountState clientAccountState2 = clientAccountState;

      label47: {
         try {
            if (client7.currentScreen == screen7 && client7.getSession() == session5 && ClientAccountState.outsideWorld(client7)) {
               clientAccountState.install(client7);
               this.message("Account switched.", false);
               break label47;
            }

            this.message("Minecraft changed while signing in. Your current account was retained.", true);
         } catch (Throwable t2) {
            if (clientAccountState != null) {
               try {
                  clientAccountState2.close();
               } catch (Throwable t) {
                  t2.addSuppressed(t);
               }
            }

            throw t2;
         }

         if (clientAccountState != null) {
            clientAccountState.close();
         }

         return;
      }

      if (clientAccountState != null) {
         clientAccountState.close();
      }
   }

   public void remove(Screen screen8, UUID uuid2) {
      this.run(screen8, "Removing saved account...", () -> {
         this.vault.remove(uuid2);
         return null;
      }, arg7 -> this.message("Saved account removed. Its current Minecraft login, if active, stays signed in.", false));
   }

   public void archive(Screen screen9) {
      boolean flag = ProxyRoute.active() != null || ProxyRoute.blocked() != null;
      this.run(screen9, "Starting a new saved list...", () -> {
         this.vault.archive();
         this.vault.open();
         this.syncProxy();
         return null;
      }, arg8 -> this.message("Previous list kept for recovery. Add your accounts again." + (flag ? " The proxy is off." : ""), false));
   }

   public void saveProxy(Screen screen10, ProxyValidation proxyValidation, Runnable task2) {
      if (this.unlocked() && !this.busy) {
         this.run(screen10, "Testing the proxy...", () -> {
            MicrosoftAccounts.Tested tested = this.test(proxyValidation);
            this.vault.putProxy(proxyValidation, true);
            this.marker(true);
            return tested;
         }, tested -> {
            task2.run();
            this.activate(tested);
         });
      }
   }

   public void useProxy(Screen screen11, UUID uuid3) {
      if (this.unlocked() && !this.busy) {
         ProxyValidation proxyValidation2 = this.proxySnapshot.stream().filter(arg9 -> arg9.id().equals(uuid3)).findFirst().orElse(null);
         if (proxyValidation2 != null) {
            this.run(screen11, "Testing the proxy...", () -> {
               MicrosoftAccounts.Tested tested2 = this.test(proxyValidation2);
               this.vault.selectProxy(uuid3);
               this.marker(true);
               return tested2;
            }, this::activate);
         }
      }
   }

   public void proxyOff(Screen screen12) {
      if (!this.busy) {
         if (!this.ready) {
            ProxyRoute.clear();

            try {
               this.marker(false);
            } catch (IOException e4) {
               ClientLog.warn("Proxy", "Could not clear the proxy marker ({})", e4.getClass().getSimpleName());
            }

            this.message("Proxy off for this session. The saved choice returns once the account list opens.", false);
         } else {
            this.run(screen12, "Turning the proxy off...", () -> {
               this.vault.selectProxy(null);
               this.marker(false);
               return null;
            }, arg10 -> {
               ProxyRoute.clear();
               this.message("Proxy off. Server traffic connects directly.", false);
            });
         }
      }
   }

   public void removeProxy(Screen screen13, UUID uuid4) {
      if (this.unlocked() && !this.busy) {
         boolean flag2 = uuid4.equals(this.activeProxyId);
         this.run(screen13, "Removing the saved proxy...", () -> {
            this.vault.removeProxy(uuid4);
            if (flag2) {
               this.marker(false);
            }

            return null;
         }, arg11 -> {
            if (flag2) {
               ProxyRoute.clear();
            }

            this.message(flag2 ? "Proxy removed and turned off. Server traffic connects directly." : "Saved proxy removed.", false);
         });
      }
   }

   private MicrosoftAccounts.Tested test(ProxyValidation proxyValidation3) throws Exception {
      ProxyValidation.Active active2;
      try {
         active2 = proxyValidation3.resolve();
      } catch (UnknownHostException unknownHostException) {
         throw new ProxyChannelHandler.IOExceptionImpl("Proxy " + proxyValidation3.label() + ": the proxy host could not be found");
      }

      long l2 = ProxyRoute.ping(active2);
      interrupted();
      return new MicrosoftAccounts.Tested(active2, l2);
   }

   private void activate(MicrosoftAccounts.Tested tested3) {
      ProxyRoute.use(tested3.proxy());
      this.message("Proxy on: " + tested3.proxy().settings().label() + " (" + tested3.millis() + " ms). Server traffic now uses it.", false);
   }

   private void syncProxy() throws IOException {
      ProxyValidation proxyValidation4 = this.vault.activeProxy();
      if (proxyValidation4 == null) {
         ProxyRoute.clear();
         this.marker(false);
      } else {
         ProxyValidation.Active active3 = ProxyRoute.active();
         if (active3 != null && active3.settings().equals(proxyValidation4)) {
            this.marker(true);
         } else {
            try {
               ProxyRoute.use(proxyValidation4.resolve());
               this.marker(true);
            } catch (UnknownHostException unknownHostException2) {
               ProxyRoute.block("Proxy " + proxyValidation4.label() + " could not be found. Choose another proxy or turn it off in the account list.");
            }
         }
      }
   }

   private void restoreProxy() {
      try {
         this.vault.open();
         this.syncProxy();
      } catch (Exception e5) {
         ClientLog.warn("Proxy", "Saved proxy could not be loaded ({}); server connections stay paused", e5.getClass().getSimpleName());
         ProxyRoute.block("The saved proxy could not be loaded. Open the account list to retry or turn the proxy off.");
      }
   }

   private void marker(boolean flag3) throws IOException {
      if (this.proxyMarker != null) {
         if (!flag3) {
            Files.deleteIfExists(this.proxyMarker);
         } else {
            if (Files.isSymbolicLink(this.proxyMarker)) {
               throw new AccountVault.Failure("Unsafe proxy marker file.");
            }

            if (!Files.exists(this.proxyMarker, LinkOption.NOFOLLOW_LINKS)) {
               Files.createFile(this.proxyMarker);
            }
         }
      }
   }

   public void openBrowser() {
      if (this.verification != null && this.busy) {
         try {
            Util.getOperatingSystem().open(this.verification);
         } catch (RuntimeException e6) {
            this.message("Open microsoft.com/link in your browser and enter the code shown here.", true);
         }
      }
   }

   public void copyCode() {
      if (this.busy && !this.code.isBlank()) {
         MinecraftClient.getInstance().keyboard.setClipboard(this.code);
      }
   }

   public void clearMessage() {
      if (!this.busy && !this.status.isEmpty()) {
         this.message("", false);
      }
   }

   static URI verificationLink(String text4) {
      URI uRI2 = URI.create(text4);
      String text5 = uRI2.getHost();
      String text6 = uRI2.getPath();
      boolean flag4 = ("microsoft.com".equals(text5) || "www.microsoft.com".equals(text5)) && "/link".equals(text6);
      boolean flag5 = "login.live.com".equals(text5) && "/oauth20_remoteconnect.srf".equals(text6);
      if (!"https".equals(uRI2.getScheme()) || uRI2.getUserInfo() != null || uRI2.getPort() != -1 || uRI2.getFragment() != null || !flag4 && !flag5) {
         throw new IllegalArgumentException("Unexpected Microsoft verification address");
      } else {
         return uRI2;
      }
   }

   private boolean current(long l3, Screen screen14) {
      return validRequest(!this.stopped, this.generation.get(), l3, this.owner, screen14, MinecraftClient.getInstance().currentScreen);
   }

   static boolean validRequest(boolean flag6, long l4, long l5, Object obj, Object obj2, Object obj3) {
      return flag6 && l4 == l5 && obj == obj2 && obj3 == obj2;
   }

   private static void interrupted() throws InterruptedException {
      if (Thread.currentThread().isInterrupted()) {
         throw new InterruptedException();
      }
   }

   private <T> void run(Screen screen15, String text7, Callable<T> callable, Consumer<T> consumer) {
      MinecraftClient client8 = MinecraftClient.getInstance();
      if (!this.stopped && !this.busy && client8.currentScreen == screen15 && ClientAccountState.outsideWorld(client8)) {
         long l6 = this.generation.incrementAndGet();
         this.owner = screen15;
         this.busy = true;
         this.code = "";
         this.verification = null;
         this.message(text7, false);
         ClientLog.info("Accounts", "Starting {}; explicit user request, local encrypted storage", text7);

         try {
            this.pending = this.worker.submit(() -> {
               Object obj4 = null;

               try {
                  obj4 = callable.call();
                  if (this.stopped || this.generation.get() != l6) {
                     discard(obj4);
                     return;
                  }
final Object obj4Final = obj4;

                  client8.execute(() -> {
                     if (!this.current(l6, screen15)) {
                        discard(obj4Final);
                     } else {
                        this.busy = false;
                        this.code = "";
                        this.verification = null;
                        this.refreshSnapshot();

                        try {
                           consumer.accept((T)obj4Final);
                        } catch (RuntimeException e8) {
                           discard(obj4Final);
                           this.failed(text7, e8);
                        }

                        this.revision++;
                     }
                  });
               } catch (Exception e7) {
                  discard(obj4);
                  client8.execute(() -> {
                     if (this.current(l6, screen15)) {
                        this.busy = false;
                        this.code = "";
                        this.verification = null;
                        this.failed(text7, e7);
                     }
                  });
               }
            });
         } catch (RejectedExecutionException rejectedExecutionException2) {
            this.busy = false;
            this.message("A cancelled request is finishing. Retry in a moment.", true);
         }
      }
   }

   private void failed(String text8, Exception e9) {
      this.refreshSnapshot();
      ClientLog.warn("Accounts", "stage={} failed ({}); current Minecraft account retained", text8, e9.getClass().getSimpleName());
      String text9 = e9 instanceof TimeoutException
         ? "Microsoft sign-in expired. Choose Add to try again."
         : (
            e9 instanceof FileAlreadyExistsException
               ? "Another instance created the saved list. Choose Retry."
               : (
                  !(e9 instanceof AccountVault.Failure) && !(e9 instanceof ProxyChannelHandler.IOExceptionImpl)
                     ? (
                        text8.contains("token")
                           ? "Token sign-in could not finish. Check your connection and that the token still works, then retry."
                           : (
                              text8.contains("proxy")
                                 ? "The proxy could not be used. Check its address and login, then retry."
                                 : "Microsoft sign-in could not finish. Check your connection, Xbox account and Minecraft ownership, then retry."
                           )
                     )
                     : e9.getMessage()
               )
         );
      this.message(text9 == null ? "Account operation failed. Retry or sign in again." : text9, true);
   }

   private static void discard(Object obj5) {
      if (obj5 instanceof ClientAccountState clientAccountState3) {
         clientAccountState3.close();
      }
   }

   private void message(String text10, boolean flag7) {
      this.status = text10;
      this.error = flag7;
      this.revision++;
   }

   private void refreshSnapshot() {
      this.ready = this.vault != null && this.vault.unlocked();
      this.stored = this.vault != null && this.vault.exists();
      this.snapshot = this.ready ? this.vault.entries() : List.of();
      this.proxySnapshot = this.ready ? this.vault.proxies() : List.of();
      ProxyValidation proxyValidation5 = this.ready ? this.vault.activeProxy() : null;
      this.activeProxyId = proxyValidation5 == null ? null : proxyValidation5.id();
   }

   public void cancel(Screen screen16) {
      if (this.owner == screen16 && this.busy) {
         this.generation.incrementAndGet();
         if (this.pending != null) {
            this.pending.cancel(true);
         }

         this.worker.purge();
         this.busy = false;
         this.code = "";
         this.verification = null;
         this.message("Cancelled. Your current Minecraft account was retained.", false);
         ClientLog.info("Accounts", "Pending account operation cancelled; late results will be discarded");
      }
   }

   public void stop() {
      this.stopped = true;
      this.generation.incrementAndGet();
      if (this.pending != null) {
         this.pending.cancel(true);
      }

      this.worker.shutdownNow();
      Thread thread2 = new Thread(() -> {
         try {
            this.worker.awaitTermination(35L, TimeUnit.SECONDS);
         } catch (InterruptedException e10) {
            Thread.currentThread().interrupt();
         }

         if (this.vault != null) {
            this.vault.close();
         }
      }, "Larp account cleanup");
      thread2.setDaemon(true);
      thread2.start();
   }

   private record Tested(ProxyValidation.Active proxy, long millis) {
   }
}
