package com.larpclient.mixin.fakespawner;

import com.larpclient.RenderPassFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"com/misterpemodder/shulkerboxtooltip/impl/renderer/BasePreviewRenderer"}
)
public abstract class BasePreviewRendererMixin {
   @Inject(
      method = {"drawInnerTooltip"},
      at = {@At("HEAD")},
      require = 0
   )
   private void onDrawInnerTooltip(CallbackInfo callbackInfo) {
      RenderPassFlag.setActive(true);
   }

   @Inject(
      method = {"drawInnerTooltip"},
      at = {@At("RETURN")},
      require = 0
   )
   private void onDrawInnerTooltip2(CallbackInfo callbackInfo2) {
      RenderPassFlag.setActive(false);
   }
}
