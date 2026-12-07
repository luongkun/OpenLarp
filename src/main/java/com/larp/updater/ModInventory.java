package com.larp.updater;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

final class ModInventory {
   static final int MAX_DEPTH = 4;
   static final int MAX_NESTED_ARCHIVE_BYTES = 33554432;
   static final long MAX_CAPTURED_BYTES = 67108864L;
   static final int MAX_ARCHIVES = 256;
   private static final String OWNED_ID = "larp-client";

   private ModInventory() {
   }

   static boolean raw(byte[] bs, int i, ModInventory.Budget budget) throws IOException {
      if (i > 4 || ++budget.archives > 256) {
         throw StrictJson.fail("Nested archive depth or count limit");
      } else if (bs.length != 0 && bs.length <= (i == 0 ? 134217728L : 33554432L)) {
         ModInventory.Directory directory2 = central(bs);
         Map map = directory2.entries;
         int i2 = 0;
         HashSet set = new HashSet();
         byte[] bs2 = null;
         LinkedHashMap map2 = new LinkedHashMap();

         try (ZipInputStream zipInputStream = new ZipInputStream(new ByteArrayInputStream(bs), StandardCharsets.UTF_8)) {
            byte[] bs3 = new byte[65536];

            ZipEntry zipEntry;
            while ((zipEntry = zipInputStream.getNextEntry()) != null) {
               budget.entry();
               String text = zipEntry.getName();
               ArtifactVerifier.validName(text);
               ModInventory.Central central2 = (ModInventory.Central)map.get(text);
               if (central2 != null && set.add(text) && central2.method == zipEntry.getMethod() && central2.localOffset == i2) {
                  i2 = central2.nextLocalOffset;
                  boolean flag = text.endsWith(".jar") && !zipEntry.isDirectory();
                  int i3 = text.equals("fabric.mod.json") ? 131072 : (flag ? 33554432 : 0);
                  ByteArrayOutputStream byteArrayOutputStream = i3 > 0 ? new ByteArrayOutputStream() : null;
                  CRC32 cRC32 = new CRC32();
                  long l = 0L;

                  int i4;
                  while ((i4 = zipInputStream.read(bs3)) != -1) {
                     l += i4;
                     budget.expanded(i4);
                     if (l > central2.size || l > 134217728L) {
                        throw StrictJson.fail("Nested expanded entry limit");
                     }

                     cRC32.update(bs3, 0, i4);
                     if (byteArrayOutputStream != null) {
                        if (l > i3) {
                           throw StrictJson.fail("Nested resource byte limit");
                        }

                        if (flag) {
                           budget.capture(i4);
                        }

                        byteArrayOutputStream.write(bs3, 0, i4);
                     }
                  }

                  zipInputStream.closeEntry();
                  if (l == central2.size && cRC32.getValue() == central2.crc && zipEntry.getCrc() == central2.crc && zipEntry.getSize() == central2.size) {
                     if (text.equals("fabric.mod.json")) {
                        bs2 = byteArrayOutputStream.toByteArray();
                     } else if (flag) {
                        map2.put(text, byteArrayOutputStream.toByteArray());
                     }
                     continue;
                  }

                  throw StrictJson.fail("Nested archive CRC or size mismatch");
               }

               throw StrictJson.fail("Nested local/central mismatch");
            }
         } catch (IllegalArgumentException e) {
            throw new IOException("Malformed nested archive", e);
         }

         if (i2 == directory2.offset && set.equals(map.keySet())) {
            return bs2 == null ? false : declared(StrictJson.metadataObject(bs2), map2, i, budget, true);
         } else {
            throw StrictJson.fail("Missing nested archive local entries");
         }
      } else {
         throw StrictJson.fail("Nested archive byte limit");
      }
   }

