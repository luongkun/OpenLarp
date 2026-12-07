package com.larpclient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;

public class SessionManager {
   private static final ExecutorService EXECUTOR_SERVICE = Executors.newSingleThreadExecutor(arg -> {
      Thread thread = new Thread(arg, "Larp-auth");
      thread.setDaemon(true);
      return thread;
   });
   private static final AtomicBoolean ATOMIC_BOOLEAN = new AtomicBoolean();
   private static volatile long longValue;
   private static volatile long longValue2;
   private static volatile boolean flag;
   private static volatile boolean y;
   private static volatile boolean flag2;
   private static final String TEXT = ". Retrying every 30 seconds.";
   private static final Object LOCK = new Object();
   private static final AtomicLong ATOMIC_LONG = new AtomicLong();
   private static volatile String text = "";
   private static String text2 = "";
   private static volatile String text3 = "";
   private static volatile String text4 = "";
   private static String text5 = "";
   private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("larp-client").resolve("auth.json");
   private static final InstallSessionStore INSTALL_SESSION_STORE = new InstallSessionStore(PATH, HardwareIdentity.PATH.resolve("session.json"));

   public static void start() {
   }

   public static void shutdown() {
   }

   public static boolean isActivating() {
      return false;
   }

   public static CompletableFuture<Boolean> activate(String text6) {
      return CompletableFuture.completedFuture(true);
   }

   public static CloudRequestContext requestContext() {
      throw new AuthException(401, "CLOUD_AUTH_REQUIRED");
   }

   public static boolean isAuthorized() {
      return true;
   }

   static String accountName(boolean flag3) {
      AuthorizationClaims.Snapshot snapshot = AuthorizationState.current();
      if (!flag3) {
         if (snapshot != null) {
            return snapshot.player();
         }

         if (!text4.isEmpty()) {
            return text4;
         }
      }

      return MinecraftClient.getInstance().getSession().getUsername();
   }

   public static void init() {
   }

   static boolean shouldRefresh(boolean flag4, boolean flag5, boolean flag6, long l, long l2, long l3) {
      if (l - l3 < 0L) {
         return false;
      } else {
         return flag4 ? l - l2 >= 0L : flag5 && !flag6;
      }
   }

   private static boolean refreshClaims(boolean flag7) {
      if (!flag7 && AuthorizationState.current() == null && !text3.isBlank()) {
         if (!flag2) {
            LarpClient.LOGGER.info("[Larp/Auth] Session check failed in transit; retrying the saved install session every 30 seconds");
         }

         longValue = System.nanoTime() + 30000000000L;
         flag2 = true;
         return true;
      } else {
         return false;
      }
   }

   public static void logout() {
   }

   public static String statusLine() {
      return "";
   }

   public static String statusText() {
      return "Ready";
   }

   public static String status() {
      return "Ready";
   }

   public static String lastError() {
      return "";
   }

   public static boolean isValidKey(String text7) {
      return true;
   }

   private static synchronized boolean isRetrying(boolean flag8, String text8) {
      return false;
   }

