package com.larpclient;

import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpRequest.Builder;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

public final class PlatformService {
   public static final PlatformService x = new PlatformService();
   public final PlatformOrigin platformOrigin;
   private volatile boolean flag;
   private volatile boolean z;
   private volatile boolean flag2;
   private volatile ProfileShareCodec.Snapshot2 snapshot2;
   private volatile long longValue;
   private CompletableFuture<JsonObject> completableFuture;

   public PlatformService() {
      this(new PlatformOrigin(PlatformOrigin.create(), SessionManager::requestContext));
   }

   public PlatformService(PlatformOrigin platformOrigin2) {
      this.platformOrigin = platformOrigin2;
   }

   public static void validateUri(Builder builder, URI uRI) {
      throw new IllegalArgumentException("Offline mode");
   }

   public ProfileShareCodec.Snapshot2 cachedStatus() {
      return null;
   }

   public boolean isAvailable() {
      return false;
   }

   public synchronized void refresh() {
   }

   public synchronized CompletableFuture<JsonObject> fetchStatus() {
      return CompletableFuture.failedFuture(new AuthException(0, "NETWORK"));
   }

   public CompletableFuture<JsonObject> getCompletableFuture() {
      return CompletableFuture.failedFuture(new AuthException(0, "NETWORK"));
   }

   public CompletableFuture<JsonObject> call(String text, String text2, JsonObject json, String text3) {
      return CompletableFuture.failedFuture(new AuthException(0, "NETWORK"));
   }

   public static AuthException toAuthException(Throwable t) {
      while ((t instanceof CompletionException || t instanceof ExecutionException) && t.getCause() != null) {
         t = t.getCause();
      }

      return t instanceof AuthException authException ? authException : PlatformOrigin.toAuthException(t);
   }

   public String describeError(Throwable t2) {
      AuthException authException2 = toAuthException(t2);
      ProfileShareCodec.Snapshot2 snapshot22 = this.cachedStatus();
      return snapshot22 != null && snapshot22.authIssue() && (authException2.getStatus() == 401 || authException2.getStatus() == 503 || authException2.getCode().equals("NETWORK"))
         ? authException2.getMessage() + " Larp authentication is currently reporting a service issue."
         : authException2.getMessage();
   }
}
