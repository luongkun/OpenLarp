package com.larpclient;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinBase;
import com.sun.jna.platform.win32.WinNT.HANDLE;
import com.sun.jna.ptr.IntByReference;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ByteChannel;

final class DiscordPipeChannel implements ByteChannel {
   private final HANDLE hANDLE;
   private final IntByReference intByReference = new IntByReference();
   private final IntByReference intByReference2 = new IntByReference();
   private volatile boolean flag = true;

   DiscordPipeChannel(String text) throws IOException {
      this.hANDLE = Kernel32.INSTANCE.CreateFile(text, -1073741824, 0, null, 3, 0, null);
      if (WinBase.INVALID_HANDLE_VALUE.equals(this.hANDLE)) {
         throw lastError("open");
      } else if (!Kernel32.INSTANCE.SetNamedPipeHandleState(this.hANDLE, new IntByReference(1), null, null)) {
         IOException e = lastError("nonblocking mode");
         this.close();
         throw e;
      }
   }

   @Override
   public synchronized int read(ByteBuffer buffer) throws IOException {
      if (!this.flag) {
         return -1;
      } else if (!buffer.hasRemaining()) {
         return 0;
      } else if (!Kernel32.INSTANCE.PeekNamedPipe(this.hANDLE, null, 0, null, this.intByReference, null)) {
         throw lastError("peek");
      } else {
         int i = Math.min(buffer.remaining(), this.intByReference.getValue());
         if (i == 0) {
            return 0;
         } else {
            byte[] bs = new byte[i];
            if (!Kernel32.INSTANCE.ReadFile(this.hANDLE, bs, i, this.intByReference2, null)) {
               throw lastError("read");
            } else {
               buffer.put(bs, 0, this.intByReference2.getValue());
               return this.intByReference2.getValue();
            }
         }
      }
   }

   @Override
   public synchronized int write(ByteBuffer buffer2) throws IOException {
      if (!this.flag) {
         throw new IOException("Discord pipe closed");
      } else {
         byte[] bs2 = new byte[buffer2.remaining()];
         buffer2.duplicate().get(bs2);
         if (!Kernel32.INSTANCE.WriteFile(this.hANDLE, bs2, bs2.length, this.intByReference2, null)) {
            throw lastError("write");
         } else {
            buffer2.position(buffer2.position() + this.intByReference2.getValue());
            return this.intByReference2.getValue();
         }
      }
   }

   @Override
   public boolean isOpen() {
      return this.flag;
   }

   @Override
   public synchronized void close() throws IOException {
      if (this.flag) {
         this.flag = false;
         if (!Kernel32.INSTANCE.CloseHandle(this.hANDLE)) {
            throw lastError("close");
         }
      }
   }

   private static IOException lastError(String text2) {
      return new IOException("Discord pipe " + text2 + " failed (Win32 " + Kernel32.INSTANCE.GetLastError() + ")");
   }
}
