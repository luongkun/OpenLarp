package com.larpclient.mixin;

import com.larpclient.ProxyRoute;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;
import java.net.InetAddress;
import net.minecraft.client.network.MultiplayerServerListPinger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({MultiplayerServerListPinger.class})
public abstract class MultiplayerServerListPingerMixin {
   @Redirect(
      method = {"ping(Ljava/net/InetSocketAddress;Lnet/minecraft/client/network/ServerAddress;Lnet/minecraft/client/network/ServerInfo;Lnet/minecraft/network/NetworkingBackend;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lio/netty/bootstrap/Bootstrap;connect(Ljava/net/InetAddress;I)Lio/netty/channel/ChannelFuture;"
      )}
   )
   private ChannelFuture redirectPing(Bootstrap bootstrap2, InetAddress inetAddress, int i) {
      return ProxyRoute.connect(bootstrap2, inetAddress, i);
   }
}
