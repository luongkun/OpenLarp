package com.larpclient;

import org.joml.Matrix4d;
import org.joml.Matrix4fc;
import org.joml.Vector3d;

public final class WorldMenuCamera {
   public static final double z = 70.0;

   private WorldMenuCamera() {
   }

   public static WorldMenuCamera.View view(double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = Math.clamp(d5, -70.0, 70.0);
      double[] ds = new WorldMenuCamera.View(0.0, 0.0, 0.0, d4, d7).forward();
      return new WorldMenuCamera.View(d + ds[0] * d6, d2 + ds[1] * d6, d3 + ds[2] * d6, d4, d7);
   }

   public static WorldMenuCamera.View lookingAt(double d8, double d9, double d10, double d11, double d12, double d13) {
      double d14 = d8 - d11;
      double d15 = d9 - d12;
      double d16 = d10 - d13;
      double d17 = Math.toDegrees(Math.atan2(-d14, d16));
      double d18 = Math.toDegrees(Math.atan2(-d15, Math.hypot(d14, d16)));
      return new WorldMenuCamera.View(d8, d9, d10, d17, Math.clamp(d18, -70.0, 70.0));
   }

   public static WorldMenuCamera.View viewFrom(double d19, double d20, double d21, double[] ds2, double d22, double d23, double d24) {
      double d25 = d19 + ds2[0] * d22;
      double d26 = d20 + ds2[1] * d22;
      double d27 = d21 + ds2[2] * d22;
      WorldMenuCamera.View view2 = lookingAt(d25, d26, d27, d19, d20, d21);

      for (int i = 0; i < 5; i++) {
         double[] ds3 = view2.point(d23, d24);
         view2 = lookingAt(d25 - (ds3[0] - view2.x), d26 - (ds3[1] - view2.y), d27 - (ds3[2] - view2.z), d19, d20, d21);
      }

      double[] ds4 = view2.point(d23, d24);
      return new WorldMenuCamera.View(d25 - (ds4[0] - view2.x), d26 - (ds4[1] - view2.y), d27 - (ds4[2] - view2.z), view2.yaw, view2.pitch);
   }

   public static GuiWarp.CurvedWarp warp(
      WorldMenuCamera.View view3, double d28, double d29, double d30, double d31, double d32, double d33, Matrix4fc matrix4fc, double d34, double d35
   ) {
      double[] ds5 = view3.right();
      double[] ds6 = view3.upAsDoubleArray2();
      double d36 = ds5[0] * d28;
      double d37 = ds5[1] * d28;
      double d38 = ds5[2] * d28;
      double d39 = -ds6[0] * d28;
      double d40 = -ds6[1] * d28;
      double d41 = -ds6[2] * d28;
      double d42 = view3.x - d31 - d36 * d29 - d39 * d30;
      double d43 = view3.y - d32 - d37 * d29 - d40 * d30;
      double d44 = view3.z - d33 - d38 * d29 - d41 * d30;
      double[] ds7 = project(matrix4fc, d36, d37, d38, 0.0);
      double[] ds8 = project(matrix4fc, d39, d40, d41, 0.0);
      double[] ds9 = project(matrix4fc, d42, d43, d44, 1.0);
      double d45 = d34 / 2.0;
      double d46 = d35 / 2.0;
      return new GuiWarp.CurvedWarp(
         d45 * (ds7[0] + ds7[2]),
         d45 * (ds8[0] + ds8[2]),
         d45 * (ds9[0] + ds9[2]),
         d46 * (ds7[2] - ds7[1]),
         d46 * (ds8[2] - ds8[1]),
         d46 * (ds9[2] - ds9[1]),
         ds7[2],
         ds8[2],
         ds9[2]
      );
   }

   private static double[] project(Matrix4fc matrix4fc2, double d47, double d48, double d49, double d50) {
      return new double[]{
         matrix4fc2.m00() * d47 + matrix4fc2.m10() * d48 + matrix4fc2.m20() * d49 + matrix4fc2.m30() * d50,
         matrix4fc2.m01() * d47 + matrix4fc2.m11() * d48 + matrix4fc2.m21() * d49 + matrix4fc2.m31() * d50,
         matrix4fc2.m03() * d47 + matrix4fc2.m13() * d48 + matrix4fc2.m23() * d49 + matrix4fc2.m33() * d50
      };
   }

   public static double[] unproject(Matrix4fc matrix4fc3, double d51, double d52, double d53, double d54) {
      Matrix4d matrix4d = new Matrix4d(matrix4fc3);
      if (Math.abs(matrix4d.determinant()) < 1.0E-18) {
         return null;
      } else {
         matrix4d.invert();
         Vector3d vector3d = matrix4d.transformProject(d51 / d53 * 2.0 - 1.0, 1.0 - d52 / d54 * 2.0, 0.5, new Vector3d());
         double d55 = vector3d.length();
         return d55 > 1.0E-9 && Double.isFinite(d55) ? new double[]{vector3d.x / d55, vector3d.y / d55, vector3d.z / d55} : null;
      }
   }

   public record View(double x, double y, double z, double yaw, double pitch) {
      public double[] forward() {
         double d56 = Math.toRadians(this.yaw);
         double d57 = Math.toRadians(this.pitch);
         return new double[]{-Math.sin(d56) * Math.cos(d57), -Math.sin(d57), Math.cos(d56) * Math.cos(d57)};
      }

      public double[] right() {
         double d58 = Math.toRadians(this.yaw);
         return new double[]{-Math.cos(d58), 0.0, -Math.sin(d58)};
      }

      public double[] upAsDoubleArray2() {
         double[] ds10 = this.right();
         double[] ds11 = this.forward();
         return new double[]{ds10[1] * ds11[2] - ds10[2] * ds11[1], ds10[2] * ds11[0] - ds10[0] * ds11[2], ds10[0] * ds11[1] - ds10[1] * ds11[0]};
      }

      public double[] point(double d59, double d60) {
         double[] ds12 = this.right();
         double[] ds13 = this.upAsDoubleArray2();
         return new double[]{this.x + ds12[0] * d59 + ds13[0] * d60, this.y + ds12[1] * d59 + ds13[1] * d60, this.z + ds12[2] * d59 + ds13[2] * d60};
      }

      public boolean faces(double d61, double d62, double d63) {
         double[] ds14 = this.forward();
         return ds14[0] * (this.x - d61) + ds14[1] * (this.y - d62) + ds14[2] * (this.z - d63) > 0.0;
      }

      public double distance(double d64, double d65, double d66) {
         return Math.sqrt((this.x - d64) * (this.x - d64) + (this.y - d65) * (this.y - d65) + (this.z - d66) * (this.z - d66));
      }
   }
}
