package com.larp.updater;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;

public final class UpdateManifest {
   public static final int MAX_DOCUMENT_BYTES = 131072;
   public static final long MAX_ARTIFACT_BYTES = 134217728L;
   private static final long MAX_INTEGER = 9007199254740991L;
   private static final String AUTHORITY_DOMAIN = "Larp update keys v1\n";
   private static final String RELEASE_DOMAIN = "Larp release v1\n";

   private UpdateManifest() {
   }

   public static UpdateManifest.Verified verify(byte[] bs, byte[] bs2, Identity identity2, Host host2, Instant instant, long l, long l2) throws IOException {
      Objects.requireNonNull(identity2);
      Objects.requireNonNull(host2);
      Objects.requireNonNull(instant);
      if (l >= 0L && l2 >= 0L) {
         JsonObject json = StrictJson.object(bs2);
         StrictJson.fields(json, "schema", "keys");
         schema(json);
         Map map = keys(StrictJson.child(json, "keys"));
         JsonObject json2 = StrictJson.object(bs);
         StrictJson.fields(json2, "authority", "release");
         JsonObject json3 = signed(StrictJson.child(json2, "authority"), map, "Larp update keys v1\n");
         StrictJson.fields(json3, "schema", "type", "version", "issuedAt", "expiresAt", "keys");
         schema(json3);
         if (!StrictJson.string(json3, "type", 32).equals("release-keys")) {
            throw StrictJson.fail("Wrong authority type");
         } else {
            long l3 = StrictJson.number(json3, "version", 1L, 9007199254740991L);
            if (l3 < l) {
               throw StrictJson.fail("Release authority rollback");
            } else {
               long l4 = StrictJson.number(json3, "issuedAt", 1L, 9007199254740991L);
               long l5 = StrictJson.number(json3, "expiresAt", 1L, 9007199254740991L);
               time(l4, l5, instant.getEpochSecond(), 31622400L);
               Map map2 = keys(StrictJson.child(json3, "keys"));
               JsonObject json4 = signed(StrictJson.child(json2, "release"), map2, "Larp release v1\n");
               UpdateManifest.Release release2 = release(json4);
               time(release2.issuedAt(), release2.expiresAt(), instant.getEpochSecond(), 2678400L);
               if (release2.issuedAt() < l4 || release2.expiresAt() > l5) {
                  throw StrictJson.fail("Release outside authority validity");
               } else if (!identity2.sameStream(release2.identity())) {
                  throw StrictJson.fail("Update stream mismatch");
               } else if (!release2.supports(host2)) {
                  throw StrictJson.fail("Unsupported update host");
               } else if (release2.sequence() < l2) {
                  throw StrictJson.fail("Release sequence rollback");
               } else {
                  return new UpdateManifest.Verified(release2, l3);
               }
            }
         }
      } else {
         throw StrictJson.fail("Invalid rollback floor");
      }
   }

