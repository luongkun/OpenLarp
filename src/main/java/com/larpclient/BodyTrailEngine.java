package com.larpclient;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.util.math.Vec3d;

public final class BodyTrailEngine {
   static final int INT_VALUE = 128;
   static final int INT_VALUE2 = 16;
   static final int y = 8;
   static final int INT_VALUE3 = 3;
   static final int INT_VALUE4 = 382;
   private final Map<Integer, BodyTrailEngine.State> stateByInteger = new LinkedHashMap<>();
   private long longValue;
   private boolean flag;
   private ParticleStyle.Blend blend = ParticleStyle.Blend.ADDITIVE;
   public BodyTrailEngine.Style style = BodyTrailEngine.Style.AURA;
   public RibbonTrailEngine.Taper taper = RibbonTrailEngine.Taper.TAPER_TAIL;
   public ParticleCurves.FadeCurve fadeCurve = ParticleCurves.FadeCurve.LINEAR;
   public double doubleValue = 1.2;
   public double x = 0.12;
   public boolean flag2 = true;
   public boolean flag3 = true;
   public int intValue;
   public int intValue2;

   public BodyTrailEngine() {
      this.intValue = GuiTheme.intValue;
      this.intValue2 = GuiTheme.intValue2;
      ClientLog.info("Trails", "Body trail engine initialized: {} sources, {} points per source", 16, 128);
   }

   public boolean isEmpty() {
      return this.stateByInteger.isEmpty();
   }

   public int size() {
      return this.stateByInteger.size();
   }

   public int particleCount() {
      return this.stateByInteger.values().stream().mapToInt(arg -> arg.intValue2).sum();
   }

   public boolean isActive() {
      return this.flag;
   }

   public void clear() {
      this.stateByInteger.clear();
      this.longValue = 0L;
      this.flag = false;
   }

   public void prune() {
      this.longValue++;
      this.stateByInteger.values().removeIf(arg2 -> {
         while (arg2.intValue2 > 0 && this.longValue - arg2.longs[arg2.intValue] > this.doubleValue * 20.0) {
            arg2.intValue = (arg2.intValue + 1) % 128;
            arg2.intValue2--;
         }

         return arg2.intValue2 == 0;
      });
   }

   public void track(int i, Vec3d vec, double d, double d2) {
      if (Double.isFinite(vec.x) && Double.isFinite(vec.y) && Double.isFinite(vec.z) && Double.isFinite(d) && Double.isFinite(d2)) {
         d = Math.clamp(d, 0.1, 6.0);
         d2 = Math.clamp(d2, 0.1, 4.0);
         BodyTrailEngine.State state2 = this.stateByInteger.get(i);
         if (state2 == null) {
            if (this.stateByInteger.size() >= 16) {
               return;
            }

            state2 = new BodyTrailEngine.State();
            this.stateByInteger.put(i, state2);
         }

         double d3 = state2.x;
         if (state2.intValue2 > 0) {
            int i2 = (state2.intValue + state2.intValue2 - 1) % 128;
            double d4 = state2.vec3ds[i2].squaredDistanceTo(vec);
            if (d4 > 64.0) {
               state2.intValue = state2.intValue2 = 0;
            } else {
               if (d4 < 4.0E-4 && Math.abs(state2.doubles[i2] - d) < 0.02) {
                  return;
               }

               d3 += Math.sqrt(d4);
            }
         }

         if (state2.intValue2 == 128) {
            state2.intValue = (state2.intValue + 1) % 128;
            state2.intValue2--;
         }

         int i3 = (state2.intValue + state2.intValue2++) % 128;
         state2.vec3ds[i3] = vec;
         state2.doubles[i3] = d;
         state2.doubles2[i3] = d2;
         state2.doubles3[i3] = state2.x = d3;
         state2.longs[i3] = this.longValue;
      }
   }

