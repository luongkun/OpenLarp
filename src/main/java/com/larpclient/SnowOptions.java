package com.larpclient;

import java.util.HashMap;
import java.util.Random;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;

public final class SnowOptions {
   public static final int INT_VALUE = 3200;
   public static final int INT_VALUE2 = 8192;
   public static final int INT_VALUE3 = 128;
   private final double[] doubles = new double[3200];
   private final double[] doubles2 = new double[3200];
   private final double[] doubles3 = new double[3200];
   private final double[] doubles4 = new double[3200];
   private final double[] doubles5 = new double[3200];
   private final double[] doubles6 = new double[3200];
   private final double[] doubles7 = new double[3200];
   private final double[] doubles8 = new double[3200];
   private final double[] doubles9 = new double[3200];
   private final double[] doubles10 = new double[3200];
   private final double[] doubles11 = new double[3200];
   private final double[] doubles12 = new double[3200];
   private final double[] doubles13 = new double[3200];
   private final int[] ints = new int[3200];
   private final HashMap<Long, SnowOptions.RoofTick> roofTickByLong = new HashMap<>();
   private final Random random = new Random(1397641047L);
   private Vec3d vec3d;
   private SnowOptions.Snapshot snapshot;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private long longValue;
   private final double[] doubles14 = new double[3200];

   public void reset() {
      this.vec3d = null;
      this.snapshot = null;
      this.intValue = this.intValue2 = this.intValue3 = 0;
      this.longValue = 0L;
      this.roofTickByLong.clear();
      this.random.setSeed(1397641047L);
   }

   public int getCapacity() {
      return this.intValue;
   }

   public int getActiveCount() {
      return this.intValue2;
   }

   public int size() {
      return this.roofTickByLong.size();
   }

   public static long key(int i, int i2) {
      return (long)i << 32 ^ i2 & 4294967295L;
   }

   private void respawn(int i3, Vec3d vec, boolean flag) {
      double d = this.random.nextDouble() * Math.PI * 2.0;
      double d2 = Math.sqrt(this.random.nextDouble()) * this.snapshot.radius();
      this.doubles[i3] = vec.x + Math.cos(d) * d2;
      this.doubles3[i3] = vec.z + Math.sin(d) * d2;
      this.doubles2[i3] = vec.y + (flag ? this.random.nextDouble() * 24.0 - 6.0 : 16.0 + this.random.nextDouble() * 2.0);
      this.doubles7[i3] = this.random.nextDouble() * Math.PI * 2.0;
      this.doubles8[i3] = 0.8 + this.random.nextDouble() * 1.6;
      this.doubles9[i3] = 0.018 + Math.pow(this.random.nextDouble(), 3.0) * 0.065;
      this.doubles4[i3] = this.doubles[i3];
      this.doubles5[i3] = this.doubles2[i3];
      this.doubles6[i3] = this.doubles3[i3];
   }

   public void simulate(Vec3d vec2, SnowOptions.Snapshot snapshot2, SnowOptions.Callback callback) {
      if (this.vec3d == null
         || vec2.squaredDistanceTo(this.vec3d) > snapshot2.radius() * snapshot2.radius()
         || this.snapshot == null
         || this.snapshot.radius() != snapshot2.radius()) {
         this.reset();
      }

      this.snapshot = snapshot2;
      this.vec3d = vec2;
      this.longValue++;
      this.intValue2 = 0;
      int i4 = this.snapshot.count();
      int i5 = this.intValue;
      this.intValue = i4;

      for (int i6 = i5; i6 < this.intValue; i6++) {
         this.respawn(i6, vec2, true);
      }

      double d6 = this.longValue * 0.05;
      double d3 = 0.65 + 0.35 * Math.sin(d6 * 0.43);

      for (int i7 = 0; i7 < this.intValue; i7++) {
         this.doubles4[i7] = this.doubles[i7];
         this.doubles5[i7] = this.doubles2[i7];
         this.doubles6[i7] = this.doubles3[i7];
         this.doubles[i7] = this.doubles[i7] + 0.05 * (this.snapshot.wind() * 2.8 * d3 + Math.sin(d6 * 1.4 + this.doubles7[i7]) * 0.22);
         this.doubles3[i7] = this.doubles3[i7] + 0.05 * (this.snapshot.wind() * 0.9 * d3 + Math.cos(d6 * 0.9 + this.doubles7[i7]) * 0.16);
         this.doubles2[i7] = this.doubles2[i7] - this.doubles8[i7] * 0.05;
         SnowOptions.RoofTick roofTick = this.roofTickByLong.get(key((int)Math.floor(this.doubles[i7]), (int)Math.floor(this.doubles3[i7])));
         double d4 = this.doubles[i7] - vec2.x;
         double d5 = this.doubles3[i7] - vec2.z;
         if (d4 * d4 + d5 * d5 > this.snapshot.radius() * this.snapshot.radius()
            || this.doubles2[i7] < vec2.y - 6.0
            || this.doubles2[i7] > vec2.y + 20.0
            || roofTick != null && this.doubles2[i7] <= roofTick.roof.height() + 0.16) {
            this.respawn(i7, vec2, false);
         }
      }

      if (this.roofTickByLong.size() >= 8192) {
         this.roofTickByLong.entrySet().removeIf(arg -> this.longValue - arg.getValue().tick() > 20L);
      }

      int i8 = 0;
      int i9 = 0;

      while (this.intValue > 0 && i9++ < this.intValue && i8 < 128) {
         int i10 = this.intValue3++ % this.intValue;
         long l = key((int)Math.floor(this.doubles[i10]), (int)Math.floor(this.doubles3[i10]));
         SnowOptions.RoofTick roofTick2 = this.roofTickByLong.get(l);
         if ((roofTick2 == null || this.longValue - roofTick2.tick() > 20L) && this.roofTickByLong.size() < 8192) {
            this.roofTickByLong
               .put(l, new SnowOptions.RoofTick(callback.roofAt((int)Math.floor(this.doubles[i10]), (int)Math.floor(this.doubles3[i10])), this.longValue));
            i8++;
         }
      }

      if (this.longValue % 20L == 0L) {
         this.roofTickByLong.entrySet().removeIf(arg -> this.longValue - arg.getValue().tick() > 40L);
      }

      if (this.intValue3 > 320000) {
         this.intValue3 = this.intValue3 % Math.max(1, this.intValue);
      }
   }

