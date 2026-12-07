package com.larpclient;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class EffectGeometryRenderer implements GeometrySink {
   public static final RenderLayer x = RenderLayer.of("larp_effects", RenderSetup.builder(WorldLabelLayout.RENDER_PIPELINE).translucent().build());
   private static final RenderLayer[][] RENDER_LAYERS = new RenderLayer[ParticleStyle.Atlas.values().length][3];
   private static final RenderLayer[][] RENDER_LAYERS2 = new RenderLayer[ParticleStyle.Atlas.values().length][3];
   private static final RenderLayer RENDER_LAYER;
   private static final double[] DOUBLES = new double[60];
   private final double[] doubles = new double[18];
   private static final RenderLayer[] RENDER_LAYERS3 = new RenderLayer[3];
   private static final RenderLayer RENDER_LAYER2 = RenderLayer.of(
      "larp_geometry_solid",
      RenderSetup.builder(
            RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
               .withLocation(Identifier.of("larp-client", "geometry_solid"))
               .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
               .withDepthWrite(true)
               .withoutBlend()
               .withCull(false)
               .build()
         )
         .build()
   );
   private boolean flag;
   private ParticleStyle.Blend blend = ParticleStyle.Blend.ALPHA;
   private boolean flag2;
   private final EffectDrawBuffers effectDrawBuffers;
   private final MatrixStack matrixStack;
   private final Vector3f vector3f;
   private final Vector3f vector3f2;
   private final Matrix4f matrix4f;
   private final Vec3d vec3d;
   private static final double[] DOUBLES2;
   private static final double[] DOUBLES3;

   public void ring(Vec3d vec, double d, float f, float f2, int i, int i2, boolean flag3, float f3) {
      VertexConsumer consumer = this.effectDrawBuffers.consumerFor(JumpRingRenderer.renderLayer(i2, flag3));
      int i3 = Float.floatToRawIntBits(f);
      int i4 = Float.floatToRawIntBits(f2);
      int i5 = Math.clamp((long)Math.round(f3 * 255.0F), 0, 255) << 24 | i & 16777215;

      for (int i6 = 0; i6 < 4; i6++) {
         float f4 = i6 != 0 && i6 != 3 ? 1.25F : -1.25F;
         float f5 = i6 < 2 ? -1.25F : 1.25F;
         consumer.vertex(
               this.matrix4f,
               (float)(vec.x + f4 * d - this.vec3d.x),
               (float)(vec.y + 0.02 - this.vec3d.y),
               (float)(vec.z + f5 * d - this.vec3d.z)
            )
            .color(i5)
            .texture(f4, f5)
            .overlay(i3 & 65535, i3 >>> 16)
            .light(i4 & 65535, i4 >>> 16)
            .normal(0.0F, 1.0F, 0.0F);
      }
   }

   public void setSoft(boolean flag4) {
      this.flag = flag4 && SoftParticlePipeline.isEnabled();
   }

   public void flush() {
      this.effectDrawBuffers.flush();
   }

   @Override
   public void blend(ParticleStyle.Blend blend2) {
      this.blend = blend2;
   }

   @Override
   public void solid(boolean flag5) {
      this.flag2 = flag5;
   }

   public static RenderLayer ordinal(ParticleStyle.Blend blend3) {
      return RENDER_LAYERS3[blend3.ordinal()];
   }

   public static RenderLayer glowLayer() {
      return RENDER_LAYER2;
   }

   public static void initPipelines() {
      for (RenderLayer renderLayer2 : RENDER_LAYERS[ParticleStyle.Atlas.DEFAULT.ordinal()]) {
         WorldLabelLayout.precompile(renderLayer2.getRenderPipeline());
      }

      for (RenderLayer renderLayer3 : RENDER_LAYERS3) {
         WorldLabelLayout.precompile(renderLayer3.getRenderPipeline());
      }

      WorldLabelLayout.precompile(RENDER_LAYER2.getRenderPipeline());
      WorldLabelLayout.precompile(RENDER_LAYER.getRenderPipeline());
   }

   static ImmediateMaterialState softVariant(ImmediateMaterialState immediateMaterialState) {
      for (int i7 = 0; i7 < 3; i7++) {
         if (immediateMaterialState.pipeline() == RENDER_LAYERS2[0][i7].getRenderPipeline()) {
            return new ImmediateMaterialState(
               RENDER_LAYERS[0][i7].getRenderPipeline(), immediateMaterialState.outputTarget(), immediateMaterialState.dynamicTransforms(), immediateMaterialState.scissorState(), immediateMaterialState.textures()
            );
         }
      }

      throw new IllegalArgumentException("Unknown soft particle pipeline");
   }

   public static void initSoftPipelines() {
      for (RenderLayer renderLayer4 : RENDER_LAYERS2[ParticleStyle.Atlas.DEFAULT.ordinal()]) {
         WorldLabelLayout.precompile(renderLayer4.getRenderPipeline());
      }
   }

   public EffectGeometryRenderer(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers2) {
      this(
         matrices,
         effectDrawBuffers2,
         MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos(),
         MinecraftClient.getInstance().gameRenderer.getCamera().getRotation()
      );
   }

   public EffectGeometryRenderer(MatrixStack matrices2, EffectDrawBuffers effectDrawBuffers3, CameraRenderState cameraRenderState) {
      this(matrices2, effectDrawBuffers3, cameraRenderState.pos, cameraRenderState.orientation);
   }

   private EffectGeometryRenderer(MatrixStack matrices3, EffectDrawBuffers effectDrawBuffers4, Vec3d vec2, Quaternionfc quaternionfc) {
      this.effectDrawBuffers = effectDrawBuffers4;
      this.matrixStack = matrices3;
      this.vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(quaternionfc);
      this.vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(quaternionfc);
      this.matrix4f = matrices3.peek().getPositionMatrix();
      this.vec3d = vec2;
   }

   public void renderCape(EntityRenderState entityRenderState, double d2, double d3, double d4, int i8, int i9, boolean flag6) {
      Matrix4f matrix = CosmeticSubmissionHandler.transformFor(entityRenderState, this.matrixStack);
      if (matrix != null) {
         CapeMesh.render(this, matrix, d2, d3, d4, i8, i9, flag6);
      }
   }

   public void renderHat(EntityRenderState entityRenderState2, HatMeshLoader.HatType hatType, double d5, double d6) {
      Matrix4f matrix2 = CosmeticSubmissionHandler.transformFor(entityRenderState2, this.matrixStack);
      if (matrix2 != null) {
         List list = HatMeshLoader.crownSnapshots(hatType);
         int i10 = !list.isEmpty() && BitcoinPetMesh.ensureLoaded("ChinaHat") ? 1 : 0;
         HatMeshLoader.render(this, matrix2, hatType, d5, d6, i10 == 0);
         if (i10 != 0) {
            Matrix4f matrix3 = new Matrix4f();

            for (HatMeshLoader.Snapshot snapshot : (Iterable<HatMeshLoader.Snapshot>) (Iterable<?>) list) {
               BitcoinPetMesh.render(this, BitcoinPetMesh.KINDS.get(snapshot.coin()), HatMeshLoader.placementTransform(matrix2, snapshot, d5, matrix3));
            }
         }
      }
   }

   public Matrix4f hornTransform(EntityRenderState entityRenderState3, double d7) {
      HornsMeshRenderer.Snapshot snapshot2 = HornsMeshRenderer.mesh();
      if (snapshot2 == null) {
         return null;
      } else {
         Matrix4f matrix4 = CosmeticSubmissionHandler.transformFor(entityRenderState3, this.matrixStack);
         if (matrix4 == null) {
            return null;
         } else {
            HornsMeshRenderer.renderGlow(this.effectDrawBuffers.consumerFor(HornsMeshRenderer.getRenderLayer()), matrix4, snapshot2, d7);
            return matrix4;
         }
      }
   }

   public void renderHorns(Matrix4f matrix5, double d8) {
      HornsMeshRenderer.Snapshot snapshot3 = HornsMeshRenderer.mesh();
      if (snapshot3 != null) {
         HornsMeshRenderer.renderBody(this.effectDrawBuffers.consumerFor(HornsMeshRenderer.getRenderLayer()), matrix5, snapshot3, d8);
      }
   }

   public void renderFireParticles(ChinaHatFireRenderer chinaHatFireRenderer, Matrix4f matrix6, double d9, double d10, double d11, int i11, int i12, double d12) {
      HornsMeshRenderer.Snapshot snapshot4 = HornsMeshRenderer.mesh();
      if (snapshot4 != null) {
         Vector3f vec3 = new Matrix4f(this.matrix4f).invert().mul(matrix6).transformPosition(0.0F, -0.5F, snapshot4.centerZ() * (float)d9, new Vector3f());
         chinaHatFireRenderer.tick(d12, this.vec3d.x + vec3.x, this.vec3d.y + vec3.y + 0.24F * d9, this.vec3d.z + vec3.z, 0.0, 1.0, 0.0, d9 * d10, d11);
         this.renderFire(chinaHatFireRenderer, i11, i12, 1.0);
         DebugProfiler.setCounter("China Hat fire particles", chinaHatFireRenderer.getParticleCount());
      }
   }

   public void renderFire(ChinaHatFireRenderer chinaHatFireRenderer2, int i13, int i14, double d13) {
      RenderLayer renderLayer5 = ChinaHatFireRenderer.getRenderLayer();
      chinaHatFireRenderer2.emit(
         (arg5, arg6, arg7, arg, arg2, arg3, arg4) -> this.texturedQuadFull(renderLayer5, arg5, arg6, arg7, arg, arg2, arg3, arg4), i13, i14, d13
      );
   }

   private void texturedQuadFull(RenderLayer renderLayer6, double d14, double d15, double d16, double d17, double d18, double d19, int i15) {
      VertexConsumer consumer2 = this.effectDrawBuffers.consumerFor(renderLayer6);
      double d20 = Math.cos(d19);
      double d21 = Math.sin(d19);

      for (int i16 = 0; i16 < 4; i16++) {
         double d22 = i16 != 0 && i16 != 3 ? 1.0 : -1.0;
         double d23 = i16 < 2 ? -1.0 : 1.0;
         double d24 = (d22 * d20 - d23 * d18 * d21) * d17;
         double d25 = (d22 * d21 + d23 * d18 * d20) * d17;
         consumer2.vertex(
               this.matrix4f,
               (float)(d14 - this.vec3d.x + this.vector3f.x * d24 + this.vector3f2.x * d25),
               (float)(d15 - this.vec3d.y + this.vector3f.y * d24 + this.vector3f2.y * d25),
               (float)(d16 - this.vec3d.z + this.vector3f.z * d24 + this.vector3f2.z * d25)
            )
            .texture((float)((d22 + 1.0) * 0.5), (float)((d23 + 1.0) * 0.5))
            .color(i15);
      }
   }

   public void drawMeshDefault(RenderLayer renderLayer7, Matrix4f matrix7, float[] fs, int[] is) {
      drawMesh(this.effectDrawBuffers, renderLayer7, matrix7, fs, is);
   }

   public void renderEntity(EntityRenderState entityRenderState4, CosmeticSubmissionHandler.Material material, int i17, double d26) {
      CosmeticSubmissionHandler.render(entityRenderState4, this.matrixStack, this.effectDrawBuffers, material, i17, d26, false);
   }

   @Override
   public void modelVertex(Matrix4f matrix8, float f6, float f7, float f8, int i18) {
      this.effectDrawBuffers.consumerFor(this.flag2 ? RENDER_LAYER2 : RENDER_LAYERS3[this.blend.ordinal()]).vertex(matrix8, f6, f7, f8).color(i18);
   }

   public void drawMeshAt(RenderLayer renderLayer8, Vec3d vec4, Quaternionfc quaternionfc2, float f9, float[] fs2, int[] is2) {
      Matrix4f matrix9 = new Matrix4f(this.matrix4f)
         .translate((float)(vec4.x - this.vec3d.x), (float)(vec4.y - this.vec3d.y), (float)(vec4.z - this.vec3d.z))
         .rotate(quaternionfc2)
         .scale(f9);
      drawMesh(this.effectDrawBuffers, renderLayer8, matrix9, fs2, is2);
   }

   public static void drawMesh(EffectDrawBuffers effectDrawBuffers5, RenderLayer renderLayer9, Matrix4f matrix10, float[] fs3, int[] is3) {
      VertexConsumer consumer3 = effectDrawBuffers5.consumerFor(renderLayer9);

      for (int i19 = 0; i19 < is3.length; i19++) {
         int i20 = i19 * 5;
         consumer3.vertex(matrix10, fs3[i20], fs3[i20 + 1], fs3[i20 + 2]).texture(fs3[i20 + 3], fs3[i20 + 4]).color(is3[i19]);
      }
   }

   @Override
   public void vertex(double d27, double d28, double d29, int i21) {
      this.effectDrawBuffers
         .consumerFor(RENDER_LAYERS3[this.blend.ordinal()])
         .vertex(this.matrix4f, (float)(d27 - this.vec3d.x), (float)(d28 - this.vec3d.y), (float)(d29 - this.vec3d.z))
         .color(this.blend == ParticleStyle.Blend.PREMULTIPLIED_ALPHA ? lightFactor(i21) : i21);
   }

   private void vertex(VertexConsumer consumer4, double d30, double d31, double d32, int i22) {
      consumer4.vertex(this.matrix4f, (float)(d30 - this.vec3d.x), (float)(d31 - this.vec3d.y), (float)(d32 - this.vec3d.z)).color(i22);
   }

   @Override
   public void ribbon(Vec3d vec5, Vec3d vec6, double d33, int i23, int i24) {
      this.triangle(vec5.x, vec5.y, vec5.z, vec6.x, vec6.y, vec6.z, d33, d33, i23, i24);
   }

   public void triangle(double d34, double d35, double d36, double d37, double d38, double d39, double d40, double d41, int i25, int i26) {
      double d42 = d37 - d34;
      double d43 = d38 - d35;
      double d44 = d39 - d36;
      if (!(d42 * d42 + d43 * d43 + d44 * d44 < 1.0E-10)) {
         double d45 = this.vec3d.x - d34;
         double d46 = this.vec3d.y - d35;
         double d47 = this.vec3d.z - d36;
         double d48 = d43 * d47 - d44 * d46;
         double d49 = d44 * d45 - d42 * d47;
         double d50 = d42 * d46 - d43 * d45;
         double d51 = Math.sqrt(d48 * d48 + d49 * d49 + d50 * d50);
         if (d51 < 1.0E-8) {
            d48 = this.vector3f.x;
            d49 = this.vector3f.y;
            d50 = this.vector3f.z;
            d51 = 1.0;
         }

         d48 /= d51 * 2.0;
         d49 /= d51 * 2.0;
         d50 /= d51 * 2.0;
         this.vertex(d34 + d48 * d40, d35 + d49 * d40, d36 + d50 * d40, i25);
         this.vertex(d37 + d48 * d41, d38 + d49 * d41, d39 + d50 * d41, i26);
         this.vertex(d37 - d48 * d41, d38 - d49 * d41, d39 - d50 * d41, i26);
         this.vertex(d34 - d48 * d40, d35 - d49 * d40, d36 - d50 * d40, i25);
      }
   }

   public void triangleGradient(double d52, double d53, double d54, double d55, double d56, double d57, double d58, double d59, int i27, int i28) {
      this.triangle(d52, d53, d54, d55, d56, d57, d58 * 2.5, d59 * 2.5, ColorMath.fade(i27, 0.07), ColorMath.fade(i28, 0.07));
      this.triangle(d52, d53, d54, d55, d56, d57, d58 * 1.25, d59 * 1.25, ColorMath.fade(i27, 0.3), ColorMath.fade(i28, 0.3));
      this.triangle(
         d52,
         d53,
         d54,
         d55,
         d56,
         d57,
         d58 * 0.23,
         d59 * 0.23,
         ColorMath.lerpColor(i27, i27 & 0xFF000000 | 16777215, 0.48),
         ColorMath.lerpColor(i28, i28 & 0xFF000000 | 16777215, 0.48)
      );
   }

   public void particleColored(RibbonCapacity.State2 state2, boolean flag7) {
      for (int i29 = 0; i29 < (flag7 ? 3 : 1); i29++) {
         double d60 = !flag7 ? 1.0 : (i29 == 0 ? 2.5 : (i29 == 1 ? 1.25 : 0.23));

         for (int i30 = 1; i30 < state2.intValue; i30++) {
            Vec3d vec7 = state2.vec3ds[i30 - 1];
            Vec3d vec8 = state2.vec3ds[i30];
            if (!(vec7.squaredDistanceTo(this.vec3d) > state2.doubleValue) && !(vec7.squaredDistanceTo(vec8) < 1.0E-10)) {
               Vec3d vec9 = state2.vec3ds2[i30 - 1];
               Vec3d vec10 = state2.vec3ds2[i30];
               double d61 = vec9.x * d60;
               double d62 = vec9.y * d60;
               double d63 = vec9.z * d60;
               double d64 = vec10.x * d60;
               double d65 = vec10.y * d60;
               double d66 = vec10.z * d60;
               int i31 = shadeColor(state2.ints[i30 - 1], i29, flag7);
               int i32 = shadeColor(state2.ints[i30], i29, flag7);
               this.vertex(vec7.x + d61, vec7.y + d62, vec7.z + d63, i31);
               this.vertex(vec8.x + d64, vec8.y + d65, vec8.z + d66, i32);
               this.vertex(vec8.x - d64, vec8.y - d65, vec8.z - d66, i32);
               this.vertex(vec7.x - d61, vec7.y - d62, vec7.z - d63, i31);
            }
         }
      }
   }

   public void particle(RibbonCapacity.State2 state22, double d67) {
      d67 = Math.clamp(d67, 0.0, 0.95);

      for (int i33 = 1; i33 < state22.intValue; i33++) {
         Vec3d vec11 = state22.vec3ds[i33 - 1];
         Vec3d vec12 = state22.vec3ds[i33];
         if (!(vec11.squaredDistanceTo(this.vec3d) > state22.doubleValue) && !(vec11.squaredDistanceTo(vec12) < 1.0E-10)) {
            Vec3d vec13 = state22.vec3ds2[i33 - 1];
            Vec3d vec14 = state22.vec3ds2[i33];
            int i34 = state22.ints[i33 - 1];
            int i35 = state22.ints[i33];
            if (i34 >>> 24 != 0 || i35 >>> 24 != 0) {
               int i36 = i34 & 16777215;
               int i37 = i35 & 16777215;
               if (d67 > 0.0) {
                  this.vertex(vec11.x + vec13.x * d67, vec11.y + vec13.y * d67, vec11.z + vec13.z * d67, i34);
                  this.vertex(vec12.x + vec14.x * d67, vec12.y + vec14.y * d67, vec12.z + vec14.z * d67, i35);
                  this.vertex(vec12.x - vec14.x * d67, vec12.y - vec14.y * d67, vec12.z - vec14.z * d67, i35);
                  this.vertex(vec11.x - vec13.x * d67, vec11.y - vec13.y * d67, vec11.z - vec13.z * d67, i34);
               }

               for (int i38 = -1; i38 <= 1; i38 += 2) {
                  double d68 = d67 * i38;
                  this.vertex(vec11.x + vec13.x * d68, vec11.y + vec13.y * d68, vec11.z + vec13.z * d68, i34);
                  this.vertex(vec12.x + vec14.x * d68, vec12.y + vec14.y * d68, vec12.z + vec14.z * d68, i35);
                  this.vertex(vec12.x + vec14.x * i38, vec12.y + vec14.y * i38, vec12.z + vec14.z * i38, i37);
                  this.vertex(vec11.x + vec13.x * i38, vec11.y + vec13.y * i38, vec11.z + vec13.z * i38, i36);
               }
            }
         }
      }
   }

   private static int shadeColor(int i39, int i40, boolean flag8) {
      if (!flag8) {
         return i39;
      } else {
         return i40 < 2 ? ColorMath.fade(i39, i40 == 0 ? 0.07 : 0.3) : ColorMath.lerpColor(i39, i39 & 0xFF000000 | 16777215, 0.48);
      }
   }

   public void renderChinaHat(EntityRenderState entityRenderState5, Vec3d vec15, double d69, double d70, double d71, int i41, int i42, boolean flag9) {
      Matrix4f matrix11 = CosmeticSubmissionHandler.transformFor(entityRenderState5, this.matrixStack);
      if (matrix11 != null) {
         ChinaHatMesh.render(this, matrix11, d69, d70, d71, i41, i42, flag9);
      } else {
         this.orb(vec15, d69, d70, i41, i42, flag9);
      }
   }

   public void orb(Vec3d vec16, double d72, double d73, int i43, int i44, boolean flag10) {
      for (int i45 = 0; i45 < 64; i45++) {
         this.vertex(vec16.x, vec16.y + d73, vec16.z, i43);
         this.vertex(vec16.x + DOUBLES2[i45 + 1] * d72, vec16.y, vec16.z + DOUBLES3[i45 + 1] * d72, i44);
         this.vertex(vec16.x + DOUBLES2[i45] * d72, vec16.y, vec16.z + DOUBLES3[i45] * d72, i44);
         this.vertex(vec16.x, vec16.y + d73, vec16.z, i43);
      }

      if (flag10) {
         this.spriteAt(vec16, d72, 0.009, ColorMath.lerpColor(i44, i44 & 0xFF000000 | 16777215, 0.4));
      }
   }

   public void spriteAt(Vec3d vec17, double d74, double d75, int i46) {
      this.spriteDefault(vec17.x, vec17.y, vec17.z, d74, d75, i46);
   }

   public void spriteDefault(double d76, double d77, double d78, double d79, double d80, int i47) {
      this.sprite(d76, d77, d78, d79, d80, i47, 0.0, 1.0, 0.0);
   }

   public void sprite(double d81, double d82, double d83, double d84, double d85, int i48, double d86, double d87, double d88) {
      double d89 = Math.sqrt(d86 * d86 + d87 * d87 + d88 * d88);
      if (d89 < 1.0E-8) {
         d86 = 0.0;
         d87 = 1.0;
         d88 = 0.0;
      } else {
         d86 /= d89;
         d87 /= d89;
         d88 /= d89;
      }

      double d90 = Math.abs(d87) > 0.95 ? 1.0 : -d88;
      double d91 = 0.0;
      double d92 = Math.abs(d87) > 0.95 ? 0.0 : d86;
      double d93 = d90 * d86 + d91 * d87 + d92 * d88;
      d90 -= d86 * d93;
      d91 -= d87 * d93;
      d92 -= d88 * d93;
      double d94 = Math.sqrt(d90 * d90 + d91 * d91 + d92 * d92);
      d90 /= d94;
      d91 /= d94;
      d92 /= d94;
      double d95 = d91 * d88 - d92 * d87;
      double d96 = d92 * d86 - d90 * d88;
      double d97 = d90 * d87 - d91 * d86;
      VertexConsumer consumer5 = this.effectDrawBuffers.consumerFor(RENDER_LAYERS3[this.blend.ordinal()]);
      int i49 = this.blend == ParticleStyle.Blend.PREMULTIPLIED_ALPHA ? 1 : 0;

      for (int i50 = 0; i50 < 4; i50++) {
         double d98 = Math.max(0.0, d84 + (i50 / 2.0 - 1.0) * d85);
         double d99 = Math.max(0.0, d84 + ((i50 + 1) / 2.0 - 1.0) * d85);
         double d100 = i50 == 0 ? 0.0 : (i50 == 2 ? 1.0 : 0.22);
         double d101 = i50 == 3 ? 0.0 : (i50 == 1 ? 1.0 : 0.22);
         int i51 = ColorMath.fade(i48, d100);
         int i52 = ColorMath.fade(i48, d101);
         if (i49 != 0) {
            i51 = lightFactor(i51);
            i52 = lightFactor(i52);
         }

         for (int i53 = 0; i53 < 64; i53++) {
            double d102 = d90 * DOUBLES2[i53] + d95 * DOUBLES3[i53];
            double d103 = d91 * DOUBLES2[i53] + d96 * DOUBLES3[i53];
            double d104 = d92 * DOUBLES2[i53] + d97 * DOUBLES3[i53];
            double d105 = d90 * DOUBLES2[i53 + 1] + d95 * DOUBLES3[i53 + 1];
            double d106 = d91 * DOUBLES2[i53 + 1] + d96 * DOUBLES3[i53 + 1];
            double d107 = d92 * DOUBLES2[i53 + 1] + d97 * DOUBLES3[i53 + 1];
            this.vertex(consumer5, d81 + d102 * d98, d82 + d103 * d98, d83 + d104 * d98, i51);
            this.vertex(consumer5, d81 + d105 * d98, d82 + d106 * d98, d83 + d107 * d98, i51);
            this.vertex(consumer5, d81 + d105 * d99, d82 + d106 * d99, d83 + d107 * d99, i52);
            this.vertex(consumer5, d81 + d102 * d99, d82 + d103 * d99, d83 + d104 * d99, i52);
         }
      }
   }

   public void gem(double d108, double d109, double d110, double d111, double d112, double d113, double d114, int i54) {
      GemMesh.transform(this.doubles, d111, d112, d113, d114);

      for (int i55 = 0; i55 < GemMesh.faceCount(); i55++) {
         int i56 = GemMesh.colorAt(this.doubles, i55, i54);

         for (int i57 = 0; i57 < 4; i57++) {
            int i58 = GemMesh.vertexIndex(i55, i57) * 3;
            this.vertex(d108 + this.doubles[i58], d109 + this.doubles[i58 + 1], d110 + this.doubles[i58 + 2], i56);
         }
      }
   }

   public void line(double d115, double d116, double d117, double d118, double d119, int i59, int i60, boolean flag11) {
      int i61 = flag11 ? i60 * 2 : i60;

      for (int i62 = 0; i62 < i61; i62++) {
         double d120 = d119 + i62 * Math.PI * 2.0 / i61;
         double d121 = d119 + (i62 + 1) * Math.PI * 2.0 / i61;
         double d122 = d118 * (flag11 && i62 % 2 == 1 ? 0.4 : 1.0);
         double d123 = d118 * (flag11 && (i62 + 1) % 2 == 1 ? 0.4 : 1.0);
         this.vertex(d115, d116, d117, i59);
         this.vertex(
            d115 + this.vector3f.x * Math.cos(d120) * d122 + this.vector3f2.x * Math.sin(d120) * d122,
            d116 + this.vector3f.y * Math.cos(d120) * d122 + this.vector3f2.y * Math.sin(d120) * d122,
            d117 + this.vector3f.z * Math.cos(d120) * d122 + this.vector3f2.z * Math.sin(d120) * d122,
            i59
         );
         this.vertex(
            d115 + this.vector3f.x * Math.cos(d121) * d123 + this.vector3f2.x * Math.sin(d121) * d123,
            d116 + this.vector3f.y * Math.cos(d121) * d123 + this.vector3f2.y * Math.sin(d121) * d123,
            d117 + this.vector3f.z * Math.cos(d121) * d123 + this.vector3f2.z * Math.sin(d121) * d123,
            i59
         );
         this.vertex(d115, d116, d117, i59);
      }
   }

   private static int lightFactor(int i63) {
      double d124 = (i63 >>> 24) / 255.0;
      return i63 & 0xFF000000 | (int)((i63 >> 16 & 0xFF) * d124) << 16 | (int)((i63 >> 8 & 0xFF) * d124) << 8 | (int)((i63 & 0xFF) * d124);
   }

   public void texturedQuad(RenderLayer renderLayer10, double d125, double d126, double d127, double d128, double d129, int i64) {
      VertexConsumer consumer6 = this.effectDrawBuffers.consumerFor(renderLayer10);
      double d130 = Math.cos(d129);
      double d131 = Math.sin(d129);

      for (int i65 = 0; i65 < 4; i65++) {
         double d132 = i65 != 0 && i65 != 3 ? 1.0 : -1.0;
         double d133 = i65 < 2 ? -1.0 : 1.0;
         double d134 = (d132 * d130 - d133 * d131) * d128;
         double d135 = (d132 * d131 + d133 * d130) * d128;
         consumer6.vertex(
               this.matrix4f,
               (float)(d125 - this.vec3d.x + this.vector3f.x * d134 + this.vector3f2.x * d135),
               (float)(d126 - this.vec3d.y + this.vector3f.y * d134 + this.vector3f2.y * d135),
               (float)(d127 - this.vec3d.z + this.vector3f.z * d134 + this.vector3f2.z * d135)
            )
            .texture((float)((d132 + 1.0) * 0.5), (float)((d133 + 1.0) * 0.5))
            .color(i64);
      }
   }

   public void quad(double d136, double d137, double d138, double d139, double d140, int i66) {
      this.spriteShaped(d136, d137, d138, d139, d140, i66, ParticleEmitterEngine.Shape.Star, 0.0, 0.0, 0.0);
   }

   public void spriteShaped(
      double d141, double d142, double d143, double d144, double d145, int i67, ParticleEmitterEngine.Shape shape, double d146, double d147, double d148
   ) {
      this.spriteAtlas(d141, d142, d143, d144, d145, i67, shape, d146, d147, d148, ParticleStyle.Atlas.DEFAULT);
   }

   public void spriteAtlas(
      double d149,
      double d150,
      double d151,
      double d152,
      double d153,
      int i68,
      ParticleEmitterEngine.Shape shape2,
      double d154,
      double d155,
      double d156,
      ParticleStyle.Atlas atlas
   ) {
      byte b = switch (shape2) {
         case Glow -> 0;
         case Circle -> 1;
         case Spark -> 2;
         case Star, Textured -> 3;
         case Diamond -> 4;
         case Shard, Triangle -> 5;
         case Petal -> 6;
         case Smoke -> 7;
         default -> 8;
      };
      double d157 = 1.0;
      if (shape2 == ParticleEmitterEngine.Shape.Streak || shape2 == ParticleEmitterEngine.Shape.Spark) {
         d153 = Math.atan2(
            d154 * this.vector3f2.x + d155 * this.vector3f2.y + d156 * this.vector3f2.z,
            d154 * this.vector3f.x + d155 * this.vector3f.y + d156 * this.vector3f.z
         );
         d157 = shape2 == ParticleEmitterEngine.Shape.Streak ? 3.0 : 1.6;
      }

      VertexConsumer consumer7 = this.effectDrawBuffers.consumerFor((this.flag ? RENDER_LAYERS2 : RENDER_LAYERS)[atlas.ordinal()][this.blend.ordinal()]);
      double d158 = Math.cos(d153);
      double d159 = Math.sin(d153);

      for (int i69 = 0; i69 < 4; i69++) {
         double d160 = i69 != 0 && i69 != 3 ? 1.0 : -1.0;
         double d161 = i69 < 2 ? -1.0 : 1.0;
         double d162 = (d160 * d157 * d158 - d161 * d159) * d152;
         double d163 = (d160 * d157 * d159 + d161 * d158) * d152;
         consumer7.vertex(
               this.matrix4f,
               (float)(d149 - this.vec3d.x + this.vector3f.x * d162 + this.vector3f2.x * d163),
               (float)(d150 - this.vec3d.y + this.vector3f.y * d162 + this.vector3f2.y * d163),
               (float)(d151 - this.vec3d.z + this.vector3f.z * d162 + this.vector3f2.z * d163)
            )
            .texture((float)((b + (d160 + 1.0) * 0.5) / 9.0), (float)((d161 + 1.0) * 0.5))
            .color(i68);
      }
   }

   public void banknote(double d164, double d165, double d166, double d167, double d168, double d169, double d170, double d171, int i70) {
      BanknoteMesh.transform(DOUBLES, d167, d168, d169, d170, d171);
      VertexConsumer consumer8 = this.effectDrawBuffers.consumerFor(RENDER_LAYER);

      for (int i71 = 0; i71 < 18; i71++) {
         int i72 = BanknoteMesh.colorAt(DOUBLES, i71, i70);

         for (int i73 = 0; i73 < 4; i73++) {
            int i74 = BanknoteMesh.shapeIndex(i71, i73) * 3;
            consumer8.vertex(
                  this.matrix4f,
                  (float)(d164 - this.vec3d.x + DOUBLES[i74]),
                  (float)(d165 - this.vec3d.y + DOUBLES[i74 + 1]),
                  (float)(d166 - this.vec3d.z + DOUBLES[i74 + 2])
               )
               .texture((float)BanknoteMesh.textureU(i71, i73), (float)BanknoteMesh.textureV(i71, i73))
               .color(i72);
         }
      }
   }

   public void ringAt(Vec3d vec18, double d172, double d173, double d174, double d175, int i75, int i76, double d176) {
      int i77 = Math.clamp((long)((int)Math.ceil(Math.abs(d175 - d174) * 12.0)), 4, 96);

      for (int i78 = 0; i78 < i77; i78++) {
         double d177 = (double)i78 / i77;
         double d178 = (double)(i78 + 1) / i77;
         double d179 = d174 + (d175 - d174) * d177;
         double d180 = d174 + (d175 - d174) * d178;
         int i79 = ColorMath.lerpColor(i75, i76, d177);
         int i80 = ColorMath.lerpColor(i75, i76, d178);
         double d181 = vec18.y + Math.sin(d179 * 2.0) * d176;
         double d182 = vec18.y + Math.sin(d180 * 2.0) * d176;
         this.vertex(vec18.x + Math.cos(d179) * d172, d181, vec18.z + Math.sin(d179) * d172, i79);
         this.vertex(vec18.x + Math.cos(d180) * d172, d182, vec18.z + Math.sin(d180) * d172, i80);
         this.vertex(vec18.x + Math.cos(d180) * (d172 + d173), d182, vec18.z + Math.sin(d180) * (d172 + d173), ColorMath.fade(i80, 0.15));
         this.vertex(vec18.x + Math.cos(d179) * (d172 + d173), d181, vec18.z + Math.sin(d179) * (d172 + d173), ColorMath.fade(i79, 0.15));
      }
   }

   public void point(Vec3d vec19, double d183, double d184, int i81) {
      for (int i82 = 0; i82 < 40; i82++) {
         double d185 = i82 * Math.PI / 20.0;
         double d186 = (i82 + 1) * Math.PI / 20.0;
         this.vertex(vec19.x + Math.cos(d185) * d183, vec19.y, vec19.z + Math.sin(d185) * d183, i81);
         this.vertex(vec19.x + Math.cos(d186) * d183, vec19.y, vec19.z + Math.sin(d186) * d183, i81);
         this.vertex(vec19.x + Math.cos(d186) * (d183 + d184), vec19.y, vec19.z + Math.sin(d186) * (d183 + d184), i81);
         this.vertex(vec19.x + Math.cos(d185) * (d183 + d184), vec19.y, vec19.z + Math.sin(d185) * (d183 + d184), i81);
      }
   }

   static {
      RenderPipeline renderPipeline = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
         .withLocation(Identifier.of("larp-client", "cash"))
         .withFragmentShader(Identifier.of("larp-client", "particle/sprite"))
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.TRANSLUCENT)
         .withCull(true)
         .build();
      RENDER_LAYER = RenderLayer.of(
         "larp_cash", RenderSetup.builder(renderPipeline).texture("Sampler0", Identifier.of("larp-client", "textures/particles/cash.png")).translucent().build()
      );

      for (ParticleStyle.Blend blend4 : ParticleStyle.Blend.values()) {
         BlendFunction blendFunction = switch (blend4) {
            case ALPHA -> BlendFunction.TRANSLUCENT;
            case ADDITIVE -> BlendFunction.LIGHTNING;
            case PREMULTIPLIED_ALPHA -> BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA;
         };
         Builder builder2 = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
            .withLocation(Identifier.of("larp-client", "sprites_" + blend4.name().toLowerCase(Locale.ROOT)))
            .withFragmentShader(Identifier.of("larp-client", "particle/sprite"))
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(blendFunction)
            .withCull(false);
         if (blend4 == ParticleStyle.Blend.PREMULTIPLIED_ALPHA) {
            builder2.withShaderDefine("PREMULTIPLIED");
         }

         RenderPipeline renderPipeline2 = builder2.build();
         SoftParticlePipeline.configure(builder2);
         RenderPipeline renderPipeline3 = builder2.withLocation(Identifier.of("larp-client", "soft_sprites_" + blend4.name().toLowerCase(Locale.ROOT))).build();

         for (ParticleStyle.Atlas atlas2 : ParticleStyle.Atlas.values()) {
            RENDER_LAYERS[atlas2.ordinal()][blend4.ordinal()] = RenderLayer.of(
               "larp_sprites_" + atlas2 + "_" + blend4,
               RenderSetup.builder(renderPipeline2).texture("Sampler0", Identifier.of("larp-client", "textures/particles/" + atlas2.text)).translucent().build()
            );
         }

         for (ParticleStyle.Atlas atlas3 : ParticleStyle.Atlas.values()) {
            RENDER_LAYERS2[atlas3.ordinal()][blend4.ordinal()] = RenderLayer.of(
               "larp_soft_sprites_" + atlas3 + "_" + blend4,
               RenderSetup.builder(renderPipeline3).texture("Sampler0", Identifier.of("larp-client", "textures/particles/" + atlas3.text)).translucent().build()
            );
         }

         RENDER_LAYERS3[blend4.ordinal()] = RenderLayer.of(
            "larp_geometry_" + blend4,
            RenderSetup.builder(
                  RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
                     .withLocation(Identifier.of("larp-client", "geometry_" + blend4.name().toLowerCase(Locale.ROOT)))
                     .withBlend(blendFunction)
                     .withCull(false)
                     .build()
               )
               .translucent()
               .build()
         );
      }

      DOUBLES2 = new double[65];
      DOUBLES3 = new double[65];

      for (int i83 = 0; i83 <= 64; i83++) {
         DOUBLES2[i83] = Math.cos(i83 * Math.PI / 32.0);
         DOUBLES3[i83] = Math.sin(i83 * Math.PI / 32.0);
      }
   }
}
