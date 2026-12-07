package com.larpclient;

import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.ptr.PointerByReference;
import java.io.IOException;
import java.time.Instant;
import java.util.Locale;

public final class WindowsMediaSessions implements DesktopMediaPlatform {
   private static final String TEXT = "Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager";
   private static final String TEXT2 = "2050C4EE-11A0-57DE-AED7-C97C70338245";
   private static final String TEXT3 = "00000036-0000-0000-C000-000000000046";
   private static final long LONG_VALUE = 4000000000L;
   private volatile boolean flag;
   private boolean flag2;

   @Override
   public synchronized MediaSessionMetadata read() throws IOException, InterruptedException {
      if (this.flag) {
         return null;
      } else if (!Platform.isWindows()) {
         throw new IOException("Windows media sessions require Windows");
      } else if (Thread.currentThread().isVirtual()) {
         throw new IOException("Windows media sessions require the lyrics platform worker");
      } else {
         byte b = 0;

         Object obj;
         try {
            check(WindowsMediaSessions.ComLibrary.getFunction("RoInitialize").invokeInt(new Object[]{1}), "initialize WinRT");
            b = 1;
            long l = System.nanoTime() + 4000000000L;

            try (
               WindowsMediaSessions.MediaApi mediaApi = this.getMediaApi();
               WindowsMediaSessions.MediaApi mediaApi2 = this.await(mediaApi.call(6, "request media sessions"), l);
               WindowsMediaSessions.MediaApi mediaApi3 = mediaApi2.call(7, "enumerate media sessions");
            ) {
               if (!this.flag2) {
                  ClientLog.info("WorldLyrics", "Direct Windows media-session reader ready through JNA");
                  this.flag2 = true;
               }

               try (WindowsMediaSessions.MediaApi mediaApi4 = this.findSpotify(mediaApi3)) {
                  if (mediaApi4 != null) {
                     try (
                        WindowsMediaSessions.MediaApi mediaApi5 = this.await(mediaApi4.call(7, "request Spotify metadata"), l);
                        WindowsMediaSessions.MediaApi mediaApi6 = mediaApi4.call(8, "read Spotify timeline");
                        WindowsMediaSessions.MediaApi mediaApi7 = mediaApi4.call(9, "read Spotify playback");
                     ) {
                        this.checkInterrupted();
                        MediaSessionMetadata mediaSessionMetadata = metadata(
                           mediaApi4.readString(6, 1024),
                           mediaApi5.readString(6, 512),
                           mediaApi5.readString(9, 512),
                           mediaApi5.readString(10, 512),
                           mediaApi6.readTime(7),
                           mediaApi6.readTime(10),
                           mediaApi6.readTime(11),
                           mediaApi7.readInt(7) == 4,
                           Instant.now(),
                           System.nanoTime()
                        );
                        return this.flag ? null : mediaSessionMetadata;
                     }
                  }

                  obj = null;
               }
            }
         } catch (RuntimeException | LinkageError linkageError) {
            throw new IOException("Windows Spotify media access failed; re-enable WorldLyrics to retry", linkageError);
         } finally {
            if (b != 0) {
               WindowsMediaSessions.ComLibrary.getFunction("RoUninitialize").invokeVoid(new Object[0]);
            }
         }

         return (MediaSessionMetadata)obj;
      }
   }

   private void checkInterrupted() throws IOException, InterruptedException {
      if (Thread.currentThread().isInterrupted()) {
         throw new InterruptedException("Spotify reader interrupted");
      } else if (this.flag) {
         throw new IOException("Windows Spotify reader stopped");
      }
   }

   private WindowsMediaSessions.MediaApi getMediaApi() throws IOException {
      PointerByReference pointerByReference = new PointerByReference();
      GUID gUID = new GUID("2050C4EE-11A0-57DE-AED7-C97C70338245");
      gUID.write();
      Memory memory = new Memory(("Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager".length() + 1L) * 2L);

      WindowsMediaSessions.MediaApi mediaApi8;
      try {
         memory.setWideString(0L, "Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager");
         PointerByReference pointerByReference2 = new PointerByReference();
         check(
            WindowsMediaSessions.ComLibrary.getFunction("WindowsCreateString")
               .invokeInt(new Object[]{memory, "Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager".length(), pointerByReference2}),
            "create media class name"
         );

         try {
            check(
               WindowsMediaSessions.ComLibrary.getFunction("RoGetActivationFactory").invokeInt(new Object[]{pointerByReference2.getValue(), gUID.getPointer(), pointerByReference}),
               "activate media sessions"
            );
            mediaApi8 = new WindowsMediaSessions.MediaApi(pointerByReference.getValue());
         } finally {
            WindowsMediaSessions.ComLibrary.getFunction("WindowsDeleteString").invokeInt(new Object[]{pointerByReference2.getValue()});
         }
      } catch (Throwable t2) {
         try {
            memory.close();
         } catch (Throwable t) {
            t2.addSuppressed(t);
         }

         throw t2;
      }

      memory.close();
      return mediaApi8;
   }

