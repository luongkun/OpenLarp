package com.larpclient;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.NativeLong;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.TreeSet;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

public final class HardwareIdentity {
   static final Path PATH = Path.of(System.getProperty("user.home"), ".config", "larp-client");
   private static String text;

   private HardwareIdentity() {
   }

   public static synchronized String hardwareId() {
      throw new IllegalStateException("Hardware identity is not used by this runtime");
   }

   private static String hash(String text2, String text3) {
      return "hw2_" + DeviceIdentityStore.hash("larp-hardware-v2\n" + text2 + "\n" + text3);
   }

   private static String windowsSmbiosUuid() throws IOException {
      Function fn = NativeLibrary.getInstance("kernel32").getFunction("GetSystemFirmwareTable", 63);
      int i = fn.invokeInt(new Object[]{1381190978, 0, null, 0});
      if (i >= 8 && i <= 1048576) {
         Memory memory = new Memory(i);

         String text4;
         try {
            int i2 = fn.invokeInt(new Object[]{1381190978, 0, memory, i});
            if (i2 != i) {
               throw new IOException("SMBIOS table read failed");
            }

            text4 = parseSmbiosUuid(memory.getByteArray(0L, i2));
         } catch (Throwable t) {
            try {
               memory.close();
            } catch (Throwable t2) {
               t.addSuppressed(t2);
            }

            throw t;
         }

         memory.close();
         return text4;
      } else {
         throw new IOException("Invalid SMBIOS table size");
      }
   }

