package com.larpclient;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import net.minecraft.client.render.Frustum;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class ParticleEmitterEngine {
   private static final int INT_VALUE = 2048;
   private final ParticleEmitterEngine.State2[] state2s = new ParticleEmitterEngine.State2[2048];
   private final Random random = new Random();
   private Int2IntOpenHashMap int2IntOpenHashMap;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private final ParticleEmitterEngine.State[] states = new ParticleEmitterEngine.State[2048];
   private final ParticleEmitterEngine.State[] states2 = new ParticleEmitterEngine.State[2048];
   private boolean flag;
   private static final Comparator<ParticleEmitterEngine.State> COMPARATOR = Comparator.<ParticleEmitterEngine.State>comparingDouble(var0 -> var0.doubleValue13)
      .reversed();
   public int intValue5 = 2048;
   public double doubleValue = 64.0;

   public ParticleEmitterEngine() {
      for (int i = 0; i < 2048; i++) {
         this.state2s[i] = new ParticleEmitterEngine.State2();
         this.states[i] = new ParticleEmitterEngine.State();
      }

      ClientLog.info("Particles", "Emitter engine initialized; capacity={}", 2048);
   }

   public int getCount() {
      return this.intValue;
   }

   public void clearCounts() {
      this.intValue = 0;
      if (this.int2IntOpenHashMap != null) {
         this.int2IntOpenHashMap.clear();
      }

      this.intValue2 = 0;
      this.intValue3 = this.intValue4 = 0;
      this.flag = false;
   }

   public void releaseOwner(int i2) {
      for (int i3 = this.intValue - 1; i3 >= 0; i3--) {
         if (this.state2s[i3].z == i2) {
            this.release(i3);
         }
      }
   }

   private void release(int i4) {
      ParticleEmitterEngine.State2 state2 = this.state2s[i4];
      if (this.int2IntOpenHashMap != null) {
         int i5 = this.int2IntOpenHashMap.get(state2.z) - 1;
         if (i5 == 0) {
            this.int2IntOpenHashMap.remove(state2.z);
         } else {
            this.int2IntOpenHashMap.put(state2.z, i5);
         }
      }

      if (state2.flag2) {
         this.intValue2--;
      }

      this.state2s[i4] = this.state2s[--this.intValue];
      this.state2s[this.intValue] = state2;
   }

   public boolean hasParticles() {
      return this.intValue2 > 0;
   }

   private double randomRange(double d, double d2) {
      return d + this.random.nextDouble() * (d2 - d);
   }

   public void emit(Vec3d vec, ParticleStyle particleStyle) {
      int i6 = Math.clamp((long)this.intValue5, 0, 2048);
      int i7 = particleStyle.intValue5 < 2048 ? this.reserve(particleStyle.intValue4) : 0;
      int i8 = Math.clamp((long)particleStyle.intValue5, 0, 2048);
      int i9 = particleStyle.flag ? this.reserve(particleStyle.intValue4) : 0;
      double d3 = Math.cos(particleStyle.doubleValue14 * 0.05);
      double d4 = Math.sin(particleStyle.doubleValue14 * 0.05);

      for (int i10 = 0; i10 < Math.clamp((long)particleStyle.intValue, 0, 2048) && this.intValue < i6 && i7++ < i8; i10++) {
         ParticleEmitterEngine.State2 state22 = this.state2s[this.intValue++];
         state22.intValue3 = i9++;
         double d5 = this.randomRange(0.0, Math.PI * 2);
         double d6 = Math.sqrt(this.random.nextDouble());
         double d7 = this.randomRange(-0.5, 0.5);
         double d8 = 0.0;
         double d9 = 0.0;
         switch (particleStyle.emitterShape) {
            case BOX:
               d8 = this.randomRange(-0.5, 0.5);
               d9 = this.randomRange(-0.5, 0.5);
               break;
            case SPHERE:
               double d10 = this.randomRange(-1.0, 1.0);
               double d11 = Math.cbrt(this.random.nextDouble()) * 0.5;
               double d12 = Math.sqrt(1.0 - d10 * d10) * d11;
               d8 = Math.cos(d5) * d12;
               d9 = Math.sin(d5) * d12;
               d7 = d10 * d11;
               break;
            case CYLINDER:
               d8 = Math.cos(d5) * d6 * 0.5;
               d9 = Math.sin(d5) * d6 * 0.5;
               break;
            case RING:
               d8 = Math.cos(d5) * 0.5;
               d9 = Math.sin(d5) * 0.5;
               d7 = 0.0;
               break;
            case POINT:
               d7 = 0.0;
         }

         state22.doubleValue = state22.doubleValue3 = vec.x + d8 * particleStyle.z;
         state22.doubleValue2 = state22.doubleValue4 = vec.y + d7 * particleStyle.doubleValue5;
         state22.x = state22.doubleValue5 = vec.z + d9 * particleStyle.doubleValue6;
         state22.doubleValue6 = this.randomRange(-1.0, 1.0) * particleStyle.doubleValue7 * particleStyle.doubleValue8 + particleStyle.doubleValue12 + particleStyle.doubleValue16;
         state22.doubleValue8 = this.randomRange(-1.0, 1.0) * particleStyle.doubleValue7 * particleStyle.doubleValue8 + particleStyle.doubleValue18;
         state22.doubleValue7 = this.randomRange(particleStyle.flag ? -1.0 : -0.4, 1.0) * particleStyle.doubleValue7 + particleStyle.doubleValue9 + particleStyle.doubleValue17;
         state22.doubleValue9 = -Math.max(0.0, particleStyle.doubleValue21);
         state22.doubleValue10 = Math.max(0.05, this.randomRange(particleStyle.x, particleStyle.doubleValue2));
         state22.doubleValue11 = Math.max(0.001, this.randomRange(particleStyle.doubleValue3, particleStyle.doubleValue4));
         if (particleStyle.physics != ParticleStyle.Physics.NONE && Double.isFinite(particleStyle.doubleValue)) {
            state22.doubleValue2 = state22.doubleValue4 = Math.max(state22.doubleValue2, particleStyle.doubleValue + state22.doubleValue11 * 1.2 + 0.002);
         }

         state22.doubleValue12 = d5;
         state22.doubleValue13 = this.randomRange(Double.isFinite(particleStyle.doubleValue27) ? particleStyle.doubleValue27 : -particleStyle.doubleValue15, particleStyle.doubleValue15);
         state22.flag3 = particleStyle.flag;
         state22.flag4 = particleStyle.flag2;
         state22.doubleValue38 = particleStyle.doubleValue26;
         state22.doubleValue14 = this.randomRange(0.0, Math.PI * 2);
         state22.doubleValue30 = state22.doubleValue14;
         state22.doubleValue28 = particleStyle.doubleValue22;
         state22.doubleValue29 = particleStyle.doubleValue23;
         state22.doubleValue31 = (Math.PI * 2) / Math.max(0.05, particleStyle.doubleValue24);
         state22.doubleValue32 = state22.doubleValue33 = state22.doubleValue34 = 0.0;
         if (state22.doubleValue28 != 0.0 || state22.doubleValue29 != 0.0) {
            state22.doubleValue32 = Math.sin(state22.doubleValue30 * 0.83) * state22.doubleValue29;
            state22.doubleValue33 = Math.sin(state22.doubleValue30) * state22.doubleValue28;
            state22.doubleValue34 = Math.cos(state22.doubleValue30 * 0.67) * state22.doubleValue29;
            state22.doubleValue = state22.doubleValue3 = state22.doubleValue3 + state22.doubleValue32;
            state22.doubleValue2 = state22.doubleValue4 = state22.doubleValue4 + state22.doubleValue33;
            state22.x = state22.doubleValue5 = state22.doubleValue5 + state22.doubleValue34;
         }

         state22.doubleValue19 = particleStyle.doubleValue10;
         state22.doubleValue20 = Math.exp(-Math.max(0.0, particleStyle.doubleValue11) * 0.05);
         state22.doubleValue21 = particleStyle.doubleValue13;
         state22.doubleValue22 = particleStyle.doubleValue14;
         state22.doubleValue23 = d3;
         state22.doubleValue24 = d4;
         state22.fadeCurve = particleStyle.fadeCurve;
         state22.scaleCurve = particleStyle.scaleCurve;
         state22.y = particleStyle.blend;
         state22.intValue = particleStyle.shape == ParticleEmitterEngine.Shape.Cash
            ? particleStyle.intValue2
            : ColorMath.lerpColor(particleStyle.intValue2, particleStyle.intValue3, this.random.nextDouble() * 0.35);
         state22.intValue2 = particleStyle.intValue3;
         state22.flag2 = particleStyle.flag3;
         if (state22.flag2) {
            this.intValue2++;
         }

         state22.shape = particleStyle.shape;
         state22.physics = particleStyle.physics;
         state22.flag = false;
         state22.doubleValue35 = particleStyle.y.x;
         state22.doubleValue36 = particleStyle.y.y;
         state22.doubleValue37 = particleStyle.y.z;
         state22.doubleValue15 = state22.doubleValue16 = state22.doubleValue17 = state22.doubleValue18 = 0.0;
         if (state22.shape == ParticleEmitterEngine.Shape.Cash || state22.shape == ParticleEmitterEngine.Shape.Shard) {
            state22.doubleValue15 = this.randomRange(0.0, Math.PI * 2);
            state22.doubleValue16 = this.randomRange(0.0, Math.PI * 2);
            state22.doubleValue17 = this.randomRange(-2.4, 2.4);
            state22.doubleValue18 = this.randomRange(-1.8, 1.8);
         }

         state22.atlas = particleStyle.atlas;
         state22.doubleValue25 = particleStyle.doubleValue19;
         state22.doubleValue26 = particleStyle.doubleValue20;
         state22.z = particleStyle.intValue4;
         if (this.int2IntOpenHashMap != null) {
            this.int2IntOpenHashMap.addTo(state22.z, 1);
         }

         state22.doubleValue27 = Double.isFinite(particleStyle.doubleValue25) ? Math.max(0.0, particleStyle.doubleValue25) : Math.max(0.0, this.doubleValue);
      }
   }

   public void emitStyled(Vec3d vec2, ParticleEmitterEngine.Shape shape2, int i11, double d13, double d14, int i12, int i13, boolean flag5, double d15) {
      ParticleStyle particleStyle2 = new ParticleStyle();
      particleStyle2.shape = shape2;
      particleStyle2.intValue = i11;
      particleStyle2.doubleValue3 = particleStyle2.doubleValue4 = d13;
      particleStyle2.x = particleStyle2.doubleValue2 = d14;
      particleStyle2.intValue2 = i12;
      particleStyle2.intValue3 = i13;
      particleStyle2.flag3 = flag5;
      particleStyle2.doubleValue19 = d13 * d15;
      this.emit(vec2, particleStyle2);
   }

   public void stepDefault() {
      this.step(1.0);
   }

   public void step(double d16) {
      this.tick(d16, null);
   }

   public void tick(double d17, WorldRaycast.Caster caster) {
      if (Double.isFinite(d17) && !(d17 < 0.0)) {
         int i14 = 0;

         while (i14 < this.intValue) {
            ParticleEmitterEngine.State2 state23 = this.state2s[i14];
            state23.doubleValue9 += 0.05;
            if (state23.doubleValue9 >= state23.doubleValue10) {
               this.release(i14);
            } else {
               state23.doubleValue3 = state23.doubleValue;
               state23.doubleValue4 = state23.doubleValue2;
               state23.doubleValue5 = state23.x;
               if (state23.doubleValue9 >= 0.0 && state23.shape != ParticleEmitterEngine.Shape.Ring && !state23.flag) {
                  if (state23.flag3) {
                     state23.doubleValue = state23.doubleValue + state23.doubleValue6 * 0.05 * d17;
                     state23.doubleValue2 = state23.doubleValue2 + state23.doubleValue7 * 0.05 * d17;
                     state23.x = state23.x + state23.doubleValue8 * 0.05 * d17;
                     state23.doubleValue6 = state23.doubleValue6 * state23.doubleValue20;
                     state23.doubleValue8 = state23.doubleValue8 * state23.doubleValue20;
                     state23.doubleValue7 = (state23.doubleValue7 - state23.doubleValue19 * 0.05) * state23.doubleValue20;
                     i14++;
                     continue;
                  }

                  double d18 = state23.doubleValue14 + state23.doubleValue9 * 3.0;
                  double d19 = state23.doubleValue6;
                  double d20 = state23.doubleValue8;
                  state23.doubleValue6 = (d19 * state23.doubleValue23 - d20 * state23.doubleValue24) * state23.doubleValue20;
                  state23.doubleValue8 = (d19 * state23.doubleValue24 + d20 * state23.doubleValue23) * state23.doubleValue20;
                  state23.doubleValue7 = (state23.doubleValue7 - state23.doubleValue19 * 0.05) * state23.doubleValue20;
                  if (state23.doubleValue21 != 0.0 || state23.doubleValue6 != 0.0 || state23.doubleValue7 != 0.0 || state23.doubleValue8 != 0.0) {
                     state23.doubleValue = state23.doubleValue + (state23.doubleValue6 + Math.sin(d18) * state23.doubleValue21) * 0.05 * d17;
                     state23.doubleValue2 = state23.doubleValue2 + (state23.doubleValue7 + Math.cos(d18 * 1.3) * state23.doubleValue21 * 0.4) * 0.05 * d17;
                     state23.x = state23.x + (state23.doubleValue8 + Math.cos(d18 * 0.83) * state23.doubleValue21) * 0.05 * d17;
                  }

                  if (state23.doubleValue28 != 0.0 || state23.doubleValue29 != 0.0) {
                     integrate(state23, d17);
                  }

                  if (caster != null && state23.physics != ParticleStyle.Physics.NONE) {
                     collide(state23, caster);
                  }
               }

               i14++;
            }
         }
      } else {
         throw new IllegalArgumentException("Invalid motion speed");
      }
   }

   private static void collide(ParticleEmitterEngine.State2 state24, WorldRaycast.Caster caster2) {
      Vec3d vec3 = new Vec3d(state24.doubleValue3, state24.doubleValue4, state24.doubleValue5);
      Vec3d vec4 = new Vec3d(state24.doubleValue, state24.doubleValue2, state24.x);
      if (!(vec3.squaredDistanceTo(vec4) < 1.0E-12)) {
         double d21 = state24.shape == ParticleEmitterEngine.Shape.Shard ? state24.doubleValue11 * 1.2 : 0.015;
         DebugProfiler.addTime("Particle surface queries", 1L);
         WorldRaycast.Hit hit = caster2.cast(vec3.add(0.0, -d21, 0.0), vec4.add(0.0, -d21, 0.0));
         if (hit != null) {
            Vec3d vec5 = hit.normal();
            state24.doubleValue = hit.point().x + vec5.x * 0.002;
            state24.doubleValue2 = hit.point().y + d21 + vec5.y * 0.002;
            state24.x = hit.point().z + vec5.z * 0.002;
            double d22 = state24.doubleValue6 * vec5.x + state24.doubleValue7 * vec5.y + state24.doubleValue8 * vec5.z;
            if (!(d22 >= 0.0)) {
               int i15 = vec5.y > 0.5 && (state24.physics == ParticleStyle.Physics.SETTLE || -d22 < 0.55) ? 1 : 0;
               if (i15 != 0) {
                  state24.flag = true;
                  state24.doubleValue6 = state24.doubleValue7 = state24.doubleValue8 = 0.0;
                  state24.doubleValue12 = state24.doubleValue12 + state24.doubleValue9 * state24.doubleValue13;
                  state24.doubleValue15 = state24.doubleValue15 + state24.doubleValue9 * state24.doubleValue17;
                  state24.doubleValue16 = state24.doubleValue16 + state24.doubleValue9 * state24.doubleValue18;
                  state24.doubleValue13 = state24.doubleValue17 = state24.doubleValue18 = 0.0;
                  if (state24.shape == ParticleEmitterEngine.Shape.Shard) {
                     state24.doubleValue2 = hit.point().y + GemMesh.radiusAt(state24.doubleValue11, state24.doubleValue15, state24.doubleValue16) + 0.002;
                  }
               } else {
                  double d23 = state24.physics == ParticleStyle.Physics.BOUNCE ? 0.38 : 0.08;
                  state24.doubleValue6 = (state24.doubleValue6 - (1.0 + d23) * d22 * vec5.x) * 0.72;
                  state24.doubleValue7 = (state24.doubleValue7 - (1.0 + d23) * d22 * vec5.y) * 0.72;
                  state24.doubleValue8 = (state24.doubleValue8 - (1.0 + d23) * d22 * vec5.z) * 0.72;
               }
            }
         }
      }
   }

   private static void integrate(ParticleEmitterEngine.State2 state25, double d24) {
      state25.doubleValue30 = state25.doubleValue30 + 0.05 * d24 * state25.doubleValue31;
      double d25 = Math.sin(state25.doubleValue30 * 0.83) * state25.doubleValue29;
      double d26 = Math.sin(state25.doubleValue30) * state25.doubleValue28;
      double d27 = Math.cos(state25.doubleValue30 * 0.67) * state25.doubleValue29;
      state25.doubleValue = state25.doubleValue + (d25 - state25.doubleValue32);
      state25.doubleValue2 = state25.doubleValue2 + (d26 - state25.doubleValue33);
      state25.x = state25.x + (d27 - state25.doubleValue34);
      state25.doubleValue32 = d25;
      state25.doubleValue33 = d26;
      state25.doubleValue34 = d27;
   }

   public int reserve(int i16) {
      if (this.int2IntOpenHashMap == null) {
         this.recount();
      }

      return this.int2IntOpenHashMap.get(i16);
   }

   private void recount() {
      this.int2IntOpenHashMap = new Int2IntOpenHashMap();

      for (int i17 = 0; i17 < this.intValue; i17++) {
         this.int2IntOpenHashMap.addTo(this.state2s[i17].z, 1);
      }
   }

   public boolean hasPending() {
      return this.intValue4 > 0;
   }

   public boolean isActive() {
      return this.flag;
   }

   public int getCapacity() {
      return this.intValue3;
   }

   public static int rainbow(double d28, int i18) {
      long l = ((long)(d28 * 1000.0) / 12L + i18 * 14L) % 360L;
      return ColorMath.HSBtoRGB((float)l / 360.0F, 0.7F, 1.0F);
   }

   public void prepare(Vec3d vec6, float f, Frustum frustum) {
      this.prepareScaled(vec6, f, frustum, 1.0, 1.0);
   }

   public void prepareScaled(Vec3d vec7, float f2, Frustum frustum2, double d29, double d30) {
      long l2 = DebugProfiler.startTimer();
      this.intValue3 = this.intValue4 = 0;
      this.flag = false;
      if (d30 <= 0.0) {
         DebugProfiler.addSample("Particles prepare", l2);
      } else {
         byte b = 0;

         for (int i19 = 0; i19 < this.intValue; i19++) {
            ParticleEmitterEngine.State2 state26 = this.state2s[i19];
            double d31 = state26.doubleValue9 + f2 * 0.05;
            if (!(d31 < 0.0)) {
               double d32 = state26.doubleValue3 + (state26.doubleValue - state26.doubleValue3) * f2;
               double d33 = state26.doubleValue4 + (state26.doubleValue2 - state26.doubleValue4) * f2;
               double d34 = state26.doubleValue5 + (state26.x - state26.doubleValue5) * f2;
               double d35 = d32 - vec7.x;
               double d36 = d33 - vec7.y;
               double d37 = d34 - vec7.z;
               if (!(d35 * d35 + d36 * d36 + d37 * d37 > state26.doubleValue27 * state26.doubleValue27)) {
                  double d38 = Math.clamp(d31 / state26.doubleValue10, 0.0, 1.0);
                  double d39 = state26.doubleValue11 * state26.scaleCurve.apply(d38);
                  int i20 = state26.flag4 ? rainbow(RenderClock.getTime(), state26.intValue3) : ColorMath.lerpColor(state26.intValue, state26.intValue2, d38);
                  double d40 = state26.doubleValue38 == 1.0 ? state26.fadeCurve.apply(d38) : Math.pow(state26.fadeCurve.apply(d38), state26.doubleValue38);
                  if (d30 < 1.0) {
                     d40 *= d30;
                  }

                  if (d29 < 1.0) {
                     double d41 = state26.doubleValue27 * state26.doubleValue27;
                     d40 *= ParticleCurves.smoothstep((d41 - d35 * d35 - d36 * d36 - d37 * d37) / Math.max(0.001, d41 * (1.0 - d29 * d29)));
                  }

                  int i21 = state26.flag3 ? i20 & 16777215 | Math.clamp(Math.round((i20 >>> 24) * d40), 0, 255) << 24 : ColorMath.fade(i20, d40);
                  if (i21 >>> 24 != 0) {
                     double d42 = state26.shape == ParticleEmitterEngine.Shape.Ring ? state26.doubleValue25 * (1.0 - Math.pow(1.0 - d38, 3.0)) : d39;
                     double d43 = state26.shape == ParticleEmitterEngine.Shape.Ring ? d42 + Math.abs(state26.doubleValue26) : Math.abs(d39) * 5.0;
                     if (frustum2 == null || frustum2.isVisible(new Box(d32 - d43, d33 - d43, d34 - d43, d32 + d43, d33 + d43, d34 + d43))) {
                        ParticleEmitterEngine.State state = this.states[this.intValue3];
                        state.doubleValue = d32;
                        state.doubleValue2 = d33;
                        state.doubleValue3 = d34;
                        state.doubleValue4 = d39;
                        state.doubleValue5 = d42;
                        state.doubleValue7 = state26.doubleValue12 + d31 * state26.doubleValue13;
                        state.doubleValue8 = state26.doubleValue15 + d31 * state26.doubleValue17;
                        state.doubleValue9 = state26.doubleValue16 + d31 * state26.doubleValue18;
                        state.doubleValue10 = state26.doubleValue14 + d31 * 4.0;
                        state.doubleValue11 = state26.doubleValue6;
                        state.doubleValue12 = state26.doubleValue7;
                        state.z = state26.doubleValue8;
                        state.doubleValue6 = state26.doubleValue26;
                        state.doubleValue14 = state26.doubleValue35;
                        state.doubleValue15 = state26.doubleValue36;
                        state.doubleValue16 = state26.doubleValue37;
                        state.intValue = i21;
                        state.flag = state26.flag2;
                        state.shape = state26.shape;
                        state.blend = state26.y;
                        state.atlas = state26.atlas;
                        state.flag2 = state26.shape == ParticleEmitterEngine.Shape.Smoke || state26.shape == ParticleEmitterEngine.Shape.Glow;
                        state.doubleValue13 = d35 * d35 + d36 * d36 + d37 * d37;
                        b = (byte)(b | (state.blend != ParticleStyle.Blend.ADDITIVE ? 1 : 0));
                        this.states2[this.intValue3++] = state;
                        if (state.flag) {
                           this.intValue4++;
                        }

                        this.flag = this.flag | state.flag2;
                     }
                  }
               }
            }
         }

         if (b != 0) {
            Arrays.sort(this.states2, 0, this.intValue3, COMPARATOR);
         }

         DebugProfiler.addTime("Particles prepared", this.intValue3);
         DebugProfiler.addSample("Particles prepare", l2);
      }
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, Vec3d vec8, float f3, boolean flag6) {
      long l3 = DebugProfiler.startTimer();
      ParticleEmitterEngine.State state3 = null;

      for (int i22 = 0; i22 < this.intValue3; i22++) {
         ParticleEmitterEngine.State state4 = this.states2[i22];
         if (!flag6 || state4.flag) {
            if (state3 != null && (state4.blend != ParticleStyle.Blend.ADDITIVE || state3.blend != ParticleStyle.Blend.ADDITIVE) && !isBehind(state3, state4)) {
               effectGeometryRenderer.flush();
            }

            effectGeometryRenderer.blend(state4.blend);
            effectGeometryRenderer.setSoft(state4.flag2);
            if (state4.shape == ParticleEmitterEngine.Shape.Ring) {
               effectGeometryRenderer.sprite(
                  state4.doubleValue,
                  state4.doubleValue2,
                  state4.doubleValue3,
                  state4.doubleValue5,
                  state4.doubleValue6,
                  state4.intValue,
                  state4.doubleValue14,
                  state4.doubleValue15,
                  state4.doubleValue16
               );
            } else if (state4.shape == ParticleEmitterEngine.Shape.Cash) {
               effectGeometryRenderer.banknote(
                  state4.doubleValue,
                  state4.doubleValue2,
                  state4.doubleValue3,
                  state4.doubleValue4,
                  state4.doubleValue7,
                  state4.doubleValue8,
                  state4.doubleValue9,
                  state4.doubleValue10,
                  state4.intValue
               );
            } else if (state4.shape == ParticleEmitterEngine.Shape.Shard) {
               effectGeometryRenderer.gem(
                  state4.doubleValue,
                  state4.doubleValue2,
                  state4.doubleValue3,
                  state4.doubleValue4,
                  state4.doubleValue7,
                  state4.doubleValue8,
                  state4.doubleValue9,
                  state4.intValue
               );
            } else {
               effectGeometryRenderer.spriteAtlas(
                  state4.doubleValue,
                  state4.doubleValue2,
                  state4.doubleValue3,
                  state4.doubleValue4,
                  state4.doubleValue7,
                  state4.intValue,
                  state4.shape,
                  state4.doubleValue11,
                  state4.doubleValue12,
                  state4.z,
                  state4.atlas
               );
            }

            state3 = state4;
         }
      }

      effectGeometryRenderer.setSoft(false);
      effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
      DebugProfiler.addSample("Particles", l3);
   }

   private static boolean isBehind(ParticleEmitterEngine.State state5, ParticleEmitterEngine.State state6) {
      return state5.blend == state6.blend
         && state5.flag2 == state6.flag2
         && state5.atlas == state6.atlas
         && state5.shape == ParticleEmitterEngine.Shape.Cash == (state6.shape == ParticleEmitterEngine.Shape.Cash)
         && state5.shape == ParticleEmitterEngine.Shape.Shard == (state6.shape == ParticleEmitterEngine.Shape.Shard)
         && state5.shape == ParticleEmitterEngine.Shape.Ring == (state6.shape == ParticleEmitterEngine.Shape.Ring);
   }

   public static enum Shape {
      Spark,
      Glow,
      Circle,
      Star,
      Triangle,
      Streak,
      Textured,
      Ring,
      Diamond,
      Shard,
      Petal,
      Smoke,
      Cash;
   }

   private static final class State {
      double doubleValue;
      double doubleValue2;
      double doubleValue3;
      double doubleValue4;
      double doubleValue5;
      double doubleValue6;
      double doubleValue7;
      double doubleValue8;
      double doubleValue9;
      double doubleValue10;
      double doubleValue11;
      double doubleValue12;
      double z;
      double doubleValue13;
      double doubleValue14;
      double doubleValue15;
      double doubleValue16;
      int intValue;
      boolean flag;
      boolean flag2;
      ParticleEmitterEngine.Shape shape;
      ParticleStyle.Atlas atlas;
      ParticleStyle.Blend blend;
   }

   private static final class State2 {
      double doubleValue;
      double doubleValue2;
      double x;
      double doubleValue3;
      double doubleValue4;
      double doubleValue5;
      double doubleValue6;
      double doubleValue7;
      double doubleValue8;
      double doubleValue9;
      double doubleValue10;
      double doubleValue11;
      double doubleValue12;
      double doubleValue13;
      double doubleValue14;
      double doubleValue15;
      double doubleValue16;
      double doubleValue17;
      double doubleValue18;
      double doubleValue19;
      double doubleValue20;
      double doubleValue21;
      double doubleValue22;
      double doubleValue23;
      double doubleValue24;
      double doubleValue25;
      double doubleValue26;
      double doubleValue27;
      double doubleValue28;
      double doubleValue29;
      double doubleValue30;
      double doubleValue31;
      double doubleValue32;
      double doubleValue33;
      double doubleValue34;
      double doubleValue35;
      double doubleValue36;
      double doubleValue37;
      ParticleStyle.Physics physics;
      boolean flag;
      int intValue;
      int intValue2;
      int z;
      int intValue3;
      boolean flag2;
      boolean flag3;
      boolean flag4;
      double doubleValue38;
      ParticleEmitterEngine.Shape shape;
      ParticleStyle.Atlas atlas;
      ParticleCurves.FadeCurve fadeCurve;
      ParticleCurves.ScaleCurve scaleCurve;
      ParticleStyle.Blend y;
   }
}
