package com.larpclient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class InstallSessionStore {
   private final Path path;
   private final Path path2;

   InstallSessionStore(Path path3, Path path4) {
      this.path = path3;
      this.path2 = path4;
   }

   String token() {
      String text = readToken(this.path);
      return text.isEmpty() ? readToken(this.path2) : text;
   }

   String tokenIfChanged(String text2) {
      String text3 = readToken(this.path2);
      return text3.equals(text2) ? "" : text3;
   }

   InstallSessionStore.LocalFailureSharedFailure loadFailure(String text4, boolean flag) {
      IOException e = null;
      IOException e2 = null;

      try {
         writeToken(this.path, text4);
      } catch (IOException e4) {
         e = e4;
      }

      if (!text4.isBlank() && (flag || !Files.exists(this.path2))) {
         try {
            writeToken(this.path2, text4);
         } catch (IOException e3) {
            e2 = e3;
         }
      }

      return new InstallSessionStore.LocalFailureSharedFailure(e, e2);
   }

   private static String readToken(Path path5) {
      try {
         if (Files.size(path5) > 4096L) {
            return "";
         } else {
            JsonObject json = JsonParser.parseString(Files.readString(path5)).getAsJsonObject();
            String text5 = json.get("installToken").getAsString();
            return text5.matches("[a-f0-9]{64}") ? text5 : "";
         }
      } catch (RuntimeException | IOException e5) {
         return "";
      }
   }

   private static void writeToken(Path path6, String text6) throws IOException {
      Files.createDirectories(path6.getParent());
      DeviceIdentityStore.restrictPermissions(path6.getParent(), true);
      JsonObject json2 = new JsonObject();
      json2.addProperty("installToken", text6);
      Path path7 = Files.createTempFile(path6.getParent(), "auth-", ".tmp");

      try {
         DeviceIdentityStore.restrictPermissions(path7, false);
         Files.writeString(path7, json2.toString());

         try {
            Files.move(path7, path6, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
            Files.move(path7, path6, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(path7);
      }
   }

   record LocalFailureSharedFailure(IOException localFailure, IOException sharedFailure) {
   }
}
