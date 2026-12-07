package com.larpclient;

import java.util.Arrays;
import java.util.Random;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class CelestialEffectEngine {
   public static final int INT_VALUE = 256;
   public static final int INT_VALUE2 = 32;
   public static final int INT_VALUE3 = 12;
   public static final int INT_VALUE4 = 1024;
   public static final int INT_VALUE5 = 4;
   private static final double DOUBLE_VALUE = 0.05;
   private final Random random;
   private final ParticleEmitterEngine particleEmitterEngine = new ParticleEmitterEngine();
   private final ParticleStyle particleStyle = new ParticleStyle();
   private final CelestialEffectEngine.State2[] state2s = new CelestialEffectEngine.State2[256];
   private final CelestialEffectEngine.State[] states = new CelestialEffectEngine.State[256];
   private int intValue;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private int intValue5;
   private int intValue6;
   private double doubleValue;
   private double x;
   private double doubleValue2;
   private Vec3d vec3d;
   private Vec3d vec3d2 = Vec3d.ZERO;
   private CelestialEffectEngine.Snapshot snapshot;
   private boolean flag;
   private float floatValue;

   public CelestialEffectEngine() {
      this(new Random());
   }

   public CelestialEffectEngine(Random random2) {
      this.random = random2;
      this.particleEmitterEngine.intValue5 = 1024;
      this.particleStyle.intValue5 = 2048;
      this.particleStyle.intValue4 = 7;

      for (int i = 0; i < this.state2s.length; i++) {
         this.state2s[i] = new CelestialEffectEngine.State2();
         this.states[i] = new CelestialEffectEngine.State();
      }
   }

   public void clear() {
      for (CelestialEffectEngine.State2 state2 : this.state2s) {
         Arrays.fill(state2.vec3ds, null);
         state2.vec3d = state2.vec3d2 = state2.vec3d3 = null;
         state2.hit = null;
      }

      for (CelestialEffectEngine.State state : this.states) {
         Arrays.fill(state.vec3ds, null);
         state.intValue = 0;
      }

      this.particleEmitterEngine.clearCounts();
      this.intValue = this.intValue2 = this.intValue3 = this.intValue4 = this.intValue5 = this.intValue6 = 0;
      this.doubleValue = this.x = this.doubleValue2 = 0.0;
      this.vec3d = null;
      this.snapshot = null;
      this.flag = false;
   }

   public void update(Vec3d vec, CelestialEffectEngine.Snapshot snapshot2, boolean flag4, WorldRaycast.Caster caster) {
      if (this.snapshot != null && (this.snapshot.style != snapshot2.style || this.vec3d.squaredDistanceTo(vec) > 4096.0)) {
         this.clear();
      }

      if (this.snapshot != null && (this.snapshot.speed != snapshot2.speed || this.snapshot.impacts != snapshot2.impacts)) {
         for (int i2 = 0; i2 < this.intValue; i2++) {
            this.state2s[i2].hit = null;
            this.state2s[i2].doubleValue5 = 0.0;
         }
      }

      this.vec3d = vec;
      this.snapshot = snapshot2;
      this.intValue4 = 0;
      this.doubleValue2 = this.x;
      this.x = this.x + Math.clamp((flag4 ? 1 : 0) - this.x, -0.075, 0.075);
      this.particleEmitterEngine.step(snapshot2.speed);
      if (snapshot2.impacts && caster != null && snapshot2.speed > 0.0) {
         int i5 = 0;

         while (i5++ < this.intValue && this.intValue4 < 4 && this.intValue > 0) {
            if (this.intValue3 >= this.intValue) {
               this.intValue3 = 0;
            }

            CelestialEffectEngine.State2 state22 = this.state2s[this.intValue3++];
            if (state22.flag && state22.hit == null && !(state22.doubleValue5 > state22.doubleValue + 0.15)) {
               double d = state22.vec3d3.length() * snapshot2.speed;
               double d2 = Math.min(state22.doubleValue2, state22.doubleValue + 7.5 / Math.max(0.01, d));
               Vec3d vec2 = state22.vec3d;
               Vec3d vec3 = state22.vec3d.add(state22.vec3d3.multiply((d2 - state22.doubleValue) * snapshot2.speed));
               this.intValue4++;
               state22.hit = caster.cast(vec2, vec3);
               state22.doubleValue5 = d2;
               if (state22.hit != null) {
                  state22.doubleValue6 = state22.doubleValue + vec2.distanceTo(state22.hit.point()) / d;
               }
            }
         }
      }

      int i6 = 0;

      while (i6 < this.intValue) {
         CelestialEffectEngine.State2 state23 = this.state2s[i6];
         state23.vec3d2 = state23.vec3d;
         state23.doubleValue += 0.05;
         state23.vec3d = state23.vec3d.add(state23.vec3d3.multiply(0.05 * snapshot2.speed));
         if (state23.hit != null && state23.doubleValue >= state23.doubleValue6) {
            this.spawnImpact(state23.hit, state23.doubleValue3);
            this.resetSlot(i6);
         } else {
            if (snapshot2.style == CelestialEffectEngine.Style.METEOR_SHOWER && !state23.flag2 && state23.doubleValue >= state23.doubleValue2 * 0.62) {
               state23.flag2 = true;
               if (state23.doubleValue4 > 0.65) {
                  this.spawnTrail(state23);
                  state23.doubleValue2 = Math.min(state23.doubleValue2, state23.doubleValue + 0.28);
               }
            }

            if (!(state23.doubleValue >= state23.doubleValue2) && !(state23.vec3d.squaredDistanceTo(this.vec3d) > Math.pow(snapshot2.distance * 1.3, 2.0))) {
               if (snapshot2.style == CelestialEffectEngine.Style.METEOR_SHOWER) {
                  System.arraycopy(state23.vec3ds, 0, state23.vec3ds, 1, 11);
                  state23.vec3ds[0] = state23.vec3d2;
                  state23.intValue = Math.min(12, state23.intValue + 1);
               }

               i6++;
            } else {
               this.resetSlot(i6);
            }
         }
      }

      i6 = snapshot2.style == CelestialEffectEngine.Style.METEOR_SHOWER ? Math.min(32, Math.max(1, snapshot2.maximum * 32 / 256)) : Math.min(snapshot2.maximum, 256);
      double d3 = snapshot2.density
         * (snapshot2.style == CelestialEffectEngine.Style.METEOR_SHOWER ? 2.5 : (snapshot2.style == CelestialEffectEngine.Style.STARDUST ? 42.0 : 62.0));
      this.doubleValue = Math.min(8.0, this.doubleValue + d3 * 0.05 * this.x);
      int i3 = (int)this.doubleValue;
      this.doubleValue -= i3;
      if (snapshot2.style == CelestialEffectEngine.Style.STARDUST) {
         int i7 = Math.min(928, Math.max(32, snapshot2.maximum * 3));

         for (int i4 = 0; i4 < i3 && this.particleEmitterEngine.getCount() < i7; i4++) {
            this.spawnMeteor();
         }
      } else {
         for (int i8 = 0; i8 < i3 && this.intValue < i6; i8++) {
            this.spawnDust();
         }
      }

      DebugProfiler.addTime("Celestial active flights", this.intValue);
      DebugProfiler.addTime("Celestial sprites", this.particleEmitterEngine.getCount());
      DebugProfiler.addTime("Celestial terrain queries", this.intValue4);
   }

   private void resetSlot(int i9) {
      CelestialEffectEngine.State2 state24 = this.state2s[i9];
      this.state2s[i9] = this.state2s[--this.intValue];
      this.state2s[this.intValue] = state24;
      state24.hit = null;
      Arrays.fill(state24.vec3ds, null);
      state24.intValue = 0;
   }

   private void spawnDust() {
      CelestialEffectEngine.State2 state25 = this.state2s[this.intValue++];
      int i10 = this.snapshot.style == CelestialEffectEngine.Style.METEOR_SHOWER ? 1 : 0;
      state25.flag = this.snapshot.impacts && this.random.nextDouble() < (i10 != 0 ? 0.23 : 0.16);
      double d4 = 0.65 + (this.random.nextDouble() - 0.5) * (i10 != 0 ? 0.17 : 0.08);
      double d5 = this.snapshot.wind;
      state25.vec3d3 = i10 != 0
         ? new Vec3d(
               Math.cos(d4) * (18.0 + this.random.nextDouble() * 7.0),
               -8.0 - this.random.nextDouble() * 4.0,
               Math.sin(d4) * (18.0 + this.random.nextDouble() * 7.0)
            )
            .add(d5, 0.0, d5 * 0.4)
         : new Vec3d(d5 * 0.75, -10.0 - this.random.nextDouble() * 5.0, d5 * 0.3);
      Vec3d vec4 = this.vec3d;
      double d6;
      if (i10 != 0) {
         vec4 = this.vec3d.add(-state25.vec3d3.x * 0.65, state25.flag ? 8.0 : Math.min(32.0, this.snapshot.radius * 0.7), -state25.vec3d3.z * 0.65);
         d6 = state25.flag ? 8.0 : 18.0;
      } else {
         vec4 = this.vec3d.add(0.0, 9.0, 0.0);
         d6 = 16.0;
      }

      state25.vec3d = state25.vec3d2 = AmbientEmitter.randomPointAround(
         vec4, state25.flag ? Math.min(12.0, this.snapshot.radius) : this.snapshot.radius, d6, this.random
      );
      state25.doubleValue = 0.0;
      state25.doubleValue2 = i10 != 0 ? 1.6 + this.random.nextDouble() * 1.8 : 2.3 + this.random.nextDouble() * 1.3;
      state25.doubleValue3 = this.snapshot.size * (i10 != 0 ? 0.055 : 0.014) * (0.65 + this.random.nextDouble() * 0.7);
      state25.doubleValue4 = this.random.nextDouble();
      state25.flag2 = false;
      state25.hit = null;
      state25.doubleValue5 = 0.0;
      state25.doubleValue6 = Double.POSITIVE_INFINITY;
      state25.intValue = 0;
   }

   private void nextColor() {
      this.particleStyle.intValue = 1;
      this.particleStyle.intValue2 = this.snapshot.primary;
      this.particleStyle.intValue3 = ColorMath.fade(this.snapshot.secondary, 0.55);
      this.particleStyle.flag3 = this.snapshot.bloom;
      this.particleStyle.doubleValue25 = this.snapshot.distance;
      this.particleStyle.doubleValue16 = this.particleStyle.doubleValue17 = this.particleStyle.doubleValue18 = this.particleStyle.doubleValue7 = this.particleStyle
         .doubleValue9 = 0.0;
      this.particleStyle.doubleValue10 = this.particleStyle.doubleValue11 = this.particleStyle.doubleValue13 = this.particleStyle.doubleValue14 = this.particleStyle
         .doubleValue15 = 0.0;
      this.particleStyle.doubleValue22 = this.particleStyle.doubleValue23 = 0.0;
      this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.FADE_IN_OUT;
      this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.PULSE;
      this.particleStyle.shape = ParticleEmitterEngine.Shape.Glow;
   }

   private void spawnMeteor() {
      this.nextColor();
      this.particleStyle.shape = this.random.nextDouble() < 0.2 ? ParticleEmitterEngine.Shape.Star : ParticleEmitterEngine.Shape.Glow;
      this.particleStyle.x = 3.0;
      this.particleStyle.doubleValue2 = 6.0;
      this.particleStyle.doubleValue3 = this.snapshot.size * 0.022;
      this.particleStyle.doubleValue4 = this.snapshot.size * 0.07;
      this.particleStyle.doubleValue16 = this.snapshot.wind * 0.12;
      this.particleStyle.doubleValue18 = this.snapshot.wind * 0.05;
      this.particleStyle.doubleValue22 = 0.35 + this.random.nextDouble() * 0.5;
      this.particleStyle.doubleValue23 = 0.4 + this.random.nextDouble();
      this.particleStyle.doubleValue24 = 4.0 + this.random.nextDouble() * 4.0;
      this.particleStyle.intValue2 = ColorMath.fade(
         ColorMath.lerpColor(this.snapshot.primary, this.snapshot.secondary, this.random.nextDouble()), 0.4 + this.random.nextDouble() * 0.5
      );
      int i11 = this.random.nextDouble() < 0.22 ? 1 : 0;
      this.particleEmitterEngine
         .emit(
            AmbientEmitter.randomPointAround(
               this.vec3d,
               i11 != 0 ? Math.min(3.0, this.snapshot.radius * 0.16) : this.snapshot.radius,
               i11 != 0 ? 4.0 : Math.min(20.0, this.snapshot.radius),
               this.random
            ),
            this.particleStyle
         );
   }

   private void spawnTrail(CelestialEffectEngine.State2 state26) {
      this.nextColor();
      this.particleStyle.shape = ParticleEmitterEngine.Shape.Spark;
      this.particleStyle.intValue = 3;
      this.particleStyle.x = 0.25;
      this.particleStyle.doubleValue2 = 0.55;
      this.particleStyle.doubleValue3 = state26.doubleValue3 * 0.65;
      this.particleStyle.doubleValue4 = state26.doubleValue3;
      this.particleStyle.doubleValue7 = 1.4;
      this.particleStyle.doubleValue10 = 2.0;
      this.particleStyle.doubleValue11 = 0.4;
      this.particleStyle.doubleValue16 = state26.vec3d3.x * 0.65;
      this.particleStyle.doubleValue17 = state26.vec3d3.y * 0.65;
      this.particleStyle.doubleValue18 = state26.vec3d3.z * 0.65;
      this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.LINEAR;
      this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.SHRINK;
      this.particleEmitterEngine.emit(state26.vec3d, this.particleStyle);
      this.intValue6++;
   }

   private void spawnImpact(WorldRaycast.Hit hit2, double d7) {
      this.nextColor();
      this.particleStyle.shape = ParticleEmitterEngine.Shape.Ring;
      this.particleStyle.y = hit2.normal();
      this.particleStyle.x = this.particleStyle.doubleValue2 = 0.42;
      this.particleStyle.doubleValue19 = Math.clamp(d7 * 7.0, 0.12, 0.45);
      this.particleStyle.doubleValue20 = 0.015;
      this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.HOLD_FADE;
      this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.CONSTANT;
      this.particleStyle.intValue2 = ColorMath.fade(this.snapshot.primary, 0.5);
      this.particleStyle.intValue3 = ColorMath.fade(this.snapshot.secondary, 0.1);
      Vec3d vec5 = hit2.point().add(hit2.normal().multiply(0.012));
      this.particleEmitterEngine.emit(vec5, this.particleStyle);
      this.particleStyle.shape = ParticleEmitterEngine.Shape.Glow;
      this.particleStyle.intValue = 2;
      this.particleStyle.x = 0.18;
      this.particleStyle.doubleValue2 = 0.32;
      this.particleStyle.doubleValue3 = 0.025;
      this.particleStyle.doubleValue4 = 0.045;
      this.particleStyle.doubleValue19 = 1.0;
      this.particleStyle.doubleValue17 = 0.2;
      this.particleStyle.doubleValue7 = 0.35;
      this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.SHRINK;
      this.particleEmitterEngine.emit(vec5, this.particleStyle);
      this.intValue5++;
   }

   public void tick(Vec3d vec6, float f, Frustum frustum) {
      long l = DebugProfiler.startTimer();
      this.vec3d2 = vec6;
      this.floatValue = Math.clamp(f, 0.0F, 1.0F);
      this.intValue2 = 0;
      this.flag = false;
      this.particleEmitterEngine.prepare(vec6, this.floatValue, frustum);
      if (this.snapshot != null) {
         double d8 = this.doubleValue2 + (this.x - this.doubleValue2) * this.floatValue;

         for (int i12 = 0; i12 < this.intValue; i12++) {
            CelestialEffectEngine.State2 state27 = this.state2s[i12];
            Vec3d vec7 = state27.vec3d2.lerp(state27.vec3d, this.floatValue);
            double d9 = Math.max(0.0, state27.doubleValue - 0.05 + this.floatValue * 0.05);
            double d10 = vec7.distanceTo(vec6);
            double d11 = fade(d9, state27.doubleValue2)
               * ParticleCurves.smoothstep((this.snapshot.distance - d10) / Math.max(2.0, this.snapshot.distance * 0.18))
               * d8;
            if (!(d11 < 0.005)) {
               int i13 = this.snapshot.style == CelestialEffectEngine.Style.METEOR_SHOWER ? 1 : 0;
               Vec3d vec8 = i13 != 0 && state27.intValue > 0
                  ? state27.vec3ds[state27.intValue - 1]
                  : vec7.subtract(state27.vec3d3.multiply(0.045 + state27.doubleValue4 * 0.025));
               double d12 = Math.max(0.1, state27.doubleValue3 * 3.0);
               if (frustum == null || frustum.isVisible(new Box(vec7, vec8).expand(d12))) {
                  CelestialEffectEngine.State state3 = this.states[this.intValue2++];
                  state3.y = state27.doubleValue3;
                  state3.flag = i13 != 0;
                  state3.intValue2 = ColorMath.fade(
                     ColorMath.lerpColor(this.snapshot.primary, this.snapshot.primary & 0xFF000000 | 16777215, i13 != 0 ? 0.55 : 0.18),
                     d11 * (i13 != 0 ? 0.95 : 0.6)
                  );
                  state3.intValue3 = ColorMath.fade(this.snapshot.secondary, d11 * (i13 != 0 ? 0.6 : 0.3));
                  if (state3.intValue2 >>> 24 == 0 && state3.intValue3 >>> 24 == 0) {
                     this.intValue2--;
                  } else {
                     state3.vec3ds[0] = vec7;
                     state3.intValue = 1;
                     if (i13 != 0) {
                        for (int i14 = 0; i14 < state27.intValue; i14++) {
                           state3.vec3ds[state3.intValue++] = state27.vec3ds[i14];
                        }
                     } else {
                        state3.vec3ds[state3.intValue++] = vec8;
                     }
                  }
               }
            }
         }

         this.flag = this.snapshot.bloom && (this.intValue2 > 0 || this.particleEmitterEngine.hasPending());
         DebugProfiler.addTime("Celestial prepared flights", this.intValue2);
         DebugProfiler.addTime("Celestial ribbon segments", this.activeCount());
         DebugProfiler.addTime("Celestial culled flights", this.intValue - this.intValue2);
         DebugProfiler.addSample("Celestial prepare", l);
      }
   }

   public static double fade(double d13, double d14) {
      return ParticleCurves.smoothstep(d13 / 0.22) * ParticleCurves.smoothstep((d14 - d13) / 0.45);
   }

   public boolean isActive() {
      return this.flag;
   }

   public boolean hasParticles() {
      return this.particleEmitterEngine.isActive();
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag5) {
      if (!flag5 || this.flag) {
         this.particleEmitterEngine.render(effectGeometryRenderer, this.vec3d2, this.floatValue, flag5);
         effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);

         for (int i15 = 0; i15 < this.intValue2; i15++) {
            CelestialEffectEngine.State state4 = this.states[i15];

            for (int i16 = 1; i16 < state4.intValue; i16++) {
               Vec3d vec9 = state4.vec3ds[i16 - 1];
               Vec3d vec10 = state4.vec3ds[i16];
               double d15 = 1.0 - (i16 - 1.0) / (state4.intValue - 1);
               double d16 = 1.0 - (double)i16 / (state4.intValue - 1);
               double d17 = state4.y * (state4.flag ? 0.08 + 0.92 * d15 : 1.0);
               double d18 = state4.y * (state4.flag ? 0.08 + 0.92 * d16 : 0.2);
               int i17 = ColorMath.fade(ColorMath.lerpColor(state4.intValue3, state4.intValue2, d15), d15);
               int i18 = ColorMath.fade(ColorMath.lerpColor(state4.intValue3, state4.intValue2, d16), d16);
               effectGeometryRenderer.triangle(vec9.x, vec9.y, vec9.z, vec10.x, vec10.y, vec10.z, d17 * 3.0, d18 * 3.0, ColorMath.fade(i17, 0.15), ColorMath.fade(i18, 0.15));
               effectGeometryRenderer.triangle(vec9.x, vec9.y, vec9.z, vec10.x, vec10.y, vec10.z, d17, d18, i17, i18);
               if (state4.flag) {
                  effectGeometryRenderer.triangle(
                     vec9.x,
                     vec9.y,
                     vec9.z,
                     vec10.x,
                     vec10.y,
                     vec10.z,
                     d17 * 0.26,
                     d18 * 0.26,
                     ColorMath.lerpColor(i17, i17 & 0xFF000000 | 16777215, 0.75),
                     ColorMath.lerpColor(i18, i18 & 0xFF000000 | 16777215, 0.75)
                  );
               }
            }

            if (state4.flag) {
               Vec3d vec11 = state4.vec3ds[0];
               effectGeometryRenderer.spriteShaped(vec11.x, vec11.y, vec11.z, state4.y * 1.5, 0.0, state4.intValue2, ParticleEmitterEngine.Shape.Glow, 0.0, 0.0, 0.0);
            }
         }

         effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
      }
   }

   public int getMeteorCount() {
      return this.intValue;
   }

   public int particleCount() {
      return this.particleEmitterEngine.getCount();
   }

   public int trailCount() {
      int i19 = 0;

      for (int i20 = 0; i20 < this.intValue; i20++) {
         i19 += this.state2s[i20].intValue;
      }

      return i19;
   }

   public int getTrailCount() {
      return this.intValue2;
   }

   public int activeCount() {
      int i21 = 0;

      for (int i22 = 0; i22 < this.intValue2; i22++) {
         i21 += Math.max(0, this.states[i22].intValue - 1);
      }

      return i21;
   }

   public int getDustCount() {
      return this.intValue4;
   }

   public int getQueryCount() {
      return this.intValue5;
   }

   public int getRainCount() {
      return this.intValue6;
   }

   public Vec3d flightPosition(int i23) {
      return this.state2s[i23].vec3d;
   }

   public Vec3d flightVelocity(int i24) {
      return this.state2s[i24].vec3d3;
   }

   public record Snapshot(
      CelestialEffectEngine.Style style,
      double density,
      double radius,
      double speed,
      double size,
      double wind,
      double distance,
      int primary,
      int secondary,
      boolean bloom,
      boolean impacts,
      int maximum
   ) {
   }

   private static final class State {
      final Vec3d[] vec3ds = new Vec3d[13];
      int intValue;
      int intValue2;
      int intValue3;
      double y;
      boolean flag;
   }

   private static final class State2 {
      Vec3d vec3d;
      Vec3d vec3d2;
      Vec3d vec3d3;
      final Vec3d[] vec3ds = new Vec3d[12];
      int intValue;
      double doubleValue;
      double doubleValue2;
      double doubleValue3;
      double doubleValue4;
      double doubleValue5;
      double doubleValue6;
      boolean flag;
      boolean flag2;
      WorldRaycast.Hit hit;
   }

   public static enum Style {
      METEOR_SHOWER,
      STARDUST,
      ASTRAL_RAIN;
   }
}
