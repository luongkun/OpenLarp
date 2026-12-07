package com.larpclient.mixin;

import com.larpclient.module.Backtrack;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.crash.CrashException;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class ClientPlayNetworkHandlerMixin {
   @Redirect(
      method = {"onBundle(Lnet/minecraft/network/packet/s2c/play/BundleS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/packet/Packet;apply(Lnet/minecraft/network/listener/PacketListener;)V"
      )}
   )
   private <T extends PacketListener> void redirectOnBundle(Packet<T> packet2, T t) {
      Runnable task = () -> {
         if (t.accepts(packet2)) {
            try {
               packet2.apply(t);
            } catch (Exception e) {
               if (e instanceof CrashException crashException && crashException.getCause() instanceof OutOfMemoryError) {
                  throw NetworkThreadUtils.createCrashException(e, packet2, t);
               }

               t.onPacketException(packet2, e);
            }
         }
      };
      if (Backtrack.isHolding() || !Backtrack.shouldHold(packet2, t, task)) {
         packet2.apply(t);
      }
   }
}