   public void tick(Vec3d vec2, float f) {
      this.flag = false;
      this.blend = this.style == BodyTrailEngine.Style.SILK ? ParticleStyle.Blend.ALPHA : ParticleStyle.Blend.ADDITIVE;
      double d5 = RenderClock.getTime();

      for (BodyTrailEngine.State state3 : this.stateByInteger.values()) {
         state3.flag = false;
         state3.intValue4 = state3.intValue5 = 0;
         this.updateBody(state3, f);
         if (state3.intValue3 >= 2) {
            switch (this.style) {
               case SILK:
                  this.spawnComet(state3, vec2, d5);
                  break;
               case AURA:
                  this.spawnAura(state3, vec2, d5);
                  break;
               case COMET:
                  this.spawnStardust(state3, vec2, d5);
                  break;
               case HELIX:
                  this.spawnHelix(state3, vec2, d5);
                  break;
               case STARDUST:
                  this.spawnSilk(state3, vec2, d5);
            }

            for (int i4 = 0; i4 < state3.intValue4; i4++) {
               RibbonCapacity.State2 state22 = state3.state2s[i4];
               if (this.taper != RibbonTrailEngine.Taper.CONSTANT) {
                  state22.shade();
               }

               state22.addPoint(vec2);
               state3.booleans2[i4] = isFarEnough(state22, vec2);
               state3.flag = state3.flag | state3.booleans2[i4];
            }

            if (this.flag2 && state3.flag) {
               this.flag = true;
            }
         }
      }
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag4) {
      if (!flag4 || this.flag2) {
         long l = DebugProfiler.startTimer();
         effectGeometryRenderer.blend(this.blend);

         for (BodyTrailEngine.State state4 : this.stateByInteger.values()) {
            if (state4.flag) {
               for (int i5 = 0; i5 < state4.intValue4; i5++) {
                  if (state4.booleans2[i5]) {
                     if (state4.doubles8[i5] >= 0.0) {
                        effectGeometryRenderer.particle(state4.state2s[i5], state4.doubles8[i5]);
                     } else {
                        effectGeometryRenderer.particleColored(state4.state2s[i5], state4.booleans[i5]);
                     }
                  }
               }
            }
         }

         effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);

         for (BodyTrailEngine.State state5 : this.stateByInteger.values()) {
            if (state5.flag) {
               for (int i7 = 0; i7 < state5.intValue5; i7++) {
                  Vec3d vec3 = state5.vec3ds4[i7];
                  int i6 = state5.ints[i7];
                  double d6 = state5.doubles9[i7];
                  effectGeometryRenderer.spriteShaped(vec3.x, vec3.y, vec3.z, d6, 0.0, ColorMath.fade(i6, 0.32), ParticleEmitterEngine.Shape.Glow, 0.0, 0.0, 0.0);
                  effectGeometryRenderer.spriteShaped(
                     vec3.x,
                     vec3.y,
                     vec3.z,
                     d6 * 0.32,
                     0.0,
                     ColorMath.lerpColor(i6, i6 & 0xFF000000 | 16777215, 0.7),
                     ParticleEmitterEngine.Shape.Glow,
                     0.0,
                     0.0,
                     0.0
                  );
               }
            }
         }

         effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
         DebugProfiler.addSample("Body Trails", l);
      }
   }

   private void updateBody(BodyTrailEngine.State state6, float f2) {
      state6.intValue3 = 0;
      if (state6.intValue2 != 0) {
         int i8 = this.flag3 ? 3 : 1;

         for (int i9 = 1; i9 < state6.intValue2; i9++) {
            int i10 = (state6.intValue + i9 - 1) % 128;
            int i11 = (state6.intValue + i9) % 128;
            Vec3d vec4 = state6.vec3ds[i10];
            Vec3d vec5 = state6.vec3ds[i11];
            double d7 = state6.doubles[i11];
            double d8 = state6.doubles2[i11];
            double d9 = state6.doubles3[i11];
            if (i9 == state6.intValue2 - 1 && state6.longs[i11] == this.longValue) {
               vec5 = vec4.lerp(vec5, f2);
               d7 = state6.doubles[i10] + (d7 - state6.doubles[i10]) * f2;
               d8 = state6.doubles2[i10] + (d8 - state6.doubles2[i10]) * f2;
               d9 = state6.doubles3[i10] + (d9 - state6.doubles3[i10]) * f2;
            }

            double d10 = this.lifetimeFor(state6.longs[i10], f2);
            double d11 = this.lifetimeFor(state6.longs[i11], f2);
            if (i9 == 1) {
               this.interpolateTrail(state6, vec4, state6.doubles[i10], state6.doubles2[i10], d10, state6.doubles3[i10]);
            }

            if (i8 > 1) {
               Vec3d vec6 = i9 > 1 ? state6.vec3ds[(state6.intValue + i9 - 2) % 128] : vec4.add(vec4.subtract(vec5));
               Vec3d vec7 = i9 < state6.intValue2 - 1 ? state6.vec3ds[(state6.intValue + i9 + 1) % 128] : vec5.add(vec5.subtract(vec4));
               state6.state.setPoints(vec6, vec4, vec5, vec7);
            }

            for (int i13 = 1; i13 <= i8; i13++) {
               double d13 = (double)i13 / i8;
               this.interpolateTrail(
                  state6,
                  i8 == 1 ? vec5 : state6.state.sample(d13),
                  state6.doubles[i10] + (d7 - state6.doubles[i10]) * d13,
                  state6.doubles2[i10] + (d8 - state6.doubles2[i10]) * d13,
                  d10 + (d11 - d10) * d13,
                  state6.doubles3[i10] + (d9 - state6.doubles3[i10]) * d13
               );
            }
         }

         Vec3d vec8 = null;

         for (int i12 = 0; i12 < state6.intValue3; i12++) {
            Vec3d vec9 = state6.vec3ds2[Math.min(i12 + 1, state6.intValue3 - 1)].subtract(state6.vec3ds2[Math.max(i12 - 1, 0)]);
            double d12 = Math.sqrt(vec9.x * vec9.x + vec9.z * vec9.z);
            Vec3d vec10 = d12 < 1.0E-6 ? (vec8 != null ? vec8 : new Vec3d(1.0, 0.0, 0.0)) : new Vec3d(-vec9.z / d12, 0.0, vec9.x / d12);
            if (vec8 != null && vec10.dotProduct(vec8) < 0.0) {
               vec10 = vec10.multiply(-1.0);
            }

            vec8 = vec10;
            state6.vec3ds3[i12] = vec10;
         }
      }
   }

   private void interpolateTrail(BodyTrailEngine.State state7, Vec3d vec11, double d14, double d15, double d16, double d17) {
      int i14 = state7.intValue3++;
      state7.vec3ds2[i14] = vec11;
      state7.doubles4[i14] = d14;
      state7.doubles5[i14] = d15;
      state7.doubles6[i14] = d16;
      state7.doubles7[i14] = d17;
   }

   private double lifetimeFor(long l2, float f3) {
      return Math.clamp(1.0 - ((float)this.longValue + f3 - (float)l2) / (this.doubleValue * 20.0), 0.0, 1.0);
   }

   private void spawnComet(BodyTrailEngine.State state8, Vec3d vec12, double d18) {
      this.spawnPoints(state8, vec12, 4, 0.1, 0.0, 0.0, d18, false);
      double[] ds = new double[]{0.16, 0.52, 0.88};

      for (int i15 = 0; i15 < ds.length; i15++) {
         RibbonCapacity.State2 state23 = this.newParticle(state8, 0.55, false);

         for (int i16 = 0; i16 < state8.intValue3; i16++) {
            double d19 = state8.doubles6[i16];
            double d20 = state8.doubles4[i16];
            double d21 = state8.doubles7[i16];
            double d22 = 1.0 - d19;
            double d23 = d20 * ds[i15] + Math.sin(d21 * 2.4 + i15 * 2.1 - d18 * 1.6) * 0.09 * d20 * d22;
            double d24 = Math.cos(d21 * 1.8 + i15 * 1.7 - d18 * 1.2) * 0.16 * d22;
            int i17 = ColorMath.lerpColor(this.gradientColor(d19), ColorMath.lerpColor(this.intValue, this.intValue2, 0.5), i15 * 0.18);
            this.emitParticle(state23, state8, i16, d23, d24, this.x * 1.15 * this.fadeCurve(d19), i17, 0.9 * this.fadeCurve.apply(1.0 - d19), vec12);
         }
      }
   }

   private void spawnAura(BodyTrailEngine.State state9, Vec3d vec13, double d25) {
      this.spawnPoints(state9, vec13, 6, 0.24, 3.2, 5.0, d25, true);

      for (int i18 = 0; i18 < 2; i18++) {
         RibbonCapacity.State2 state24 = this.newParticle(state9, -1.0, true);

         for (int i19 = 0; i19 < state9.intValue3; i19++) {
            double d26 = state9.doubles6[i19];
            double d27 = state9.doubles4[i19];
            double d28 = Math.min(1.0, this.fadeCurve(d26));
            double d29 = i18 == 0 ? d27 * 0.97 : d27 * 0.04;
            double d30 = d27 * 0.5;
            double d31 = d30 + (d29 - d30) * (0.25 + 0.75 * d28);
            this.emitParticle(
               state24, state9, i19, d31, 0.0, this.x * 0.55 * this.fadeCurve(d26), this.gradientColor(d26), this.fadeCurve.apply(1.0 - d26), vec13
            );
         }
      }
   }

   private void spawnStardust(BodyTrailEngine.State state10, Vec3d vec14, double d32) {
      double[] ds2 = new double[]{-1.0, 0.0, 1.0};

      for (double d33 : ds2) {
         RibbonCapacity.State2 state25 = this.newParticle(state10, 0.0, false);

         for (int i20 = 0; i20 < state10.intValue3; i20++) {
            double d34 = state10.doubles6[i20];
            double d35 = state10.doubles4[i20];
            double d36 = d34 * d34;
            this.emitParticle(
               state25,
               state10,
               i20,
               d35 * (0.55 + d33 * 0.32 * d36),
               0.0,
               d35 * 0.42 * d36,
               this.gradientColor(d34),
               0.13 * this.fadeCurve.apply(1.0 - d34),
               vec14
            );
         }
      }

      for (int i21 = 0; i21 < 2; i21++) {
         RibbonCapacity.State2 state27 = this.newParticle(state10, -1.0, true);

         for (int i24 = 0; i24 < state10.intValue3; i24++) {
            double d38 = state10.doubles6[i24];
            double d39 = state10.doubles4[i24];
            double d40 = state10.doubles7[i24];
            double d41 = 1.0 - d38;
            double d42 = d40 * 3.0 + i21 * Math.PI - d32 * 3.0;
            this.emitParticle(
               state27,
               state10,
               i24,
               d39 * 0.55 + Math.cos(d42) * 0.22 * d39 * d41,
               Math.sin(d42) * 0.3 * d41,
               this.x * 0.4 * this.fadeCurve(d38),
               ColorMath.lerpColor(this.gradientColor(d38), this.intValue2, 0.3),
               0.8 * this.fadeCurve.apply(1.0 - d38),
               vec14
            );
         }
      }

      RibbonCapacity.State2 state26 = this.newParticle(state10, -1.0, true);

      for (int i22 = 0; i22 < state10.intValue3; i22++) {
         double d37 = state10.doubles6[i22];
         this.emitParticle(
            state26,
            state10,
            i22,
            state10.doubles4[i22] * 0.55,
            0.0,
            this.x * 2.2 * this.fadeCurve(d37),
            this.gradientColor(d37),
            (0.4 + 0.6 * d37) * this.fadeCurve.apply(1.0 - d37),
            vec14
         );
      }

      int i23 = state10.intValue3 - 1;
      this.emitSpark(state10, state10.vec3ds2[i23].add(0.0, state10.doubles4[i23] * 0.55, 0.0), this.intValue, state10.doubles4[i23] * 0.3, vec14);
   }

   private void spawnHelix(BodyTrailEngine.State state11, Vec3d vec15, double d43) {
      RibbonCapacity.State2 state28 = this.newParticle(state11, 0.0, false);

      for (int i25 = 0; i25 < state11.intValue3; i25++) {
         double d44 = state11.doubles6[i25];
         this.emitParticle(
            state28,
            state11,
            i25,
            state11.doubles4[i25] * 0.5,
            0.0,
            state11.doubles4[i25] * 0.3 * Math.min(1.0, this.fadeCurve(d44) + 0.2),
            this.gradientColor(d44),
            0.12 * this.fadeCurve.apply(1.0 - d44),
            vec15
         );
      }

      for (int i28 = 0; i28 < 2; i28++) {
         RibbonCapacity.State2 state29 = this.newParticle(state11, -1.0, true);
         Vec3d vec16 = null;

         for (int i26 = 0; i26 < state11.intValue3; i26++) {
            double d45 = state11.doubles6[i26];
            double d46 = state11.doubles4[i26];
            double d47 = state11.doubles7[i26];
            double d48 = 0.6 + 0.4 * d45;
            double d49 = d47 * 2.4 + i28 * Math.PI - d43 * 2.4;
            double d50 = 0.46 * d46 * d48;
            double d51 = Math.max(state11.doubles5[i26] * 0.8, 0.45) * d48;
            int i27 = i28 == 0 ? this.gradientColor(d45) : ColorMath.lerpColor(this.intValue, this.intValue2, d45);
            this.emitParticle(
               state29,
               state11,
               i26,
               d46 * 0.5 + Math.cos(d49) * d50,
               Math.sin(d49) * d51,
               this.x * 0.75 * this.fadeCurve(d45),
               i27,
               this.fadeCurve.apply(1.0 - d45),
               vec15
            );
            vec16 = state29.vec3ds[state29.intValue - 1];
         }

         if (vec16 != null) {
            this.emitSpark(state11, vec16, i28 == 0 ? this.intValue : this.intValue2, 0.16, vec15);
         }
      }
   }

   private void spawnSilk(BodyTrailEngine.State state12, Vec3d vec17, double d52) {
      this.spawnPoints(state12, vec17, 4, 0.07, 7.0, 3.0, d52, true);
   }

   private void spawnPoints(BodyTrailEngine.State state13, Vec3d vec18, int i29, double d53, double d54, double d55, double d56, boolean flag5) {
      for (int i30 = 0; i30 < i29; i30++) {
         RibbonCapacity.State2 state210 = this.newParticle(state13, 0.0, false);
         double d57 = (i30 + 0.5) / i29;
         double d58 = Math.abs(d57 * 2.0 - 1.0);
         double d59 = flag5 ? 0.55 + 0.45 * d58 * d58 : 1.0;

         for (int i31 = 0; i31 < state13.intValue3; i31++) {
            double d60 = state13.doubles6[i31];
            double d61 = state13.doubles4[i31];
            double d62 = state13.doubles7[i31];
            double d63 = 0.3 + 0.7 * Math.min(1.0, this.fadeCurve(d60));
            double d64 = d61 * 0.5 + (d57 - 0.5) * d61 * d63;
            double d65 = d54 == 0.0 ? 1.0 : 0.7 + 0.3 * Math.sin(d62 * d54 - d56 * d55 + i30 * 0.9);
            this.emitParticle(
               state210,
               state13,
               i31,
               d64,
               0.0,
               2.0 * d61 / i29 * d63,
               this.gradientColor(d60),
               d53 * d59 * d65 * this.fadeCurve.apply(1.0 - d60),
               vec18
            );
         }
      }
   }

   private RibbonCapacity.State2 newParticle(BodyTrailEngine.State state14, double d66, boolean flag6) {
      int i32 = state14.intValue4++;
      if (state14.state2s[i32] == null) {
         state14.state2s[i32] = new RibbonCapacity.State2(382);
      }

      RibbonCapacity.State2 state211 = state14.state2s[i32];
      state211.clear();
      state211.doubleValue = 4096.0;
      state14.doubles8[i32] = d66;
      state14.booleans[i32] = flag6;
      return state211;
   }

   private void emitParticle(
      RibbonCapacity.State2 state212, BodyTrailEngine.State state15, int i33, double d67, double d68, double d69, int i34, double d70, Vec3d vec19
   ) {
      Vec3d vec20 = state15.vec3ds3[i33];
      Vec3d vec21 = state15.vec3ds2[i33];
      Vec3d vec22 = new Vec3d(vec21.x + vec20.x * d68, vec21.y + d67, vec21.z + vec20.z * d68);
      state212.add(vec22, Math.max(0.0, d69), ColorMath.fade(i34, Math.clamp(d70, 0.0, 1.0) * distanceFade(vec22, vec19)));
   }

   private void emitSpark(BodyTrailEngine.State state16, Vec3d vec23, int i35, double d71, Vec3d vec24) {
      double d72 = distanceFade(vec23, vec24);
      if (!(d72 <= 0.0) && state16.intValue5 < state16.vec3ds4.length) {
         int i36 = state16.intValue5++;
         state16.vec3ds4[i36] = vec23;
         state16.ints[i36] = ColorMath.fade(i35, d72);
         state16.doubles9[i36] = d71;
      }
   }

   static double distanceFade(Vec3d vec25, Vec3d vec26) {
      return ParticleCurves.smoothstep((vec25.distanceTo(vec26) - 0.6) / 1.4);
   }

   private int gradientColor(double d73) {
      return ColorMath.lerpColor(this.intValue2, this.intValue, d73);
   }

   private double fadeCurve(double d74) {
      return switch (this.taper) {
         case CONSTANT -> 1.0;
         case TAPER_TAIL -> d74 * d74;
         case TAPER_BOTH -> Math.sin(Math.PI * d74);
         case HEAD_HEAVY -> Math.pow(d74, 3.0) * 1.4;
      };
   }

   private static boolean isFarEnough(RibbonCapacity.State2 state213, Vec3d vec27) {
      for (int i37 = 1; i37 < state213.intValue; i37++) {
         if (state213.vec3ds[i37 - 1].squaredDistanceTo(vec27) <= state213.doubleValue
            && state213.vec3ds[i37 - 1].squaredDistanceTo(state213.vec3ds[i37]) >= 1.0E-10
            && (state213.doubles[i37 - 1] > 0.0 || state213.doubles[i37] > 0.0)
            && (state213.ints[i37 - 1] >>> 24 > 0 || state213.ints[i37] >>> 24 > 0)) {
            return true;
         }
      }

      return false;
   }

   RibbonCapacity.State2 particleAt(int i38, int i39) {
      BodyTrailEngine.State state17 = this.stateByInteger.get(i38);
      return state17 != null && i39 < state17.intValue4 ? state17.state2s[i39] : null;
   }

   int colorAt(int i40) {
      BodyTrailEngine.State state18 = this.stateByInteger.get(i40);
      return state18 == null ? 0 : state18.intValue4;
   }

   private static final class State {
      final Vec3d[] vec3ds = new Vec3d[128];
      final double[] doubles = new double[128];
      final double[] doubles2 = new double[128];
      final double[] doubles3 = new double[128];
      final long[] longs = new long[128];
      int intValue;
      int intValue2;
      double x;
      final Vec3d[] vec3ds2 = new Vec3d[382];
      final Vec3d[] vec3ds3 = new Vec3d[382];
      final double[] doubles4 = new double[382];
      final double[] doubles5 = new double[382];
      final double[] doubles6 = new double[382];
      final double[] doubles7 = new double[382];
      int intValue3;
      final RibbonCapacity.State state = new RibbonCapacity.State();
      final RibbonCapacity.State2[] state2s = new RibbonCapacity.State2[8];
      final double[] doubles8 = new double[8];
      final boolean[] booleans = new boolean[8];
      final boolean[] booleans2 = new boolean[8];
      int intValue4;
      final Vec3d[] vec3ds4 = new Vec3d[2];
      final int[] ints = new int[2];
      final double[] doubles9 = new double[2];
      int intValue5;
      boolean flag;
   }

   public static enum Style {
      SILK,
      AURA,
      COMET,
      HELIX,
      STARDUST;
   }
}
