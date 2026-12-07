package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;

public final class AuthorizationClaims {
   public static final long LONG_VALUE = 600L;

   private AuthorizationClaims() {
   }

   public static AuthorizationClaims.Snapshot2 activate(boolean flag, String text, String text2, String text3, DeviceIdentityStore deviceIdentityStore, long l) throws IOException {
      return activateWithKey(flag, text, text2, text3, deviceIdentityStore, l, "0e8633f26d06a469a14f459ebd12f370");
   }

   static AuthorizationClaims.Snapshot2 activateWithKey(boolean flag2, String text4, String text5, String text6, DeviceIdentityStore deviceIdentityStore2, long l2, String text7) throws IOException {
      if (!text7.isEmpty() && !text7.matches("[a-f0-9]{32}")) {
         throw new IOException("Invalid protected release identifier");
      } else {
         String text8 = flag2 ? "activate" : "session";
         String text9 = DeviceIdentityStore.randomNonce();
         JsonObject json2 = AuthHttpExchange.activationRequest(flag2 ? "key" : "token", text4, text5, text6);
         json2.addProperty("protectionVersion", text7.isEmpty() ? 1 : 2);
         if (!text7.isEmpty()) {
            json2.addProperty("release", text7);
         }

         json2.addProperty("challenge", text9);
         json2.addProperty("deviceKey", deviceIdentityStore2.publicKey());
         json2.addProperty("timestamp", l2);
         String text10 = signingPayload(text8, text4, text5, text6, text9, deviceIdentityStore2.publicKey(), l2, text7);
         json2.addProperty("deviceSignature", deviceIdentityStore2.sign(text10));
         return new AuthorizationClaims.Snapshot2(json2, text9, deviceIdentityStore2.fingerprint(), text8, text5, text6, text7);
      }
   }

   static String signingPayloadV1(String text11, String text12, String text13, String text14, String text15, String text16, long l3) {
      return signingPayload(text11, text12, text13, text14, text15, text16, l3, "");
   }

   static String signingPayload(String text17, String text18, String text19, String text20, String text21, String text22, long l4, String text23) {
      String text24 = String.join(
         "\n",
         text23.isEmpty() ? "larp-auth-v1" : "larp-auth-v2",
         text17,
         DeviceIdentityStore.hash(text18),
         text19,
         text20.toLowerCase(Locale.ROOT),
         text21,
         text22,
         Long.toString(l4)
      );
      return text23.isEmpty() ? text24 : text24 + "\n" + text23;
   }

   public static AuthorizationClaims.Snapshot verifyGrant(AuthHttpExchange.Snapshot snapshot, AuthorizationClaims.Snapshot2 snapshot2, String text25, long l5, long l6) throws IOException {
      return verify(snapshot.grant(), snapshot2, text25, l5, l6, trustedKeys());
   }

