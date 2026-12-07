package com.larpclient;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.MinecraftClientHttpException;
import com.mojang.authlib.yggdrasil.response.ErrorResponse;
import com.mojang.util.UndashedUuid;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.DefaultFullHttpRequest;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpHeaderValues;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.ssl.SslHandler;
import io.netty.resolver.NoopAddressResolverGroup;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLParameters;
import net.minecraft.network.NetworkingBackend;

final class ProxySessionJoin {
   static final URI U_RI = URI.create("https://sessionserver.mojang.com/session/minecraft/join");
   static final int INT_VALUE = 10000;
   static final int INT_VALUE2 = 15;
   static final int INT_VALUE3 = 65536;

   private ProxySessionJoin() {
   }

   static void joinSession(ProxyValidation.Active active2, UUID uuid, String text2, String text3) throws AuthenticationException {
      JsonObject json2 = new JsonObject();
      json2.addProperty("accessToken", text2);
      json2.addProperty("selectedProfile", UndashedUuid.toString(uuid));
      json2.addProperty("serverId", text3);

      ProxySessionJoin.StatusBody statusBody;
      try {
         statusBody = post(active2, U_RI, json2.toString());
      } catch (IOException e) {
         ClientLog.warn(
            "Proxy",
            "Mojang join check through {} failed ({}); the server login stops instead of going direct",
            active2.settings().label(),
            e.getClass().getSimpleName()
         );
         throw new AuthenticationException(e.getMessage());
      } catch (InterruptedException e2) {
         Thread.currentThread().interrupt();
         throw new AuthenticationException("Proxy " + active2.settings().label() + ": the join check was interrupted");
      }

      if (statusBody.status() / 100 == 2) {
         ClientLog.info("Proxy", "Mojang join check passed through {}", active2.settings().label());
      } else {
         ClientLog.warn("Proxy", "Mojang join check through {} returned HTTP {}", active2.settings().label(), statusBody.status());
         throw authError(statusBody.status(), statusBody.body());
      }
   }

   static AuthenticationException authError(int i, String text4) {
      ErrorResponse errorResponse = parseError(text4);
      return (errorResponse == null ? new MinecraftClientHttpException(i) : new MinecraftClientHttpException(i, errorResponse)).toAuthenticationException();
   }

   static long ping(ProxyValidation.Active active3) throws IOException, InterruptedException {
      long l = System.nanoTime();
      CompletableFuture future = new CompletableFuture();
      ChannelFuture channelFuture = bootstrap(active3, new ProxySessionJoin.ChannelInitializerImpl(active3, future)).connect(address(active3, U_RI.getHost()));
      channelFuture.addListener(arg -> {
         if (!arg.isSuccess()) {
            future.completeExceptionally(arg.cause());
         }
      });

      long l2;
      try {
         await(active3, future);
         l2 = (System.nanoTime() - l) / 1000000L;
      } finally {
         channelFuture.channel().close();
      }

      return l2;
   }

