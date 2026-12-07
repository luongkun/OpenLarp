package com.larpclient;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.DragonEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public final class DragonWingRenderer {
   public static final Identifier IDENTIFIER = Identifier.ofVanilla("textures/entity/enderdragon/dragon.png");
   public static final float FLOAT_VALUE = 0.15F;
   public static final float FLOAT_VALUE2 = 2.25F;
   public static final float FLOAT_VALUE3 = 3.4F;
   public static final float FLOAT_VALUE4 = 4.2F;
   public static final int INT_VALUE = 48;
   public static final float FLOAT_VALUE5 = 50.0F;
   public static final float FLOAT_VALUE6 = 64.0F;

   public static float wingScale(boolean flag) {
      return flag ? 4.2F : 3.4F;
   }

   public static float wingSpan(float f) {
      return 2.1F + 4.0F * (float)Math.sqrt(2.0) * 0.15F * f;
   }

   public static float interpolateAngle(float f2, float f3, float f4, float f5) {
      float f6 = clamp(f2);
      float f7 = clamp(f3);
      float f8 = clamp(f4);
      float f9 = clamp(f5);
      float f10 = 0.12566371F * (1.0F + 0.45F * f6 + 1.1F * f8) * (1.0F - 0.25F * f7);
      return lerp(f10, 0.09817477F, f9);
   }

   public static DragonWingRenderer.Angles angles(float f11, float f12, float f13, float f14, float f15) {
      float f16 = clamp(f12);
      float f17 = clamp(f13);
      float f18 = clamp(f14);
      float f19 = clamp(f15);
      float f20 = lerp(-85.0F, -78.0F, f16);
      float f21 = -12.0F - 6.0F * f16 - 10.0F * f17 - 4.0F * f18 * (1.0F - f16);
      float f22 = -28.0F + 16.0F * f17;
      float f23 = -6.0F + 6.0F * f16 + 2.0F * f17;
      float f24 = (0.16F + 0.06F * f16 + 0.3F * f18 * (1.0F - 0.35F * f16)) * (1.0F - 0.6F * f17);
      f20 = lerp(f20, -85.0F, f19);
      f21 = lerp(f21, -8.0F, f19);
      f22 = lerp(f22, -4.0F, f19);
      f23 = lerp(f23, -5.0F, f19);
      f24 = lerp(f24, 0.1F, f19);
      return new DragonWingRenderer.Angles(
         toRadians(f20) - (float)Math.cos(f11) * 0.2F * f24,
         toRadians(f21) + (float)Math.sin(f11 - 0.6F) * 0.24F * f24,
         toRadians(f22) - (float)(Math.sin(f11) + 0.125) * 0.8F * f24,
         toRadians(f23) - (float)(Math.sin(f11 + 2.0F) + 0.5) * 0.75F * 0.6F * f24
      );
   }

   public static float sprintScale(float f25, boolean flag2, float f26) {
      return flag2 ? f25 * Math.clamp(f26 * f26 / 100.0F, 0.0F, 1.0F) : f25;
   }

   public static float segmentLength(int i) {
      double d = i * 0.6180339887498949 % 1.0;
      return (float)((d < 0.0 ? d + 1.0 : d) * 2.0 * Math.PI);
   }

   public static RenderLayer renderLayer(int i2) {
      return i2 >>> 24 == 255 ? RenderLayers.entityCutoutNoCull(IDENTIFIER) : RenderLayers.entityTranslucent(IDENTIFIER);
   }

   private static float clamp(float f27) {
      return Math.clamp(f27, 0.0F, 1.0F);
   }

   private static float lerp(float f28, float f29, float f30) {
      return f28 + (f29 - f28) * f30;
   }

   private static float toRadians(float f31) {
      return f31 * (float) (Math.PI / 180.0);
   }

   private DragonWingRenderer() {
   }

   public record Angles(float wingX, float wingY, float wingZ, float tipZ) {
   }

   public static final class ModelParts {
      private final ModelPart modelPart;
      private final ModelPart modelPart2;
      private final ModelPart modelPart3;
      private final ModelPart modelPart4;

      public ModelParts(ModelPart modelPart5) {
         ModelPart modelPart6 = modelPart5.getChild("body");
         this.modelPart = modelPart6.getChild("left_wing");
         this.modelPart2 = this.modelPart.getChild("left_wing_tip");
         this.modelPart3 = modelPart6.getChild("right_wing");
         this.modelPart4 = this.modelPart3.getChild("right_wing_tip");
      }

      public static DragonWingRenderer.ModelParts getModelParts() {
         return new DragonWingRenderer.ModelParts(DragonEntityModel.createTexturedModelData().createModel());
      }

      public ModelPart partFor(int i3) {
         return i3 > 0 ? this.modelPart : this.modelPart3;
      }

      public void setAngles(DragonWingRenderer.Angles angles2) {
         this.modelPart.setOrigin(0.0F, 0.0F, 0.0F);
         this.modelPart3.setOrigin(0.0F, 0.0F, 0.0F);
         this.modelPart.setAngles(angles2.wingX(), angles2.wingY(), angles2.wingZ());
         this.modelPart3.setAngles(angles2.wingX(), -angles2.wingY(), -angles2.wingZ());
         this.modelPart2.setAngles(0.0F, 0.0F, angles2.tipZ());
         this.modelPart4.setAngles(0.0F, 0.0F, -angles2.tipZ());
      }

      public static void applyTransform(MatrixStack matrices, int i4, float f32, boolean flag3) {
         matrices.translate(i4 * 2.25F / 16.0F, DragonWingRenderer.wingScale(flag3) / 16.0F, DragonWingRenderer.wingSpan(f32) / 16.0F);
         float f33 = 0.15F * f32;
         matrices.scale(f33, f33, f33);
      }

      public void render(MatrixStack matrices2, VertexConsumer consumer, float f34, boolean flag4, int i5, int i6) {
         for (int i7 = -1; i7 <= 1; i7 += 2) {
            matrices2.push();

            try {
               applyTransform(matrices2, i7, f34, flag4);
               this.partFor(i7).render(matrices2, consumer, i5, OverlayTexture.DEFAULT_UV, i6);
            } finally {
               matrices2.pop();
            }
         }
      }
   }
}