   private static UpdateManifest.Release release(JsonObject json5) throws IOException {
      StrictJson.fields(
         json5,
         "schema",
         "releaseId",
         "buildId",
         "sequence",
         "product",
         "edition",
         "minecraft",
         "loader",
         "channel",
         "flavor",
         "version",
         "minimumLoader",
         "minimumJava",
         "platforms",
         "artifactId",
         "sha256",
         "size",
         "issuedAt",
         "expiresAt",
         "sourceRevision",
         "title",
         "summary",
         "notes"
      );
      schema(json5);
      Identity identity3 = Identity.checked(
         StrictJson.identifier(json5, "product"),
         StrictJson.identifier(json5, "edition"),
         StrictJson.identifier(json5, "minecraft"),
         StrictJson.identifier(json5, "loader"),
         StrictJson.identifier(json5, "channel"),
         StrictJson.identifier(json5, "flavor"),
         StrictJson.string(json5, "version", 128),
         StrictJson.identifier(json5, "buildId")
      );
      String text2 = StrictJson.string(json5, "minimumLoader", 128);

      try {
         Version.parse(text2);
      } catch (VersionParsingException versionParsingException) {
         throw StrictJson.fail("Invalid minimum loader");
      }

      if (!text2.matches("[0-9]+(?:\\.[0-9]+){1,3}(?:[-+][A-Za-z0-9.-]+)?")) {
         throw StrictJson.fail("Invalid minimum loader");
      } else {
         List list2 = strings(json5, "platforms", 2, 32, true);
         if (!list2.isEmpty()
            && new HashSet(list2).size() == list2.size()
            && Set.of("any", "linux-x64", "windows-x64").containsAll(list2)
            && (!list2.contains("any") || list2.size() == 1)
            && (!identity3.flavor().equals("protected") || !list2.contains("any"))) {
            String text3 = StrictJson.string(json5, "sha256", 64);
            if (!text3.matches("[0-9a-f]{64}")) {
               throw StrictJson.fail("Invalid artifact digest");
            } else {
               return new UpdateManifest.Release(
                  StrictJson.identifier(json5, "releaseId"),
                  identity3.buildId(),
                  StrictJson.number(json5, "sequence", 1L, 9007199254740991L),
                  identity3.product(),
                  identity3.edition(),
                  identity3.minecraft(),
                  identity3.loader(),
                  identity3.channel(),
                  identity3.flavor(),
                  identity3.version(),
                  text2,
                  (int)StrictJson.number(json5, "minimumJava", 21L, 99L),
                  list2,
                  StrictJson.identifier(json5, "artifactId"),
                  text3,
                  StrictJson.number(json5, "size", 1L, 134217728L),
                  StrictJson.number(json5, "issuedAt", 1L, 9007199254740991L),
                  StrictJson.number(json5, "expiresAt", 1L, 9007199254740991L),
                  StrictJson.identifier(json5, "sourceRevision"),
                  text(json5, "title", 120, true),
                  text(json5, "summary", 1000, false),
                  strings(json5, "notes", 32, 2000, false)
               );
            }
         } else {
            throw StrictJson.fail("Invalid release platforms");
         }
      }
   }

   private static List<String> strings(JsonObject json6, String text4, int i, int i2, boolean flag) throws IOException {
      JsonElement json7 = json6.get(text4);
      if (json7 != null && json7.isJsonArray() && json7.getAsJsonArray().size() <= i) {
         ArrayList list3 = new ArrayList();

         for (JsonElement json8 : json7.getAsJsonArray()) {
            JsonObject json9 = new JsonObject();
            json9.add(text4, json8);
            list3.add(text(json9, text4, i2, flag));
         }

         return List.copyOf(list3);
      } else {
         throw StrictJson.fail("Invalid list: " + text4);
      }
   }

   private static String text(JsonObject json10, String text5, int i3, boolean flag2) throws IOException {
      String text6 = StrictJson.string(json10, text5, i3);

      for (int i4 = 0; i4 < text6.length(); i4++) {
         char c = text6.charAt(i4);
         if (c < ' ' && (flag2 || c != '\n' && c != '\t') || c == 127 || c >= 8234 && c <= 8238 || c >= 8294 && c <= 8297) {
            throw StrictJson.fail("Unsafe display text");
         }
      }

      if (flag2 && text6.isBlank()) {
         throw StrictJson.fail("Empty display text");
      } else {
         return text6;
      }
   }

   private static void schema(JsonObject json11) throws IOException {
      StrictJson.number(json11, "schema", 1L, 1L);
   }

   private static void time(long l6, long l7, long l8, long l9) throws IOException {
      if (l6 > l8 + 300L || l7 <= l8 || l7 <= l6 || l7 - l6 > l9) {
         throw StrictJson.fail("Invalid metadata validity period");
      }
   }

   private static JsonObject signed(JsonObject json12, Map<String, PublicKey> map3, String text7) throws IOException {
      StrictJson.fields(json12, "payload", "keyId", "signature");
      String text8 = StrictJson.identifier(json12, "keyId");
      PublicKey publicKey = map3.get(text8);
      if (publicKey == null) {
         throw StrictJson.fail("Untrusted signing key");
      } else {
         byte[] bs3 = decode(StrictJson.string(json12, "payload", 131072), 131072);
         byte[] bs4 = decode(StrictJson.string(json12, "signature", 86), 64);
         if (bs4.length != 64) {
            throw StrictJson.fail("Invalid signature length");
         } else {
            try {
               Signature signature2 = Signature.getInstance("Ed25519");
               signature2.initVerify(publicKey);
               signature2.update(text7.getBytes(StandardCharsets.UTF_8));
               signature2.update(bs3);
               if (!signature2.verify(bs4)) {
                  throw StrictJson.fail("Invalid update signature");
               }
            } catch (GeneralSecurityException generalSecurityException) {
               throw new IOException("Unable to verify update signature", generalSecurityException);
            }

            return StrictJson.object(bs3);
         }
      }
   }

