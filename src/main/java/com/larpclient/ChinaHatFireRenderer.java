package com.larpclient;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.util.SplittableRandom;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public final class ChinaHatFireRenderer {
   public static final int INT_VALUE = 288;
   static final double DOUBLE_VALUE = 120.0;
   static final double x = 90.0;
   public static final float FLOAT_VALUE = 0.24F;
   static final double DOUBLE_VALUE2 = 0.6;
   static final double DOUBLE_VALUE3 = 0.25;
   static final double DOUBLE_VALUE4 = 0.36;
   static final double DOUBLE_VALUE5 = 0.16;
   static final double DOUBLE_VALUE6 = 0.85;
   static final double DOUBLE_VALUE7 = 0.95;
   static final double DOUBLE_VALUE8 = 0.3;
   static final double DOUBLE_VALUE9 = 1.9;
   static final double DOUBLE_VALUE10 = 2.5;
   static final double DOUBLE_VALUE11 = 0.19;
   static final double DOUBLE_VALUE12 = 0.11;
   static final double DOUBLE_VALUE13 = 0.09;
   static final double DOUBLE_VALUE14 = 0.05;
   static final double y = 0.09;
   public static final double DOUBLE_VALUE15 = 1.8;
   public static final double DOUBLE_VALUE16 = 1.4;
   static final double DOUBLE_VALUE17 = 0.5;
   private final double[] doubles = new double[288];
   private final double[] doubles2 = new double[288];
   private final double[] doubles3 = new double[288];
   private final double[] doubles4 = new double[288];
   private final double[] doubles5 = new double[288];
   private final double[] z = new double[288];
   private final float[] floats = new float[288];
   private final float[] floats2 = new float[288];
   private final float[] floats3 = new float[288];
   private final float[] floats4 = new float[288];
   private final float[] floats5 = new float[288];
   private final float[] floats6 = new float[288];
   private final boolean[] booleans = new boolean[288];
   private final SplittableRandom splittableRandom;
   private int intValue;
   private double doubleValue = Double.NaN;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private double doubleValue5;
   private double doubleValue6;
   private double doubleValue7;
   private double doubleValue8;
   private double doubleValue9;
   public final Matrix4f matrix4f = new Matrix4f();
   public long longValue = -1L;

   public ChinaHatFireRenderer(long l) {
      this.splittableRandom = new SplittableRandom(l);
   }

   public int getParticleCount() {
      return this.intValue;
   }

   public void clear() {
      this.intValue = 0;
      this.doubleValue = Double.NaN;
      this.doubleValue2 = this.doubleValue3 = this.doubleValue7 = this.doubleValue8 = this.doubleValue9 = 0.0;
   }

   public static double flicker(double d, double d2) {
      double d3 = 0.7224999999999999;
      double d4 = 1.15;
      return (d4 * d3 + 0.95 * d3 * d3) * d2 * d + 0.1368 * d;
   }

   public void tick(double d5, double d6, double d7, double d8, double d9, double d10, double d11, double d12, double d13) {
      double d14 = d5 - this.doubleValue;
      double d15 = (d6 - this.doubleValue4) * (d6 - this.doubleValue4)
         + (d7 - this.doubleValue5) * (d7 - this.doubleValue5)
         + (d8 - this.doubleValue6) * (d8 - this.doubleValue6);
      if (!(d14 >= 0.0) || d14 > 0.25 || d15 > 4.0) {
         this.clear();
         this.doubleValue = d5;
         this.doubleValue4 = d6;
         this.doubleValue5 = d7;
         this.doubleValue6 = d8;
      } else if (d14 != 0.0) {
         float f = (float)d14;
         double d16 = 1.0 - Math.exp(-d14 * 12.0);
         this.doubleValue7 = this.doubleValue7 + ((d6 - this.doubleValue4) / d14 - this.doubleValue7) * d16;
         this.doubleValue8 = this.doubleValue8 + ((d7 - this.doubleValue5) / d14 - this.doubleValue8) * d16;
         this.doubleValue9 = this.doubleValue9 + ((d8 - this.doubleValue6) / d14 - this.doubleValue9) * d16;
         double d17 = Math.exp(-2.5 * d14);
         int i = 0;

         while (i < this.intValue) {
            this.floats[i] = this.floats[i] + f;
            if (this.floats[i] >= this.floats2[i]) {
               this.spawn(i);
            } else {
               double d18 = (this.booleans[i] ? 2.5 : 1.9) * d13 * d12 * d14;
               double d20 = this.doubles4[i] * d9 + this.doubles5[i] * d10 + this.z[i] * d11 + d18;
               this.doubles4[i] = (this.doubles4[i] - d9 * (d20 - d18)) * d17 + d9 * d20;
               this.doubles5[i] = (this.doubles5[i] - d10 * (d20 - d18)) * d17 + d10 * d20;
               this.z[i] = (this.z[i] - d11 * (d20 - d18)) * d17 + d11 * d20;
               this.doubles[i] = this.doubles[i] + this.doubles4[i] * d14;
               this.doubles2[i] = this.doubles2[i] + this.doubles5[i] * d14;
               this.doubles3[i] = this.doubles3[i] + this.z[i] * d14;
               this.floats4[i] = this.floats4[i] + this.floats5[i] * f;
               i++;
            }
         }

         double d35 = Math.abs(d10) < 0.9 ? 0.0 : 1.0;
         double d19 = Math.abs(d10) < 0.9 ? 1.0 : 0.0;
         double d21 = d19 * d11 - 0.0 * d10;
         double d22 = 0.0 * d9 - d35 * d11;
         double d23 = d35 * d10 - d19 * d9;
         double d24 = Math.sqrt(d21 * d21 + d22 * d22 + d23 * d23);
         d21 /= d24;
         d22 /= d24;
         d23 /= d24;
         double d25 = d10 * d23 - d11 * d22;
         double d26 = d11 * d21 - d9 * d23;
         double d27 = d9 * d22 - d10 * d21;
         this.doubleValue2 += 120.0 * d14;
         this.doubleValue3 += 90.0 * d14;

         while (this.doubleValue2 >= 1.0 || this.doubleValue3 >= 1.0) {
            int i2 = this.doubleValue3 >= this.doubleValue2 ? 1 : 0;
            if (i2 != 0) {
               this.doubleValue3--;
            } else {
               this.doubleValue2--;
            }

            if (this.intValue != 288) {
               double d28 = this.splittableRandom.nextDouble();
               double d29 = (i2 != 0 ? 0.05 : 0.09) * d12 * Math.sqrt(this.splittableRandom.nextDouble());
               double d30 = this.splittableRandom.nextDouble() * Math.PI * 2.0;
               double d31 = Math.cos(d30);
               double d32 = Math.sin(d30);
               double d33 = ((i2 != 0 ? 0.95 : 0.85) + this.splittableRandom.nextDouble() * 0.3) * d13 * d12;
               double d34 = 0.09 * d12 * this.splittableRandom.nextDouble();
               int i3 = this.intValue++;
               this.booleans[i3] = i2 != 0;
               this.doubles[i3] = this.doubleValue4 + (d6 - this.doubleValue4) * d28 + (d21 * d31 + d25 * d32) * d29;
               this.doubles2[i3] = this.doubleValue5 + (d7 - this.doubleValue5) * d28 + (d22 * d31 + d26 * d32) * d29;
               this.doubles3[i3] = this.doubleValue6 + (d8 - this.doubleValue6) * d28 + (d23 * d31 + d27 * d32) * d29;
               this.doubles4[i3] = d9 * d33 + (d21 * d31 + d25 * d32) * d34 + this.doubleValue7 * 0.5;
               this.doubles5[i3] = d10 * d33 + (d22 * d31 + d26 * d32) * d34 + this.doubleValue8 * 0.5;
               this.z[i3] = d11 * d33 + (d23 * d31 + d27 * d32) * d34 + this.doubleValue9 * 0.5;
               this.floats2[i3] = (float)(i2 != 0 ? 0.36 + this.splittableRandom.nextDouble() * 0.16 : 0.6 + this.splittableRandom.nextDouble() * 0.25);
               this.floats[i3] = (float)((1.0 - d28) * d14);
               this.floats3[i3] = (float)((i2 != 0 ? 0.11 : 0.19) * d12 * (0.8 + this.splittableRandom.nextDouble() * 0.4));
               this.floats4[i3] = (float)((this.splittableRandom.nextDouble() - 0.5) * 0.5);
               this.floats5[i3] = (float)((this.splittableRandom.nextDouble() - 0.5) * 1.2);
               this.floats6[i3] = (float)this.splittableRandom.nextDouble();
            }
         }

         this.doubleValue = d5;
         this.doubleValue4 = d6;
         this.doubleValue5 = d7;
         this.doubleValue6 = d8;
      }
   }

   private void spawn(int i4) {
      int i5 = --this.intValue;
      this.doubles[i4] = this.doubles[i5];
      this.doubles2[i4] = this.doubles2[i5];
      this.doubles3[i4] = this.doubles3[i5];
      this.doubles4[i4] = this.doubles4[i5];
      this.doubles5[i4] = this.doubles5[i5];
      this.z[i4] = this.z[i5];
      this.floats[i4] = this.floats[i5];
      this.floats2[i4] = this.floats2[i5];
      this.floats3[i4] = this.floats3[i5];
      this.floats4[i4] = this.floats4[i5];
      this.floats5[i4] = this.floats5[i5];
      this.floats6[i4] = this.floats6[i5];
      this.booleans[i4] = this.booleans[i5];
   }

   public void emit(ChinaHatFireRenderer.Callback callback, int i6, int i7, double d36) {
      int i8 = ColorMath.lerpColor(i6, -13631488, 0.3);
      int i9 = ColorMath.lerpColor(i7, -1, 0.35);

      for (int i10 = 0; i10 < 2; i10++) {
         for (int i11 = 0; i11 < this.intValue; i11++) {
            if (this.booleans[i11] == (i10 == 1)) {
               double d37 = Math.clamp(this.floats[i11] / this.floats2[i11], 0.0F, 1.0F);
               double d38;
               double d39;
               int i12;
               if (this.booleans[i11]) {
                  d38 = 1.0 - 0.55 * d37;
                  d39 = smoothstep(d37, 0.18) * (1.0 - d37) * 0.9;
                  i12 = ColorMath.lerpColor(i9, i7, d37);
               } else {
                  d38 = d37 < 0.15 ? 0.55 + 0.45 * d37 / 0.15 : 1.0 - 0.6 * (d37 - 0.15) / 0.85;
                  d39 = smoothstep(d37, 0.22) * (1.0 - d37) * 0.62;
                  i12 = d37 < 0.4 ? ColorMath.lerpColor(i7, i6, d37 / 0.4) : ColorMath.lerpColor(i6, i8, (d37 - 0.4) / 0.6);
               }

               int i13 = (int)Math.round(Math.clamp(d39 * d36, 0.0, 1.0) * 255.0);
               if (i13 != 0) {
                  callback.emit(
                     this.doubles[i11],
                     this.doubles2[i11],
                     this.doubles3[i11],
                     this.floats3[i11] * d38,
                     this.booleans[i11] ? 1.4 : 1.8,
                     this.floats4[i11],
                     i13 << 24 | i12 & 16777215
                  );
               }
            }
         }
      }
   }

   static double smoothstep(double d40, double d41) {
      double d42 = Math.clamp(d40 / d41, 0.0, 1.0);
      return d42 * d42 * (3.0 - 2.0 * d42);
   }

   public static RenderLayer getRenderLayer() {
      if (ChinaHatFireRenderer.State.z != BloomQuality.intValue) {
         WorldLabelLayout.precompile(ChinaHatFireRenderer.State.RENDER_PIPELINE);
         ChinaHatFireRenderer.State.z = BloomQuality.intValue;
      }

      return ChinaHatFireRenderer.State.RENDER_LAYER;
   }

   @FunctionalInterface
   public interface Callback {
      void emit(double var1, double var3, double var5, double var7, double var9, double var11, int var13);
   }

   private static final class State {
      static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
         .withLocation(Identifier.of("larp-client", "china_hat_fire"))
         .withFragmentShader(Identifier.of("larp-client", "particle/sprite"))
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .withCull(false)
         .build();
      static final RenderLayer RENDER_LAYER = RenderLayer.of(
         "larp_china_hat_fire", RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", Identifier.of("larp-client", "textures/particles/flame.png")).build()
      );
      private static long z = -1L;
   }
}
