package com.larpclient.mixin;

import com.larpclient.module.GUIAnimation;
import com.larpclient.module.Removals;
import com.larpclient.module.Zoom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({GameRenderer.class})
public class GameRendererTiltViewWhenHurtMixin {
   @Inject(
      method = {"tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onTiltViewWhenHurt(MatrixStack matrices, float f, CallbackInfo callbackInfo) {
      if (Removals.isHidden("hurtCam")) {
         callbackInfo.cancel();
      }
   }

   @Redirect(
      method = {"renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/math/MathHelper;lerp(FFF)F"
      )},
      require = 1,
      allow = 1
   )
   private float redirectRenderWorld(float f2, float f3, float f4) {
      return Removals.hidesOverlay() ? 0.0F : MathHelper.lerp(f2, f3, f4);
   }

   @Redirect(
      method = {"renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getEffectFadeFactor(Lnet/minecraft/registry/entry/RegistryEntry;F)F"
      )},
      require = 1,
      allow = 1
   )
   private float redirectRenderWorld2(ClientPlayerEntity player, RegistryEntry<StatusEffect> registryEntry, float f5) {
      return registryEntry.equals(StatusEffects.NAUSEA) && Removals.hidesOverlay() ? 0.0F : player.getEffectFadeFactor(registryEntry, f5);
   }

   @Inject(
      method = {"getFov(Lnet/minecraft/client/render/Camera;FZ)F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetFov(Camera camera, float f6, boolean flag, CallbackInfoReturnable<Float> callbackInfoReturnable) {
      GameRenderer gameRenderer = (GameRenderer)((GameRenderer) (Object) this);
      if (!gameRenderer.isRenderingPanorama()) {
         if (Removals.isHidden("fov")) {
            callbackInfoReturnable.setReturnValue(flag ? MinecraftClient.getInstance().options.getFov().getValue().floatValue() : 70.0F);
         } else {
            GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
            if (gUIAnimation != null && flag) {
               callbackInfoReturnable.setReturnValue(gUIAnimation.smoothFov((Float)callbackInfoReturnable.getReturnValue()));
            }

            callbackInfoReturnable.setReturnValue(Zoom.adjustFov((Float)callbackInfoReturnable.getReturnValue(), gameRenderer.isRenderingPanorama()));
         }
      }
   }
}