   static AuthorizationClaims.Snapshot verify(String text26, AuthorizationClaims.Snapshot2 snapshot22, String text27, long l7, long l8, Map<String, PublicKey> map) throws IOException {
      try {
         if (text26.length() > 4096) {
            throw new GeneralSecurityException();
         } else {
            String[] texts = text26.split("\\.", -1);
            if (texts.length == 3 && texts[0].matches("[A-Za-z0-9_-]{1,32}")) {
               PublicKey publicKey2 = map.get(texts[0]);
               if (publicKey2 == null) {
                  throw new GeneralSecurityException();
               } else {
                  Signature signature = Signature.getInstance("Ed25519");
                  signature.initVerify(publicKey2);
                  signature.update((texts[0] + "." + texts[1]).getBytes(StandardCharsets.UTF_8));
                  if (!signature.verify(DeviceIdentityStore.decode(texts[2]))) {
                     throw new GeneralSecurityException();
                  } else {
                     JsonObject json3 = JsonParser.parseString(new String(DeviceIdentityStore.decode(texts[1]), StandardCharsets.UTF_8)).getAsJsonObject();
                     long l9 = requireLong(json3, "iat");
                     long l10 = requireLong(json3, "exp");
                     if (l9 <= l7 + 30L
                        && l9 >= l7 - 60L
                        && l10 > l7
                        && l10 > l9
                        && l10 - l9 <= 600L
                        && requireString(json3, "iss").equals("https://larpclient.com")
                        && requireString(json3, "aud").equals("larp-client")
                        && !requireString(json3, "sub").isBlank()
                        && requireString(json3, "operation").equals(snapshot22.operation())
                        && requireString(json3, "challenge").equals(snapshot22.challenge())
                        && requireString(json3, "device").equals(snapshot22.device())
                        && requireString(json3, "hwid").equals(snapshot22.hwid())
                        && requireString(json3, "player").equalsIgnoreCase(snapshot22.player())
                        && text27.matches("[a-f0-9]{64}")
                        && requireString(json3, "tokenHash").equals(DeviceIdentityStore.hash(text27))) {
                        if (!snapshot22.release().isEmpty()
                           && (!requireString(json3, "release").equals(snapshot22.release()) || !requireString(json3, "codeKey").matches("[a-f0-9]{32}"))) {
                           throw new GeneralSecurityException();
                        } else {
                           long l11 = Math.min(l10 - l7, 600L);
                           return new AuthorizationClaims.Snapshot(snapshot22.player(), DeviceIdentityStore.hash(text27), l10, l8 + l11 * 1000000000L);
                        }
                     } else {
                        throw new GeneralSecurityException();
                     }
                  }
               }
            } else {
               throw new GeneralSecurityException();
            }
         }
      } catch (GeneralSecurityException | RuntimeException e) {
         throw new IOException("Invalid signed authorization; update the client or retry activation", e);
      }
   }

   private static String requireString(JsonObject json4, String text28) {
      JsonElement json5 = json4.get(text28);
      if (json5 != null && json5.isJsonPrimitive() && json5.getAsJsonPrimitive().isString()) {
         return json5.getAsString();
      } else {
         throw new IllegalArgumentException();
      }
   }

   private static long requireLong(JsonObject json6, String text29) {
      JsonElement json7 = json6.get(text29);
      if (json7 != null && json7.isJsonPrimitive() && json7.getAsJsonPrimitive().isNumber() && json7.getAsString().matches("[0-9]{1,12}")) {
         return json7.getAsLong();
      } else {
         throw new IllegalArgumentException();
      }
   }

   private static Map<String, PublicKey> trustedKeys() {
      return AuthorizationClaims.TrustStore.PUBLIC_KEY_BY_STRING;
   }

   public record Snapshot(String player, String tokenHash, long expiresAt, long deadlineNanos) {
      public boolean active(long l12, long l13, String text30) {
         return l12 < this.expiresAt && l13 - this.deadlineNanos < 0L && this.player.equalsIgnoreCase(text30);
      }
   }

   public record Snapshot2(JsonObject body, String challenge, String device, String operation, String hwid, String player, String release) {
      public Snapshot2(JsonObject json8, String text31, String text32, String text33, String text34, String text35) {
         this(json8, text31, text32, text33, text34, text35, "");
      }
   }

   private static final class TrustStore {
      static final Map<String, PublicKey> PUBLIC_KEY_BY_STRING = trustedKeys();

      static Map<String, PublicKey> trustedKeys() {
         try {
            Map map3;
            try (InputStream inputStream = AuthorizationClaims.class.getResourceAsStream("/assets/larp-client/auth/trust.json")) {
               if (inputStream == null) {
                  throw new IOException("Missing authorization trust keys");
               }

               JsonObject json9 = JsonParser.parseString(new String(inputStream.readNBytes(8192), StandardCharsets.UTF_8)).getAsJsonObject();
               HashMap map2 = new HashMap();
               KeyFactory keyFactory = KeyFactory.getInstance("Ed25519");

               for (Entry entry : json9.entrySet()) {
                  map2.put(
                     (String)entry.getKey(),
                     keyFactory.generatePublic(new X509EncodedKeySpec(DeviceIdentityStore.decode(((JsonElement)entry.getValue()).getAsString())))
                  );
               }

               map3 = Map.copyOf(map2);
            }

            return map3;
         } catch (GeneralSecurityException | RuntimeException | IOException e2) {
            throw new IllegalStateException("Authorization trust unavailable", e2);
         }
      }
   }
}
