package com.larpclient.mixin;

import com.larpclient.CriticalHitState;
import com.larpclient.module.Backtrack;
import com.larpclient.module.FakeLag;
import com.larpclient.module.FakePay;
import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientConnection.class})
public class ClientConnectionSendMixin {
   @Inject(
      method = {"send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;Z)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSend(Packet<?> packet2, ChannelFutureListener channelFutureListener, boolean flag, CallbackInfo callbackInfo) {
      if (!Backtrack.isHoldingStatic()) {
         if (FakePay.interceptPacket(packet2)) {
            callbackInfo.cancel();
         } else if (Backtrack.isActiveStatic() && Backtrack.interceptSend((ClientConnection)((ClientConnection) (Object) this), packet2, channelFutureListener, flag)) {
            callbackInfo.cancel();
         } else if (FakeLag.isActive() && FakeLag.interceptSend((ClientConnection)((ClientConnection) (Object) this), packet2, channelFutureListener, flag)) {
            callbackInfo.cancel();
         } else {
            CriticalHitState.onPacket(packet2);
         }
      }
   }

   @Inject(
      method = {"handlePacket(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;)V"},
      at = {@At("HEAD")}
   )
   private static void onHandlePacket(Packet<?> packet3, PacketListener packetListener, CallbackInfo callbackInfo2) {
      Backtrack.forceMainThread(packet3, packetListener);
   }
}
