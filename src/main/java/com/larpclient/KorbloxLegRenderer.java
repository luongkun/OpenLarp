package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.util.Identifier;

public final class KorbloxLegRenderer {
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "dynamic/korblox_leg");
   private static final int INT_VALUE = 15728880;
   private static final int INT_VALUE2 = 64;
   private static int intValue = -1;
   private static int intValue2 = -1;

   private KorbloxLegRenderer() {
   }

   public static boolean ensureTexture() {
      int i = BloomQuality.intValue;
      if (intValue == i) {
         return true;
      } else if (intValue2 == i) {
         return false;
      } else {
         try {
            NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(() -> "LARP Korblox leg", 64, 64, false);

            try {
               int[] is = KorbloxLegMesh.texturePixels();
               NativeImage nativeImage = nativeImageBackedTexture.getImage();

               for (int i2 = 0; i2 < is.length; i2++) {
                  nativeImage.setColorArgb(i2 % 64, i2 / 64, is[i2]);
               }

               nativeImageBackedTexture.upload();
               MinecraftClient.getInstance().getTextureManager().registerTexture(IDENTIFIER, nativeImageBackedTexture);
            } catch (RuntimeException e) {
               nativeImageBackedTexture.close();
               throw e;
            }

            intValue = i;
            ClientLog.info("Korblox", "Leg ready: {} faces, generated {}x{} texture, resource generation {}", KorbloxLegMesh.getMesh().faces(), 64, 64, i);
            return true;
         } catch (RuntimeException e2) {
            intValue2 = i;
            ClientLog.error("Korblox", "Leg texture unavailable; native legs stay until resource reload", e2);
            return false;
         }
      }
   }

   public static void renderQueued(MatrixStack matrices, RenderCommandQueue renderCommandQueue, ModelPart modelPart, KorbloxLegs korbloxLegs, int i3, int i4, boolean flag) {
      matrices.push();

      try {
         modelPart.applyTransform(matrices);
         renderCommandQueue.submitCustom(matrices, KorbloxLegRenderer.State.RENDER_LAYER, (arg3, arg4) -> emit(arg3, arg4, korbloxLegs, i3, i4, flag, false));
         if (korbloxLegs.glow() > 0.0F) {
            renderCommandQueue.submitCustom(
               matrices, KorbloxLegRenderer.State.RENDER_LAYER2, (arg, arg2) -> emit(arg, arg2, korbloxLegs, 15728880, OverlayTexture.DEFAULT_UV, flag, true)
            );
         }
      } finally {
         matrices.pop();
      }
   }

   public static void renderImmediate(MatrixStack matrices2, Immediate immediate, ModelPart modelPart2, KorbloxLegs korbloxLegs2, int i5, int i6, boolean flag2) {
      matrices2.push();

      try {
         modelPart2.applyTransform(matrices2);
         emit(matrices2.peek(), immediate.getBuffer(KorbloxLegRenderer.State.RENDER_LAYER), korbloxLegs2, i5, i6, flag2, false);
         if (korbloxLegs2.glow() > 0.0F) {
            emit(matrices2.peek(), immediate.getBuffer(KorbloxLegRenderer.State.RENDER_LAYER2), korbloxLegs2, 15728880, OverlayTexture.DEFAULT_UV, flag2, true);
         }

         immediate.draw();
      } finally {
         matrices2.pop();
      }
   }

   static void emit(Entry entry, VertexConsumer consumer, KorbloxLegs korbloxLegs3, int i7, int i8, boolean flag3, boolean flag4) {
      long l = DebugProfiler.startTimer();
      KorbloxLegMesh.Mesh mesh = KorbloxLegMesh.getMesh();
      float[] fs = mesh.uvs();
      float[] fs2 = mesh.gradient();
      float[] fs3 = new float[6];
      int[] is2 = mesh.quads();
      float f = flag4 ? 0.5F : 0.0F;

      for (int i9 = 0; i9 < mesh.faces(); i9++) {
         for (int i10 = 0; i10 < 4; i10++) {
            int i11 = is2[i9 * 4 + (flag3 ? (4 - i10) % 4 : i10)];
            KorbloxLegMesh.deform(mesh, i11, korbloxLegs3.length(), korbloxLegs3.thickness(), flag3, fs3);
            int i12 = flag4
               ? KorbloxLegMesh.glowColor(korbloxLegs3.tip(), korbloxLegs3.glow(), fs2[i11])
               : KorbloxLegMesh.gradientColor(korbloxLegs3.hip(), korbloxLegs3.tip(), fs2[i11]);
            consumer.vertex(entry, fs3[0] / 16.0F, fs3[1] / 16.0F, fs3[2] / 16.0F)
               .color(i12)
               .texture(fs[i11 * 2] + f, fs[i11 * 2 + 1])
               .overlay(i8)
               .light(i7)
               .normal(entry, fs3[3], fs3[4], fs3[5]);
         }
      }

      DebugProfiler.addSample("Korblox", l);
   }

   private static final class State {
      static final RenderLayer RENDER_LAYER = RenderLayers.entityCutout(KorbloxLegRenderer.IDENTIFIER);
      static final RenderLayer RENDER_LAYER2 = RenderLayers.eyes(KorbloxLegRenderer.IDENTIFIER);
   }
}
