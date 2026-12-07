package com.larpclient.update;

import com.google.gson.JsonObject;
import com.larp.updater.ArtifactVerifier;
import com.larp.updater.Host;
import com.larp.updater.Identity;
import com.larp.updater.UpdateManifest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;

public final class UpdateService implements AutoCloseable {
   private final Identity identity;
   private final Host host;
   private final byte[] trust;
   private final UpdateStore store;
   private final UpdateTransport transport;
   private final Executor callbacks;
   private final Clock clock;
   private final BiConsumer<String, Throwable> log;
   private final ExecutorService worker = Executors.newSingleThreadExecutor(threads("larp-update-worker"));
   private final AtomicLong generation = new AtomicLong();
   static final String QUEUED_MESSAGE = "Update ready. It installs when you close Minecraft, and the next launch uses it.";
   private volatile UpdateService.Snapshot snapshot = new UpdateService.Snapshot(
      UpdateService.State.STARTING, null, 0L, "Preparing updates", false, false, 0L, ""
   );
   private volatile UpdateTransport.Cancellation token = new UpdateTransport.Cancellation();
   private volatile boolean closed;
   private volatile boolean leaseReady;
   private byte[] offeredWire;
   private long lastCheckNanos;
   private int failures;
   private boolean initialized;

   UpdateService(Identity identity2, Host host2, byte[] bs, UpdateStore updateStore, UpdateTransport updateTransport, Executor executor, Clock clock2, BiConsumer<String, Throwable> biConsumer) {
      this.identity = identity2;
      this.host = host2;
      this.trust = (byte[])bs.clone();
      this.store = updateStore;
      this.transport = updateTransport;
      this.callbacks = executor;
      this.clock = clock2;
      this.log = biConsumer;
   }

   public UpdateService.Snapshot snapshot() {
      return this.snapshot;
   }

   public Identity identity() {
      return this.identity;
   }

   public synchronized void initialize(boolean flag) {
      if (!this.initialized && !this.closed) {
         this.initialized = true;
         long l = this.generation.incrementAndGet();
         this.worker
            .execute(
               () -> {
                  try {
                     this.store.runtimeLease();
                     this.leaseReady = true;
                     UpdateService.Snapshot snapshot2 = this.store
                        .locked(
                           () -> {
                              this.store.floor();
                              if (this.store.read("trust-state.json") == null) {
                                 JsonObject json2 = UpdateStore.object();
                                 json2.addProperty("authorityVersion", 0);
                                 json2.addProperty("sequence", 0);
                                 json2.addProperty("releaseId", "");
                                 json2.addProperty("sha256", "");
                                 this.store.write("trust-state.json", json2);
                              }

                              boolean flag3 = this.installable();

                              UpdateStore.Receipt receipt2;
                              try {
                                 receipt2 = this.store.receipt();
                              } catch (IOException e) {
                                 this.log.accept("Installation receipt is invalid; suppressing success notice", e);
                                 receipt2 = null;
                              }

                              String text = receipt2 == null ? "" : receipt2.releaseId() + ":" + receipt2.buildId();
                              byte[] bs2 = this.store.read("manifest.json");
                              if (bs2 != null) {
                                 UpdateManifest.Verified verified2;
                                 try {
                                    verified2 = this.store.verify(bs2, this.trust, this.host, this.clock.instant());
                                 } catch (IOException e2) {
                                    if (e2.getMessage() != null && e2.getMessage().contains("validity period")) {
                                       this.store.cancelStaged();
                                       this.log
                                          .accept(
                                             "Staged metadata expired or is outside its validity period; discarded approval and retained rollback protection",
                                             e2
                                          );
                                       return new UpdateService.Snapshot(
                                          UpdateService.State.CURRENT,
                                          null,
                                          0L,
                                          "The staged update authorization expired. A fresh check and approval are required.",
                                          false,
                                          flag3,
                                          0L,
                                          text
                                       );
                                    }

                                    throw e2;
                                 }

                                 UpdateManifest.Release release2 = verified2.release();
                                 if (!newer(this.identity, release2)) {
                                    this.store.cancelStaged();
                                    this.log.accept("Discarded staged release that is already installed or older than the loaded build", null);
                                    return new UpdateService.Snapshot(
                                       UpdateService.State.CURRENT,
                                       null,
                                       0L,
                                       "The staged release is already installed or older than this build.",
                                       false,
                                       flag3,
                                       0L,
                                       text
                                    );
                                 } else {
                                    ArtifactVerifier.verify(this.store.file("artifact.bin"), release2, this.host);
                                    boolean flag2 = this.store.pending(release2, this.clock.instant());
                                    if (!flag2 && this.store.read("pending.json") != null) {
                                       this.store.delete("pending.json");
                                       this.log.accept("Queued update expired; fresh approval is required", null);
                                    }

                                    this.offeredWire = bs2;
                                    return new UpdateService.Snapshot(
                                       flag2 ? UpdateService.State.QUEUED : UpdateService.State.READY,
                                       release2,
                                       release2.size(),
                                       flag2
                                          ? "Update ready. It installs when you close Minecraft, and the next launch uses it."
                                          : "The downloaded update is verified. Press Update to install it when you close Minecraft.",
                                       true,
                                       flag3,
                                       0L,
                                       text
                                    );
                                 }
                              } else if (this.store.read("pending.json") != null) {
                                 throw new IOException("Queued approval is missing its staged manifest");
                              } else {
                                 return new UpdateService.Snapshot(UpdateService.State.CURRENT, null, 0L, "Check for a newer version", false, flag3, 0L, text);
                              }
                           }
                        );
                     this.deliver(l, () -> {
                        this.snapshot = snapshot2;
                        if (flag && snapshot2.state() == UpdateService.State.CURRENT) {
                           this.check();
                        }
                     });
                  } catch (Exception e3) {
                     this.log.accept("Update initialization failed; installation disabled", e3);
                     this.deliver(
                        l,
                        () -> this.snapshot = new UpdateService.Snapshot(
                           UpdateService.State.ERROR,
                           null,
                           0L,
                           "Update storage or staged verification failed. Clear the staged update to recover, or use the official downloads page. The client log identifies the failing stage.",
                           false,
                           false,
                           0L,
                           ""
                        )
                     );
                  }
               }
            );
      }
   }

