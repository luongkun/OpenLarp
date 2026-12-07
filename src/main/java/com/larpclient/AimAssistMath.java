package com.larpclient;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class AimAssistMath {
   public static final long LONG_VALUE = 1500L;
   public static final long z = 150L;
   public static final double DOUBLE_VALUE = 0.5;
   public static final double DOUBLE_VALUE2 = 1.3;
   public static final double DOUBLE_VALUE3 = 0.05;

   public static boolean isWithinFov(double d, double d2, double d3, double d4) {
      return Double.isFinite(d) && Double.isFinite(d2) && d >= 0.0 && d2 >= 0.0 && d <= d3 && d2 <= d4;
   }

   public static <T> T pickTarget(List<AimAssistMath.Candidate<T>> list, T t, long l, T t2, double d5, double d6) {
      double d7 = d6 / 2.0;

      for (AimAssistMath.Candidate candidate : list) {
         if (candidate.entity == t && l >= 0L && l <= 1500L && isWithinFov(candidate.distance, candidate.angle, d5, d7)) {
            return t;
         }
      }

      for (AimAssistMath.Candidate candidate3 : list) {
         if (candidate3.entity == t2 && isWithinFov(candidate3.distance, candidate3.angle, d5 + 0.5, d7 * 1.3)) {
            return t2;
         }
      }

      Object obj = null;
      double d8 = d7;

      for (AimAssistMath.Candidate candidate2 : list) {
         if (isWithinFov(candidate2.distance, candidate2.angle, d5, d8)) {
            obj = candidate2.entity;
            d8 = candidate2.angle;
         }
      }

      return (T)obj;
   }

   public static Box shrinkHitbox(Box box) {
      return box.contract(box.getLengthX() * 0.25, box.getLengthY() * 0.1, box.getLengthX() * 0.25);
   }

   public static Vec3d closestPointOnBox(Vec3d vec, Box box2) {
      return new Vec3d(Math.clamp(vec.x, box2.minX, box2.maxX), Math.clamp(vec.y, box2.minY, box2.maxY), Math.clamp(vec.z, box2.minZ, box2.maxZ));
   }

   public static float[] stepTowards(float f, float f2, double d9, double d10) {
      return new float[]{f + (float)d9 * 0.15F, Math.clamp(f2 + (float)d10 * 0.15F, -90.0F, 90.0F)};
   }

   public static Vec3d aimPointOnBox(Vec3d vec2, Vec3d vec3, Box box3, double d11) {
      if (box3.contains(vec2)) {
         return vec2;
      } else {
         Optional<Vec3d> optional = box3.raycast(vec2, vec2.add(vec3.multiply(d11 + 1.0)));
         return optional.orElseGet(() -> closestPointOnBox(vec2.add(vec3.multiply(vec2.distanceTo(box3.getCenter()))), box3));
      }
   }

   public static float[] aimAnglesToBox(Vec3d vec4, Vec3d vec5, Box box4, double d12) {
      if (!box4.contains(vec4) && !box4.raycast(vec4, vec4.add(vec5.multiply(d12 + 1.0))).isPresent()) {
         Vec3d vec6 = aimPointOnBox(vec4, vec5, box4, d12).subtract(vec4);
         return new float[]{
            (float)AimSmoothing.wrapDegrees(Math.toDegrees(Math.atan2(vec6.z, vec6.x)) - 90.0),
            (float)Math.clamp(-Math.toDegrees(Math.atan2(vec6.y, Math.hypot(vec6.x, vec6.z))), -90.0, 90.0)
         };
      } else {
         return null;
      }
   }

   public static double angularDistance(float f3, float f4, float[] fs) {
      return fs == null ? 0.0 : Math.hypot(AimSmoothing.wrapDegrees(fs[0] - f3), fs[1] - f4);
   }

   public static double sensitivityFactor(double d13, boolean flag2, boolean flag3) {
      double d14 = d13 * 0.6F + 0.2F;
      return d14 * d14 * d14 * (flag2 && flag3 ? 1 : 8);
   }

   private AimAssistMath() {
   }

   public record Candidate<T>(T entity, double distance, double angle) {
   }

   public record Delta(double yaw, double pitch) {
      public static final AimAssistMath.Delta STILL = new AimAssistMath.Delta(0.0, 0.0);
   }

   public static final class Tracker {
      private double doubleValue;
      private double doubleValue2;
      private double y;
      private double doubleValue3;
      private long longValue;
      private long longValue2;
      private long longValue3;
      private boolean flag;

      public AimAssistMath.Delta computeStep(
         double d15, double d16, double d17, double d18, boolean flag4, boolean flag5, double d19, double d20, double d21, double d22, long l2
      ) {
         if (Double.isFinite(d15)
            && Double.isFinite(d16)
            && Double.isFinite(d19)
            && !(d19 < 0.0)
            && Double.isFinite(d22)
            && !(d22 <= 0.0)
            && Double.isFinite(d17)
            && Double.isFinite(d18)
            && Double.isFinite(d20)
            && !(d20 <= 0.0)
            && Double.isFinite(d21)
            && !(d21 <= 0.0)) {
            if (d15 != 0.0 || d16 != 0.0) {
               this.longValue = l2;
               this.flag = true;
            }

            if (d15 != 0.0) {
               this.y = Math.signum(d15);
               this.longValue2 = l2;
            } else if (this.y != 0.0 && (l2 < this.longValue2 || l2 - this.longValue2 > 150L)) {
               this.y = 0.0;
               this.doubleValue = 0.0;
            }

            if (d16 != 0.0) {
               this.doubleValue3 = Math.signum(d16);
               this.longValue3 = l2;
            } else if (this.doubleValue3 != 0.0 && (l2 < this.longValue3 || l2 - this.longValue3 > 150L)) {
               this.doubleValue3 = 0.0;
               this.doubleValue2 = 0.0;
            }

            if (flag4 && this.flag && l2 >= this.longValue && l2 - this.longValue <= 150L) {
               double d23 = Math.min(d19, 0.05);
               double d24 = d20 * d21 * d23;
               double d25 = -Math.expm1(-12.0 * d23);
               double d26 = (float)d22 * 0.15F;
               double d27 = AimSmoothing.wrapDegrees(d17);
               if (this.y * d27 < 0.0) {
                  d27 = 0.0;
               }

               double d28 = flag5 && this.doubleValue3 * d18 >= 0.0 ? d18 : 0.0;
               if (d27 == 0.0 || this.doubleValue * d27 < 0.0) {
                  this.doubleValue = 0.0;
               }

               if (d28 == 0.0 || this.doubleValue2 * d28 < 0.0) {
                  this.doubleValue2 = 0.0;
               }

               this.doubleValue = this.doubleValue + Math.clamp(d27 * d25, -d24, d24) / d26;
               this.doubleValue2 = this.doubleValue2 + Math.clamp(d28 * d25 * 0.6, -d24, d24) / d26;
               long l3 = (long)this.doubleValue;
               long l4 = (long)this.doubleValue2;
               this.doubleValue -= l3;
               this.doubleValue2 -= l4;
               return new AimAssistMath.Delta(l3 * d22, l4 * d22);
            } else {
               this.resetVelocity();
               this.y = this.doubleValue3 = 0.0;
               return AimAssistMath.Delta.STILL;
            }
         } else {
            this.reset();
            return AimAssistMath.Delta.STILL;
         }
      }

      public void resetVelocity() {
         this.doubleValue = this.doubleValue2 = 0.0;
      }

      public void reset() {
         this.resetVelocity();
         this.y = this.doubleValue3 = 0.0;
         this.longValue = 0L;
         this.longValue2 = this.longValue3 = 0L;
         this.flag = false;
      }

      public double getYawVelocity() {
         return this.doubleValue;
      }

      public double getPitchVelocity() {
         return this.doubleValue2;
      }

      public boolean isRecentlyActive(long l5) {
         return this.flag && l5 >= this.longValue && l5 - this.longValue <= 150L;
      }

      public boolean isSettled(double d29, double d30, boolean flag6) {
         int i = d29 != 0.0 ? 1 : 0;
         int i2 = flag6 && d30 != 0.0 ? 1 : 0;
         return (i != 0 || i2 != 0) && (i == 0 || !(this.y * d29 >= 0.0)) && (i2 == 0 || !(this.doubleValue3 * d30 >= 0.0));
      }
   }
}
