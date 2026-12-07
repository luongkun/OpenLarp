package com.larpclient.mixin;

import com.larpclient.module.Removals;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.fog.FogModifier;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.render.fog.StatusEffectFogModifier;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({FogRenderer.class})
public class FogRendererMixin {
   @Inject(
      method = {"getCameraSubmersionType(Lnet/minecraft/client/render/Camera;)Lnet/minecraft/block/enums/CameraSubmersionType;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetCameraSubmersionType(Camera camera, CallbackInfoReturnable<CameraSubmersionType> callbackInfoReturnable) {
      if (callbackInfoReturnable.getReturnValue() == CameraSubmersionType.WATER && Removals.isHidden("water")
         || callbackInfoReturnable.getReturnValue() == CameraSubmersionType.LAVA && Removals.isHidden("lava")) {
         callbackInfoReturnable.setReturnValue(CameraSubmersionType.ATMOSPHERIC);
      }
   }

   @Redirect(
      method = {"getFogColor(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/world/ClientWorld;IF)Lorg/joml/Vector4f;", "applyFog(Lnet/minecraft/client/render/Camera;ILnet/minecraft/client/render/RenderTickCounter;FLnet/minecraft/client/world/ClientWorld;)Lorg/joml/Vector4f;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/fog/FogModifier;shouldApply(Lnet/minecraft/block/enums/CameraSubmersionType;Lnet/minecraft/entity/Entity;)Z"
      )},
      require = 2,
      allow = 2
   )
   private boolean redirectGetFogColor(FogModifier fogModifier, CameraSubmersionType cameraSubmersionType, Entity entity2) {
      return (!(fogModifier instanceof StatusEffectFogModifier) || !Removals.hidesScreenOverlay()) && fogModifier.shouldApply(cameraSubmersionType, entity2);
   }
}
