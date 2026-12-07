package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodySubscriber;
import java.net.http.HttpResponse.BodySubscribers;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Flow.Subscription;

public final class LyricsLookupClient implements AutoCloseable {
   private static final int INT_VALUE = 524288;
   private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4L)).build();
   private final URI uRI;

   public LyricsLookupClient() {
      this(URI.create("https://lrclib.net/api/get"));
   }

   LyricsLookupClient(URI uRI2) {
      this.uRI = uRI2;
   }

   public static URI getUri(MediaSessionMetadata mediaSessionMetadata) {
      String text2 = "track_name=" + encode(mediaSessionMetadata.title()) + "&artist_name=" + encode(mediaSessionMetadata.artist());
      if (!mediaSessionMetadata.album().isBlank()) {
         text2 = text2 + "&album_name=" + encode(mediaSessionMetadata.album());
      }

      if (mediaSessionMetadata.duration() > 0.0) {
         text2 = text2 + "&duration=" + Math.round(mediaSessionMetadata.duration());
      }

      return URI.create("https://lrclib.net/api/get?" + text2);
   }

   private static String encode(String text3) {
      return URLEncoder.encode(text3, StandardCharsets.UTF_8);
   }

   public CompletableFuture<LyricsResult> lookup(MediaSessionMetadata mediaSessionMetadata2) {
      return this.send(URI.create(this.uRI.toString() + "?" + getUri(mediaSessionMetadata2).getRawQuery()))
         .thenCompose(
            arg2 -> {
               LyricsResult lyricsResult = handleResponse((HttpResponse<byte[]>)arg2);
               if (arg2.statusCode() != 404 && (arg2.statusCode() != 200 || lyricsResult.timed() != null || lyricsResult.status().equals("Instrumental track"))) {
                  return CompletableFuture.completedFuture(lyricsResult);
               } else {
                  URI uRI3 = this.uRI.resolve("search?track_name=" + encode(mediaSessionMetadata2.title()) + "&artist_name=" + encode(mediaSessionMetadata2.artist()));
                  return CompletableFuture.<URI>supplyAsync(() -> uRI3, CompletableFuture.delayedExecutor(300L, TimeUnit.MILLISECONDS))
                     .thenCompose(this::send)
                     .thenApply(arg4 -> arg4.statusCode() == 200 ? pickBest(arg4.body(), mediaSessionMetadata2) : handleResponse((HttpResponse<byte[]>)arg4))
                     .exceptionally(arg -> LyricsResult.unavailable("Lyrics lookup failed; retrying shortly", 30L))
                     .thenApply(
                        arg3 -> {
                           if (arg3.timed() == null && !lyricsResult.plain().isEmpty()) {
                              int i = !arg3.status().equals("Lyrics lookup rate limited")
                                    && !arg3.status().equals("Lyrics provider busy; retrying shortly")
                                 ? 0
                                 : 1;
                              return new LyricsResult(
                                 null, lyricsResult.plain(), i != 0 ? arg3.status() + "; showing untimed lyrics" : lyricsResult.status(), arg3.retryAfterSeconds()
                              );
                           } else {
                              return (LyricsResult)arg3;
                           }
                        }
                     );
               }
            }
         )
         .exceptionally(arg -> LyricsResult.unavailable("Lyrics lookup failed; retrying shortly", 30L));
   }

   private CompletableFuture<HttpResponse<byte[]>> send(URI uRI4) {
      HttpRequest httpRequest = HttpRequest.newBuilder(uRI4)
         .timeout(Duration.ofSeconds(10L))
         .header("User-Agent", "LarpClient/" + BuildMetadata.TEXT + " (https://larpclient.com; WorldLyrics)")
         .GET()
         .build();
      return this.httpClient.<byte[]>sendAsync(httpRequest, arg5 -> new LyricsLookupClient.LimitedStream()).orTimeout(12L, TimeUnit.SECONDS);
   }

   private static LyricsResult handleResponse(HttpResponse<byte[]> httpResponse) {
      if (httpResponse.statusCode() == 429) {
         return LyricsResult.unavailable("Lyrics lookup rate limited", retryAfter(httpResponse.headers().firstValue("Retry-After").orElse("60")));
      } else if (httpResponse.statusCode() == 404) {
         return LyricsResult.unavailable("No lyrics found for this song", 600L);
      } else if (httpResponse.statusCode() == 503) {
         return LyricsResult.unavailable("Lyrics provider busy; retrying shortly", retryAfter(httpResponse.headers().firstValue("Retry-After").orElse("2")));
      } else {
         return httpResponse.statusCode() != 200
            ? LyricsResult.unavailable("Lyrics provider unavailable (HTTP " + httpResponse.statusCode() + ")", 30L)
            : parseResult(new String(httpResponse.body(), StandardCharsets.UTF_8));
      }
   }

   public static LyricsResult pickBest(byte[] bs, MediaSessionMetadata mediaSessionMetadata3) {
      JsonArray array = JsonParser.parseString(new String(bs, StandardCharsets.UTF_8)).getAsJsonArray();
      if (array.size() > 100) {
         return LyricsResult.unavailable("Lyrics provider returned too many matches", 30L);
      } else {
         LyricsResult lyricsResult2 = null;
         double d = Double.MAX_VALUE;

         for (JsonElement json : array) {
            if (json.isJsonObject()) {
               JsonObject json2 = json.getAsJsonObject();

               try {
                  if (matchesField(json2, "trackName", mediaSessionMetadata3.title()) && matchesField(json2, "artistName", mediaSessionMetadata3.artist())) {
                     double d2 = json2.has("duration") && !json2.get("duration").isJsonNull() ? json2.get("duration").getAsDouble() : 0.0;
                     if (Double.isFinite(d2) && !(d2 <= 0.0)) {
                        int i2 = !mediaSessionMetadata3.album().isBlank() && matchesField(json2, "albumName", mediaSessionMetadata3.album()) ? 1 : 0;
                        double d3 = mediaSessionMetadata3.duration() > 0.0 ? Math.abs(d2 - mediaSessionMetadata3.duration()) : 0.0;
                        if (mediaSessionMetadata3.duration() > 0.0 ? !(d3 > 2.0) : i2 != 0) {
                           LyricsResult lyricsResult3 = parseResult(json2.toString());
                           if (lyricsResult3.timed() != null || !lyricsResult3.plain().isEmpty()) {
                              double d4 = d3 + (i2 != 0 ? 0 : 10) + (lyricsResult3.timed() == null ? 100 : 0);
                              if (d4 < d) {
                                 d = d4;
                                 lyricsResult2 = lyricsResult3;
                              }
                           }
                        }
                     }
                  }
               } catch (RuntimeException e) {
               }
            }
         }

         return lyricsResult2 == null ? LyricsResult.unavailable("No lyrics found for this song", 600L) : lyricsResult2;
      }
   }

   private static boolean matchesField(JsonObject json3, String text4, String text5) {
      return json3.has(text4) && !json3.get(text4).isJsonNull() && normalize(json3.get(text4).getAsString()).equals(normalize(text5));
   }

   private static String normalize(String text6) {
      return Normalizer.normalize(text6, Form.NFKC)
         .toLowerCase(Locale.ROOT)
         .replace('’', '\'')
         .replace('‘', '\'')
         .replace('–', '-')
         .replace('—', '-')
         .replaceAll("(?U)\\s+", " ")
         .strip();
   }

   public static LyricsResult parseResult(String text7) {
      JsonObject json4 = JsonParser.parseString(text7).getAsJsonObject();
      if (json4.has("instrumental") && json4.get("instrumental").getAsBoolean()) {
         return LyricsResult.unavailable("Instrumental track", 600L);
      } else {
         if (json4.has("syncedLyrics") && !json4.get("syncedLyrics").isJsonNull()) {
            TimedLyricsParser timedLyricsParser = TimedLyricsParser.parse(json4.get("syncedLyrics").getAsString());
            if (!timedLyricsParser.getSecondsTexts().isEmpty()) {
               return new LyricsResult(timedLyricsParser, List.of(), "Synced lyrics", 0L);
            }
         }

         if (json4.has("plainLyrics") && !json4.get("plainLyrics").isJsonNull()) {
            List list = json4.get("plainLyrics")
               .getAsString()
               .lines()
               .map(String::strip)
               .filter(arg6 -> !arg6.isBlank())
               .limit(512L)
               .map(arg6 -> arg6.replaceAll("[\\p{Cntrl}§]", ""))
               .map(arg6 -> arg6.codePointCount(0, arg6.length()) > 96 ? arg6.substring(0, arg6.offsetByCodePoints(0, 96)) : arg6)
               .toList();
            if (!list.isEmpty()) {
               return new LyricsResult(null, list, "Lyrics available without timing", 0L);
            }
         }

         return LyricsResult.unavailable("No lyrics found for this song", 600L);
      }
   }

   public static long retryAfter(String text8) {
      try {
         return Math.max(1L, Long.parseLong(text8));
      } catch (NumberFormatException numberFormatException) {
         try {
            return Math.max(1L, Duration.between(Instant.now(), ZonedDateTime.parse(text8, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()).getSeconds());
         } catch (RuntimeException e2) {
            return 60L;
         }
      }
   }

   @Override
   public void close() {
      this.httpClient.shutdownNow();
   }

   private static final class LimitedStream implements BodySubscriber<byte[]> {
      private final BodySubscriber<byte[]> bodySubscriber = BodySubscribers.ofByteArray();
      private Subscription subscription;
      private int intValue;

      @Override
      public CompletionStage<byte[]> getBody() {
         return this.bodySubscriber.getBody();
      }

      @Override
      public void onSubscribe(Subscription subscription2) {
         this.subscription = subscription2;
         this.bodySubscriber.onSubscribe(subscription2);
      }

      public void onNext(List<ByteBuffer> list2) {
         for (ByteBuffer buffer : list2) {
            this.intValue = this.intValue + buffer.remaining();
         }

         if (this.intValue > 524288) {
            this.subscription.cancel();
            this.bodySubscriber.onError(new IOException("Lyrics response too large"));
         } else {
            this.bodySubscriber.onNext(list2);
         }
      }

      @Override
      public void onError(Throwable t) {
         this.bodySubscriber.onError(t);
      }

      @Override
      public void onComplete() {
         this.bodySubscriber.onComplete();
      }
   }
}
