package com.larpclient;

import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionfc;

public final class KillAnimation {
   public static final int INT_VALUE = 6;
   public static final double DOUBLE_VALUE = 1.25;
   public static final double DOUBLE_VALUE2 = 4.6;
   public static final double DOUBLE_VALUE3 = 0.9375;
   public static final double[][] DOUBLES = new double[][]{
      {0.0, -4.0, 0.0}, {0.0, 6.0, 0.0}, {-6.0, 6.0, 0.0}, {6.0, 6.0, 0.0}, {-1.9, 18.0, 0.0}, {1.9, 18.0, 0.0}
   };
   private final Vec3d[] vec3ds = new Vec3d[6];
   private final Vec3d[] vec3ds2 = new Vec3d[6];
   private final Vec3d[] vec3ds3 = new Vec3d[6];
   private final double[] doubles = new double[6];
   private final double[] x = new double[6];
   private final boolean[] booleans = new boolean[6];
   public final KillAnimation.Style style;
   public final Vec3d vec3d;
   public final double doubleValue;
   public final double doubleValue2;
   public final long longValue;
   public final boolean flag;
   private double doubleValue3;
   private boolean flag2;

   public KillAnimation(KillAnimation.Style style2, Vec3d vec, double d, double d2, long l) {
      this(style2, vec, d, d2, l, false);
   }

   public KillAnimation(KillAnimation.Style style3, Vec3d vec2, double d3, double d4, long l2, boolean flag3) {
      this.style = style3;
      this.vec3d = vec2;
      this.doubleValue = d3;
      this.doubleValue2 = d4;
      this.longValue = l2;
      this.flag = flag3;
      this.doubleValue3 = d4;
   }

   public static double ease(double d5) {
      return ParticleCurves.smoothstep(d5);
   }

   public static double window(double d6, double d7, double d8) {
      return !(d6 < d7) && !(d6 >= d8) ? ease((d6 - d7) / 0.09) * ease((d8 - d6) / 0.22) : 0.0;
   }

   public Vec3d limbOrigin(int i) {
      double d9 = limbOffset(i, this.flag) / 16.0 * 0.9375;
      return new Vec3d(d9 * Math.cos(this.doubleValue), (24.0 - DOUBLES[i][1]) / 16.0 * 0.9375, d9 * Math.sin(this.doubleValue));
   }

   public static double limbOffset(int i2, boolean flag4) {
      return flag4 && (i2 == 2 || i2 == 3) ? DOUBLES[i2][0] + (i2 == 2 ? 0.5 : -0.5) : DOUBLES[i2][0];
   }

   public static double limbLength(int i3) {
      return i3 == 0 ? 0.46 : (i3 == 1 ? 0.47 : 0.42);
   }

   public void tick(double d10, WorldRaycast.Caster caster) {
      double d11 = this.doubleValue3 - this.doubleValue2;
      double d12 = d10 - this.doubleValue2;
      this.doubleValue3 = d10;
      if (this.style == KillAnimation.Style.EXECUTION && !(d12 < 1.25) && !(d10 < this.doubleValue2)) {
         if (!this.flag2) {
            this.flag2 = true;

            for (int i4 = 0; i4 < 6; i4++) {
               this.vec3ds[i4] = this.vec3ds2[i4] = this.vec3d.add(this.limbOrigin(i4)).add(0.0, 1.7, 0.0);
               double d13 = i4 * Math.PI * 2.0 / 6.0 + this.limbAge(i4) * 0.6;
               this.vec3ds3[i4] = new Vec3d(
                  Math.cos(d13) * (1.1 + this.limbAge(i4 + 8)), 0.65 + this.limbAge(i4 + 15), Math.sin(d13) * (1.1 + this.limbAge(i4 + 8))
               );
            }

            d11 = 1.25;
         }

         double d16 = Math.clamp(d12 - Math.max(d11, 1.25), 0.0, 0.05);

         for (int i5 = 0; i5 < 6; i5++) {
            this.vec3ds2[i5] = this.vec3ds[i5];
            this.x[i5] = this.doubles[i5];
            if (!this.booleans[i5] && d16 != 0.0) {
               this.vec3ds3[i5] = this.vec3ds3[i5].add(0.0, -8.8 * d16, 0.0);
               Vec3d vec3 = this.vec3ds[i5].add(this.vec3ds3[i5].multiply(d16));
               double d14 = limbLength(i5);
               Vec3d vec4 = new Vec3d(0.0, -d14, 0.0);
               WorldRaycast.Hit hit = caster == null ? null : caster.cast(this.vec3ds[i5].add(vec4), vec3.add(vec4));
               Vec3d vec5 = vec3.subtract(this.vec3ds[i5]);

               for (int i6 = 0; i6 < 2 && caster != null; i6++) {
                  double d15 = i6 == 0 ? vec5.x : vec5.z;
                  if (!(Math.abs(d15) < 1.0E-8)) {
                     Vec3d vec6 = i6 == 0 ? new Vec3d(Math.copySign(d14, d15), 0.0, 0.0) : new Vec3d(0.0, 0.0, Math.copySign(d14, d15));
                     Vec3d vec7 = this.vec3ds[i5].add(vec6);
                     WorldRaycast.Hit hit2 = caster.cast(vec7, vec3.add(vec6));
                     if (hit2 != null
                        && (hit == null || vec7.squaredDistanceTo(hit2.point()) < this.vec3ds[i5].add(vec4).squaredDistanceTo(hit.point()))) {
                        hit = hit2;
                        vec4 = vec6;
                     }
                  }
               }

               if (hit != null) {
                  this.vec3ds[i5] = hit.point().subtract(vec4).add(hit.normal().multiply(d14 + 0.025 + vec4.dotProduct(hit.normal())));
                  if (hit.normal().y > 0.5) {
                     this.booleans[i5] = true;
                     this.vec3ds3[i5] = Vec3d.ZERO;
                     this.vec3ds[i5] = new Vec3d(this.vec3ds[i5].x, hit.point().y + (i5 == 0 ? 0.27 : 0.15), this.vec3ds[i5].z);
                  } else {
                     this.vec3ds3[i5] = new Vec3d(0.0, this.vec3ds3[i5].y * 0.85, 0.0);
                  }
               } else {
                  this.vec3ds[i5] = vec3;
               }

               if (!this.booleans[i5]) {
                  this.doubles[i5] = this.doubles[i5] + d16 * (2.8 + this.limbAge(i5 + 22) * 2.0);
               }
            }
         }
      }
   }