   static boolean declared(JsonObject json2, Map<String, byte[]> map3, int i5, ModInventory.Budget budget2, boolean flag2) throws IOException {
      long l2 = json2.has("schemaVersion") ? StrictJson.number(json2, "schemaVersion", 0L, 1L) : 0L;
      String text2 = StrictJson.string(json2, "id", 64);
      validId(text2);
      String text3 = StrictJson.string(json2, "version", 128);
      if (text3.isEmpty()) {
         throw StrictJson.fail("Missing mod inventory version");
      } else {
         boolean flag3 = flag2 && "larp-client".equals(text2);
         if (l2 != 0L || !json2.has("jars") && !json2.has("provides")) {
            if (json2.has("provides")) {
               JsonElement json3 = json2.get("provides");
               if (!json3.isJsonArray() || json3.getAsJsonArray().size() > 128) {
                  throw StrictJson.fail("Invalid provided mod identifiers");
               }

               HashSet set2 = new HashSet();

               for (JsonElement json4 : json3.getAsJsonArray()) {
                  if (!json4.isJsonPrimitive() || !json4.getAsJsonPrimitive().isString()) {
                     throw StrictJson.fail("Invalid provided mod identifier");
                  }

                  String text4 = json4.getAsString();
                  validId(text4);
                  if (!set2.add(text4)) {
                     throw StrictJson.fail("Duplicate provided mod identifier");
                  }

                  flag3 |= flag2 && "larp-client".equals(text4);
               }
            }

            if (!json2.has("jars")) {
               return flag3;
            } else {
               JsonElement json5 = json2.get("jars");
               if (json5.isJsonArray() && json5.getAsJsonArray().size() <= 256) {
                  HashSet set3 = new HashSet();

                  for (JsonElement json6 : json5.getAsJsonArray()) {
                     if (!json6.isJsonObject()) {
                        throw StrictJson.fail("Invalid nested jar declaration");
                     }

                     JsonObject json7 = json6.getAsJsonObject();
                     String text5 = StrictJson.string(json7, "file", 1024);
                     ArtifactVerifier.validName(text5);
                     if (!text5.endsWith(".jar") || !set3.add(text5)) {
                        throw StrictJson.fail("Invalid or duplicate nested jar path");
                     }

                     byte[] bs4 = map3.get(text5);
                     if (bs4 == null) {
                        throw StrictJson.fail("Missing declared nested jar");
                     }

                     flag3 |= raw(bs4, i5 + 1, budget2);
                  }

                  return flag3;
               } else {
                  throw StrictJson.fail("Invalid nested jar declarations");
               }
            }
         } else {
            throw StrictJson.fail("Ambiguous legacy nested mod declarations");
         }
      }
   }

   private static void validId(String text6) throws IOException {
      if (!text6.matches("[a-z][a-z0-9_-]{1,63}")) {
         throw StrictJson.fail("Invalid Fabric mod identifier");
      }
   }

