package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.ChunkData;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class ClientPlayNetworkHandlerMixin {
   @Shadow
   private ClientWorld world;

   @Inject(
      method = {"loadChunk(IILnet/minecraft/network/packet/s2c/play/ChunkData;)V"},
      at = {@At("TAIL")}
   )
   private void onLoadChunk(int i, int i2, ChunkData chunkData, CallbackInfo callbackInfo) {
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      if (this.world != null && fakeSpawnerController.isActive()) {
         WorldChunk worldChunk = this.world.getChunk(i, i2);
         fakeSpawnerController.onChunkLoad(worldChunk, worldChunk.getBlockEntities().keySet());
      }
   }
}
