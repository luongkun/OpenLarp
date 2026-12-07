package com.larpclient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodySubscriber;
import java.nio.ByteBuffer;
import java.nio.channels.UnresolvedAddressException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.Flow.Subscription;
import javax.net.ssl.SSLException;

public final class AuthHttpExchange {
   private AuthHttpExchange() {
   }

   public static JsonObject activationRequest(String text, String text2, String text3, String text4) {
      JsonObject json2 = new JsonObject();
      if (!text2.isEmpty()) {
         json2.addProperty(text, text2);
      }

      json2.addProperty("hwid", text3);
      json2.addProperty("mcUsername", text4);
      return json2;
   }

   public static AuthHttpExchange.Snapshot postDefault(URI uRI, JsonObject json3, boolean flag2) throws IOException {
      return post(uRI, json3, flag2, Duration.ofSeconds(8L));
   }

   static AuthHttpExchange.Snapshot post(URI uRI2, JsonObject json4, boolean flag3, Duration duration) throws IOException {
      throw new IOException("Offline mode");
   }

   public static AuthHttpExchange.Snapshot parseResponse(int i, String text5, boolean flag4) {
      if (i >= 500 || i == 429 || i >= 300 && i < 400) {
         return new AuthHttpExchange.Snapshot(false, "", "", AuthErrorMessages.messageForStatus(i), false, "", i >= 500 || i == 429);
      } else {
         try {
            JsonObject json5 = JsonParser.parseString(text5).getAsJsonObject();
            int i2 = i == 200
                  && json5.has("valid")
                  && json5.get("valid").isJsonPrimitive()
                  && json5.getAsJsonPrimitive("valid").isBoolean()
                  && json5.get("valid").getAsBoolean()
               ? 1
               : 0;
            if (i2 == 0) {
               String text7 = stringField(json5, "error");
               return new AuthHttpExchange.Snapshot(
                  false, "", "", text7.isBlank() ? AuthErrorMessages.messageForStatus(i) : text7, json5.has("expired") && json5.get("expired").getAsBoolean()
               );
            } else {
               String text6 = stringField(json5, "token");
               return flag4 && !text6.matches("[a-f0-9]{64}")
                  ? new AuthHttpExchange.Snapshot(false, "", "", "Invalid activation response; missing install token", false)
                  : new AuthHttpExchange.Snapshot(true, stringField(json5, "user"), text6, "", false, stringField(json5, "grant"), false);
            }
         } catch (RuntimeException e3) {
            return new AuthHttpExchange.Snapshot(false, "", "", i == 200 ? "Invalid auth server response" : AuthErrorMessages.messageForStatus(i), false);
         }
      }
   }

   private static String stringField(JsonObject json6, String text8) {
      return json6.has(text8) && !json6.get(text8).isJsonNull() ? json6.get(text8).getAsString() : "";
   }

   private static final class LimitedStream implements BodySubscriber<String> {
      private final CompletableFuture<String> completableFuture = new CompletableFuture<>();
      private final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      private volatile Subscription subscription;
      private volatile boolean flag;

      @Override
      public CompletionStage<String> getBody() {
         return this.completableFuture;
      }

      @Override
      public void onSubscribe(Subscription subscription2) {
         this.subscription = subscription2;
         if (this.flag) {
            subscription2.cancel();
         } else {
            subscription2.request(1L);
         }
      }

      private void fail(IOException e4) {
         this.flag = true;
         Subscription subscription3 = this.subscription;
         if (subscription3 != null) {
            subscription3.cancel();
         }

         this.completableFuture.completeExceptionally(e4);
      }

      public void onNext(List<ByteBuffer> list) {
         if (!this.flag) {
            for (ByteBuffer buffer : list) {
               if (this.byteArrayOutputStream.size() + buffer.remaining() > 65536) {
                  this.fail(new IOException("Authentication response exceeds size limit"));
                  return;
               }

               byte[] bs = new byte[buffer.remaining()];
               buffer.get(bs);
               this.byteArrayOutputStream.writeBytes(bs);
            }

            if (!this.flag) {
               this.subscription.request(1L);
            }
         }
      }

      @Override
      public void onError(Throwable t3) {
         this.completableFuture.completeExceptionally(t3);
      }

      @Override
      public void onComplete() {
         this.completableFuture.complete(this.byteArrayOutputStream.toString(StandardCharsets.UTF_8));
      }
   }

   public record Snapshot(boolean valid, String user, String token, String error, boolean expired, String grant, boolean transientFailure) {
      public Snapshot(boolean flag5, String text9, String text10, String text11, boolean flag6) {
         this(flag5, text9, text10, text11, flag6, "", false);
      }
   }
}
