package com.larpclient;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.util.math.Vec3d;

public final class RibbonTrailEngine {
   private static final int INT_VALUE = 128;
   private static final int y = 32;
   private final Map<Integer, RibbonTrailEngine.State> stateByInteger = new LinkedHashMap<>();
   private long longValue;
   public RibbonTrailEngine.Taper taper = RibbonTrailEngine.Taper.TAPER_TAIL;
   public ParticleCurves.FadeCurve fadeCurve = ParticleCurves.FadeCurve.LINEAR;
   public ParticleStyle.Blend blend = ParticleStyle.Blend.ALPHA;
   public double doubleValue = 1.2;
   public double doubleValue2 = 0.12;
   public boolean flag = true;
   public boolean flag2 = true;
   public boolean x;
   private boolean flag3;
   public int intValue;
   public int z;

   public RibbonTrailEngine() {
      this.intValue = GuiTheme.intValue;
      this.z = GuiTheme.intValue2;
      ClientLog.info("Trails", "Ribbon engine initialized: 32 sources, 128 points per source");
   }

   public boolean hasGlow() {
      for (RibbonTrailEngine.State state3 : this.stateByInteger.values()) {
         if (state3.snapshot == null ? this.flag : state3.snapshot.glow()) {
            return true;
         }
      }

      return false;
   }

   public boolean isActive() {
      return this.flag3;
   }

   public boolean isEmpty() {
      return this.stateByInteger.isEmpty();
   }

   public int size() {
      return this.stateByInteger.size();
   }

   public int segmentCount() {
      return this.stateByInteger.values().stream().mapToInt(arg -> arg.intValue2).sum();
   }

   public void clear() {
      this.stateByInteger.clear();
      this.longValue = 0L;
      this.flag3 = false;
   }

   public void remove(int i) {
      this.stateByInteger.remove(i);
   }

   public void prune() {
      this.longValue++;
      this.stateByInteger
         .values()
         .removeIf(
            arg2 -> {
               while (
                  arg2.intValue2 > 0
                     && this.longValue - arg2.longs[arg2.intValue] > (arg2.snapshot == null ? this.doubleValue : arg2.snapshot.lifetime()) * 20.0
               ) {
                  arg2.intValue = (arg2.intValue + 1) % 128;
                  arg2.intValue2--;
               }

               return arg2.intValue2 == 0;
            }
         );
   }

   public void ensureTrail(int i2, Vec3d vec) {
      RibbonTrailEngine.State state4 = this.stateByInteger.get(i2);
      if (state4 == null) {
         if (this.stateByInteger.size() >= 32) {
            return;
         }

         state4 = new RibbonTrailEngine.State();
         this.stateByInteger.put(i2, state4);
      }

      if (state4.intValue2 > 0) {
         Vec3d vec2 = state4.vec3ds[(state4.intValue + state4.intValue2 - 1) % 128];
         double d = vec2.squaredDistanceTo(vec);
         if (d > 64.0) {
            state4.intValue = state4.intValue2 = 0;
         } else if (d < 4.0E-4) {
            return;
         }
      }

      if (state4.intValue2 == 128) {
         state4.intValue = (state4.intValue + 1) % 128;
         state4.intValue2--;
      }

      int i3 = (state4.intValue + state4.intValue2++) % 128;
      state4.vec3ds[i3] = vec;
      state4.longs[i3] = this.longValue;
   }

   public void track(int i4, Vec3d vec3, RibbonTrailEngine.Snapshot snapshot2) {
      this.ensureTrail(i4, vec3);
      RibbonTrailEngine.State state5 = this.stateByInteger.get(i4);
      if (state5 != null) {
         state5.snapshot = snapshot2;
      }
   }

   public void tick(Vec3d vec4, float f) {
      this.flag3 = false;
      double d2 = RenderClock.getTime();

      for (RibbonTrailEngine.State state6 : this.stateByInteger.values()) {
         state6.state2.clear();
         state6.state2.doubleValue = 4096.0;
         RibbonTrailEngine.Snapshot snapshot3 = state6.snapshot;
         double d3 = snapshot3 == null ? this.doubleValue : snapshot3.lifetime();
         double d4 = snapshot3 == null ? this.doubleValue2 : snapshot3.width();
         int i5 = snapshot3 == null ? this.intValue : snapshot3.from();
         int i6 = snapshot3 == null ? this.z : snapshot3.to();
         boolean flag4 = snapshot3 == null ? this.flag2 : snapshot3.smoothing();
         RibbonTrailEngine.Taper taper2 = snapshot3 == null ? this.taper : snapshot3.widthCurve();
         ParticleCurves.FadeCurve fadeCurve2 = snapshot3 == null ? this.fadeCurve : snapshot3.alphaCurve();
         state6.blend = snapshot3 == null ? this.blend : snapshot3.blend();
         state6.flag = snapshot3 == null ? this.flag : snapshot3.glow();
         state6.flag2 = this.x;

         for (int i7 = 1; i7 < state6.intValue2; i7++) {
            int i8 = (state6.intValue + i7 - 1) % 128;
            int i9 = (state6.intValue + i7) % 128;
            Vec3d vec5 = state6.vec3ds[i8];
            Vec3d vec6 = state6.vec3ds[i9];
            if (i7 == state6.intValue2 - 1 && state6.longs[i9] == this.longValue) {
               vec6 = vec5.lerp(vec6, f);
            }

            double d5 = Math.clamp(1.0 - ((float)this.longValue + f - (float)state6.longs[i8]) / (d3 * 20.0), 0.0, 1.0);
            double d6 = Math.clamp(1.0 - ((float)this.longValue + f - (float)state6.longs[i9]) / (d3 * 20.0), 0.0, 1.0);
            if (i7 == 1) {
               this.emitSegment(state6.state2, vec5, d5, i5, i6, fadeCurve2, taper2, d4, d2);
            }

            int i10 = flag4 ? 4 : 1;
            if (i10 > 1) {
               Vec3d vec7 = i7 > 1 ? state6.vec3ds[(state6.intValue + i7 - 2) % 128] : vec5.add(vec5.subtract(vec6));
               Vec3d vec8 = i7 < state6.intValue2 - 1 ? state6.vec3ds[(state6.intValue + i7 + 1) % 128] : vec6.add(vec6.subtract(vec5));
               state6.state.setPoints(vec7, vec5, vec6, vec8);
            }

            for (int i11 = 1; i11 <= i10; i11++) {
               double d7 = (double)i11 / i10;
               Vec3d vec9 = i10 == 1 ? vec6 : state6.state.sample(d7);
               this.emitSegment(state6.state2, vec9, d5 + (d6 - d5) * d7, i5, i6, fadeCurve2, taper2, d4, d2);
            }
         }

         if (taper2 != RibbonTrailEngine.Taper.CONSTANT) {
            state6.state2.shade();
         }

         state6.state2.addPoint(vec4);
         state6.x = isFarEnough(state6.state2, vec4);
         if (state6.flag && state6.x) {
            this.flag3 = true;
         }
      }
   }

