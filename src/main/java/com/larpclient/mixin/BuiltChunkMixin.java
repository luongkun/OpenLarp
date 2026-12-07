package com.larpclient.mixin;

import com.larpclient.module.GUIAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"net/minecraft/client/render/chunk/ChunkBuilder$BuiltChunk"}
)
public class BuiltChunkMixin {
   @Shadow
   private long field_64231;

   @Inject(
      method = {"method_76298"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onMethod_76298(long l, CallbackInfoReturnable<Float> callbackInfoReturnable) {
      GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
      if (gUIAnimation != null && gUIAnimation.hidesChunkUpdates()) {
         callbackInfoReturnable.setReturnValue((float)gUIAnimation.easing((double)(l - this.field_64231) / gUIAnimation.durationMs()));
      }
   }
}