   static ProxySessionJoin.StatusBody post(ProxyValidation.Active active4, URI uRI, String text5) throws IOException, InterruptedException {
      if ("https".equals(uRI.getScheme()) && uRI.getPort() == -1) {
         byte[] bs = text5.getBytes(StandardCharsets.UTF_8);
         DefaultFullHttpRequest defaultFullHttpRequest = new DefaultFullHttpRequest(HttpVersion.HTTP_1_1, HttpMethod.POST, uRI.getRawPath(), Unpooled.wrappedBuffer(bs));
         defaultFullHttpRequest.headers()
            .set(HttpHeaderNames.HOST, uRI.getHost())
            .set(HttpHeaderNames.CONTENT_TYPE, "application/json; charset=utf-8")
            .set(HttpHeaderNames.CONTENT_LENGTH, bs.length)
            .set(HttpHeaderNames.ACCEPT, "application/json")
            .set(HttpHeaderNames.USER_AGENT, "Java/" + System.getProperty("java.version"))
            .set(HttpHeaderNames.CONNECTION, HttpHeaderValues.CLOSE);
         CompletableFuture future2 = new CompletableFuture();

         ChannelFuture channelFuture2;
         try {
            channelFuture2 = bootstrap(active4, new ProxySessionJoin.ChannelInitializerImpl2(active4, uRI.getHost(), defaultFullHttpRequest, future2)).connect(address(active4, uRI.getHost()));
         } catch (RuntimeException e3) {
            defaultFullHttpRequest.release();
            throw e3;
         }

         channelFuture2.addListener(arg2 -> {
            if (!arg2.isSuccess()) {
               future2.completeExceptionally(arg2.cause());
            }
         });

         ProxySessionJoin.StatusBody statusBody2;
         try {
            statusBody2 = (ProxySessionJoin.StatusBody) await(active4, future2);
         } finally {
            channelFuture2.channel().close();
         }

         return statusBody2;
      } else {
         throw new IllegalArgumentException("Proxy requests use default HTTPS endpoints");
      }
   }

