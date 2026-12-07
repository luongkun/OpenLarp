package com.larpclient;

import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class KillAnimationLimbs {
   public static final double DOUBLE_VALUE = 1.7;
   public static final double DOUBLE_VALUE2 = 0.85;
   public static final double DOUBLE_VALUE3 = 1.85;
   public static final double DOUBLE_VALUE4 = 1.02;
   public static final KillAnimationLimbs.Basis BASIS = new KillAnimationLimbs.Basis(
      new Vec3d(1.0, 0.0, 0.0), new Vec3d(0.0, 1.0, 0.0), new Vec3d(0.0, 0.0, 1.0)
   );

   public static double swingProgress(double d) {
      return KillAnimation.ease((d - 0.85) / 1.0);
   }

   public static Vec3d bodyCenter(KillAnimation killAnimation, double d2) {
      double d3 = Math.sin(Math.max(0.0, d2 - 1.85) * 2.4) * 0.045;
      return killAnimation.vec3d.add(0.0, 2.75 + d3, 0.0);
   }

   public static KillAnimationLimbs.Basis basis(Vec3d vec, Vec3d vec2, Vec3d vec3, Vec3d vec4) {
      Vec3d vec5 = vec2.subtract(vec);
      if (vec5.lengthSquared() < 1.0E-10) {
         vec5 = vec3.crossProduct(vec4);
      }

      if (vec5.lengthSquared() < 1.0E-10) {
         vec5 = BASIS.normal;
      }

      vec5 = vec5.normalize();
      Vec3d vec6 = vec3.subtract(vec5.multiply(vec3.dotProduct(vec5)));
      if (vec6.lengthSquared() < 1.0E-10) {
         vec6 = vec4.crossProduct(vec5);
      }

      if (vec6.lengthSquared() < 1.0E-10) {
         Vec3d vec7 = Math.abs(vec5.y) < 0.9 ? new Vec3d(0.0, 1.0, 0.0) : new Vec3d(0.0, 0.0, 1.0);
         vec6 = vec7.crossProduct(vec5);
      }

      vec6 = vec6.normalize();
      return new KillAnimationLimbs.Basis(vec6, vec5.crossProduct(vec6).normalize(), vec5);
   }

   public static KillAnimationLimbs.LimbSegment limbSegment(KillAnimation killAnimation2, double d4, KillAnimationLimbs.Basis basis2, int i) {
      ShockwaveEdgeTracer.Edge edge = SahurSkeleton.EDGES.get(i);
      Vec3d vec8 = bodyCenter(killAnimation2, d4).add(basis2.normal.multiply(i < 3 ? 0.035 : -0.035));
      return new KillAnimationLimbs.LimbSegment(toWorld(vec8, basis2, edge.from()), toWorld(vec8, basis2, edge.to()));
   }

   private static Vec3d toWorld(Vec3d vec9, KillAnimationLimbs.Basis basis3, Vec3d vec10) {
      return vec9.add(basis3.right.multiply(vec10.x * 1.02)).add(basis3.up.multiply(-vec10.z * 1.02));
   }

   private static Quaternionf basisRotation(KillAnimationLimbs.Basis basis4) {
      Vec3d vec11 = basis4.right.multiply(-1.0);
      Vec3d vec12 = basis4.up;
      Vec3d vec13 = basis4.normal.multiply(-1.0);
      return new Quaternionf()
         .setFromNormalized(
            new Matrix3f()
               .setColumn(0, new Vector3f((float)vec11.x, (float)vec11.y, (float)vec11.z))
               .setColumn(1, new Vector3f((float)vec12.x, (float)vec12.y, (float)vec12.z))
               .setColumn(2, new Vector3f((float)vec13.x, (float)vec13.y, (float)vec13.z))
         );
   }

   public static KillAnimation.LimbPose limbPose(KillAnimation killAnimation3, int i2, double d5, KillAnimationLimbs.Basis basis5) {
      double d6 = swingProgress(d5);
      double d7 = 1.7 * KillAnimation.ease(d5 / 0.85);
      double d8 = KillAnimation.limbOffset(i2, killAnimation3.flag) / 16.0 * 0.9375;
      double d9 = (24.0 - KillAnimation.DOUBLES[i2][1]) / 16.0 * 0.9375;
      Vec3d vec14 = killAnimation3.vec3d.add(0.0, 1.05 + d7, 0.0).add(basis5.right.multiply(d8)).add(basis5.up.multiply(d9 - 1.05));
      KillAnimationLimbs.LimbSegment limbSegment2 = limbSegment(killAnimation3, d5, basis5, i2);
      double d10 = i2 < 2 ? 0.5 : (killAnimation3.flag && (i2 == 2 || i2 == 3) ? 0.1875 : 0.25);
      double d11 = i2 == 0 ? 0.5 : 0.75;
      double d12 = i2 == 0 ? 0.5 : 0.25;
      double d13 = i2 == 1 ? 0.22 : 0.18;
      Vec3d vec15 = new Vec3d(d13 / (d10 * 0.9375), limbSegment2.length() / (d11 * 0.9375), 0.14 / (d12 * 0.9375));
      ShockwaveEdgeTracer.Edge edge2 = SahurSkeleton.EDGES.get(i2);
      Vec3d vec16 = edge2.to().subtract(edge2.from()).normalize();
      double d14 = Math.atan2(-vec16.x, vec16.z);
      Quaternionf rotation = basisRotation(basis5).rotateZ((float)(d14 * d6));
      Vec3d vec17 = vec14.lerp(limbSegment2.center(), d6).add(basis5.normal.multiply(Math.sin(d6 * Math.PI) * 0.18 * (i2 < 3 ? 1 : -1)));
      double d15 = KillAnimation.ease((4.6 - d5) / 0.75);
      return new KillAnimation.LimbPose(vec17, 0.0, 0.0, 0.0, 1.0, d15, 0.0, false, rotation, new Vec3d(1.0, 1.0, 1.0).lerp(vec15, d6));
   }

   private KillAnimationLimbs() {
   }

   public record Basis(Vec3d right, Vec3d up, Vec3d normal) {
   }

   public record LimbSegment(Vec3d from, Vec3d to) {
      public Vec3d center() {
         return this.from.lerp(this.to, 0.5);
      }

      public Vec3d tangent() {
         return this.to.subtract(this.from).normalize();
      }

      public double length() {
         return this.from.distanceTo(this.to);
      }
   }
}
