package com.larpclient.mixin;

import com.larpclient.module.XRay;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Block.class})
public class BlockMixin {
   @Inject(
      method = {"shouldDrawSide(Lnet/minecraft/block/BlockState;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Direction;)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onShouldDrawSide(BlockState state, BlockState state2, Direction direction, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (XRay.isSeeThroughActive() && XRay.contains(state.getBlock()) && !XRay.contains(state2.getBlock())) {
         callbackInfoReturnable.setReturnValue(true);
      }
   }
}