   private static Bootstrap bootstrap(ProxyValidation.Active active5, ChannelHandler channelHandler) {
      NetworkingBackend networkingBackend = NetworkingBackend.remote(false);
      return (Bootstrap)((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().group(networkingBackend.getEventLoopGroup())).channel(networkingBackend.getChannelClass()))
            .resolver(NoopAddressResolverGroup.INSTANCE)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 10000))
         .handler(channelHandler);
   }

   private static InetSocketAddress address(ProxyValidation.Active active6, String text6) throws IOException {
      return active6.settings().type() == ProxyValidation.Protocol.SOCKS4
         ? new InetSocketAddress(InetAddress.getByName(text6), 443)
         : InetSocketAddress.createUnresolved(text6, 443);
   }

   private static <T> T await(ProxyValidation.Active active7, CompletableFuture<T> future3) throws IOException, InterruptedException {
      try {
         return future3.get(15L, TimeUnit.SECONDS);
      } catch (TimeoutException timeoutException) {
         future3.cancel(false);
         throw new ProxyChannelHandler.IOExceptionImpl("Proxy " + active7.settings().label() + ": the request did not finish in time");
      } catch (ExecutionException executionException) {
         Throwable t = executionException.getCause();
         if (t instanceof ProxyChannelHandler.IOExceptionImpl iOExceptionImpl) {
            throw iOExceptionImpl;
         } else if (t instanceof SSLException) {
            throw new ProxyChannelHandler.IOExceptionImpl("Proxy " + active7.settings().label() + ": the secure connection through the proxy failed", t);
         } else {
            throw new ProxyChannelHandler.IOExceptionImpl("Proxy " + active7.settings().label() + ": the request failed", t);
         }
      }
   }

   private static ErrorResponse parseError(String text7) {
      try {
         JsonObject json3 = JsonParser.parseString(text7).getAsJsonObject();
         return new ErrorResponse(stringField(json3, "path"), stringField(json3, "error"), stringField(json3, "errorMessage"), null);
      } catch (RuntimeException e4) {
         return null;
      }
   }

   private static String stringField(JsonObject json4, String text8) {
      return json4.has(text8) && json4.get(text8).isJsonPrimitive() ? json4.get(text8).getAsString() : null;
   }

   private static SslHandler tlsHandler(String text9) throws NoSuchAlgorithmException {
      SSLEngine sSLEngine = SSLContext.getDefault().createSSLEngine(text9, 443);
      sSLEngine.setUseClientMode(true);
      SSLParameters sSLParameters = sSLEngine.getSSLParameters();
      sSLParameters.setEndpointIdentificationAlgorithm("HTTPS");
      sSLParameters.setServerNames(List.of(new SNIHostName(text9)));
      sSLEngine.setSSLParameters(sSLParameters);
      return new SslHandler(sSLEngine);
   }

   static final class ChannelInboundHandlerAdapterImpl extends ChannelInboundHandlerAdapter {
      private final CompletableFuture<Void> completableFuture;

      ChannelInboundHandlerAdapterImpl(CompletableFuture<Void> future4) {
         this.completableFuture = future4;
      }

      public void channelActive(ChannelHandlerContext channelHandlerContext) {
         this.completableFuture.complete(null);
         channelHandlerContext.close();
      }
   }

   static final class ChannelInitializerImpl extends ChannelInitializer<Channel> {
      private final ProxyValidation.Active active;
      private final CompletableFuture<Void> completableFuture;

      ChannelInitializerImpl(ProxyValidation.Active active8, CompletableFuture<Void> future5) {
         this.active = active8;
         this.completableFuture = future5;
      }

      protected void initChannel(Channel channel2) {
         channel2.pipeline()
            .addLast("larp_proxy", new ProxyChannelHandler(this.active))
            .addLast("larp_probe", new ProxySessionJoin.ChannelInboundHandlerAdapterImpl(this.completableFuture));
      }
   }

   static final class ChannelInitializerImpl2 extends ChannelInitializer<Channel> {
      private final ProxyValidation.Active active;
      private final String text;
      private final FullHttpRequest fullHttpRequest;
      private final CompletableFuture<ProxySessionJoin.StatusBody> completableFuture;

      ChannelInitializerImpl2(ProxyValidation.Active active9, String text10, FullHttpRequest fullHttpRequest2, CompletableFuture<ProxySessionJoin.StatusBody> future6) {
         this.active = active9;
         this.text = text10;
         this.fullHttpRequest = fullHttpRequest2;
         this.completableFuture = future6;
      }

      protected void initChannel(Channel channel3) throws Exception {
         channel3.pipeline()
            .addLast("larp_proxy", new ProxyChannelHandler(this.active))
            .addLast("tls", ProxySessionJoin.tlsHandler(this.text))
            .addLast("http", new HttpClientCodec())
            .addLast("aggregate", new HttpObjectAggregator(65536))
            .addLast("larp_response", new ProxySessionJoin.SimpleChannelInboundHandlerImpl(this.fullHttpRequest, this.completableFuture));
      }
   }

   static final class SimpleChannelInboundHandlerImpl extends SimpleChannelInboundHandler<FullHttpResponse> {
      private final FullHttpRequest fullHttpRequest;
      private final CompletableFuture<ProxySessionJoin.StatusBody> completableFuture;

      SimpleChannelInboundHandlerImpl(FullHttpRequest fullHttpRequest3, CompletableFuture<ProxySessionJoin.StatusBody> future7) {
         this.fullHttpRequest = fullHttpRequest3;
         this.completableFuture = future7;
      }

      public void channelActive(ChannelHandlerContext channelHandlerContext2) {
         channelHandlerContext2.writeAndFlush(this.fullHttpRequest.retain());
      }

      protected void channelRead0(ChannelHandlerContext channelHandlerContext3, FullHttpResponse fullHttpResponse) {
         this.completableFuture.complete(new ProxySessionJoin.StatusBody(fullHttpResponse.status().code(), fullHttpResponse.content().toString(StandardCharsets.UTF_8)));
         channelHandlerContext3.close();
      }

      public void exceptionCaught(ChannelHandlerContext channelHandlerContext4, Throwable t2) {
         this.completableFuture.completeExceptionally(t2);
         channelHandlerContext4.close();
      }

      public void channelInactive(ChannelHandlerContext channelHandlerContext5) {
         this.completableFuture.completeExceptionally(new IOException("The connection closed before a response"));
      }

      public void handlerRemoved(ChannelHandlerContext channelHandlerContext6) {
         if (this.fullHttpRequest.refCnt() > 0) {
            this.fullHttpRequest.release();
         }
      }
   }

   record StatusBody(int status, String body) {
   }
}
