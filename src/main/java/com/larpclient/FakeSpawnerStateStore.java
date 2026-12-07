package com.larpclient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class FakeSpawnerStateStore {
   private FakeSpawnerStateStore() {
   }

   public static JsonObject read(Path path) throws IOException {
      if (!Files.exists(path)) {
         return new JsonObject();
      } else {
         try {
            return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
         } catch (RuntimeException e) {
            Path path2 = path.resolveSibling(path.getFileName() + ".invalid-" + System.currentTimeMillis());
            Files.copy(path, path2);
            ClientLog.error("FakeSpawner", "Malformed JSON preserved at " + path2 + "; recovering empty state", e);
            return new JsonObject();
         }
      }
   }

   public static void write(Path path3, String text) throws IOException {
      Files.createDirectories(path3.getParent());
      Path path4 = Files.createTempFile(path3.getParent(), "spawner-", ".tmp");

      try {
         Files.writeString(path4, text);

         try {
            Files.move(path4, path3, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
            Files.move(path4, path3, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(path4);
      }
   }
}
