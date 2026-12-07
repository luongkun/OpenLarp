package com.larpclient;

import java.io.IOException;
import java.io.StringReader;
import java.lang.ProcessBuilder.Redirect;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

public final class LinuxMediaSessions implements DesktopMediaPlatform {
   private static final String y = "org.mpris.MediaPlayer2.";
   private static final String TEXT = "org.freedesktop.DBus";
   private static final long LONG_VALUE = 2000000000L;
   private static final String x = "<track><id>{{markup_escape(mpris:trackid)}}</id><title>{{markup_escape(title)}}</title><artist>{{markup_escape(artist)}}</artist><album>{{markup_escape(album)}}</album><duration>{{mpris:length}}</duration><position>{{position}}</position><status>{{status}}</status></track>";
   private volatile DbusSession dbusSession;
   private volatile Process process;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private boolean flag4;

   @Override
   public MediaSessionMetadata read() throws IOException, InterruptedException {
      if (this.isUnavailable()) {
         return null;
      } else {
         long l = System.nanoTime() + 2000000000L;
         DbusSession dbusSession2 = this.dbusSession;
         if (dbusSession2 == null) {
            try {
               dbusSession2 = DbusSession.connect(l);
            } catch (IOException e2) {
               if (!this.flag3) {
                  ClientLog.warn("WorldLyrics", "Linux session bus unavailable ({}); trying playerctl", e2.getMessage());
                  this.flag3 = true;
               }

               return this.queryPlayerctl(e2);
            }

            synchronized (this) {
               if (this.flag) {
                  dbusSession2.close();
                  return null;
               }

               this.dbusSession = dbusSession2;
            }

            if (!this.flag2) {
               ClientLog.info("WorldLyrics", "Direct Linux MPRIS reader ready on the D-Bus session bus");
               this.flag2 = true;
            }

            this.flag3 = false;
         }

         try {
            MediaSessionMetadata mediaSessionMetadata = query(dbusSession2, l);
            if (mediaSessionMetadata == null && !this.flag4 && Files.exists(Path.of("/.flatpak-info"))) {
               ClientLog.info(
                  "WorldLyrics", "Flatpak launcher detected; if Spotify is playing, allow org.mpris.MediaPlayer2.spotify with flatpak override --talk-name"
               );
               this.flag4 = true;
            }

            return mediaSessionMetadata;
         } catch (InterruptedException | IOException e) {
            this.disconnect(dbusSession2);
            if (!(e instanceof InterruptedException) && !this.isUnavailable()) {
               throw new IOException("Spotify media session query failed; retrying", e);
            } else {
               throw e;
            }
         } catch (RuntimeException e3) {
            this.disconnect(dbusSession2);
            if (this.isUnavailable()) {
               return null;
            } else {
               throw new IOException("Spotify returned invalid media metadata", e3);
            }
         }
      }
   }

   static MediaSessionMetadata query(DbusSession dbusSession3, long l2) throws IOException, InterruptedException {
      List list = dbusSession3.call("org.freedesktop.DBus", "/org/freedesktop/DBus", "org.freedesktop.DBus", "ListNames", l2);
      if (list != null && list.size() == 1 && list.getFirst() instanceof List list2) {
         MediaSessionMetadata mediaSessionMetadata2 = null;

         for (Object obj : list2.stream().filter(arg -> arg instanceof String text && isSpotify(text)).sorted().toList()) {
            List list3 = dbusSession3.call((String)obj, "/org/mpris/MediaPlayer2", "org.freedesktop.DBus.Properties", "GetAll", l2, "org.mpris.MediaPlayer2.Player");
            if (list3 != null && list3.size() == 1 && list3.getFirst() instanceof Map map) {
               MediaSessionMetadata mediaSessionMetadata3 = fromMetadata(map, System.nanoTime());
               if (mediaSessionMetadata3 != null && (mediaSessionMetadata2 == null || mediaSessionMetadata3.playing() && !mediaSessionMetadata2.playing())) {
                  mediaSessionMetadata2 = mediaSessionMetadata3;
               }

               if (mediaSessionMetadata2 != null && mediaSessionMetadata2.playing()) {
                  break;
               }
            }
         }

         return mediaSessionMetadata2;
      } else {
         throw new IOException("D-Bus session returned invalid player names");
      }
   }

   static boolean isSpotify(String text2) {
      return text2.startsWith("org.mpris.MediaPlayer2.") && text2.substring("org.mpris.MediaPlayer2.".length()).toLowerCase(Locale.ROOT).contains("spotify");
   }

