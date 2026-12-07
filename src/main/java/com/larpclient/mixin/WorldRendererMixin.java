package com.larpclient.mixin;

import com.larpclient.module.CustomSky;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
public class WorldRendererMixin {
   @Inject(
      method = {"renderClouds(Lnet/minecraft/client/render/FrameGraphBuilder;Lnet/minecraft/client/option/CloudRenderMode;Lnet/minecraft/util/math/Vec3d;JFIF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderClouds(FrameGraphBuilder frameGraphBuilder, CloudRenderMode cloudRenderMode, Vec3d vec, long l, float f, int i, float f2, CallbackInfo callbackInfo) {
      if (CustomSky.isActive() && !CustomSky.getCustomSky().isClouds()) {
         callbackInfo.cancel();
      }
   }
}
