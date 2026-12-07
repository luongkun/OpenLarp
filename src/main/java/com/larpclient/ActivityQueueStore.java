package com.larpclient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ActivityQueueStore implements AutoCloseable {
   private final Path path;
   private final Consumer<String> consumer;
   private final ExecutorService executorService = Executors.newSingleThreadExecutor(var0 -> new Thread(var0, "Larp-activity-IO"));
   private final AtomicReference<JsonObject> jsonObjectReference = new AtomicReference<>();
   private boolean flag;
   private boolean flag2;

   public ActivityQueueStore(Path path2, Consumer<String> consumer2) {
      this.path = path2;
      this.consumer = consumer2;
   }

   public CompletableFuture<JsonObject> getCompletableFuture() {
      return CompletableFuture.supplyAsync(() -> {
         try {
            if (!Files.exists(this.path)) {
               return null;
            } else if (Files.size(this.path) > 65536L) {
               throw new IllegalArgumentException();
            } else {
               JsonObject json = JsonParser.parseString(Files.readString(this.path)).getAsJsonObject();
               if (json.get("format").getAsInt() != 1) {
                  throw new IllegalArgumentException();
               } else {
                  return json;
               }
            }
         } catch (Exception e2) {
            this.consumer.accept("Activity queue unreadable; starting empty without replacing the damaged file");

            try {
               Files.move(this.path, this.path.resolveSibling(this.path.getFileName() + ".invalid-" + System.currentTimeMillis()));
            } catch (Exception e) {
            }

            return null;
         }
      }, this.executorService);
   }

   public <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
      return CompletableFuture.supplyAsync(supplier, this.executorService);
   }

   public synchronized void enqueue(JsonObject json2) {
      if (!this.flag2) {
         this.jsonObjectReference.set(json2.deepCopy());
         if (!this.flag) {
            this.flag = true;
            this.executorService.execute(this::writePending);
         }
      }
   }

   private void writePending() {
      while (true) {
         JsonObject json3;
         synchronized (this) {
            json3 = this.jsonObjectReference.getAndSet(null);
            if (json3 == null) {
               this.flag = false;
               return;
            }
         }

         try {
            writeAtomically(this.path, json3);
         } catch (Exception e3) {
            this.consumer.accept("Activity checkpoint failed; retaining in-memory queue until the next checkpoint");
         }
      }
   }

   public static void writeAtomically(Path path3, JsonObject json4) throws IOException {
      byte[] bs = json4.toString().getBytes(StandardCharsets.UTF_8);
      if (bs.length > 65536) {
         throw new IOException("Activity queue too large");
      } else {
         Files.createDirectories(path3.getParent());
         Path path4 = Files.createTempFile(path3.getParent(), ".activity-", ".tmp");

         try {
            try {
               Files.setPosixFilePermissions(path4, PosixFilePermissions.fromString("rw-------"));
            } catch (UnsupportedOperationException unsupportedOperationException) {
            }

            try (FileChannel fileChannel = FileChannel.open(path4, StandardOpenOption.WRITE)) {
               ByteBuffer buffer = ByteBuffer.wrap(bs);

               while (buffer.hasRemaining()) {
                  fileChannel.write(buffer);
               }

               fileChannel.force(true);
            }

            Files.move(path4, path3, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } finally {
            Files.deleteIfExists(path4);
         }
      }
   }

   @Override
   public synchronized void close() {
      this.flag2 = true;
      this.executorService.shutdown();
   }
}
