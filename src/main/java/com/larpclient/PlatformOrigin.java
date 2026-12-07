package com.larpclient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodySubscriber;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Flow.Subscription;
import java.util.concurrent.ThreadPoolExecutor.AbortPolicy;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public final class PlatformOrigin {
   private final URI uRI;
   private final Supplier<CloudRequestContext> cloudRequestContextSupplier;
   private final Duration duration;

   public PlatformOrigin(URI uRI2, Supplier<CloudRequestContext> supplier) {
      this(uRI2, supplier, Duration.ofSeconds(15L));
   }

   public PlatformOrigin(URI uRI3, Supplier<CloudRequestContext> supplier2, Duration duration2) {
      this.uRI = normalizeLocalUri(uRI3);
      this.cloudRequestContextSupplier = supplier2;
      this.duration = duration2;
   }

   public static URI create() {
      return URI.create("http://127.0.0.1");
   }

   public static URI normalizeLocalUri(URI uRI4) {
      boolean flag = List.of("localhost", "127.0.0.1", "[::1]").contains(uRI4.getHost());
      if (uRI4.getHost() == null
         || uRI4.getUserInfo() != null
         || uRI4.getQuery() != null
         || uRI4.getFragment() != null
         || !uRI4.getPath().isEmpty() && !uRI4.getPath().equals("/")
         || !"https".equals(uRI4.getScheme()) && (!flag || !"http".equals(uRI4.getScheme()))) {
         throw new IllegalArgumentException("API origin requires HTTPS (HTTP is allowed only on loopback).");
      } else {
         return uRI4;
      }
   }

   public CompletableFuture<JsonObject> request(String text, String text2, JsonObject json2, boolean flag2, String text3) {
      return this.send(text, text2, json2, flag2, text3, null);
   }

   public CompletableFuture<JsonObject> send(String text4, String text5, JsonObject json3, boolean flag3, String text6, CloudRequestContext cloudRequestContext) {
      return CompletableFuture.failedFuture(new AuthException(0, "NETWORK"));
   }

   public CompletableFuture<JsonObject> get(String text7, boolean flag4) {
      return this.request("GET", text7, null, flag4, null);
   }

   public static AuthException toAuthException(Throwable t) {
      while (t.getCause() != null && t instanceof CompletionException) {
         t = t.getCause();
      }

      return t instanceof AuthException authException ? authException : new AuthException(0, t instanceof HttpTimeoutException ? "TIMEOUT" : "NETWORK");
   }

   public static JsonObject parseError(int i, String text8) {
      JsonObject json4;
      try {
         json4 = JsonParser.parseString(text8).getAsJsonObject();
      } catch (RuntimeException e4) {
         throw i >= 200 && i < 300 ? AuthException.getAuthException() : new AuthException(i, "HTTP_ERROR");
      }

      if (i < 200 || i >= 300) {
         String text9 = "HTTP_ERROR";

         try {
            String text10 = json4.getAsJsonObject("error").get("code").getAsString();
            if (List.of("REVISION_CONFLICT", "QUOTA_EXCEEDED", "INVALID_INPUT", "UNAUTHENTICATED", "FORBIDDEN", "RATE_LIMITED", "DISCORD_LIMIT").contains(text10)
               )
             {
               text9 = text10;
            }
         } catch (RuntimeException e3) {
         }

         throw new AuthException(i, text9);
      } else if (json4.has("ok")
         && json4.get("ok").isJsonPrimitive()
         && json4.getAsJsonPrimitive("ok").isBoolean()
         && json4.get("ok").getAsBoolean()
         && json4.has("data")
         && json4.get("data").isJsonObject()) {
         return json4.getAsJsonObject("data");
      } else {
         throw AuthException.getAuthException();
      }
   }

   private static final class State implements BodySubscriber<String> {
      private final CompletableFuture<String> completableFuture = new CompletableFuture<>();
      private final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      private final int intValue;
      private Subscription subscription;

      State(int i2) {
         this.intValue = i2;
      }

      @Override
      public CompletionStage<String> getBody() {
         return this.completableFuture;
      }

      @Override
      public void onSubscribe(Subscription subscription2) {
         this.subscription = subscription2;
         subscription2.request(1L);
      }

      public void onNext(List<ByteBuffer> list) {
         for (ByteBuffer buffer : list) {
            if (this.byteArrayOutputStream.size() + buffer.remaining() > this.intValue) {
               this.subscription.cancel();
               this.completableFuture.completeExceptionally(AuthException.getAuthException());
               return;
            }

            byte[] bs2 = new byte[buffer.remaining()];
            buffer.get(bs2);
            this.byteArrayOutputStream.writeBytes(bs2);
         }

         this.subscription.request(1L);
      }

      @Override
      public void onError(Throwable t2) {
         this.completableFuture.completeExceptionally(t2);
      }

      @Override
      public void onComplete() {
         this.completableFuture.complete(this.byteArrayOutputStream.toString(StandardCharsets.UTF_8));
      }
   }
}
