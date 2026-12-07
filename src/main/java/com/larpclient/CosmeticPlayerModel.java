package com.larpclient;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public final class CosmeticPlayerModel extends PlayerEntityModel {
   private final BipedEntityModel<BipedEntityRenderState> bipedEntityModel;
   private final ModelPart modelPart;
   private final ModelPart modelPart2;
   private final ModelPart modelPart3;
   private final ModelPart modelPart4;
   private final PlayerEntityRenderState playerEntityRenderState = new PlayerEntityRenderState();
   private AccountCosmeticsRenderer.Snapshot snapshot;

   public CosmeticPlayerModel(ModelPart modelPart5) {
      this(modelPart5, false);
   }

   public CosmeticPlayerModel(ModelPart modelPart6, boolean flag) {
      super(modelPart6, flag);
      this.bipedEntityModel = new BipedEntityModel<>(modelPart6, RenderLayers::entityTranslucent);
      this.modelPart = modelPart6.getChild("head");
      this.modelPart2 = modelPart6.getChild("body");
      this.modelPart3 = modelPart6.getChild("right_leg");
      this.modelPart4 = modelPart6.getChild("left_leg");
   }

   public void applyPose(TitleAvatarWalk.Pose pose) {
      this.playerEntityRenderState.age = pose.ageInTicks();
      this.playerEntityRenderState.limbSwingAnimationProgress = pose.walkPosition();
      this.playerEntityRenderState.limbSwingAmplitude = pose.walkSpeed();
      this.playerEntityRenderState.relativeHeadYaw = (float)Math.toDegrees(pose.headYaw());
      this.playerEntityRenderState.pitch = (float)Math.toDegrees(pose.headPitch());
      AccountCosmeticsRenderer.applyWalkPose(this.playerEntityRenderState, pose);
      this.bipedEntityModel.setAngles(this.playerEntityRenderState);
   }

   PlayerEntityRenderState getPlayerEntityRenderState() {
      return this.playerEntityRenderState;
   }

   ModelPart getModelPart() {
      return this.modelPart;
   }

   ModelPart getLeftLeg() {
      return this.modelPart2;
   }

   ModelPart getRightLeg() {
      return this.modelPart3;
   }

   ModelPart getCape() {
      return this.modelPart4;
   }

   void applyAvatar(AccountCosmeticsRenderer.Snapshot snapshot2) {
      this.snapshot = snapshot2;
      KorbloxLegs korbloxLegs = snapshot2 == null ? null : snapshot2.korblox();
      this.modelPart.visible = snapshot2 == null || !snapshot2.headless();
      this.modelPart3.visible = korbloxLegs == null || !korbloxLegs.right();
      this.modelPart4.visible = korbloxLegs == null || !korbloxLegs.left();
   }

   AccountCosmeticsRenderer.Snapshot getSnapshot() {
      return this.snapshot;
   }
}
