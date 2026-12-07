package com.larpclient.module;

import com.larpclient.BodyTrailEngine;
import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.GhostTrail;
import com.larpclient.GuiTheme;
import com.larpclient.ParticleCurves;
import com.larpclient.ParticleEmitterEngine;
import com.larpclient.ParticleStyle;
import com.larpclient.RibbonTrailEngine;
import com.larpclient.SharedRenderEffects;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.Vec3d;

public final class PlayerTrail extends Module {
   private static final int INT_VALUE = 3;
   private final ModeSetting style = this.addSetting(
      new ModeSetting("Style", "Movement effect", "Ribbon", "Ribbon", "Glow", "Comet", "Ghost Echo", "Helix", "Stardust")
   );
   private final ModeSetting alphaCurve = this.addSetting(
      new ModeSetting("Alpha Curve", "Trail lifetime fade", "LINEAR", "LINEAR", "SMOOTH", "FADE_IN_OUT", "HOLD_FADE", "QUICK_FADE")
   );
   private final ModeSetting widthCurve = this.addSetting(
      new ModeSetting("Width Curve", "Strand taper", "TAPER_TAIL", "CONSTANT", "TAPER_TAIL", "TAPER_BOTH", "HEAD_HEAVY")
   );
   private final NumberSetting snapshotInterval = this.addSetting(new NumberSetting("Snapshot Interval", "Seconds between frozen poses", 1.2, 0.1, 4.0, 0.1));
   private final NumberSetting ghostLifetime = this.addSetting(new NumberSetting("Ghost Lifetime", "Seconds until fully faded", 2.4, 0.3, 8.0, 0.1));
   private final NumberSetting maximumGhosts = this.addSetting(new NumberSetting("Maximum Ghosts", "Hard snapshot limit", 6.0, 1.0, 12.0, 1.0));
   private final NumberSetting ghostOpacity = this.addSetting(new NumberSetting("Ghost Opacity", "Starting opacity", 0.45, 0.05, 0.9, 0.05));
   private final ModeSetting ghostStyle = this.addSetting(
      new ModeSetting("Ghost Style", "Snapshot material", "Original", "Original", "Theme Tint", "Custom Tint", "Hologram", "Silhouette")
   );
   private final ModeSetting ghostFade = this.addSetting(new ModeSetting("Ghost Fade", "Lifetime opacity", "Smooth", "Smooth", "Linear"));
   private final BooleanSetting player = this.addSetting(new BooleanSetting("Player", "Trail behind yourself", true));
   private final BooleanSetting entities = this.addSetting(new BooleanSetting("Entities", "Nearby living entities", false));
   private final BooleanSetting projectiles = this.addSetting(new BooleanSetting("Projectiles", "Arrows and projectiles", true));
   private final BooleanSetting z = this.addSetting(new BooleanSetting("Full Body", "Span the whole body instead of a low band at the feet", true));
   private final NumberSetting width = this.addSetting(new NumberSetting("Width", "Strand thickness", 0.12, 0.02, 0.6, 0.01));
   private final NumberSetting lifetime = this.addSetting(new NumberSetting("Lifetime", "Seconds", 1.2, 0.2, 5.0, 0.1));
   private final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Submit glow mask", true));
   private final BooleanSetting smoothing = this.addSetting(new BooleanSetting("Smoothing", "Smooth trail curves", true));
   private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Head color", GuiTheme.intValue));
   private final ColorSetting gradient = this.addSetting(new ColorSetting("Gradient", "Tail color", GuiTheme.intValue2));
   private final BooleanSetting trailParticles = this.addSetting(
      new BooleanSetting("Trail Particles", "Style particles shed from the whole body while moving", true)
   );
   private final NumberSetting particleDensity = this.addSetting(new NumberSetting("Particle Density", "Particles per block travelled", 1.0, 0.25, 3.0, 0.05));
   private final ParticleStyle particleStyle = new ParticleStyle();

