package com.larpclient.update;

import com.larp.updater.Identity;
import com.larp.updater.UpdateManifest;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.LongConsumer;

final class UpdateTransport implements AutoCloseable {
   static final URI ORIGIN = URI.create("http://127.0.0.1:1");
   private final URI origin;
   private final UpdateTransport.Signer signer;

   UpdateTransport(UpdateTransport.Signer signer2) {
      this(ORIGIN, signer2, true);
   }

   UpdateTransport(URI uRI, UpdateTransport.Signer signer3, boolean flag) {
      this.origin = uRI;
      this.signer = signer3;
   }

   byte[] metadata(Identity identity2, UpdateTransport.Cancellation cancellation) throws IOException {
      throw new IOException("Updates are disabled");
   }

   void download(UpdateManifest.Release release, Path path, UpdateTransport.Cancellation cancellation2, LongConsumer longConsumer) throws IOException {
      throw new IOException("Updates are disabled");
   }

   private <T> T exchange(HttpRequest httpRequest2, long l4, int i2, UpdateTransport.Cancellation cancellation3, UpdateTransport.Body<T> body2) throws IOException {
      throw new IOException("Updates are disabled");
   }

   private static String encode(String text3) {
      return URLEncoder.encode(text3, StandardCharsets.UTF_8);
   }

   @Override
   public void close() {
   }

   @FunctionalInterface
   private interface Body<T> {
      T read(InputStream var1, long var2) throws IOException;
   }

   static final class Cancellation {
      private volatile boolean cancelled;
      private volatile CompletableFuture<?> request;
      private volatile InputStream stream;

      void check() throws IOException {
         if (this.cancelled || Thread.currentThread().isInterrupted()) {
            throw new IOException("Update operation cancelled");
         }
      }

      synchronized void request(CompletableFuture<?> future2) throws IOException {
         this.request = future2;
         if (this.cancelled) {
            future2.cancel(true);
            this.check();
         }
      }

      synchronized void stream(InputStream inputStream2) throws IOException {
         this.stream = inputStream2;
         if (this.cancelled) {
            inputStream2.close();
            this.check();
         }
      }

      synchronized void cancel() {
         this.cancelled = true;
         if (this.request != null) {
            this.request.cancel(true);
         }

         if (this.stream != null) {
            try {
               this.stream.close();
            } catch (IOException e2) {
            }
         }
      }
   }

   @FunctionalInterface
   interface Signer {
      void sign(Builder var1, URI var2) throws IOException;
   }
}
