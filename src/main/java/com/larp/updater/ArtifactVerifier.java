package com.larp.updater;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

public final class ArtifactVerifier {
   public static final int MAX_ENTRIES = 65535;
   public static final long MAX_EXPANDED_BYTES = 536870912L;
   private static final int MAX_PROPERTIES_BYTES = 16384;
   private static final Set<String> IDENTITY_FIELDS = Set.of("larpVersion", "minecraftVersion", "product", "edition", "loader", "channel", "flavor", "buildId");

   private ArtifactVerifier() {
   }

   public static Identity verify(Path path2, UpdateManifest.Release release2, Host host2) throws IOException {
      Objects.requireNonNull(release2);
      Objects.requireNonNull(host2);
      if (!release2.supports(host2)) {
         throw StrictJson.fail("Unsupported artifact host");
      } else {
         ArtifactVerifier.Archive archive2 = inspect(path2, release2);
         if (!archive2.identity.equals(release2.identity())) {
            throw StrictJson.fail("Embedded release identity mismatch");
         } else {
            dependencies(archive2.metadata, archive2.identity, host2);
            if (!release2.flavor().equals("protected")) {
               if (!archive2.nativeHeaders.isEmpty()) {
                  throw StrictJson.fail("Native libraries in plain artifact");
               }
            } else {
               for (String text : release2.platforms()) {
                  String text2 = nativePath(text);
                  byte[] bs = archive2.nativeHeaders.get(text2);
                  if (bs == null || !nativeHeader(text, bs)) {
                     throw StrictJson.fail("Missing or invalid protected native platform: " + text);
                  }
               }

               if (!archive2.nativeHeaders.containsKey(nativePath(host2.platform()))) {
                  throw StrictJson.fail("Missing host native library");
               }
            }

            return archive2.identity;
         }
      }
   }

   public static Identity readIdentity(Path path3) throws IOException {
      return inspect(path3, null).identity;
   }

