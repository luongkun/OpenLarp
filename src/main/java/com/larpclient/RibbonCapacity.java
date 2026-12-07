package com.larpclient;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RibbonCapacity {
   private RibbonCapacity() {
   }

   public static Vec3d interpolate(Vec3d vec, Vec3d vec2, Vec3d vec3, Vec3d vec4, double d) {
      if (d <= 0.0) {
         return vec2;
      } else {
         return d >= 1.0
            ? vec3
            : catmullRom(vec, vec2, vec3, vec4, d, Math.sqrt(vec.distanceTo(vec2)), Math.sqrt(vec2.distanceTo(vec3)), Math.sqrt(vec3.distanceTo(vec4)));
      }
   }

   private static Vec3d catmullRom(Vec3d vec5, Vec3d vec6, Vec3d vec7, Vec3d vec8, double d2, double d3, double d4, double d5) {
      if (!(d3 < 1.0E-6) && !(d4 < 1.0E-6) && !(d5 < 1.0E-6)) {
         double d6 = d3 + d2 * d4;
         double d7 = d6 / d3;
         double d8 = (d6 - d3) / d4;
         double d9 = (d6 - d3 - d4) / d5;
         double d10 = d6 / (d3 + d4);
         double d11 = (d6 - d3) / (d4 + d5);
         return new Vec3d(
            catmullRomAxis(vec5.x, vec6.x, vec7.x, vec8.x, d7, d8, d9, d10, d11),
            catmullRomAxis(vec5.y, vec6.y, vec7.y, vec8.y, d7, d8, d9, d10, d11),
            catmullRomAxis(vec5.z, vec6.z, vec7.z, vec8.z, d7, d8, d9, d10, d11)
         );
      } else {
         return vec6.lerp(vec7, d2);
      }
   }

   private static double catmullRomAxis(double d12, double d13, double d14, double d15, double d16, double d17, double d18, double d19, double d20) {
      double d21 = MathHelper.lerp(d16, d12, d13);
      double d22 = MathHelper.lerp(d17, d13, d14);
      double d23 = MathHelper.lerp(d18, d14, d15);
      double d24 = MathHelper.lerp(d19, d21, d22);
      double d25 = MathHelper.lerp(d20, d22, d23);
      return MathHelper.lerp(d17, d24, d25);
   }

   static final class State {
      private Vec3d vec3d;
      private Vec3d vec3d2;
      private Vec3d vec3d3;
      private Vec3d vec3d4;
      private double doubleValue;
      private double doubleValue2;
      private double doubleValue3;

      void setPoints(Vec3d vec9, Vec3d vec10, Vec3d vec11, Vec3d vec12) {
         this.vec3d = vec9;
         this.vec3d2 = vec10;
         this.vec3d3 = vec11;
         this.vec3d4 = vec12;
         this.doubleValue = Math.sqrt(vec9.distanceTo(vec10));
         this.doubleValue2 = Math.sqrt(vec10.distanceTo(vec11));
         this.doubleValue3 = Math.sqrt(vec11.distanceTo(vec12));
      }

      Vec3d sample(double d26) {
         if (d26 <= 0.0) {
            return this.vec3d2;
         } else {
            return d26 >= 1.0
               ? this.vec3d3
               : RibbonCapacity.catmullRom(this.vec3d, this.vec3d2, this.vec3d3, this.vec3d4, d26, this.doubleValue, this.doubleValue2, this.doubleValue3);
         }
      }
   }

   public static final class State2 {
      final Vec3d[] vec3ds;
      final Vec3d[] vec3ds2;
      final double[] doubles;
      final int[] ints;
      int intValue;
      double doubleValue = Double.POSITIVE_INFINITY;

      public State2(int i) {
         this.vec3ds = new Vec3d[i];
         this.vec3ds2 = new Vec3d[i];
         this.doubles = new double[i];
         this.ints = new int[i];
      }

      public void clear() {
         this.intValue = 0;
      }

      public int getCount() {
         return this.intValue;
      }

      public void add(Vec3d vec13, double d27, int i2) {
         if (this.intValue == this.vec3ds.length) {
            throw new IllegalStateException("Ribbon capacity exceeded");
         } else {
            this.vec3ds[this.intValue] = vec13;
            this.doubles[this.intValue] = d27;
            this.ints[this.intValue++] = i2;
         }
      }

      public void shade() {
         if (this.intValue >= 2) {
            double d28 = 0.0;

            for (int i3 = 1; i3 < this.intValue; i3++) {
               d28 += this.vec3ds[i3 - 1].distanceTo(this.vec3ds[i3]);
            }

            if (!(d28 < 1.0E-8)) {
               double d31 = d28 * 0.18;
               double d29 = 0.0;
               this.doubles[0] = 0.0;
               this.ints[0] = this.ints[0] & 16777215;

               for (int i4 = 1; i4 < this.intValue; i4++) {
                  d29 += this.vec3ds[i4 - 1].distanceTo(this.vec3ds[i4]);
                  if (d29 >= d31) {
                     break;
                  }

                  double d30 = ParticleCurves.smoothstep(d29 / d31);
                  this.doubles[i4] = this.doubles[i4] * d30;
                  this.ints[i4] = ColorMath.fade(this.ints[i4], d30);
               }
            }
         }
      }

      public void addPoint(Vec3d vec14) {
         if (this.intValue >= 2) {
            Vec3d vec15 = frameNormal(this.vec3ds[0], this.vec3ds[1], vec14, new Vec3d(1.0, 0.0, 0.0));
            this.vec3ds2[0] = vec15.multiply(this.doubles[0] * 0.5);

            for (int i5 = 1; i5 < this.intValue; i5++) {
               Vec3d vec16 = i5 + 1 < this.intValue ? frameNormal(this.vec3ds[i5], this.vec3ds[i5 + 1], vec14, vec15) : vec15;
               if (vec16.dotProduct(vec15) < 0.0) {
                  vec16 = vec16.multiply(-1.0);
               }

               Vec3d vec17 = vec15.add(vec16);
               Vec3d vec18 = vec17.lengthSquared() < 1.0E-12 ? vec15 : vec17.normalize();
               double d32 = Math.min(2.0, 1.0 / Math.max(0.5, Math.abs(vec18.dotProduct(vec16))));
               this.vec3ds2[i5] = vec18.multiply(this.doubles[i5] * 0.5 * d32);
               vec15 = vec16;
            }
         }
      }

      public Vec3d pointAt(int i6) {
         return this.vec3ds2[i6];
      }

      private static Vec3d frameNormal(Vec3d vec19, Vec3d vec20, Vec3d vec21, Vec3d vec22) {
         Vec3d vec23 = vec20.subtract(vec19);
         Vec3d vec24 = vec23.crossProduct(vec21.subtract(vec19));
         if (vec24.lengthSquared() >= 1.0E-12) {
            return vec24.normalize();
         } else if (vec23.lengthSquared() < 1.0E-12) {
            return vec22;
         } else {
            Vec3d vec25 = vec23.normalize();
            Vec3d vec26 = vec22.subtract(vec25.multiply(vec22.dotProduct(vec25)));
            if (vec26.lengthSquared() >= 1.0E-12) {
               return vec26.normalize();
            } else {
               Vec3d vec27 = Math.abs(vec25.y) < 0.9 ? new Vec3d(0.0, 1.0, 0.0) : new Vec3d(0.0, 0.0, 1.0);
               return vec25.crossProduct(vec27).normalize();
            }
         }
      }
   }
}