   public synchronized void check() {
      if (!this.closed && !this.snapshot.busy() && this.snapshot.state() != UpdateService.State.READY && this.snapshot.state() != UpdateService.State.QUEUED) {
         long l2 = System.nanoTime();
         long l3 = TimeUnit.SECONDS.toNanos(Math.min(300L, 15L << Math.min(this.failures, 4)));
         if (this.lastCheckNanos == 0L || l2 - this.lastCheckNanos >= l3) {
            this.lastCheckNanos = l2;
            long l4 = this.generation.incrementAndGet();
            UpdateTransport.Cancellation cancellation2 = new UpdateTransport.Cancellation();
            this.token = cancellation2;
            UpdateService.Snapshot snapshot4 = this.snapshot;
            this.snapshot = new UpdateService.Snapshot(
               UpdateService.State.CHECKING,
               snapshot4.release(),
               0L,
               "Checking for updates",
               snapshot4.cached(),
               snapshot4.installable(),
               snapshot4.checkedAt(),
               snapshot4.installedNotice()
            );
            this.worker
               .execute(
                  () -> {
                     try {
                        byte[] bs4 = this.transport.metadata(this.identity, cancellation2);
                        cancellation2.check();
                        UpdateService.Snapshot snapshot5 = this.store.locked(() -> {
                           cancellation2.check();
                           UpdateManifest.Verified verified3 = this.store.verify(bs4, this.trust, this.host, this.clock.instant());
                           this.store.retain(verified3);
                           this.store.write("cached-manifest.json", bs4);
                           this.store.retainCheckedAt(verified3.release(), this.clock.instant());
                           this.offeredWire = bs4;
                           UpdateManifest.Release release3 = verified3.release();
                           return this.result(release3, false, this.installable(), snapshot4.installedNotice(), this.clock.instant().getEpochSecond());
                        });
                        this.deliver(l4, () -> {
                           this.failures = 0;
                           this.snapshot = snapshot5;
                        });
                        this.log.accept("Signed public update check completed", null);
                     } catch (Exception e5) {
                        this.log.accept("Update check failed; attempting verified offline cache", e5);

                        UpdateService.Snapshot snapshot3;
                        try {
                           snapshot3 = this.store
                              .locked(
                                 () -> {
                                    byte[] bs3 = this.store.read("cached-manifest.json");
                                    if (bs3 == null) {
                                       throw new IOException("No verified cache");
                                    } else {
                                       UpdateManifest.Verified verified4 = this.store.verify(bs3, this.trust, this.host, this.clock.instant());
                                       this.offeredWire = bs3;
                                       long verified3 = this.store.cacheCheckedAt(verified4.release(), this.clock.instant());
                                       UpdateService.Snapshot snapshot6 = this.result(verified4.release(), true, this.installable(), snapshot4.installedNotice(), verified3);
                                       return new UpdateService.Snapshot(
                                          snapshot6.state(),
                                          snapshot6.release(),
                                          0L,
                                          "Offline. Showing a previously verified release; installation still revalidates expiry.",
                                          true,
                                          snapshot6.installable(),
                                          snapshot6.checkedAt(),
                                          snapshot6.installedNotice()
                                       );
                                    }
                                 }
                              );
                        } catch (Exception e4) {
                           snapshot3 = new UpdateService.Snapshot(
                              UpdateService.State.ERROR,
                              null,
                              0L,
                              "Updates could not be checked. Try again later or use the official downloads page.",
                              false,
                              snapshot4.installable(),
                              0L,
                              snapshot4.installedNotice()
                           );
                        }

                        UpdateService.Snapshot snapshot7 = snapshot3;
                        this.deliver(l4, () -> {
                           this.failures++;
                           this.snapshot = snapshot7;
                        });
                     }
                  }
               );
         }
      }
   }

