package com.larpclient.module;

import net.minecraft.util.math.MathHelper;

public final class RotationFilter {
   private float floatValue;
   private float floatValue2;
   private float floatValue3 = Float.NaN;

   public RotationAngles filter(RotationAngles rotationAngles, RotationAngles rotationAngles2) {
      if (rotationAngles != null && rotationAngles2 != null) {
         float f = RotationMath.snap(rotationAngles.yaw, rotationAngles2.yaw) - rotationAngles.yaw;
         float f2 = rotationAngles2.pitch - rotationAngles.pitch;
         float f3 = RotationMath.gcd();
         if (Float.isFinite(f3) && !(f3 <= 1.0E-5F)) {
            if (!Float.isFinite(this.floatValue3) || Math.abs(this.floatValue3 - f3) > 1.0E-5F) {
               this.floatValue = 0.0F;
               this.floatValue2 = 0.0F;
               this.floatValue3 = f3;
            }

            float f4 = this.limitAxis(f, f3);
            float f5 = this.smoothAxis(f2, f3);
            float f6 = rotationAngles.pitch + f5;
            float f7 = MathHelper.clamp(f6, -90.0F, 90.0F);
            if (f7 != f6) {
               this.floatValue2 = 0.0F;
            }

            return new RotationAngles(rotationAngles.yaw + f4, f7);
         } else {
            this.reset();
            return new RotationAngles(rotationAngles.yaw + finiteOrZero(f), MathHelper.clamp(rotationAngles.pitch + finiteOrZero(f2), -90.0F, 90.0F));
         }
      } else {
         return rotationAngles2 != null ? rotationAngles2 : rotationAngles;
      }
   }

   private float limitAxis(float f8, float f9) {
      if (!Float.isFinite(f8)) {
         this.floatValue = 0.0F;
         return 0.0F;
      } else {
         float f10 = f8 + this.floatValue;
         float f11 = Math.round(f10 / f9) * f9;
         this.floatValue = f10 - f11;
         return f11;
      }
   }

   private float smoothAxis(float f12, float f13) {
      if (!Float.isFinite(f12)) {
         this.floatValue2 = 0.0F;
         return 0.0F;
      } else {
         float f14 = f12 + this.floatValue2;
         float f15 = Math.round(f14 / f13) * f13;
         this.floatValue2 = f14 - f15;
         return f15;
      }
   }

   private static float finiteOrZero(float f16) {
      return Float.isFinite(f16) ? f16 : 0.0F;
   }

   public void reset() {
      this.floatValue = 0.0F;
      this.floatValue2 = 0.0F;
      this.floatValue3 = Float.NaN;
   }
}