   public PlayerTrail() {
      super("Player Trail", "Leave fading trails and player copies", Category.VISUALS, -1);

      for (Setting setting : new Setting[]{this.snapshotInterval, this.ghostLifetime, this.maximumGhosts, this.ghostOpacity, this.ghostStyle, this.ghostFade}) {
         setting.visibleWhen(() -> this.style.is("Ghost Echo"));
      }

      for (Setting setting2 : new Setting[]{
         this.alphaCurve, this.player, this.entities, this.projectiles, this.z, this.width, this.lifetime, this.smoothing, this.gradient
      }) {
         setting2.visibleWhen(() -> !this.style.is("Ghost Echo"));
      }

      this.particleDensity.visibleWhen(this.trailParticles::getValue);
      this.color
         .visibleWhen(
            () -> !this.style.is("Ghost Echo") || this.ghostStyle.is("Custom Tint") || this.ghostStyle.is("Hologram") || this.ghostStyle.is("Silhouette")
         );
      this.widthCurve.visibleWhen(() -> !this.style.is("Ghost Echo") && !this.style.is("Comet") && !this.style.is("Stardust"));
      this.style.onChanged(arg -> {
         SharedRenderEffects.PARTICLE_EMITTER_ENGINE.releaseOwner(3);
         SharedRenderEffects.RIBBON_TRAIL_ENGINE.clear();
         SharedRenderEffects.BODY_TRAIL_ENGINE.clear();
         SharedRenderEffects.GHOST_TRAIL.clear();
         ClientLog.info("Trails", "Style changed: {}", arg);
      });
   }

   public List<Setting<?>> ghostSettings() {
      return List.of(this.style, this.player, this.entities, this.projectiles, this.z, this.ghostStyle);
   }

   public List<Setting<?>> appearanceSettings() {
      return List.of(this.width, this.color, this.gradient, this.bloom, this.ghostOpacity);
   }

   public List<Setting<?>> styleSettings() {
      return List.of(
         this.lifetime,
         this.alphaCurve,
         this.widthCurve,
         this.smoothing,
         this.trailParticles,
         this.particleDensity,
         this.snapshotInterval,
         this.ghostLifetime,
         this.ghostFade
      );
   }

   public List<Setting<?>> getMaximumGhosts() {
      return List.of(this.maximumGhosts);
   }