   public void tick(Vec3d vec3, float f) {
      this.intValue2 = 0;
      if (this.vec3d != null && this.snapshot != null && !(vec3.squaredDistanceTo(this.vec3d) > this.snapshot.radius() * this.snapshot.radius())) {
         double d7 = Math.clamp(f, 0.0F, 1.0F);
         double d8 = (this.longValue - 1L + d7) * 0.05;

         for (int i11 = 0; i11 < this.intValue; i11++) {
            double d9 = this.doubles4[i11] + (this.doubles[i11] - this.doubles4[i11]) * d7;
            double d10 = this.doubles5[i11] + (this.doubles2[i11] - this.doubles5[i11]) * d7;
            double d11 = this.doubles6[i11] + (this.doubles3[i11] - this.doubles6[i11]) * d7;
            SnowOptions.RoofTick roofTick3 = this.roofTickByLong.get(key((int)Math.floor(d9), (int)Math.floor(d11)));
            if (roofTick3 != null && this.longValue - roofTick3.tick() <= 20L && !(d10 <= roofTick3.roof.height() + 0.16)) {
               double d12 = Math.sqrt((d9 - vec3.x) * (d9 - vec3.x) + (d10 - vec3.y) * (d10 - vec3.y) + (d11 - vec3.z) * (d11 - vec3.z));
               double d13 = Math.clamp((this.snapshot.radius() - d12) / (this.snapshot.radius() * 0.2), 0.0, 1.0)
                  * Math.clamp((d12 - 0.35) / 0.9, 0.0, 1.0);
               d13 *= Math.clamp((d10 - roofTick3.roof.height() - 0.16) / 0.4, 0.0, 1.0);
               int i12 = (int)Math.round(210.0 * d13);
               if (i12 > 1) {
                  double d14 = 0.22 + 0.78 * Math.clamp(roofTick3.roof.light(), 0.0, 1.0);
                  int i13 = (int)(232.0 * d14);
                  int i14 = (int)(241.0 * d14);
                  int i15 = (int)(255.0 * d14);
                  this.ints[this.intValue2] = i12 << 24 | i13 << 16 | i14 << 8 | i15;
                  this.doubles10[this.intValue2] = d9;
                  this.doubles11[this.intValue2] = d10;
                  this.doubles12[this.intValue2] = d11;
                  this.doubles13[this.intValue2] = this.doubles7[i11] + d8 * (0.35 + 0.15 * this.doubles8[i11]);
                  this.doubles14[this.intValue2] = this.doubles9[i11];
                  this.intValue2++;
               }
            }
         }
      }
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer) {
      if (this.intValue2 != 0) {
         RenderLayer renderLayer = SnowflakeRenderer.getRenderLayer();

         for (int i16 = 0; i16 < this.intValue2; i16++) {
            effectGeometryRenderer.texturedQuad(
               renderLayer, this.doubles10[i16], this.doubles11[i16], this.doubles12[i16], this.doubles14[i16], this.doubles13[i16], this.ints[i16]
            );
         }

         DebugProfiler.addTime("Snow flakes", this.intValue2);
      }
   }

   public Vec3d flakePosition(int i17) {
      if (i17 >= 0 && i17 < this.intValue2) {
         return new Vec3d(this.doubles10[i17], this.doubles11[i17], this.doubles12[i17]);
      } else {
         throw new IndexOutOfBoundsException();
      }
   }

   @FunctionalInterface
   public interface Callback {
      SnowOptions.Roof roofAt(int var1, int var2);
   }

   public record Roof(double height, double light) {
      public static final SnowOptions.Roof UNAVAILABLE = new SnowOptions.Roof(Double.POSITIVE_INFINITY, 0.0);
   }

   private record RoofTick(SnowOptions.Roof roof, long tick) {
   }

   public record Snapshot(double radius, double density, double wind, int limit) {
      public Snapshot(double radius, double density, double wind, int limit) {
         if (Double.isFinite(radius) && Double.isFinite(density) && Double.isFinite(wind)) {
            radius = Math.clamp(radius, 12.0, 40.0);
            density = Math.clamp(density, 0.0, 1.0);
            wind = Math.clamp(wind, 0.0, 1.0);
            limit = Math.clamp((long)limit, 0, 3200);
            this.radius = radius;
            this.density = density;
            this.wind = wind;
            this.limit = limit;
         } else {
            throw new IllegalArgumentException("Non-finite snow options");
         }
      }

      public int count() {
         return (int)Math.round(this.limit * this.density);
      }
   }
}