   static MediaSessionMetadata fromMetadata(Map<?, ?> map2, long l3) throws IOException {
      if (map2.get("Metadata") instanceof Map map3) {
         String text6 = joinArtists(map3.get("xesam:title"));
         String text3 = joinArtists(map3.get("xesam:artist"));
         if (!text6.isBlank() && !text3.isBlank()) {
            String text4 = joinArtists(map3.get("xesam:album"));
            String text5 = joinArtists(map3.get("mpris:trackid"));
            if (text6.length() <= 512 && text3.length() <= 512 && text4.length() <= 512 && text5.length() <= 1024) {
               double d = Math.max(0.0, toSeconds(map3.get("mpris:length")));
               double d2 = Math.max(0.0, toSeconds(map2.get("Position")));
               if (d > 0.0) {
                  d2 = Math.min(d, d2);
               }

               return new MediaSessionMetadata(text5, text6, text3, text4, d, d2, "Playing".equals(map2.get("PlaybackStatus")), l3);
            } else {
               throw new IOException("Oversized Spotify media metadata");
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static String joinArtists(Object obj2) {
      if (obj2 instanceof String text8) {
         return text8.strip();
      } else if (obj2 instanceof List list4) {
         StringJoiner stringJoiner = new StringJoiner(", ");

         for (Object obj3 : list4) {
            if (obj3 instanceof String text7 && !text7.isBlank()) {
               stringJoiner.add(text7.strip());
            }
         }

         return stringJoiner.toString();
      } else {
         return "";
      }
   }

   private static double toSeconds(Object obj4) {
      if (obj4 instanceof Double doubleValue) {
         return Double.isFinite(doubleValue) ? doubleValue / 1000000.0 : 0.0;
      } else {
         return obj4 instanceof Long longValue2 ? longValue2.longValue() / 1000000.0 : 0.0;
      }
   }

   private MediaSessionMetadata queryPlayerctl(IOException e4) throws IOException, InterruptedException {
      Process process2;
      try {
         synchronized (this) {
            if (this.flag) {
               return null;
            }

            process2 = new ProcessBuilder(
                  "playerctl",
                  "--player=spotify",
                  "metadata",
                  "--format",
                  "<track><id>{{markup_escape(mpris:trackid)}}</id><title>{{markup_escape(title)}}</title><artist>{{markup_escape(artist)}}</artist><album>{{markup_escape(album)}}</album><duration>{{mpris:length}}</duration><position>{{position}}</position><status>{{status}}</status></track>"
               )
               .redirectError(Redirect.DISCARD)
               .start();
            this.process = process2;
         }
      } catch (IOException e6) {
         IOException e5 = new IOException("Spotify needs the desktop D-Bus session or playerctl (" + e4.getMessage() + ")", e6);
         e5.addSuppressed(e4);
         throw e5;
      }

      Object obj5;
      try {
         CompletableFuture future = CompletableFuture.supplyAsync(() -> {
            try {
               return process2.getInputStream().readNBytes(16385);
            } catch (IOException e7) {
               return new byte[0];
            }
         });
         if (!process2.waitFor(2L, TimeUnit.SECONDS)) {
            throw new IOException("Spotify media query timed out");
         }

         if (process2.exitValue() == 0) {
            byte[] bs = (byte[])future.get(1L, TimeUnit.SECONDS);
            if (bs.length > 16384) {
               throw new IOException("Spotify metadata is too large");
            }

            return parseXml(new String(bs, StandardCharsets.UTF_8), System.nanoTime());
         }

         obj5 = null;
      } catch (TimeoutException | ExecutionException executionException) {
         throw new IOException("Spotify media query failed", executionException);
      } finally {
         process2.destroyForcibly();
         this.process = null;
      }

      return (MediaSessionMetadata)obj5;
   }

   public static MediaSessionMetadata parseXml(String text9, long l4) throws IOException {
      try {
         DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
         documentBuilderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
         documentBuilderFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
         documentBuilderFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
         Element element = documentBuilderFactory.newDocumentBuilder().parse(new InputSource(new StringReader(text9))).getDocumentElement();
         String text10 = textField(element, "title");
         String text11 = textField(element, "artist");
         return !text10.isBlank() && !text11.isBlank()
            ? new MediaSessionMetadata(
               textField(element, "id"),
               text10,
               text11,
               textField(element, "album"),
               numberField(element, "duration") / 1000000.0,
               numberField(element, "position") / 1000000.0,
               textField(element, "status").equals("Playing"),
               l4
            )
            : null;
      } catch (Exception e8) {
         throw new IOException("Spotify returned invalid media metadata", e8);
      }
   }

   private static String textField(Element element2, String text12) {
      NodeList nodeList = element2.getElementsByTagName(text12);
      return nodeList.getLength() == 0 ? "" : nodeList.item(0).getTextContent().strip();
   }

   private static double numberField(Element element3, String text13) {
      String text14 = textField(element3, text13);
      return text14.isEmpty() ? 0.0 : Double.parseDouble(text14);
   }

   private synchronized boolean isUnavailable() {
      return this.flag;
   }

   private synchronized void disconnect(DbusSession dbusSession4) {
      if (this.dbusSession == dbusSession4) {
         this.dbusSession = null;
      }

      dbusSession4.close();
   }

   @Override
   public void close() {
      DbusSession dbusSession5;
      Process process3;
      synchronized (this) {
         this.flag = true;
         dbusSession5 = this.dbusSession;
         this.dbusSession = null;
         process3 = this.process;
      }

      if (dbusSession5 != null) {
         dbusSession5.close();
      }

      if (process3 != null) {
         process3.destroyForcibly();
      }
   }
}
