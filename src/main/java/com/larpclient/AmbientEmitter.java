package com.larpclient;

import java.util.Arrays;
import java.util.Random;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class AmbientEmitter {
   private final ParticleEmitterEngine particleEmitterEngine = new ParticleEmitterEngine();
   private final RibbonTrailEngine ribbonTrailEngine = new RibbonTrailEngine();
   private final Random random = new Random();
   private final Vec3d[] vec3ds = new Vec3d[32];
   private final Vec3d[] vec3ds2 = new Vec3d[32];
   private final Vec3d[] vec3ds3 = new Vec3d[32];
   private final Vec3d[] vec3ds4 = new Vec3d[32];
   private final double[] doubles = new double[32];
   private final double[] doubles2 = new double[32];
   private final double[] doubles3 = new double[32];
   private final int[] ints = new int[32];
   private final AmbientEmitter.Spark[] sparks = new AmbientEmitter.Spark[32];
   private int intValue;
   private boolean flag;
   private final ParticleStyle particleStyle = new ParticleStyle();
   private Vec3d vec3d;
   private AmbientEmitter.Config config;
   private double doubleValue;
   private int intValue2;

   public AmbientEmitter() {
      this.particleEmitterEngine.intValue5 = 1536;
      this.ribbonTrailEngine.x = true;
      this.particleStyle.intValue5 = 1536;
      this.particleStyle.intValue4 = 4;
      this.particleStyle.doubleValue10 = this.particleStyle.doubleValue11 = this.particleStyle.doubleValue9 = 0.0;
      this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.FADE_IN_OUT;
      this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.PULSE;
   }

   public void clear() {
      this.particleEmitterEngine.clearCounts();
      this.ribbonTrailEngine.clear();
      Arrays.fill(this.vec3ds, null);
      Arrays.fill(this.vec3ds2, null);
      Arrays.fill(this.vec3ds3, null);
      Arrays.fill(this.vec3ds4, null);
      Arrays.fill(this.doubles, 0.0);
      Arrays.fill(this.doubles2, 0.0);
      Arrays.fill(this.doubles3, 0.0);
      Arrays.fill(this.ints, 0);
      Arrays.fill(this.sparks, null);
      this.intValue = 0;
      this.flag = false;
      this.doubleValue = 0.0;
      this.intValue2 = 0;
      this.vec3d = null;
      this.config = null;
   }

   private Vec3d randomSpawnPoint(Vec3d vec, AmbientEmitter.Config config2) {
      return randomPointAround(vec, config2.radius, config2.height, this.random);
   }

   public static Vec3d randomPointAround(Vec3d vec2, double d, double d2, Random random2) {
      double d3 = random2.nextDouble() * Math.PI * 2.0;
      double d4 = Math.sqrt(0.04 + random2.nextDouble() * 0.96) * d;
      return vec2.add(Math.cos(d3) * d4, (random2.nextDouble() - 0.5) * d2, Math.sin(d3) * d4);
   }

   public void spawn(Vec3d vec3, AmbientEmitter.Config config3) {
      if (this.vec3d != null
         && (
            vec3.squaredDistanceTo(this.vec3d) > 4096.0
               || this.config.sparkles != config3.sparkles
               || this.config.comets != config3.comets
               || this.config.radius != config3.radius
               || this.config.height != config3.height
               || this.config.cometCount != config3.cometCount
               || this.config.maximum != config3.maximum
               || this.config.verticalTravel != config3.verticalTravel
               || this.config.sidewaysTravel != config3.sidewaysTravel
               || this.config.motionPeriod != config3.motionPeriod
         )) {
         this.clear();
      }

      int i = this.vec3d == null ? 1 : 0;
      this.vec3d = vec3;
      this.config = config3;
      this.intValue2++;
      int i2 = config3.comets ? Math.clamp((long)config3.cometCount, 0, this.vec3ds.length) : 0;
      this.particleEmitterEngine.intValue5 = Math.clamp((long)config3.maximum, 128, 2048) - i2;
      this.particleEmitterEngine.step(config3.speed);
      this.ribbonTrailEngine.prune();
      this.particleStyle.intValue2 = ColorMath.withAlpha(config3.color, config3.opacity);
      this.particleStyle.intValue3 = ColorMath.withAlpha(config3.tailColor, config3.opacity * 0.35);
      this.particleStyle.flag3 = config3.bloom;
      this.particleStyle.doubleValue25 = config3.radius * 2.0 + config3.height + 8.0;
      if (config3.sparkles) {
         int i3 = this.particleEmitterEngine.intValue5 - i2 * 3;
         this.particleStyle.intValue5 = 2048;
         this.doubleValue = this.doubleValue + config3.rate * 0.05;
         int i4 = (int)this.doubleValue + (i != 0 ? (int)Math.min((double)i3, config3.rate * config3.lifetime * 0.825) : 0);
         this.doubleValue = this.doubleValue - (int)this.doubleValue;
         this.particleStyle.x = config3.lifetime * 0.65;
         this.particleStyle.doubleValue2 = config3.lifetime;
         this.particleStyle.doubleValue3 = config3.size * 0.6;
         this.particleStyle.doubleValue4 = config3.size;
         this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.FADE_IN_OUT;
         this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.PULSE;
         this.particleStyle.doubleValue7 = this.particleStyle.doubleValue13 = 0.0;
         this.particleStyle.doubleValue22 = config3.verticalTravel * 0.5;
         this.particleStyle.doubleValue23 = config3.sidewaysTravel * 0.5;
         this.particleStyle.doubleValue24 = config3.motionPeriod;
         this.particleStyle.intValue = 1;
         int i5 = Math.max(0, i3 - this.particleEmitterEngine.getCount());

         for (int i6 = 0; i6 < Math.min(i5, i4); i6++) {
            this.particleStyle.shape = (this.intValue2 + i6) % 3 == 0 ? ParticleEmitterEngine.Shape.Star : ParticleEmitterEngine.Shape.Glow;
            this.particleEmitterEngine.emit(this.randomSpawnPoint(vec3, config3), this.particleStyle);
         }
      }

      for (int i7 = 0; i7 < this.vec3ds.length; i7++) {
         if (i7 >= i2) {
            this.vec3ds[i7] = this.vec3ds3[i7] = this.vec3ds4[i7] = null;
            this.ribbonTrailEngine.remove(i7);
         } else {
            if (this.vec3ds[i7] != null
               && !(Math.hypot(this.vec3ds3[i7].x - vec3.x, this.vec3ds3[i7].z - vec3.z) > config3.radius * 1.4)
               && !(Math.abs(this.vec3ds3[i7].y - vec3.y) > config3.height * 0.7)
               && !(this.doubles[i7] > 12.0)) {
               this.vec3ds4[i7] = this.vec3ds[i7];
            } else {
               this.ribbonTrailEngine.remove(i7);
               this.vec3ds3[i7] = this.randomSpawnPoint(vec3, config3);
               double d5 = this.random.nextDouble() * Math.PI * 2.0;
               this.vec3ds2[i7] = new Vec3d(Math.cos(d5), (this.random.nextDouble() - 0.5) * 0.4, Math.sin(d5));
               this.doubles[i7] = 0.0;
               this.ints[i7] = 0;
               this.vec3ds4[i7] = null;
               this.doubles2[i7] = this.random.nextDouble() * Math.PI * 2.0;
            }

            this.ints[i7]++;
            if (config3.speed > 0.0) {
               this.doubles[i7] = this.doubles[i7] + 0.05;
            }

            this.doubles2[i7] = this.doubles2[i7] + 0.05 * config3.speed * Math.PI * 2.0 / config3.motionPeriod;
            this.vec3ds3[i7] = this.vec3ds3[i7].add(this.vec3ds2[i7].multiply(config3.speed * 0.01));
            double d6 = this.doubles2[i7];
            this.vec3ds[i7] = this.vec3ds3[i7]
               .add(
                  Math.sin(d6 * 0.83) * config3.sidewaysTravel * 0.5,
                  Math.sin(d6) * config3.verticalTravel * 0.5,
                  Math.cos(d6 * 0.67) * config3.sidewaysTravel * 0.5
               );
            double d7 = this.doubles3[i7] = fadeFactor(this.ints[i7] * 0.05, this.doubles[i7], this.vec3ds3[i7], vec3, config3);
            RibbonTrailEngine.Snapshot snapshot = new RibbonTrailEngine.Snapshot(
               config3.trailLength,
               config3.trailWidth,
               ColorMath.withAlpha(config3.color, config3.opacity * d7),
               ColorMath.withAlpha(config3.tailColor, config3.opacity * 0.3 * d7),
               config3.bloom,
               true,
               ParticleStyle.Blend.ADDITIVE,
               RibbonTrailEngine.Taper.HEAD_HEAVY,
               ParticleCurves.FadeCurve.LINEAR
            );
            this.ribbonTrailEngine.track(i7, this.vec3ds[i7], snapshot);
            this.particleStyle.shape = ParticleEmitterEngine.Shape.Glow;
            this.particleStyle.intValue5 = 2048;
            this.particleStyle.intValue = 1;
            this.particleStyle.x = this.particleStyle.doubleValue2 = 0.15;
            this.particleStyle.doubleValue3 = this.particleStyle.doubleValue4 = config3.size * 1.6;
            this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.LINEAR;
            this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.SHRINK;
            this.particleStyle.intValue2 = ColorMath.withAlpha(config3.color, config3.opacity * d7);
            this.particleStyle.intValue3 = ColorMath.withAlpha(config3.tailColor, config3.opacity * 0.35 * d7);
            this.particleStyle.doubleValue7 = this.particleStyle.doubleValue13 = 0.0;
            this.particleStyle.doubleValue22 = this.particleStyle.doubleValue23 = 0.0;
            this.particleEmitterEngine.emit(this.vec3ds[i7], this.particleStyle);
         }
      }
   }

   public void tickPosition(Vec3d vec4, float f, Frustum frustum) {
      this.particleEmitterEngine.prepare(vec4, f, frustum);
      this.ribbonTrailEngine.tick(vec4, f);
      this.intValue = 0;
      this.flag = false;
      if (this.config != null) {
         double d8 = this.config.radius * 2.0 + this.config.height + 8.0;

         for (int i8 = 0; i8 < this.vec3ds.length; i8++) {
            if (this.vec3ds[i8] != null) {
               Vec3d vec5 = this.vec3ds4[i8] == null ? this.vec3ds[i8] : this.vec3ds4[i8].lerp(this.vec3ds[i8], f);
               if (!(vec5.squaredDistanceTo(vec4) > d8 * d8)) {
                  double d9 = this.config.size * 0.65;
                  if (frustum == null || frustum.isVisible(new Box(vec5.x - d9, vec5.y - d9, vec5.z - d9, vec5.x + d9, vec5.y + d9, vec5.z + d9))) {
                     int i9 = ColorMath.withAlpha(this.config.color, this.config.opacity * this.doubles3[i8]);
                     i9 = ColorMath.lerpColor(i9, i9 & 0xFF000000 | 16777215, 0.7);
                     if (i9 >>> 24 != 0) {
                        this.sparks[this.intValue++] = new AmbientEmitter.Spark(vec5, d9, i9);
                     }
                  }
               }
            }
         }

         this.flag = this.intValue > 0 && this.config.bloom;
      }
   }

   public boolean hasContent() {
      return this.particleEmitterEngine.hasPending() || this.ribbonTrailEngine.isActive() || this.flag;
   }

   public boolean hasParticles() {
      return this.particleEmitterEngine.isActive();
   }

   public int particleCount() {
      return this.particleEmitterEngine.getCount() + this.activeCount();
   }

   public int activeCount() {
      int i10 = 0;

      for (Vec3d vec6 : this.vec3ds) {
         if (vec6 != null) {
            i10++;
         }
      }

      return i10;
   }

   public int ribbonCount() {
      return this.ribbonTrailEngine.segmentCount();
   }

   public Vec3d positionAt(int i11) {
      return this.vec3ds[i11];
   }

   public Vec3d sparkPosition(int i12) {
      return this.sparks[i12].position;
   }

   public int getCapacity() {
      return this.intValue;
   }

   public double sparkAge(int i13) {
      return this.doubles3[i13];
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, Vec3d vec7, float f2, boolean flag2) {
      this.particleEmitterEngine.render(effectGeometryRenderer, vec7, f2, flag2);
      this.ribbonTrailEngine.render(effectGeometryRenderer, f2, flag2);
      if (!flag2 || this.flag) {
         effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);

         for (int i14 = 0; i14 < this.intValue; i14++) {
            AmbientEmitter.Spark spark = this.sparks[i14];
            effectGeometryRenderer.spriteShaped(spark.position.x, spark.position.y, spark.position.z, spark.size, 0.0, spark.color, ParticleEmitterEngine.Shape.Circle, 0.0, 0.0, 0.0);
         }

         effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
      }
   }

   private static double fadeFactor(double d10, double d11, Vec3d vec8, Vec3d vec9, AmbientEmitter.Config config4) {
      double d12 = Math.hypot(vec8.x - vec9.x, vec8.z - vec9.z);
      double d13 = Math.abs(vec8.y - vec9.y);
      return ParticleCurves.smoothstep(d10 / 0.15)
         * ParticleCurves.smoothstep((12.0 - d11) / 0.35)
         * ParticleCurves.smoothstep((config4.radius * 1.4 - d12) / (config4.radius * 0.15))
         * ParticleCurves.smoothstep((config4.height * 0.7 - d13) / (config4.height * 0.1));
   }

   public record Config(
      boolean sparkles,
      boolean comets,
      double radius,
      double height,
      double rate,
      double lifetime,
      double speed,
      double size,
      int cometCount,
      double trailLength,
      double trailWidth,
      int color,
      int tailColor,
      double opacity,
      boolean bloom,
      double verticalTravel,
      double sidewaysTravel,
      double motionPeriod,
      int maximum
   ) {
   }

   private record Spark(Vec3d position, double size, int color) {
   }
}
