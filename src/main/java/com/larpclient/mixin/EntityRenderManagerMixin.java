package com.larpclient.mixin;

import com.larpclient.module.KillFX;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityRenderManager.class})
public final class EntityRenderManagerMixin {
   @Inject(
      method = {"getAndUpdateRenderState(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/client/render/entity/state/EntityRenderState;"},
      at = {@At("RETURN")}
   )
   private void onGetAndUpdateRenderState(Entity entity2, float f, CallbackInfoReturnable<EntityRenderState> callbackInfoReturnable) {
      KillFX killFX = KillFX.getX();
      if (killFX != null) {
         killFX.capture(entity2, (EntityRenderState)callbackInfoReturnable.getReturnValue());
      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/client/render/state/CameraRenderState;DDDLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRender(
      EntityRenderState entityRenderState,
      CameraRenderState cameraRenderState,
      double d,
      double d2,
      double d3,
      MatrixStack matrices,
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      CallbackInfo callbackInfo
   ) {
      KillFX killFX2 = KillFX.getX();
      if (killFX2 != null && killFX2.isHidden(entityRenderState)) {
         callbackInfo.cancel();
      }
   }
}
