package com.larpclient;

import net.minecraft.util.math.MathHelper;

public final class RotationSmoother {
   private float floatValue;
   private float floatValue2;
   private int intValue = Integer.MIN_VALUE;
   private float[] floats;

   public void reset() {
      this.floatValue = this.floatValue2 = 0.0F;
      this.intValue = Integer.MIN_VALUE;
      this.floats = null;
   }

   public float[] smooth(int i, float f, float f2, float f3, float f4, double d) {
      if (i == this.intValue && this.floats != null) {
         return (float[])this.floats.clone();
      } else {
         if (i - this.intValue != 1) {
            this.floatValue = this.floatValue2 = 0.0F;
         }

         this.intValue = i;
         float f5 = (float)Math.clamp(d, 30.0, 360.0) / 20.0F;
         float f6 = f5 / 4.0F;
         float f7 = MathHelper.wrapDegrees(f3 - f);
         float f8 = MathHelper.clamp(f4, -90.0F, 90.0F) - f2;
         double d2 = Math.hypot(f7, f8);
         double d3 = Math.sqrt(f6 * f6 + 2.0F * f6 * d2) - f6;
         double d4 = Math.min((double)f5, d3);
         float f9 = d2 < 1.0E-9 ? 0.0F : (float)(d4 / d2);
         this.floatValue = clampStep(this.floatValue, f7 * f9, f6);
         this.floatValue2 = clampStep(this.floatValue2, f8 * f9, f6);
         double d5 = Math.hypot(this.floatValue, this.floatValue2);
         if (d5 > f5) {
            this.floatValue = (float)(this.floatValue * (f5 / d5));
            this.floatValue2 = (float)(this.floatValue2 * (f5 / d5));
         }

         float f10 = softStep(f7, this.floatValue);
         float f11 = softStep(f8, this.floatValue2);
         if (f10 != this.floatValue) {
            this.floatValue = f10;
         }

         if (f11 != this.floatValue2) {
            this.floatValue2 = f11;
         }

         this.floats = new float[]{f + f10, MathHelper.clamp(f2 + f11, -90.0F, 90.0F)};
         return (float[])this.floats.clone();
      }
   }

   private static float clampStep(float f12, float f13, float f14) {
      return f12 + MathHelper.clamp(f13 - f12, -f14, f14);
   }

   private static float softStep(float f15, float f16) {
      if (f15 == 0.0F) {
         return 0.0F;
      } else {
         return Math.signum(f15) == Math.signum(f16) && Math.abs(f16) > Math.abs(f15) ? f15 : f16;
      }
   }
}
