package com.larpclient;

import java.util.Arrays;

public final class KorbloxLegMesh {
   public static final float FLOAT_VALUE = 0.9F;
   public static final float FLOAT_VALUE2 = 4.8F;
   public static final float FLOAT_VALUE3 = 12.0F;
   public static final int INT_VALUE = 64;
   private static final float[][] FLOATS = new float[][]{
      {0.9F, 0.64F}, {1.4F, 0.57F}, {2.06F, 0.51F}, {2.73F, 0.46F}, {3.39F, 0.39F}, {3.97F, 0.3F}, {4.39F, 0.18F}
   };
   private static final float[] FLOATS2 = new float[]{1.0F, 0.86F, 0.95F, 1.08F, 0.9F, 0.97F};
   private static final float FLOAT_VALUE4 = 0.88F;
   private static final float FLOAT_VALUE5 = 0.24F;
   private static final float FLOAT_VALUE6 = 0.08F;
   private static final float FLOAT_VALUE7 = 0.4F;
   private static KorbloxLegMesh.Mesh mesh;

   private KorbloxLegMesh() {
   }

   public static synchronized KorbloxLegMesh.Mesh getMesh() {
      if (mesh == null) {
         mesh = build();
      }

      return mesh;
   }

   static KorbloxLegMesh.Mesh build() {
      KorbloxLegMesh.Builder builder = new KorbloxLegMesh.Builder();
      builder.addSegment(0.3F, -0.05F, 0.05F, 1.0F, 0.9F, 0.95F, 8, 5, 11);
      builder.addSegment(-0.45F, 0.4F, -0.1F, 0.6F, 0.55F, 0.58F, 7, 4, 23);
      int i = FLOATS2.length;
      int[] is = null;

      for (int i2 = 0; i2 < FLOATS.length; i2++) {
         float f = FLOATS[i2][0];
         float f2 = FLOATS[i2][1];
         float f3 = heightFraction(f);
         float f4 = bend(f3, true);
         float f5 = bend(f3, false);
         float f6 = FLOATS[Math.max(0, i2 - 1)][1];
         float f7 = i2 + 1 < FLOATS.length ? FLOATS[i2 + 1][1] : 0.0F;
         float f8 = (i2 + 1 < FLOATS.length ? FLOATS[i2 + 1][0] : 4.8F) - FLOATS[Math.max(0, i2 - 1)][0];
         float f9 = (f6 - f7) / f8;
         int[] is2 = new int[i + 1];

         for (int i3 = 0; i3 <= i; i3++) {
            double d = (Math.PI * 2) * i3 / i + 0.4F * f3;
            float f10 = f2 * FLOATS2[i3 % i];
            float f11 = f4 + (float)Math.cos(d) * f10;
            float f12 = f5 + (float)Math.sin(d) * f10 * 0.88F;
            is2[i3] = builder.addVertex(
               f11,
               f,
               f12,
               (float)Math.cos(d),
               f9,
               (float)Math.sin(d) / 0.88F,
               textureV((float)i3 / i),
               textureU(0.25F + 0.75F * f3),
               0.1F + 0.9F * f3,
               1.0F
            );
         }

         if (is != null) {
            for (int i11 = 0; i11 < i; i11++) {
               builder.addQuad(is[i11], is2[i11], is2[i11 + 1], is[i11 + 1]);
            }
         } else {
            int i10 = builder.addVertex(f4, f, f5, 0.0F, -1.0F, 0.0F, textureV(0.5F), textureU(0.25F), 0.1F, 1.0F);
            float[] fs2 = new float[]{0.0F, -1.0F, 0.0F};
            int[] is3 = new int[i + 1];

            for (int i12 = 0; i12 <= i; i12++) {
               is3[i12] = builder.addRing(is2[i12], fs2);
            }

            for (int i13 = 0; i13 < i; i13++) {
               builder.addQuad(i10, is3[i13], is3[i13 + 1], is3[i13 + 1]);
            }
         }

         is = is2;
      }

      float f13 = bend(1.0F, true);
      float f14 = bend(1.0F, false);

      for (int i4 = 0; i4 < i; i4++) {
         int i5 = is[i4];
         int i6 = is[i4 + 1];
         float[] fs = builder.ringPoint(i5, i6, f13, 4.8F, f14);
         int i7 = builder.addRing(i5, fs);
         int i8 = builder.addRing(i6, fs);
         int i9 = builder.addVertex(f13, 4.8F, f14, fs[0], fs[1], fs[2], textureV((i4 + 0.5F) / i), textureU(1.0F), 1.0F, 1.0F);
         builder.addQuad(i7, i9, i9, i8);
      }

      return builder.getMesh();
   }

