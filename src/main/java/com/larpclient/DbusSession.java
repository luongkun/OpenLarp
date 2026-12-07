package com.larpclient;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.CancelledKeyException;
import java.nio.channels.ClosedSelectorException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

final class DbusSession implements AutoCloseable {
   static final int INT_VALUE = 1048576;
   private static final int INT_VALUE2 = 32;
   private static final int INT_VALUE3 = 65536;
   private final SocketChannel socketChannel;
   private final Selector selector;
   private int intValue;
   private volatile boolean flag;

   DbusSession(SocketChannel socketChannel2, String text2, long l) throws IOException, InterruptedException {
      this.socketChannel = socketChannel2;
      socketChannel2.configureBlocking(false);
      this.selector = Selector.open();

      try {
         socketChannel2.register(this.selector, 0);
         this.authenticate(text2, l);
         if (this.call("org.freedesktop.DBus", "/org/freedesktop/DBus", "org.freedesktop.DBus", "Hello", l) == null) {
            throw new IOException("D-Bus session refused Hello");
         }
      } catch (InterruptedException | RuntimeException | IOException e) {
         this.selector.close();
         throw e;
      }
   }

   static DbusSession connect(long l2) throws IOException, InterruptedException {
      String text3 = uid();
      IOException e2 = null;

      for (String text4 : parseAddresses(System.getenv("DBUS_SESSION_BUS_ADDRESS"), System.getenv("XDG_RUNTIME_DIR"), text3)) {
         if (Files.exists(Path.of(text4))) {
            SocketChannel socketChannel3 = null;

            try {
               socketChannel3 = SocketChannel.open(UnixDomainSocketAddress.of(text4));
               DbusSession dbusSession = new DbusSession(socketChannel3, text3, l2);
               socketChannel3 = null;
               return dbusSession;
            } catch (IOException e3) {
               e2 = e3;
            } finally {
               if (socketChannel3 != null) {
                  socketChannel3.close();
               }
            }
         }
      }

      throw e2 != null ? e2 : new IOException("No D-Bus session socket found");
   }

   static List<String> parseAddresses(String text5, String text6, String text7) {
      LinkedHashSet linkedHashSet = new LinkedHashSet();
      if (text5 != null) {
         for (String text8 : text5.split(";")) {
            int i2 = text8.indexOf(58);
            if (i2 >= 0 && text8.substring(0, i2).equals("unix")) {
               for (String text9 : text8.substring(i2 + 1).split(",")) {
                  if (text9.startsWith("path=")) {
                     String text10 = unescape(text9.substring(5));
                     if (text10 != null && !text10.isEmpty()) {
                        linkedHashSet.add(text10);
                     }
                  }
               }
            }
         }
      }

      if (text6 != null && text6.startsWith("/")) {
         linkedHashSet.add(text6.replaceAll("/+$", "") + "/bus");
      }

      if (text7 != null && text7.matches("\\d{1,10}")) {
         linkedHashSet.add("/run/user/" + text7 + "/bus");
      }

      return List.copyOf(linkedHashSet);
   }

   private static String unescape(String text11) {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

      for (int i3 = 0; i3 < text11.length(); i3++) {
         char c = text11.charAt(i3);
         if (c != '%') {
            byteArrayOutputStream.write(c);
         } else {
            if (i3 + 2 >= text11.length()) {
               return null;
            }

            int i4 = Character.digit(text11.charAt(i3 + 1), 16);
            int i5 = Character.digit(text11.charAt(i3 + 2), 16);
            if (i4 < 0 || i5 < 0) {
               return null;
            }

            byteArrayOutputStream.write(i4 << 4 | i5);
            i3 += 2;
         }
      }

      return byteArrayOutputStream.toString(StandardCharsets.UTF_8);
   }

   private static String uid() throws IOException {
      try {
         return String.valueOf(Files.getAttribute(Path.of("/proc/self"), "unix:uid"));
      } catch (IllegalArgumentException | UnsupportedOperationException unsupportedOperationException) {
         throw new IOException("Cannot determine the Linux user for D-Bus", unsupportedOperationException);
      }
   }

   private void authenticate(String text12, long l3) throws IOException, InterruptedException {
      StringBuilder builder = new StringBuilder();

      for (byte b2 : text12.getBytes(StandardCharsets.US_ASCII)) {
         builder.append(String.format(Locale.ROOT, "%02x", b2));
      }

      this.writeFully(ByteBuffer.wrap(("\u0000AUTH EXTERNAL " + builder + "\r\n").getBytes(StandardCharsets.US_ASCII)), l3);
      if (!this.readAuthLine(l3).startsWith("OK ")) {
         throw new IOException("D-Bus session rejected authentication");
      } else {
         this.writeFully(ByteBuffer.wrap("BEGIN\r\n".getBytes(StandardCharsets.US_ASCII)), l3);
      }
   }

