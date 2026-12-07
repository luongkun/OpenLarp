package com.larpclient;

import java.io.IOException;
import java.util.Locale;

public interface DesktopMediaPlatform extends AutoCloseable {
   MediaSessionMetadata read() throws IOException, InterruptedException;

   @Override
   default void close() {
   }

   static DesktopMediaPlatform getDesktopMediaPlatform() {
      String text = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      if (text.contains("linux")) {
         return new LinuxMediaSessions();
      } else {
         if (text.contains("windows")) {
            return new WindowsMediaSessions();
         }
         return (DesktopMediaPlatform) () -> {
            throw new IOException("Spotify lyrics support Windows and Linux desktop apps");
         };
      }
   }
}
