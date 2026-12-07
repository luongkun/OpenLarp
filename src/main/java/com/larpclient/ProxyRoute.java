package com.larpclient;

import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.util.AttributeKey;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.Objects;
import java.util.UUID;

public final class ProxyRoute {
   public static final AttributeKey<ProxyValidation.Active> ATTRIBUTE_KEY = AttributeKey.valueOf("larp_proxy_route");
   private static volatile ProxyRoute.ActiveBlocked activeBlocked = new ProxyRoute.ActiveBlocked(null, null);

   private ProxyRoute() {
   }

   public static ProxyValidation.Active active() {
      return activeBlocked.active();
   }

   public static String blocked() {
      return activeBlocked.blocked();
   }

   public static void use(ProxyValidation.Active active2) {
      activeBlocked = new ProxyRoute.ActiveBlocked(Objects.requireNonNull(active2), null);
      ClientLog.info("Proxy", "Server traffic now uses {} ({})", active2.settings().label(), active2.settings().authenticated() ? "with login" : "no login");
   }

   public static void clear() {
      if (activeBlocked.active() != null || activeBlocked.blocked() != null) {
         ClientLog.info("Proxy", "Proxy off; server traffic connects directly");
      }

      activeBlocked = new ProxyRoute.ActiveBlocked(null, null);
   }

   public static void block(String text) {
      activeBlocked = new ProxyRoute.ActiveBlocked(null, Objects.requireNonNull(text));
      ClientLog.warn("Proxy", "Server connections paused: {}", text);
   }

   public static ChannelFuture connect(Bootstrap bootstrap2, InetAddress inetAddress, int i) {
      ProxyRoute.ActiveBlocked activeBlocked2 = activeBlocked;
      if (!isLocalAddress(inetAddress)) {
         if (activeBlocked2.blocked() != null) {
            throw new UncheckedIOException(new ProxyChannelHandler.IOExceptionImpl(activeBlocked2.blocked()));
         } else if (activeBlocked2.active() == null) {
            return bootstrap2.connect(inetAddress, i);
         } else {
            bootstrap2.handler(new ProxyRoute.ChannelInitializerImpl(activeBlocked2.active(), bootstrap2.config().handler()));
            ClientLog.debug("Proxy", "Opening a server connection through {}", activeBlocked2.active().settings().label());
            return bootstrap2.connect(inetAddress, i);
         }
      } else {
         if (activeBlocked2.active() != null || activeBlocked2.blocked() != null) {
            ClientLog.debug("Proxy", "Local server address; connecting directly");
         }

         return bootstrap2.connect(inetAddress, i);
      }
   }

   public static void joinServer(MinecraftSessionService minecraftSessionService, Channel channel2, UUID uuid, String text2, String text3) throws AuthenticationException {
      ProxyValidation.Active active3 = channel2 == null ? null : (ProxyValidation.Active)channel2.attr(ATTRIBUTE_KEY).get();
      if (active3 != null) {
         ProxySessionJoin.joinSession(active3, uuid, text2, text3);
      } else {
         int i2 = channel2 != null && channel2.remoteAddress() instanceof InetSocketAddress inetSocketAddress && inetSocketAddress.getAddress() != null && isLocalAddress(inetSocketAddress.getAddress())
            ? 1
            : 0;
         if (i2 == 0 && (activeBlocked.active() != null || activeBlocked.blocked() != null)) {
            ClientLog.warn("Proxy", "A direct server connection is logging in while the proxy is on; it was opened before the proxy changed");
         }

         minecraftSessionService.joinServer(uuid, text2, text3);
      }
   }

   public static boolean isLocalAddress(InetAddress inetAddress2) {
      return inetAddress2.isLoopbackAddress()
         || inetAddress2.isAnyLocalAddress()
         || inetAddress2.isLinkLocalAddress()
         || inetAddress2.isSiteLocalAddress()
         || inetAddress2 instanceof Inet6Address && (inetAddress2.getAddress()[0] & 254) == 252;
   }

   public static long ping(ProxyValidation.Active active4) throws IOException, InterruptedException {
      return ProxySessionJoin.ping(active4);
   }

   private record ActiveBlocked(ProxyValidation.Active active, String blocked) {
   }

   static final class ChannelInitializerImpl extends ChannelInitializer<Channel> {
      private final ProxyValidation.Active active;
      private final ChannelHandler channelHandler;

      ChannelInitializerImpl(ProxyValidation.Active active5, ChannelHandler channelHandler2) {
         this.active = active5;
         this.channelHandler = Objects.requireNonNull(channelHandler2);
      }

      protected void initChannel(Channel channel3) {
         channel3.attr(ProxyRoute.ATTRIBUTE_KEY).set(this.active);
         channel3.pipeline().addLast(new ChannelHandler[]{this.channelHandler}).addFirst("larp_proxy", new ProxyChannelHandler(this.active));
      }
   }
}
