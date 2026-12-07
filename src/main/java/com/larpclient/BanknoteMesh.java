package com.larpclient;

public final class BanknoteMesh {
   public static final int INT_VALUE = 5;
   public static final int INT_VALUE2 = 20;
   public static final int INT_VALUE3 = 18;
   public static final double x = 0.421875;
   private static final int[][] INTS = new int[18][4];

   private BanknoteMesh() {
   }

   public static int shapeIndex(int i, int i2) {
      return INTS[i][i2];
   }

   public static boolean isEdge(int i3) {
      return i3 >= 16 || i3 % 4 >= 2;
   }

   public static double textureU(int i4, int i5) {
      if (isEdge(i4)) {
         return 0.0014204545454545455;
      } else {
         int i6 = shapeIndex(i4, i5) / 4;
         return i4 % 4 == 0 ? (8.5 + i6 * 511.0 / 4.0) / 1056.0 : (536.5 + (4 - i6) * 511.0 / 4.0) / 1056.0;
      }
   }

   public static double textureV(int i7, int i8) {
      return isEdge(i7) ? 0.005859375 : (shapeIndex(i7, i8) % 2 == 1 ? 20.5 : 235.5) / 256.0;
   }

   public static int colorAt(double[] ds, int i9, int i10) {
      int i11 = shapeIndex(i9, 0) * 3;
      int i12 = shapeIndex(i9, 1) * 3;
      int i13 = shapeIndex(i9, 2) * 3;
      double d = ds[i12] - ds[i11];
      double d2 = ds[i12 + 1] - ds[i11 + 1];
      double d3 = ds[i12 + 2] - ds[i11 + 2];
      double d4 = ds[i13] - ds[i11];
      double d5 = ds[i13 + 1] - ds[i11 + 1];
      double d6 = ds[i13 + 2] - ds[i11 + 2];
      double d7 = d2 * d6 - d3 * d5;
      double d8 = d3 * d4 - d * d6;
      double d9 = d * d5 - d2 * d4;
      double d10 = Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
      double d11 = Math.max(0.0, (-d7 * 0.3 + d8 * 0.8 + d9 * 0.5) / (d10 * Math.sqrt(0.98)));
      int i14 = ColorMath.lerpColor(i10, i10 & 0xFF000000, 1.0 - (isEdge(i9) ? 0.6 + 0.2 * d11 : 0.72 + 0.28 * d11));
      return i10 & 0xFF000000 | i14 & 16777215;
   }

   public static void bend(double[] ds2, double d12, double[] ds3) {
      for (int i15 = 0; i15 < 5; i15++) {
         double d13 = (i15 * 0.5 - 1.0) * d12;

         for (int i16 = 0; i16 < 4; i16++) {
            int i17 = (i15 * 4 + i16) * 3;
            ds2[i17] = d13;
            ds2[i17 + 1] = (i16 % 2 == 0 ? -1 : 1) * d12 * 0.421875;
            ds2[i17 + 2] = ds3[i15] + (i16 < 2 ? 1 : -1) * d12 * 0.004;
         }
      }
   }

   public static void transform(double[] ds4, double d14, double d15, double d16, double d17, double d18) {
      double d19 = Math.cos(d15);
      double d20 = Math.sin(d15);
      double d21 = Math.cos(d16);
      double d22 = Math.sin(d16);
      double d23 = Math.cos(d17);
      double d24 = Math.sin(d17);

      for (int i18 = 0; i18 < 5; i18++) {
         double d25 = (i18 * 0.5 - 1.0) * d14;
         double d26 = Math.sin(i18 * Math.PI / 4.0 + d18) * d14 * 0.1;

         for (int i19 = 0; i19 < 4; i19++) {
            double d27 = (i19 % 2 == 0 ? -1 : 1) * d14 * 0.421875;
            double d28 = d26 + (i19 < 2 ? 1 : -1) * d14 * 0.004;
            double d29 = d23 * d25 - d24 * d27;
            double d30 = d24 * d25 + d23 * d27;
            double d31 = d21 * d30 - d22 * d28;
            double d32 = d22 * d30 + d21 * d28;
            int i20 = (i18 * 4 + i19) * 3;
            ds4[i20] = d19 * d29 + d20 * d32;
            ds4[i20 + 1] = d31;
            ds4[i20 + 2] = -d20 * d29 + d19 * d32;
         }
      }
   }

   static {
      for (int i21 = 0; i21 < 4; i21++) {
         int i22 = i21 * 4;
         int i23 = i22 + 4;
         INTS[i21 * 4] = new int[]{i22, i23, i23 + 1, i22 + 1};
         INTS[i21 * 4 + 1] = new int[]{i22 + 3, i23 + 3, i23 + 2, i22 + 2};
         INTS[i21 * 4 + 2] = new int[]{i22 + 1, i23 + 1, i23 + 3, i22 + 3};
         INTS[i21 * 4 + 3] = new int[]{i22 + 2, i23 + 2, i23, i22};
      }

      INTS[16] = new int[]{0, 1, 3, 2};
      INTS[17] = new int[]{18, 19, 17, 16};
   }
}
