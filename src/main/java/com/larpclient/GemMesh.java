package com.larpclient;

public final class GemMesh {
   public static final int INT_VALUE = 6;
   private static final double[] DOUBLES = new double[]{0.0, 1.15, 0.0, 0.0, -0.8, 0.0, -0.5, 0.0, 0.0, 0.0, 0.0, -0.32, 0.6, 0.1, 0.0, 0.0, 0.0, 0.4};
   private static final int[][] INTS = new int[][]{{0, 3, 2}, {0, 4, 3}, {0, 5, 4}, {0, 2, 5}, {1, 2, 3}, {1, 3, 4}, {1, 4, 5}, {1, 5, 2}};

   public static int faceCount() {
      return INTS.length;
   }

   public static int vertexIndex(int i, int i2) {
      return INTS[i][i2 == 3 ? 2 : i2];
   }

   public static double radiusAt(double d, double d2, double d3) {
      double d4 = Math.cos(d2);
      double d5 = Math.sin(d2);
      double d6 = Math.cos(d3);
      double d7 = Math.sin(d3);
      double d8 = 0.0;

      for (int i3 = 0; i3 < DOUBLES.length; i3 += 3) {
         d8 = Math.min(d8, (DOUBLES[i3] * d7 + DOUBLES[i3 + 1] * d6) * d4 - DOUBLES[i3 + 2] * d5);
      }

      return -d8 * d;
   }

   public static void transform(double[] ds, double d9, double d10, double d11, double d12) {
      double d13 = Math.cos(d10);
      double d14 = Math.sin(d10);
      double d15 = Math.cos(d11);
      double d16 = Math.sin(d11);
      double d17 = Math.cos(d12);
      double d18 = Math.sin(d12);

      for (int i4 = 0; i4 < DOUBLES.length; i4 += 3) {
         double d19 = DOUBLES[i4] * d17 - DOUBLES[i4 + 1] * d18;
         double d20 = DOUBLES[i4] * d18 + DOUBLES[i4 + 1] * d17;
         double d21 = d20 * d16 + DOUBLES[i4 + 2] * d15;
         d20 = d20 * d15 - DOUBLES[i4 + 2] * d16;
         ds[i4] = (d19 * d13 + d21 * d14) * d9;
         ds[i4 + 1] = d20 * d9;
         ds[i4 + 2] = (-d19 * d14 + d21 * d13) * d9;
      }
   }

   public static int colorAt(double[] ds2, int i5, int i6) {
      int i7 = INTS[i5][0] * 3;
      int i8 = INTS[i5][1] * 3;
      int i9 = INTS[i5][2] * 3;
      double d22 = ds2[i8] - ds2[i7];
      double d23 = ds2[i8 + 1] - ds2[i7 + 1];
      double d24 = ds2[i8 + 2] - ds2[i7 + 2];
      double d25 = ds2[i9] - ds2[i7];
      double d26 = ds2[i9 + 1] - ds2[i7 + 1];
      double d27 = ds2[i9 + 2] - ds2[i7 + 2];
      double d28 = d23 * d27 - d24 * d26;
      double d29 = d24 * d25 - d22 * d27;
      double d30 = d22 * d26 - d23 * d25;
      double d31 = 0.68
         + 0.32 * Math.max(0.0, (d28 * 0.3 + d29 * 0.8 + d30 * 0.52) / Math.max(1.0E-12, Math.sqrt(d28 * d28 + d29 * d29 + d30 * d30)));
      int i10 = i6 & 0xFF000000;

      for (int i11 = 0; i11 <= 16; i11 += 8) {
         i10 |= (int)((i6 >>> i11 & 0xFF) * d31) << i11;
      }

      return i10;
   }

   private GemMesh() {
   }
}
