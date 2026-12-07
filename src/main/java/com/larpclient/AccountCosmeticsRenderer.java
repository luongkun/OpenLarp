package com.larpclient;

import com.larpclient.module.Capes;
import com.larpclient.module.ChinaHat;
import com.larpclient.module.HeadlessKorblox;
import com.larpclient.module.SkinChanger;
import com.larpclient.module.Wings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.render.state.special.PlayerSkinGuiElementRenderState;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.entity.model.PlayerCapeModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class AccountCosmeticsRenderer {
   private static final int INT_VALUE = 15728880;
   static final float FLOAT_VALUE = 1.85F;
   static final float FLOAT_VALUE2 = 0.15F;
   static final float FLOAT_VALUE3 = 1.4F;
   static final float FLOAT_VALUE4 = 0.15F;
   private final DragonWingMesh.FlapState flapState = new DragonWingMesh.FlapState();
   private DragonWingRenderer.ModelParts modelParts;
   private String text = "";
   private static int intValue = -1;
   private static final ChinaHatFireRenderer CHINA_HAT_FIRE_RENDERER = new ChinaHatFireRenderer(0L);

   static ChinaHat.HatStyle getHatStyle() {
      ChinaHat chinaHat = ChinaHat.getChinaHat();
      return chinaHat == null ? null : chinaHat.getHatStyle();
   }

   static Wings.WingsData getWingsData() {
      Wings wings2 = Wings.getWings();
      return wings2 == null ? null : wings2.getWingsData();
   }

   static boolean isHeadlessActive() {
      HeadlessKorblox headlessKorblox = HeadlessKorblox.getHeadlessKorblox();
      return headlessKorblox != null && headlessKorblox.isActive();
   }

   static KorbloxLegs getKorbloxLegs() {
      HeadlessKorblox headlessKorblox2 = HeadlessKorblox.getHeadlessKorblox();
      return headlessKorblox2 == null ? null : headlessKorblox2.korbloxLegs();
   }

   static double wingRise(ChinaHat.HatStyle hatStyle, Wings.WingsData wingsData) {
      double d = hatStyle == null ? 0.0 : hatStyle.rise() + 0.05;
      if (wingsData != null) {
         d = Math.max(d, (double)((wingsData.dragon() ? 0.15F : 0.15F) * wingsData.size()));
      }

      return d;
   }

   static double wingRadius(ChinaHat.HatStyle hatStyle2, Wings.WingsData wingsData2) {
      double d2 = hatStyle2 == null ? 0.0 : hatStyle2.radius() + 0.05;
      if (wingsData2 != null) {
         d2 = Math.max(d2, (double)((wingsData2.dragon() ? 1.4F : 1.85F) * wingsData2.size()));
      }

      return d2;
   }

   static SkinTextures resolveSkinTextures(UUID uuid, SkinTextures skinTextures) {
      SkinTextures skinTextures2 = DisplayAppearance.skinFor(uuid, skinTextures);
      SkinChanger skinChanger = SkinChanger.getY();
      if (skinChanger != null) {
         skinTextures2 = skinChanger.apply(skinTextures2);
      }

      Capes capes = Capes.getCapes();
      return capes == null ? skinTextures2 : capes.applyCape(skinTextures2);
   }

   static void applyWalkPose(PlayerEntityRenderState playerEntityRenderState, TitleAvatarWalk.Pose pose2) {
      float f = pose2.walkSpeed() / 4.0F;
      playerEntityRenderState.field_53537 = Math.clamp(f * 300.0F, 0.0F, 150.0F);
      playerEntityRenderState.field_53538 = 0.0F;
      float f2 = pose2.walkPosition() * 0.15F;
      float f3 = Math.min(0.1F, f);
      playerEntityRenderState.field_53536 = (float)Math.sin(f2 * 6.0F) * 32.0F * f3;
   }

   static Identifier capeTextureOf(SkinTextures skinTextures3) {
      return skinTextures3.cape() != null && MinecraftClient.getInstance().options.isPlayerModelPartEnabled(PlayerModelPart.CAPE) ? skinTextures3.cape().texturePath() : null;
   }

   AccountCosmeticsRenderer.Snapshot buildSnapshot(
      Identifier id, ChinaHat.HatStyle hatStyle3, Wings.WingsData wingsData3, TitleAvatarWalk.Pose pose3, PlayerCapeModel playerCapeModel
   ) {
      return this.buildSnapshotFull(id, hatStyle3, wingsData3, false, null, pose3, playerCapeModel);
   }

   AccountCosmeticsRenderer.Snapshot buildSnapshotFull(
      Identifier id2, ChinaHat.HatStyle hatStyle4, Wings.WingsData wingsData4, boolean flag3, KorbloxLegs korbloxLegs2, TitleAvatarWalk.Pose pose4, PlayerCapeModel playerCapeModel2
   ) {
      if (playerCapeModel2 == null) {
         id2 = null;
      }

      float f4 = pose4.ageInTicks();
      this.flapState.tickFull(f4, false, pose4.walkSpeed(), false, false, Vec3d.ZERO);
      DragonWingRenderer.Angles angles2 = null;
      if (wingsData4 != null && wingsData4.dragon()) {
         if (this.modelParts == null) {
            this.modelParts = DragonWingRenderer.ModelParts.getModelParts();
         }

         this.flapState.advancePhase(DragonWingRenderer.interpolateAngle(this.flapState.getOpen(), 0.0F, 0.0F, 0.0F));
         angles2 = DragonWingRenderer.angles(this.flapState.getPhase(), this.flapState.getOpen(), 0.0F, 0.0F, 0.0F);
      }

      String text2 = (id2 == null ? "-" : id2)
         + "|"
         + (hatStyle4 == null ? "-" : hatStyle4.label())
         + "|"
         + (wingsData4 == null ? "-" : (wingsData4.dragon() ? "dragon" : "luminous"))
         + "|"
         + flag3
         + "|"
         + (korbloxLegs2 == null ? "-" : korbloxLegs2.legs());
      if (!text2.equals(this.text)) {
         this.text = text2;
         ClientLog.info(
            "Menu",
            "Account model cosmetics: cape={}, hat={}, wings={}, headless={}, korblox={}",
            id2 == null ? "none" : id2,
            hatStyle4 == null ? "none" : hatStyle4.label(),
            wingsData4 == null ? "none" : (wingsData4.dragon() ? "Ender Dragon" : "Luminous"),
            flag3,
            korbloxLegs2 == null ? "none" : (korbloxLegs2.right() && korbloxLegs2.left() ? "both legs" : (korbloxLegs2.right() ? "right leg" : "left leg"))
         );
      }

      if (id2 == null && hatStyle4 == null && wingsData4 == null && !flag3 && korbloxLegs2 == null) {
         return null;
      } else {
         int i = wingsData4 == null ? 0 : Wings.pulseColor(wingsData4.first(), wingsData4.second(), f4 / 20.0);
         int i2 = wingsData4 == null ? 0 : Wings.shimmerColor(wingsData4.first(), wingsData4.second(), f4 / 20.0);
         return new AccountCosmeticsRenderer.Snapshot(playerCapeModel2, id2, hatStyle4, wingsData4, i, i2, this.modelParts, angles2, f4, this.flapState.getOpen(), flag3, korbloxLegs2);
      }
   }

   public static void renderSkinPreview(PlayerSkinGuiElementRenderState playerSkinGuiElementRenderState, Matrix4fc matrix4fc, MatrixStack matrices, Immediate immediate) {
      if (playerSkinGuiElementRenderState.playerModel() instanceof CosmeticPlayerModel cosmeticPlayerModel && cosmeticPlayerModel.getSnapshot() != null) {
         int i3 = BloomQuality.intValue;
         if (intValue != i3) {
            AccountCosmeticsRenderer.Snapshot snapshot2 = cosmeticPlayerModel.getSnapshot();

            try {
               if (snapshot2.cape() != null) {
                  snapshot2.capeModel().setAngles(cosmeticPlayerModel.getPlayerEntityRenderState());
                  snapshot2.capeModel().render(matrices, immediate.getBuffer(RenderLayers.entitySolid(snapshot2.cape())), 15728880, OverlayTexture.DEFAULT_UV);
                  immediate.draw();
               }

               KorbloxLegs korbloxLegs3 = snapshot2.korblox();
               if (korbloxLegs3 != null) {
                  if (korbloxLegs3.right()) {
                     KorbloxLegRenderer.renderImmediate(matrices, immediate, cosmeticPlayerModel.getRightLeg(), korbloxLegs3, 15728880, OverlayTexture.DEFAULT_UV, false);
                  }

                  if (korbloxLegs3.left()) {
                     KorbloxLegRenderer.renderImmediate(matrices, immediate, cosmeticPlayerModel.getCape(), korbloxLegs3, 15728880, OverlayTexture.DEFAULT_UV, true);
                  }
               }

               Wings.WingsData wingsData5 = snapshot2.wings();
               if (wingsData5 != null && wingsData5.dragon()) {
                  MatrixStack matrices2 = new MatrixStack();
                  matrices2.peek().copy(matrices.peek());
                  cosmeticPlayerModel.getLeftLeg().applyTransform(matrices2);
                  DragonWingRenderer.ModelParts modelParts2 = snapshot2.dragon();
                  DragonWingRenderer.Angles angles3 = snapshot2.angles();
                  modelParts2.setAngles(angles3);
                  modelParts2.render(matrices2, immediate.getBuffer(DragonWingRenderer.renderLayer(wingsData5.dragonColor())), wingsData5.size(), false, 15728880, wingsData5.dragonColor());
                  immediate.draw();
               }

               AccountCosmeticsRenderer.State state2 = new AccountCosmeticsRenderer.State();
               applyHatTransform(state2, cosmeticPlayerModel, new Matrix4f(matrix4fc).invert().mul(matrices.peek().getPositionMatrix()), snapshot2);
               MatrixStack matrices3 = new MatrixStack();
               matrices3.peek().getPositionMatrix().set(matrix4fc);
               state2.drawBuffered(immediate, matrices3);
            } catch (RuntimeException e) {
               intValue = i3;
               ClientLog.error("Menu", "Account model cosmetics submission failed; body only until resource reload", e);
            }
         }
      }
   }

   static void applyHatTransform(AccountCosmeticsRenderer.State state3, CosmeticPlayerModel cosmeticPlayerModel2, Matrix4f matrix, AccountCosmeticsRenderer.Snapshot snapshot3) {
      ChinaHat.HatStyle hatStyle5 = snapshot3.hat();
      if (hatStyle5 != null) {
         MatrixStack matrices4 = new MatrixStack();
         matrices4.peek().getPositionMatrix().set(matrix);
         cosmeticPlayerModel2.getModelPart().applyTransform(matrices4);
         state3.blend(ParticleStyle.Blend.ALPHA);
         HornsMeshRenderer.Snapshot snapshot4 = hatStyle5.horns() != null ? HornsMeshRenderer.mesh() : null;
         if (snapshot4 != null) {
            float f5 = (float)hatStyle5.radius();
            Vector3f vec = matrix.transformDirection(0.0F, -1.0F, 0.0F, new Vector3f()).normalize();
            Vector3f vec2 = matrices4.peek()
               .getPositionMatrix()
               .transformPosition(0.0F, -0.5F, snapshot4.centerZ() * f5, new Vector3f())
               .add(new Vector3f(vec).mul(0.24F * f5));
            CHINA_HAT_FIRE_RENDERER.tick(snapshot3.age() / 20.0, vec2.x, vec2.y, vec2.z, vec.x, vec.y, vec.z, f5 * hatStyle5.horns().size(), hatStyle5.horns().heat());
            state3.renderHat(matrices4.peek().getPositionMatrix(), hatStyle5.radius(), hatStyle5.horns(), CHINA_HAT_FIRE_RENDERER);
         } else if (hatStyle5.accessory() != null) {
            List list = HatMeshLoader.crownSnapshots(hatStyle5.accessory());
            int i4 = !list.isEmpty() && BitcoinPetMesh.ensureLoaded("Menu") ? 1 : 0;
            HatMeshLoader.render(state3, matrices4.peek().getPositionMatrix(), hatStyle5.accessory(), hatStyle5.radius(), (hatStyle5.top() >>> 24) / 255.0, i4 == 0);
            if (i4 != 0) {
               for (HatMeshLoader.Snapshot snapshot5 : (Iterable<HatMeshLoader.Snapshot>) (Iterable<?>) list) {
                  state3.addCoinTransform(snapshot5.coin(), HatMeshLoader.placementTransform(matrices4.peek().getPositionMatrix(), snapshot5, hatStyle5.radius(), new Matrix4f()));
               }
            }
         } else if (hatStyle5.kippah()) {
            CapeMesh.render(state3, matrices4.peek().getPositionMatrix(), hatStyle5.radius(), hatStyle5.height(), hatStyle5.offset(), hatStyle5.top(), hatStyle5.rim(), hatStyle5.outline());
         } else {
            ChinaHatMesh.render(state3, matrices4.peek().getPositionMatrix(), hatStyle5.radius(), hatStyle5.height(), hatStyle5.offset(), hatStyle5.top(), hatStyle5.rim(), hatStyle5.outline());
         }
      }

      if (snapshot3.wings() != null && !snapshot3.wings().dragon()) {
         applyWingTransform(state3, cosmeticPlayerModel2, matrix, snapshot3, snapshot3.wings());
      }
   }

   private static void applyWingTransform(
      AccountCosmeticsRenderer.State state4, CosmeticPlayerModel cosmeticPlayerModel3, Matrix4f matrix2, AccountCosmeticsRenderer.Snapshot snapshot6, Wings.WingsData wingsData6
   ) {
      MatrixStack matrices5 = new MatrixStack();
      matrices5.peek().getPositionMatrix().set(matrix2);
      cosmeticPlayerModel3.getLeftLeg().applyTransform(matrices5);
      DragonWingMesh.WingPose wingPose = DragonWingMesh.pose(0.0F, 0.0F, 0.0F, 0.0F);
      DragonWingMesh.Outline outline2 = DragonWingMesh.outline(snapshot6.age(), snapshot6.walking(), 0.0F, 0.0F);
      DragonWingMesh.Membrane[] membranes = new DragonWingMesh.Membrane[2];
      int i5 = -1;

      for (int i6 = 0; i5 <= 1; i6++) {
         Matrix4f matrix3 = new Matrix4f(matrices5.peek().getPositionMatrix())
            .mul(DragonWingMesh.wingTransform(wingPose, snapshot6.age(), snapshot6.walking(), wingsData6.size(), i5, false));
         membranes[i6] = DragonWingMesh.buildMembrane(Vec3d.ZERO, matrix3, i5, outline2, snapshot6.primary(), snapshot6.secondary(), wingsData6.size());
         i5 += 2;
      }

      for (DragonWingMesh.Layer layer : DragonWingMesh.Layer.values()) {
         for (DragonWingMesh.Membrane membrane : membranes) {
            DragonWingMesh.render(state4, membrane, layer);
         }
      }
   }

   record Snapshot(
      PlayerCapeModel capeModel,
      Identifier cape,
      ChinaHat.HatStyle hat,
      Wings.WingsData wings,
      int primary,
      int secondary,
      DragonWingRenderer.ModelParts dragon,
      DragonWingRenderer.Angles angles,
      float age,
      float walking,
      boolean headless,
      KorbloxLegs korblox
   ) {
   }

   static final class State implements GeometrySink {
      private final List<AccountCosmeticsRenderer.State.Snapshot2> snapshot2s = new ArrayList<>();
      private final List<AccountCosmeticsRenderer.State.CoinTransform> coinTransforms = new ArrayList<>();
      private AccountCosmeticsRenderer.State.Snapshot snapshot;
      private final Vector3f z = new Vector3f();
      private ParticleStyle.Blend blend = ParticleStyle.Blend.ALPHA;
      private ParticleStyle.Blend blend2;
      private boolean flag;
      private boolean flag2;
      private float[] floats = new float[768];
      private int[] ints = new int[256];
      private int intValue;

      @Override
      public void blend(ParticleStyle.Blend blend3) {
         this.blend = blend3;
      }

      @Override
      public void solid(boolean flag4) {
         this.flag = flag4;
      }

      void addCoinTransform(int i7, Matrix4f matrix4) {
         this.coinTransforms.add(new AccountCosmeticsRenderer.State.CoinTransform(i7, matrix4));
      }

      void renderHat(Matrix4f matrix5, double d3, ChinaHat.Look look2, ChinaHatFireRenderer chinaHatFireRenderer) {
         this.snapshot = new AccountCosmeticsRenderer.State.Snapshot(new Matrix4f(matrix5), d3, look2, chinaHatFireRenderer);
      }

      @Override
      public void modelVertex(Matrix4f matrix6, float f6, float f7, float f8, int i8) {
         matrix6.transformPosition(f6, f7, f8, this.z);
         this.vertex(this.z.x, this.z.y, this.z.z, i8);
      }

      @Override
      public void vertex(double d4, double d5, double d6, int i9) {
         if (this.blend2 != this.blend || this.flag2 != this.flag) {
            this.ensureCapacity();
            this.blend2 = this.blend;
            this.flag2 = this.flag;
         }

         if (this.intValue == this.ints.length) {
            this.ints = Arrays.copyOf(this.ints, this.intValue * 2);
            this.floats = Arrays.copyOf(this.floats, this.intValue * 6);
         }

         this.floats[this.intValue * 3] = (float)d4;
         this.floats[this.intValue * 3 + 1] = (float)d5;
         this.floats[this.intValue * 3 + 2] = (float)d6;
         this.ints[this.intValue++] = i9;
      }

      @Override
      public void ribbon(Vec3d vec3, Vec3d vec4, double d7, int i10, int i11) {
         double d8 = vec4.x - vec3.x;
         double d9 = vec4.y - vec3.y;
         double d10 = vec4.z - vec3.z;
         if (!(d8 * d8 + d9 * d9 + d10 * d10 < 1.0E-10)) {
            double d11 = Math.hypot(d8, d9);
            double d12 = d11 < 1.0E-8 ? 0.5 : d9 / d11 / 2.0;
            double d13 = d11 < 1.0E-8 ? 0.0 : -d8 / d11 / 2.0;
            this.vertex(vec3.x + d12 * d7, vec3.y + d13 * d7, vec3.z, i10);
            this.vertex(vec4.x + d12 * d7, vec4.y + d13 * d7, vec4.z, i11);
            this.vertex(vec4.x - d12 * d7, vec4.y - d13 * d7, vec4.z, i11);
            this.vertex(vec3.x - d12 * d7, vec3.y - d13 * d7, vec3.z, i10);
         }
      }

      List<Vector3f> collectVertices() {
         this.ensureCapacity();
         ArrayList list2 = new ArrayList();

         for (AccountCosmeticsRenderer.State.Snapshot2 snapshot22 : this.snapshot2s) {
            for (int i12 = 0; i12 < snapshot22.colors.length; i12++) {
               list2.add(new Vector3f(snapshot22.points[i12 * 3], snapshot22.points[i12 * 3 + 1], snapshot22.points[i12 * 3 + 2]));
            }
         }

         return list2;
      }

      private void ensureCapacity() {
         if (this.blend2 != null && this.intValue > 0) {
            this.snapshot2s
               .add(
                  new AccountCosmeticsRenderer.State.Snapshot2(
                     this.blend2, this.flag2, Arrays.copyOf(this.floats, this.intValue * 3), Arrays.copyOf(this.ints, this.intValue)
                  )
               );
         }

         this.intValue = 0;
      }

      void drawBuffered(Immediate immediate2, MatrixStack matrices6) {
         this.ensureCapacity();

         for (AccountCosmeticsRenderer.State.Snapshot2 snapshot23 : this.snapshot2s) {
            VertexConsumer consumer = immediate2.getBuffer(snapshot23.solid ? EffectGeometryRenderer.glowLayer() : EffectGeometryRenderer.ordinal(snapshot23.blend));

            for (int i13 = 0; i13 < snapshot23.colors.length; i13++) {
               consumer.vertex(matrices6.peek(), snapshot23.points[i13 * 3], snapshot23.points[i13 * 3 + 1], snapshot23.points[i13 * 3 + 2]).color(snapshot23.colors[i13]);
            }

            immediate2.draw();
         }

         this.snapshot2s.clear();
         BitcoinMeshReader.VerticesColors verticesColors = BitcoinPetMesh.getVerticesColors();
         if (verticesColors != null) {
            for (AccountCosmeticsRenderer.State.CoinTransform coinTransform : this.coinTransforms) {
               BitcoinPetMesh.Kind kind = BitcoinPetMesh.KINDS.get(coinTransform.coin());
               VertexConsumer consumer2 = immediate2.getBuffer(kind.type());
               Matrix4f matrix7 = new Matrix4f(matrices6.peek().getPositionMatrix()).mul(coinTransform.transform());
               float[] fs = verticesColors.vertices();
               int[] is = verticesColors.colors();

               for (int i14 = 0; i14 < is.length; i14++) {
                  consumer2.vertex(matrix7, fs[i14 * 5], fs[i14 * 5 + 1], fs[i14 * 5 + 2])
                     .texture(fs[i14 * 5 + 3], fs[i14 * 5 + 4])
                     .color(is[i14]);
               }

               immediate2.draw();
            }
         }

         this.coinTransforms.clear();
         AccountCosmeticsRenderer.State.Snapshot snapshot7 = this.snapshot;
         this.snapshot = null;
         HornsMeshRenderer.Snapshot snapshot8 = HornsMeshRenderer.mesh();
         if (snapshot7 != null && snapshot8 != null && HornsMeshRenderer.retint(snapshot7.look().horn(), snapshot7.look().fire(), snapshot7.look().core())) {
            HornsMeshRenderer.renderGlow(
               immediate2.getBuffer(HornsMeshRenderer.getRenderLayer()), new Matrix4f(matrices6.peek().getPositionMatrix()).mul(snapshot7.head()), snapshot8, snapshot7.scale()
            );
            immediate2.draw();
            Entry entry = matrices6.peek();
            VertexConsumer consumer3 = immediate2.getBuffer(ChinaHatFireRenderer.getRenderLayer());
            snapshot7.fire()
               .emit(
                  (arg, arg2, arg3, arg4, arg5, arg6, arg7) -> {
                     float f13 = (float)Math.cos(arg6);
                     float f14 = (float)Math.sin(arg6);
                     float f15 = (float)arg4;
                     float f16 = (float)(arg4 * arg5);
                     float f17 = (float)arg;
                     float f9 = (float)arg2;
                     float f10 = (float)arg3;

                     for (int i15 = 0; i15 < 4; i15++) {
                        float f11 = i15 != 0 && i15 != 3 ? 1.0F : -1.0F;
                        float f12 = i15 < 2 ? -1.0F : 1.0F;
                        consumer3.vertex(
                              entry,
                              f17 + f11 * f15 * f13 - f12 * f16 * f14,
                              f9 + f11 * f15 * f14 + f12 * f16 * f13,
                              f10
                           )
                           .texture((f11 + 1.0F) * 0.5F, (f12 + 1.0F) * 0.5F)
                           .color(arg7);
                     }
                  },
                  snapshot7.look().fire(),
                  snapshot7.look().core(),
                  1.0
               );
            immediate2.draw();
         }
      }

      private record CoinTransform(int coin, Matrix4f transform) {
      }

      private record Snapshot(Matrix4f head, double scale, ChinaHat.Look look, ChinaHatFireRenderer fire) {
      }

      private record Snapshot2(ParticleStyle.Blend blend, boolean solid, float[] points, int[] colors) {
      }
   }
}
