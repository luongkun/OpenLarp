package com.larpclient;

import java.awt.Color;

public final class ColorMath {
   public static int withAlpha(int i, double d) {
      return i & 16777215 | (int)(Math.clamp(d, 0.0, 1.0) * 255.0) << 24;
   }

   public static int fade(int i2, double d2) {
      return withAlpha(i2, (i2 >>> 24) / 255.0 * d2);
   }

   public static int lerpColor(int i3, int i4, double d3) {
      d3 = Math.clamp(d3, 0.0, 1.0);
      int i5 = 0;

      for (int i6 = 0; i6 <= 24; i6 += 8) {
         i5 |= (int)((i3 >>> i6 & 0xFF) * (1.0 - d3) + (i4 >>> i6 & 0xFF) * d3) << i6;
      }

      return i5;
   }

   public static int HSBtoRGB(float f, float f2, float f3) {
      return Color.HSBtoRGB(f, f2, f3);
   }
}
