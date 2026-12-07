package com.larpclient;

import java.util.List;
import java.util.Optional;
import net.minecraft.item.BowItem;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class MinecartMath {
   public static final double DOUBLE_VALUE = 4.0;
   public static final double DOUBLE_VALUE2 = 1.0;
   public static final double DOUBLE_VALUE3 = 0.1;

   public static double arrowSpeed(int i) {
      return BowItem.getPullProgress(Math.max(0, i)) * 3.0F;
   }

   public static double flightTime(double d, double d2) {
      return Double.isFinite(d) && Double.isFinite(d2) ? 4.0 + 1.0 * Math.clamp(d2, 0.0, 1.0) * 1.5 * Math.min(Math.max(0.0, d), 5.0) : 4.0;
   }

   public static double[] launchAngles(double d3) {
      return new double[]{flightTime(d3, 0.0), flightTime(d3, 0.5), flightTime(d3, 1.0)};
   }

   public static double averagePull(float[] fs) {
      return (fs[0] + 4.0F * fs[1] + fs[2]) / 6.0F;
   }

   public static boolean isClearShot(Vec3d vec, Vec3d vec2, Box box, List<Box> list) {
      if (box.contains(vec)) {
         return false;
      } else {
         Optional optional = box.raycast(vec, vec2);
         if (optional.isEmpty()) {
            return false;
         } else {
            double d4 = vec.squaredDistanceTo((Vec3d)optional.get());

            for (Box box2 : list) {
               if (box2.contains(vec)) {
                  return false;
               }

               Optional optional2 = box2.raycast(vec, vec2);
               if (optional2.isPresent() && vec.squaredDistanceTo((Vec3d)optional2.get()) <= d4) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   private MinecartMath() {
   }
}