   static float textureV(float f15) {
      return (0.5F + 31.0F * f15) / 64.0F;
   }

   static float textureU(float f16) {
      return (0.5F + 63.0F * f16) / 64.0F;
   }

   static float heightFraction(float f17) {
      return Math.clamp((f17 - 0.9F) / 3.9F, 0.0F, 1.0F);
   }

   private static float bend(float f18, boolean flag) {
      return flag ? 0.08F * f18 : -0.24F * (float)Math.sin(Math.PI * f18);
   }

   public static float stretch(float f19, float f20, double d2) {
      return f19 + (f19 - 0.9F) * (float)(d2 - 1.0) * f20;
   }

   public static double length() {
      return 2.846154F;
   }

   public static void deform(KorbloxLegMesh.Mesh mesh2, int i14, double d3, double d4, boolean flag2, float[] fs3) {
      float f21 = mesh2.positions[i14 * 3];
      float f22 = mesh2.positions[i14 * 3 + 1];
      float f23 = mesh2.positions[i14 * 3 + 2];
      float f24 = mesh2.stretch[i14];
      float f25 = (float)d4;
      float f26 = flag2 ? -1.0F : 1.0F;
      int i15 = f24 > 0.0F ? 1 : 0;
      float f27 = i15 != 0 ? 1.0F + (float)(d3 - 1.0) * f24 : f25;
      fs3[0] = f21 * f25 * f26;
      fs3[1] = i15 != 0 ? stretch(f22, f24, d3) : f22 * f25;
      fs3[2] = f23 * f25;
      float f28 = mesh2.normals[i14 * 3] / f25 * f26;
      float f29 = mesh2.normals[i14 * 3 + 1] / f27;
      float f30 = mesh2.normals[i14 * 3 + 2] / f25;
      float f31 = (float)Math.sqrt(f28 * f28 + f29 * f29 + f30 * f30);
      fs3[3] = f28 / f31;
      fs3[4] = f29 / f31;
      fs3[5] = f30 / f31;
   }

   public static int gradientColor(int i16, int i17, float f32) {
      float f33 = Math.clamp((f32 - 0.1F) / 0.9F, 0.0F, 1.0F);
      int i18 = -16777216;

      for (int i19 = 16; i19 >= 0; i19 -= 8) {
         int i20 = i16 >> i19 & 0xFF;
         int i21 = i17 >> i19 & 0xFF;
         i18 |= Math.round(i20 + (i21 - i20) * f33) << i19;
      }

      return i18;
   }

   public static float taper(float f34) {
      float f35 = Math.clamp((f34 - 0.45F) / 0.55F, 0.0F, 1.0F);
      return f35 * f35 * (3.0F - 2.0F * f35);
   }

   public static int glowColor(int i22, double d5, float f36) {
      float f37 = (float)(Math.clamp(d5, 0.0, 1.0) * taper(f36) * 2.2);
      int i23 = -16777216;

      for (int i24 = 16; i24 >= 0; i24 -= 8) {
         i23 |= Math.min(255, Math.round((i22 >> i24 & 0xFF) * f37)) << i24;
      }

      return i23;
   }

