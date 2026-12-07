package com.larpclient;

import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.util.math.Vec3d;

public final class CinematicBurst {
   public static final int INT_VALUE = 128;
   private final ParticleEmitterEngine particleEmitterEngine = new ParticleEmitterEngine();
   private final ParticleStyle particleStyle = new ParticleStyle();

   public CinematicBurst() {
      this.particleEmitterEngine.intValue5 = 128;
      this.particleStyle.intValue5 = 2048;
   }

   public void burst(Vec3d vec, Vec3d vec2, CinematicQuality cinematicQuality) {
      this.particleEmitterEngine.intValue5 = Math.min(128, RenderQuality.scaleBudget(128));
      this.particleStyle.intValue = cinematicQuality == CinematicQuality.SUBTLE ? 3 : 5;
      this.particleStyle.shape = ParticleEmitterEngine.Shape.Streak;
      this.particleStyle.blend = ParticleStyle.Blend.ALPHA;
      this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.SMOOTH;
      this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.SHRINK;
      this.particleStyle.intValue2 = ColorMath.withAlpha(-7026494, 0.75 * cinematicQuality.doubleValue3);
      this.particleStyle.intValue3 = ColorMath.withAlpha(-15260879, 0.05);
      this.particleStyle.x = cinematicQuality.doubleValue5 * 0.7;
      this.particleStyle.doubleValue2 = cinematicQuality.doubleValue5;
      this.particleStyle.doubleValue3 = 0.025;
      this.particleStyle.doubleValue4 = 0.055;
      this.particleStyle.doubleValue7 = 0.45;
      this.particleStyle.doubleValue8 = 0.6;
      this.particleStyle.doubleValue9 = 0.3;
      this.particleStyle.doubleValue10 = 0.1;
      this.particleStyle.doubleValue11 = 1.5;
      this.particleStyle.doubleValue13 = 0.08;
      this.particleStyle.doubleValue16 = vec2.x * 0.25;
      this.particleStyle.doubleValue17 = vec2.y * 0.15;
      this.particleStyle.doubleValue18 = vec2.z * 0.25;
      this.particleStyle.doubleValue22 = 0.0;
      this.particleStyle.doubleValue23 = 0.04;
      this.particleStyle.doubleValue24 = 1.0;
      this.particleStyle.doubleValue25 = 40.0;
      this.particleStyle.flag3 = cinematicQuality.isEnabled();
      this.particleEmitterEngine.emit(vec, this.particleStyle);
      this.particleStyle.intValue = 2;
      this.particleStyle.shape = ParticleEmitterEngine.Shape.Spark;
      this.particleStyle.intValue2 = ColorMath.withAlpha(-3046331, 0.7 * cinematicQuality.doubleValue3);
      this.particleStyle.intValue3 = ColorMath.withAlpha(-6540233, 0.1);
      this.particleStyle.doubleValue3 = 0.018;
      this.particleStyle.doubleValue4 = 0.03;
      this.particleStyle.x = 0.14;
      this.particleStyle.doubleValue2 = 0.24;
      this.particleStyle.doubleValue7 = 0.65;
      this.particleEmitterEngine.emit(vec, this.particleStyle);
      this.particleStyle.intValue = 1;
      this.particleStyle.shape = ParticleEmitterEngine.Shape.Ring;
      this.particleStyle.intValue2 = ColorMath.withAlpha(-7026494, 0.2 * cinematicQuality.doubleValue3);
      this.particleStyle.intValue3 = ColorMath.withAlpha(-7026494, 0.0);
      this.particleStyle.x = this.particleStyle.doubleValue2 = cinematicQuality.doubleValue5 * 0.8;
      this.particleStyle.doubleValue3 = this.particleStyle.doubleValue4 = 0.08;
      this.particleStyle.doubleValue19 = 0.32;
      this.particleStyle.doubleValue20 = 0.012;
      this.particleStyle.y = vec2.lengthSquared() < 1.0E-8 ? new Vec3d(0.0, 1.0, 0.0) : vec2;
      this.particleStyle.doubleValue7 = this.particleStyle.doubleValue9 = this.particleStyle.doubleValue10 = this.particleStyle.doubleValue16 = this.particleStyle
         .doubleValue17 = this.particleStyle.doubleValue18 = 0.0;
      this.particleStyle.doubleValue13 = this.particleStyle.doubleValue23 = 0.0;
      this.particleStyle.flag3 = false;
      this.particleEmitterEngine.emit(vec, this.particleStyle);
   }

   public void tick() {
      int i = RenderQuality.scaleBudget(128);
      if (this.particleEmitterEngine.getCount() > i) {
         this.particleEmitterEngine.clearCounts();
      }

      this.particleEmitterEngine.intValue5 = i;
      this.particleEmitterEngine.step(1.0);
   }

   public void prepare(float f, CameraRenderState cameraRenderState) {
      this.particleEmitterEngine.prepare(cameraRenderState.pos, f, RenderCamera.getY());
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag) {
      this.particleEmitterEngine.render(effectGeometryRenderer, Vec3d.ZERO, 0.0F, flag);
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

   public void clear() {
      this.particleEmitterEngine.clearCounts();
   }
}
