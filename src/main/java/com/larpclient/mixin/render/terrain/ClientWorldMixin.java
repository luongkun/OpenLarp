package com.larpclient.mixin.render.terrain;

import com.larpclient.VolumetricWaterEngine;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
public abstract class ClientWorldMixin {
   @Inject(
      method = {"updateListeners(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;I)V"},
      at = {@At("HEAD")}
   )
   private void onUpdateListeners(BlockPos pos, BlockState state, BlockState state2, int i, CallbackInfo callbackInfo) {
      if (state != state2) {
         VolumetricWaterEngine.onBlockUpdate(pos, state, state2);
      }
   }
}
