package com.larpclient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HexFormat;

public final class DeviceIdentityStore {
   private final KeyPair keyPair;
   private static DeviceIdentityStore deviceIdentityStore;

   DeviceIdentityStore(KeyPair keyPair2) {
      this.keyPair = keyPair2;
   }

   public static synchronized DeviceIdentityStore getDeviceIdentityStore() throws IOException {
      if (deviceIdentityStore == null) {
         deviceIdentityStore = loadOrCreate(HardwareIdentity.PATH);
      }

      return deviceIdentityStore;
   }

   static DeviceIdentityStore loadOrCreate(Path path) throws IOException {
      try {
         Path path2 = path.resolve("identity.json");

         try {
            return load(path2);
         } catch (NoSuchFileException noSuchFileException2) {
            Files.createDirectories(path);
            restrictPermissions(path, true);

            DeviceIdentityStore deviceIdentityStore3;
            try (
               FileChannel fileChannel = FileChannel.open(path.resolve("identity.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
               FileLock fileLock = fileChannel.lock();
            ) {
               try {
                  return load(path2);
               } catch (NoSuchFileException noSuchFileException) {
                  DeviceIdentityStore deviceIdentityStore2 = new DeviceIdentityStore(KeyPairGenerator.getInstance("Ed25519").generateKeyPair());
                  JsonObject json2 = new JsonObject();
                  json2.addProperty("publicKey", deviceIdentityStore2.publicKey());
                  json2.addProperty("privateKey", encode(deviceIdentityStore2.keyPair.getPrivate().getEncoded()));
                  Path path3 = Files.createTempFile(path, "identity-", ".tmp");

                  try {
                     restrictPermissions(path3, false);
                     Files.writeString(path3, json2.toString());

                     try {
                        Files.move(path3, path2, StandardCopyOption.ATOMIC_MOVE);
                     } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                        Files.move(path3, path2);
                     }
                  } finally {
                     Files.deleteIfExists(path3);
                  }

                  deviceIdentityStore3 = deviceIdentityStore2;
               }
            }

            return deviceIdentityStore3;
         }
      } catch (RuntimeException | GeneralSecurityException generalSecurityException) {
         throw new IOException("Unable to read install identity; restore identity.json or reset the license", generalSecurityException);
      }
   }

   private static DeviceIdentityStore load(Path path4) throws IOException, GeneralSecurityException {
      if (Files.size(path4) > 4096L) {
         throw new IOException("Invalid install identity size");
      } else {
         restrictPermissions(path4, false);
         JsonObject json3 = JsonParser.parseString(Files.readString(path4)).getAsJsonObject();
         KeyFactory keyFactory = KeyFactory.getInstance("Ed25519");
         PrivateKey privateKey2 = keyFactory.generatePrivate(new PKCS8EncodedKeySpec(decode(json3.get("privateKey").getAsString())));
         PublicKey publicKey2 = keyFactory.generatePublic(new X509EncodedKeySpec(decode(json3.get("publicKey").getAsString())));
         DeviceIdentityStore deviceIdentityStore4 = new DeviceIdentityStore(new KeyPair(publicKey2, privateKey2));
         Signature signature2 = Signature.getInstance("Ed25519");
         signature2.initVerify(publicKey2);
         signature2.update("install-key-check".getBytes(StandardCharsets.UTF_8));
         if (!signature2.verify(decode(deviceIdentityStore4.sign("install-key-check")))) {
            throw new IOException("Install identity keys do not match");
         } else {
            return deviceIdentityStore4;
         }
      }
   }

   static void restrictPermissions(Path path5, boolean flag) throws IOException {
      try {
         Files.setPosixFilePermissions(path5, PosixFilePermissions.fromString(flag ? "rwx------" : "rw-------"));
      } catch (UnsupportedOperationException unsupportedOperationException) {
      }
   }

   public String publicKey() {
      return encode(this.keyPair.getPublic().getEncoded());
   }

   public String fingerprint() {
      return sha256Hex(this.keyPair.getPublic().getEncoded());
   }

   public String sign(String text) throws IOException {
      try {
         Signature signature3 = Signature.getInstance("Ed25519");
         signature3.initSign(this.keyPair.getPrivate());
         signature3.update(text.getBytes(StandardCharsets.UTF_8));
         return encode(signature3.sign());
      } catch (GeneralSecurityException generalSecurityException2) {
         throw new IOException("Install signature failed", generalSecurityException2);
      }
   }

   public static String hash(String text2) {
      return sha256Hex(text2.getBytes(StandardCharsets.UTF_8));
   }

   static String sha256Hex(byte[] bs) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bs));
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         throw new IllegalStateException(noSuchAlgorithmException);
      }
   }

   public static String randomNonce() {
      byte[] bs2 = new byte[32];
      new SecureRandom().nextBytes(bs2);
      return HexFormat.of().formatHex(bs2);
   }

   static String encode(byte[] bs3) {
      return Base64.getUrlEncoder().withoutPadding().encodeToString(bs3);
   }

   static byte[] decode(String text3) {
      return Base64.getUrlDecoder().decode(text3);
   }
}