   public static int[] texturePixels() {
      byte b = 64;
      int i25 = b / 2;
      int i26 = b / 4;
      int[] is4 = new int[b * b];

      for (int i27 = 0; i27 < b; i27++) {
         for (int i28 = 0; i28 < i25; i28++) {
            float f38;
            float f39;
            if (i27 < i26) {
               f38 = 0.8F + 0.07F * bulge(i28, i27, 5);
               f39 = 0.0F;
            } else {
               float f40 = (i27 - i26 + 0.5F) / (b - i26);
               float f41 = (i28 + 0.5F) / i25;
               float f42 = 0.0F;

               for (int i29 = 0; i29 < 3; i29++) {
                  float f43 = (float)(i29 * 0.33 + 0.12 + 0.05 * Math.sin(f40 * 9.0F + i29 * 2.1));
                  float f44 = Math.abs(f41 - (f43 - (float)Math.floor(f43)));
                  f44 = Math.min(f44, 1.0F - f44) * i25;
                  float f45 = (float)(0.55 + 0.45 * Math.sin(f40 * 13.0F + i29 * 1.7));
                  f42 += (float)Math.exp(-f44 * f44 / 1.2) * f45;
               }

               f42 = Math.min(1.0F, f42);
               f38 = Math.min(1.0F, 0.86F + 0.05F * bulge(i28, i27, 9) + 0.2F * f42);
               f39 = (float)Math.pow(Math.clamp((f40 - 0.45F) / 0.55F, 0.0F, 1.0F), 1.5) * (0.35F + 0.65F * f42);
            }

            is4[i27 * b + i28] = toByte(f38);
            is4[i27 * b + i28 + i25] = toByte(f39);
         }
      }

      return is4;
   }

   static float bulge(int i30, int i31, int i32) {
      int i33 = i30 * 374761393 + i31 * 668265263 + i32 * Integer.MAX_VALUE;
      i33 = (i33 ^ i33 >>> 13) * 1274126177;
      i33 ^= i33 >>> 16;
      return (i33 & 65535) / 32767.5F - 1.0F;
   }

   private static int toByte(float f46) {
      int i34 = Math.round(Math.clamp(f46, 0.0F, 1.0F) * 255.0F);
      return 0xFF000000 | i34 << 16 | i34 << 8 | i34;
   }

   private static final class Builder {
      private float[] floats = new float[384];
      private float[] floats2 = new float[384];
      private float[] floats3 = new float[256];
      private float[] floats4 = new float[128];
      private float[] z = new float[128];
      private int[] ints = new int[512];
      private int intValue;
      private int x;

      int addVertex(float f47, float f48, float f49, float f50, float f51, float f52, float f53, float f54, float f55, float f56) {
         if (this.intValue == this.floats4.length) {
            this.floats = Arrays.copyOf(this.floats, this.intValue * 6);
            this.floats2 = Arrays.copyOf(this.floats2, this.intValue * 6);
            this.floats3 = Arrays.copyOf(this.floats3, this.intValue * 4);
            this.floats4 = Arrays.copyOf(this.floats4, this.intValue * 2);
            this.z = Arrays.copyOf(this.z, this.intValue * 2);
         }

         float f57 = (float)Math.sqrt(f50 * f50 + f51 * f51 + f52 * f52);
         if (f57 < 1.0E-6F) {
            f50 = 0.0F;
            f51 = 1.0F;
            f52 = 0.0F;
            f57 = 1.0F;
         }

         this.floats[this.intValue * 3] = f47;
         this.floats[this.intValue * 3 + 1] = f48;
         this.floats[this.intValue * 3 + 2] = f49;
         this.floats2[this.intValue * 3] = f50 / f57;
         this.floats2[this.intValue * 3 + 1] = f51 / f57;
         this.floats2[this.intValue * 3 + 2] = f52 / f57;
         this.floats3[this.intValue * 2] = f53;
         this.floats3[this.intValue * 2 + 1] = f54;
         this.floats4[this.intValue] = f55;
         this.z[this.intValue] = f56;
         return this.intValue++;
      }

