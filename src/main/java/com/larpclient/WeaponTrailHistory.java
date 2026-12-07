package com.larpclient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class WeaponTrailHistory {
   public static final int INT_VALUE = 64;
   private final WeaponTrailHistory.Sample[] samples = new WeaponTrailHistory.Sample[64];
   private int intValue;
   private int intValue2;
   private int y;
   private long longValue;
   private boolean flag;
   private double doubleValue = Double.NaN;
   private float floatValue;
   private Object lock;

   public int getCount() {
      return this.intValue2;
   }

   public void clear() {
      Arrays.fill(this.samples, null);
      this.intValue = this.intValue2 = this.y = 0;
      this.flag = false;
      this.doubleValue = Double.NaN;
      this.lock = null;
   }

   public void prune(double d, double d2) {
      while (this.intValue2 > 0 && d - this.samples[this.intValue].time() > d2) {
         this.samples[this.intValue] = null;
         this.intValue = (this.intValue + 1) % 64;
         this.intValue2--;
      }
   }

   public boolean recordValue(Object obj, Vec3d vec, Vec3d vec2, double d3, float f, boolean flag2, double d4, int i) {
      if (isFinite(vec) && isFinite(vec2) && Double.isFinite(d3)) {
         if (this.lock != obj || Double.isFinite(this.doubleValue) && (d3 < this.doubleValue || d3 - this.doubleValue > 0.25)) {
            this.clear();
            this.lock = obj;
         }

         this.doubleValue = d3;
         this.prune(d3, d4);

         while (this.intValue2 > Math.clamp((long)i, 4, 64)) {
            this.samples[this.intValue] = null;
            this.intValue = (this.intValue + 1) % 64;
            this.intValue2--;
         }

         if (flag2 && !(f <= 0.0F) && !(f >= 1.0F)) {
            int i2 = this.flag && !(f + 0.05F < this.floatValue) ? 0 : 1;
            if (i2 != 0) {
               this.y++;
            }

            this.flag = true;
            this.floatValue = f;
            WeaponTrailHistory.Sample sample = this.intValue2 > 0 ? this.sampleAt(this.intValue2 - 1) : null;
            if (sample != null && sample.stroke() == this.y) {
               double d5 = Math.max(vec.distanceTo(sample.root()), vec2.distanceTo(sample.tip()));
               if (!(d5 > 2.5)) {
                  double d6 = d3 - sample.time();
                  if (!(d6 <= 1.0E-7) && (!(d5 < 0.012) || !(d6 < 0.045))) {
                     if (d5 < 0.001) {
                        return false;
                     }

                     int i3 = Math.clamp((long)((int)Math.ceil(d5 / 0.09)), 1, 6);

                     for (int i4 = 1; i4 <= i3; i4++) {
                        double d7 = (double)i4 / i3;
                        this.store(
                           new WeaponTrailHistory.Sample(
                              sample.root().lerp(vec, d7), sample.tip().lerp(vec2, d7), sample.time() + d6 * d7, this.y, ++this.longValue
                           ),
                           i
                        );
                     }

                     return true;
                  }

                  return false;
               }

               this.clear();
               this.lock = obj;
               this.y++;
               this.flag = true;
            }

            this.store(new WeaponTrailHistory.Sample(vec, vec2, d3, this.y, ++this.longValue), i);
            return true;
         } else {
            this.flag = false;
            return false;
         }
      } else {
         this.clear();
         return false;
      }
   }

   private void store(WeaponTrailHistory.Sample sample2, int i5) {
      int i6 = Math.clamp((long)i5, 4, 64);

      while (this.intValue2 >= i6) {
         this.samples[this.intValue] = null;
         this.intValue = (this.intValue + 1) % 64;
         this.intValue2--;
      }

      this.samples[(this.intValue + this.intValue2++) % 64] = sample2;
   }

   public WeaponTrailHistory.Sample sampleAt(int i7) {
      return this.samples[(this.intValue + i7) % 64];
   }

   public List<WeaponTrailHistory.Sample> samples() {
      ArrayList list = new ArrayList(this.intValue2);

      for (int i8 = 0; i8 < this.intValue2; i8++) {
         list.add(this.sampleAt(i8));
      }

      return List.copyOf(list);
   }

   private static boolean isFinite(Vec3d vec3) {
      return vec3 != null && Double.isFinite(vec3.x + vec3.y + vec3.z);
   }

   public record Sample(Vec3d root, Vec3d tip, double time, int stroke, long serial) {
   }
}
