package com.larpclient;

import net.minecraft.util.math.Vec3d;

public final class WindChargeSolver {
   public static final double DOUBLE_VALUE = 1.5;
   public static final double DOUBLE_VALUE2 = 1.2;
   public static final double DOUBLE_VALUE3 = 2.4;
   public static final double DOUBLE_VALUE4 = 1.22;
   public static final double DOUBLE_VALUE5 = 0.25;
   public static final double DOUBLE_VALUE6 = 0.42;
   public static final double DOUBLE_VALUE7 = 0.08;
   public static final double DOUBLE_VALUE8 = 0.98;
   public static final int INT_VALUE = 6;
   public static final double DOUBLE_VALUE9 = 0.3;

   public static Vec3d burstVector(Vec3d vec, double d, Vec3d vec2) {
      double d2 = vec.distanceTo(vec2) / 2.4;
      if (d2 > 1.0) {
         return Vec3d.ZERO;
      } else {
         Vec3d vec3 = vec.add(0.0, d, 0.0).subtract(vec2);
         return vec3.lengthSquared() < 1.0E-12 ? Vec3d.ZERO : vec3.normalize().multiply((1.0 - d2) * 1.22);
      }
   }

   public static WindChargeSolver.LaunchPlan traceLaunch(Vec3d vec4, Vec3d vec5, Vec3d vec6, WindChargeSolver.Raycaster raycaster) {
      Vec3d vec7 = vec5.normalize().multiply(1.5).add(vec6);
      Vec3d vec8 = vec4;

      for (int i = 1; i <= 6; i++) {
         Vec3d vec9 = vec8.add(vec7);
         WindChargeSolver.Hit hit = raycaster.cast(vec8, vec9);
         if (hit != null) {
            return new WindChargeSolver.LaunchPlan(0.0F, 0.0F, i, hit.point().add(hit.normal().multiply(0.25)), Vec3d.ZERO);
         }

         vec8 = vec9;
      }

      return null;
   }

   public static Vec3d predictPosition(Vec3d vec10, Vec3d vec11, boolean flag, boolean flag2, int i2) {
      double d3 = vec10.y;
      double d4 = flag2 && flag ? 0.42 : (flag ? 0.0 : vec11.y);

      for (int i3 = 0; i3 < i2; i3++) {
         d3 += d4;
         d4 = (d4 - 0.08) * 0.98;
         if (flag && !flag2) {
            d3 = vec10.y;
            d4 = 0.0;
         }
      }

      return new Vec3d(vec10.x + vec11.x * i2, d3, vec10.z + vec11.z * i2);
   }

   public static WindChargeSolver.LaunchPlan bestLaunch(
      Vec3d vec12, double d5, Vec3d vec13, boolean flag3, boolean flag4, float f, boolean flag5, WindChargeSolver.Raycaster raycaster2
   ) {
      Vec3d vec14 = vec12.add(0.0, d5, 0.0);
      Vec3d vec15 = flag3 ? new Vec3d(vec13.x, 0.0, vec13.z) : vec13;
      Vec3d vec16 = Vec3d.fromPolar(0.0F, f);
      WindChargeSolver.LaunchPlan launchPlan = null;
      double d6 = Double.NEGATIVE_INFINITY;
      float f2 = flag5 ? f + 180.0F : f;

      for (int i4 = flag5 ? 40 : 90; i4 <= 90; i4++) {
         Vec3d vec17 = Vec3d.fromPolar(i4, f2);
         WindChargeSolver.LaunchPlan launchPlan2 = traceLaunch(vec14, vec17, vec15, raycaster2);
         if (launchPlan2 != null) {
            Vec3d vec18 = predictPosition(vec12, vec13, flag3, flag4, launchPlan2.ticks());
            Vec3d vec19 = burstVector(vec18, d5, launchPlan2.burst());
            double d7 = vec19.x * vec16.x + vec19.z * vec16.z;
            double d8 = flag5 ? (vec19.y >= 0.15 ? d7 + 0.25 * vec19.y : Double.NEGATIVE_INFINITY) : vec19.y;
            if (vec19.length() >= 0.3 && d8 > d6) {
               d6 = d8;
               launchPlan = new WindChargeSolver.LaunchPlan(f2, i4, launchPlan2.ticks(), launchPlan2.burst(), vec19);
            }
         }
      }

      return launchPlan;
   }

   public static int flightTicks(int i5, int i6, int i7) {
      int i8 = i7 > 0 ? i7 : i5 + 1 + Math.max(0, i6);
      return Math.max(0, i8 - 2);
   }

   public static double airDrag(double d9) {
      double d10 = 0.0;

      for (int i9 = 0; i9 < 200 && d9 > 0.0; i9++) {
         d10 += d9;
         d9 = (d9 - 0.08) * 0.98;
      }

      return d10;
   }

   private WindChargeSolver() {
   }

   public record Hit(Vec3d point, Vec3d normal) {
   }

   public record LaunchPlan(float yaw, float pitch, int ticks, Vec3d burst, Vec3d push) {
   }

   public interface Raycaster {
      WindChargeSolver.Hit cast(Vec3d var1, Vec3d var2);
   }
}