      int addRing(int i35, float[] fs4) {
         return this.addVertex(
            this.floats[i35 * 3],
            this.floats[i35 * 3 + 1],
            this.floats[i35 * 3 + 2],
            fs4[0],
            fs4[1],
            fs4[2],
            this.floats3[i35 * 2],
            this.floats3[i35 * 2 + 1],
            this.floats4[i35],
            this.z[i35]
         );
      }

      float[] ringPoint(int i36, int i37, float f58, float f59, float f60) {
         float f61 = this.floats[i36 * 3];
         float f62 = this.floats[i36 * 3 + 1];
         float f63 = this.floats[i36 * 3 + 2];
         float f64 = f58 - f61;
         float f65 = f59 - f62;
         float f66 = f60 - f63;
         float f67 = this.floats[i37 * 3] - f61;
         float f68 = this.floats[i37 * 3 + 1] - f62;
         float f69 = this.floats[i37 * 3 + 2] - f63;
         return new float[]{f65 * f69 - f66 * f68, f66 * f67 - f64 * f69, f64 * f68 - f65 * f67};
      }

      void addQuad(int i38, int i39, int i40, int i41) {
         if (this.x * 4 == this.ints.length) {
            this.ints = Arrays.copyOf(this.ints, this.ints.length * 2);
         }

         this.ints[this.x * 4] = i38;
         this.ints[this.x * 4 + 1] = i39;
         this.ints[this.x * 4 + 2] = i40;
         this.ints[this.x * 4 + 3] = i41;
         this.x++;
      }

      void addSegment(float f70, float f71, float f72, float f73, float f74, float f75, int i42, int i43, int i44) {
         int[][] is5 = new int[i43 + 1][i42 + 1];

         for (int i45 = 0; i45 <= i43; i45++) {
            double d6 = Math.PI * i45 / i43;

            for (int i46 = 0; i46 <= i42; i46++) {
               double d7 = (Math.PI * 2) * i46 / i42;
               float f76 = i45 != 0 && i45 != i43 ? 1.0F + 0.07F * KorbloxLegMesh.bulge(i45, i46 % i42, i44) : 1.0F;
               float f77 = (float)(Math.sin(d6) * Math.cos(d7));
               float f78 = (float)(-Math.cos(d6));
               float f79 = (float)(Math.sin(d6) * Math.sin(d7));
               is5[i45][i46] = this.addVertex(
                  f70 + f77 * f73 * f76,
                  f71 + f78 * f74 * f76,
                  f72 + f79 * f75 * f76,
                  f77 / f73,
                  f78 / f74,
                  f79 / f75,
                  KorbloxLegMesh.textureV((float)i46 / i42),
                  KorbloxLegMesh.textureU(0.25F * i45 / i43),
                  0.1F * i45 / i43,
                  0.0F
               );
            }
         }

         for (int i47 = 0; i47 < i43; i47++) {
            for (int i48 = 0; i48 < i42; i48++) {
               this.addQuad(is5[i47][i48], is5[i47 + 1][i48], is5[i47 + 1][i48 + 1], is5[i47][i48 + 1]);
            }
         }
      }

      KorbloxLegMesh.Mesh getMesh() {
         return new KorbloxLegMesh.Mesh(
            Arrays.copyOf(this.floats, this.intValue * 3),
            Arrays.copyOf(this.floats2, this.intValue * 3),
            Arrays.copyOf(this.floats3, this.intValue * 2),
            Arrays.copyOf(this.floats4, this.intValue),
            Arrays.copyOf(this.z, this.intValue),
            Arrays.copyOf(this.ints, this.x * 4)
         );
      }
   }

   public record Mesh(float[] positions, float[] normals, float[] uvs, float[] gradient, float[] stretch, int[] quads) {
      public int vertices() {
         return this.gradient.length;
      }

      public int faces() {
         return this.quads.length / 4;
      }
   }
}
