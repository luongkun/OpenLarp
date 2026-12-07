package com.larpclient;

import com.larpclient.module.Emotes;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class EmotePropRenderer {
   private static final String TEXT = "models/emotes/";
   private static final float z = 0.86F;
   private static final float FLOAT_VALUE = 2.25F;
   private static final float FLOAT_VALUE2 = 0.05F;
   private static final int INT_VALUE = 9;
   private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
      .withLocation(id("emote_prop"))
      .withFragmentShader(id("particle/sprite"))
      .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.TRIANGLES)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthWrite(true)
      .withoutBlend()
      .withCull(true)
      .build();
   private static final Map<String, EmotePropRenderer.Prop> PROP_BY_STRING = new HashMap<>();
   private static final Map<String, RenderLayer> RENDER_LAYER_BY_STRING = new HashMap<>();
   private static EmotePropRenderer.Snapshot snapshot;

   private static Identifier id(String text) {
      return Identifier.of("larp-client", text);
   }

   private EmotePropRenderer() {
   }

   public static void clear() {
      snapshot = null;
   }

   private static EmotePropRenderer.Prop loadProp(String text2) {
      EmotePropRenderer.Prop prop2 = PROP_BY_STRING.get(text2);
      if (prop2 != null && prop2.longValue == BloomQuality.intValue) {
         return prop2;
      } else {
         ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
         Identifier id2 = id("models/emotes/" + text2 + "/albedo.png");

         try {
            EmotePropRenderer.Prop prop3;
            try (InputStream inputStream = resourceManager.getResourceOrThrow(id("models/emotes/" + text2 + "/mesh.bin")).getInputStream()) {
               resourceManager.getResourceOrThrow(id2);
               PropMeshReader.Parts parts2 = PropMeshReader.read(inputStream);
               if (parts2.parts().size() != 2) {
                  throw new IOException("Prop needs a body and a wheel part");
               }

               WorldLabelLayout.precompile(RENDER_PIPELINE);
               RenderLayer renderLayer = RENDER_LAYER_BY_STRING.computeIfAbsent(
                  text2, arg -> RenderLayer.of("larp_emote_prop_" + arg, RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", id2).build())
               );
               prop2 = new EmotePropRenderer.Prop(parts2, renderLayer, BloomQuality.intValue);
               PROP_BY_STRING.put(text2, prop2);
               ClientLog.info("Emotes", "Prop {} ready: {} triangles, resource generation {}", text2, parts2.triangles(), prop2.longValue);
               prop3 = prop2;
            }

            return prop3;
         } catch (IOException e) {
            throw new IllegalStateException("Emote prop " + text2 + " failed to load; reload resources to retry", e);
         }
      }
   }

   public static void tick(float f) {
      snapshot = null;
      Emotes.Snapshot snapshot2 = Emotes.propSnapshot(f);
      if (snapshot2 != null) {
         float f2 = snapshot2.track()[6] * snapshot2.fade() * snapshot2.avatarScale();
         float f3 = Math.min(1.0F, snapshot2.age() / 9.0F);
         float f4 = snapshot2.stopping() ? Math.min(1.0F, snapshot2.stopAge() / 4.0F) : f3;
         float f5 = snapshot2.stopping() ? (1.0F - f4) * 0.45F : (f3 < 1.0F ? (1.0F - f3) * (1.0F - f3) * 0.55F : 0.0F);
         if (!(f2 < 0.001F) || !(f5 <= 0.0F)) {
            EmotePropRenderer.Prop prop4 = loadProp(snapshot2.prop());
            float[] fs = snapshot2.track();
            Quaternionf rotation = new Quaternionf().rotationY((float)Math.toRadians(180.0F - snapshot2.facing()));
            Quaternionf rotation2 = new Quaternionf(rotation).rotateY(fs[4]);
            Quaternionf rotation3 = new Quaternionf(rotation2).rotateZ(fs[5]).rotateX(fs[3]);
            Vector3f vec = rotation.transform(new Vector3f(fs[0] * f2, 0.0F, fs[2] * f2));
            Vec3d vec2 = snapshot2.feet().add(vec.x, vec.y, vec.z);
            Vector3f vec3 = rotation2.transform(new Vector3f(0.0F, fs[1] * f2, 0.0F));
            ClientWorld world2 = MinecraftClient.getInstance().world;
            int i = 15;
            if (world2 != null) {
               BlockPos pos = BlockPos.ofFloored(vec2.x, vec2.y + 1.2, vec2.z);
               i = world2.getBaseLightLevel(pos, world2.getAmbientDarkness());
            }

            shadeColors(prop4, i);
            snapshot = new EmotePropRenderer.Snapshot(
               prop4,
               vec2,
               rotation2,
               rotation3,
               vec2.add(vec3.x, vec3.y, vec3.z),
               f2,
               Math.clamp(0.42F - fs[1] * 0.9F, 0.0F, 0.5F) * Math.min(1.0F, f2),
               0.55F + 1.9F * f4,
               f5
            );
         }
      }
   }

   private static void shadeColors(EmotePropRenderer.Prop prop5, int i2) {
      if (prop5.intValue != i2) {
         float f6 = 0.22F + 0.78F * (float)Math.pow(i2 / 15.0, 1.3);

         for (int i3 = 0; i3 < prop5.ints.length; i3++) {
            int[] is = prop5.parts.parts().get(i3).colors();
            int[] is2 = prop5.ints[i3];

            for (int i4 = 0; i4 < is.length; i4++) {
               int i5 = Math.round((is[i4] & 0xFF) * f6);
               is2[i4] = 0xFF000000 | i5 << 16 | i5 << 8 | i5;
            }
         }

         prop5.intValue = i2;
      }
   }

   public static void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag) {
      EmotePropRenderer.Snapshot snapshot3 = snapshot;
      if (snapshot3 != null && !flag) {
         if (snapshot3.puffAlpha > 0.0F) {
            effectGeometryRenderer.spriteDefault(
               snapshot3.ground.x, snapshot3.ground.y + 0.02, snapshot3.ground.z, 1.1 * snapshot3.puff, 0.5 + 0.4 * snapshot3.puff, ColorMath.withAlpha(-1446155, snapshot3.puffAlpha)
            );
            effectGeometryRenderer.spriteDefault(snapshot3.ground.x, snapshot3.ground.y + 0.03, snapshot3.ground.z, 0.6 * snapshot3.puff, 0.35, ColorMath.withAlpha(-1, snapshot3.puffAlpha * 0.7));
         }

         if (!(snapshot3.scale < 0.001F)) {
            if (snapshot3.shadow > 0.0F) {
               renderProp(effectGeometryRenderer, snapshot3);
            }

            List list = snapshot3.prop.parts.parts();
            effectGeometryRenderer.drawMeshAt(
               snapshot3.prop.y, snapshot3.bodyOrigin, snapshot3.bodyRotation, snapshot3.scale, ((PropMeshReader.VerticesColors)list.get(0)).vertices(), snapshot3.prop.ints[0]
            );
            effectGeometryRenderer.drawMeshAt(snapshot3.prop.y, snapshot3.ground, snapshot3.carRotation, snapshot3.scale, ((PropMeshReader.VerticesColors)list.get(1)).vertices(), snapshot3.prop.ints[1]);
            DebugProfiler.addTime("Emote prop triangles", snapshot3.prop.parts.triangles());
         }
      }
   }

   private static void renderProp(EffectGeometryRenderer effectGeometryRenderer2, EmotePropRenderer.Snapshot snapshot4) {
      float f7 = 0.32F * snapshot4.scale;
      float f8 = 0.86F * snapshot4.scale;
      float f9 = 2.25F * snapshot4.scale;
      float f10 = 0.05F * snapshot4.scale;
      int i6 = ColorMath.withAlpha(-16777216, snapshot4.shadow);
      byte b = 0;
      float[][] fs2 = new float[][]{{-f8, f10 - f9}, {f8, f10 - f9}, {f8, f10 + f9}, {-f8, f10 + f9}};
      float[][] fs3 = new float[][]{
         {-f8 - f7, f10 - f9 - f7}, {f8 + f7, f10 - f9 - f7}, {f8 + f7, f10 + f9 + f7}, {-f8 - f7, f10 + f9 + f7}
      };
      emitPart(effectGeometryRenderer2, snapshot4, fs2[3], i6, fs2[2], i6, fs2[1], i6, fs2[0], i6);

      for (int i7 = 0; i7 < 4; i7++) {
         int i8 = (i7 + 1) % 4;
         emitPart(effectGeometryRenderer2, snapshot4, fs3[i7], b, fs3[i8], b, fs2[i8], i6, fs2[i7], i6);
      }
   }

   private static void emitPart(
      EffectGeometryRenderer effectGeometryRenderer3,
      EmotePropRenderer.Snapshot snapshot5,
      float[] fs4,
      int i9,
      float[] fs5,
      int i10,
      float[] fs6,
      int i11,
      float[] fs7,
      int i12
   ) {
      emitTriangle(effectGeometryRenderer3, snapshot5, fs4, i9);
      emitTriangle(effectGeometryRenderer3, snapshot5, fs5, i10);
      emitTriangle(effectGeometryRenderer3, snapshot5, fs6, i11);
      emitTriangle(effectGeometryRenderer3, snapshot5, fs7, i12);
   }

   private static void emitTriangle(EffectGeometryRenderer effectGeometryRenderer4, EmotePropRenderer.Snapshot snapshot6, float[] fs8, int i13) {
      Vector3f vec4 = snapshot6.carRotation.transform(new Vector3f(fs8[0], 0.0F, fs8[1]));
      effectGeometryRenderer4.vertex(snapshot6.ground.x + vec4.x, snapshot6.ground.y + 0.015, snapshot6.ground.z + vec4.z, i13);
   }

   private static final class Prop {
      final PropMeshReader.Parts parts;
      final RenderLayer y;
      final long longValue;
      final int[][] ints;
      int intValue = -1;

      Prop(PropMeshReader.Parts parts3, RenderLayer renderLayer2, long l) {
         this.parts = parts3;
         this.y = renderLayer2;
         this.longValue = l;
         this.ints = new int[parts3.parts().size()][];

         for (int i14 = 0; i14 < this.ints.length; i14++) {
            this.ints[i14] = new int[parts3.parts().get(i14).colors().length];
         }
      }
   }

   private record Snapshot(
      EmotePropRenderer.Prop prop,
      Vec3d ground,
      Quaternionf carRotation,
      Quaternionf bodyRotation,
      Vec3d bodyOrigin,
      float scale,
      float shadow,
      float puff,
      float puffAlpha
   ) {
   }
}
