package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.GroundRing;
import com.larpclient.GuiTheme;
import com.larpclient.ParticleCurves;
import com.larpclient.ParticleEmitterEngine;
import com.larpclient.ParticleStyle;
import com.larpclient.SharedRenderEffects;
import com.larpclient.WorldColorPostEffect;
import com.larpclient.WorldRaycast;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class HitFX extends Module {
   private static HitFX hitFX;
   private final ModeSetting preset = this.addSetting(
      new ModeSetting(
         "Preset", "Choose a complete impact style; its behavior is explained below", "Clean", "Clean", "Energy", "Spark", "Petal", "Heavy", "Cash", "Bloom"
      )
   );
   private final BooleanSetting screenImpact = this.addSetting(new BooleanSetting("Screen Impact", "Brief subtle exposure and edge pulse", false));
   private final NumberSetting ringThickness = this.addSetting(new NumberSetting("Ring Thickness", "Shockwave width", 0.045, 0.01, 0.2, 0.005));
   private Vec3d vec3d = Vec3d.ZERO;
   private final ParticleStyle particleStyle = new ParticleStyle();
   private final ModeSetting particleType = this.addSetting(
      new ModeSetting(
         "Particle Type",
         "Accent shape for Clean; the other presets choose their own shapes",
         "Star",
         "Spark",
         "Glow",
         "Circle",
         "Star",
         "Triangle",
         "Streak",
         "Textured"
      )
   );
   private final NumberSetting amount = this.addSetting(
      new NumberSetting("Amount", "Burst density: higher values emit more particles in every layer", 18.0, 1.0, 100.0, 1.0)
   );
   private final NumberSetting size = this.addSetting(new NumberSetting("Size", "World-space particle size", 0.08, 0.02, 0.3, 0.01));
   private final NumberSetting lifetime = this.addSetting(new NumberSetting("Lifetime", "Seconds", 0.8, 0.2, 4.0, 0.1));
   private final NumberSetting maximum = this.addSetting(
      new NumberSetting("Maximum", "HitFX particle limit; raise only if repeated bursts reach the limit", 1000.0, 100.0, 2000.0, 100.0)
   );
   private final NumberSetting distance = this.addSetting(new NumberSetting("Distance", "Render distance", 64.0, 8.0, 128.0, 8.0));
   private final BooleanSetting themeColors = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme palette", true));
   private final ColorSetting color;
   private final ColorSetting gradient;
   private final BooleanSetting bloom;
   private final BooleanSetting particles;
   private final BooleanSetting hitRings;
   private final NumberSetting ringSize;
   private final NumberSetting ringSpeed;
   private final BooleanSetting entityHitColor;
   private final BooleanSetting hitTrails;
   private final NumberSetting ringFade;
   private final NumberSetting bloomCount;
   private final NumberSetting y;
   private final NumberSetting z;
   private final NumberSetting x;
   private final NumberSetting bloomGravity;
   private final NumberSetting bloomFadeSpeed;
   private final BooleanSetting bloomColorAnimation;
   private Object lock;
   private Object lock2;
   private int intValue;

   public boolean tintsEntity() {
      return this.isOperational() && this.entityHitColor.getValue();
   }

   public int primaryColor() {
      return this.themeColors.getValue() ? GuiTheme.intValue : this.color.getValue();
   }

   private int secondaryColor() {
      return this.themeColors.getValue() ? GuiTheme.intValue2 : this.gradient.getValue();
   }

   private static NumberSetting numberSetting(String text, String text2, double d, double d2, double d3, double d4) {
      return new NumberSetting(text, text2, d, d2, d3, d4) {
         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, d4 >= 1.0 ? "%.0f" : (d4 >= 0.1 ? "%.1f" : (d4 >= 0.01 ? "%.2f" : "%.3f")), this.getValue());
         }
      };
   }

   public HitFX() {
      super("HitFX", "Add particles and rings to hits", Category.VISUALS, -1);
      this.color = this.addSetting(new ColorSetting("Color", "Start color", GuiTheme.intValue));
      this.gradient = this.addSetting(new ColorSetting("Gradient", "End color", GuiTheme.intValue2));
      this.bloom = this.addSetting(new BooleanSetting("Bloom", "Submit glow mask", true));
      this.particles = this.addSetting(new BooleanSetting("Particles", "Emit particles", true));
      this.hitRings = this.addSetting(new BooleanSetting("Hit Rings", "Expanding surface or airborne impact rings", true));
      this.ringSize = this.addSetting(new NumberSetting("Ring Size", "Final radius", 0.8, 0.2, 2.0, 0.1));
      this.ringSpeed = this.addSetting(new NumberSetting("Ring Speed", "Expansion multiplier", 1.0, 0.5, 3.0, 0.1));
      this.entityHitColor = this.addSetting(new BooleanSetting("Entity Hit Color", "Tint hurt entity models", false));
      this.hitTrails = this.addSetting(new BooleanSetting("Hit Trails", "Additional streaks on impact", true));
      this.ringFade = this.addSetting(new NumberSetting("Ring Fade", "Ring lifetime in seconds", 0.7, 0.2, 3.0, 0.1));
      this.bloomCount = this.addSetting(numberSetting("Bloom Count", "Soft sprites per impact", 15.0, 3.0, 30.0, 1.0));
      this.y = this.addSetting(numberSetting("Bloom Size", "Full sprite width in blocks", 0.25, 0.05, 0.5, 0.01));
      this.z = this.addSetting(numberSetting("Bloom Lifetime", "Seconds before the sprites expire", 1.5, 0.5, 3.0, 0.1));
      this.x = this.addSetting(numberSetting("Bloom Spread", "Initial travel in blocks per tick", 0.08, 0.02, 0.15, 0.01));
      this.bloomGravity = this.addSetting(numberSetting("Bloom Gravity", "Downward acceleration per tick", 0.015, 0.005, 0.03, 0.001));
      this.bloomFadeSpeed = this.addSetting(numberSetting("Bloom Fade Speed", "Higher values fade faster", 1.0, 0.3, 2.0, 0.1));
      this.bloomColorAnimation = this.addSetting(new BooleanSetting("Bloom Color Animation", "Cycle each sprite through rainbow colors", false));
      this.intValue = -1;
      hitFX = this;

      for (Setting setting : new Setting[]{this.ringSize, this.ringSpeed, this.ringFade, this.ringThickness}) {
         setting.visibleWhen(() -> this.hitRings.getValue());
      }

      this.particleType.visibleWhen(() -> this.particles.getValue() && this.preset.is("Clean"));

      for (Setting setting2 : new Setting[]{this.amount, this.size, this.lifetime, this.hitTrails}) {
         setting2.visibleWhen(() -> this.particles.getValue() && !this.preset.is("Bloom"));
      }

      for (Setting setting3 : new Setting[]{this.bloomCount, this.y, this.z, this.x, this.bloomGravity, this.bloomFadeSpeed, this.bloomColorAnimation}) {
         setting3.visibleWhen(() -> this.particles.getValue() && this.preset.is("Bloom"));
      }

      this.color.visibleWhen(() -> !this.themeColors.getValue());
      this.gradient.visibleWhen(() -> !this.themeColors.getValue() && (this.hitRings.getValue() || this.particles.getValue() && !this.preset.is("Bloom")));
      this.bloomColorAnimation.visibleWhen(() -> !this.themeColors.getValue() && this.particles.getValue() && this.preset.is("Bloom"));
      this.themeColors.onChanged(arg -> ClientLog.info("HitFX", "Theme colors: {}", arg));
      this.preset.onChanged(arg -> ClientLog.info("HitFX", "Preset changed: {}", arg));
   }

   public Setting<?> getParticles() {
      return this.particles;
   }

   public static HitFX getHitFX() {
      return hitFX;
   }

   public Setting<?> getPreset() {
      return this.preset;
   }

   public List<Setting<?>> particleSettings() {
      return List.of(this.preset, this.particles, this.particleType, this.amount, this.size, this.lifetime, this.hitTrails, this.bloomCount, this.y, this.z);
   }

   public List<Setting<?>> ringSettings() {
      return List.of(this.hitRings, this.ringSize, this.ringSpeed);
   }

   public List<Setting<?>> styleSettings() {
      return List.of(this.themeColors, this.color, this.gradient, this.bloom, this.bloomColorAnimation);
   }

   public List<Setting<?>> colorSettings() {
      return List.of(
         this.ringThickness, this.ringFade, this.x, this.bloomGravity, this.bloomFadeSpeed, this.screenImpact, this.entityHitColor, this.maximum, this.distance
      );
   }

   public String styleName() {
      String text3 = this.preset.getValue();

      return switch (text3) {
         case "Bloom" -> "Bloom: soft glowing sprites with tumbling drift, gravity and a smooth fade. Choose a fixed color or animated rainbow.";
         case "Energy" -> "Energy: bright energy flares, drifting light and a delayed second ring.";
         case "Spark" -> "Spark: a dense spray of narrow sparks and streaks that slow and fade around the hit.";
         case "Petal" -> "Petal: a cloud of gently turning petals with light sparks and a soft glow.";
         case "Cash" -> "Cash: tumbling $100 bills with printed fronts and backs, curved paper and a gentle falling flutter.";
         case "Heavy" -> "Heavy: chunky tumbling shards, stronger outward motion and a delayed second ring.";
         default -> "Clean: a full, balanced burst of colorful accents with light sparks. Particle Type changes its accent shape.";
      };
   }

   @Override
   public void onEnable() {
      this.lock = this.lock2 = null;
      this.intValue = -1;
      ClientLog.info(
         "HitFX", "Impact style={}; contact-local bursts, surface/airborne rings and tumbling Heavy shards; particle counts retained", this.preset.getValue()
      );
   }

   @Override
   public void onTick() {
      if (this.isInGame() && this.preset.is("Bloom")) {
         ClientPlayerEntity player = this.getPlayer();
         if (this.lock != player || this.lock2 != getMc().world) {
            this.lock = player;
            this.lock2 = getMc().world;
            this.intValue = -1;
         }

         if (player.hurtTime == 10 && player.age != this.intValue) {
            this.intValue = player.age;
            this.onHit(player);
         }
      } else {
         this.lock = this.lock2 = null;
         this.intValue = -1;
      }
   }

   public void onHit(LivingEntity living) {
      if (this.isEnabled() && !Halloween.isReady()) {
         ClientPlayerEntity player2 = this.getPlayer();
         Vec3d vec = player2 != null && player2 != living ? player2.getEyePos() : living.getBoundingBox().getCenter();
         Vec3d vec2 = player2 != null && player2 != living ? player2.getRotationVec(1.0F) : new Vec3d(0.0, 0.0, 1.0);
         GroundRing groundRing = GroundRing.sample(living.getBoundingBox(), vec, vec2, (arg2, arg3) -> WorldRaycast.cast(getMc().world, arg2, arg3));
         this.burstOnRing(SharedRenderEffects.PARTICLE_EMITTER_ENGINE, living.getEntityPos(), living.getWidth(), living.getHeight(), groundRing);
      }
   }

   public void burst(ParticleEmitterEngine particleEmitterEngine, Vec3d vec3, double d5, double d6, Vec3d vec4) {
      if (this.isEnabled()) {
         this.burstOnRing(particleEmitterEngine, vec3, d5, d6, new GroundRing(vec3.add(0.0, d6 * 0.5, 0.0), vec4, vec3.add(0.0, 0.035, 0.0), new Vec3d(0.0, 1.0, 0.0)));
      }
   }

   public void burstOnRing(ParticleEmitterEngine particleEmitterEngine2, Vec3d vec5, double d7, double d8, GroundRing groundRing2) {
      if (this.isEnabled()) {
         this.vec3d = groundRing2.normal();
         this.particleStyle.intValue5 = this.maximum.getValue().intValue();
         this.particleStyle.doubleValue25 = this.distance.getValue();
         Vec3d vec6 = groundRing2.point();
         this.particleStyle.intValue4 = 1;
         this.particleStyle.emitterShape = ParticleStyle.EmitterShape.BOX;
         this.particleStyle.z = this.particleStyle.doubleValue6 = Math.max(0.08, d7 * 0.45);
         this.particleStyle.doubleValue5 = Math.min(0.4, d8 * 0.22);
         this.particleStyle.intValue2 = this.primaryColor();
         this.particleStyle.intValue3 = this.secondaryColor();
         this.particleStyle.flag3 = this.bloom.getValue();
         this.particleStyle.doubleValue21 = 0.0;
         this.particleStyle.physics = ParticleStyle.Physics.NONE;
         this.particleStyle.doubleValue = groundRing2.groundY();
         this.particleStyle.y = groundRing2.ringNormal();
         this.particleStyle.flag = this.particleStyle.flag2 = false;
         this.particleStyle.doubleValue26 = 1.0;
         this.particleStyle.doubleValue27 = Double.NaN;
         double d9 = this.amount.getValue() / 18.0;
         double d10 = this.size.getValue() / 0.08;
         double d11 = this.lifetime.getValue() / 0.8;
         boolean flag4 = this.preset.is("Heavy");
         boolean flag5 = this.preset.is("Petal");
         boolean flag6 = this.preset.is("Energy");
         boolean flag7 = this.preset.is("Spark");
         this.particleStyle.atlas = flag6 ? ParticleStyle.Atlas.HITFX : ParticleStyle.Atlas.DEFAULT;
         if (this.particles.getValue() && this.preset.is("Bloom")) {
            this.particleStyle.atlas = ParticleStyle.Atlas.BLOOM;
            this.particleStyle.emitterShape = ParticleStyle.EmitterShape.POINT;
            this.particleStyle.shape = ParticleEmitterEngine.Shape.Glow;
            this.particleStyle.intValue = this.bloomCount.getValue().intValue();
            this.particleStyle.doubleValue3 = this.particleStyle.doubleValue4 = this.y.getValue() * 0.5;
            this.particleStyle.x = this.particleStyle.doubleValue2 = this.z.getValue();
            this.particleStyle.intValue2 = this.particleStyle.intValue3 = this.primaryColor();
            this.particleStyle.flag3 = this.bloom.getValue();
            this.particleStyle.blend = ParticleStyle.Blend.ADDITIVE;
            this.particleStyle.doubleValue7 = this.x.getValue() * 20.0;
            this.particleStyle.doubleValue8 = 1.0;
            this.particleStyle.doubleValue9 = 0.0;
            this.particleStyle.doubleValue10 = this.bloomGravity.getValue() * 400.0;
            this.particleStyle.doubleValue11 = -Math.log(0.98) * 20.0;
            this.particleStyle.doubleValue16 = this.particleStyle.doubleValue17 = this.particleStyle.doubleValue18 = 0.0;
            this.particleStyle.doubleValue13 = this.particleStyle.doubleValue12 = this.particleStyle.doubleValue14 = 0.0;
            this.particleStyle.flag = true;
            this.particleStyle.flag2 = !this.themeColors.getValue() && this.bloomColorAnimation.getValue();
            this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.LINEAR;
            this.particleStyle.doubleValue26 = this.bloomFadeSpeed.getValue();
            this.particleStyle.scaleCurve = ParticleCurves.ScaleCurve.CONSTANT;
            this.particleStyle.doubleValue27 = Math.toRadians(20.0);
            this.particleStyle.doubleValue15 = Math.toRadians(80.0);
            particleEmitterEngine2.emit(vec5.add(0.0, d8 * 0.5 + 0.1, 0.0), this.particleStyle);
         } else if (this.particles.getValue() && this.preset.is("Cash")) {
            this.emit(
               particleEmitterEngine2,
               vec6,
               ParticleEmitterEngine.Shape.Cash,
               18.0 * d9,
               0.17 * d10,
               0.25 * d10,
               0.9 * d11,
               1.5 * d11,
               1.25,
               1.15,
               0.22,
               ParticleStyle.Blend.ALPHA
            );
         } else if (this.particles.getValue()) {
            this.emit(
               particleEmitterEngine2,
               vec6,
               ParticleEmitterEngine.Shape.Glow,
               (flag6 ? 10 : (!flag7 && !flag5 ? 6 : 4)) * d9,
               0.065 * d10,
               0.13 * d10,
               0.3 * d11,
               0.6 * d11,
               0.35,
               0.05,
               0.35,
               ParticleStyle.Blend.ADDITIVE
            );
            this.emit(
               particleEmitterEngine2,
               vec6,
               ParticleEmitterEngine.Shape.Spark,
               (flag5 ? 6 : (flag7 ? 36 : (flag4 ? 18 : (flag6 ? 12 : 8)))) * d9,
               0.018 * d10,
               0.04 * d10,
               0.28 * d11,
               0.55 * d11,
               flag4 ? 4.2 : 3.2,
               0.8,
               0.08,
               ParticleStyle.Blend.ADDITIVE
            );
            this.emit(
               particleEmitterEngine2,
               vec6,
               flag5
                  ? ParticleEmitterEngine.Shape.Petal
                  : (
                     flag4
                        ? ParticleEmitterEngine.Shape.Shard
                        : (
                           flag6
                              ? ParticleEmitterEngine.Shape.Diamond
                              : (flag7 ? ParticleEmitterEngine.Shape.Streak : ParticleEmitterEngine.Shape.valueOf(this.particleType.getValue()))
                        )
                  ),
               (flag5 ? 52 : (flag4 ? 38 : (flag6 ? 34 : (flag7 ? 14 : 36)))) * d9,
               (flag7 ? 0.025 : (flag4 ? 0.07 : 0.045)) * d10,
               (flag7 ? 0.065 : (flag4 ? 0.14 : 0.09)) * d10,
               (flag7 ? 0.35 : 0.65) * d11,
               (flag7 ? 0.7 : 1.2) * d11,
               flag5 ? 0.65 : (flag4 ? 1.8 : 1.1),
               flag5 ? 0.15 : (flag4 ? 1.5 : 0.45),
               flag5 ? 0.35 : (flag6 ? 0.4 : 0.1),
               ParticleStyle.Blend.ALPHA
            );
         }

         if (this.particles.getValue() && this.hitTrails.getValue() && !this.preset.is("Bloom")) {
            this.emit(
               particleEmitterEngine2,
               vec6,
               ParticleEmitterEngine.Shape.Streak,
               6.0 * d9,
               0.025 * d10,
               0.055 * d10,
               0.25 * d11,
               0.5 * d11,
               3.0,
               0.1,
               0.0,
               ParticleStyle.Blend.ADDITIVE
            );
         }

         if (this.hitRings.getValue()) {
            this.particleStyle.flag = this.particleStyle.flag2 = false;
            this.particleStyle.physics = ParticleStyle.Physics.NONE;
            this.particleStyle.doubleValue21 = 0.0;
            this.particleStyle.doubleValue26 = 1.0;
            this.particleStyle.doubleValue27 = Double.NaN;
            this.particleStyle.atlas = flag6 ? ParticleStyle.Atlas.HITFX : ParticleStyle.Atlas.DEFAULT;
            this.particleStyle.intValue2 = this.primaryColor();
            this.particleStyle.intValue3 = this.secondaryColor();
            this.particleStyle.flag3 = this.bloom.getValue();
            this.particleStyle.emitterShape = ParticleStyle.EmitterShape.POINT;
            this.particleStyle.shape = ParticleEmitterEngine.Shape.Ring;
            this.particleStyle.intValue = 1;
            this.particleStyle.x = this.particleStyle.doubleValue2 = this.ringFade.getValue();
            this.particleStyle.doubleValue19 = this.ringSize.getValue() * this.ringSpeed.getValue();
            this.particleStyle.doubleValue20 = this.ringThickness.getValue();
            this.particleStyle.blend = ParticleStyle.Blend.ADDITIVE;
            this.particleStyle.fadeCurve = ParticleCurves.FadeCurve.QUICK_FADE;
            particleEmitterEngine2.emit(groundRing2.ring(), this.particleStyle);
            if (flag4 || flag6) {
               this.particleStyle.doubleValue21 = 0.075;
               this.particleStyle.doubleValue19 *= 1.25;
               particleEmitterEngine2.emit(groundRing2.ring().add(groundRing2.ringNormal().multiply(0.005)), this.particleStyle);
            }
         }

         if (this.screenImpact.getValue()) {
            WorldColorPostEffect.pulse(this.primaryColor());
         }
      }
   }

   private void emit(
      ParticleEmitterEngine particleEmitterEngine3,
      Vec3d vec7,
      ParticleEmitterEngine.Shape shape2,
      double d12,
      double d13,
      double d14,
      double d15,
      double d16,
      double d17,
      double d18,
      double d19,
      ParticleStyle.Blend blend2
   ) {
      int i = shape2 != ParticleEmitterEngine.Shape.Spark && shape2 != ParticleEmitterEngine.Shape.Streak ? 0 : 1;
      int i2 = shape2 == ParticleEmitterEngine.Shape.Glow ? 1 : 0;
      this.particleStyle.physics = shape2 == ParticleEmitterEngine.Shape.Shard ? ParticleStyle.Physics.BOUNCE : ParticleStyle.Physics.NONE;
      this.particleStyle.doubleValue21 = i2 == 0 && i == 0 ? 0.025 : 0.0;
      this.particleStyle.emitterShape = i2 != 0 ? ParticleStyle.EmitterShape.BOX : ParticleStyle.EmitterShape.SPHERE;
      this.particleStyle.doubleValue9 = shape2 == ParticleEmitterEngine.Shape.Cash ? 0.65 : (shape2 == ParticleEmitterEngine.Shape.Petal ? 0.35 : 0.15);
      this.particleStyle.intValue2 = i != 0
         ? ColorMath.lerpColor(this.primaryColor(), -1, 0.65)
         : ColorMath.withAlpha(this.primaryColor(), i2 != 0 ? 0.52 : 0.92);
      this.particleStyle.intValue3 = ColorMath.withAlpha(this.secondaryColor(), i2 != 0 ? 0.16 : 0.65);
      if (shape2 == ParticleEmitterEngine.Shape.Cash) {
         this.particleStyle.intValue2 = this.particleStyle.intValue3 = -1;
      }

      this.particleStyle.flag3 = this.bloom.getValue() && blend2 == ParticleStyle.Blend.ADDITIVE;
      this.particleStyle.doubleValue8 = i != 0 ? 0.65 : 1.0;
      double d20 = shape2 != ParticleEmitterEngine.Shape.Spark && shape2 != ParticleEmitterEngine.Shape.Streak ? 0.0 : d17 * 0.95;
      this.particleStyle.doubleValue16 = this.vec3d.x * d20;
      this.particleStyle.doubleValue17 = this.vec3d.y * d20;
      this.particleStyle.doubleValue18 = this.vec3d.z * d20;
      this.particleStyle.shape = shape2;
      this.particleStyle.intValue = (int)Math.round(d12);
      this.particleStyle.doubleValue3 = d13;
      this.particleStyle.doubleValue4 = d14;
      this.particleStyle.x = d15;
      this.particleStyle.doubleValue2 = d16;
      this.particleStyle.doubleValue7 = i != 0 ? d17 * 0.3 : d17;
      this.particleStyle.doubleValue10 = d18;
      this.particleStyle.doubleValue13 = d19;
      this.particleStyle.blend = blend2;
      this.particleStyle.doubleValue11 = i != 0 ? 2.4 : (shape2 == ParticleEmitterEngine.Shape.Petal ? 0.8 : 1.4);
      this.particleStyle.doubleValue15 = shape2 == ParticleEmitterEngine.Shape.Cash
         ? 3.2
         : (shape2 == ParticleEmitterEngine.Shape.Petal ? 2.1 : (shape2 == ParticleEmitterEngine.Shape.Shard ? 5.0 : 3.0));
      this.particleStyle.fadeCurve = i2 != 0 ? ParticleCurves.FadeCurve.QUICK_FADE : ParticleCurves.FadeCurve.HOLD_FADE;
      this.particleStyle.scaleCurve = i2 != 0
         ? ParticleCurves.ScaleCurve.POP
         : (i != 0 ? ParticleCurves.ScaleCurve.SHRINK : ParticleCurves.ScaleCurve.CONSTANT);
      particleEmitterEngine3.emit(vec7, this.particleStyle);
   }

   @Override
   public void onDisable() {
      this.lock = this.lock2 = null;
      this.intValue = -1;
      SharedRenderEffects.PARTICLE_EMITTER_ENGINE.releaseOwner(1);
   }
}