   private WindowsMediaSessions.MediaApi findSpotify(WindowsMediaSessions.MediaApi mediaApi9) throws IOException, InterruptedException {
      WindowsMediaSessions.MediaApi mediaApi10 = null;

      WindowsMediaSessions.MediaApi mediaApi11;
      try {
         int i = mediaApi9.readInt(7);
         if (i < 0 || i > 256) {
            throw new IOException("Too many Windows media sessions");
         }

         for (int i2 = 0; i2 < i; i2++) {
            this.checkInterrupted();
            mediaApi11 = mediaApi9.call(6, "read media session", i2);

            try {
               if (mediaApi11.readString(6, 1024).toLowerCase(Locale.ROOT).contains("spotify")) {
                  int i3;
                  try (WindowsMediaSessions.MediaApi mediaApi12 = mediaApi11.call(9, "read media playback")) {
                     i3 = mediaApi12.readInt(7) == 4 ? 1 : 0;
                  }

                  if (mediaApi10 == null || i3 != 0) {
                     if (mediaApi10 != null) {
                        mediaApi10.close();
                     }

                     mediaApi10 = mediaApi11;
                     mediaApi11 = null;
                     if (i3 != 0) {
                        break;
                     }
                  }
               }
            } finally {
               if (mediaApi11 != null) {
                  mediaApi11.close();
               }
            }
         }

         WindowsMediaSessions.MediaApi mediaApi13 = mediaApi10;
         mediaApi10 = null;
         mediaApi11 = mediaApi13;
      } finally {
         if (mediaApi10 != null) {
            mediaApi10.close();
         }
      }

      return mediaApi11;
   }

   WindowsMediaSessions.MediaApi await(WindowsMediaSessions.MediaApi mediaApi14, long l2) throws IOException, InterruptedException {
      WindowsMediaSessions.MediaApi mediaApi15 = mediaApi14;

      WindowsMediaSessions.MediaApi mediaApi17;
      try (WindowsMediaSessions.MediaApi mediaApi16 = mediaApi14.query("00000036-0000-0000-C000-000000000046")) {
         byte b2 = 0;

         try {
            while (true) {
               this.checkInterrupted();
               int i4 = mediaApi16.readInt(7);
               b2 = (byte)(i4 != 0 ? 1 : 0);
               if (i4 == 1) {
                  mediaApi17 = mediaApi14.call(8, "complete media request");
                  break;
               }

               if (i4 == 2) {
                  throw new IOException("Windows Spotify media request cancelled");
               }

               if (i4 == 3) {
                  int i5 = mediaApi16.readInt(8);
                  throw new IOException("Windows Spotify media request failed (" + hex(i5) + ")");
               }

               if (i4 != 0) {
                  throw new IOException("Invalid Windows media request state");
               }

               if (System.nanoTime() - l2 >= 0L) {
                  throw new IOException("Windows Spotify media request timed out; re-enable WorldLyrics to retry");
               }

               Thread.sleep(10L);
            }
         } finally {
            if (b2 == 0) {
               mediaApi16.invoke(9);
            }

            if (b2 != 0 || mediaApi16.readInt(7) != 0) {
               mediaApi16.invoke(10);
            }
         }
      } catch (Throwable t4) {
         if (mediaApi14 != null) {
            try {
               mediaApi15.close();
            } catch (Throwable t3) {
               t4.addSuppressed(t3);
            }
         }

         throw t4;
      }

      if (mediaApi14 != null) {
         mediaApi14.close();
      }

      return mediaApi17;
   }