   private static ModInventory.Directory central(byte[] bs5) throws IOException {
      int i6 = -1;

      for (int i7 = bs5.length - 22; i7 >= Math.max(0, bs5.length - 65557); i7--) {
         if (u32(bs5, i7) == 101010256L && i7 + 22L + u16(bs5, i7 + 20) == bs5.length) {
            i6 = i7;
            break;
         }
      }

      if (i6 >= 0 && u16(bs5, i6 + 4) == 0 && u16(bs5, i6 + 6) == 0 && u16(bs5, i6 + 8) == u16(bs5, i6 + 10)) {
         int i17 = u16(bs5, i6 + 10);
         long l3 = u32(bs5, i6 + 12);
         long l4 = u32(bs5, i6 + 16);
         if (i17 != 65535 && l4 + l3 == i6 && l4 <= bs5.length && l3 <= bs5.length) {
            int i8 = (int)l4;
            LinkedHashMap map4 = new LinkedHashMap();
            HashSet set4 = new HashSet();
            long l5 = 0L;
            int i9 = 0;

            while (i9 < i17) {
               if (i8 <= i6 - 46 && u32(bs5, i8) == 33639248L) {
                  int i10 = u16(bs5, i8 + 8);
                  int i11 = u16(bs5, i8 + 10);
                  int i12 = u16(bs5, i8 + 28);
                  long l6 = u32(bs5, i8 + 16);
                  long l7 = u32(bs5, i8 + 20);
                  long l8 = u32(bs5, i8 + 24);
                  long l9 = u32(bs5, i8 + 42);
                  int i13 = i8 + 46 + i12 + u16(bs5, i8 + 30) + u16(bs5, i8 + 32);
                  if (i13 <= i6
                     && i12 != 0
                     && l9 < l4
                     && set4.add(l9)
                     && (i10 & 1) == 0
                     && (i11 == 0 || i11 == 8)
                     && l7 <= bs5.length
                     && l8 <= 134217728L
                     && u16(bs5, i8 + 34) == 0) {
                     String text7;
                     try {
                        text7 = StandardCharsets.UTF_8
                           .newDecoder()
                           .onMalformedInput(CodingErrorAction.REPORT)
                           .decode(ByteBuffer.wrap(bs5, i8 + 46, i12))
                           .toString();
                     } catch (CharacterCodingException characterCodingException) {
                        throw StrictJson.fail("Invalid nested ZIP name encoding");
                     }

                     ArtifactVerifier.validName(text7);
                     if (l9 <= l4 - 30L && u32(bs5, (int)l9) == 67324752L) {
                        int i14 = (int)l9;
                        int i15 = u16(bs5, i14 + 26);
                        int i16 = u16(bs5, i14 + 28);
                        long l10 = l9 + 30L + i15 + i16;
                        long l11 = l10 + l7;
                        if (i15 == i12
                           && l10 <= l4
                           && l11 <= l4
                           && u16(bs5, i14 + 6) == i10
                           && u16(bs5, i14 + 8) == i11
                           && Arrays.equals(bs5, i8 + 46, i8 + 46 + i12, bs5, i14 + 30, i14 + 30 + i15)) {
                           if ((i10 & 8) != 0) {
                              if (l11 > l4 - 12L) {
                                 throw StrictJson.fail("Truncated nested data descriptor");
                              }

                              l11 += u32(bs5, (int)l11) == 134695760L ? 16L : 12L;
                              if (l11 > l4) {
                                 throw StrictJson.fail("Truncated nested data descriptor");
                              }
                           }

                           l5 += l8;
                           if (l5 <= 536870912L && (!text7.endsWith("/") || l8 == 0L)) {
                              if (map4.putIfAbsent(text7, new ModInventory.Central(l8, l6, i11, i14, (int)l11)) != null) {
                                 throw StrictJson.fail("Duplicate nested ZIP entry");
                              }

                              i8 = i13;
                              i9++;
                              continue;
                           }

                           throw StrictJson.fail("Nested declared expanded limit");
                        }

                        throw StrictJson.fail("Ambiguous nested local header");
                     }

                     throw StrictJson.fail("Invalid nested local header offset");
                  }

                  throw StrictJson.fail("Unsafe nested ZIP directory entry");
               }

               throw StrictJson.fail("Malformed nested ZIP directory entry");
            }

            if (i8 != i6) {
               throw StrictJson.fail("Nested ZIP directory size mismatch");
            } else {
               return new ModInventory.Directory(map4, (int)l4);
            }
         } else {
            throw StrictJson.fail("Unsupported nested ZIP directory bounds");
         }
      } else {
         throw StrictJson.fail("Missing or ambiguous nested ZIP directory");
      }
   }

   private static int u16(byte[] bs6, int i18) {
      return Short.toUnsignedInt(ByteBuffer.wrap(bs6, i18, 2).order(ByteOrder.LITTLE_ENDIAN).getShort());
   }

   private static long u32(byte[] bs7, int i19) {
      return Integer.toUnsignedLong(ByteBuffer.wrap(bs7, i19, 4).order(ByteOrder.LITTLE_ENDIAN).getInt());
   }

   static final class Budget {
      long expanded;
      long captured;
      int entries;
      int archives;

      void expanded(long l12) throws IOException {
         this.expanded += l12;
         if (this.expanded > 536870912L) {
            throw StrictJson.fail("Nested aggregate expanded limit");
         }
      }

      void capture(long l13) throws IOException {
         this.captured += l13;
         if (this.captured > 67108864L) {
            throw StrictJson.fail("Nested aggregate capture limit");
         }
      }

      void entry() throws IOException {
         if (++this.entries > 65535) {
            throw StrictJson.fail("Nested aggregate entry limit");
         }
      }
   }

   private record Central(long size, long crc, int method, int localOffset, int nextLocalOffset) {
   }

   private record Directory(Map<String, ModInventory.Central> entries, int offset) {
   }
}