   private UpdateService.Snapshot result(UpdateManifest.Release release4, boolean flag4, boolean flag5, String text2, long l5) throws IOException {
      boolean flag6 = newer(this.identity, release4);
      return new UpdateService.Snapshot(
         flag6 ? UpdateService.State.AVAILABLE : UpdateService.State.CURRENT,
         release4,
         0L,
         flag6 ? "A signed update is available" : "You are using the current version",
         flag4,
         flag5,
         l5,
         text2
      );
   }

   static boolean newer(Identity identity3, UpdateManifest.Release release5) throws IOException {
      if (identity3.buildId().equals(release5.buildId())) {
         return false;
      } else {
         try {
            return Version.parse(release5.version()).compareTo(Version.parse(identity3.version())) > 0;
         } catch (VersionParsingException versionParsingException) {
            throw new IOException("Cannot compare installed and proposed version", versionParsingException);
         }
      }
   }

   public synchronized void download() {
      UpdateService.Snapshot snapshot8 = this.snapshot;
      if (!this.closed && this.leaseReady && snapshot8.state() == UpdateService.State.AVAILABLE && snapshot8.installable() && snapshot8.release() != null) {
         long l6 = this.generation.incrementAndGet();
         UpdateTransport.Cancellation cancellation3 = new UpdateTransport.Cancellation();
         this.token = cancellation3;
         byte[] bs5 = (byte[])this.offeredWire.clone();
         UpdateManifest.Release release6 = snapshot8.release();
         this.snapshot = new UpdateService.Snapshot(
            UpdateService.State.DOWNLOADING, release6, 0L, "Downloading approved release", snapshot8.cached(), true, snapshot8.checkedAt(), snapshot8.installedNotice()
         );
         this.worker
            .execute(
               () -> {
                  try {
                     this.store
                        .locked(
                           () -> {
                              cancellation3.check();
                              UpdateManifest.Verified verified5 = this.store.verify(bs5, this.trust, this.host, this.clock.instant());
                              if (verified5.release().equals(release6) && this.installable()) {
                                 this.store.delete("download.part");
                                 Path path = this.store.file("download.part");
                                 this.transport
                                    .download(
                                       release6,
                                       path,
                                       cancellation3,
                                       arg -> this.deliver(
                                          l6,
                                          () -> {
                                             UpdateService.Snapshot snapshot9 = this.snapshot;
                                             this.snapshot = new UpdateService.Snapshot(
                                                UpdateService.State.DOWNLOADING,
                                                release6,
                                                arg,
                                                snapshot9.message(),
                                                snapshot9.cached(),
                                                snapshot9.installable(),
                                                snapshot9.checkedAt(),
                                                snapshot9.installedNotice()
                                             );
                                          }
                                       )
                                    );
                                 cancellation3.check();
                                 ArtifactVerifier.verify(path, release6, this.host);
                                 cancellation3.check();
                                 this.store.verify(bs5, this.trust, this.host, this.clock.instant());
                                 if (!this.installable()) {
                                    throw new IOException("This client can no longer install updates in place");
                                 } else {
                                    this.store.delete("pending.json");
                                    Files.move(path, this.store.file("artifact.bin"), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                                    this.store.write("manifest.json", bs5);
                                    this.store.syncDirectory();
                                    this.store.queue(release6, this.clock.instant());
                                    return null;
                                 }
                              } else {
                                 throw new IOException("Update approval is no longer valid");
                              }
                           }
                        );
                     this.deliver(
                        l6,
                        () -> this.snapshot = new UpdateService.Snapshot(
                           UpdateService.State.QUEUED,
                           release6,
                           release6.size(),
                           "Update ready. It installs when you close Minecraft, and the next launch uses it.",
                           snapshot8.cached(),
                           true,
                           snapshot8.checkedAt(),
                           snapshot8.installedNotice()
                        )
                     );
                     this.log
                        .accept("Update download passed signature, digest, archive and compatibility verification; it installs after Minecraft closes", null);
                  } catch (Exception e7) {
                     try {
                        this.store.locked(() -> {
                           this.store.delete("download.part");
                           return null;
                        });
                     } catch (IOException e6) {
                        e7.addSuppressed(e6);
                     }

                     this.log.accept("Update download failed; the installed mod is unchanged", e7);
                     this.deliver(
                        l6,
                        () -> this.snapshot = new UpdateService.Snapshot(
                           UpdateService.State.AVAILABLE,
                           release6,
                           0L,
                           "Download failed. Sign in with an active license and try again, or use the official download page.",
                           snapshot8.cached(),
                           snapshot8.installable(),
                           snapshot8.checkedAt(),
                           snapshot8.installedNotice()
                        )
                     );
                  }
               }
            );
      }
   }

   public synchronized void queue() {
      UpdateService.Snapshot snapshot10 = this.snapshot;
      if (!this.closed && this.leaseReady && snapshot10.state() == UpdateService.State.READY && snapshot10.installable()) {
         long l7 = this.generation.incrementAndGet();
         byte[] bs6 = (byte[])this.offeredWire.clone();
         UpdateManifest.Release release7 = snapshot10.release();
         this.snapshot = new UpdateService.Snapshot(
            UpdateService.State.CHECKING,
            release7,
            release7.size(),
            "Revalidating installation approval",
            snapshot10.cached(),
            true,
            snapshot10.checkedAt(),
            snapshot10.installedNotice()
         );
         this.worker
            .execute(
               () -> {
                  try {
                     this.store.locked(() -> {
                        UpdateManifest.Verified verified6 = this.store.verify(bs6, this.trust, this.host, this.clock.instant());
                        if (verified6.release().equals(release7) && newer(this.identity, release7)) {
                           ArtifactVerifier.verify(this.store.file("artifact.bin"), release7, this.host);
                           this.store.queue(release7, this.clock.instant());
                           return null;
                        } else {
                           throw new IOException("Release approval mismatch or version downgrade");
                        }
                     });
                     this.deliver(
                        l7,
                        () -> this.snapshot = new UpdateService.Snapshot(
                           UpdateService.State.QUEUED,
                           release7,
                           release7.size(),
                           "Update ready. It installs when you close Minecraft, and the next launch uses it.",
                           snapshot10.cached(),
                           true,
                           snapshot10.checkedAt(),
                           snapshot10.installedNotice()
                        )
                     );
                     this.log.accept("Exact verified release approved; it installs after Minecraft closes", null);
                  } catch (Exception e8) {
                     this.log.accept("Installation approval failed", e8);
                     this.deliver(
                        l7,
                        () -> this.snapshot = new UpdateService.Snapshot(
                           UpdateService.State.READY,
                           release7,
                           release7.size(),
                           "Approval failed. Cancel this download and check again.",
                           snapshot10.cached(),
                           true,
                           snapshot10.checkedAt(),
                           snapshot10.installedNotice()
                        )
                     );
                  }
               }
            );
      }
   }

   public synchronized void cancel() {
      if (!this.closed && this.snapshot.state() != UpdateService.State.STARTING && this.snapshot.state() != UpdateService.State.CANCELLING) {
         UpdateService.Snapshot snapshot11 = this.snapshot;
         long l8 = this.generation.incrementAndGet();
         this.token.cancel();
         this.snapshot = new UpdateService.Snapshot(
            UpdateService.State.CANCELLING,
            snapshot11.release(),
            snapshot11.downloaded(),
            "Cancelling update",
            snapshot11.cached(),
            snapshot11.installable(),
            snapshot11.checkedAt(),
            snapshot11.installedNotice()
         );
         this.worker
            .execute(
               () -> {
                  try {
                     this.store.locked(() -> {
                        this.store.cancelStaged();
                        return null;
                     });
                     boolean flag7 = this.installable();
                     this.deliver(
                        l8,
                        () -> this.snapshot = new UpdateService.Snapshot(
                           snapshot11.release() != null && this.safeNewer(snapshot11.release()) ? UpdateService.State.AVAILABLE : UpdateService.State.CURRENT,
                           snapshot11.release(),
                           0L,
                           "Update cancelled. The installed mod is unchanged.",
                           snapshot11.cached(),
                           flag7,
                           snapshot11.checkedAt(),
                           snapshot11.installedNotice()
                        )
                     );
                  } catch (Exception e9) {
                     this.log.accept("Update cancellation failed; queued approval could not be removed", e9);
                     this.deliver(
                        l8,
                        () -> this.snapshot = new UpdateService.Snapshot(
                           UpdateService.State.ERROR,
                           snapshot11.release(),
                           0L,
                           "Could not remove queued approval. Inspect the update folder before the next configured launch.",
                           snapshot11.cached(),
                           false,
                           snapshot11.checkedAt(),
                           snapshot11.installedNotice()
                        )
                     );
                  }
               }
            );
      }
   }

   private boolean installable() {
      try {
         return this.leaseReady && !this.host.platform().equals("other") && this.store.installable();
      } catch (IOException e10) {
         return false;
      }
   }

   public void launchInstaller(byte[] bs7, Path path2) throws IOException {
      this.store.launchInstaller(bs7, path2, this.host.loaderVersion());
   }

   private boolean safeNewer(UpdateManifest.Release release8) {
      try {
         return newer(this.identity, release8);
      } catch (IOException e11) {
         return false;
      }
   }

   private void deliver(long l9, Runnable task) {
      this.callbacks.execute(() -> {
         if (!this.closed && this.generation.get() == l9) {
            task.run();
         }
      });
   }

   static ThreadFactory threads(String text3) {
      AtomicLong atomicLong = new AtomicLong();
      return arg2 -> {
         Thread thread = new Thread(arg2, text3 + "-" + atomicLong.incrementAndGet());
         thread.setDaemon(true);
         return thread;
      };
   }

   @Override
   public synchronized void close() {
      this.closed = true;
      this.generation.incrementAndGet();
      this.token.cancel();
      this.worker.shutdownNow();
      this.transport.close();
   }

   public record Snapshot(
      UpdateService.State state,
      UpdateManifest.Release release,
      long downloaded,
      String message,
      boolean cached,
      boolean installable,
      long checkedAt,
      String installedNotice
   ) {
      public boolean busy() {
         return this.state == UpdateService.State.STARTING
            || this.state == UpdateService.State.CHECKING
            || this.state == UpdateService.State.DOWNLOADING
            || this.state == UpdateService.State.CANCELLING;
      }
   }

   public static enum State {
      STARTING,
      CHECKING,
      CURRENT,
      AVAILABLE,
      DOWNLOADING,
      READY,
      QUEUED,
      CANCELLING,
      ERROR;
   }
}
