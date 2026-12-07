package com.larpclient.mixin;

import com.larpclient.module.HitFX;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntityRenderer.class})
public class LivingEntityRendererGetMixColorMixin {
   @Inject(
      method = {"getMixColor(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;)I"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetMixColor(LivingEntityRenderState livingEntityRenderState, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
      HitFX hitFX = HitFX.getHitFX();
      if (livingEntityRenderState.hurt && hitFX != null && hitFX.tintsEntity()) {
         callbackInfoReturnable.setReturnValue(hitFX.primaryColor());
      }
   }
}