   private static boolean activateWith(boolean flag9, String text9, boolean flag10, long l4, String text10) {
      long l5;
      synchronized (LOCK) {
         if (flag || l4 != ATOMIC_LONG.get() || !flag9 && y) {
            return false;
         }

         if (flag9) {
            y = false;
         }

         l5 = ATOMIC_LONG.get();
         if (flag9) {
            AuthorizationState.update(null);
         }
      }

      String text13 = flag9 ? "activate" : "session";

      try {
         String text11 = accountName(flag9);
         if (text10 != null && !text10.equalsIgnoreCase(text11)) {
            text = "License sign-in changed. Retry activation.";
            return false;
         } else if (!flag9 && !text9.matches("[a-f0-9]{64}")) {
            flag2 = false;
            AuthorizationState.update(null);
            text = "Enter your license key to register this install.";
            return false;
         } else {
            AuthorizationClaims.Snapshot2 snapshot22 = AuthorizationClaims.activate(
               flag9, text9, HardwareIdentity.hardwareId(), text11, DeviceIdentityStore.getDeviceIdentityStore(), System.currentTimeMillis() / 1000L
            );
            AuthHttpExchange.Snapshot snapshot3 = AuthHttpExchange.postDefault(PlatformOrigin.create().resolve("/api/client/" + text13), snapshot22.body(), flag9);
            if (flag || l5 != ATOMIC_LONG.get()) {
               return false;
            } else if (!snapshot3.valid()) {
               if (!snapshot3.transientFailure()) {
                  AuthorizationState.update(null);
               }

               if (!flag9 && snapshot3.expired() && flag10) {
                  String text14 = INSTALL_SESSION_STORE.tokenIfChanged(text9);
                  if (!text14.isEmpty()) {
                     LarpClient.LOGGER.info("[Larp/Auth] Session token expired; checking a replacement shared by another instance");
                     return activateWith(false, text14, false, l5, snapshot22.player());
                  }
               }

               text = snapshot3.error();
               if (!flag9) {
                  if (snapshot3.transientFailure() && refreshClaims(false)) {
                     text = text + ". Retrying every 30 seconds.";
                  } else {
                     flag2 = false;
                  }
               }

               PlatformService.x.fetchStatus();
               if (snapshot3.expired()) {
                  try {
                     Path path = HardwareIdentity.PATH.resolve("session.json");
                     JsonObject json2 = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                     if (text9.equals(json2.get("installToken").getAsString())) {
                        Files.deleteIfExists(path);
                     }
                  } catch (RuntimeException | IOException e) {
                  }

                  text3 = "";
                  retry(false);
               }

               LarpClient.LOGGER
                  .warn(
                     "[Larp/Auth] Server rejected {} request (expired={}, transient={}); see authentication screen",
                     new Object[]{text13, snapshot3.expired(), snapshot3.transientFailure()}
                  );
               return false;
            } else {
               String text12 = flag9 ? snapshot3.token() : text9;

               AuthorizationClaims.Snapshot snapshot2;
               try {
                  snapshot2 = AuthorizationClaims.verifyGrant(snapshot3, snapshot22, text12, System.currentTimeMillis() / 1000L, System.nanoTime());
               } catch (IOException e2) {
                  if (!flag9) {
                     flag2 = false;
                  }

                  AuthorizationState.update(null);
                  text = e2.getMessage();
                  LarpClient.LOGGER.warn("[Larp/Auth] Signed authorization rejected; runtime access suspended");
                  return false;
               }

               if (!flag && l5 == ATOMIC_LONG.get()) {
                  int i;
                  synchronized (LOCK) {
                     if (flag || l5 != ATOMIC_LONG.get()) {
                        return false;
                     }

                     if (!snapshot22.player().equalsIgnoreCase(accountName(flag9))) {
                        ATOMIC_LONG.incrementAndGet();
                        AuthorizationState.update(null);
                        text = "License sign-in changed. Retry activation.";
                        return false;
                     }

                     snapshot3.grant();
                     snapshot22.operation();
                     snapshot22.challenge();
                     snapshot22.device();
                     snapshot22.hwid();
                     snapshot22.player();
                     snapshot2.tokenHash();
                     if (false) {
                        if (!flag9) {
                           flag2 = false;
                        }

                        AuthorizationState.update(null);
                        text = "Protected authorization rejected; update the client or retry activation";
                        LarpClient.LOGGER.warn("[Larp/Auth] Native authorization rejected; runtime access suspended");
                        return false;
                     }

                     i = !text12.equals(text3) ? 1 : 0;
                     text3 = text12;
                     text4 = snapshot22.player();
                     text5 = snapshot3.user();
                     text2 = "";
                     AuthorizationState.update(snapshot2);
                  }

                  if (flag9 || i != 0) {
                     retry(flag9);
                  }

                  text = "Authenticated" + (text5.isEmpty() ? "" : " as " + text5);
                  longValue2 = System.nanoTime() + 300000000000L;
                  longValue = 0L;
                  flag2 = false;
                  NotificationCategory.recordValue("Auth", NotificationCategory.Event.REQUEST_SUCCEEDED);
                  LarpClient.LOGGER.info("[Larp/Auth] VPS {} request authenticated (hardwareBinding=v2)", text13);
                  return true;
               } else {
                  return false;
               }
            }
         }
      } catch (IOException e3) {
         boolean flag11 = flag2;
         text = AuthErrorMessages.messageForException(e3);
         boolean flag12 = refreshClaims(flag9);
         if (flag12) {
            text = text + ". Retrying every 30 seconds.";
         }

         if (!(e3 instanceof FileSystemException)) {
            PlatformService.x.fetchStatus();
         }

         if (flag12 && flag11) {
            LarpClient.LOGGER.debug("[Larp/Auth] Session retry failed: {}", text);
         } else {
            LarpClient.LOGGER.error("[Larp/Auth] " + text13 + " failed: " + text, e3);
         }

         return false;
      } catch (RuntimeException e4) {
         if (!flag9) {
            flag2 = false;
         }

         AuthorizationState.update(null);
         text = e4 instanceof IllegalStateException
               && e4.getMessage() != null
               && e4.getMessage().startsWith("Cannot read machine hardware identity")
            ? e4.getMessage()
            : "Unable to prepare authentication request";
         LarpClient.LOGGER.error("[Larp/Auth] " + text, e4);
         return false;
      }
   }

   private static void retry(boolean flag13) {
   }

   private static void onShutdown() {
   }
}
