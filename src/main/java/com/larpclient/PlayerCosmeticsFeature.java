package com.larpclient;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

public final class PlayerCosmeticsFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
   public PlayerCosmeticsFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> featureRendererContext) {
      super(featureRendererContext);
   }

   public void render(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int i, PlayerEntityRenderState playerEntityRenderState, float f, float f2) {
      KorbloxLegs korbloxLegs = ((RobloxAvatarAccess)playerEntityRenderState).larp$korblox();
      if (korbloxLegs != null && !playerEntityRenderState.invisible && !playerEntityRenderState.spectator) {
         int i2 = LivingEntityRenderer.getOverlay(playerEntityRenderState, 0.0F);
         PlayerEntityModel playerEntityModel = this.getContextModel();
         if (korbloxLegs.right()) {
            KorbloxLegRenderer.renderQueued(matrices, orderedRenderCommandQueue, playerEntityModel.rightLeg, korbloxLegs, i, i2, false);
         }

         if (korbloxLegs.left()) {
            KorbloxLegRenderer.renderQueued(matrices, orderedRenderCommandQueue, playerEntityModel.leftLeg, korbloxLegs, i, i2, true);
         }
      }
   }
}
