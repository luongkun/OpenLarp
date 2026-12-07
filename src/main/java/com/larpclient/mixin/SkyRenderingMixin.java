package com.larpclient.mixin;

import com.larpclient.SkyEffectManager;
import com.larpclient.module.CustomSky;
import com.larpclient.module.SkyShader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({SkyRendering.class})
public class SkyRenderingMixin {
   @Unique
   private final SkyEffectManager skyEffectManager = new SkyEffectManager();

   @Inject(
      method = {"renderTopSky(I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderTopSky(int i, CallbackInfo callbackInfo) {
      if (this.skyEffectManager.renderHalloween(MinecraftClient.getInstance().getFramebuffer())) {
         callbackInfo.cancel();
      } else if (CustomSky.isActive()) {
         if (this.skyEffectManager.renderCustom(MinecraftClient.getInstance().getFramebuffer(), CustomSky.getCustomSky())) {
            callbackInfo.cancel();
         }
      } else {
         SkyShader skyShader = SkyShader.getSkyShader();
         if (skyShader != null && skyShader.isVisible() && skyShader.render(MinecraftClient.getInstance().getFramebuffer())) {
            callbackInfo.cancel();
         }
      }
   }

   @Unique
   private static boolean isCustomSky() {
      SkyShader skyShader2 = SkyShader.getSkyShader();
      return SkyEffectManager.isHarvestMoon() || skyShader2 != null && skyShader2.isActive();
   }

   @Inject(
      method = {"renderCelestialBodies(Lnet/minecraft/client/util/math/MatrixStack;FFFLnet/minecraft/world/MoonPhase;FF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderCelestialBodies(MatrixStack matrices, float f, float f2, float f3, MoonPhase moonPhase, float f4, float f5, CallbackInfo callbackInfo2) {
      if (isCustomSky()) {
         callbackInfo2.cancel();
      }
   }

   @Inject(
      method = {"updateRenderState(Lnet/minecraft/client/world/ClientWorld;FLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/state/SkyRenderState;)V"},
      at = {@At("RETURN")}
   )
   private void onUpdateRenderState(ClientWorld world2, float f6, Camera camera, SkyRenderState skyRenderState, CallbackInfo callbackInfo3) {
      if (CustomSky.isActive()) {
         skyRenderState.starBrightness = CustomSky.getCustomSky().hasSunMoon() ? 0.0F : CustomSky.getCustomSky().flagBrightness() * skyRenderState.rainGradient;
      }
   }

   @Inject(
      method = {"renderSun(FLnet/minecraft/client/util/math/MatrixStack;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderSun(float f7, MatrixStack matrices2, CallbackInfo callbackInfo4) {
      if (CustomSky.isActive() && !CustomSky.getCustomSky().isShowVanillaSun()) {
         callbackInfo4.cancel();
      }
   }

   @Inject(
      method = {"renderMoon(Lnet/minecraft/world/MoonPhase;FLnet/minecraft/client/util/math/MatrixStack;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderMoon(MoonPhase moonPhase2, float f8, MatrixStack matrices3, CallbackInfo callbackInfo5) {
      if (CustomSky.isActive() && !CustomSky.getCustomSky().isShowVanillaMoon()) {
         callbackInfo5.cancel();
      }
   }

   @Inject(
      method = {"renderSkyDark()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderSkyDark(CallbackInfo callbackInfo6) {
      if (CustomSky.isActive() || isCustomSky()) {
         callbackInfo6.cancel();
      }
   }

   @Inject(
      method = {"renderGlowingSky(Lnet/minecraft/client/util/math/MatrixStack;FI)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderGlowingSky(MatrixStack matrices4, float f9, int i2, CallbackInfo callbackInfo7) {
      if (CustomSky.isActive() || isCustomSky()) {
         callbackInfo7.cancel();
      }
   }

   @Inject(
      method = {"close"},
      at = {@At("HEAD")}
   )
   private void onClose(CallbackInfo callbackInfo8) {
      this.skyEffectManager.close();
   }
}
