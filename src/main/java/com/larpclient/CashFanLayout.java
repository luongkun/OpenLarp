package com.larpclient;

public final class CashFanLayout {
   public static final int INT_VALUE = 7;
   public static final int INT_VALUE2 = 9;
   public static final int INT_VALUE3 = 504;
   public static final double DOUBLE_VALUE = 0.20625;
   public static final double DOUBLE_VALUE2 = -1.0;
   public static final double DOUBLE_VALUE3 = 8.5;
   public static final double DOUBLE_VALUE4 = 0.0;
   static final double DOUBLE_VALUE5 = 0.0125;
   public static final double DOUBLE_VALUE6 = 0.2375;
   public static final double DOUBLE_VALUE7 = -0.38;
   static final double DOUBLE_VALUE8 = 0.006;
   static final double DOUBLE_VALUE9 = 0.0375;
   private static final double DOUBLE_VALUE10 = 0.035;
   private static final double DOUBLE_VALUE11 = 0.9;
   private static final double DOUBLE_VALUE12 = 2.0;

   private CashFanLayout() {
   }

   public static float[] buildVertices(boolean flag, double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = flag ? 1.0 : -1.0;
      double[] ds = cardOffset(d, d7 * d2, d7 * d3);
      double d8 = -1.0 * d7 / 16.0;
      double d9 = 0.53125;
      double d10 = 0.0;
      double d11 = (Math.PI * 4) * d6;
      double d12 = Math.clamp(d4, 0.0, 1.0);
      double d13 = 0.39999999999999997;
      double d14 = 0.0375 * (1.0 + 0.15 * Math.sin(d11 + 1.3));
      float[] fs = new float[4536];
      double[] ds2 = new double[60];
      double[] ds3 = new double[5];
      double[] ds4 = new double[5];
      int i = 0;

      for (int i2 = 0; i2 < 7; i2++) {
         double d15 = -0.38 + d4 * i2 / 6.0 + 0.035 * d12 * Math.sin(d11 - i2 * 0.9);
         double d16 = Math.cos(d15);
         double d17 = Math.sin(d15);
         double d18 = -d7 * d17;
         double d19 = 0.0;
         double d20 = -d16;
         double d21 = d20;
         double d22 = 0.0;
         double d23 = -d18;

         for (int i3 = 0; i3 < 5; i3++) {
            double d24 = Math.max(0.0, cardX(i3) / d13);
            ds3[i3] = 0.2375 - i2 * 0.006 - d14 * d24 * d24;
            ds4[i3] = cardX(i3) > 0.0 ? -2.0 * d14 * d24 / d13 : 0.0;
         }

         BanknoteMesh.bend(ds2, 0.20625, ds3);

         for (int i7 = 0; i7 < 18; i7++) {
            boolean flag2 = BanknoteMesh.isEdge(i7);
            double d25 = 0.0;
            double d26 = 0.0;
            double d27 = 0.0;
            if (flag2) {
               int i4 = BanknoteMesh.shapeIndex(i7, 0) * 3;
               int i5 = BanknoteMesh.shapeIndex(i7, 1) * 3;
               int i6 = BanknoteMesh.shapeIndex(i7, 2) * 3;
               double d28 = ds2[i5] - ds2[i4];
               double d29 = ds2[i5 + 1] - ds2[i4 + 1];
               double d30 = ds2[i5 + 2] - ds2[i4 + 2];
               double d31 = ds2[i6] - ds2[i4];
               double d32 = ds2[i6 + 1] - ds2[i4 + 1];
               double d33 = ds2[i6 + 2] - ds2[i4 + 2];
               double d34 = d29 * d33 - d30 * d32;
               double d35 = d30 * d31 - d28 * d33;
               double d36 = d28 * d32 - d29 * d31;
               d25 = d18 * d34 + d21 * d35;
               d26 = d19 * d34 + d22 * d35 + d36;
               d27 = d20 * d34 + d23 * d35;
            }

            for (int i8 = 0; i8 < 4; i8++) {
               int i9 = BanknoteMesh.shapeIndex(i7, i8);
               int i10 = i9 / 4;
               double d42 = ds2[i9 * 3] + 0.20625 - 0.0125;
               double d43 = ds2[i9 * 3 + 1];
               double d44 = ds2[i9 * 3 + 2];
               double d45 = d18 * d42 + d21 * d43;
               double d46 = d19 * d42 + d22 * d43 + d44;
               double d47 = d20 * d42 + d23 * d43;
               fs[i] = (float)(d8 + (ds[0] * d45 + ds[1] * d46 + ds[2] * d47) * d5);
               fs[i + 1] = (float)(d9 + (ds[3] * d45 + ds[4] * d46 + ds[5] * d47) * d5);
               fs[i + 2] = (float)(d10 + (ds[6] * d45 + ds[7] * d46 + ds[8] * d47) * d5);
               fs[i + 3] = (float)BanknoteMesh.textureU(i7, i8);
               fs[i + 4] = (float)BanknoteMesh.textureV(i7, i8);
               double d48 = d25;
               double d49 = d26;
               double d50 = d27;
               if (!flag2) {
                  double d37 = i7 % 4 == 0 ? 1.0 : -1.0;
                  d48 = -d37 * ds4[i10] * d18;
                  d49 = d37 * (1.0 - ds4[i10] * d19);
                  d50 = -d37 * ds4[i10] * d20;
               }

               double d51 = ds[0] * d48 + ds[1] * d49 + ds[2] * d50;
               double d38 = ds[3] * d48 + ds[4] * d49 + ds[5] * d50;
               double d39 = ds[6] * d48 + ds[7] * d49 + ds[8] * d50;
               double d40 = Math.sqrt(d51 * d51 + d38 * d38 + d39 * d39);
               if (d40 < 1.0E-12) {
                  d51 = 0.0;
                  d38 = 1.0;
                  d39 = 0.0;
                  d40 = 1.0;
               }

               fs[i + 5] = (float)(d51 / d40);
               fs[i + 6] = (float)(d38 / d40);
               fs[i + 7] = (float)(d39 / d40);
               double d41 = Math.clamp(d42 / d13, 0.0, 1.0);
               fs[i + 8] = (float)((flag2 ? 0.9 : 0.8 + 0.2 * d41) * (1.0 - 0.03 * i2));
               i += 9;
            }
         }
      }

      return fs;
   }

   private static double cardX(int i11) {
      return (i11 * 0.5 - 1.0) * 0.20625 + 0.20625 - 0.0125;
   }

   static double[] cardOffset(double d52, double d53, double d54) {
      double d55 = Math.cos(d52);
      double d56 = Math.sin(d52);
      double d57 = Math.cos(d53);
      double d58 = Math.sin(d53);
      double d59 = Math.cos(d54);
      double d60 = Math.sin(d54);
      return new double[]{
         d59 * d57,
         d59 * d58 * d56 - d60 * d55,
         d59 * d58 * d55 + d60 * d56,
         d60 * d57,
         d60 * d58 * d56 + d59 * d55,
         d60 * d58 * d55 - d59 * d56,
         -d58,
         d57 * d56,
         d57 * d55
      };
   }
}
