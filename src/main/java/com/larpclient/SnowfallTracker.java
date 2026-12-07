package com.larpclient;

import java.nio.ByteBuffer;
import java.util.Arrays;
import net.minecraft.util.math.Vec3d;

public final class SnowfallTracker {
   public static final int INT_VALUE = 48;
   public static final int INT_VALUE2 = 800;
   private final Vec3d[] vec3ds = new Vec3d[47];
   private final double[] doubles = new double[47];
   private int intValue;
   private int intValue2;
   private int intValue3 = -1;
   private Vec3d vec3d;
   private Vec3d vec3d2;
   private Vec3d vec3d3;
   private double doubleValue = Double.NaN;

   public int getCount() {
      return this.intValue;
   }

   public void clear() {
      Arrays.fill(this.vec3ds, null);
      this.intValue = this.intValue2 = 0;
      this.vec3d = this.vec3d2 = this.vec3d3 = null;
      this.intValue3 = -1;
      this.doubleValue = Double.NaN;
   }

   public void track(Vec3d vec, boolean flag, double d, double d2) {
      if (Double.isFinite(d) && Double.isFinite(vec.x + vec.y + vec.z)) {
         if (Double.isFinite(this.doubleValue) && (d < this.doubleValue || this.vec3d != null && this.vec3d.squaredDistanceTo(vec) > 9.0)) {
            this.clear();
         }

         this.doubleValue = d;
         this.vec3d = vec;

         for (int i = 0; i < this.vec3ds.length; i++) {
            if (this.vec3ds[i] != null && d - this.doubles[i] >= d2) {
               this.vec3ds[i] = null;
               this.intValue--;
            }
         }

         this.vec3d3 = flag ? vec : null;
         if (!flag) {
            this.vec3d2 = null;
         } else if (this.vec3d2 != null && this.vec3d2.squaredDistanceTo(vec) < 0.2025 && this.vec3ds[this.intValue3] != null) {
            this.doubles[this.intValue3] = d;
         } else {
            if (this.vec3ds[this.intValue2] == null) {
               this.intValue++;
            }

            this.vec3ds[this.intValue2] = vec;
            this.doubles[this.intValue2] = d;
            this.intValue3 = this.intValue2;
            this.intValue2 = (this.intValue2 + 1) % this.vec3ds.length;
            this.vec3d2 = vec;
         }
      } else {
         this.clear();
      }
   }

   public void writeFlakes(ByteBuffer buffer, Vec3d vec2, Vec3d vec3, double d3, double d4, boolean flag2) {
      int i2 = 0;
      float f = Float.POSITIVE_INFINITY;
      float f2 = f;
      float f3 = Float.NEGATIVE_INFINITY;
      float f4 = f3;
      int i3 = buffer.position();
      buffer.position(i3 + 32);

      for (int i4 = -1; i4 < this.vec3ds.length; i4++) {
         Vec3d vec4 = i4 < 0 ? (this.vec3d3 == null ? null : vec3) : this.vec3ds[i4];
         float f5 = i4 < 0 ? 1.0F : (float)Math.clamp(1.0 - (d3 - this.doubles[i4]) / Math.max(0.1, d4), 0.0, 1.0);
         f5 = f5 >= 0.35F ? 1.0F : f5 / 0.35F;
         if (flag2 && vec4 != null && !(f5 <= 0.0F) && !(vec4.squaredDistanceTo(vec2) > 9216.0)) {
            float f6 = (float)(vec4.x - vec2.x);
            float f7 = (float)(vec4.y - vec2.y);
            float f8 = (float)(vec4.z - vec2.z);
            buffer.putFloat(f6).putFloat(f7).putFloat(f8).putFloat(f5);
            f = Math.min(f, f6);
            f3 = Math.max(f3, f6);
            f2 = Math.min(f2, f8);
            f4 = Math.max(f4, f8);
            i2++;
         }
      }

      for (int i5 = i2; i5 < 48; i5++) {
         buffer.putLong(0L).putLong(0L);
      }

      int i6 = buffer.position();
      buffer.position(i3);
      buffer.putFloat(i2).putFloat(0.0F).putFloat(0.0F).putFloat(0.0F);
      buffer.putFloat(i2 == 0 ? 0.0F : f - 1.8F)
         .putFloat(i2 == 0 ? 0.0F : f2 - 1.8F)
         .putFloat(i2 == 0 ? 0.0F : f3 + 1.8F)
         .putFloat(i2 == 0 ? 0.0F : f4 + 1.8F);
      buffer.position(i6);
   }
}
