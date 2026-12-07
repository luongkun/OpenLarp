package com.larpclient;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

public final class EmotePoseApplier {
   private EmotePoseApplier() {
   }

   public static void applyModel(BipedEntityModel<?> bipedEntityModel, float[] fs, float f) {
      applyPart(bipedEntityModel.head, fs, EmotecraftJsonReader.BodyPart.HEAD, f);
      applyPart(bipedEntityModel.body, fs, EmotecraftJsonReader.BodyPart.TORSO, f);
      applyPart(bipedEntityModel.rightArm, fs, EmotecraftJsonReader.BodyPart.RIGHT_ARM, f);
      applyPart(bipedEntityModel.leftArm, fs, EmotecraftJsonReader.BodyPart.LEFT_ARM, f);
      applyPart(bipedEntityModel.rightLeg, fs, EmotecraftJsonReader.BodyPart.RIGHT_LEG, f);
      applyPart(bipedEntityModel.leftLeg, fs, EmotecraftJsonReader.BodyPart.LEFT_LEG, f);
   }

   public static float[] sample(float[] fs2, float f2) {
      EmotecraftJsonReader.BodyPart[] bodyParts = new EmotecraftJsonReader.BodyPart[]{
         EmotecraftJsonReader.BodyPart.RIGHT_ARM,
         EmotecraftJsonReader.BodyPart.LEFT_ARM,
         EmotecraftJsonReader.BodyPart.RIGHT_LEG,
         EmotecraftJsonReader.BodyPart.LEFT_LEG
      };
      float[] fs3 = null;

      for (int i = 0; i < bodyParts.length; i++) {
         float f3 = fs2[bodyParts[i].ordinal() * 10 + 6];
         if (!Float.isNaN(f3)) {
            if (fs3 == null) {
               fs3 = new float[4];
            }

            fs3[i] = f3 * f2;
         }
      }

      return fs3;
   }

   public static void applyBody(MatrixStack matrices, float[] fs4, float f4) {
      int i2 = EmotecraftJsonReader.BodyPart.BODY.ordinal() * 10;
      matrices.translate(scaled(fs4[i2], f4), scaled(fs4[i2 + 1], f4) + 0.7F, scaled(fs4[i2 + 2], f4));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotation(scaled(fs4[i2 + 5], f4)));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotation(scaled(fs4[i2 + 4], f4)));
      matrices.multiply(RotationAxis.POSITIVE_X.rotation(scaled(fs4[i2 + 3], f4)));
      matrices.translate(0.0F, -0.7F, 0.0F);
   }

   private static void applyPart(ModelPart modelPart, float[] fs5, EmotecraftJsonReader.BodyPart bodyPart, float f5) {
      int i3 = bodyPart.ordinal() * 10;
      modelPart.originX = lerpOr(modelPart.originX, fs5[i3], f5);
      modelPart.originY = lerpOr(modelPart.originY, fs5[i3 + 1], f5);
      modelPart.originZ = lerpOr(modelPart.originZ, fs5[i3 + 2], f5);
      modelPart.pitch = lerpOr(modelPart.pitch, fs5[i3 + 3], f5);
      modelPart.yaw = lerpOr(modelPart.yaw, fs5[i3 + 4], f5);
      modelPart.roll = lerpOr(modelPart.roll, fs5[i3 + 5], f5);
   }

   static float lerpOr(float f6, float f7, float f8) {
      return Float.isNaN(f7) ? f6 : f6 + (f7 - f6) * f8;
   }

   private static float scaled(float f9, float f10) {
      return Float.isNaN(f9) ? 0.0F : f9 * f10;
   }
}