   public static boolean containsOwnedMod(Path path4) throws IOException {
      BasicFileAttributes basicFileAttributes = attributes(path4);
      if (basicFileAttributes.size() > 0L && basicFileAttributes.size() <= 134217728L) {
         byte[] bs2 = new byte[(int)basicFileAttributes.size()];

         try (FileChannel fileChannel = FileChannel.open(path4, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            ByteBuffer buffer = ByteBuffer.wrap(bs2);

            while (buffer.hasRemaining()) {
               if (fileChannel.read(buffer) < 0) {
                  throw StrictJson.fail("Mod inventory truncated during read");
               }
            }

            if (fileChannel.read(ByteBuffer.allocate(1)) >= 0) {
               throw StrictJson.fail("Mod inventory grew during read");
            }
         }

         BasicFileAttributes basicFileAttributes2 = attributes(path4);
         if (basicFileAttributes.size() == basicFileAttributes2.size() && basicFileAttributes.lastModifiedTime().equals(basicFileAttributes2.lastModifiedTime()) && Objects.equals(basicFileAttributes.fileKey(), basicFileAttributes2.fileKey())) {
            return ModInventory.raw(bs2, 0, new ModInventory.Budget());
         } else {
            throw StrictJson.fail("Mod inventory changed during read");
         }
      } else {
         throw StrictJson.fail("Mod inventory file size limit");
      }
   }

   private static ArtifactVerifier.Archive inspect(Path path5, UpdateManifest.Release release3) throws IOException {
      BasicFileAttributes basicFileAttributes3 = attributes(path5);
      if (basicFileAttributes3.size() > 0L && basicFileAttributes3.size() <= 134217728L && (release3 == null || basicFileAttributes3.size() == release3.size())) {
         LinkedHashMap map = new LinkedHashMap();
         long l = 0L;

         try (ZipFile zipFile = new ZipFile(path5.toFile(), StandardCharsets.UTF_8)) {
            Enumeration enumeration = zipFile.entries();

            while (enumeration.hasMoreElements()) {
               ZipEntry zipEntry = (ZipEntry)enumeration.nextElement();
               validName(zipEntry.getName());
               if (map.size() < 65535
                  && zipEntry.getSize() >= 0L
                  && zipEntry.getSize() <= 134217728L
                  && zipEntry.getCompressedSize() >= 0L
                  && zipEntry.getCompressedSize() <= basicFileAttributes3.size()
                  && zipEntry.getCrc() >= 0L
                  && (zipEntry.getMethod() == 0 || zipEntry.getMethod() == 8)) {
                  l += zipEntry.getSize();
                  if (l <= 536870912L && (!zipEntry.isDirectory() || zipEntry.getSize() == 0L)) {
                     if (map.putIfAbsent(zipEntry.getName(), new ArtifactVerifier.Central(zipEntry.getSize(), zipEntry.getCrc(), zipEntry.getMethod())) != null) {
                        throw StrictJson.fail("Duplicate archive entry");
                     }
                     continue;
                  }

                  throw StrictJson.fail("Declared expanded archive limit");
               }

               throw StrictJson.fail("Archive entry limit or unsupported method");
            }
         }

         byte[] bs4 = null;
         byte[] bs5 = null;
         HashMap map3 = new HashMap();
         LinkedHashMap map2 = new LinkedHashMap();
         ModInventory.Budget budget = new ModInventory.Budget();
         budget.entries = map.size();
         budget.archives = 1;

         try (FileChannel fileChannel2 = FileChannel.open(path5, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS)) {
            MessageDigest messageDigest;
            try {
               messageDigest = MessageDigest.getInstance("SHA-256");
            } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
               throw new IOException(noSuchAlgorithmException);
            }

            final long[] ls = new long[]{0L};
            FilterInputStream filterInputStream = new FilterInputStream(Channels.newInputStream(fileChannel2)) {
               @Override
               public int read() throws IOException {
                  int i = this.in.read();
                  if (i >= 0) {
                     this.add(1);
                  }

                  return i;
               }

               @Override
               public int read(byte[] release3, int i3, int i5) throws IOException {
                  int i6 = this.in.read(release3, i3, i5);
                  if (i6 > 0) {
                     this.add(i6);
                  }

                  return i6;
               }

               private void add(int release3) throws IOException {
                  ls[0] = ls[0] + release3;
                  if (ls[0] > 134217728L) {
                     throw StrictJson.fail("Artifact grew during verification");
                  }
               }
            };
            DigestInputStream digestInputStream = new DigestInputStream(filterInputStream, messageDigest);
            HashSet set = new HashSet();
            long l2 = 0L;
            byte[] bs3 = new byte[65536];
            ZipInputStream zipInputStream = new ZipInputStream(digestInputStream, StandardCharsets.UTF_8);

            try {
               ZipEntry zipEntry2;
               while ((zipEntry2 = zipInputStream.getNextEntry()) != null) {
                  String text3 = zipEntry2.getName();
                  validName(text3);
                  ArtifactVerifier.Central central2 = (ArtifactVerifier.Central)map.get(text3);
                  if (central2 != null && set.add(text3) && set.size() <= 65535 && zipEntry2.getMethod() == central2.method) {
                     boolean flag = text3.endsWith(".jar") && !zipEntry2.isDirectory();
                     int i2 = text3.equals("larp-version.properties")
                        ? 16384
                        : (text3.equals("fabric.mod.json") ? 131072 : (text3.startsWith("larp/native/") ? 4096 : (flag ? 33554432 : 0)));
                     ByteArrayOutputStream byteArrayOutputStream = i2 > 0 ? new ByteArrayOutputStream() : null;
                     CRC32 cRC32 = new CRC32();
                     long l3 = 0L;

                     int i4;
                     while ((i4 = zipInputStream.read(bs3)) != -1) {
                        l3 += i4;
                        l2 += i4;
                        if (l3 > 134217728L || l3 > central2.size || l2 > 536870912L) {
                           throw StrictJson.fail("Expanded archive limit");
                        }

                        cRC32.update(bs3, 0, i4);
                        if (flag) {
                           if (l3 > i2) {
                              throw StrictJson.fail("Nested resource byte limit");
                           }

                           budget.capture(i4);
                        }

                        if (byteArrayOutputStream != null && byteArrayOutputStream.size() < i2) {
                           byteArrayOutputStream.write(bs3, 0, Math.min(i4, i2 - byteArrayOutputStream.size()));
                        }
                     }

                     zipInputStream.closeEntry();
                     if (l3 == central2.size && cRC32.getValue() == central2.crc && zipEntry2.getCrc() == central2.crc && zipEntry2.getSize() == central2.size) {
                        if (text3.equals("larp-version.properties")) {
                           if (l3 > 16384L) {
                              throw StrictJson.fail("Identity properties size limit");
                           }

                           bs4 = byteArrayOutputStream.toByteArray();
                        } else if (text3.equals("fabric.mod.json")) {
                           if (l3 > 131072L) {
                              throw StrictJson.fail("Fabric metadata size limit");
                           }

                           bs5 = byteArrayOutputStream.toByteArray();
                        } else if (text3.startsWith("larp/native/")) {
                           if (!text3.equals("larp/native/linux-x64.so") && !text3.equals("larp/native/windows-x64.dll") && !zipEntry2.isDirectory()) {
                              throw StrictJson.fail("Unknown protected native resource");
                           }

                           if (!zipEntry2.isDirectory()) {
                              map3.put(text3, byteArrayOutputStream.toByteArray());
                           }
                        } else if (flag) {
                           map2.put(text3, byteArrayOutputStream.toByteArray());
                        }
                        continue;
                     }

                     throw StrictJson.fail("Archive CRC or length mismatch");
                  }

                  throw StrictJson.fail("Local/central archive entry mismatch");
               }

               budget.expanded = l2;
               digestInputStream.transferTo(OutputStream.nullOutputStream());
               if (ls[0] != basicFileAttributes3.size() || release3 != null && !MessageDigest.isEqual(messageDigest.digest(), HexFormat.of().parseHex(release3.sha256()))) {
                  throw StrictJson.fail("Artifact digest mismatch");
               }
            } catch (Throwable t2) {
               try {
                  zipInputStream.close();
               } catch (Throwable t) {
                  t2.addSuppressed(t);
               }

               throw t2;
            }

            zipInputStream.close();
            if (!set.equals(map.keySet())) {
               throw StrictJson.fail("Missing local archive entries");
            }
         } catch (IllegalArgumentException e) {
            throw new IOException("Malformed artifact archive", e);
         }

         BasicFileAttributes basicFileAttributes4 = attributes(path5);
         if (basicFileAttributes3.size() != basicFileAttributes4.size() || !basicFileAttributes3.lastModifiedTime().equals(basicFileAttributes4.lastModifiedTime()) || !Objects.equals(basicFileAttributes3.fileKey(), basicFileAttributes4.fileKey())) {
            throw StrictJson.fail("Artifact changed during verification");
         } else if (bs4 != null && bs5 != null) {
            Identity identity2 = properties(bs4);
            JsonObject json2 = StrictJson.metadataObject(bs5);
            if (!StrictJson.string(json2, "id", 128).equals("larp-client") || !StrictJson.string(json2, "version", 128).equals(identity2.version())) {
               throw StrictJson.fail("Fabric mod identity mismatch");
            } else if (ModInventory.declared(json2, map2, 0, budget, false)) {
               throw StrictJson.fail("Artifact declares a duplicate owned nested mod");
            } else {
               return new ArtifactVerifier.Archive(identity2, json2, Map.copyOf(map3));
            }
         } else {
            throw StrictJson.fail("Missing embedded release metadata");
         }
      } else {
         throw StrictJson.fail("Artifact size mismatch or limit");
      }
   }

