package com.larpclient;

import net.minecraft.client.util.Window;
import org.joml.Matrix3x2f;

record GuiScaleLayout(int width, int height, float scale) {
   static final int MIN_WIDTH = 640;
   static final int MIN_HEIGHT = 360;
   static final int PAIRED_WIDTH = 766;
   static final double MIN_PAIRED_UNIT = 1.5;

   static GuiScaleLayout from(Window window) {
      return from(window, 1.0);
   }

   static GuiScaleLayout from(Window window2, double d) {
      return calculate(window2.getFramebufferWidth(), window2.getFramebufferHeight(), window2.getScaleFactor(), window2.calculateScaleFactor(2, false), d);
   }

   static GuiScaleLayout calculate(int i, int i2, int i3, int i4) {
      return new GuiScaleLayout(Math.max(1, Math.ceilDiv(i, i4)), Math.max(1, Math.ceilDiv(i2, i4)), (float)i4 / i3);
   }

   static GuiScaleLayout calculate(int i5, int i6, int i7, int i8, double d2) {
      if (d2 != 1.0 && Double.isFinite(d2)) {
         double d3 = Math.max((double)i8, Math.min(i5 / 640.0, i6 / 360.0));
         double d4 = Math.min(i8 * d2, d3);
         return new GuiScaleLayout(Math.max(1, (int)Math.ceil(i5 / d4)), Math.max(1, (int)Math.ceil(i6 / d4)), (float)(d4 / i7));
      } else {
         return calculate(i5, i6, i7, i8);
      }
   }

   static GuiScaleLayout paired(Window window3, double d5) {
      return paired(from(window3, d5), window3.getFramebufferWidth(), window3.getFramebufferHeight(), window3.getScaleFactor());
   }

   static GuiScaleLayout paired(GuiScaleLayout guiScaleLayout, int i9, int i10, int i11) {
      if (guiScaleLayout.width() >= 766) {
         return guiScaleLayout;
      } else {
         double d6 = i9 / 766.0;
         return !(d6 < 1.5) && !(d6 >= guiScaleLayout.scale() * i11)
            ? new GuiScaleLayout(766, Math.max(1, (int)Math.ceil(i10 / d6)), (float)(d6 / i11))
            : guiScaleLayout;
      }
   }

   Matrix3x2f transform() {
      return new Matrix3x2f().scaling(this.scale);
   }
}