   @Override
   public void onEnable() {
      ClientLog.info(
         "Trails",
         "Style: {}; full body: {}; particles: {} at density {}",
         this.style.getValue(),
         this.z.getValue(),
         this.trailParticles.getValue(),
         this.particleDensity.getValue()
      );
      ClientLog.info(
         "GhostEcho",
         "Snapshot interval: {}s; lifetime: {}s; limit: {}",
         this.snapshotInterval.getValue(),
         this.ghostLifetime.getValue(),
         this.maximumGhosts.getValue()
      );
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         if (this.style.is("Ghost Echo")) {
            GhostTrail ghostTrail = SharedRenderEffects.GHOST_TRAIL;
            ghostTrail.doubleValue2 = this.snapshotInterval.getValue();
            ghostTrail.doubleValue3 = this.ghostLifetime.getValue();
            ghostTrail.intValue = this.maximumGhosts.getValue().intValue();
            ghostTrail.doubleValue4 = this.ghostOpacity.getValue();
            ghostTrail.text = this.ghostStyle.getValue();
            ghostTrail.text2 = this.ghostFade.getValue();
            ghostTrail.flag3 = this.bloom.getValue();
            ghostTrail.intValue2 = this.color.getValue();
            ghostTrail.requestCapture();
            if (this.trailParticles.getValue()) {
               this.spawnParticles(mc.player, mc.player.getHeight(), 1.0);
            }
         } else {
            RibbonTrailEngine.Taper taper2 = this.style.is("Comet")
               ? RibbonTrailEngine.Taper.HEAD_HEAVY
               : (this.style.is("Stardust") ? RibbonTrailEngine.Taper.TAPER_TAIL : RibbonTrailEngine.Taper.valueOf(this.widthCurve.getValue()));
            BodyTrailEngine bodyTrailEngine = SharedRenderEffects.BODY_TRAIL_ENGINE;
            bodyTrailEngine.style = this.getStyle();
            bodyTrailEngine.fadeCurve = ParticleCurves.FadeCurve.valueOf(this.alphaCurve.getValue());
            bodyTrailEngine.taper = taper2;
            bodyTrailEngine.x = this.width.getValue();
            bodyTrailEngine.doubleValue = this.lifetime.getValue();
            bodyTrailEngine.flag2 = this.bloom.getValue();
            bodyTrailEngine.flag3 = this.smoothing.getValue();
            bodyTrailEngine.intValue = this.color.getValue();
            bodyTrailEngine.intValue2 = this.gradient.getValue();
            RibbonTrailEngine ribbonTrailEngine = SharedRenderEffects.RIBBON_TRAIL_ENGINE;
            ribbonTrailEngine.fadeCurve = bodyTrailEngine.fadeCurve;
            ribbonTrailEngine.x = !this.style.is("Ribbon");
            ribbonTrailEngine.taper = taper2;
            ribbonTrailEngine.blend = this.style.is("Ribbon") ? ParticleStyle.Blend.ALPHA : ParticleStyle.Blend.ADDITIVE;
            ribbonTrailEngine.doubleValue2 = this.width.getValue();
            ribbonTrailEngine.doubleValue = this.lifetime.getValue();
            ribbonTrailEngine.flag = this.bloom.getValue();
            ribbonTrailEngine.flag2 = this.smoothing.getValue();
            ribbonTrailEngine.intValue = this.color.getValue();
            ribbonTrailEngine.z = this.gradient.getValue();
            if (this.player.getValue()) {
               this.track(mc.player, 1.0);
            }

            int i = 0;
            int i2 = 0;

            for (Entity entity2 : mc.world.getEntities()) {
               if (entity2 != mc.player && !(entity2.squaredDistanceTo(mc.player) > 2304.0)) {
                  if (this.entities.getValue() && entity2 instanceof LivingEntity && i < 15) {
                     this.track(entity2, 0.35);
                     i++;
                  } else if (this.projectiles.getValue() && entity2 instanceof ProjectileEntity) {
                     ribbonTrailEngine.ensureTrail(entity2.getId(), entity2.getEntityPos().add(0.0, 0.15, 0.0));
                     if (++i2 >= 31) {
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   private BodyTrailEngine.Style getStyle() {
      String text3 = this.style.getValue();

      return switch (text3) {
         case "Glow" -> BodyTrailEngine.Style.AURA;
         case "Comet" -> BodyTrailEngine.Style.COMET;
         case "Helix" -> BodyTrailEngine.Style.HELIX;
         case "Stardust" -> BodyTrailEngine.Style.STARDUST;
         default -> BodyTrailEngine.Style.SILK;
      };
   }

   private void track(Entity entity3, double d) {
      double d2 = this.z.getValue() ? entity3.getHeight() : 0.3;
      SharedRenderEffects.BODY_TRAIL_ENGINE.track(entity3.getId(), entity3.getEntityPos(), d2, entity3.getWidth());
      if (this.trailParticles.getValue()) {
         this.spawnParticles(entity3, d2, d);
      }
   }

   private void spawnParticles(Entity entity4, double d3, double d4) {
      Vec3d vec = entity4.getEntityPos();
      Vec3d vec2 = new Vec3d(entity4.lastX, entity4.lastY, entity4.lastZ);
      double d5 = vec.distanceTo(vec2);
      if (d5 > 4.0) {
         vec2 = vec;
         d5 = 0.0;
      }

      ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
      String text4 = this.style.getValue();

      double d6 = switch (text4) {
         case "Glow" -> 8.0;
         case "Comet" -> 9.0;
         case "Helix" -> 6.0;
         case "Stardust" -> 12.0;
         default -> 4.0;
      };
      double d10 = this.style.is("Stardust") ? 0.12 : 0.0;
      double d7 = (d6 * d5 + d10) * this.particleDensity.getValue() * d4;
      int i3 = (int)d7 + (threadLocalRandom.nextDouble() < d7 - (int)d7 ? 1 : 0);
      if (i3 != 0) {
         ParticleStyle particleStyle2 = this.particleStyle;
         this.styleParticles(particleStyle2, d3);
         particleStyle2.z = particleStyle2.doubleValue6 = entity4.getWidth() * 1.15;
         double d8 = this.style.is("Comet") ? 7.0 : (this.style.is("Stardust") ? 1.2 : 3.0);
         particleStyle2.doubleValue16 = (vec2.x - vec.x) * d8;
         particleStyle2.doubleValue18 = (vec2.z - vec.z) * d8;
         double d9 = this.style.is("Comet") ? 0.55 : 0.5;

         for (int i4 = 0; i4 < Math.min(i3, 24); i4++) {
            particleStyle2.shape = this.emitterShape(threadLocalRandom.nextDouble());
            Vec3d vec3 = vec2.lerp(vec, threadLocalRandom.nextDouble()).add(0.0, d3 * d9, 0.0);
            SharedRenderEffects.PARTICLE_EMITTER_ENGINE.emit(vec3, particleStyle2);
         }
      }
   }

   private void styleParticles(ParticleStyle particleStyle3, double d11) {
      int i5 = this.color.getValue();
      int i6 = this.gradient.getValue();
      particleStyle3.intValue4 = 3;
      particleStyle3.intValue = 1;
      particleStyle3.emitterShape = ParticleStyle.EmitterShape.CYLINDER;
      particleStyle3.doubleValue5 = d11;
      particleStyle3.blend = ParticleStyle.Blend.ADDITIVE;
      particleStyle3.flag3 = this.bloom.getValue();
      particleStyle3.intValue5 = (int)Math.round(140.0 + 260.0 * this.particleDensity.getValue());
      particleStyle3.intValue2 = ColorMath.fade(i5, 0.9);
      particleStyle3.intValue3 = ColorMath.fade(i6, 0.25);
      particleStyle3.doubleValue14 = 0.0;
      particleStyle3.doubleValue8 = 1.0;
      particleStyle3.doubleValue17 = 0.0;
      particleStyle3.doubleValue12 = 0.0;
      particleStyle3.doubleValue15 = 3.0;
      String text5 = this.style.getValue();
      switch (text5) {
         case "Glow":
            particleStyle3.doubleValue3 = 0.025;
            particleStyle3.doubleValue4 = 0.06;
            particleStyle3.x = 0.45;
            particleStyle3.doubleValue2 = 0.95;
            particleStyle3.doubleValue7 = 0.18;
            particleStyle3.doubleValue9 = 0.45;
            particleStyle3.doubleValue10 = -0.35;
            particleStyle3.doubleValue11 = 1.6;
            particleStyle3.doubleValue13 = 0.4;
            particleStyle3.fadeCurve = ParticleCurves.FadeCurve.FADE_IN_OUT;
            particleStyle3.scaleCurve = ParticleCurves.ScaleCurve.SHRINK;
            break;
         case "Comet":
            particleStyle3.doubleValue5 = d11 * 0.5;
            particleStyle3.doubleValue3 = 0.018;
            particleStyle3.doubleValue4 = 0.038;
            particleStyle3.x = 0.25;
            particleStyle3.doubleValue2 = 0.55;
            particleStyle3.doubleValue7 = 0.9;
            particleStyle3.doubleValue9 = 0.2;
            particleStyle3.doubleValue10 = 0.7;
            particleStyle3.doubleValue11 = 1.8;
            particleStyle3.doubleValue13 = 0.1;
            particleStyle3.fadeCurve = ParticleCurves.FadeCurve.QUICK_FADE;
            particleStyle3.scaleCurve = ParticleCurves.ScaleCurve.SHRINK;
            particleStyle3.intValue3 = ColorMath.fade(ColorMath.lerpColor(i5, i6, 0.6), 0.3);
            break;
         case "Helix":
            particleStyle3.doubleValue3 = 0.02;
            particleStyle3.doubleValue4 = 0.045;
            particleStyle3.x = 0.5;
            particleStyle3.doubleValue2 = 0.9;
            particleStyle3.doubleValue7 = 0.45;
            particleStyle3.doubleValue9 = 0.05;
            particleStyle3.doubleValue10 = -0.05;
            particleStyle3.doubleValue11 = 1.4;
            particleStyle3.doubleValue13 = 0.15;
            particleStyle3.doubleValue14 = 3.2;
            particleStyle3.doubleValue8 = 1.2;
            particleStyle3.fadeCurve = ParticleCurves.FadeCurve.FADE_IN_OUT;
            particleStyle3.scaleCurve = ParticleCurves.ScaleCurve.POP;
            break;
         case "Stardust":
            particleStyle3.doubleValue3 = 0.016;
            particleStyle3.doubleValue4 = 0.05;
            particleStyle3.x = 0.8;
            particleStyle3.doubleValue2 = 1.7;
            particleStyle3.doubleValue7 = 0.06;
            particleStyle3.doubleValue9 = 0.02;
            particleStyle3.doubleValue10 = -0.03;
            particleStyle3.doubleValue11 = 2.5;
            particleStyle3.doubleValue13 = 0.15;
            particleStyle3.doubleValue15 = 1.2;
            particleStyle3.fadeCurve = ParticleCurves.FadeCurve.HOLD_FADE;
            particleStyle3.scaleCurve = ParticleCurves.ScaleCurve.PULSE;
            particleStyle3.intValue2 = ColorMath.fade(ColorMath.lerpColor(i5, -1, 0.35), 0.95);
            particleStyle3.intValue3 = ColorMath.fade(i6, 0.35);
            break;
         default:
            particleStyle3.doubleValue3 = 0.02;
            particleStyle3.doubleValue4 = 0.045;
            particleStyle3.x = 0.55;
            particleStyle3.doubleValue2 = 1.0;
            particleStyle3.doubleValue7 = 0.06;
            particleStyle3.doubleValue9 = 0.08;
            particleStyle3.doubleValue10 = -0.04;
            particleStyle3.doubleValue11 = 2.0;
            particleStyle3.doubleValue13 = 0.25;
            particleStyle3.fadeCurve = ParticleCurves.FadeCurve.FADE_IN_OUT;
            particleStyle3.scaleCurve = ParticleCurves.ScaleCurve.SHRINK;
      }
   }

   private ParticleEmitterEngine.Shape emitterShape(double d12) {
      String text6 = this.style.getValue();

      return switch (text6) {
         case "Glow" -> d12 < 0.72 ? ParticleEmitterEngine.Shape.Glow : ParticleEmitterEngine.Shape.Spark;
         case "Comet" -> d12 < 0.6 ? ParticleEmitterEngine.Shape.Streak : (d12 < 0.85 ? ParticleEmitterEngine.Shape.Spark : ParticleEmitterEngine.Shape.Star);
         case "Helix" -> d12 < 0.5 ? ParticleEmitterEngine.Shape.Diamond : ParticleEmitterEngine.Shape.Glow;
         case "Stardust" -> d12 < 0.5
            ? ParticleEmitterEngine.Shape.Star
            : (d12 < 0.75 ? ParticleEmitterEngine.Shape.Diamond : ParticleEmitterEngine.Shape.Glow);
         case "Ghost Echo" -> d12 < 0.6 ? ParticleEmitterEngine.Shape.Diamond : ParticleEmitterEngine.Shape.Glow;
         default -> d12 < 0.7 ? ParticleEmitterEngine.Shape.Circle : ParticleEmitterEngine.Shape.Glow;
      };
   }

   @Override
   public void onDisable() {
      SharedRenderEffects.PARTICLE_EMITTER_ENGINE.releaseOwner(3);
      SharedRenderEffects.RIBBON_TRAIL_ENGINE.clear();
      SharedRenderEffects.BODY_TRAIL_ENGINE.clear();
      SharedRenderEffects.GHOST_TRAIL.clear();
   }
}
