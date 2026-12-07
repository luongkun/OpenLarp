package com.larpclient.mixin;

import com.larpclient.HandChamsRenderer;
import com.larpclient.HandEffectRenderer;
import com.larpclient.ViewModelOutline;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({GameRenderer.class})
public abstract class GameRendererMixin {
   @WrapOperation(
      method = {"renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/GameRenderer;renderHand(FZLorg/joml/Matrix4f;)V"
      )}
   )
   private void wrapRenderWorld(GameRenderer gameRenderer, float f, boolean flag, Matrix4f matrix, Operation<Void> operation) {
      if (gameRenderer.isRenderingPanorama()) {
         HandEffectRenderer.close();
         HandChamsRenderer.close();
         ViewModelOutline.close();
      }

      boolean flag2 = !gameRenderer.isRenderingPanorama() && HandChamsRenderer.prepare();
      boolean flag3 = !gameRenderer.isRenderingPanorama() && HandEffectRenderer.capture();
      boolean flag4 = !gameRenderer.isRenderingPanorama() && ViewModelOutline.prepare();
      boolean flag5 = false;

      try {
         operation.call(new Object[]{gameRenderer, f, flag, matrix});
         flag5 = true;
      } finally {
         if (flag2) {
            if (flag5) {
               HandChamsRenderer.render();
            } else {
               HandChamsRenderer.close();
            }
         }

         if (flag3) {
            if (flag5) {
               HandEffectRenderer.composite();
            } else {
               HandEffectRenderer.reload();
            }
         }

         if (flag4) {
            if (flag5) {
               ViewModelOutline.render();
            } else {
               ViewModelOutline.close();
            }
         }
      }
   }
}
