package com.larpclient.mixin.render.model;

import com.larpclient.WalkRigAccess;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityRenderer.class})
public class PlayerEntityRendererMixin {
   @Inject(
      method = {"renderArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;Lnet/minecraft/client/model/ModelPart;Z)V"},
      at = {@At("HEAD")}
   )
   private void onRenderArm(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int i, Identifier id, ModelPart modelPart, boolean flag, CallbackInfo callbackInfo) {
      ((WalkRigAccess)((PlayerEntityRenderer)((PlayerEntityRenderer) (Object) this)).getModel()).larpRestoreWalkRig();
   }
}
