package com.larpclient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public final class HornsMeshRenderer {
   static final int INT_VALUE = 827216456;
   static final int INT_VALUE2 = 65535;
   static final int INT_VALUE3 = 8192;
   public static final int INT_VALUE4 = -61184;
   public static final int INT_VALUE5 = -42752;
   public static final int INT_VALUE6 = -2304;
   private static HornsMeshRenderer.Snapshot snapshot;
   private static boolean flag;
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "dynamic/china_hat_horns");
   private static NativeImageBackedTexture nativeImageBackedTexture;
   private static int[] ints;
   private static int[] ints2;
   private static long longValue = -1L;
   private static long longValue2 = -1L;
   private static int intValue;
   private static int intValue2;
   private static int intValue3;

   private HornsMeshRenderer() {
   }

   public static HornsMeshRenderer.Snapshot mesh() {
      if (snapshot == null && !flag) {
         try (InputStream inputStream = HornsMeshRenderer.class.getResourceAsStream("/assets/larp-client/models/hats/horns.bin")) {
            if (inputStream == null) {
               throw new IOException("missing resource");
            }

            snapshot = parseHrn1(inputStream.readAllBytes());
            ClientLog.info(
               "ChinaHat",
               "Horns mesh loaded; {} triangles ({} glowing), {} vertices, {} blocks tall",
               snapshot.triangles(),
               snapshot.glowTriangles().length,
               snapshot.vertices(),
               String.format(Locale.ROOT, "%.3f", snapshot.rise())
            );
         } catch (RuntimeException | IOException e) {
            flag = true;
            ClientLog.error("ChinaHat", "Horns mesh unavailable; horns hidden until restart", e);
         }

         return snapshot;
      } else {
         return snapshot;
      }
   }

   public static HornsMeshRenderer.Snapshot parseHrn1(byte[] bs) {
      ByteBuffer buffer = ByteBuffer.wrap(bs).order(ByteOrder.LITTLE_ENDIAN);
      if (bs.length >= 12 && buffer.getInt() == 827216456) {
         int i = buffer.getInt();
         int i2 = buffer.getInt();
         if (i > 0 && i <= 65535 && i2 > 0 && i2 <= 8192 && bs.length == 12L + i * 22L + i2 * 6L) {
            float[] fs = new float[i * 3];
            float[] fs2 = new float[i * 2];
            int[] is = new int[i];
            int[] is2 = new int[i];
            boolean[] flags = new boolean[i];
            float f = 0.0F;
            float f2 = 0.0F;

            for (int i3 = 0; i3 < i; i3++) {
               for (int i4 = 0; i4 < 5; i4++) {
                  float f3 = buffer.getFloat();
                  if (!Float.isFinite(f3) || Math.abs(f3) > 2.0F) {
                     throw new IllegalArgumentException("Invalid HRN1 vertex");
                  }

                  if (i4 < 3) {
                     fs[i3 * 3 + i4] = f3;
                  } else {
                     fs2[i3 * 2 + i4 - 3] = f3;
                  }
               }

               float f4 = (buffer.get() & 255) / 255.0F;
               float f5 = (buffer.get() & 255) / 255.0F;
               is[i3] = toByte(f4 + (1.0F - f4) * f5);
               is2[i3] = toByte((float)Math.pow(f5, 1.2) * 0.9F);
               flags[i3] = f5 > 0.0F;
               f = Math.max(f, fs[i3 * 3 + 1]);
               f2 += fs[i3 * 3 + 2];
            }

            int[] is3 = new int[i2 * 3];
            int i7 = 0;

            for (int i8 = 0; i8 < i2; i8++) {
               byte b = 0;

               for (int i5 = 0; i5 < 3; i5++) {
                  int i6 = buffer.getShort() & '\uffff';
                  if (i6 >= i) {
                     throw new IllegalArgumentException("Invalid HRN1 index");
                  }

                  is3[i8 * 3 + i5] = i6;
                  b |= (byte)(flags[i6] ? 1 : 0);
               }

               if (b != 0) {
                  i7++;
               }
            }

            if (i7 == 0) {
               throw new IllegalArgumentException("HRN1 mesh has no glowing tips");
            } else {
               int[] is4 = new int[i7];
               int i9 = 0;

               for (int i10 = 0; i9 < i2; i9++) {
                  if (flags[is3[i9 * 3]] || flags[is3[i9 * 3 + 1]] || flags[is3[i9 * 3 + 2]]) {
                     is4[i10++] = i9;
                  }
               }

               return new HornsMeshRenderer.Snapshot(fs, fs2, is, is2, is3, is4, f, f2 / i);
            }
         } else {
            throw new IllegalArgumentException("Invalid HRN1 counts " + i + "/" + i2);
         }
      } else {
         throw new IllegalArgumentException("Not an HRN1 mesh");
      }
   }

   public static double meshRise(double d) {
      HornsMeshRenderer.Snapshot snapshot2 = mesh();
      return snapshot2 == null ? 0.0 : snapshot2.rise() * d;
   }

   static float lerp(float f6, float f7, float f8) {
      float f9 = Math.clamp((f8 - f6) / (f7 - f6), 0.0F, 1.0F);
      return f9 * f9 * (3.0F - 2.0F * f9);
   }

   public static int tipColor(int i11) {
      return ColorMath.lerpColor(i11, -1, 0.45);
   }

   public static int glowColor(int i12, int i13, int i14, int i15) {
      float f10 = (i12 >> 16 & 0xFF) / 255.0F;
      float f11 = (i12 >> 8 & 0xFF) / 255.0F;
      float f12 = (i12 & 0xFF) / 255.0F;
      float f13 = Math.max(f10, Math.max(f11, f12));
      float f14 = Math.min(f10, Math.min(f11, f12));
      if (f13 <= 0.0F) {
         return i12;
      } else {
         float f15 = (f13 - f14) / f13;
         float f16 = lerp(0.34F, 0.55F, f15);
         if (f16 <= 0.0F) {
            return i12;
         } else {
            float f17 = Math.max(f13 - f14, 1.0E-6F);
            float f18 = f13 == f10
               ? ((f11 - f12) / f17 % 6.0F + 6.0F) % 6.0F
               : (f13 == f11 ? (f12 - f10) / f17 + 2.0F : (f10 - f11) / f17 + 4.0F);
            f18 *= 60.0F;
            if (f18 > 300.0F) {
               f18 -= 360.0F;
            }

            float f19 = lerp(9.0F, 20.0F, f18);
            float f20 = lerp(18.0F, 60.0F, f18);
            int i16 = i12 & 0xFF000000;

            for (int i17 = 16; i17 >= 0; i17 -= 8) {
               float f21 = (i12 >> i17 & 0xFF) / 255.0F;
               float f22 = (i13 >> i17 & 0xFF) / 255.0F;
               float f23 = ((i14 >> i17 & 0xFF) + ((i15 >> i17 & 0xFF) - (i14 >> i17 & 0xFF)) * f20) / 255.0F;
               float f24 = f22 + (f23 - f22) * f19;
               float f25 = f13 * (1.0F - f15 + f15 * f24);
               int i18 = Math.round(Math.clamp(f21 + (f25 - f21) * f16, 0.0F, 1.0F) * 255.0F);
               i16 |= i18 << i17;
            }

            return i16;
         }
      }
   }

   public static void tint(int[] is5, int[] is6, int i19, int i20, int i21) {
      for (int i22 = 0; i22 < is5.length; i22++) {
         is6[i22] = glowColor(is5[i22], i19, i20, i21);
      }
   }

   public static boolean retint(int i23, int i24, int i25) {
      if (longValue2 == BloomQuality.intValue) {
         return false;
      } else {
         try {
            if (mesh() == null) {
               return false;
            } else {
               if (nativeImageBackedTexture == null || longValue != BloomQuality.intValue) {
                  loadTexture();
                  intValue = ~i23;
               }

               if (i23 != intValue || i24 != intValue2 || i25 != intValue3) {
                  tint(ints, ints2, i23, i24, i25);
                  NativeImage nativeImage = nativeImageBackedTexture.getImage();
                  int i26 = nativeImage.getWidth();

                  for (int i27 = 0; i27 < ints2.length; i27++) {
                     nativeImage.setColorArgb(i27 % i26, i27 / i26, ints2[i27]);
                  }

                  nativeImageBackedTexture.upload();
                  intValue = i23;
                  intValue2 = i24;
                  intValue3 = i25;
                  ClientLog.debug(
                     "ChinaHat",
                     "Horns recolored: horn #{}, fire #{}, core #{}",
                     Integer.toHexString(i23),
                     Integer.toHexString(i24),
                     Integer.toHexString(i25)
                  );
               }

               return true;
            }
         } catch (RuntimeException | IOException e2) {
            longValue2 = BloomQuality.intValue;
            nativeImageBackedTexture = null;
            ClientLog.error("ChinaHat", "Horns texture unavailable; horns hidden until resource reload", e2);
            return false;
         }
      }
   }

   private static void loadTexture() throws IOException {
      try (InputStream inputStream2 = HornsMeshRenderer.class.getResourceAsStream("/assets/larp-client/models/hats/horns.png")) {
         if (inputStream2 == null) {
            throw new IOException("missing horns.png");
         }

         NativeImage nativeImage2 = NativeImage.read(inputStream2);

         NativeImageBackedTexture nativeImageBackedTexture2;
         try {
            ints = nativeImage2.copyPixelsArgb();
            ints2 = new int[ints.length];
            nativeImageBackedTexture2 = new NativeImageBackedTexture(() -> "LARP China Hat horns", nativeImage2);
         } catch (RuntimeException e4) {
            nativeImage2.close();
            throw e4;
         }

         try {
            MinecraftClient.getInstance().getTextureManager().registerTexture(IDENTIFIER, nativeImageBackedTexture2);
         } catch (RuntimeException e3) {
            nativeImageBackedTexture2.close();
            throw e3;
         }

         WorldLabelLayout.precompile(HornsMeshRenderer.State.RENDER_PIPELINE);
         nativeImageBackedTexture = nativeImageBackedTexture2;
         longValue = BloomQuality.intValue;
      }
   }

   public static RenderLayer getRenderLayer() {
      return HornsMeshRenderer.State.RENDER_LAYER;
   }

   public static void renderGlow(VertexConsumer consumer, Matrix4f matrix, HornsMeshRenderer.Snapshot snapshot3, double d2) {
      float f26 = (float)d2;
      float[] fs3 = snapshot3.points;
      float[] fs4 = snapshot3.uvs;

      for (int i28 : snapshot3.indices) {
         consumer.vertex(matrix, fs3[i28 * 3] * f26, -0.5F - fs3[i28 * 3 + 1] * f26, fs3[i28 * 3 + 2] * f26)
            .texture(fs4[i28 * 2], fs4[i28 * 2 + 1])
            .color(snapshot3.colors[i28]);
      }

      DebugProfiler.addTime("China Hat horns triangles", snapshot3.triangles());
   }

   public static void renderBody(VertexConsumer consumer2, Matrix4f matrix2, HornsMeshRenderer.Snapshot snapshot4, double d3) {
      float f27 = (float)d3;
      float[] fs5 = snapshot4.points;
      float[] fs6 = snapshot4.uvs;

      for (int i29 : snapshot4.glowTriangles) {
         for (int i30 = 0; i30 < 3; i30++) {
            int i31 = snapshot4.indices[i29 * 3 + i30];
            consumer2.vertex(matrix2, fs5[i31 * 3] * f27, -0.5F - fs5[i31 * 3 + 1] * f27, fs5[i31 * 3 + 2] * f27)
               .texture(fs6[i31 * 2], fs6[i31 * 2 + 1])
               .color(snapshot4.glow[i31]);
         }
      }
   }

   static int toByte(float f28) {
      int i32 = Math.round(Math.clamp(f28, 0.0F, 1.0F) * 255.0F);
      return 0xFF000000 | i32 << 16 | i32 << 8 | i32;
   }

   public record Snapshot(float[] points, float[] uvs, int[] colors, int[] glow, int[] indices, int[] glowTriangles, float rise, float centerZ) {
      public int vertices() {
         return this.colors.length;
      }

      public int triangles() {
         return this.indices.length / 3;
      }
   }

   private static final class State {
      static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
         .withLocation(Identifier.of("larp-client", "china_hat_horns"))
         .withFragmentShader(Identifier.of("larp-client", "particle/sprite"))
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(true)
         .withoutBlend()
         .withCull(true)
         .build();
      static final RenderLayer RENDER_LAYER = RenderLayer.of(
         "larp_china_hat_horns", RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", HornsMeshRenderer.IDENTIFIER).build()
      );
   }
}
