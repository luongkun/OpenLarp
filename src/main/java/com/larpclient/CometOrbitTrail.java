package com.larpclient;

import java.util.Arrays;
import net.minecraft.util.math.Vec3d;

public final class CometOrbitTrail {
   public static final int INT_VALUE = 3;
   public static final int INT_VALUE2 = 256;
   private static final double DOUBLE_VALUE = 0.008333333333333333;
   private final Vec3d[][] vec3ds = new Vec3d[3][256];
   private final double[] doubles = new double[256];
   private final Vec3d[] vec3ds2 = new Vec3d[3];
   private int intValue;
   private int intValue2;
   private double doubleValue = Double.NaN;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private double doubleValue5;

   public void clear() {
      this.intValue = this.intValue2 = 0;
      this.doubleValue = Double.NaN;
      this.doubleValue3 = 0.0;
      Arrays.fill(this.vec3ds2, null);

      for (Vec3d[] vecs : this.vec3ds) {
         Arrays.fill(vecs, null);
      }
   }

   public void advance(double d, double d2, double d3, double d4) {
      if (!Double.isNaN(this.doubleValue) && (d < this.doubleValue || d - this.doubleValue > 1.0)) {
         this.clear();
      }

      if (Double.isNaN(this.doubleValue)) {
         this.doubleValue = this.doubleValue2 = d;
         this.doubleValue5 = d;
         this.doubleValue4 = d3;
         this.sample(d, this.doubleValue3, d3);
      }

      double d5 = d - this.doubleValue;
      double d6 = this.doubleValue3 + d5 * d2 * Math.PI * 2.0;

      while (this.doubleValue2 + 0.008333333333333333 <= d) {
         this.doubleValue2 += 0.008333333333333333;
         double d7 = d5 > 0.0 ? Math.clamp((this.doubleValue2 - this.doubleValue) / d5, 0.0, 1.0) : 1.0;
         this.sample(this.doubleValue2, this.doubleValue3 + (d6 - this.doubleValue3) * d7, this.doubleValue4 + (d3 - this.doubleValue4) * d7);
      }

      this.doubleValue3 = d6;

      for (int i = 0; i < 3; i++) {
         this.vec3ds2[i] = orbitPoint(this.doubleValue3, d3, i);
      }

      this.doubleValue = d;

      for (this.doubleValue4 = d3; this.intValue2 > 0 && d - this.doubles[this.intValue] > d4; this.intValue2--) {
         this.intValue = (this.intValue + 1) % 256;
      }
   }

   private void sample(double d8, double d9, double d10) {
      if (this.intValue2 == 256) {
         this.intValue = (this.intValue + 1) % 256;
         this.intValue2--;
      }

      int i2 = (this.intValue + this.intValue2++) % 256;
      this.doubles[i2] = d8;

      for (int i3 = 0; i3 < 3; i3++) {
         this.vec3ds[i3][i2] = orbitPoint(d9, d10, i3);
      }
   }

   private static Vec3d orbitPoint(double d11, double d12, int i4) {
      double d13 = i4 * Math.PI * 2.0 / 3.0;
      double d14 = d11 + d13;
      return new Vec3d(Math.cos(d14) * d12, 0.5 + 0.5 * Math.sin(d11 * 0.65 + d13), Math.sin(d14) * d12);
   }

   public int getLength() {
      return this.intValue2;
   }

   public double phase(double d15) {
      return Double.isNaN(this.doubleValue) ? 0.0 : ParticleCurves.smoothstep((d15 - this.doubleValue5) / 0.15);
   }

   public Vec3d headPosition(int i5) {
      return this.vec3ds2[i5];
   }

   public Vec3d trailPoint(int i6, int i7) {
      return this.vec3ds[i6][(this.intValue + i7) % 256];
   }

   public double timeAt(int i8) {
      return this.doubles[(this.intValue + i8) % 256];
   }

   public static double min(double d16, double d17) {
      return Math.min(d16, d17 / 8.0);
   }

   public static Vec3d toWorld(Vec3d vec, Vec3d vec2, double d18, double d19) {
      double d20 = d19 * 3.2;
      return vec2.add(vec.x, d20 + vec.y * Math.max(0.0, d18 - d20 * 2.0), vec.z);
   }
}
