package com.larpclient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodySubscriber;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow.Subscription;

public final class HttpsJsonClient {
   private static final HttpClient y = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5L)).followRedirects(Redirect.NEVER).build();

   public static byte[] get(String text, int i) throws Exception {
      return getWithAccept(text, i, "application/json");
   }

   public static byte[] getWithAccept(String text2, int i2, String text3) throws Exception {
      URI uRI = URI.create(text2);
      if (!uRI.getScheme().equals("https")) {
         throw new IllegalArgumentException("HTTPS required");
      } else {
         HttpRequest httpRequest = HttpRequest.newBuilder(uRI).timeout(Duration.ofSeconds(8L)).header("Accept", text3).GET().build();
         HttpResponse httpResponse = y.send(httpRequest, arg -> new HttpsJsonClient.LimitedStream(i2));
         if (httpResponse.statusCode() != 200 && httpResponse.statusCode() != 204) {
            throw new IOException("HTTP " + httpResponse.statusCode());
         } else {
            return (byte[])httpResponse.body();
         }
      }
   }

   public static JsonObject getJson(String text4, int i3) throws Exception {
      return JsonParser.parseString(new String(get(text4, i3), StandardCharsets.UTF_8)).getAsJsonObject();
   }

   private HttpsJsonClient() {
   }

   private static final class LimitedStream implements BodySubscriber<byte[]> {
      private final int intValue;
      private final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      private final CompletableFuture<byte[]> completableFuture = new CompletableFuture<>();
      private Subscription subscription;

      LimitedStream(int i4) {
         this.intValue = i4;
      }

      @Override
      public CompletionStage<byte[]> getBody() {
         return this.completableFuture;
      }

      @Override
      public void onSubscribe(Subscription subscription2) {
         this.subscription = subscription2;
         subscription2.request(1L);
      }

      public void onNext(List<ByteBuffer> list) {
         for (ByteBuffer buffer : list) {
            if (buffer.remaining() > this.intValue - this.byteArrayOutputStream.size()) {
               this.subscription.cancel();
               this.completableFuture.completeExceptionally(new IOException("Response exceeds limit"));
               return;
            }

            byte[] bs = new byte[buffer.remaining()];
            buffer.get(bs);
            this.byteArrayOutputStream.writeBytes(bs);
         }

         this.subscription.request(1L);
      }

      @Override
      public void onError(Throwable t) {
         this.completableFuture.completeExceptionally(t);
      }

      @Override
      public void onComplete() {
         this.completableFuture.complete(this.byteArrayOutputStream.toByteArray());
      }
   }
}
