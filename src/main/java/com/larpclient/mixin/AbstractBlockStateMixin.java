package com.larpclient.mixin;

import com.larpclient.module.XRay;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.AbstractBlock.AbstractBlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractBlockState.class})
public class AbstractBlockStateMixin {
   @Inject(
      method = {"isOpaqueFullCube()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onIsOpaqueFullCube(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (XRay.isSeeThroughActive()) {
         AbstractBlockState abstractBlockState = (AbstractBlockState)((AbstractBlockState) (Object) this);
         if (!XRay.contains(abstractBlockState.getBlock())) {
            callbackInfoReturnable.setReturnValue(false);
         }
      }
   }

   @Inject(
      method = {"isOpaque()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onIsOpaque(CallbackInfoReturnable<Boolean> callbackInfoReturnable2) {
      if (XRay.isSeeThroughActive()) {
         AbstractBlockState abstractBlockState2 = (AbstractBlockState)((AbstractBlockState) (Object) this);
         if (!XRay.contains(abstractBlockState2.getBlock())) {
            callbackInfoReturnable2.setReturnValue(false);
         }
      }
   }

   @Inject(
      method = {"getRenderType()Lnet/minecraft/block/BlockRenderType;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetRenderType(CallbackInfoReturnable<BlockRenderType> callbackInfoReturnable3) {
      if (XRay.isSeeThroughActive()) {
         AbstractBlockState abstractBlockState3 = (AbstractBlockState)((AbstractBlockState) (Object) this);
         if (!XRay.contains(abstractBlockState3.getBlock())) {
            callbackInfoReturnable3.setReturnValue(BlockRenderType.INVISIBLE);
         }
      }
   }
}
