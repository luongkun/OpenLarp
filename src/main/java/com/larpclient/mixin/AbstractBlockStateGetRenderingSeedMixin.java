package com.larpclient.mixin;

import com.larpclient.module.NoBlockRotation;
import net.minecraft.block.AbstractBlock.AbstractBlockState;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractBlockState.class})
public abstract class AbstractBlockStateGetRenderingSeedMixin {
   @Inject(
      method = {"getRenderingSeed(Lnet/minecraft/util/math/BlockPos;)J"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetRenderingSeed(BlockPos pos, CallbackInfoReturnable<Long> callbackInfoReturnable) {
      if (NoBlockRotation.isActive()) {
         callbackInfoReturnable.setReturnValue(42L);
      }
   }
}
