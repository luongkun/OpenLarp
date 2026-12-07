package com.larpclient.account;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.util.UndashedUuid;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

public final class TokenLogin {
   static final URI PROFILE = URI.create("https://api.minecraftservices.com/minecraft/profile");
   static final String KIND = "larpToken";
   public static final int MAX_LENGTH = 8192;

   private TokenLogin() {
   }

   public static String normalize(String text) {
      String text2 = text == null ? "" : text.strip();
      if (text2.regionMatches(true, 0, "Authorization:", 0, 14)) {
         text2 = text2.substring(14).strip();
      }

      if (text2.regionMatches(true, 0, "Bearer ", 0, 7)) {
         text2 = text2.substring(7).strip();
      }

      if (text2.length() >= 2 && text2.startsWith("\"") && text2.endsWith("\"")) {
         text2 = text2.substring(1, text2.length() - 1).strip();
      }

      if (text2.isEmpty()) {
         throw new IllegalArgumentException("Paste a Minecraft access token first.");
      } else if (text2.length() >= 32 && text2.length() <= 8192 && text2.matches("[A-Za-z0-9._~+/=-]+")) {
         return text2;
      } else {
         throw new IllegalArgumentException("That does not look like a Minecraft access token.");
      }
   }

   public static Instant expiry(String text3) {
      String[] texts = text3.split("\\.", -1);
      if (texts.length != 3) {
         return null;
      } else {
         try {
            JsonObject json2 = JsonParser.parseString(new String(Base64.getUrlDecoder().decode(texts[1]), StandardCharsets.UTF_8)).getAsJsonObject();
            return json2.has("exp") && json2.get("exp").isJsonPrimitive() ? Instant.ofEpochSecond(json2.get("exp").getAsLong()) : null;
         } catch (RuntimeException e) {
            return null;
         }
      }
   }

   static JsonObject state(String text4, Instant instant) {
      JsonObject json3 = new JsonObject();
      json3.addProperty("accessToken", text4);
      if (instant != null) {
         json3.addProperty("expiresAt", instant.getEpochSecond());
      }

      JsonObject json4 = new JsonObject();
      json4.add("larpToken", json3);
      return json4;
   }

   public static boolean saved(JsonObject json5) {
      return json5.has("larpToken") && json5.get("larpToken").isJsonObject();
   }

   static String token(JsonObject json6) {
      return json6.getAsJsonObject("larpToken").get("accessToken").getAsString();
   }

   public static Instant expiresAt(JsonObject json7) {
      if (!saved(json7)) {
         return null;
      } else {
         JsonObject json8 = json7.getAsJsonObject("larpToken");
         return json8.has("expiresAt") ? Instant.ofEpochSecond(json8.get("expiresAt").getAsLong()) : null;
      }
   }

   static TokenLogin.Profile profile(String text5, Proxy proxy) throws IOException {
      HttpURLConnection httpURLConnection = (HttpURLConnection)PROFILE.toURL().openConnection(proxy);
      httpURLConnection.setConnectTimeout(10000);
      httpURLConnection.setReadTimeout(15000);
      httpURLConnection.setInstanceFollowRedirects(false);
      httpURLConnection.setUseCaches(false);
      httpURLConnection.setRequestProperty("Authorization", "Bearer " + text5);
      httpURLConnection.setRequestProperty("Accept", "application/json");

      TokenLogin.Profile profile2;
      try {
         int i = httpURLConnection.getResponseCode();
         if (i == 401 || i == 403) {
            throw new AccountVault.Failure("Minecraft rejected this token. It may have expired; get a new one and try again.");
         }

         if (i == 404) {
            throw new AccountVault.Failure("This token's account does not own Minecraft: Java Edition or has no profile yet.");
         }

         if (i == 429) {
            throw new AccountVault.Failure("Minecraft is limiting token checks. Wait a minute and retry.");
         }

         if (i != 200) {
            throw new AccountVault.Failure("Minecraft could not check this token right now (HTTP " + i + "). Retry later.");
         }

         byte[] bs;
         try (InputStream inputStream = httpURLConnection.getInputStream()) {
            bs = inputStream.readNBytes(262144);
         }

         JsonObject json9 = JsonParser.parseString(new String(bs, StandardCharsets.UTF_8)).getAsJsonObject();
         UUID uuid = UndashedUuid.fromStringLenient(json9.get("id").getAsString());
         String text6 = json9.get("name").getAsString();
         if (!text6.matches("[A-Za-z0-9_]{1,16}")) {
            throw new AccountVault.Failure("Minecraft returned an unexpected account name for this token.");
         }

         profile2 = new TokenLogin.Profile(uuid, text6);
      } catch (AccountVault.Failure failure) {
         throw failure;
      } catch (RuntimeException | IOException e2) {
         throw new AccountVault.Failure("Could not reach Minecraft to check the token. Check your connection and retry.");
      } finally {
         httpURLConnection.disconnect();
      }

      return profile2;
   }

   public record Profile(UUID id, String name) {
   }
}
