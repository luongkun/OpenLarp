package com.larpclient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;

public final class SahurPetRenderer {
   public static final String y = "Tung Tung Tung Sahur";
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "models/pets/sahur/mesh.bin");
   private static final RenderLayer RENDER_LAYER = layer(false);
   private static final RenderLayer RENDER_LAYER2 = layer(true);
   private static SahurMeshReader.Mesh mesh;
   private static long longValue = -1L;
   private static long longValue2 = -1L;

   private static RenderLayer layer(boolean flag) {
      Builder builder2 = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
         .withLocation(Identifier.of("larp-client", flag ? "sahur_strike" : "sahur_pet"))
         .withFragmentShader(Identifier.of("larp-client", "particle/sprite"))
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(true)
         .withoutBlend()
         .withCull(true);
      if (flag) {
         builder2.withShaderDefine("DITHER_FADE");
      }

      return RenderLayer.of(
         flag ? "larp_sahur_strike" : "larp_sahur_pet",
         RenderSetup.builder(builder2.build()).texture("Sampler0", Identifier.of("larp-client", "models/pets/sahur/albedo.png")).build()
      );
   }

   public static boolean isLoaded() {
      return mesh != null && longValue == BloomQuality.intValue;
   }

   public static SahurMeshReader.Mesh getMesh() {
      if (!isLoaded()) {
         throw new IllegalStateException("Sahur asset is not prepared");
      } else {
         return mesh;
      }
   }

   public static void load() {
      if (mesh == null || longValue != BloomQuality.intValue) {
         mesh = null;

         try (InputStream inputStream = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(IDENTIFIER).getInputStream()) {
            SahurMeshReader.Mesh mesh2 = SahurMeshReader.read(inputStream);
            WorldLabelLayout.precompile(RENDER_LAYER.getRenderPipeline());
            mesh = mesh2;
            longValue = BloomQuality.intValue;
            ClientLog.debug("Sahur", "Static mesh ready: {} triangles, resource generation {}", mesh.triangles(), longValue);
         } catch (IOException e) {
            throw new IllegalStateException("Sahur asset load failed; reload resources to retry", e);
         }
      }
   }

   public static void init() {
      load();
      if (longValue2 != BloomQuality.intValue) {
         WorldLabelLayout.precompile(RENDER_LAYER2.getRenderPipeline());
         longValue2 = BloomQuality.intValue;
      }
   }

   public static void render(EffectGeometryRenderer effectGeometryRenderer, Vec3d vec, Quaternionfc quaternionfc, float f) {
      if (isLoaded()) {
         effectGeometryRenderer.drawMeshAt(RENDER_LAYER, vec, quaternionfc, f, mesh.vertices(), mesh.colors());
         DebugProfiler.addTime("Sahur triangles", mesh.triangles());
      }
   }

   public static void renderMesh(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers, Matrix4f matrix) {
      if (isLoaded()) {
         Matrix4f matrix2 = new Matrix4f(matrices.peek().getPositionMatrix()).mul(matrix);
         EffectGeometryRenderer.drawMesh(effectDrawBuffers, RENDER_LAYER, matrix2, mesh.vertices(), mesh.colors());
         DebugProfiler.addTime("Sahur triangles", mesh.triangles());
      }
   }

   public static void renderWith(MatrixStack matrices2, EffectDrawBuffers effectDrawBuffers2, Matrix4f matrix3, float[] fs, int[] is2) {
      if (isLoaded()) {
         Matrix4f matrix4 = new Matrix4f(matrices2.peek().getPositionMatrix()).mul(matrix3);
         EffectGeometryRenderer.drawMesh(effectDrawBuffers2, RENDER_LAYER, matrix4, fs, is2);
         DebugProfiler.addTime("Sahur triangles", is2.length / 3);
      }
   }

   public static void renderColored(MatrixStack matrices3, EffectDrawBuffers effectDrawBuffers3, Matrix4f matrix5, float[] fs2, int[] is3, double d) {
      if (isLoaded() && !(d <= 0.001)) {
         Matrix4f matrix6 = new Matrix4f(matrices3.peek().getPositionMatrix()).mul(matrix5);
         VertexConsumer consumer = effectDrawBuffers3.consumerFor(RENDER_LAYER2);

         for (int i = 0; i < is3.length; i++) {
            int i2 = i * 5;
            consumer.vertex(matrix6, fs2[i2], fs2[i2 + 1], fs2[i2 + 2]).texture(fs2[i2 + 3], fs2[i2 + 4]).color(ColorMath.fade(is3[i], d));
         }

         DebugProfiler.addTime("Sahur triangles", is3.length / 3);
      }
   }

   private SahurPetRenderer() {
   }
}
