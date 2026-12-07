package com.larpclient;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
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
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class PumpkinRenderer {
   private static final String TEXT = "models/halloween/pumpkin/";
   private static final RenderLayer RENDER_LAYER = layer(false);
   private static final RenderLayer x = layer(true);
   private static PumpkinMeshReader.ChunksTriangles chunksTriangles;
   private static long longValue = -1L;

   private static Identifier id(String text) {
      return Identifier.of("larp-client", text);
   }

   private static RenderLayer layer(boolean flag) {
      RenderPipeline renderPipeline = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
         .withLocation(id(flag ? "pumpkin_emission" : "pumpkin"))
         .withFragmentShader(id("particle/sprite"))
         .withShaderDefine("DITHER_FADE")
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(!flag)
         .withBlend(flag ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT)
         .withCull(true)
         .build();
      return RenderLayer.of(
         flag ? "larp_pumpkin_emission" : "larp_pumpkin",
         RenderSetup.builder(renderPipeline).texture("Sampler0", id("models/halloween/pumpkin/" + (flag ? "emission.png" : "albedo.png"))).build()
      );
   }

   public static void load() {
      if (chunksTriangles == null || longValue != BloomQuality.intValue) {
         chunksTriangles = null;

         try (InputStream inputStream = MinecraftClient.getInstance()
               .getResourceManager()
               .getResourceOrThrow(id("models/halloween/pumpkin/mesh.bin"))
               .getInputStream()) {
            ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
            resourceManager.getResourceOrThrow(id("models/halloween/pumpkin/albedo.png"));
            resourceManager.getResourceOrThrow(id("models/halloween/pumpkin/emission.png"));
            PumpkinMeshReader.ChunksTriangles chunksTriangles2 = PumpkinMeshReader.read(inputStream);
            WorldLabelLayout.precompile(RENDER_LAYER.getRenderPipeline());
            WorldLabelLayout.precompile(x.getRenderPipeline());
            chunksTriangles = chunksTriangles2;
            longValue = BloomQuality.intValue;
            ClientLog.debug(
               "Halloween",
               "Intact pumpkin ready: {} original triangles, {} static mesh groups, generation={}",
               chunksTriangles2.triangles(),
               chunksTriangles2.chunks().size(),
               longValue
            );
         } catch (IOException e) {
            throw new IllegalStateException("Halloween pumpkin asset failed; existing cosmetic quarantine retries after resource reload", e);
         }
      }
   }

   public static void render(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers, HalloweenShockwaveGeometry.Soul soul, Vec3d vec, boolean flag2) {
      if (chunksTriangles != null && longValue == BloomQuality.intValue && soul.pumpkin() != null) {
         if (!flag2) {
            renderMesh(matrices, effectDrawBuffers, soul, vec, false);
         }

         renderMesh(matrices, effectDrawBuffers, soul, vec, true);
      }
   }

   private static void renderMesh(MatrixStack matrices2, EffectDrawBuffers effectDrawBuffers2, HalloweenShockwaveGeometry.Soul soul2, Vec3d vec2, boolean flag3) {
      VertexConsumer consumer = effectDrawBuffers2.consumerFor(flag3 ? x : RENDER_LAYER);
      Matrix4f matrix = new Matrix4f(matrices2.peek().getPositionMatrix()).mul(HalloweenShockwaveGeometry.soulTransform(soul2, vec2));

      for (int i = 0; i < chunksTriangles.chunks().size(); i++) {
         PumpkinMeshReader.Snapshot snapshot = chunksTriangles.chunks().get(i);
         float[] fs = snapshot.vertices();
         int[] is = snapshot.colors();

         for (int i2 = 0; i2 < is.length; i2++) {
            int i3 = i2 * 5;
            int i4 = ColorMath.withAlpha(flag3 ? -9416661 : is[i2], soul2.pumpkin().alpha());
            consumer.vertex(matrix, fs[i3], fs[i3 + 1], fs[i3 + 2]).texture(fs[i3 + 3], fs[i3 + 4]).color(i4);
         }

         DebugProfiler.addTime(flag3 ? "Halloween pumpkin emission triangles" : "Halloween pumpkin triangles", snapshot.triangles());
      }
   }

   private PumpkinRenderer() {
   }
}