   public KillAnimation.LimbPose limbPoseDefault(int i7, double d17, double d18) {
      return this.limbPose(i7, d17, d18, KillAnimationLimbs.BASIS);
   }

   public KillAnimation.LimbPose limbPose(int i8, double d19, double d20, KillAnimationLimbs.Basis basis) {
      if (this.style == KillAnimation.Style.STAR_OF_DAVID) {
         return KillAnimationLimbs.limbPose(this, i8, d19, basis);
      } else if (this.style == KillAnimation.Style.TUNG_TUNG) {
         return SahurBatRig.limbPose(this, i8, d19);
      } else if (this.style == KillAnimation.Style.TUNG_TUNG_FLOSS) {
         return SahurDanceRig.limbPose(this, i8, d19);
      } else {
         Vec3d vec8 = this.limbOrigin(i8);
         double d21 = ease((4.6 - d19) / 0.75);
         if (this.style == KillAnimation.Style.EXECUTION) {
            if (!(d19 < 1.25) && this.flag2) {
               double d28 = this.x[i8] + (this.doubles[i8] - this.x[i8]) * Math.clamp(d20, 0.0, 1.0);
               return new KillAnimation.LimbPose(
                  this.vec3ds2[i8].lerp(this.vec3ds[i8], Math.clamp(d20, 0.0, 1.0)),
                  this.booleans[i8] ? Math.PI / 2 : d28 * 0.75 + (i8 < 2 ? -0.07 : 0.0),
                  this.booleans[i8] ? 0.0 : d28 * 0.45,
                  this.booleans[i8] ? d28 * 0.45 : d28 + (i8 == 2 ? -0.32 : (i8 == 3 ? 0.32 : 0.0)),
                  1.0,
                  d21,
                  0.0,
                  this.booleans[i8]
               );
            } else {
               double d27 = 1.7 * ease(d19 / 0.85);
               double d29 = ease(d19 / 0.8);
               return new KillAnimation.LimbPose(
                  this.vec3d.add(vec8).add(0.0, d27, 0.0),
                  i8 < 2 ? -0.07 * d29 : 0.0,
                  0.0,
                  i8 == 2 ? -0.32 * d29 : (i8 == 3 ? 0.32 * d29 : 0.0),
                  1.0,
                  d21,
                  0.0,
                  false
               );
            }
         } else if (this.style == KillAnimation.Style.SINGULARITY) {
            double d26 = ease((d19 - 0.45) / 1.45);
            double d23 = d26 * 8.5;
            Vec3d vec9 = vec8.subtract(0.0, 1.05, 0.0).multiply(1.0 - d26);
            double d24 = Math.cos(d23);
            double d25 = Math.sin(d23);
            Vec3d vec10 = new Vec3d(vec9.x * d24 - vec9.z * d25, vec9.y, vec9.x * d25 + vec9.z * d24);
            return new KillAnimation.LimbPose(
               this.vec3d.add(0.0, 1.05 + 0.35 * Math.sin(d26 * Math.PI), 0.0).add(vec10),
               d26 * 2.0,
               d23,
               d26 * 1.2,
               Math.max(0.0, 1.0 - d26),
               1.0 - d26,
               0.0,
               false
            );
         } else {
            double d22 = ease((d19 - 0.35 - (1.8 - vec8.y) * 0.3) / 1.2);
            return new KillAnimation.LimbPose(
               this.vec3d.add(vec8).add(Math.sin(d19 * 2.0 + i8) * d22 * 0.04, d22 * 0.38, 0.0),
               d22 * 0.1,
               0.0,
               0.0,
               1.0,
               1.0 - d22 * 0.2,
               d22,
               false
            );
         }
      }
   }

   public double duration() {
      return this.style == KillAnimation.Style.TUNG_TUNG_FLOSS ? 7.5 : 4.6;
   }

   public boolean isFinished(double d30) {
      return d30 - this.doubleValue2 >= this.duration();
   }

   public boolean isLanded(int i9) {
      return this.booleans[i9];
   }

   public double limbAge(int i10) {
      long l3 = this.longValue + i10 * -7046029254386353131L;
      l3 = (l3 ^ l3 >>> 30) * -4658895280553007687L;
      l3 = (l3 ^ l3 >>> 27) * -7723592293110705685L;
      return (float)((l3 ^ l3 >>> 31) >>> 11) * 1.110223E-16F;
   }

   public record LimbPose(
      Vec3d position, double rx, double ry, double rz, double scale, double alpha, double dissolve, boolean landed, Quaternionfc orientation, Vec3d stretch
   ) {
      public LimbPose(Vec3d vec11, double d31, double d32, double d33, double d34, double d35, double d36, boolean flag5) {
         this(vec11, d31, d32, d33, d34, d35, d36, flag5, null, null);
      }
   }

   public static enum Style {
      EXECUTION,
      SINGULARITY,
      SOUL_PYRE,
      STAR_OF_DAVID,
      TUNG_TUNG,
      TUNG_TUNG_FLOSS;
   }
}
