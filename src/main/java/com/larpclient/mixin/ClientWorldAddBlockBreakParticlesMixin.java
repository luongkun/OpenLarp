package com.larpclient.mixin;

import com.larpclient.module.Removals;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
public class ClientWorldAddBlockBreakParticlesMixin {
   @Inject(
      method = {"addBlockBreakParticles(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onAddBlockBreakParticles(BlockPos pos, BlockState state, CallbackInfo callbackInfo) {
      if (Removals.isHidden("breakParticles")) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"spawnBlockBreakingParticle(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSpawnBlockBreakingParticle(BlockPos pos2, Direction direction, CallbackInfo callbackInfo2) {
      if (Removals.isHidden("breakParticles")) {
         callbackInfo2.cancel();
      }
   }
}