   private static Map<String, PublicKey> keys(JsonObject json13) throws IOException {
      if (json13.size() >= 1 && json13.size() <= 8) {
         LinkedHashMap map4 = new LinkedHashMap();
         HashSet set = new HashSet();

         for (String text9 : json13.keySet()) {
            if (!StrictJson.IDENTIFIER.matcher(text9).matches()) {
               throw StrictJson.fail("Invalid signing key identifier");
            }

            String text10 = StrictJson.string(json13, text9, 128);
            if (!set.add(text10)) {
               throw StrictJson.fail("Repeated signing key");
            }

            byte[] bs5 = decode(text10, 64);
            if (bs5.length != 44 || !HexFormat.of().formatHex(Arrays.copyOf(bs5, 12)).equals("302a300506032b6570032100")) {
               throw StrictJson.fail("Invalid Ed25519 key encoding");
            }

            try {
               PublicKey publicKey2 = KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(bs5));
               if (!Arrays.equals(publicKey2.getEncoded(), bs5)) {
                  throw StrictJson.fail("Noncanonical public key");
               }

               map4.put(text9, publicKey2);
            } catch (GeneralSecurityException generalSecurityException2) {
               throw new IOException("Invalid signing key", generalSecurityException2);
            }
         }

         return Map.copyOf(map4);
      } else {
         throw StrictJson.fail("Invalid key count");
      }
   }

   private static byte[] decode(String text11, int i5) throws IOException {
      if (!text11.isEmpty() && text11.matches("[A-Za-z0-9_-]+")) {
         try {
            byte[] bs6 = Base64.getUrlDecoder().decode(text11);
            if (bs6.length <= i5 && Base64.getUrlEncoder().withoutPadding().encodeToString(bs6).equals(text11)) {
               return bs6;
            } else {
               throw StrictJson.fail("Noncanonical base64url encoding");
            }
         } catch (IllegalArgumentException e) {
            throw StrictJson.fail("Invalid base64url encoding");
         }
      } else {
         throw StrictJson.fail("Invalid base64url encoding");
      }
   }

   public record Release(
      String releaseId,
      String buildId,
      long sequence,
      String product,
      String edition,
      String minecraft,
      String loader,
      String channel,
      String flavor,
      String version,
      String minimumLoader,
      int minimumJava,
      List<String> platforms,
      String artifactId,
      String sha256,
      long size,
      long issuedAt,
      long expiresAt,
      String sourceRevision,
      String title,
      String summary,
      List<String> notes
   ) {
      public Release(
         String releaseId,
         String buildId,
         long sequence,
         String product,
         String edition,
         String minecraft,
         String loader,
         String channel,
         String flavor,
         String version,
         String minimumLoader,
         int minimumJava,
         List<String> platforms,
         String artifactId,
         String sha256,
         long size,
         long issuedAt,
         long expiresAt,
         String sourceRevision,
         String title,
         String summary,
         List<String> notes
      ) {
         platforms = List.copyOf(platforms);
         notes = List.copyOf(notes);
         this.releaseId = releaseId;
         this.buildId = buildId;
         this.sequence = sequence;
         this.product = product;
         this.edition = edition;
         this.minecraft = minecraft;
         this.loader = loader;
         this.channel = channel;
         this.flavor = flavor;
         this.version = version;
         this.minimumLoader = minimumLoader;
         this.minimumJava = minimumJava;
         this.platforms = platforms;
         this.artifactId = artifactId;
         this.sha256 = sha256;
         this.size = size;
         this.issuedAt = issuedAt;
         this.expiresAt = expiresAt;
         this.sourceRevision = sourceRevision;
         this.title = title;
         this.summary = summary;
         this.notes = notes;
      }

      public Identity identity() {
         return new Identity(this.product, this.edition, this.minecraft, this.loader, this.channel, this.flavor, this.version, this.buildId);
      }

      public boolean supports(Host host3) {
         if (host3.javaVersion() >= this.minimumJava && (this.platforms.contains("any") || this.platforms.contains(host3.platform()))) {
            try {
               return Version.parse(host3.loaderVersion()).compareTo(Version.parse(this.minimumLoader)) >= 0;
            } catch (VersionParsingException versionParsingException2) {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public record Verified(UpdateManifest.Release release, long authorityVersion) {
   }
}
