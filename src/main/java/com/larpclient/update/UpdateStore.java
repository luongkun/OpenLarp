package com.larpclient.update;

import com.google.gson.JsonObject;
import com.larp.updater.Host;
import com.larp.updater.Identity;
import com.larp.updater.StrictJson;
import com.larp.updater.UpdateManifest;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class UpdateStore {
   static final String TARGET = "mods/LarpClient.jar";
   private final Path game;
   private final Path directory;
   private final Identity installed;
   private final Path origin;
   static final List<UpdateStore.RuntimeLease> LEASES = new ArrayList<>();

   UpdateStore(Path path, Path path2, Identity identity2) throws IOException {
      this.game = path.toAbsolutePath().normalize();
      safeAncestors(this.game);
      if (!Files.isDirectory(this.game, LinkOption.NOFOLLOW_LINKS)) {
         throw new IOException("Game directory is unavailable");
      } else {
         this.directory = this.game.resolve("config/larp-client/updates");
         this.origin = path2 == null ? null : path2.toAbsolutePath().normalize();
         this.installed = identity2;
         this.ensureDirectory();
      }
   }

   Path file(String text) throws IOException {
      if (!text.matches("[A-Za-z0-9._-]+")) {
         throw new IOException("Unsafe update filename");
      } else {
         safeAncestors(this.directory);
         Path path3 = this.directory.resolve(text);
         if (Files.exists(path3, LinkOption.NOFOLLOW_LINKS) && !attributes(path3).isRegularFile()) {
            throw new IOException("Update state is not a regular file");
         } else {
            return path3;
         }
      }
   }

   static void safeAncestors(Path path4) throws IOException {
      Path path5 = path4.toAbsolutePath().normalize();
      Path path6 = path5.getRoot();

      for (Path path7 : path5) {
         path6 = path6.resolve(path7);
         if (Files.isSymbolicLink(path6)) {
            throw new IOException("Symbolic links are not permitted in update paths");
         }

         if (Files.exists(path6, LinkOption.NOFOLLOW_LINKS) && !path6.equals(path5) && !Files.isDirectory(path6, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Invalid update directory ancestor");
         }
      }
   }

   private void ensureDirectory() throws IOException {
      safeAncestors(this.directory);
      Files.createDirectories(this.directory);
      safeAncestors(this.directory);
   }

   private static BasicFileAttributes attributes(Path path8) throws IOException {
      BasicFileAttributes basicFileAttributes = Files.readAttributes(path8, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
      if (basicFileAttributes.isSymbolicLink()) {
         throw new IOException("Symbolic update state");
      } else {
         return basicFileAttributes;
      }
   }

   <T> T locked(UpdateStore.Work<T> work) throws IOException {
      Path path9 = this.file("update.lock");

      Object obj;
      try (FileChannel fileChannel = FileChannel.open(path9, StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS)) {
         FileLock fileLock;
         try {
            fileLock = fileChannel.tryLock();
         } catch (OverlappingFileLockException overlappingFileLockException) {
            throw new IOException("Another update operation is active");
         }

         if (fileLock == null) {
            throw new IOException("Another update operation is active");
         }

         FileLock fileLock2 = fileLock;

         try {
            safeAncestors(this.directory);
            obj = work.run();
         } catch (Throwable t2) {
            if (fileLock != null) {
               try {
                  fileLock2.close();
               } catch (Throwable t) {
                  t2.addSuppressed(t);
               }
            }

            throw t2;
         }

         if (fileLock != null) {
            fileLock.close();
         }
      }

      return (T)obj;
   }

   byte[] read(String text2) throws IOException {
      Path path10 = this.file(text2);
      if (!Files.exists(path10, LinkOption.NOFOLLOW_LINKS)) {
         return null;
      } else {
         BasicFileAttributes basicFileAttributes2 = attributes(path10);
         if (basicFileAttributes2.isRegularFile() && basicFileAttributes2.size() <= 131072L) {
            byte[] bs2;
            try (
               FileChannel fileChannel2 = FileChannel.open(path10, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS);
               InputStream inputStream = Channels.newInputStream(fileChannel2);
            ) {
               byte[] bs = inputStream.readNBytes(131073);
               if (bs.length > 131072 || bs.length != basicFileAttributes2.size()) {
                  throw new IOException("Update state changed while reading");
               }

               bs2 = bs;
            }

            return bs2;
         } else {
            throw new IOException("Update state size limit");
         }
      }
   }

   JsonObject json(String text3) throws IOException {
      byte[] bs3 = this.read(text3);
      return bs3 == null ? null : StrictJson.object(bs3);
   }

   void write(String text4, JsonObject json2) throws IOException {
      this.write(text4, json2.toString().getBytes(StandardCharsets.UTF_8));
   }

   void write(String text5, byte[] bs4) throws IOException {
      if (bs4.length > 131072) {
         throw new IOException("Update state size limit");
      } else {
         Path path11 = this.file(text5);
         Path path12 = Files.createTempFile(this.directory, "state-", ".tmp");

         try {
            try (FileChannel fileChannel3 = FileChannel.open(path12, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS)) {
               ByteBuffer buffer = ByteBuffer.wrap(bs4);

               while (buffer.hasRemaining()) {
                  fileChannel3.write(buffer);
               }

               fileChannel3.force(true);
            }

            this.file(text5);
            Files.move(path12, path11, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            this.syncDirectory();
         } finally {
            Files.deleteIfExists(path12);
         }
      }
   }

   void syncDirectory() {
      try (FileChannel fileChannel4 = FileChannel.open(this.directory, StandardOpenOption.READ)) {
         fileChannel4.force(true);
      } catch (UnsupportedOperationException | IOException e) {
      }
   }

   void delete(String text6) throws IOException {
      Files.deleteIfExists(this.file(text6));
   }

   void cancelStaged() throws IOException {
      this.delete("pending.json");
      this.syncDirectory();
      this.delete("artifact.bin");
      this.delete("manifest.json");
      this.delete("download.part");
   }

   UpdateStore.Floor floor() throws IOException {
      JsonObject json3 = this.json("trust-state.json");
      if (json3 == null) {
         if (this.read("registration.json") == null
            && this.read("cached-manifest.json") == null
            && this.read("manifest.json") == null
            && this.read("pending.json") == null
            && this.read("receipt.json") == null) {
            return new UpdateStore.Floor(0L, 0L, "", "");
         } else {
            throw new IOException("Previously initialized update trust state is missing");
         }
      } else {
         StrictJson.fields(json3, "schema", "authorityVersion", "sequence", "releaseId", "sha256");
         schema(json3);
         long l = StrictJson.number(json3, "authorityVersion", 0L, Long.MAX_VALUE);
         long l2 = StrictJson.number(json3, "sequence", 0L, Long.MAX_VALUE);
         String text7 = StrictJson.string(json3, "releaseId", 128);
         String text8 = StrictJson.string(json3, "sha256", 64);
         if (l2 == 0L ? text7.isEmpty() && text8.isEmpty() : text7.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}") && text8.matches("[0-9a-f]{64}")) {
            if (l2 > 0L && l == 0L) {
               throw new IOException("Release sequence has no retained signing authority");
            } else {
               return new UpdateStore.Floor(l, l2, text7, text8);
            }
         } else {
            throw new IOException("Invalid update trust binding");
         }
      }
   }

   UpdateManifest.Verified verify(byte[] bs5, byte[] bs6, Host host2, Instant instant) throws IOException {
      UpdateStore.Floor floor2 = this.floor();
      UpdateManifest.Verified verified2 = UpdateManifest.verify(bs5, bs6, this.installed, host2, instant, floor2.authority(), floor2.sequence());
      UpdateManifest.Release release2 = verified2.release();
      if (release2.sequence() == floor2.sequence() && (!release2.releaseId().equals(floor2.releaseId()) || !release2.sha256().equals(floor2.sha256()))) {
         throw new IOException("Conflicting release at retained sequence");
      } else {
         return verified2;
      }
   }

   void retain(UpdateManifest.Verified verified3) throws IOException {
      UpdateManifest.Release release3 = verified3.release();
      JsonObject json4 = object();
      json4.addProperty("authorityVersion", verified3.authorityVersion());
      json4.addProperty("sequence", release3.sequence());
      json4.addProperty("releaseId", release3.releaseId());
      json4.addProperty("sha256", release3.sha256());
      this.write("trust-state.json", json4);
   }

   boolean registered() throws IOException {
      JsonObject json5 = this.json("registration.json");
      if (json5 != null && this.origin != null) {
         StrictJson.fields(json5, "schema", "gameDir", "target", "identity", "host");
         schema(json5);
         if (StrictJson.string(json5, "gameDir", 4096).equals(this.game.toString()) && StrictJson.string(json5, "target", 128).equals("mods/LarpClient.jar")) {
            JsonObject json6 = StrictJson.child(json5, "identity");
            StrictJson.fields(json6, "product", "edition", "minecraft", "loader", "channel", "flavor", "version", "buildId");

            Identity identity3;
            try {
               identity3 = new Identity(
                  StrictJson.string(json6, "product", 128),
                  StrictJson.string(json6, "edition", 128),
                  StrictJson.string(json6, "minecraft", 128),
                  StrictJson.string(json6, "loader", 128),
                  StrictJson.string(json6, "channel", 128),
                  StrictJson.string(json6, "flavor", 128),
                  StrictJson.string(json6, "version", 128),
                  StrictJson.string(json6, "buildId", 128)
               );
            } catch (IllegalArgumentException e3) {
               throw new IOException("Invalid helper build identity", e3);
            }

            JsonObject json7 = StrictJson.child(json5, "host");
            StrictJson.fields(json7, "platform", "javaVersion", "loaderVersion");

            try {
               new Host(
                  StrictJson.string(json7, "platform", 32), (int)StrictJson.number(json7, "javaVersion", 21L, 99L), StrictJson.string(json7, "loaderVersion", 128)
               );
            } catch (IllegalArgumentException e2) {
               throw new IOException("Invalid helper host", e2);
            }

            Path path13 = this.game.resolve("mods/LarpClient.jar");
            safeAncestors(path13);
            return this.installed.sameStream(identity3)
               && this.installed.buildId().equals(identity3.buildId())
               && this.installed.version().equals(identity3.version())
               && this.origin.equals(path13)
               && Files.isRegularFile(path13, LinkOption.NOFOLLOW_LINKS);
         } else {
            throw new IOException("Update helper registration belongs to another instance");
         }
      } else {
         return false;
      }
   }

   boolean installable() throws IOException {
      if (this.origin == null) {
         return false;
      } else {
         try {
            if (this.registered()) {
               return true;
            }
         } catch (IOException e4) {
         }

         return this.game.resolve("mods").equals(this.origin.getParent())
            && this.origin.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar")
            && Files.isRegularFile(this.origin, LinkOption.NOFOLLOW_LINKS)
            && Files.isWritable(this.origin);
      }
   }

   List<String> installerCommand(Path path14, Path path15, String text9) throws IOException {
      if (this.origin == null) {
         throw new IOException("Loaded client JAR is unavailable");
      } else {
         ProcessHandle processHandle = ProcessHandle.current();
         long l3 = processHandle.info().startInstant().orElseThrow(() -> new IOException("Cannot establish current process start time")).toEpochMilli();
         return List.of(
            path14.toString(),
            "-jar",
            path15.toString(),
            "apply-after-exit",
            "--game-dir",
            this.game.toString(),
            "--jar",
            this.origin.toString(),
            "--loader-version",
            text9,
            "--pid",
            Long.toString(processHandle.pid()),
            "--started-at",
            Long.toString(l3)
         );
      }
   }

   void launchInstaller(byte[] bs7, Path path16, String text10) throws IOException {
      Path path17 = this.file("LarpUpdater.jar");
      Path path18 = Files.createTempFile(this.directory, "installer-", ".tmp");

      try {
         Files.write(path18, bs7);
         Files.move(path18, path17, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } finally {
         Files.deleteIfExists(path18);
      }

      new ProcessBuilder(this.installerCommand(path16, path17, text10))
         .directory(this.directory.toFile())
         .redirectErrorStream(true)
         .redirectOutput(this.file("installer.log").toFile())
         .start();
   }

   void retainCheckedAt(UpdateManifest.Release release4, Instant instant2) throws IOException {
      JsonObject json8 = object();
      json8.addProperty("checkedAt", instant2.getEpochSecond());
      json8.addProperty("releaseId", release4.releaseId());
      json8.addProperty("sha256", release4.sha256());
      this.write("cached-status.json", json8);
   }

   long cacheCheckedAt(UpdateManifest.Release release5, Instant instant3) throws IOException {
      JsonObject json9 = this.json("cached-status.json");
      if (json9 == null) {
         return 0L;
      } else {
         StrictJson.fields(json9, "schema", "checkedAt", "releaseId", "sha256");
         schema(json9);
         long l4 = StrictJson.number(json9, "checkedAt", 1L, Long.MAX_VALUE);
         if (l4 <= instant3.getEpochSecond() + 300L
            && StrictJson.identifier(json9, "releaseId").equals(release5.releaseId())
            && StrictJson.string(json9, "sha256", 64).equals(release5.sha256())) {
            return l4;
         } else {
            throw new IOException("Cached check timestamp binding mismatch");
         }
      }
   }

   UpdateStore.Receipt receipt() throws IOException {
      JsonObject json10 = this.json("receipt.json");
      if (json10 == null) {
         return null;
      } else {
         StrictJson.fields(json10, "schema", "releaseId", "buildId", "version", "sha256", "installedAt", "previousBuildId");
         schema(json10);
         String text11 = StrictJson.identifier(json10, "releaseId");
         String text12 = StrictJson.identifier(json10, "buildId");
         String text13 = StrictJson.string(json10, "version", 128);
         String text14 = StrictJson.string(json10, "sha256", 64);
         StrictJson.identifier(json10, "previousBuildId");
         StrictJson.number(json10, "installedAt", 1L, Long.MAX_VALUE);
         if (!text14.matches("[0-9a-f]{64}")) {
            throw new IOException("Invalid installation receipt");
         } else {
            return text12.equals(this.installed.buildId()) && text13.equals(this.installed.version()) ? new UpdateStore.Receipt(text11, text12, text13, text14) : null;
         }
      }
   }

   void queue(UpdateManifest.Release release6, Instant instant4) throws IOException {
      if (!this.installable()) {
         throw new IOException("This client cannot install updates in place; use the official download page");
      } else {
         JsonObject json11 = object();
         json11.addProperty("releaseId", release6.releaseId());
         json11.addProperty("buildId", release6.buildId());
         json11.addProperty("sha256", release6.sha256());
         json11.addProperty("artifactId", release6.artifactId());
         json11.addProperty("target", "mods/LarpClient.jar");
         json11.addProperty("approvedAt", instant4.getEpochSecond());
         this.write("pending.json", json11);
      }
   }

   boolean pending(UpdateManifest.Release release7, Instant instant5) throws IOException {
      JsonObject json12 = this.json("pending.json");
      if (json12 == null) {
         return false;
      } else {
         StrictJson.fields(json12, "schema", "releaseId", "buildId", "sha256", "artifactId", "target", "approvedAt");
         schema(json12);
         long l5 = StrictJson.number(json12, "approvedAt", 1L, Long.MAX_VALUE);
         if (StrictJson.identifier(json12, "releaseId").equals(release7.releaseId())
            && StrictJson.identifier(json12, "buildId").equals(release7.buildId())
            && StrictJson.string(json12, "sha256", 64).equals(release7.sha256())
            && StrictJson.identifier(json12, "artifactId").equals(release7.artifactId())
            && StrictJson.string(json12, "target", 128).equals("mods/LarpClient.jar")) {
            return this.installable() && l5 <= instant5.getEpochSecond() && instant5.getEpochSecond() - l5 < 86400L && instant5.getEpochSecond() < release7.expiresAt();
         } else {
            throw new IOException("Queued approval does not match verified update");
         }
      }
   }

   synchronized void runtimeLease() throws IOException {
      ProcessHandle processHandle2 = ProcessHandle.current();
      long l6 = processHandle2.pid();
      long l7 = processHandle2.info().startInstant().orElseThrow(() -> new IOException("Cannot establish current process start time")).toEpochMilli();
      String text15 = "runtime-" + l6 + "-" + l7;
      FileChannel fileChannel5 = FileChannel.open(this.file(text15 + ".lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);

      FileLock fileLock3;
      try {
         fileLock3 = fileChannel5.tryLock();
      } catch (OverlappingFileLockException overlappingFileLockException2) {
         fileChannel5.close();
         throw new IOException("A runtime lease is already owned by this JVM", overlappingFileLockException2);
      }

      if (fileLock3 == null) {
         fileChannel5.close();
         throw new IOException("Cannot hold runtime lease");
      } else {
         try {
            this.locked(() -> {
               JsonObject json13 = object();
               json13.addProperty("pid", l6);
               json13.addProperty("startedAt", l7);
               json13.addProperty("buildId", this.installed.buildId());
               this.write(text15 + ".json", json13);
               return null;
            });
            synchronized (LEASES) {
               LEASES.add(new UpdateStore.RuntimeLease(fileChannel5, fileLock3));
            }
         } catch (IOException e5) {
            fileLock3.release();
            fileChannel5.close();
            throw e5;
         }
      }
   }

   static JsonObject object() {
      JsonObject json14 = new JsonObject();
      json14.addProperty("schema", 1);
      return json14;
   }

   static void schema(JsonObject json15) throws IOException {
      StrictJson.number(json15, "schema", 1L, 1L);
   }

   record Floor(long authority, long sequence, String releaseId, String sha256) {
   }

   record Receipt(String releaseId, String buildId, String version, String sha256) {
   }

   private record RuntimeLease(FileChannel channel, FileLock lock) {
   }

   interface Work<T> {
      T run() throws IOException;
   }
}