   private String readAuthLine(long l4) throws IOException, InterruptedException {
      StringBuilder builder2 = new StringBuilder();
      ByteBuffer buffer = ByteBuffer.allocate(1);

      while (builder2.length() < 512) {
         this.readFully(buffer.clear(), l4);
         char c2 = (char)(buffer.get(0) & 255);
         if (c2 == '\n') {
            return builder2.toString().strip();
         }

         builder2.append(c2);
      }

      throw new IOException("Oversized D-Bus authentication reply");
   }

   List<Object> call(String text13, String text14, String text15, String text16, long l5, String... var7) throws IOException, InterruptedException {
      this.intValue = this.intValue == Integer.MAX_VALUE ? 1 : this.intValue + 1;
      int i6 = this.intValue;
      this.writeFully(encodeCall(i6, text13, text14, text15, text16, var7), l5);

      while (System.nanoTime() - l5 < 0L) {
         DbusSession.Message message2 = new DbusSession.Message(this.readMessage(l5));
         if (message2.longValue == i6 && (message2.intValue4 == 2 || message2.intValue4 == 3)) {
            return message2.intValue4 == 3 ? null : message2.readBody();
         }
      }

      throw new IOException("D-Bus request timed out");
   }

   static ByteBuffer encodeCall(int i7, String text17, String text18, String text19, String text20, String... var5) {
      ByteBuffer buffer2 = ByteBuffer.allocate(4096).order(ByteOrder.LITTLE_ENDIAN);
      buffer2.put((byte)108).put((byte)1).put((byte)0).put((byte)1).putInt(0).putInt(i7).putInt(0);
      putHeaderField(buffer2, 1, "o", text18);
      putHeaderField(buffer2, 6, "s", text17);
      putHeaderField(buffer2, 2, "s", text19);
      putHeaderField(buffer2, 3, "s", text20);
      if (var5.length > 0) {
         putHeaderField(buffer2, 8, "g", "s".repeat(var5.length));
      }

      buffer2.putInt(12, buffer2.position() - 16);
      align(buffer2, 8);
      int i8 = buffer2.position();

      for (String text21 : var5) {
         putSignature(buffer2, text21);
      }

      buffer2.putInt(4, buffer2.position() - i8);
      return buffer2.flip();
   }

   private static void putHeaderField(ByteBuffer buffer3, int i9, String text22, String text23) {
      align(buffer3, 8);
      buffer3.put((byte)i9);
      putString(buffer3, text22);
      if (text22.equals("g")) {
         putString(buffer3, text23);
      } else {
         putSignature(buffer3, text23);
      }
   }

   private static void align(ByteBuffer buffer4, int i10) {
      while (buffer4.position() % i10 != 0) {
         buffer4.put((byte)0);
      }
   }

   private static void putSignature(ByteBuffer buffer5, String text24) {
      byte[] bs = text24.getBytes(StandardCharsets.UTF_8);
      align(buffer5, 4);
      buffer5.putInt(bs.length).put(bs).put((byte)0);
   }

   private static void putString(ByteBuffer buffer6, String text25) {
      byte[] bs2 = text25.getBytes(StandardCharsets.US_ASCII);
      buffer6.put((byte)bs2.length).put(bs2).put((byte)0);
   }

