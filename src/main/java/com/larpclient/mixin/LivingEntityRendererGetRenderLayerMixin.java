package com.larpclient.mixin;

import com.larpclient.CosmeticSubmissionHandler;
import com.larpclient.module.SelfVisuals;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntityRenderer.class})
public class LivingEntityRendererGetRenderLayerMixin {
   @Inject(
      method = {"getRenderLayer(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;ZZZ)Lnet/minecraft/client/render/RenderLayer;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetRenderLayer(LivingEntityRenderState livingEntityRenderState, boolean flag, boolean flag2, boolean flag3, CallbackInfoReturnable<RenderLayer> callbackInfoReturnable) {
      if (!CosmeticSubmissionHandler.isCapturing() && SelfVisuals.isStyled(livingEntityRenderState)) {
         callbackInfoReturnable.setReturnValue(null);
      }
   }
}
