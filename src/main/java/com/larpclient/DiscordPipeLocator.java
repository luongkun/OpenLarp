package com.larpclient;

import java.io.EOFException;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ByteChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

final class DiscordPipeLocator {
   static final int INT_VALUE = 65536;

   static List<String> candidatePaths(String text, Map<String, String> map) {
      ArrayList list = new ArrayList();
      if (text.toLowerCase(Locale.ROOT).startsWith("windows")) {
         for (int i = 0; i < 10; i++) {
            list.add("\\\\?\\pipe\\discord-ipc-" + i);
         }
      } else {
         LinkedHashSet linkedHashSet = new LinkedHashSet();

         for (String text2 : List.of("XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP")) {
            String text3 = map.get(text2);
            if (text3 != null && !text3.isBlank()) {
               linkedHashSet.add(text3);
            }
         }

         linkedHashSet.add("/tmp");

         for (String text5 : (Iterable<String>) (Iterable<?>) linkedHashSet) {
            for (String text4 : List.of("", "app/com.discordapp.Discord", "snap.discord")) {
               for (int i2 = 0; i2 < 10; i2++) {
                  list.add(Path.of(text5).resolve(text4).resolve("discord-ipc-" + i2).toString());
               }
            }
         }
      }

      return List.copyOf(list);
   }

   static ByteChannel open(String text6) throws IOException {
      if (text6.startsWith("\\\\?\\pipe\\")) {
         return new DiscordPipeChannel(text6);
      } else {
         SocketChannel socketChannel = SocketChannel.open(StandardProtocolFamily.UNIX);

         try {
            socketChannel.configureBlocking(false);
            socketChannel.connect(UnixDomainSocketAddress.of(text6));
            long l = System.nanoTime() + TimeUnit.SECONDS.toNanos(1L);

            while (!socketChannel.finishConnect()) {
               if (System.nanoTime() >= l) {
                  throw new IOException("Discord socket connect timed out");
               }

               sleepBriefly();
            }

            socketChannel.configureBlocking(true);
            return socketChannel;
         } catch (RuntimeException | IOException e) {
            socketChannel.close();
            throw e;
         }
      }
   }

   static void writeFrame(ByteChannel byteChannel, int i3, byte[] bs) throws IOException {
      if (bs.length > 65536) {
         throw new IOException("Oversized Discord IPC frame");
      } else {
         ByteBuffer buffer = ByteBuffer.allocate(8 + bs.length).order(ByteOrder.LITTLE_ENDIAN);
         buffer.putInt(i3).putInt(bs.length).put(bs).flip();

         while (buffer.hasRemaining()) {
            if (byteChannel.write(buffer) == 0) {
               sleepBriefly();
            }
         }
      }
   }

   static DiscordPipeLocator.OpcodeData readFrame(ByteChannel byteChannel2) throws IOException {
      ByteBuffer buffer2 = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
      readFully(byteChannel2, buffer2);
      buffer2.flip();
      int i4 = buffer2.getInt();
      int i5 = buffer2.getInt();
      if (i4 >= 0 && i4 <= 4 && i5 >= 0 && i5 <= 65536) {
         ByteBuffer buffer3 = ByteBuffer.allocate(i5);
         readFully(byteChannel2, buffer3);
         return new DiscordPipeLocator.OpcodeData(i4, buffer3.array());
      } else {
         throw new IOException("Invalid Discord IPC frame header");
      }
   }

   private static void readFully(ByteChannel byteChannel3, ByteBuffer buffer4) throws IOException {
      while (buffer4.hasRemaining()) {
         int i6 = byteChannel3.read(buffer4);
         if (i6 < 0) {
            throw new EOFException("Discord IPC closed");
         }

         if (i6 == 0) {
            sleepBriefly();
         }
      }
   }

   private static void sleepBriefly() throws InterruptedIOException {
      try {
         Thread.sleep(25L);
      } catch (InterruptedException e2) {
         Thread.currentThread().interrupt();
         throw new InterruptedIOException("Discord IPC interrupted");
      }
   }

   private DiscordPipeLocator() {
   }

   record OpcodeData(int opcode, byte[] data) {
   }
}
