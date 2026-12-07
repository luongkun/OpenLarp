package com.larpclient.mixin;

import com.larpclient.SkyEffectManager;
import com.larpclient.module.SkyShader;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.CloudRenderer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({CloudRenderer.class})
public class CloudRendererMixin {
   @Inject(
      method = {"renderClouds(ILnet/minecraft/client/option/CloudRenderMode;FLnet/minecraft/util/math/Vec3d;JF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderClouds(int i, CloudRenderMode cloudRenderMode, float f, Vec3d vec, long l, float f2, CallbackInfo callbackInfo) {
      SkyShader skyShader = SkyShader.getSkyShader();
      if (SkyEffectManager.isHarvestMoon() || skyShader != null && skyShader.isActive()) {
         callbackInfo.cancel();
      }
   }
}
