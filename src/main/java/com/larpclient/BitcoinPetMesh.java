package com.larpclient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;

public final class BitcoinPetMesh {
   public static final String TEXT = "Bitcoin";
   public static final double z = 0.6;
   public static final double DOUBLE_VALUE = 1.6;
   public static final int INT_VALUE = -552166;
   private static final String TEXT2 = "models/pets/";
   private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
      .withLocation(id("bitcoin_pet"))
      .withFragmentShader(id("particle/sprite"))
      .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.TRIANGLES)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthWrite(true)
      .withoutBlend()
      .withCull(true)
      .build();
   public static final List<BitcoinPetMesh.Kind> KINDS = List.of(
      createKind("Bitcoin", "bitcoin", 0.6, -552166),
      createKind("Solana", "solana", 0.6, -6732289),
      createKind("Ethereum", "ethereum", 0.6, -10322198),
      createKind("Litecoin", "litecoin", 0.6, -13345379)
   );
   private static BitcoinMeshReader.VerticesColors verticesColors;
   private static long longValue = -1L;
   private static long longValue2 = -1L;

   private static Identifier id(String text) {
      return Identifier.of("larp-client", text);
   }

   private static BitcoinPetMesh.Kind createKind(String text2, String text3, double d, int i) {
      return new BitcoinPetMesh.Kind(
         text2,
         text3,
         d,
         i,
         RenderLayer.of("larp_" + text3 + "_pet", RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", id("models/pets/" + text3 + "/albedo.png")).build()),
         text2 + " triangles"
      );
   }

   public static BitcoinPetMesh.Kind kindOf(String text4) {
      for (BitcoinPetMesh.Kind kind : KINDS) {
         if (kind.style().equals(text4)) {
            return kind;
         }
      }

      return null;
   }

   public static boolean isLoaded() {
      return verticesColors != null && longValue == BloomQuality.intValue;
   }

   public static void load() {
      if (!isLoaded()) {
         verticesColors = null;
         ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();

         try (InputStream inputStream = resourceManager.getResourceOrThrow(id("models/pets/bitcoin/mesh.bin")).getInputStream()) {
            for (BitcoinPetMesh.Kind kind2 : KINDS) {
               resourceManager.getResourceOrThrow(id("models/pets/" + kind2.folder() + "/albedo.png"));
            }

            BitcoinMeshReader.VerticesColors verticesColors2 = BitcoinMeshReader.read(inputStream);
            WorldLabelLayout.precompile(RENDER_PIPELINE);
            verticesColors = verticesColors2;
            longValue = BloomQuality.intValue;
            ClientLog.debug("Pets", "Crypto coins ready: {} faces, {} triangles, resource generation {}", KINDS.size(), verticesColors.triangles(), longValue);
         } catch (IOException e) {
            throw new IllegalStateException("Crypto coin asset load failed; reload resources to retry", e);
         }
      }
   }

   public static boolean ensureLoaded(String text5) {
      if (isLoaded()) {
         return true;
      } else if (longValue2 == BloomQuality.intValue) {
         return false;
      } else {
         try {
            load();
            return true;
         } catch (RuntimeException e2) {
            longValue2 = BloomQuality.intValue;
            ClientLog.error(text5, "Crypto coins unavailable; using fallback until resource reload", e2);
            return false;
         }
      }
   }

   public static BitcoinMeshReader.VerticesColors getVerticesColors() {
      return isLoaded() ? verticesColors : null;
   }

   public static void render(EffectGeometryRenderer effectGeometryRenderer, BitcoinPetMesh.Kind kind3, Matrix4f matrix) {
      if (isLoaded()) {
         effectGeometryRenderer.drawMeshDefault(kind3.type(), matrix, verticesColors.vertices(), verticesColors.colors());
         DebugProfiler.addTime(kind3.profile(), verticesColors.triangles());
      }
   }

   public static void renderAt(EffectGeometryRenderer effectGeometryRenderer2, BitcoinPetMesh.Kind kind4, Vec3d vec, Quaternionfc quaternionfc, float f) {
      if (isLoaded()) {
         effectGeometryRenderer2.drawMeshAt(kind4.type(), vec, quaternionfc, f, verticesColors.vertices(), verticesColors.colors());
         DebugProfiler.addTime(kind4.profile(), verticesColors.triangles());
      }
   }

   private BitcoinPetMesh() {
   }

   public record Kind(String style, String folder, double scale, int spark, RenderLayer type, String profile) {
   }
}
