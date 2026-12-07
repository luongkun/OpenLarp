package com.larpclient;

public record ArtworkDimensions(float u, float v, int width, int height) {
   public static ArtworkDimensions cover(int i, int i2) {
      return cover(i, i2, 1.0, 0.0, 0.0);
   }

   public static ArtworkDimensions cover(int i3, int i4, double d, double d2, double d3) {
      return cover(i3, i4, 1672, 941, d, d2, d3);
   }

   public static ArtworkDimensions cover(int i5, int i6, int i7, int i8, double d4, double d5, double d6) {
      if (i7 > 0 && i8 > 0) {
         double d7 = Math.max((double)Math.max(1, i5) / i7, (double)Math.max(1, i6) / i8);
         double d8 = d7 * Math.clamp(Double.isFinite(d4) ? d4 : 1.0, 1.0, 1.1);
         int i9 = Math.min(i7, Math.max(1, (int)Math.round(i5 / d8)));
         int i10 = Math.min(i8, Math.max(1, (int)Math.round(i6 / d8)));
         double d9 = Math.min((i7 - i9) / 2.0, Math.max(0.0, (i5 / d7 - i9) / 2.0));
         double d10 = Math.min((i8 - i10) / 2.0, Math.max(0.0, (i6 / d7 - i10) / 2.0));
         double d11 = Double.isFinite(d5) ? Math.clamp(d5, -1.0, 1.0) : 0.0;
         double d12 = Double.isFinite(d6) ? Math.clamp(d6, -1.0, 1.0) : 0.0;
         return new ArtworkDimensions((float)((i7 - i9) / 2.0 - d11 * d9), (float)((i8 - i10) / 2.0 - d12 * d10), i9, i10);
      } else {
         throw new IllegalArgumentException("Invalid artwork dimensions");
      }
   }
}
