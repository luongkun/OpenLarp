package com.larpclient.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.larpclient.ProxyValidation;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class AccountVault implements AutoCloseable {
   private static final byte[] MAGIC = "LARPAC02".getBytes(StandardCharsets.US_ASCII);
   private static final int NONCE = 12;
   private static final int MAX_WRAPPED = 4096;
   public static final int MAX_ACCOUNTS = 32;
   public static final int MAX_PROXIES = 32;
   public static final int MAX_BYTES = 2097152;
   private final Path file;
   private final AccountVault.Protection protection;
   private byte[] key;
   private byte[] wrappedKey;
   private byte[] savedDigest;
   private final LinkedHashMap<UUID, AccountVault.Entry> entries = new LinkedHashMap<>();
   private final LinkedHashMap<UUID, ProxyValidation> proxies = new LinkedHashMap<>();
   private UUID activeProxy;

   public AccountVault(Path path) {
      this(path, new SystemAccountProtection());
   }

   public AccountVault(Path path2, AccountVault.Protection protection2) {
      this.file = path2.toAbsolutePath().normalize().resolve("microsoft-accounts.v2.vault");
      this.protection = Objects.requireNonNull(protection2);
   }

   public boolean exists() {
      return Files.exists(this.file, LinkOption.NOFOLLOW_LINKS);
   }

   public boolean legacyExists() {
      return Files.exists(this.file.resolveSibling("microsoft-accounts.vault"), LinkOption.NOFOLLOW_LINKS);
   }

   public synchronized boolean unlocked() {
      return this.key != null;
   }

   public synchronized List<AccountVault.Entry> entries() {
      return List.copyOf(this.entries.values());
   }

   public synchronized AccountVault.Entry entry(UUID uuid) {
      return this.entries.get(uuid);
   }

   public synchronized List<ProxyValidation> proxies() {
      return List.copyOf(this.proxies.values());
   }

   public synchronized ProxyValidation activeProxy() {
      return this.activeProxy == null ? null : this.proxies.get(this.activeProxy);
   }

   public synchronized void open() throws IOException {
      this.close();
      byte[] bs = null;
      byte[] bs2 = null;

      try {
         this.directory();
         if (!this.exists()) {
            bs = random(32);
            this.wrappedKey = this.protection.protect(bs);
            if (this.wrappedKey.length < 2 || this.wrappedKey.length > 4096) {
               throw new AccountVault.Failure("System account encryption returned an invalid key.");
            }

            this.write(bs, this.wrappedKey, new LinkedHashMap<>(), new LinkedHashMap<>(), null);
         } else {
            label186: {
               byte[] bs3 = this.read();
               if (bs3.length >= MAGIC.length + 4 + 12 + 18 && Arrays.equals(MAGIC, Arrays.copyOf(bs3, MAGIC.length))) {
                  int i = ByteBuffer.wrap(bs3, MAGIC.length, 4).getInt();
                  int i2 = MAGIC.length + 4 + i + 12;
                  if (i >= 2 && i <= 4096 && i2 <= bs3.length - 16) {
                     this.wrappedKey = Arrays.copyOfRange(bs3, MAGIC.length + 4, MAGIC.length + 4 + i);
                     bs = this.protection.unprotect(this.wrappedKey);
                     if (bs.length != 32) {
                        throw new AccountVault.Failure("System account key is unavailable. Original file retained.");
                     }

                     Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                     cipher.init(2, new SecretKeySpec(bs, "AES"), new GCMParameterSpec(128, bs3, i2 - 12, 12));
                     cipher.updateAAD(bs3, 0, i2);
                     bs2 = cipher.doFinal(bs3, i2, bs3.length - i2);
                     JsonObject json2 = JsonParser.parseString(new String(bs2, StandardCharsets.UTF_8)).getAsJsonObject();
                     if (json2.get("schema").getAsInt() != 1) {
                        throw new AccountVault.Failure("Unsupported account vault. Original file retained.");
                     }

                     JsonArray array2 = json2.getAsJsonArray("accounts");
                     if (array2.size() > 32) {
                        throw new AccountVault.Failure("Too many saved accounts.");
                     }

                     for (JsonElement json3 : array2) {
                        JsonObject json4 = json3.getAsJsonObject();
                        AccountVault.Entry entry2 = new AccountVault.Entry(
                           UUID.fromString(json4.get("id").getAsString()), json4.get("name").getAsString(), json4.getAsJsonObject("authentication")
                        );
                        if (this.entries.putIfAbsent(entry2.id(), entry2) != null) {
                           throw new AccountVault.Failure("Duplicate saved account. Original file retained.");
                        }
                     }

                     if (json2.has("proxies")) {
                        JsonArray array3 = json2.getAsJsonArray("proxies");
                        if (array3.size() > 32) {
                           throw new AccountVault.Failure("Too many saved proxies.");
                        }

                        for (JsonElement json5 : array3) {
                           ProxyValidation proxyValidation = ProxyValidation.fromJson(json5.getAsJsonObject());
                           if (this.proxies.putIfAbsent(proxyValidation.id(), proxyValidation) != null) {
                              throw new AccountVault.Failure("Duplicate saved proxy. Original file retained.");
                           }
                        }
                     }

                     if (json2.has("activeProxy")) {
                        UUID uuid2 = UUID.fromString(json2.get("activeProxy").getAsString());
                        this.activeProxy = this.proxies.containsKey(uuid2) ? uuid2 : null;
                     }

                     this.savedDigest = digest(bs3);
                     break label186;
                  }

                  throw new AccountVault.Failure("Damaged account vault. Original file retained.");
               }

               throw new AccountVault.Failure("Unrecognized account vault. Original file retained.");
            }
         }

         this.key = bs;
         bs = null;
      } catch (AEADBadTagException aEADBadTagException) {
         this.close();
         throw new AccountVault.Failure("Saved accounts could not be verified. Original file retained.");
      } catch (RuntimeException | GeneralSecurityException generalSecurityException) {
         this.close();
         throw new AccountVault.Failure("Could not open the account vault. Original file retained.");
      } catch (IOException e) {
         this.close();
         throw e;
      } finally {
         if (bs != null) {
            Arrays.fill(bs, (byte)0);
         }

         if (bs2 != null) {
            Arrays.fill(bs2, (byte)0);
         }
      }
   }

   public synchronized void put(AccountVault.Entry entry3) throws IOException {
      this.requireUnlocked();
      LinkedHashMap map = new LinkedHashMap<>(this.entries);
      map.put(entry3.id(), entry3);
      if (map.size() > 32) {
         throw new AccountVault.Failure("The account list is full (32 accounts).");
      } else {
         this.write(this.key, this.wrappedKey, map, this.proxies, this.activeProxy);
         this.entries.clear();
         this.entries.putAll(map);
      }
   }

   public synchronized void remove(UUID uuid3) throws IOException {
      this.requireUnlocked();
      LinkedHashMap map2 = new LinkedHashMap<>(this.entries);
      map2.remove(uuid3);
      this.write(this.key, this.wrappedKey, map2, this.proxies, this.activeProxy);
      this.entries.clear();
      this.entries.putAll(map2);
   }

   public synchronized void putProxy(ProxyValidation proxyValidation2, boolean flag) throws IOException {
      this.requireUnlocked();
      LinkedHashMap map3 = new LinkedHashMap<>(this.proxies);
      map3.put(proxyValidation2.id(), proxyValidation2);
      if (map3.size() > 32) {
         throw new AccountVault.Failure("The proxy list is full (32 proxies).");
      } else {
         UUID uuid4 = flag ? proxyValidation2.id() : this.activeProxy;
         this.write(this.key, this.wrappedKey, this.entries, map3, uuid4);
         this.proxies.clear();
         this.proxies.putAll(map3);
         this.activeProxy = uuid4;
      }
   }

   public synchronized void removeProxy(UUID uuid5) throws IOException {
      this.requireUnlocked();
      LinkedHashMap map4 = new LinkedHashMap<>(this.proxies);
      map4.remove(uuid5);
      UUID uuid6 = uuid5.equals(this.activeProxy) ? null : this.activeProxy;
      this.write(this.key, this.wrappedKey, this.entries, map4, uuid6);
      this.proxies.clear();
      this.proxies.putAll(map4);
      this.activeProxy = uuid6;
   }

   public synchronized void selectProxy(UUID uuid7) throws IOException {
      this.requireUnlocked();
      if (uuid7 != null && !this.proxies.containsKey(uuid7)) {
         throw new AccountVault.Failure("That proxy is no longer saved. Reopen the list.");
      } else {
         this.write(this.key, this.wrappedKey, this.entries, this.proxies, uuid7);
         this.activeProxy = uuid7;
      }
   }

   public synchronized void archive() throws IOException {
      this.directory();
      if (!Files.isRegularFile(this.file, LinkOption.NOFOLLOW_LINKS)) {
         throw new AccountVault.Failure("No regular account vault is available to archive.");
      } else {
         Path path3 = this.file.resolveSibling(this.file.getFileName() + ".lock");

         try {
            try (
               FileChannel fileChannel = FileChannel.open(path3, StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
               FileLock fileLock = fileChannel.tryLock();
            ) {
               if (fileLock == null) {
                  throw new AccountVault.Failure("Another Minecraft instance is saving accounts. Retry later.");
               }

               privatePermissions(path3, false);
               Path path4 = this.file.resolveSibling("microsoft-accounts.recovery-" + UUID.randomUUID() + ".vault");
               Files.move(this.file, path4, StandardCopyOption.ATOMIC_MOVE);
               this.close();
            }
         } catch (OverlappingFileLockException overlappingFileLockException) {
            throw new AccountVault.Failure("Another account save is active. Retry later.");
         }
      }
   }

   private void requireUnlocked() throws IOException {
      if (this.key == null) {
         throw new AccountVault.Failure("Saved accounts are unavailable. Choose Retry.");
      }
   }

   private void directory() throws IOException {
      for (Path path5 = this.file.getParent(); path5 != null; path5 = path5.getParent()) {
         if (Files.isSymbolicLink(path5)) {
            throw new AccountVault.Failure("Account storage cannot use symbolic links.");
         }
      }

      Files.createDirectories(this.file.getParent());
      privatePermissions(this.file.getParent(), true);
   }

   private byte[] read() throws IOException {
      if (Files.isRegularFile(this.file, LinkOption.NOFOLLOW_LINKS) && Files.size(this.file) <= 2097152L) {
         byte[] bs5;
         try (InputStream inputStream = Files.newInputStream(this.file, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            byte[] bs4 = inputStream.readNBytes(2097153);
            if (bs4.length > 2097152) {
               throw new AccountVault.Failure("Account vault is too large.");
            }

            bs5 = bs4;
         }

         return bs5;
      } else {
         throw new AccountVault.Failure("Account vault is not a bounded regular file. Original file retained.");
      }
   }

   private void write(byte[] bs6, byte[] bs7, Map<UUID, AccountVault.Entry> map5, Map<UUID, ProxyValidation> map6, UUID uuid8) throws IOException {
      this.directory();
      JsonObject json6 = new JsonObject();
      json6.addProperty("schema", 1);
      JsonArray array4 = new JsonArray();

      for (AccountVault.Entry entry4 : map5.values()) {
         JsonObject json7 = new JsonObject();
         json7.addProperty("id", entry4.id().toString());
         json7.addProperty("name", entry4.name());
         json7.add("authentication", entry4.authentication());
         array4.add(json7);
      }

      json6.add("accounts", array4);
      if (!map6.isEmpty()) {
         JsonArray array5 = new JsonArray();

         for (ProxyValidation proxyValidation3 : map6.values()) {
            array5.add(proxyValidation3.json());
         }

         json6.add("proxies", array5);
      }

      if (uuid8 != null) {
         json6.addProperty("activeProxy", uuid8.toString());
      }

      byte[] bs9 = json6.toString().getBytes(StandardCharsets.UTF_8);

      byte[] bs10;
      try {
         byte[] bs11 = ByteBuffer.allocate(MAGIC.length + 4 + bs7.length + 12).put(MAGIC).putInt(bs7.length).put(bs7).put(random(12)).array();
         Cipher cipher2 = Cipher.getInstance("AES/GCM/NoPadding");
         cipher2.init(1, new SecretKeySpec(bs6, "AES"), new GCMParameterSpec(128, bs11, bs11.length - 12, 12));
         cipher2.updateAAD(bs11);
         byte[] bs8 = cipher2.doFinal(bs9);
         bs10 = ByteBuffer.allocate(bs11.length + bs8.length).put(bs11).put(bs8).array();
         if (bs10.length > 2097152) {
            throw new AccountVault.Failure("Account vault is too large.");
         }
      } catch (GeneralSecurityException generalSecurityException2) {
         throw new AccountVault.Failure("Account encryption failed.");
      } finally {
         Arrays.fill(bs9, (byte)0);
      }

      Path path7 = this.file.resolveSibling(this.file.getFileName() + ".lock");
      if (Files.isSymbolicLink(path7)) {
         throw new AccountVault.Failure("Unsafe account lock file.");
      } else {
         try {
            try (
               FileChannel fileChannel3 = FileChannel.open(path7, StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
               FileLock fileLock2 = fileChannel3.tryLock();
            ) {
               if (fileLock2 == null) {
                  throw new AccountVault.Failure("Another Minecraft instance is saving accounts. Retry later.");
               }

               privatePermissions(path7, false);
               if (this.savedDigest == null ? this.exists() : !this.exists() || !MessageDigest.isEqual(this.savedDigest, digest(this.read()))) {
                  throw new AccountVault.Failure("Saved accounts changed in another instance. Close this list and retry.");
               }

               Path path6 = Files.createTempFile(this.file.getParent(), "accounts-", ".tmp");

               try {
                  privatePermissions(path6, false);

                  try (FileChannel fileChannel2 = FileChannel.open(path6, StandardOpenOption.WRITE)) {
                     ByteBuffer buffer = ByteBuffer.wrap(bs10);

                     while (buffer.hasRemaining()) {
                        fileChannel2.write(buffer);
                     }

                     fileChannel2.force(true);
                  }

                  if (this.savedDigest == null) {
                     Files.createLink(this.file, path6);
                  } else {
                     Files.move(path6, this.file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                  }

                  this.savedDigest = digest(bs10);
               } finally {
                  Files.deleteIfExists(path6);
               }
            }
         } catch (OverlappingFileLockException overlappingFileLockException2) {
            throw new AccountVault.Failure("Another account save is active. Retry later.");
         }
      }
   }

   private static byte[] random(int i3) {
      byte[] bs12 = new byte[i3];
      new SecureRandom().nextBytes(bs12);
      return bs12;
   }

   private static byte[] digest(byte[] bs13) {
      try {
         return MessageDigest.getInstance("SHA-256").digest(bs13);
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         throw new IllegalStateException(noSuchAlgorithmException);
      }
   }

   private static void privatePermissions(Path path8, boolean flag2) throws IOException {
      try {
         Files.setPosixFilePermissions(path8, PosixFilePermissions.fromString(flag2 ? "rwx------" : "rw-------"));
      } catch (UnsupportedOperationException unsupportedOperationException) {
      }
   }

   @Override
   public synchronized void close() {
      if (this.key != null) {
         Arrays.fill(this.key, (byte)0);
      }

      this.key = this.wrappedKey = this.savedDigest = null;
      this.entries.clear();
      this.proxies.clear();
      this.activeProxy = null;
   }

   public record Entry(UUID id, String name, JsonObject authentication) {
      public Entry(UUID id, String name, JsonObject authentication) {
         Objects.requireNonNull(id);
         if (name != null && name.matches("[A-Za-z0-9_]{1,16}")) {
            authentication = Objects.requireNonNull(authentication).deepCopy();
            if (authentication.toString().length() > 65536) {
               throw new IllegalArgumentException("Account state too large");
            } else {
               this.id = id;
               this.name = name;
               this.authentication = authentication;
            }
         } else {
            throw new IllegalArgumentException("Invalid Minecraft name");
         }
      }

      public JsonObject authentication() {
         return this.authentication.deepCopy();
      }

      public boolean token() {
         return TokenLogin.saved(this.authentication);
      }

      public Instant tokenExpiry() {
         return TokenLogin.expiresAt(this.authentication);
      }

      @Override
      public String toString() {
         return "Saved Minecraft account";
      }
   }

   public static final class Failure extends IOException {
      public Failure(String text) {
         super(text);
      }
   }

   public interface Protection {
      byte[] protect(byte[] var1) throws IOException;

      byte[] unprotect(byte[] var1) throws IOException;
   }
}
