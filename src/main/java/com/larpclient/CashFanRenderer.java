package com.larpclient;

import com.larpclient.module.PlayerModel;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.RenderSetup.OutlineMode;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

public final class CashFanRenderer {
   private static final Identifier IDENTIFIER = id("textures/particles/cash.png");
   private static final Identifier IDENTIFIER2 = id("dynamic/cash_fan");
   public static final int INT_VALUE = 4;
   private static NativeImageBackedTexture nativeImageBackedTexture;
   private static long longValue = -1L;
   private static long longValue2 = -1L;

   private CashFanRenderer() {
   }

   private static Identifier id(String text) {
      return Identifier.of("larp-client", text);
   }

   public static boolean render(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int i) {
      EmoteStateAccess emoteStateAccess = (EmoteStateAccess)playerEntityRenderState;
      float f = emoteStateAccess.larp$emoteWeight();
      if (!(f <= 0.0F) && "cash_fans".equals(emoteStateAccess.larp$emoteProp())) {
         PlayerModel playerModel = PlayerModel.getPlayerModel();
         if (playerModel != null && playerModel.isReplaced(playerEntityRenderState)) {
            return false;
         } else {
            float[] fs = emoteStateAccess.larp$emoteSample();
            int i2 = EmotecraftJsonReader.BodyPart.PROP.ordinal() * 10;
            double d = orDefault(fs[i2 + 7], 1.0) * f;
            if (!ensureLoaded()) {
               return false;
            } else if (d < 0.001) {
               return true;
            } else {
               double d2 = orDefault(fs[i2 + 3], 0.0);
               double d3 = orDefault(fs[i2 + 4], 0.0);
               double d4 = orDefault(fs[i2 + 5], 0.0);
               double d5 = orDefault(fs[i2 + 8], 0.0);

               for (Arm arm : Arm.values()) {
                  float[] fs2 = CashFanLayout.buildVertices(arm == Arm.RIGHT, d2, d3, d4, d5, d, emoteStateAccess.larp$emoteCycle());
                  matrices.push();

                  try {
                     playerEntityModel.setArmAngle(playerEntityRenderState, arm, matrices);
                     orderedRenderCommandQueue.submitCustom(matrices, CashFanRenderer.State.RENDER_LAYER, (arg, arg2) -> emitVertex(fs2, arg, arg2, i));
                  } finally {
                     matrices.pop();
                  }
               }

               DebugProfiler.setCounter("Cash fan bills", 14L);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static double orDefault(float f2, double d6) {
      return Float.isNaN(f2) ? d6 : f2;
   }

   private static void emitVertex(float[] fs3, Entry entry, VertexConsumer consumer, int i3) {
      for (int i4 = 0; i4 < fs3.length; i4 += 9) {
         int i5 = Math.round(Math.clamp(fs3[i4 + 8], 0.0F, 1.0F) * 255.0F);
         consumer.vertex(entry, fs3[i4], fs3[i4 + 1], fs3[i4 + 2])
            .color(0xFF000000 | i5 * 65793)
            .texture(fs3[i4 + 3], fs3[i4 + 4])
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(i3)
            .normal(entry, fs3[i4 + 5], fs3[i4 + 6], fs3[i4 + 7]);
      }
   }

   private static boolean ensureLoaded() {
      if (longValue2 == BloomQuality.intValue) {
         return false;
      } else if (nativeImageBackedTexture != null && longValue == BloomQuality.intValue) {
         return true;
      } else {
         try {
            loadAtlas();
            return true;
         } catch (RuntimeException | IOException e) {
            longValue2 = BloomQuality.intValue;
            nativeImageBackedTexture = null;
            ClientLog.error("Emotes", "Cash fan atlas unavailable; Money Spread shows held items until resource reload", e);
            return false;
         }
      }
   }

   private static void loadAtlas() throws IOException {
      ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();

      int[] is2;
      int i6;
      int i7;
      try (
         InputStream inputStream = resourceManager.getResourceOrThrow(IDENTIFIER).getInputStream();
         NativeImage nativeImage = NativeImage.read(inputStream);
      ) {
         i6 = nativeImage.getWidth() / 4;
         i7 = nativeImage.getHeight() / 4;
         if (i6 * 4 != nativeImage.getWidth() || i7 * 4 != nativeImage.getHeight()) {
            throw new IOException("Cash atlas size " + nativeImage.getWidth() + "x" + nativeImage.getHeight() + " is not a multiple of 4");
         }

         is2 = copyColors(nativeImage.copyPixelsArgb(), nativeImage.getWidth(), nativeImage.getHeight(), 4);
      }

      NativeImage nativeImage2 = new NativeImage(i6, i7, false);

      NativeImageBackedTexture nativeImageBackedTexture2;
      try {
         for (int i8 = 0; i8 < is2.length; i8++) {
            nativeImage2.setColorArgb(i8 % i6, i8 / i6, is2[i8]);
         }

         nativeImageBackedTexture2 = new NativeImageBackedTexture(() -> "LARP cash fan", nativeImage2);
      } catch (RuntimeException e2) {
         nativeImage2.close();
         throw e2;
      }

      try {
         MinecraftClient.getInstance().getTextureManager().registerTexture(IDENTIFIER2, nativeImageBackedTexture2);
      } catch (RuntimeException e3) {
         nativeImageBackedTexture2.close();
         throw e3;
      }

      nativeImageBackedTexture = nativeImageBackedTexture2;
      longValue = BloomQuality.intValue;
      ClientLog.info("Emotes", "Cash fan atlas ready: {}x{}, resource generation {}", i6, i7, longValue);
   }

   public static int[] copyColors(int[] is3, int i9, int i10, int i11) {
      int i12 = i9 / i11;
      int i13 = i10 / i11;
      int[] is4 = new int[i12 * i13];

      for (int i14 = 0; i14 < i13; i14++) {
         for (int i15 = 0; i15 < i12; i15++) {
            long l = 0L;
            long l2 = 0L;
            long l3 = 0L;
            long l4 = 0L;

            for (int i17 = 0; i17 < i11; i17++) {
               for (int i18 = 0; i18 < i11; i18++) {
                  int i19 = is3[(i14 * i11 + i17) * i9 + i15 * i11 + i18];
                  int i20 = i19 >>> 24;
                  l += i20;
                  l2 += (i19 >> 16 & 0xFF) * i20;
                  l3 += (i19 >> 8 & 0xFF) * i20;
                  l4 += (i19 & 0xFF) * i20;
               }
            }

            if (l != 0L) {
               int i25 = (int)Math.round((double)l / (i11 * i11));
               is4[i14 * i12 + i15] = i25 << 24
                  | (int)Math.round((double)l2 / l) << 16
                  | (int)Math.round((double)l3 / l) << 8
                  | (int)Math.round((double)l4 / l);
            }
         }
      }

      for (int i23 = 0; i23 < 2; i23++) {
         int[] is5 = (int[])is4.clone();

         for (int i24 = 0; i24 < i13; i24++) {
            for (int i16 = 0; i16 < i12; i16++) {
               if (is4[i24 * i12 + i16] >>> 24 == 0) {
                  long l5 = 0L;
                  long l6 = 0L;
                  long l7 = 0L;
                  int i26 = 0;

                  for (int i27 = -1; i27 <= 1; i27++) {
                     for (int i28 = -1; i28 <= 1; i28++) {
                        int i29 = i16 + i28;
                        int i21 = i24 + i27;
                        if (i29 >= 0 && i21 >= 0 && i29 < i12 && i21 < i13) {
                           int i22 = is4[i21 * i12 + i29];
                           if (i22 >>> 24 >= 128) {
                              l5 += i22 >> 16 & 0xFF;
                              l6 += i22 >> 8 & 0xFF;
                              l7 += i22 & 0xFF;
                              i26++;
                           }
                        }
                     }
                  }

                  if (i26 > 0) {
                     is5[i24 * i12 + i16] = 0xFF000000 | (int)(l5 / i26) << 16 | (int)(l6 / i26) << 8 | (int)(l7 / i26);
                  }
               }
            }
         }

         is4 = is5;
      }

      return is4;
   }

   private static final class State {
      static final RenderLayer RENDER_LAYER = RenderLayer.of(
         "larp_cash_fan",
         RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT)
            .texture("Sampler0", CashFanRenderer.IDENTIFIER2, () -> RenderSystem.getSamplerCache().get(FilterMode.LINEAR))
            .useLightmap()
            .useOverlay()
            .crumbling()
            .outlineMode(OutlineMode.AFFECTS_OUTLINE)
            .build()
      );
   }
}