   private static BasicFileAttributes attributes(Path path6) throws IOException {
      BasicFileAttributes basicFileAttributes5 = Files.readAttributes(path6, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
      if (basicFileAttributes5.isRegularFile() && !basicFileAttributes5.isSymbolicLink()) {
         return basicFileAttributes5;
      } else {
         throw StrictJson.fail("Artifact must be a regular file without a symbolic link");
      }
   }

   static void validName(String text4) throws IOException {
      if (!text4.isEmpty()
         && text4.length() <= 1024
         && !text4.startsWith("/")
         && text4.indexOf(92) < 0
         && text4.indexOf(58) < 0
         && !text4.chars().anyMatch(arg -> arg < 32 || arg == 127)) {
         String text5 = text4.endsWith("/") ? text4.substring(0, text4.length() - 1) : text4;

         for (String text6 : text5.split("/", -1)) {
            if (text6.isEmpty() || text6.equals(".") || text6.equals("..")) {
               throw StrictJson.fail("Unsafe archive component");
            }
         }
      } else {
         throw StrictJson.fail("Unsafe archive path");
      }
   }

   private static Identity properties(byte[] bs6) throws IOException {
      Properties properties2 = new Properties() {
         @Override
         public synchronized Object put(Object properties2, Object obj) {
            if (this.containsKey(properties2)) {
               throw new IllegalArgumentException("Duplicate identity property");
            } else {
               return super.put(properties2, obj);
            }
         }
      };

      try {
         properties2.load(new ByteArrayInputStream(bs6));
      } catch (IllegalArgumentException e2) {
         throw new IOException("Malformed identity properties", e2);
      }

      if (!properties2.stringPropertyNames().equals(IDENTITY_FIELDS)) {
         throw StrictJson.fail("Incomplete or unknown build identity fields");
      } else {
         return Identity.checked(
            properties2.getProperty("product"),
            properties2.getProperty("edition"),
            properties2.getProperty("minecraftVersion"),
            properties2.getProperty("loader"),
            properties2.getProperty("channel"),
            properties2.getProperty("flavor"),
            properties2.getProperty("larpVersion"),
            properties2.getProperty("buildId")
         );
      }
   }

   private static void dependencies(JsonObject json3, Identity identity3, Host host3) throws IOException {
      StrictJson.number(json3, "schemaVersion", 1L, 1L);
      String text7 = StrictJson.string(json3, "environment", 16);
      if (!text7.equals("client")) {
         throw StrictJson.fail("Update is not a client mod");
      } else {
         JsonObject json4 = StrictJson.child(json3, "depends");
         if (!json4.keySet().containsAll(Set.of("minecraft", "java", "fabricloader"))) {
            throw StrictJson.fail("Missing required Fabric dependencies");
         } else {
            for (String text8 : json4.keySet()) {
               String text9 = switch (text8) {
                  case "minecraft" -> identity3.minecraft();
                  case "java" -> Integer.toString(host3.javaVersion());
                  case "fabricloader" -> host3.loaderVersion();
                  default -> null;
               };
               ArrayList list = new ArrayList();
               JsonElement json6 = json4.get(text8);
               if (json6.isJsonPrimitive() && json6.getAsJsonPrimitive().isString()) {
                  list.add(json6.getAsString());
               } else {
                  if (!json6.isJsonArray() || json6.getAsJsonArray().size() <= 0 || json6.getAsJsonArray().size() > 16) {
                     throw StrictJson.fail("Invalid Fabric dependency predicate");
                  }

                  for (JsonElement json5 : json6.getAsJsonArray()) {
                     if (!json5.isJsonPrimitive() || !json5.getAsJsonPrimitive().isString()) {
                        throw StrictJson.fail("Invalid Fabric dependency predicate");
                     }

                     list.add(json5.getAsString());
                  }
               }

               boolean flag2 = false;

               for (String text10 : (Iterable<String>) (Iterable<?>) list) {
                  if (text10.length() > 256) {
                     throw StrictJson.fail("Fabric dependency predicate limit");
                  }

                  if (text9 == null) {
                     if (!text10.equals("*")) {
                        throw StrictJson.fail("Cannot verify required dependency: " + text8);
                     }

                     flag2 = true;
                  } else {
                     try {
                        flag2 |= VersionPredicate.parse(text10).test(Version.parse(text9));
                     } catch (VersionParsingException versionParsingException) {
                        throw new IOException("Malformed Fabric dependency: " + text8, versionParsingException);
                     }
                  }
               }

               if (!flag2) {
                  throw StrictJson.fail("Incompatible Fabric dependency: " + text8);
               }
            }

            if (json3.has("breaks") && !StrictJson.child(json3, "breaks").isEmpty()) {
               throw StrictJson.fail("Artifact has unverified mod conflicts");
            }
         }
      }
   }

   private static String nativePath(String text11) throws IOException {
      return switch (text11) {
         case "linux-x64" -> "larp/native/linux-x64.so";
         case "windows-x64" -> "larp/native/windows-x64.dll";
         default -> throw StrictJson.fail("Unsupported native platform");
      };
   }

   private static boolean nativeHeader(String text12, byte[] bs7) {
      if (bs7.length < 64) {
         return false;
      } else if (text12.equals("linux-x64")) {
         return bs7[0] == 127
            && bs7[1] == 69
            && bs7[2] == 76
            && bs7[3] == 70
            && bs7[4] == 2
            && bs7[5] == 1
            && bs7[6] == 1
            && bs7[16] == 3
            && bs7[17] == 0
            && bs7[18] == 62
            && bs7[19] == 0
            && bs7[20] == 1
            && bs7[21] == 0
            && bs7[22] == 0
            && bs7[23] == 0;
      } else if (text12.equals("windows-x64") && bs7[0] == 77 && bs7[1] == 90) {
         long l4 = Integer.toUnsignedLong(ByteBuffer.wrap(bs7, 60, 4).order(ByteOrder.LITTLE_ENDIAN).getInt());
         if (l4 >= 64L && l4 <= bs7.length - 26) {
            int i7 = (int)l4;
            return bs7[i7] == 80
               && bs7[i7 + 1] == 69
               && bs7[i7 + 2] == 0
               && bs7[i7 + 3] == 0
               && (bs7[i7 + 4] & 255) == 100
               && (bs7[i7 + 5] & 255) == 134
               && (bs7[i7 + 24] & 255) == 11
               && bs7[i7 + 25] == 2;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private record Archive(Identity identity, JsonObject metadata, Map<String, byte[]> nativeHeaders) {
   }

   private record Central(long size, long crc, int method) {
   }
}
