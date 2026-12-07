package com.larpclient.mixin;

import com.larpclient.SnowGround;
import com.larpclient.module.NoWeather;
import com.larpclient.module.Removals;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.render.state.WeatherRenderState;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WeatherRendering.class})
public class WeatherRenderingMixin {
   @Inject(
      method = {"renderPrecipitation(Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/client/render/state/WeatherRenderState;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderPrecipitation(VertexConsumerProvider vertexConsumerProvider, Vec3d vec, WeatherRenderState weatherRenderState, CallbackInfo callbackInfo) {
      if (SnowGround.isSnowing() || NoWeather.isActive() || Removals.isHidden("weather")) {
         callbackInfo.cancel();
      }
   }
}
