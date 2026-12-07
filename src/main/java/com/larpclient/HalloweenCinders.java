package com.larpclient;

import java.util.Random;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.Vec3d;

public final class HalloweenCinders {
   private final ParticleEmitterEngine particleEmitterEngine = new ParticleEmitterEngine();
   private final ParticleStyle particleStyle = new ParticleStyle();
   private final Random random = new Random(184360998L);
   private double doubleValue;
   private double y;
   private double doubleValue2;

   public HalloweenCinders() {
      this.particleStyle.intValue5 = 2048;
      this.particleStyle.intValue = 1;
   }

   public void spawn(Vec3d vec, CinematicQuality cinematicQuality, boolean flag) {
      this.doubleValue2 = this.y;
      this.y = Math.clamp(this.y + (flag ? 0.1 : -0.1), 0.0, 1.0);
      this.particleEmitterEngine.intValue5 = cinematicQuality.sampleCount();
      if (this.particleEmitterEngine.getCount() > this.particleEmitterEngine.intValue5) {
         this.particleEmitterEngine.clearCounts();
      }

      this.particleEmitterEngine.step(1.0);
      if (!flag) {
         this.doubleValue = 0.0;
      } else {
         this.doubleValue = this.doubleValue + cinematicQuality.doubleValue * 0.05;
         int i = (int)this.doubleValue;
         this.doubleValue -= i;

         for (int i2 = 0; i2 < i && this.particleEmitterEngine.getCount() < this.particleEmitterEngine.intValue5; i2++) {
            int i3 = this.random.nextInt(7) == 0 ? 1 : 0;
            this.particleStyle.shape = i3 != 0 ? ParticleEmitterEngine.Shape.Glow : ParticleEmitterEngine.Shape.Shard;
            this.particleStyle.blend = ParticleStyle.Blend.ALPHA;
            this.particleStyle.intValue2 = ColorMath.withAlpha(i3 != 0 ? -3046331 : -6511188, (i3 != 0 ? 0.65 : 0.3) * cinematicQuality.doubleValue3);
            this.particleStyle.intValue3 = ColorMath.withAlpha(i3 != 0 ? -6540233 : -15260879, 0.08);
            this.particleStyle.flag3 = i3 != 0 && cinematicQuality.isEnabled();
            this.particleStyle.x = 9.0;
            this.particleStyle.doubleValue2 = 12.0;
            this.particleStyle.doubleValue3 = i3 != 0 ? 0.013 : 0.014;
            this.particleStyle.doubleValue4 = i3 != 0 ? 0.029 : 0.04;
            this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.FADE_IN_OUT;
            this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.PULSE;
            this.particleStyle.doubleValue10 = 0.0;
            this.particleStyle.doubleValue11 = 0.15;
            this.particleStyle.doubleValue7 = 0.045;
            this.particleStyle.doubleValue8 = 0.5;
            this.particleStyle.doubleValue9 = -0.12;
            this.particleStyle.doubleValue16 = 0.14;
            this.particleStyle.doubleValue18 = 0.06;
            this.particleStyle.doubleValue13 = 0.0;
            this.particleStyle.doubleValue15 = 0.7;
            this.particleStyle.doubleValue22 = 0.13;
            this.particleStyle.doubleValue23 = 0.28;
            this.particleStyle.doubleValue24 = 6.5;
            this.particleStyle.doubleValue25 = cinematicQuality.doubleValue2 * 1.45;
            this.particleEmitterEngine.emit(AmbientEmitter.randomPointAround(vec.add(0.0, 2.0, 0.0), cinematicQuality.doubleValue2, 8.0, this.random), this.particleStyle);
         }

         DebugProfiler.setCounter("Halloween cinders", this.particleEmitterEngine.getCount());
      }
   }

   public void tick(float f, CameraRenderState cameraRenderState) {
      this.particleEmitterEngine
         .prepareScaled(cameraRenderState.pos, f, RenderCamera.getY(), 0.65, ParticleCurves.smoothstep(this.doubleValue2 + (this.y - this.doubleValue2) * f));
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag2) {
      this.particleEmitterEngine.render(effectGeometryRenderer, Vec3d.ZERO, 0.0F, flag2);
   }

   public boolean hasContent() {
      return this.particleEmitterEngine.hasPending();
   }

   public boolean hasParticles() {
      return this.particleEmitterEngine.isActive();
   }

   public int particleCount() {
      return this.particleEmitterEngine.getCount();
   }

   public void reset() {
      this.particleEmitterEngine.clearCounts();
      this.doubleValue = this.y = this.doubleValue2 = 0.0;
   }
}
