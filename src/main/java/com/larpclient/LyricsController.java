package com.larpclient;

import java.io.IOException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public final class LyricsController implements AutoCloseable {
   private final DesktopMediaPlatform desktopMediaPlatform;
   private final LyricsLookupClient lyricsLookupClient;
   private final ScheduledExecutorService scheduledExecutorService;
   private final LinkedHashMap<String, LyricsController.ValueExpires> valueExpiresByString = new LinkedHashMap<>(16, 0.75F, true);
   private volatile LyricsController.Snapshot snapshot = new LyricsController.Snapshot(null, null, "Looking for Spotify desktop…");
   private volatile boolean flag;
   private volatile CompletableFuture<LyricsResult> completableFuture;
   private String text;
   private long longValue;
   private static LyricsController lyricsController;
   private static final Set<Object> OBJECT_SET = Collections.newSetFromMap(new IdentityHashMap<>());

   public LyricsController() {
      this(DesktopMediaPlatform.getDesktopMediaPlatform(), new LyricsLookupClient(), 750L);
   }

   LyricsController(DesktopMediaPlatform desktopMediaPlatform2, LyricsLookupClient lyricsLookupClient2, long l) {
      this.desktopMediaPlatform = desktopMediaPlatform2;
      this.lyricsLookupClient = lyricsLookupClient2;
      this.scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(arg -> {
         Thread thread = new Thread(arg, "Larp Spotify lyrics");
         thread.setDaemon(true);
         return thread;
      });
      this.scheduledExecutorService.scheduleWithFixedDelay(this::poll, 0L, l, TimeUnit.MILLISECONDS);
   }

   public LyricsController.Snapshot getSnapshot() {
      return this.snapshot;
   }

   public static synchronized LyricsController acquire(Object obj) {
      if (lyricsController == null) {
         lyricsController = new LyricsController();
      }

      OBJECT_SET.add(obj);
      return lyricsController;
   }

   public static synchronized void release(Object obj2) {
      if (OBJECT_SET.remove(obj2) && OBJECT_SET.isEmpty() && lyricsController != null) {
         lyricsController.close();
         lyricsController = null;
      }
   }

   private void poll() {
      if (!this.flag) {
         try {
            long l2 = System.nanoTime();
            if (this.completableFuture != null && this.completableFuture.isDone()) {
               LyricsResult lyricsResult = this.completableFuture.join();
               long l3 = Math.min(lyricsResult.retryAfterSeconds(), 31536000L);
               long l4 = TimeUnit.SECONDS.toNanos(l3);
               long l5 = l3 > 0L ? ThreadLocalRandom.current().nextLong(l4 / 4L + 1L) : 0L;
               long l6 = l3 > 0L ? l2 + l4 + l5 : Long.MAX_VALUE;
               this.valueExpiresByString.put(this.text, new LyricsController.ValueExpires(lyricsResult, l6));
               if (this.valueExpiresByString.size() > 16) {
                  this.valueExpiresByString.remove(this.valueExpiresByString.keySet().iterator().next());
               }

               if (lyricsResult.status().startsWith("Lyrics lookup rate limited") || lyricsResult.status().startsWith("Lyrics provider busy; retrying shortly")) {
                  this.longValue = l6;
               }

               this.completableFuture = null;
            }

            MediaSessionMetadata mediaSessionMetadata = this.desktopMediaPlatform.read();
            if (this.flag) {
               return;
            }

            if (mediaSessionMetadata == null) {
               this.announce(new LyricsController.Snapshot(null, null, "Open Spotify desktop and play a song"));
               return;
            }

            String text3 = mediaSessionMetadata.key();
            LyricsController.ValueExpires valueExpires = this.valueExpiresByString.get(text3);
            if (valueExpires != null && valueExpires.expires != Long.MAX_VALUE && l2 >= valueExpires.expires) {
               this.valueExpiresByString.remove(text3);
               valueExpires = null;
            }

            if (valueExpires == null && this.completableFuture == null && l2 >= this.longValue) {
               this.text = text3;
               this.completableFuture = this.lyricsLookupClient.lookup(mediaSessionMetadata);
               this.longValue = l2 + TimeUnit.SECONDS.toNanos(1L);
            }

            LyricsResult lyricsResult2 = valueExpires == null ? null : valueExpires.value;
            String text2 = valueExpires == null ? "Looking up lyrics…" : lyricsResult2.status();
            if (!mediaSessionMetadata.playing()) {
               text2 = "Spotify paused: " + text2;
            }

            this.announce(new LyricsController.Snapshot(mediaSessionMetadata, lyricsResult2, text2));
         } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
         } catch (Exception e2) {
            if (!this.flag) {
               this.announce(new LyricsController.Snapshot(null, null, e2 instanceof IOException ? e2.getMessage() : "Spotify lyrics unavailable"));
            }
         }
      }
   }

   private void announce(LyricsController.Snapshot snapshot2) {
      if (!this.flag) {
         if (!this.snapshot.status.equals(snapshot2.status)) {
            ClientLog.info("WorldLyrics", "{}", snapshot2.status);
         }

         this.snapshot = snapshot2;
      }
   }

   @Override
   public void close() {
      this.flag = true;
      this.scheduledExecutorService.shutdownNow();
      CompletableFuture future = this.completableFuture;
      if (future != null) {
         future.cancel(true);
      }

      this.desktopMediaPlatform.close();
      this.lyricsLookupClient.close();
      this.snapshot = new LyricsController.Snapshot(null, null, "Spotify lyrics stopped");
   }

   public record Snapshot(MediaSessionMetadata playback, LyricsResult lyrics, String status) {
   }

   private record ValueExpires(LyricsResult value, long expires) {
   }
}
