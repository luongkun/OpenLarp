package com.larpclient;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest.Builder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

public final class CloudRequestContext {
   private final String text;
   private final String text2;
   private final String text3;

   public CloudRequestContext(String text4, String text5, String text6) {
      if (text4 != null
         && text4.matches("[a-fA-F0-9]{64}")
         && text5 != null
         && text5.matches("[A-Za-z0-9_-]{8,128}")
         && text6 != null
         && text6.matches("[A-Za-z0-9_]{3,16}")) {
         this.text = text4;
         this.text2 = text5;
         this.text3 = text6;
      } else {
         throw new AuthException(401, "UNAUTHENTICATED");
      }
   }

   void authorize(Builder builder) {
      builder.header("Authorization", "Bearer " + this.text).header("x-larp-hwid", this.text2).header("x-minecraft-username", this.text3);
   }

   void sign(Builder builder2, String text7, URI uRI, byte[] bs) {
      this.authorize(builder2);

      try {
         String text8 = Long.toString(System.currentTimeMillis() / 1000L);
         String text9 = DeviceIdentityStore.randomNonce();
         String text10 = String.join(
            "\n",
            "larp-api-v1",
            text7.toUpperCase(Locale.ROOT),
            uRI.getRawPath() + (uRI.getRawQuery() == null ? "" : "?" + uRI.getRawQuery()),
            DeviceIdentityStore.hash(this.text),
            this.text2,
            this.text3.toLowerCase(Locale.ROOT),
            HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bs)),
            text8,
            text9
         );
         builder2.header("x-larp-timestamp", text8).header("x-larp-nonce", text9).header("x-larp-signature", DeviceIdentityStore.getDeviceIdentityStore().sign(text10));
      } catch (GeneralSecurityException | IOException e) {
         throw new AuthException(401, "UNAUTHENTICATED");
      }
   }

   public String hwidHash() {
      return sha256(this.text, this.text3);
   }

   public static String sha256(String text11, String text12) {
      try {
         return HexFormat.of()
            .formatHex(MessageDigest.getInstance("SHA-256").digest((text11 + ":" + text12.toLowerCase(Locale.ROOT)).getBytes(StandardCharsets.UTF_8)));
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         throw new IllegalStateException(noSuchAlgorithmException);
      }
   }

   @Override
   public String toString() {
      return "PlatformAuth[redacted]";
   }
}
