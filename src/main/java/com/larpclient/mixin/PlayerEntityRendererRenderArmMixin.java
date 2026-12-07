package com.larpclient.mixin;

import com.larpclient.ClientLog;
import com.larpclient.CosmeticSubmissionHandler;
import com.larpclient.module.SelfVisuals;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({PlayerEntityRenderer.class})
public class PlayerEntityRendererRenderArmMixin {
   @Redirect(
      method = {"renderArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;Lnet/minecraft/client/model/ModelPart;Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModelPart(Lnet/minecraft/client/model/ModelPart;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IILnet/minecraft/client/texture/Sprite;)V"
      )}
   )
   private void redirectRenderArm(OrderedRenderCommandQueue orderedRenderCommandQueue, ModelPart modelPart, MatrixStack matrices, RenderLayer renderLayer, int i, int i2, Sprite sprite) {
      try {
         if (CosmeticSubmissionHandler.renderPart(modelPart, matrices, orderedRenderCommandQueue, renderLayer, i, i2, sprite)) {
            return;
         }
      } catch (RuntimeException e) {
         ClientLog.errorOnce("SelfVisuals", "First-person arm stage=material shader=model/material failed; restoring vanilla arms", e);
         SelfVisuals selfVisuals = SelfVisuals.getSelfVisuals();
         if (selfVisuals != null) {
            selfVisuals.disable();
         }
      }

      orderedRenderCommandQueue.submitModelPart(modelPart, matrices, renderLayer, i, i2, sprite);
   }
}
