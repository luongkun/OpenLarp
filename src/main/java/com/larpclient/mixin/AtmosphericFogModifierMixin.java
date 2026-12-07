package com.larpclient.mixin;

import com.larpclient.AfterDarkSkyEffect;
import com.larpclient.module.CustomSky;
import com.larpclient.module.SkyShader;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.AtmosphericFogModifier;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AtmosphericFogModifier.class})
public class AtmosphericFogModifierMixin {
   @Inject(
      method = {"applyStartEndModifier(Lnet/minecraft/client/render/fog/FogData;Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/world/ClientWorld;FLnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("RETURN")}
   )
   private void onApplyStartEndModifier(FogData fogData, Camera camera, ClientWorld world2, float f, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      CustomSky customSky = CustomSky.getCustomSky();
      if (CustomSky.isActive()) {
         float f2 = customSky.getFogDistance();
         fogData.environmentalStart *= f2;
         fogData.environmentalEnd *= f2;
         fogData.renderDistanceStart *= f2;
         fogData.renderDistanceEnd *= f2;
         fogData.skyEnd *= f2;
         fogData.cloudEnd *= f2;
      }
   }

   @Inject(
      method = {"getFogColor(Lnet/minecraft/client/world/ClientWorld;Lnet/minecraft/client/render/Camera;IF)I"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetFogColor(ClientWorld world3, Camera camera2, int i, float f3, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
      AfterDarkSkyEffect.setSkyColor((Integer)callbackInfoReturnable.getReturnValue());
      CustomSky customSky2 = CustomSky.getCustomSky();
      SkyShader skyShader = SkyShader.getSkyShader();
      if (CustomSky.isActive()) {
         if (!customSky2.isMatchFog()) {
            return;
         }

         callbackInfoReturnable.setReturnValue(customSky2.getThemePreset().horizon());
      } else {
         if (skyShader == null || !skyShader.isVisible()) {
            return;
         }

         callbackInfoReturnable.setReturnValue(skyShader.color());
      }

      AfterDarkSkyEffect.setSkyColor((Integer)callbackInfoReturnable.getReturnValue());
   }
}
