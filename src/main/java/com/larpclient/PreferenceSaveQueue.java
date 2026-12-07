package com.larpclient;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

final class PreferenceSaveQueue implements AutoCloseable {
   private final PreferenceSaveQueue.Callback callback;
   private final Map<Path, String> stringByPath = new LinkedHashMap<>();
   private final ScheduledThreadPoolExecutor scheduledThreadPoolExecutor;
   private ScheduledFuture<?> scheduledFuture;
   private volatile String text = "";
   private boolean flag;

   PreferenceSaveQueue(PreferenceSaveQueue.Callback callback2) {
      this.callback = callback2;
      this.scheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(1, arg -> {
         Thread thread = new Thread(arg, "Larp preferences");
         thread.setDaemon(true);
         return thread;
      });
      this.scheduledThreadPoolExecutor.setRemoveOnCancelPolicy(true);
      this.scheduledThreadPoolExecutor.setExecuteExistingDelayedTasksAfterShutdownPolicy(false);
   }

   synchronized void schedule(Path path, String text2) {
      if (this.flag) {
         try {
            this.callback.write(path, text2);
            ClientLog.info("Config", "Save requested after shutdown began; wrote {} directly", path.getFileName());
         } catch (RuntimeException | IOException e) {
            this.text = "Save failed while closing; see the Config log.";
            ClientLog.error("Config", "Save after shutdown failed for " + path.getFileName(), e);
         }
      } else {
         this.stringByPath.put(path, text2);
         if (this.scheduledFuture != null) {
            this.scheduledFuture.cancel(false);
         }

         this.scheduledFuture = this.scheduledThreadPoolExecutor.schedule(this::flushAll, 250L, TimeUnit.MILLISECONDS);
      }
   }

   String getLastError() {
      return this.text;
   }

   private void flushAll() {
      LinkedHashMap map;
      synchronized (this) {
         map = new LinkedHashMap<>(this.stringByPath);
         this.stringByPath.clear();
      }

      for (Entry entry : (Iterable<Entry>) (Iterable<?>) map.entrySet()) {
         try {
            this.callback.write((Path)entry.getKey(), (String)entry.getValue());
         } catch (RuntimeException | IOException e2) {
            synchronized (this) {
               this.stringByPath.putIfAbsent((Path)entry.getKey(), (String)entry.getValue());
            }

            if (this.text.isEmpty()) {
               ClientLog.error("Config", "Deferred save failed; snapshot retained for retry", e2);
            }

            this.text = "Save failed. Changes are retained for retry; see the Config log.";
         }
      }

      synchronized (this) {
         if (this.stringByPath.isEmpty()) {
            this.text = "";
         }
      }
   }

   void saveNow(Path path2, String text3) throws IOException {
      synchronized (this) {
         if (this.flag) {
            this.stringByPath.remove(path2);
            this.callback.write(path2, text3);
            return;
         }
      }

      complete(this.scheduledThreadPoolExecutor.submit(() -> {
         synchronized (this) {
            this.stringByPath.remove(path2);
         }

         this.callback.write(path2, text3);
         return null;
      }));
      synchronized (this) {
         if (this.stringByPath.isEmpty()) {
            this.text = "";
         }
      }
   }

   void close2() throws IOException {
      boolean flag2;
      synchronized (this) {
         flag2 = this.flag;
      }

      if (flag2) {
         this.flushAll();
      } else {
         complete(this.scheduledThreadPoolExecutor.submit(this::flushAll));
      }

      synchronized (this) {
         if (!this.stringByPath.isEmpty()) {
            throw new IOException(this.text);
         }
      }
   }

   private static void complete(Future<?> future) throws IOException {
      try {
         future.get();
      } catch (InterruptedException e3) {
         Thread.currentThread().interrupt();
         throw new IOException("Save interrupted", e3);
      } catch (ExecutionException executionException) {
         throw new IOException("Save failed", executionException.getCause());
      }
   }

   @Override
   public void close() throws IOException {
      try {
         this.close2();
      } finally {
         synchronized (this) {
            this.flag = true;
         }

         this.scheduledThreadPoolExecutor.shutdown();
      }
   }

   @FunctionalInterface
   interface Callback {
      void write(Path var1, String var2) throws IOException;
   }
}
