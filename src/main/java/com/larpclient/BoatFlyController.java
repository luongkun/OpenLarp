package com.larpclient;

import net.minecraft.util.math.Vec3d;

public final class BoatFlyController {
   public static final double DOUBLE_VALUE = -0.03125;
   public static final int INT_VALUE = 80;
   public static final int INT_VALUE2 = 40;
   public static final int INT_VALUE3 = 2;
   public static final double DOUBLE_VALUE2 = 0.04;
   public static final double DOUBLE_VALUE3 = 0.02;
   private Vec3d vec3d = Vec3d.ZERO;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private double y;
   private boolean flag;

   public void tickGround(double d, boolean flag2) {
      this.intValue = !flag2 && !(d < -0.03125) ? this.intValue + 1 : 0;
   }

   public Vec3d steer(Vec3d vec, double d2, int i, int i2, double d3, double d4, boolean flag3) {
      Vec3d vec2 = new Vec3d(vec.x * d2, 0.0, vec.z * d2);
      if (i <= 0) {
         this.vec3d = vec2;
      } else {
         Vec3d vec3 = vec2.subtract(this.vec3d);
         double d5 = Math.max(d2, this.vec3d.length()) / i;
         double d7 = vec3.length();
         this.vec3d = d7 > d5 ? this.vec3d.add(vec3.multiply(d5 / d7)) : vec2;
      }

      double d8 = i2 != 0 ? i2 * d3 : -d4;
      if (i2 != 0) {
         this.y = 0.0;
      }

      if (!flag3) {
         this.intValue2 = 0;
         this.y = 0.0;
      } else if (this.intValue2 == 0 && this.intValue >= 40) {
         this.intValue2 = 2;
         this.intValue3++;
      }

      this.flag = this.intValue2 > 0;
      if (this.flag) {
         this.intValue2--;
         if (d8 > -0.04) {
            if (i2 == 0) {
               this.y += d8 + 0.04;
            }

            d8 = -0.04;
         }
      } else if (i2 == 0 && this.y > 0.0) {
         double d6 = Math.min(this.y, 0.02);
         this.y -= d6;
         d8 += d6;
      }

      return new Vec3d(this.vec3d.x, d8, this.vec3d.z);
   }

   public void resetVelocity() {
      this.vec3d = Vec3d.ZERO;
   }

   public Vec3d getVelocity() {
      return this.vec3d;
   }

   public int getGroundTicks() {
      return this.intValue;
   }

   public boolean isActive() {
      return this.flag;
   }

   public int getTicksAirborne() {
      return this.intValue3;
   }
}
