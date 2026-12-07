package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

public final class KillAnimationModel {
   private PlayerEntityModel x;
   private PlayerEntityModel playerEntityModel;
   private int intValue = -1;

   public void reset() {
      this.x = this.playerEntityModel = null;
      this.intValue = -1;
   }

   public void initModel() {
      if (this.intValue != BloomQuality.intValue || this.x == null) {
         LoadedEntityModels loadedEntityModels = MinecraftClient.getInstance().getLoadedEntityModels();
         this.x = new PlayerEntityModel(loadedEntityModels.getModelPart(EntityModelLayers.PLAYER), false);
         this.playerEntityModel = new PlayerEntityModel(loadedEntityModels.getModelPart(new net.minecraft.client.render.entity.model.EntityModelLayer(net.minecraft.util.Identifier.ofVanilla("player_slim"), "main")), true);
         this.intValue = BloomQuality.intValue;
      }
   }

   public void render(
      PlayerEntityRenderState playerEntityRenderState,
      KillAnimation killAnimation,
      KillAnimation.LimbPose[] limbPoses,
      Vec3d vec,
      MatrixStack matrices,
      EffectDrawBuffers effectDrawBuffers,
      int i,
      boolean flag
   ) {
      if (this.intValue == BloomQuality.intValue && this.x != null) {
         int i2 = playerEntityRenderState.skinTextures.model() == PlayerSkinType.SLIM ? 1 : 0;
         PlayerEntityModel playerEntityModel2 = i2 != 0 ? this.playerEntityModel : this.x;

         for (ModelPart modelPart : playerEntityModel2.getRootPart().traverse()) {
            modelPart.resetTransform();
            modelPart.visible = true;
         }

         playerEntityModel2.hat.visible = playerEntityRenderState.hatVisible;
         playerEntityModel2.jacket.visible = playerEntityRenderState.jacketVisible;
         playerEntityModel2.leftSleeve.visible = playerEntityRenderState.leftSleeveVisible;
         playerEntityModel2.rightSleeve.visible = playerEntityRenderState.rightSleeveVisible;
         playerEntityModel2.leftPants.visible = playerEntityRenderState.leftPantsLegVisible;
         playerEntityModel2.rightPants.visible = playerEntityRenderState.rightPantsLegVisible;
         ModelPart[] modelParts = new ModelPart[]{playerEntityModel2.head, playerEntityModel2.body, playerEntityModel2.rightArm, playerEntityModel2.leftArm, playerEntityModel2.rightLeg, playerEntityModel2.leftLeg};

         for (int i3 = 0; i3 < limbPoses.length; i3++) {
            KillAnimation.LimbPose limbPose = limbPoses[i3];
            if (!(limbPose.alpha() <= 0.001) && !(limbPose.scale() <= 0.001) && !(limbPose.dissolve() >= 1.0)) {
               matrices.push();

               try {
                  applyLimb(matrices, limbPose, killAnimation.doubleValue, i3, i2 != 0, vec);
                  CosmeticSubmissionHandler.renderModelPart(
                     modelParts[i3], matrices, effectDrawBuffers, playerEntityRenderState.skinTextures.body().texturePath(), i, limbPose.alpha(), limbPose.dissolve(), flag
                  );
               } finally {
                  matrices.pop();
               }
            }
         }
      }
   }

   public static void applyLimb(MatrixStack matrices2, KillAnimation.LimbPose limbPose2, double d, int i4, boolean flag2, Vec3d vec2) {
      matrices2.translate(limbPose2.position().x - vec2.x, limbPose2.position().y - vec2.y, limbPose2.position().z - vec2.z);
      if (limbPose2.orientation() != null) {
         matrices2.multiply(limbPose2.orientation());
      } else {
         matrices2.multiply(new Quaternionf().rotateY((float)(Math.PI - d)).rotateXYZ((float)limbPose2.rx(), (float)limbPose2.ry(), (float)limbPose2.rz()));
      }

      float f = (float)(0.9375 * limbPose2.scale());
      if (limbPose2.stretch() == null) {
         matrices2.scale(-f, -f, f);
      } else {
         matrices2.scale((float)(-f * limbPose2.stretch().x), (float)(-f * limbPose2.stretch().y), (float)(f * limbPose2.stretch().z));
      }

      matrices2.translate(-KillAnimation.limbOffset(i4, flag2) / 16.0, -KillAnimation.DOUBLES[i4][1] / 16.0, 0.0);
   }
}
