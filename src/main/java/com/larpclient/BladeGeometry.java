package com.larpclient;

import com.larpclient.module.SwordModels;
import com.larpclient.module.ViewModel;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.SwingAnimationType;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class BladeGeometry {
   static final float FLOAT_VALUE = (float)(Math.tan(Math.toRadians(35.0)) / (0.75 * Math.tan(Math.toRadians(34.0))));
   static final float[][] FLOATS = new float[][]{
      {0.36F, 0.16F, 0.78F, 1.0F, 0.25F, 0.78F, 0.2F, 0.82F, 1.0F},
      {0.42F, 0.14F, 0.8F, 0.85F, 0.2F, 0.95F, 0.55F, 0.4F, 1.0F},
      {0.62F, 0.07F, 0.25F, 1.0F, 0.42F, 0.55F, 1.0F, 0.7F, 0.3F},
      {0.12F, 0.25F, 0.7F, 0.15F, 0.85F, 1.0F, 0.7F, 0.95F, 1.0F},
      {0.28F, 0.31F, 0.36F, 0.62F, 0.68F, 0.78F, 0.92F, 0.95F, 1.0F}
   };
   private static final float[] FLOATS2 = new float[]{1.3F, 1.0F, 1.9F};
   private static final float[] FLOATS3 = new float[]{0.011F, -0.017F, 0.007F};
   private static final float[] FLOATS4 = new float[]{-0.031F, -0.052F, -0.095F};

   public static boolean renderHeldItem(
      AbstractClientPlayerEntity abstractClientPlayerEntity,
      Hand hand,
      ItemStack stack,
      float f,
      float f2,
      float f3,
      MatrixStack matrices,
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      int i
   ) {
      SwordModels swordModels = SwordModels.getY();
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (swordModels != null && swordModels.rendersCustom(stack) && abstractClientPlayerEntity == client2.player && !abstractClientPlayerEntity.isUsingSpyglass()) {
         KnifeType knifeType = swordModels.getModel();
         int i2 = abstractClientPlayerEntity.getSkin().model() == PlayerSkinType.SLIM ? 1 : 0;
         KnifeMesh knifeMesh = KnifeAssets.meshFor(knifeType, i2 != 0);
         if (knifeMesh == null) {
            return false;
         } else {
            Arm arm2 = hand == Hand.MAIN_HAND ? abstractClientPlayerEntity.getMainArm() : abstractClientPlayerEntity.getMainArm().getOpposite();
            int i3 = arm2 == Arm.RIGHT ? 1 : -1;
            if (knifeType.isGadget()) {
               return renderKnife(abstractClientPlayerEntity, hand, arm2, i3, stack, f, f2, f3, matrices, orderedRenderCommandQueue, i, swordModels, knifeMesh);
            } else {
               KnifeInspectState knifeInspectState = swordModels.inspectState(hand);
               if (abstractClientPlayerEntity.isUsingItem() || !client2.isWindowFocused()) {
                  knifeInspectState.attack();
               }

               double d = RenderClock.tickSeconds() + Math.clamp(f3, 0.0F, 1.0F) * 0.05;
               KnifeInspectState.Pose pose2 = knifeInspectState.pose(stack, knifeType, d, f, swordModels.idleMotion.getValue());
               Matrix4f[] matrixs = swordModels.knifeAnimator(hand).animate(knifeMesh, knifeType, pose2, i3, swordModels.modelScale.getValue().floatValue(), d);
               Vector3f vec = new Vector3f(
                  i3 * swordModels.handX.getValue().floatValue(), swordModels.handY.getValue().floatValue() + pose2.floatValue, swordModels.handZ.getValue().floatValue()
               );
               Vector3f vec2 = matrixs[0].transformPosition(new Vector3f(i3 * knifeType.floatValue, knifeType.floatValue2, knifeType.floatValue3));
               matrices.push();

               boolean flag;
               try {
                  applyViewModel(matrices, hand, i3, new Vector3f(vec2).add(vec).mul(FLOAT_VALUE, FLOAT_VALUE, 1.0F));
                  matrices.scale(FLOAT_VALUE, FLOAT_VALUE, 1.0F);
                  matrices.translate(vec.x, vec.y, vec.z);
                  if (!abstractClientPlayerEntity.isInvisible()) {
                     matrices.push();

                     try {
                        matrices.multiplyPositionMatrix(matrixs[1]);
                        matrices.scale(0.72F, 0.72F, 0.72F);
                        renderArm(abstractClientPlayerEntity, hand, arm2, i3, knifeType, matrices, orderedRenderCommandQueue, i);
                     } finally {
                        matrices.pop();
                     }
                  }

                  matrices.multiplyPositionMatrix(matrixs[0]);

                  for (int i4 = 0; i4 < knifeMesh.parts().size(); i4++) {
                     KnifeMesh.Snapshot snapshot = knifeMesh.parts().get(i4);
                     matrices.push();

                     try {
                        matrices.multiplyPositionMatrix(matrixs[i4 + 2]);
                        ViewModelHandBounds.trackVertices(hand, i3 < 0, matrices, snapshot.vertices(), i3);
                        if (snapshot.name().equals("blade")) {
                           WeaponTrailRenderer.captureBlade(hand, stack, snapshot.vertices(), i3, matrices, f, pose2.intValue == 3, orderedRenderCommandQueue);
                        }

                        if (snapshot.tint()) {
                           float[] fs = FLOATS[swordModels.tintColor()];
                           int i5 = LightmapTextureManager.pack(
                              Math.max(LightmapTextureManager.getBlockLightCoordinates(i), 11), LightmapTextureManager.getSkyLightCoordinates(i)
                           );
                           orderedRenderCommandQueue.submitCustom(
                              matrices,
                              RenderLayers.entitySolid(KnifeAssets.textureId(0)),
                              (arg3, arg4) -> emitVertices(snapshot, arg3, arg4, i5, i3, 0, fs, d)
                           );

                           for (int i6 = 1; i6 <= 2; i6++) {
                              int i7 = i6;
                              orderedRenderCommandQueue.getBatchingQueue(1)
                                 .submitCustom(
                                    matrices,
                                    RenderLayers.eyes(KnifeAssets.textureId(i6)),
                                    (arg4, arg5) -> emitVertices(snapshot, arg4, arg5, i5, i3, i7, fs, d)
                                 );
                           }
                        } else {
                           orderedRenderCommandQueue.submitCustom(
                              matrices,
                              RenderLayers.entitySolid(KnifeAssets.textureFor(knifeType)),
                              (arg, arg2) -> emitGlint(snapshot, arg, arg2, i, i3, false)
                           );
                        }

                        if (swordModels.enchantmentGlint.getValue() && stack.hasGlint()) {
                           orderedRenderCommandQueue.getBatchingQueue(2)
                              .submitCustom(matrices, RenderLayers.glint(), (arg, arg2) -> emitGlint(snapshot, arg, arg2, i, i3, true));
                        }
                     } finally {
                        matrices.pop();
                     }
                  }

                  flag = true;
               } finally {
                  matrices.pop();
               }

               return flag;
            }
         }
      } else {
         return false;
      }
   }

   private static boolean renderKnife(
      AbstractClientPlayerEntity abstractClientPlayerEntity2,
      Hand hand2,
      Arm arm3,
      int i8,
      ItemStack stack2,
      float f4,
      float f5,
      float f6,
      MatrixStack matrices2,
      OrderedRenderCommandQueue orderedRenderCommandQueue2,
      int i9,
      SwordModels swordModels2,
      KnifeMesh knifeMesh2
   ) {
      if (!abstractClientPlayerEntity2.isUsingItem() && !abstractClientPlayerEntity2.isUsingRiptide() && stack2.getSwingAnimation().type() == SwingAnimationType.WHACK) {
         matrices2.push();

         boolean flag2;
         try {
            KnifeType knifeType2 = swordModels2.getModel();
            KnifeArmPose knifeArmPose = knifeType2 == KnifeType.LEDGER
               ? KnifeInspectPose.inspectPoseAt(i8, f4, f5, swordModels2.modelScale.getValue().floatValue())
               : KnifeInspectPose.inspectPose(i8, f4, f5);
            Vector3f vec3 = new Vector3f(i8 * swordModels2.handX.getValue().floatValue(), swordModels2.handY.getValue().floatValue(), swordModels2.handZ.getValue().floatValue());
            applyViewModel(matrices2, hand2, i8, knifeArmPose.weapon().getTranslation(new Vector3f()).add(vec3));
            matrices2.translate(vec3.x, vec3.y, vec3.z);
            if (knifeType2 == KnifeType.WATCH) {
               KnifeInspectState knifeInspectState2 = swordModels2.inspectState(hand2);
               if (!MinecraftClient.getInstance().isWindowFocused()) {
                  knifeInspectState2.attack();
               }

               double d2 = RenderClock.tickSeconds() + Math.clamp(f6, 0.0F, 1.0F) * 0.05;
               WatchInspectAnimation.PhaseWeight phaseWeight = swordModels2.watchAnimation(hand2).weightFor(knifeInspectState2.pose(stack2, knifeType2, d2, f4, false), d2);
               knifeArmPose = KnifeInspectPose.adjustPose(knifeArmPose, i8, phaseWeight.phase(), phaseWeight.weight());
            }

            if (!abstractClientPlayerEntity2.isInvisible()) {
               matrices2.push();

               try {
                  matrices2.multiplyPositionMatrix(knifeArmPose.arm());
                  matrices2.scale(0.72F, 0.72F, 0.72F);
                  renderArm(abstractClientPlayerEntity2, hand2, arm3, i8, knifeType2, matrices2, orderedRenderCommandQueue2, i9);
               } finally {
                  matrices2.pop();
               }
            }

            matrices2.multiplyPositionMatrix(knifeArmPose.weapon());

            for (KnifeMesh.Snapshot snapshot2 : knifeMesh2.parts()) {
               matrices2.push();

               try {
                  if (snapshot2.name().equals("case")) {
                     KnifeInspectPose.scaleCase(matrices2, swordModels2.modelScale.getValue().floatValue());
                  }

                  int i10 = knifeType2 != KnifeType.LEDGER && !snapshot2.name().equals("case") ? i8 : 1;
                  ViewModelHandBounds.trackVertices(hand2, i8 < 0, matrices2, snapshot2.vertices(), i10);
                  orderedRenderCommandQueue2.submitCustom(
                     matrices2, RenderLayers.entitySolid(KnifeAssets.textureFor(knifeType2)), (arg6, arg7) -> emitGlint(snapshot2, arg6, arg7, i9, i10, false)
                  );
                  if (swordModels2.enchantmentGlint.getValue() && stack2.hasGlint()) {
                     orderedRenderCommandQueue2.getBatchingQueue(1).submitCustom(matrices2, RenderLayers.glint(), (arg6, arg7) -> emitGlint(snapshot2, arg6, arg7, i9, i10, true));
                  }
               } finally {
                  matrices2.pop();
               }
            }

            flag2 = true;
         } finally {
            matrices2.pop();
         }

         return flag2;
      } else {
         return false;
      }
   }

   private static void applyViewModel(MatrixStack matrices3, Hand hand3, int i11, Vector3f vec4) {
      ViewModel viewModel = ViewModel.getViewModel();
      if (viewModel != null && viewModel.isRuntimeActive()) {
         viewModel.applyOffset(matrices3, hand3, i11 < 0);
         matrices3.translate(vec4.x, vec4.y, vec4.z);
         viewModel.applyRotation(matrices3, hand3, i11 < 0);
         matrices3.translate(-vec4.x, -vec4.y, -vec4.z);
      }
   }

   private static void renderArm(
      AbstractClientPlayerEntity abstractClientPlayerEntity3, Hand hand4, Arm arm4, int i12, KnifeType knifeType3, MatrixStack matrices4, OrderedRenderCommandQueue orderedRenderCommandQueue3, int i13
   ) {
      PlayerEntityRenderer playerEntityRenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getPlayerRenderer(abstractClientPlayerEntity3);
      matrices4.push();

      try {
         int i14 = abstractClientPlayerEntity3.getSkin().model() == PlayerSkinType.SLIM ? 1 : 0;
         KnifeHoldTransforms.applyHold(matrices4, knifeType3, i12, i14 != 0);
         Identifier id = abstractClientPlayerEntity3.getSkin().body().texturePath();
         if (arm4 == Arm.RIGHT) {
            playerEntityRenderer.renderRightArm(matrices4, orderedRenderCommandQueue3, i13, id, abstractClientPlayerEntity3.isModelPartVisible(PlayerModelPart.RIGHT_SLEEVE));
         } else {
            playerEntityRenderer.renderLeftArm(matrices4, orderedRenderCommandQueue3, i13, id, abstractClientPlayerEntity3.isModelPartVisible(PlayerModelPart.LEFT_SLEEVE));
         }

         PlayerEntityModel playerEntityModel = (PlayerEntityModel) playerEntityRenderer.getModel();
         ViewModelHandBounds.trackArm(hand4, i12 < 0, matrices4, arm4 == Arm.RIGHT ? playerEntityModel.rightArm : playerEntityModel.leftArm);
         FlameParticles.render(arm4, matrices4, orderedRenderCommandQueue3, true);
      } finally {
         matrices4.pop();
      }
   }

   private static void emitGlint(KnifeMesh.Snapshot snapshot3, Entry entry, VertexConsumer consumer, int i15, int i16, boolean flag3) {
      float[] fs2 = snapshot3.vertices();

      for (int i17 = 0; i17 < fs2.length; i17 += 32) {
         for (int i18 = 0; i18 < 4; i18++) {
            int i19 = i17 + KnifeMesh.vertexIndex(i16, i18) * 8;
            consumer.vertex(entry, i16 * fs2[i19], fs2[i19 + 1], fs2[i19 + 2])
               .color(-1)
               .texture(flag3 ? i16 * fs2[i19] : fs2[i19 + 3], flag3 ? fs2[i19 + 1] : fs2[i19 + 4])
               .overlay(OverlayTexture.DEFAULT_UV)
               .light(i15)
               .normal(entry, i16 * fs2[i19 + 5], fs2[i19 + 6], fs2[i19 + 7]);
         }
      }
   }

   static void emitVertices(KnifeMesh.Snapshot snapshot4, Entry entry2, VertexConsumer consumer2, int i20, int i21, int i22, float[] fs3, double d3) {
      float[] fs4 = snapshot4.vertices();
      float[] fs5 = snapshot4.finishUv();
      int[] is = snapshot4.finishColor();
      float f7 = FLOATS2[i22];
      float f8 = (float)(d3 * FLOATS3[i22] % 1.0) + (i22 == 1 ? 0.37F : 0.0F);
      float f9 = (float)(d3 * FLOATS4[i22] % 1.0);
      float f10 = (float)(d3 % 3600.0);

      for (int i23 = 0; i23 < fs4.length; i23 += 32) {
         for (int i24 = 0; i24 < 4; i24++) {
            int i25 = i23 + KnifeMesh.vertexIndex(i21, i24) * 8;
            float f11 = fs5[i25 / 4];
            float f12 = fs5[i25 / 4 + 1];
            int i26;
            if (i22 == 0) {
               float f13 = 1.25F * (is[i25 / 8] & 0xFF) / 255.0F;
               i26 = packedColor(1.0F, fs3[0] * f13, fs3[1] * f13, fs3[2] * f13);
            } else if (i22 == 1) {
               float f14 = 0.5F + 0.5F * (float)Math.sin(f12 * 7.0F - f10 * 1.3F);
               i26 = packedColor(0.85F, fs3[3] + (fs3[6] - fs3[3]) * f14, fs3[4] + (fs3[7] - fs3[4]) * f14, fs3[5] + (fs3[8] - fs3[5]) * f14);
            } else {
               i26 = packedColor(0.75F + 0.25F * (float)Math.sin(f12 * 23.0F + f11 * 11.0F - f10 * 3.1F), 1.0F, 1.0F, 1.0F);
            }

            consumer2.vertex(entry2, i21 * fs4[i25], fs4[i25 + 1], fs4[i25 + 2])
               .color(i26)
               .texture(f11 * f7 + f8, f12 * f7 + f9)
               .overlay(OverlayTexture.DEFAULT_UV)
               .light(i20)
               .normal(entry2, i21 * fs4[i25 + 5], fs4[i25 + 6], fs4[i25 + 7]);
         }
      }
   }

   private static int packedColor(float f15, float f16, float f17, float f18) {
      return Math.round(Math.clamp(f15, 0.0F, 1.0F) * 255.0F) << 24
         | Math.round(Math.clamp(f16, 0.0F, 1.0F) * 255.0F) << 16
         | Math.round(Math.clamp(f17, 0.0F, 1.0F) * 255.0F) << 8
         | Math.round(Math.clamp(f18, 0.0F, 1.0F) * 255.0F);
   }

   private BladeGeometry() {
   }
}
