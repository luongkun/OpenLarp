package com.larpclient;

import org.joml.Matrix3x2f;

public final class MenuPopupAnimation {
   private MenuPopupAnimation() {
   }

   public static double progress(double d, double d2, double d3, boolean flag) {
      return flag ? AnimatedValue.Easing.CUBIC_OUT.apply((d - d2) / d3) : 1.0;
   }

   public static MenuPopupAnimation.PopupFrame frame(double d4, double d5, double d6, boolean flag2, boolean flag3) {
      if (!flag2) {
         return new MenuPopupAnimation.PopupFrame(1.0, 0.0);
      } else {
         double d7 = Math.clamp(d4, 0.0, 1.0);
         double d8 = Math.clamp(d5, 0.0, 1.0);
         return new MenuPopupAnimation.PopupFrame(flag3 ? 1.0 + 0.035 * d7 - 0.025 * d8 : 1.0 - 0.015 * d8, d6 - (flag3 ? 2.5 * d7 : 0.0) + d8);
      }
   }

   public record PopupFrame(double scale, double offsetY) {
      public static final MenuPopupAnimation.PopupFrame REST = new MenuPopupAnimation.PopupFrame(1.0, 0.0);

      public double localX(double d9, double d10) {
         return d10 + (d9 - d10) / this.scale;
      }

      public double localY(double d11, double d12) {
         return d12 + (d11 - d12 - this.offsetY) / this.scale;
      }

      public double screenX(double d13, double d14) {
         return d14 + (d13 - d14) * this.scale;
      }

      public double screenY(double d15, double d16) {
         return d16 + (d15 - d16) * this.scale + this.offsetY;
      }

      public Matrix3x2f matrix(double d17, double d18) {
         return new Matrix3x2f().translate((float)d17, (float)(d18 + this.offsetY)).scale((float)this.scale).translate((float)(-d17), (float)(-d18));
      }
   }
}