   static String parseSmbiosUuid(byte[] bs) throws IOException {
      if (bs.length < 8) {
         throw new IOException("Missing SMBIOS header");
      } else {
         int i3 = ByteBuffer.wrap(bs, 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
         if (i3 >= 4 && i3 == bs.length - 8) {
            int i4 = bs.length;
            int i5 = 8;

            while (i5 + 4 <= i4) {
               int i6 = Byte.toUnsignedInt(bs[i5]);
               int i7 = Byte.toUnsignedInt(bs[i5 + 1]);
               if (i7 < 4 || i7 > i4 - i5) {
                  throw new IOException("Invalid SMBIOS structure");
               }

               if (i6 == 1) {
                  if (i7 < 24) {
                     throw new IOException("Missing SMBIOS system UUID");
                  }

                  String text5 = HexFormat.of().formatHex(bs, i5 + 8, i5 + 24);
                  if (!text5.equals("0".repeat(32)) && !text5.equals("f".repeat(32))) {
                     return text5;
                  }

                  throw new IOException("Unavailable SMBIOS system UUID");
               }

               if (i6 == 127) {
                  break;
               }

               int i8 = i5 + i7;

               while (i8 + 1 < i4 && (bs[i8] != 0 || bs[i8 + 1] != 0)) {
                  i8++;
               }

               if (i8 + 1 >= i4) {
                  throw new IOException("Unterminated SMBIOS structure");
               }

               i5 = i8 + 2;
            }

            throw new IOException("Missing SMBIOS system UUID");
         } else {
            throw new IOException("Invalid SMBIOS data length");
         }
      }
   }

   private static String macPlatformId() throws IOException {
      NativeLibrary nativeLibrary = NativeLibrary.getInstance("/System/Library/Frameworks/IOKit.framework/IOKit");
      NativeLibrary nativeLibrary2 = NativeLibrary.getInstance("/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation");
      Pointer pointer = nativeLibrary.getFunction("IOServiceMatching").invokePointer(new Object[]{"IOPlatformExpertDevice"});
      if (pointer == null) {
         throw new IOException("IOKit platform matching failed");
      } else {
         int i9 = nativeLibrary.getFunction("IOServiceGetMatchingService").invokeInt(new Object[]{0, pointer});
         if (i9 == 0) {
            throw new IOException("IOKit platform device is unavailable");
         } else {
            Pointer pointer2 = null;
            Pointer pointer3 = null;

            String text6;
            try {
               pointer2 = nativeLibrary2.getFunction("CFStringCreateWithCString").invokePointer(new Object[]{null, "IOPlatformUUID", 134217984});
               if (pointer2 == null) {
                  throw new IOException("Platform UUID key allocation failed");
               }

               pointer3 = nativeLibrary.getFunction("IORegistryEntryCreateCFProperty").invokePointer(new Object[]{i9, pointer2, null, 0});
               if (pointer3 == null) {
                  throw new IOException("IOPlatformUUID is unavailable");
               }

               Object obj = nativeLibrary2.getFunction("CFGetTypeID").invoke(NativeLong.class, new Object[]{pointer3});
               if (!obj.equals(nativeLibrary2.getFunction("CFStringGetTypeID").invoke(NativeLong.class, new Object[0]))) {
                  throw new IOException("IOPlatformUUID is not a string");
               }

               Memory memory2 = new Memory(64L);

               try {
                  memory2.clear();
                  int i10 = nativeLibrary2.getFunction("CFStringGetCString").invokeInt(new Object[]{pointer3, memory2, new NativeLong(64L), 134217984});
                  if ((i10 & 0xFF) == 0) {
                     throw new IOException("IOPlatformUUID read failed");
                  }

                  text6 = memory2.getString(0L, "US-ASCII");
               } catch (Throwable t3) {
                  try {
                     memory2.close();
                  } catch (Throwable t4) {
                     t3.addSuppressed(t4);
                  }

                  throw t3;
               }

               memory2.close();
            } finally {
               if (pointer3 != null) {
                  nativeLibrary2.getFunction("CFRelease").invokeVoid(new Object[]{pointer3});
               }

               if (pointer2 != null) {
                  nativeLibrary2.getFunction("CFRelease").invokeVoid(new Object[]{pointer2});
               }

               nativeLibrary.getFunction("IOObjectRelease").invokeInt(new Object[]{i9});
            }

            return text6;
         }
      }
   }

   static String normalizeUuid(String text7) throws IOException {
      String text8 = text7.trim().toLowerCase(Locale.ROOT);
      if (!text8.matches("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}")) {
         throw new IOException("Invalid macOS platform UUID");
      } else {
         String text9 = text8.replace("-", "");
         if (!text9.equals("0".repeat(32)) && !text9.equals("f".repeat(32))) {
            return text9;
         } else {
            throw new IOException("Unavailable macOS platform UUID");
         }
      }
   }

   static String linuxMachineId(Path path, Path path2, UnaryOperator<String> unaryOperator) throws IOException {
      String text10 = readId(path).toLowerCase(Locale.ROOT);
      if (text10.matches("[a-f0-9]{32}") && !text10.equals("0".repeat(32))) {
         TreeSet treeSet = new TreeSet();
         TreeSet treeSet2 = new TreeSet();
         int i11 = 0;
         int i12 = 0;
         Throwable t5 = null;

         try (Stream stream2 = Files.list(path2)) {
            for (Path path3 : (Iterable<Path>) (Iterable<?>) stream2.toList()) {
               if (Files.isDirectory(path3.resolve("device"))) {
                  i11++;
                  if (readId(path3.resolve("addr_assign_type")).equals("0")) {
                     String text12 = readId(path3.resolve("address")).toLowerCase(Locale.ROOT);
                     if (isValidMac(text12)) {
                        treeSet.add(text12);
                     }
                  } else {
                     i12++;

                     try {
                        String text11 = Objects.requireNonNullElse(unaryOperator.apply(path3.getFileName().toString()), "").toLowerCase(Locale.ROOT);
                        if (isValidMac(text11)) {
                           treeSet2.add(text11);
                        }
                     } catch (LinkageError | RuntimeException e) {
                        if (t5 == null) {
                           t5 = e;
                        }
                     }
                  }
               }
            }
         }

         if (treeSet.isEmpty()) {
            treeSet = treeSet2;
         }

         if (treeSet.isEmpty()) {
            throw new IOException("No permanent physical network identity available (physical adapters " + i11 + ", changed or random " + i12 + ")", t5);
         } else {
            return hash("linux-machine-nic", text10 + "\n" + String.join("\n", treeSet));
         }
      } else {
         throw new IOException("Invalid Linux machine ID");
      }
   }

   private static boolean isValidMac(String text13) {
      return text13.matches("[a-f0-9]{2}(:[a-f0-9]{2}){5}") && !text13.equals("00:00:00:00:00:00") ? (Integer.parseInt(text13.substring(0, 2), 16) & 3) == 0 : false;
   }

   private static String macAddressOf(String text14) {
      byte[] bs2 = text14.getBytes(StandardCharsets.UTF_8);
      if (bs2.length != 0 && bs2.length < 16) {
         NativeLibrary nativeLibrary3 = NativeLibrary.getInstance(Platform.C_LIBRARY_NAME);
         int i13 = nativeLibrary3.getFunction("socket").invokeInt(new Object[]{2, 2, 0});
         if (i13 < 0) {
            throw new IllegalStateException("Network query socket failed, errno " + Native.getLastError());
         } else {
            String text15;
            try {
               Memory memory3 = new Memory(40L);

               try {
                  Memory memory4 = new Memory(40L);

                  try {
                     memory3.clear();
                     memory4.clear();
                     memory3.write(0L, bs2, 0, bs2.length);
                     memory3.setPointer(16L, memory4);
                     memory4.setInt(0L, 32);
                     memory4.setInt(4L, 32);
                     if (nativeLibrary3.getFunction("ioctl").invokeInt(new Object[]{i13, new NativeLong(35142L), memory3}) != 0) {
                        throw new IllegalStateException("Burned-in address query failed, errno " + Native.getLastError());
                     }

                     text15 = memory4.getInt(4L) == 6 ? HexFormat.ofDelimiter(":").formatHex(memory4.getByteArray(8L, 6)) : null;
                  } catch (Throwable t9) {
                     try {
                        memory4.close();
                     } catch (Throwable t7) {
                        t9.addSuppressed(t7);
                     }

                     throw t9;
                  }

                  memory4.close();
               } catch (Throwable t8) {
                  try {
                     memory3.close();
                  } catch (Throwable t6) {
                     t8.addSuppressed(t6);
                  }

                  throw t8;
               }

               memory3.close();
            } finally {
               nativeLibrary3.getFunction("close").invokeInt(new Object[]{i13});
            }

            return text15;
         }
      } else {
         return null;
      }
   }

   private static String readId(Path path4) throws IOException {
      String text16;
      try (InputStream inputStream = Files.newInputStream(path4)) {
         byte[] bs3 = inputStream.readNBytes(257);
         if (bs3.length > 256) {
            throw new IOException("Oversize machine identifier");
         }

         text16 = new String(bs3, StandardCharsets.US_ASCII).trim();
      }

      return text16;
   }
}
