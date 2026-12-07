package com.larpclient;

public record ThemePalette(int background, int title, int subtitle, int accent, boolean light) {
   private static double luminance(int i) {
      double d = 0.0;

      for (int i2 = 0; i2 < 3; i2++) {
         double d2 = (i >>> 16 - i2 * 8 & 0xFF) / 255.0;
         d += (d2 <= 0.04045 ? d2 / 12.92 : Math.pow((d2 + 0.055) / 1.055, 2.4)) * (i2 == 0 ? 0.2126 : (i2 == 1 ? 0.7152 : 0.0722));
      }

      return d;
   }

   public static double contrast(int i3, int i4) {
      double d3 = luminance(i3);
      double d4 = luminance(i4);
      return (Math.max(d3, d4) + 0.05) / (Math.min(d3, d4) + 0.05);
   }

   public static int controlInk(int i5) {
      return contrast(-1, i5) > contrast(-15132391, i5) ? -1 : -15132391;
   }

   public static ThemePalette atAsMi(double d5, double d6, int i6) {
      int i7 = ColorMath.lerpColor(GuiTheme.intValue4, GuiTheme.intValue5, Math.clamp(d6, 0.0, 1.0)) | 0xFF000000;
      return new ThemePalette(i7, GuiTheme.intValue6, GuiTheme.intValue7, readableAccent(i6, i7), controlInk(i7) == -15132391);
   }

   public static int readableAccent(int i8, int i9) {
      int i10 = i8 | 0xFF000000;
      if (contrast(i10, i9) >= 3.0) {
         return i10;
      } else {
         for (int i11 = 1; i11 <= 20; i11++) {
            int i12 = ColorMath.lerpColor(i10, GuiTheme.intValue6, i11 / 20.0);
            if (contrast(i12, i9) >= 3.0) {
               return i12;
            }
         }

         return GuiTheme.intValue6;
      }
   }
}
