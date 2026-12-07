package com.larpclient.mixin;

import com.larpclient.ChunkLightCapture;
import com.larpclient.module.MotionScanner;
import com.larpclient.module.PrimeChunkFinder;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import net.minecraft.network.packet.s2c.play.LightUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class ClientPlayNetworkHandlerOnChunkDataMixin {
   @Shadow
   private ClientWorld world;

   @Inject(
      method = {"onChunkData(Lnet/minecraft/network/packet/s2c/play/ChunkDataS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void onOnChunkData(ChunkDataS2CPacket chunkDataS2CPacket, CallbackInfo callbackInfo) {
      PrimeChunkFinder.onLightUpdate(this.world, chunkDataS2CPacket.getChunkX(), chunkDataS2CPacket.getChunkZ(), chunkDataS2CPacket.getLightData(), true);
      ChunkLightCapture.onLightUpdate(this.world, chunkDataS2CPacket.getChunkX(), chunkDataS2CPacket.getChunkZ(), chunkDataS2CPacket.getLightData());
      MotionScanner.onLightUpdate(this.world, chunkDataS2CPacket.getChunkX(), chunkDataS2CPacket.getChunkZ(), chunkDataS2CPacket.getLightData());
   }

   @Inject(
      method = {"onLightUpdate(Lnet/minecraft/network/packet/s2c/play/LightUpdateS2CPacket;)V"},
      at = {@At("TAIL")}
   )
   private void onOnLightUpdate(LightUpdateS2CPacket lightUpdateS2CPacket, CallbackInfo callbackInfo2) {
      PrimeChunkFinder.onLightUpdate(this.world, lightUpdateS2CPacket.getChunkX(), lightUpdateS2CPacket.getChunkZ(), lightUpdateS2CPacket.getData(), false);
      ChunkLightCapture.onLightUpdate(this.world, lightUpdateS2CPacket.getChunkX(), lightUpdateS2CPacket.getChunkZ(), lightUpdateS2CPacket.getData());
      MotionScanner.onLightUpdate(this.world, lightUpdateS2CPacket.getChunkX(), lightUpdateS2CPacket.getChunkZ(), lightUpdateS2CPacket.getData());
   }
}