   private ByteBuffer readMessage(long l6) throws IOException, InterruptedException {
      ByteBuffer buffer7 = ByteBuffer.allocate(16);
      this.readFully(buffer7, l6);
      byte b3 = buffer7.get(0);
      if (b3 != 108 && b3 != 66) {
         throw new IOException("Invalid D-Bus message");
      } else {
         buffer7.order(b3 == 108 ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
         long l7 = buffer7.getInt(12) & 4294967295L;
         long l8 = buffer7.getInt(4) & 4294967295L;
         long l9 = (16L + l7 + 7L & -8L) + l8;
         if (buffer7.get(3) == 1 && l9 <= 1048576L) {
            ByteBuffer buffer8 = ByteBuffer.allocate((int)l9).order(buffer7.order());
            buffer8.put(buffer7.flip());
            this.readFully(buffer8, l6);
            return buffer8.flip();
         } else {
            throw new IOException("Unsupported or oversized D-Bus message");
         }
      }
   }

   private void readFully(ByteBuffer buffer9, long l10) throws IOException, InterruptedException {
      while (buffer9.hasRemaining()) {
         int i11 = this.socketChannel.read(buffer9);
         if (i11 < 0) {
            throw new EOFException("D-Bus session closed the connection");
         }

         if (i11 == 0) {
            this.await(1, l10);
         }
      }
   }

   private void writeFully(ByteBuffer buffer10, long l11) throws IOException, InterruptedException {
      while (buffer10.hasRemaining()) {
         if (this.socketChannel.write(buffer10) == 0) {
            this.await(4, l11);
         }
      }
   }

   private void await(int i12, long l12) throws IOException, InterruptedException {
      if (this.flag) {
         throw new IOException("D-Bus session closed");
      } else {
         long l13 = l12 - System.nanoTime();
         if (l13 <= 0L) {
            throw new IOException("D-Bus request timed out");
         } else {
            try {
               SelectionKey selectionKey = this.socketChannel.keyFor(this.selector);
               if (selectionKey == null) {
                  throw new IOException("D-Bus session closed");
               }

               selectionKey.interestOps(i12);
               this.selector.select(Math.max(1L, TimeUnit.NANOSECONDS.toMillis(l13)));
               this.selector.selectedKeys().clear();
            } catch (CancelledKeyException | ClosedSelectorException closedSelectorException) {
               throw new IOException("D-Bus session closed", closedSelectorException);
            }

            if (Thread.interrupted()) {
               throw new InterruptedException("D-Bus request interrupted");
            } else if (this.flag) {
               throw new IOException("D-Bus session closed");
            }
         }
      }
   }

   @Override
   public void close() {
      this.flag = true;

      try {
         this.socketChannel.close();
      } catch (IOException e5) {
      }

      try {
         this.selector.close();
      } catch (IOException e4) {
      }
   }

   static final class Message {
      private final ByteBuffer byteBuffer;
      private final int intValue;
      private int intValue2;
      private int intValue3;
      final int intValue4;
      long longValue;
      private String text = "";

      Message(ByteBuffer buffer11) throws IOException {
         this.byteBuffer = buffer11;
         if (buffer11.limit() < 16) {
            throw getIOException();
         } else {
            this.intValue4 = buffer11.get(1);
            this.intValue = (int)(16L + (buffer11.getInt(12) & 4294967295L) + 7L & -8L);
            this.intValue2 = 12;
            Object obj = this.readValue("a(yv)", new int[1], 0);
            if (obj instanceof List) {
               for (Object obj2 : (List)obj) {
                  List list = (List)obj2;
                  long l14 = (Long)list.get(0);
                  if (l14 == 5L && list.get(1) instanceof Long longValue2) {
                     this.longValue = longValue2;
                  }

                  if (l14 == 8L && list.get(1) instanceof String text26) {
                     this.text = text26;
                  }

                  if (l14 == 9L && !Long.valueOf(0L).equals(list.get(1))) {
                     throw new IOException("Unexpected D-Bus file descriptors");
                  }
               }

               if (this.intValue2 > this.intValue || this.intValue > buffer11.limit()) {
                  throw getIOException();
               }
            } else {
               throw getIOException();
            }
         }
      }

      List<Object> readBody() throws IOException {
         this.intValue2 = this.intValue;
         ArrayList list2 = new ArrayList();
         int[] is = new int[]{0};

         while (is[0] < this.text.length()) {
            list2.add(this.readValue(this.text, is, 0));
         }

         if (this.intValue2 != this.byteBuffer.limit()) {
            throw getIOException();
         } else {
            return list2;
         }
      }

      private Object readValue(String text27, int[] is2, int i13) throws IOException {
         if (i13 <= 32 && is2[0] < text27.length() && ++this.intValue3 <= 65536) {
            char c3 = text27.charAt((int)(is2[0]++));
            switch (c3) {
               case '(':
                  this.alignOffset(8, 0);
                  ArrayList list4 = new ArrayList();

                  while (is2[0] < text27.length() && text27.charAt(is2[0]) != ')') {
                     list4.add(this.readValue(text27, is2, i13 + 1));
                  }

                  if (is2[0]++ < text27.length() && !list4.isEmpty()) {
                     return list4;
                  } else {
                     throw getIOException();
                  }
               case 'a':
                  long l15 = this.byteBuffer.getInt(this.alignOffset(4, 4)) & 4294967295L;
                  int i16 = skipType(text27, is2[0], i13 + 1);
                  String text29 = text27.substring(is2[0], i16);
                  is2[0] = i16;
                  this.alignOffset(alignmentOf(text29.charAt(0)), 0);
                  if (l15 > this.byteBuffer.limit() - this.intValue2) {
                     throw getIOException();
                  } else {
                     int i14 = this.intValue2 + (int)l15;
                     if (text29.charAt(0) == '{') {
                        LinkedHashMap map = new LinkedHashMap();

                        while (this.intValue2 < i14) {
                           this.alignOffset(8, 0);
                           int[] is4 = new int[]{1};
                           Object obj4 = this.readValue(text29, is4, i13 + 1);
                           map.put(obj4, this.readValue(text29, is4, i13 + 1));
                           if (is4[0] != text29.length() - 1) {
                              throw getIOException();
                           }
                        }

                        if (this.intValue2 != i14) {
                           throw getIOException();
                        }

                        return map;
                     } else {
                        ArrayList list3 = new ArrayList();

                        while (this.intValue2 < i14) {
                           list3.add(this.readValue(text29, new int[1], i13 + 1));
                        }

                        if (this.intValue2 != i14) {
                           throw getIOException();
                        }

                        return list3;
                     }
                  }
               case 'b':
                  int i15 = this.byteBuffer.getInt(this.alignOffset(4, 4));
                  if (i15 != 0 && i15 != 1) {
                     throw getIOException();
                  }

                  return i15 == 1;
               case 'd':
                  return this.byteBuffer.getDouble(this.alignOffset(8, 8));
               case 'g':
                  return this.readAuthLine(this.byteBuffer.get(this.alignOffset(1, 1)) & 255);
               case 'h':
               case 'u':
                  return this.byteBuffer.getInt(this.alignOffset(4, 4)) & 4294967295L;
               case 'i':
                  return (long)this.byteBuffer.getInt(this.alignOffset(4, 4));
               case 'n':
                  return (long)this.byteBuffer.getShort(this.alignOffset(2, 2));
               case 'o':
               case 's':
                  return this.readAuthLine(this.byteBuffer.getInt(this.alignOffset(4, 4)) & 4294967295L);
               case 'q':
                  return (long)(this.byteBuffer.getShort(this.alignOffset(2, 2)) & '\uffff');
               case 't':
               case 'x':
                  return this.byteBuffer.getLong(this.alignOffset(8, 8));
               case 'v':
                  String text28 = this.readAuthLine(this.byteBuffer.get(this.alignOffset(1, 1)) & 255);
                  int[] is3 = new int[]{0};
                  Object obj3 = this.readValue(text28, is3, i13 + 1);
                  if (is3[0] != text28.length()) {
                     throw getIOException();
                  }

                  return obj3;
               case 'y':
                  return (long)(this.byteBuffer.get(this.alignOffset(1, 1)) & 255);
               default:
                  throw getIOException();
            }
         } else {
            throw getIOException();
         }
      }

      private String readAuthLine(long l16) throws IOException {
         if (l16 > this.byteBuffer.limit()) {
            throw getIOException();
         } else {
            int i17 = this.alignOffset(1, (int)l16 + 1);
            if (this.byteBuffer.get(i17 + (int)l16) != 0) {
               throw getIOException();
            } else {
               byte[] bs3 = new byte[(int)l16];
               this.byteBuffer.get(i17, bs3);
               return new String(bs3, StandardCharsets.UTF_8);
            }
         }
      }

      private int alignOffset(int i18, int i19) throws IOException {
         int i20 = this.intValue2 + i18 - 1 & -i18;
         if (i20 >= this.intValue2 && i20 <= this.byteBuffer.limit() - i19) {
            this.intValue2 = i20 + i19;
            return i20;
         } else {
            throw getIOException();
         }
      }

      private static int skipType(String text30, int i21, int i22) throws IOException {
         if (i22 <= 32 && i21 < text30.length()) {
            char c4 = text30.charAt(i21);
            if (c4 == 'a') {
               return skipType(text30, i21 + 1, i22 + 1);
            } else if (c4 == '(' || c4 == '{') {
               int i23 = c4 == '(' ? 41 : 125;
               int i24 = i21 + 1;

               while (i24 < text30.length() && text30.charAt(i24) != i23) {
                  i24 = skipType(text30, i24, i22 + 1);
               }

               if (i24 < text30.length() && i24 != i21 + 1) {
                  return i24 + 1;
               } else {
                  throw getIOException();
               }
            } else if ("ybnqiuxtdsogvh".indexOf(c4) < 0) {
               throw getIOException();
            } else {
               return i21 + 1;
            }
         } else {
            throw getIOException();
         }
      }

      private static int alignmentOf(char c5) {
         return switch (c5) {
            case '(', 'd', 't', 'x', '{' -> 8;
            case 'g', 'v', 'y' -> 1;
            case 'n', 'q' -> 2;
            default -> 4;
         };
      }

      private static IOException getIOException() {
         return new IOException("Invalid D-Bus message");
      }
   }
}