   static MediaSessionMetadata metadata(
      String text2, String text3, String text4, String text5, long l3, long l4, long l5, boolean flag3, Instant instant, long l6
   ) {
      if (!text3.isBlank() && !text4.isBlank()) {
         double d = Math.max(0.0, l3 / 1.0E7);
         double d2 = l4 / 1.0E7;
         if (flag3) {
            double d3 = instant.getEpochSecond() + instant.getNano() / 1.0E9;
            d2 += Math.max(0.0, d3 - (l5 / 1.0E7 - 1.16444736E10));
         }

         d2 = Math.max(0.0, d > 0.0 ? Math.min(d, d2) : d2);
         return new MediaSessionMetadata(text2, text3, text4, text5, d, d2, flag3, l6);
      } else {
         return null;
      }
   }

   @Override
   public void close() {
      this.flag = true;
   }

   private static String hex(int i6) {
      return String.format(Locale.ROOT, "0x%08X", i6);
   }

   static void check(int i7, String text6) throws IOException {
      if (i7 < 0) {
         throw new IOException("Windows Spotify: " + text6 + " failed (" + hex(i7) + "); re-enable WorldLyrics to retry");
      }
   }

   private static final class ComLibrary {
      private static final NativeLibrary NATIVE_LIBRARY = NativeLibrary.getInstance("combase");

      static Function getFunction(String text7) {
         return NATIVE_LIBRARY.getFunction(text7, 63);
      }
   }

   static final class MediaApi implements AutoCloseable {
      private Pointer pointer;

      MediaApi(Pointer pointer2) throws IOException {
         if (pointer2 == null) {
            throw new IOException("Windows media API returned a missing interface");
         } else {
            this.pointer = pointer2;
         }
      }

      int invoke(int i8, Object... var2) {
         if (this.pointer == null) {
            throw new IllegalStateException("Released Windows media interface");
         } else {
            Object[] objs = new Object[var2.length + 1];
            objs[0] = this.pointer;
            System.arraycopy(var2, 0, objs, 1, var2.length);
            Pointer pointer3 = this.pointer.getPointer(0L).getPointer((long)i8 * Native.POINTER_SIZE);
            return Function.getFunction(pointer3, 63).invokeInt(objs);
         }
      }

      WindowsMediaSessions.MediaApi call(int i9, String text8, Object... var3) throws IOException {
         PointerByReference pointerByReference3 = new PointerByReference();
         Object[] objs2 = new Object[var3.length + 1];
         System.arraycopy(var3, 0, objs2, 0, var3.length);
         objs2[var3.length] = pointerByReference3;
         WindowsMediaSessions.check(this.invoke(i9, objs2), text8);
         return new WindowsMediaSessions.MediaApi(pointerByReference3.getValue());
      }

      WindowsMediaSessions.MediaApi query(String text9) throws IOException {
         GUID gUID2 = new GUID(text9);
         gUID2.write();
         return this.call(0, "query media request status", gUID2.getPointer());
      }

      int readInt(int i10) throws IOException {
         IntByReference intByReference = new IntByReference();
         WindowsMediaSessions.check(this.invoke(i10, intByReference), "read media value");
         return intByReference.getValue();
      }

      long readTime(int i11) throws IOException {
         LongByReference longByReference = new LongByReference();
         WindowsMediaSessions.check(this.invoke(i11, longByReference), "read media time");
         return longByReference.getValue();
      }

      String readString(int i12, int i13) throws IOException {
         PointerByReference pointerByReference4 = new PointerByReference();
         WindowsMediaSessions.check(this.invoke(i12, pointerByReference4), "read media text");
         Pointer pointer4 = pointerByReference4.getValue();

         String text10;
         try {
            IntByReference intByReference2 = new IntByReference();
            Pointer pointer5 = WindowsMediaSessions.ComLibrary.getFunction("WindowsGetStringRawBuffer").invokePointer(new Object[]{pointer4, intByReference2});
            int i14 = intByReference2.getValue();
            if (i14 < 0 || i14 > i13) {
               throw new IOException("Oversized Windows media metadata");
            }

            if (i14 != 0) {
               if (pointer5 == null) {
                  throw new IOException("Missing Windows media text buffer");
               }

               return new String(pointer5.getCharArray(0L, i14));
            }

            text10 = "";
         } finally {
            WindowsMediaSessions.ComLibrary.getFunction("WindowsDeleteString").invokeInt(new Object[]{pointer4});
         }

         return text10;
      }

      @Override
      public void close() {
         if (this.pointer != null) {
            this.invoke(2);
            this.pointer = null;
         }
      }
   }
}