   private static boolean isFarEnough(RibbonCapacity.State2 state22, Vec3d vec10) {
      for (int i12 = 1; i12 < state22.intValue; i12++) {
         if (state22.vec3ds[i12 - 1].squaredDistanceTo(vec10) <= 4096.0
            && state22.vec3ds[i12 - 1].squaredDistanceTo(state22.vec3ds[i12]) >= 1.0E-10
            && (state22.doubles[i12 - 1] > 0.0 || state22.doubles[i12] > 0.0)
            && (state22.ints[i12 - 1] >>> 24 > 0 || state22.ints[i12] >>> 24 > 0)) {
            return true;
         }
      }

      return false;
   }

   private void emitSegment(
      RibbonCapacity.State2 state23,
      Vec3d vec11,
      double d8,
      int i13,
      int i14,
      ParticleCurves.FadeCurve fadeCurve3,
      RibbonTrailEngine.Taper taper3,
      double d9,
      double d10
   ) {
      int i15 = ColorMath.fade(ColorMath.lerpColor(i14, i13, d8), fadeCurve3.apply(1.0 - d8));
      double d11 = d9 * this.taper(d8, taper3);
      if (this.x) {
         d11 *= (1.0 + 0.075 * Math.sin(vec11.x * 7.0 + vec11.y * 3.0 + vec11.z * 5.0 - d10 * 1.7)) * (1.0 + 0.3 * d8);
         i15 = ColorMath.fade(i15, d8 * d8);
      }

      state23.add(vec11, d11, i15);
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, float f2, boolean flag5) {
      long l = DebugProfiler.startTimer();

      for (RibbonTrailEngine.State state7 : this.stateByInteger.values()) {
         if (state7.x && (!flag5 || state7.flag)) {
            effectGeometryRenderer.blend(state7.blend);
            effectGeometryRenderer.particleColored(state7.state2, state7.flag2);
         }
      }

      effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
      DebugProfiler.addSample("Trails", l);
   }

   private double taper(double d12, RibbonTrailEngine.Taper taper4) {
      return switch (taper4) {
         case CONSTANT -> 1.0;
         case TAPER_TAIL -> d12 * d12;
         case TAPER_BOTH -> Math.sin(Math.PI * d12);
         case HEAD_HEAVY -> Math.pow(d12, 3.0) * 1.4;
      };
   }

   public record Snapshot(
      double lifetime,
      double width,
      int from,
      int to,
      boolean glow,
      boolean smoothing,
      ParticleStyle.Blend blend,
      RibbonTrailEngine.Taper widthCurve,
      ParticleCurves.FadeCurve alphaCurve
   ) {
      public Snapshot(
         double lifetime,
         double width,
         int from,
         int to,
         boolean glow,
         boolean smoothing,
         ParticleStyle.Blend blend,
         RibbonTrailEngine.Taper widthCurve,
         ParticleCurves.FadeCurve alphaCurve
      ) {
         if (Double.isFinite(lifetime) && !(lifetime <= 0.0) && Double.isFinite(width) && !(width <= 0.0)) {
            Objects.requireNonNull(blend);
            Objects.requireNonNull(widthCurve);
            Objects.requireNonNull(alphaCurve);
            this.lifetime = lifetime;
            this.width = width;
            this.from = from;
            this.to = to;
            this.glow = glow;
            this.smoothing = smoothing;
            this.blend = blend;
            this.widthCurve = widthCurve;
            this.alphaCurve = alphaCurve;
         } else {
            throw new IllegalArgumentException("Trail lifetime and width must be finite and positive");
         }
      }
   }

   private static final class State {
      final Vec3d[] vec3ds = new Vec3d[128];
      final long[] longs = new long[128];
      int intValue;
      int intValue2;
      RibbonTrailEngine.Snapshot snapshot;
      final RibbonCapacity.State2 state2 = new RibbonCapacity.State2(512);
      final RibbonCapacity.State state = new RibbonCapacity.State();
      ParticleStyle.Blend blend;
      boolean flag;
      boolean flag2;
      boolean x;
   }

   public static enum Taper {
      CONSTANT,
      TAPER_TAIL,
      TAPER_BOTH,
      HEAD_HEAVY;
   }
}
