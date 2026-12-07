package com.larpclient.mixin;

import com.larpclient.BloomQuality;
import com.larpclient.DebugProfiler;
import com.larpclient.MotionBlurEffect;
import com.larpclient.RenderCamera;
import com.larpclient.RenderClock;
import com.larpclient.SkyEffectManager;
import com.larpclient.WorldColorPostEffect;
import com.larpclient.module.SkyShader;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameRenderer.class})
public class GameRendererRenderMixin {
   @Inject(
      method = {"render(Lnet/minecraft/client/render/RenderTickCounter;Z)V"},
      at = {@At("HEAD")}
   )
   private void onRender(RenderTickCounter renderTickCounter, boolean flag, CallbackInfo callbackInfo) {
      RenderClock.update(renderTickCounter.getTickProgress(false));
      BloomQuality.reset();
      DebugProfiler.endFrame();
      BloomQuality.onQualityChanged();
      SkyEffectManager.reinit();
      SkyShader skyShader = SkyShader.getSkyShader();
      if (skyShader != null) {
         skyShader.clearDirty();
      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/render/RenderTickCounter;Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V"
      )}
   )
   private void onRender2(RenderTickCounter renderTickCounter2, boolean flag2, CallbackInfo callbackInfo2) {
      MotionBlurEffect.render();
      WorldColorPostEffect.render();
      BloomQuality.renderHud();
   }

   @ModifyExpressionValue(
      method = {"renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/GameRenderer;getFov(Lnet/minecraft/client/render/Camera;FZ)F",
         ordinal = 0
      )}
   )
   private float modifyValueRenderWorld2(float f) {
      RenderCamera.setZ(f);
      return f;
   }

   @ModifyExpressionValue(
      method = {"renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/GameRenderer;getFov(Lnet/minecraft/client/render/Camera;FZ)F",
         ordinal = 1
      )}
   )
   private float modifyValueRenderWorld(float f2) {
      RenderCamera.setTickDelta(f2);
      return f2;
   }
}
