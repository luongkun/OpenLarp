package com.larpclient;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class GlyphAtlas {
   private static final RenderLayer RENDER_LAYER = RenderLayer.of(
      "larp_glyphs",
      RenderSetup.builder(
            RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
               .withLocation(Identifier.of("larp-client", "larp/glyphs"))
               .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
               .withDepthWrite(false)
               .withBlend(BlendFunction.LIGHTNING)
               .withCull(false)
               .build()
         )
         .build()
   );
   private static final RenderLayer RENDER_LAYER2 = RenderLayer.of(
      "larp_pearls",
      RenderSetup.builder(
            RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
               .withLocation(Identifier.of("larp-client", "larp/pearls"))
               .withFragmentShader(Identifier.of("larp-client", "larp/pearl"))
               .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
               .withDepthWrite(false)
               .withBlend(BlendFunction.LIGHTNING)
               .withCull(false)
               .build()
         )
         .texture("Sampler0", Identifier.of("larp-client", "shaders/larp/pearl_bloom.png"))
         .build()
   );
   private static final int[] INTS = new int[]{-1, 1, 1, -1};
   private static final int[] INTS2 = new int[]{1, 1, -1, -1};
   private static int intValue = -1;
   private final EffectDrawBuffers effectDrawBuffers;
   private final Matrix4f matrix4f;
   private final Vec3d vec3d;
   private final Vector3f vector3f;
   private final Vector3f vector3f2;

   public GlyphAtlas(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers2, CameraRenderState cameraRenderState) {
      if (intValue != BloomQuality.intValue) {
         WorldLabelLayout.precompile(RENDER_LAYER.getRenderPipeline());
         WorldLabelLayout.precompile(RENDER_LAYER2.getRenderPipeline());
         intValue = BloomQuality.intValue;
      }

      this.effectDrawBuffers = effectDrawBuffers2;
      this.matrix4f = matrices.peek().getPositionMatrix();
      this.vec3d = cameraRenderState.pos;
      this.vector3f = new Vector3f(1.0F, 0.0F, 0.0F).rotate(cameraRenderState.orientation);
      this.vector3f2 = new Vector3f(0.0F, 1.0F, 0.0F).rotate(cameraRenderState.orientation);
   }

   private void vertex(VertexConsumer consumer, double d, double d2, double d3, int i) {
      consumer.vertex(this.matrix4f, (float)(d - this.vec3d.x), (float)(d2 - this.vec3d.y), (float)(d3 - this.vec3d.z)).color(i);
   }

   public void renderLine(Vec3d vec, Vec3d vec2, double d4, int i2, int i3) {
      double d5 = vec2.x + -vec.x;
      double d6 = vec2.y + -vec.y;
      double d7 = vec2.z + -vec.z;
      if (!(d5 * d5 + d6 * d6 + d7 * d7 < 1.0E-10)) {
         double d8 = this.vec3d.x + -vec.x;
         double d9 = this.vec3d.y + -vec.y;
         double d10 = this.vec3d.z + -vec.z;
         double d11 = d6 * d10 - d7 * d9;
         double d12 = d7 * d8 - d5 * d10;
         double d13 = d5 * d9 - d6 * d8;
         if (d11 * d11 + d12 * d12 + d13 * d13 < 1.0E-10) {
            d11 = this.vector3f.x;
            d12 = this.vector3f.y;
            d13 = this.vector3f.z;
         }

         double d14 = Math.sqrt(d11 * d11 + d12 * d12 + d13 * d13);
         if (d14 < 1.0E-5F) {
            d13 = 0.0;
            d12 = 0.0;
            d11 = 0.0;
         } else {
            d11 /= d14;
            d12 /= d14;
            d13 /= d14;
         }

         double d15 = d4 * 0.5;
         d11 *= d15;
         d12 *= d15;
         d13 *= d15;
         VertexConsumer consumer2 = this.effectDrawBuffers.consumerFor(RENDER_LAYER);
         this.vertex(consumer2, vec.x + d11, vec.y + d12, vec.z + d13, i2);
         this.vertex(consumer2, vec2.x + d11, vec2.y + d12, vec2.z + d13, i3);
         this.vertex(consumer2, vec2.x + -d11, vec2.y + -d12, vec2.z + -d13, i3);
         this.vertex(consumer2, vec.x + -d11, vec.y + -d12, vec.z + -d13, i2);
      }
   }

   public void renderPoint(Vec3d vec3, double d16, int i4) {
      VertexConsumer consumer3 = this.effectDrawBuffers.consumerFor(RENDER_LAYER2);
      float f = (float)(d16 * 0.5);

      for (int i5 = 0; i5 < 4; i5++) {
         float f2 = (float)(vec3.x - this.vec3d.x) + (this.vector3f.x * INTS[i5] + this.vector3f2.x * INTS2[i5]) * f;
         float f3 = (float)(vec3.y - this.vec3d.y) + (this.vector3f.y * INTS[i5] + this.vector3f2.y * INTS2[i5]) * f;
         float f4 = (float)(vec3.z - this.vec3d.z) + (this.vector3f.z * INTS[i5] + this.vector3f2.z * INTS2[i5]) * f;
         consumer3.vertex(this.matrix4f, f2, f3, f4).texture(INTS[i5] < 0 ? 0.0F : 1.0F, INTS2[i5] < 0 ? 0.0F : 1.0F).color(i4);
      }
   }
}
