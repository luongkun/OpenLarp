package com.larpclient;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class ProjectileMath {
   public static ProjectileMath.State launch(Vec3d vec, float f, float f2) {
      double d = Math.toRadians(f);
      Vec3d vec2 = new Vec3d(-Math.sin(d), 0.0, Math.cos(d));
      Vec3d vec3 = new Vec3d(vec2.x, Math.clamp(-Math.tan(Math.toRadians(f2)), -5.0, 5.0), vec2.z);
      return new ProjectileMath.State(vec.add(vec2.multiply(0.3)), vec3.multiply(0.6 / vec3.length() + 0.5));
   }

   public static double hitDistance(Vec3d vec4, Vec3d vec5, Box box) {
      return box.contains(vec4) ? 0.0 : box.raycast(vec4, vec5).map(vec4::squaredDistanceTo).orElse(Double.POSITIVE_INFINITY);
   }

   public static double chargeFactor(int i) {
      return Math.clamp((i - 1) / 20.0, 0.0, 0.3);
   }

   public static Vec3d scaleTo(Vec3d vec6, int i2) {
      double d2 = vec6.length();
      return vec6.multiply((d2 > 0.6 ? 0.6 / d2 : 1.0) * Math.min(i2, 6));
   }

   public static boolean isInRange(double d3, double d4, double d5) {
      return Double.isFinite(d3) && d3 > d4 + 0.75 && d3 <= d5;
   }

   public static boolean isMovingToward(Vec3d vec7, Vec3d vec8) {
      return vec7.multiply(1.0, 0.0, 1.0).normalize().dotProduct(vec8.multiply(1.0, 0.0, 1.0)) < -0.02;
   }

   private ProjectileMath() {
   }

   public record State(Vec3d position, Vec3d velocity) {
      public Vec3d collisionEnd() {
         return this.position.add(this.velocity);
      }

      public ProjectileMath.State next() {
         Vec3d vec9 = this.velocity.add(0.0, -0.03, 0.0);
         return new ProjectileMath.State(this.position.add(vec9), vec9.multiply(0.92));
      }
   }
}
