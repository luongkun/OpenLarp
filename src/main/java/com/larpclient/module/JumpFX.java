package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.JumpEventDetector;
import com.larpclient.JumpRingRenderer;
import com.larpclient.LarpClient;
import com.larpclient.ParticleEffectPreset;
import com.larpclient.ParticleStyle;
import com.larpclient.RenderClock;
import com.larpclient.SahurSkeleton;
import com.larpclient.ShockwaveEdgeTracer;
import com.larpclient.ShockwaveEffects;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class JumpFX extends Module {
   private static JumpFX jumpFX;
   private final ModeSetting mode = this.addSetting(
      new ModeSetting(
         "Mode",
         "Terrain outlines, stars and Clarity jump effects",
         "Star of David",
         "Terrain",
         "Star of David",
         "Ripple",
         "Shockwave",
         "Rune",
         "Bloom",
         "Corona",
         "Vortex",
         "Spectrum",
         "Cloud",
         "End Rod",
         "Crit",
         "Flame",
         "Soul Flame",
         "Happy Villager"
      )
   );
   private final ModeSetting trigger = this.addSetting(new ModeSetting("Trigger", "Movement transition", "Land", "Jump", "Land", "Both"));
   private final NumberSetting maximumRadius = this.addSetting(new NumberSetting("Maximum Radius", "Blocks", 1.0, 1.0, 8.0, 0.25));
   private final NumberSetting pulseDuration = this.addSetting(new NumberSetting("Pulse Duration", "Seconds", 1.0, 0.3, 3.0, 0.05));
   private final NumberSetting waveWidth = this.addSetting(new NumberSetting("Wave Width", "Soft wave band in blocks", 0.9, 0.5, 3.0, 0.05));
   private final NumberSetting outlineThickness = this.addSetting(
      new NumberSetting("Outline Thickness", "World-space stroke width", 0.04, 0.005, 0.08, 0.005) {
         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, "%.3f", this.getValue());
         }
      }
   );
   private final ModeSetting colorTheme = this.addSetting(
      new ModeSetting("Color Theme", "Theme gradient, white or custom color", "Custom", "Theme", "White", "Custom")
   );
   private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Custom outline color", -15204097));
   private final NumberSetting opacity = this.addSetting(new NumberSetting("Opacity", "Outline opacity", 0.35, 0.05, 1.0, 0.05));
   private final NumberSetting glowIntensity = this.addSetting(
      new NumberSetting("Glow Intensity", "Soft strokes and quality-controlled bloom", 2.0, 0.0, 2.0, 0.05)
   );
   private final ColorSetting circleColour = this.addSetting(new ColorSetting("Circle Colour", "Primary circle color", -9452545));
   private final ColorSetting circleColour2 = this.addSetting(new ColorSetting("Circle Colour 2", "Secondary circle color", -3703297));
   private final NumberSetting circleSize = this.addSetting(new NumberSetting("Circle Size", "Circle scale in blocks", 1.6, 0.5, 6.0, 0.1));
   private final NumberSetting circleDuration = this.addSetting(new NumberSetting("Circle Duration", "Seconds", 0.9, 0.2, 3.0, 0.1));
   private final BooleanSetting circleThroughWalls = this.addSetting(new BooleanSetting("Circle Through Walls", "Show circles through terrain", false));
   private final NumberSetting radius = this.addSetting(new NumberSetting("Radius", "Particle ring radius in blocks", 0.6, 0.1, 3.0, 0.1));
   private final NumberSetting points = this.addSetting(new NumberSetting("Points", "Particles per jump or landing", 16.0, 4.0, 64.0, 1.0));
   private final BooleanSetting y = this.addSetting(new BooleanSetting("Only Sprinting", "Emit Clarity effects only while sprinting", false));
   private final ParticleEffectPreset.State state = new ParticleEffectPreset.State();
   private final ArrayList<Particle> particles = new ArrayList<>();
   private JumpFX.Snapshot snapshot;
   private final JumpEventDetector jumpEventDetector = new JumpEventDetector();
   private final ShockwaveEffects shockwaveEffects = new ShockwaveEffects();
   private Object lock;
   private Object lock2;

   public JumpFX() {
      super("JumpFX", "Show glowing effects on jumps and landings", Category.VISUALS, -1);
      jumpFX = this;
      this.color.visibleWhen(() -> this.isShockwaveMode() && this.colorTheme.is("Custom"));

      for (Setting setting : List.of(this.maximumRadius, this.pulseDuration, this.outlineThickness, this.colorTheme, this.opacity)) {
         setting.visibleWhen(this::isShockwaveMode);
      }

      for (Setting setting2 : List.of(this.circleColour, this.circleColour2, this.circleSize, this.circleDuration, this.circleThroughWalls)) {
         setting2.visibleWhen(() -> ParticleEffectPreset.indexOf(this.mode.getValue()) >= 0);
      }

      for (NumberSetting numberSetting : List.of(this.radius, this.points)) {
         numberSetting.visibleWhen(() -> ParticleEffectPreset.isCustom(this.mode.getValue()));
      }

      this.y.visibleWhen(() -> ParticleEffectPreset.contains(this.mode.getValue()));
      this.glowIntensity.visibleWhen(() -> this.isShockwaveMode() || ParticleEffectPreset.indexOf(this.mode.getValue()) >= 0);
      this.waveWidth.visibleWhen(() -> this.mode.is("Terrain"));
      this.mode.onChanged(arg -> {
         this.clear();
         ClientLog.info("JumpFX", "Mode changed: {}; active pulses cleared", arg);
      });
   }

   public Setting<?> getMode() {
      return this.mode;
   }

   public List<Setting<?>> generalSettings() {
      return List.of(this.mode, this.trigger, this.y);
   }

   public List<Setting<?>> particleSettings() {
      return List.of(
         this.maximumRadius,
         this.pulseDuration,
         this.waveWidth,
         this.outlineThickness,
         this.circleSize,
         this.circleDuration,
         this.circleThroughWalls,
         this.radius,
         this.points
      );
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.colorTheme, this.color, this.opacity, this.glowIntensity, this.circleColour, this.circleColour2);
   }

   public static JumpFX getJumpFX() {
      return jumpFX;
   }

   @Override
   public void onEnable() {
      this.reset();
      ClientLog.info("JumpFX", "Enabled; mode={}, trigger={}, bounded world effects and native particles", this.mode.getValue(), this.trigger.getValue());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   private boolean isShockwaveMode() {
      return this.mode.is("Terrain") || this.mode.is("Star of David");
   }

   private void clear() {
      this.shockwaveEffects.clear();
      this.state.clear();
      this.snapshot = null;

      for (Particle particle2 : this.particles) {
         particle2.markDead();
      }

      this.particles.clear();
      JumpRingRenderer.close();
   }

   public void reset() {
      this.jumpEventDetector.reset();
      this.clear();
      this.lock = this.lock2 = null;
   }

   public void spawnParticles() {
      if (this.isEnabled()) {
         this.snapshot = null;
         int i = ParticleEffectPreset.indexOf(this.mode.getValue());
         if (this.isRuntimeActive() && i >= 0 && !this.state.unmodifiableList().isEmpty()) {
            this.snapshot = new JumpFX.Snapshot(
               i,
               this.circleColour.getValue(),
               this.circleSize.getValue(),
               this.circleDuration.getValue(),
               this.circleThroughWalls.getValue(),
               this.glowIntensity.getValue().floatValue(),
               RenderClock.getTime()
            );
            JumpRingRenderer.setTint(this.circleColour2.getValue());
         }
      }
   }

   private boolean isEligible() {
      ClientPlayerEntity player = this.getPlayer();
      Module module2 = LarpClient.getInstance().getModuleManager().getModule("Fly");
      Module module3 = LarpClient.getInstance().getModuleManager().getModule("Freecam");
      return player != null
         && player.isAlive()
         && !player.isSpectator()
         && !player.isTouchingWater()
         && !player.isInLava()
         && !player.isClimbing()
         && !player.hasVehicle()
         && !player.isGliding()
         && !player.getAbilities().flying
         && (module2 == null || !module2.isOperational())
         && (module3 == null || !module3.isOperational());
   }

   private JumpEventDetector.Sample getSample() {
      ClientPlayerEntity player2 = this.getPlayer();
      if (this.lock != getMc().world || this.lock2 != player2) {
         this.reset();
         this.lock = getMc().world;
         this.lock2 = player2;
      }

      return new JumpEventDetector.Sample(this.lock, player2, player2.getEntityPos(), player2.isOnGround(), this.isEligible());
   }

   public void detect() {
      if (this.isEnabled() && this.isRuntimeActive() && this.isInGame()) {
         this.trigger(this.jumpEventDetector.detect(this.getSample()));
      }
   }

   public void tick() {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && this.isInGame()) {
            this.shockwaveEffects.prune(RenderClock.tickSeconds());
            this.state.prune(RenderClock.tickSeconds(), this.circleDuration.getValue());
            this.particles.removeIf(arg2 -> !arg2.isAlive());
            this.trigger(this.jumpEventDetector.detectNow(this.getSample()));
         } else {
            this.reset();
         }
      }
   }

   private void trigger(JumpEventDetector.Result result) {
      if (JumpEventDetector.matches(this.trigger.getValue(), result.event())) {
         if (!this.isShockwaveMode()) {
            if (!this.y.getValue() || this.getPlayer().isSprinting()) {
               int i2 = ParticleEffectPreset.indexOf(this.mode.getValue());
               if (i2 >= 0) {
                  this.state.add(new ParticleEffectPreset.Snapshot(result.source(), RenderClock.tickSeconds(), ThreadLocalRandom.current().nextFloat()));
               } else {
                  ParticleEffect particleEffect = ParticleEffectPreset.effectOf(this.mode.getValue());
                  if (particleEffect == null) {
                     return;
                  }

                  for (Vec3d vec : ParticleEffectPreset.burstPoints(result.source(), this.radius.getValue(), this.points.getValue().intValue())) {
                     if (this.particles.size() == 384) {
                        this.particles.removeFirst().markDead();
                     }

                     Particle particle3 = getMc().particleManager.addParticle(particleEffect, vec.x, vec.y, vec.z, 0.0, 0.02, 0.0);
                     if (particle3 != null) {
                        this.particles.add(particle3);
                     }
                  }
               }
            }
         } else {
            ShockwaveEffects.Shockwave shockwave2 = this.shockwave(
               result.source(), RenderClock.tickSeconds(), this.mode.is("Terrain") ? this.terrainSource(result.source().y) : null
            );
            if (shockwave2 != null) {
               this.shockwaveEffects.add(shockwave2);
            }
         }
      }
   }

   public ShockwaveEffects.Shockwave shockwave(Vec3d vec2, double d, ShockwaveEdgeTracer.ShapeSource shapeSource) {
      if (this.isEnabled()) {
         if (!this.isShockwaveMode()) {
            return null;
         } else {
            boolean flag = this.mode.is("Star of David");
            List list = flag ? SahurSkeleton.EDGES : ShockwaveEdgeTracer.edges(vec2, this.maximumRadius.getValue(), shapeSource);
            if (list.isEmpty()) {
               return null;
            } else {
               int i3 = this.colorTheme.is("Theme") ? GuiTheme.intValue : (this.colorTheme.is("White") ? -1 : this.color.getValue());
               int i4 = this.colorTheme.is("Theme") ? GuiTheme.intValue2 : i3;
               return new ShockwaveEffects.Shockwave(
                  vec2,
                  d,
                  this.maximumRadius.getValue(),
                  this.pulseDuration.getValue(),
                  this.waveWidth.getValue(),
                  this.outlineThickness.getValue(),
                  i3,
                  i4,
                  this.opacity.getValue(),
                  this.glowIntensity.getValue(),
                  list,
                  flag ? ShockwaveEffects.Style.STAR_OF_DAVID : ShockwaveEffects.Style.TERRAIN
               );
            }
         }
      } else {
         return null;
      }
   }

   private ShockwaveEdgeTracer.ShapeSource terrainSource(double d2) {
      ClientWorld world2 = getMc().world;
      ShapeContext shapeContext = ShapeContext.of(this.getPlayer());
      return (arg4, arg3) -> {
         ArrayList list2 = new ArrayList();
         int i5 = (int)Math.floor(d2);

         for (int i6 = i5 - 3; i6 <= i5 + 3; i6++) {
            BlockPos pos = new BlockPos(arg4, i6, arg3);
            if (world2.isChunkLoaded(pos)) {
               BlockState state2 = world2.getBlockState(pos);
               if (state2.getFluidState().isEmpty()) {
                  for (Box box : state2.getCollisionShape(world2, pos, shapeContext).getBoundingBoxes()) {
                     list2.add(box.offset(arg4, i6, arg3));
                     if (list2.size() > 32) {
                        return list2;
                     }
                  }
               }
            }
         }

         return list2;
      };
   }

   public boolean hasGlow() {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && (this.snapshot != null && this.snapshot.glow() > 0.0F || this.shockwaveEffects.unmodifiableList().stream().anyMatch(arg5 -> arg5.glow() > 0.0))
         : false;
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag2) {
      if (this.isEnabled() && this.isRuntimeActive()) {
         if (this.snapshot != null) {
            JumpFX.Snapshot snapshot2 = this.snapshot;
            float f = flag2 ? Math.clamp(snapshot2.glow() * 0.2F, 0.0F, 1.0F) : 1.0F;
            if (f > 0.0F) {
               for (ParticleEffectPreset.Snapshot snapshot3 : this.state.unmodifiableList()) {
                  float f2 = (float)((snapshot2.now() - snapshot3.born()) / snapshot2.duration());
                  if (f2 >= 0.0F && f2 < 1.0F) {
                     effectGeometryRenderer.ring(snapshot3.source(), snapshot2.size(), f2, snapshot3.seed(), snapshot2.primary(), snapshot2.style(), snapshot2.walls(), f);
                  }
               }
            }
         }

         effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);
         double d11 = RenderClock.getTime();

         for (ShockwaveEffects.Shockwave shockwave3 : this.shockwaveEffects.unmodifiableList()) {
            if (!flag2 || !(shockwave3.glow() <= 0.0)) {
               double d12 = Math.clamp((d11 - shockwave3.born()) / shockwave3.duration(), 0.0, 1.0);
               int i7 = ColorMath.lerpColor(shockwave3.from(), shockwave3.to(), d12);
               int i8 = shockwave3.style() == ShockwaveEffects.Style.STAR_OF_DAVID ? 1 : 0;
               double d3 = i8 != 0 ? ShockwaveEffects.radius(shockwave3, d11) : 1.0;

               for (ShockwaveEdgeTracer.Edge edge : shockwave3.edges()) {
                  double d4 = (i8 != 0 ? ShockwaveEffects.fade(shockwave3, d11) : ShockwaveEffects.intensity(shockwave3, edge.distance(), d11))
                     * shockwave3.opacity();
                  if (!(d4 < 0.003)) {
                     Vec3d vec3 = edge.from();
                     Vec3d vec4 = edge.to();
                     double d5 = vec3.x;
                     double d6 = vec3.y;
                     double d7 = vec3.z;
                     double d8 = vec4.x;
                     double d9 = vec4.y;
                     double d10 = vec4.z;
                     if (i8 != 0) {
                        d5 = SahurSkeleton.offset(shockwave3.source().x, d5, d3);
                        d7 = SahurSkeleton.offset(shockwave3.source().z, d7, d3);
                        d8 = SahurSkeleton.offset(shockwave3.source().x, d8, d3);
                        d10 = SahurSkeleton.offset(shockwave3.source().z, d10, d3);
                        d6 = d9 = shockwave3.source().y + 0.012;
                     }

                     renderShockwave(effectGeometryRenderer, shockwave3, flag2, i7, d4, d5, d6, d7, d8, d9, d10);
                  }
               }
            }
         }

         effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
      }
   }

   private static void renderShockwave(
      EffectGeometryRenderer effectGeometryRenderer2,
      ShockwaveEffects.Shockwave shockwave4,
      boolean flag3,
      int i9,
      double d13,
      double d14,
      double d15,
      double d16,
      double d17,
      double d18,
      double d19
   ) {
      if (flag3) {
         int i10 = ColorMath.fade(i9, d13 * shockwave4.glow() * 0.2);
         effectGeometryRenderer2.triangle(d14, d15, d16, d17, d18, d19, shockwave4.thickness() * 2.0, shockwave4.thickness() * 2.0, i10, i10);
      } else {
         for (int i12 = 0; i12 < 3 && shockwave4.glow() > 0.0; i12++) {
            double d20 = shockwave4.thickness() * (2.0 + i12 * 1.5);
            int i11 = ColorMath.fade(i9, d13 * shockwave4.glow() * 0.065 / (i12 + 1));
            effectGeometryRenderer2.triangle(d14, d15, d16, d17, d18, d19, d20, d20, i11, i11);
         }

         int i13 = ColorMath.fade(ColorMath.lerpColor(i9, i9 & 0xFF000000 | 16777215, 0.4), d13);
         effectGeometryRenderer2.triangle(d14, d15, d16, d17, d18, d19, shockwave4.thickness(), shockwave4.thickness(), i13, i13);
      }
   }

   private record Snapshot(int style, int primary, double size, double duration, boolean walls, float glow, double now) {
   }
}
