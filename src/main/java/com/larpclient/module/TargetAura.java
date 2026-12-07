package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.ControlCategory;
import com.larpclient.DebugProfiler;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.ParticleCurves;
import com.larpclient.ParticleEmitterEngine;
import com.larpclient.ParticleStyle;
import com.larpclient.RenderClock;
import com.larpclient.RibbonCapacity;
import com.larpclient.SharedRenderEffects;
import com.larpclient.SmoothedValue;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class TargetAura extends Module {
   private static TargetAura targetAura;
   private final ModeSetting style = this.addSetting(
      new ModeSetting("Style", "Composed target effect", "Orbit", "Orbit", "Helix", "Energy", "Halo", "Atom", "Vortex", "Scanner", "Star of David")
   );
   private final ModeSetting source = this.addSetting(new ModeSetting("Source", "Read-only target source", "Auto", "Auto", "Aura", "Combat", "Crosshair") {
      @Override
      public void setValue(String text) {
         super.setValue(TargetAura.normalizeName(text));
      }

      @Override
      public boolean acceptsValue(String text) {
         return super.acceptsValue(TargetAura.normalizeName(text));
      }
   });
   private final NumberSetting speed = this.addSetting(new NumberSetting("Speed", "Cycles per second", 0.65, 0.1, 3.0, 0.05));
   private final NumberSetting width = this.addSetting(new NumberSetting("Width", "Trail width", 0.045, 0.01, 0.15, 0.005));
   private final NumberSetting particlesPerSecond = this.addSetting(new NumberSetting("Particles Per Second", "Persistent aura emission", 18.0, 0.0, 60.0, 1.0));
   private final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Explicit glow pass", true));
   private final BooleanSetting themeColors = this.addSetting(new BooleanSetting("Theme Colors", "Follow current theme", true));
   private final ColorSetting z;
   private final ColorSetting gradient;
   private final ParticleStyle particleStyle;
   private double doubleValue;
   private int intValue;
   private final SmoothedValue smoothedValue;
   private final RibbonCapacity.State2[] state2s;
   private double y;
   private final ArrayList<TargetAura.Snapshot> snapshots;
   private final ArrayList<TargetAura.Snapshot2> snapshot2s;
   private boolean flag;
   private boolean flag2;
   private Object lock;
   private int intValue2;
   private Vec3d vec3d;

   private static String normalizeName(String text2) {
      return "KillAura".equalsIgnoreCase(text2) ? "Aura" : text2;
   }

   public TargetAura() {
      super("TargetAura", "Show glowing effects around your target", Category.VISUALS, -1);
      this.z = this.addSetting(new ColorSetting("Color", "Primary color", GuiTheme.intValue));
      this.gradient = this.addSetting(new ColorSetting("Gradient", "Secondary color", GuiTheme.intValue2));
      this.particleStyle = new ParticleStyle();
      this.smoothedValue = new SmoothedValue();
      this.state2s = new RibbonCapacity.State2[18];

      for (int i = 0; i < this.state2s.length; i++) {
         this.state2s[i] = new RibbonCapacity.State2(65);
      }

      this.y = Double.NaN;
      this.snapshots = new ArrayList<>(10);
      this.snapshot2s = new ArrayList<>(8);
      this.intValue2 = -1;
      targetAura = this;
      this.z.visibleWhen(() -> !this.themeColors.getValue());
      this.gradient.visibleWhen(() -> !this.themeColors.getValue());
      this.style.onChanged(arg -> ClientLog.info("TargetAura", "Style changed: {}", arg));
   }

   public static TargetAura getTargetAura() {
      return targetAura;
   }

   public List<Setting<?>> styleSettings() {
      return List.of(this.style, this.source, this.speed, this.width, this.particlesPerSecond, this.bloom);
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.themeColors, this.z, this.gradient);
   }

   public boolean isActive() {
      return this.isEnabled() ? this.flag && this.flag2 : false;
   }

   @Override
   public void onEnable() {
      ClientLog.info(
         "TargetAura",
         "Expanded body-height aura: style={}, width={}, particle rate={}/s; readable base with bloom off",
         this.style.getValue(),
         this.width.getValue(),
         this.particlesPerSecond.getValue()
      );
   }

   @Override
   public void onTick() {
      LivingEntity living = ControlCategory.currentTarget(this.source.getValue());
      if (living == null) {
         this.doubleValue = 0.0;
      } else {
         this.trackTarget(living, living.getEntityPos());
         this.doubleValue = this.doubleValue + this.particlesPerSecond.getValue() * 0.05;
         int i2 = (int)this.doubleValue;
         this.doubleValue -= i2;
         if (i2 != 0) {
            ParticleStyle particleStyle2 = this.particleStyle(i2, living.getWidth(), living.getHeight());
            SharedRenderEffects.PARTICLE_EMITTER_ENGINE.emit(living.getEntityPos().add(0.0, this.baseRadius(living.getHeight()), 0.0), particleStyle2);
         }
      }
   }

   private double baseRadius(double d) {
      if (this.style.is("Halo")) {
         return d + 0.22;
      } else {
         return this.style.is("Star of David") && Double.isFinite(this.y) ? this.y : d * 0.65;
      }
   }

   public ParticleStyle particleStyle(int i3, double d2, double d3) {
      this.particleStyle.intValue4 = 2;
      this.particleStyle.intValue = i3;
      this.particleStyle.emitterShape = ParticleStyle.EmitterShape.CYLINDER;
      boolean flag4 = this.style.is("Star of David");
      this.particleStyle.z = this.particleStyle.doubleValue6 = (d2 * 0.75 + 0.35) * (flag4 ? 2.6 : 2.0);
      this.particleStyle.doubleValue5 = d3 * (this.style.is("Halo") ? 0.08 : (flag4 ? 0.1 : 0.8));
      this.particleStyle.intValue2 = this.themeColors.getValue() ? GuiTheme.intValue : this.z.getValue();
      this.particleStyle.intValue3 = this.themeColors.getValue() ? GuiTheme.intValue2 : this.gradient.getValue();
      this.particleStyle.x = 0.85;
      this.particleStyle.doubleValue2 = 1.4;
      this.particleStyle.doubleValue3 = 0.055;
      this.particleStyle.doubleValue4 = 0.13;
      this.particleStyle.intValue5 = 128;
      this.particleStyle.doubleValue10 = -0.05;
      this.particleStyle.doubleValue7 = 0.1;
      this.particleStyle.doubleValue9 = 0.12;
      this.particleStyle.doubleValue13 = 0.3;
      this.particleStyle.doubleValue14 = 1.5;
      this.particleStyle.flag3 = this.bloom.getValue();
      this.particleStyle.shape = ParticleEmitterEngine.Shape.Glow;
      this.particleStyle.blend = ParticleStyle.Blend.ADDITIVE;
      this.particleStyle.doubleValue8 = 1.0;
      if (flag4) {
         this.particleStyle.doubleValue14 = 0.6;
         this.particleStyle.doubleValue13 = 0.18;
      }

      if (!this.style.is("Halo")) {
         this.particleStyle.intValue2 = ColorMath.fade(this.particleStyle.intValue2, 0.85);
         this.particleStyle.intValue3 = ColorMath.fade(this.particleStyle.intValue3, 0.65);
         this.particleStyle.doubleValue4 = 0.11;
         if (++this.intValue % 9 == 0) {
            this.particleStyle.shape = ParticleEmitterEngine.Shape.Spark;
            this.particleStyle.doubleValue3 = 0.025;
            this.particleStyle.doubleValue4 = 0.045;
            this.particleStyle.x = 0.18;
            this.particleStyle.doubleValue2 = 0.35;
            this.particleStyle.doubleValue7 = 0.75;
            this.particleStyle.doubleValue8 = 0.35;
            this.particleStyle.doubleValue13 = 0.08;
            this.particleStyle.intValue2 = ColorMath.lerpColor(this.particleStyle.intValue2, this.particleStyle.intValue2 & 0xFF000000 | 16777215, 0.35);
         }
      }

      return this.particleStyle;
   }

   public void tick(float f) {
      if (this.isEnabled()) {
         this.flag = false;
         this.y = Double.NaN;
         this.snapshots.clear();
         this.snapshot2s.clear();

         for (RibbonCapacity.State2 state2 : this.state2s) {
            state2.clear();
         }

         if (this.isRuntimeActive()) {
            LivingEntity living2 = ControlCategory.currentTarget(this.source.getValue());
            double d9 = this.smoothedValue.smooth(RenderClock.getTime(), this.speed.getValue());
            if (living2 == null) {
               this.vec3d = null;
               this.intValue2 = -1;
            } else {
               Vec3d vec3 = living2.getLerpedPos(f);
               this.trackTarget(living2, vec3);
               this.flag = true;
               this.flag2 = this.bloom.getValue();
               double d4 = living2.getWidth() * 0.75 + 0.35;
               double d5 = living2.getHeight();
               int i4 = this.themeColors.getValue() ? GuiTheme.intValue : this.z.getValue();
               int i5 = this.themeColors.getValue() ? GuiTheme.intValue2 : this.gradient.getValue();
               if (!this.style.is("Orbit") && !this.style.is("Helix")) {
                  if (this.style.is("Energy")) {
                     this.renderState(this.state2s[0], vec3, d4, d5 * 0.48, d5, d9, i4, i5);
                     this.renderState(this.state2s[1], vec3, d4 * 0.92, d5 * 0.88, d5, -d9 * 0.83 + 2.1, i5, i4);
                     this.addPoint(helixPoint(vec3, d4, d5 * 0.48, d5, d9, RenderClock.getTime(), 1.0), this.width.getValue() * 2.1, i4);
                     this.addPoint(
                        helixPoint(vec3, d4 * 0.92, d5 * 0.88, d5, -d9 * 0.83 + 2.1, RenderClock.getTime(), 1.0), this.width.getValue() * 2.1, i5
                     );
                     this.addParticle(vec3.add(0.0, 0.055, 0.0), d4 * 1.1, this.width.getValue() * 2.5, ColorMath.fade(i4, 0.6));
                  } else if (this.style.is("Atom")) {
                     this.addOrbit(vec3, d4, d5, d9, i4, i5);
                  } else if (this.style.is("Vortex")) {
                     this.addHelix(vec3, d4, d5, d9, i4, i5);
                  } else if (this.style.is("Scanner")) {
                     this.addRibbon(vec3, d4, d5, d9, i4, i5);
                  } else if (this.style.is("Star of David")) {
                     this.addEnergy(vec3, d4, d5, d9, i4, i5);
                  } else {
                     Vec3d vec = vec3.add(0.0, d5 + 0.22 + Math.sin(d9 * 0.6) * 0.045, 0.0);
                     this.addParticle(vec, d4 * 1.05, this.width.getValue() * 3.0, ColorMath.fade(i4, 0.95));
                     this.addParticle(vec, d4 * 1.05, this.width.getValue() * 6.0, ColorMath.fade(i5, 0.25));
                     this.renderState(this.state2s[0], vec3, d4 * 1.05, vec.y - vec3.y, d5 * 0.08, d9 * 0.65, i4, i5);
                     this.addPoint(
                        helixPoint(vec3, d4 * 1.05, vec.y - vec3.y, d5 * 0.08, d9 * 0.65, RenderClock.getTime(), 1.0),
                        this.width.getValue() * 1.8,
                        i4
                     );
                     this.addParticle(vec3.add(0.0, 0.055, 0.0), d4 * 1.05, this.width.getValue() * 2.0, ColorMath.fade(i5, 0.55));
                  }
               } else {
                  boolean flag5 = this.style.is("Helix");

                  for (int i6 = 0; i6 < 2; i6++) {
                     RibbonCapacity.State2 state22 = this.state2s[i6];

                     for (int i7 = 0; i7 <= 64; i7++) {
                        double d6 = i7 / 64.0;
                        Vec3d vec2 = wavePoint(vec3, d4, d5, d9, i6, d6, flag5);
                        double d7 = flag5 ? Math.sin(Math.PI * d6) : fadeIn(d6);
                        double d8 = this.width.getValue() * d7 * 3.4;
                        int i8 = ColorMath.fade(ColorMath.lerpColor(i5, i4, d6), 0.92 * (flag5 ? Math.sin(Math.PI * d6) : Math.pow(d6, 0.65)));
                        state22.add(vec2, d8, i8);
                     }

                     double d10 = flag5 ? 0.5 + 0.44 * Math.sin(d9 * 0.33 + i6 * Math.PI) : 1.0;
                     this.addPoint(
                        wavePoint(vec3, d4, d5, d9, i6, d10, flag5),
                        this.width.getValue() * (flag5 ? 1.6 : 2.1),
                        ColorMath.lerpColor(i5, i4, d10)
                     );
                  }

                  this.addParticle(vec3.add(0.0, 0.055, 0.0), d4 * 1.05, this.width.getValue() * 2.0, ColorMath.fade(i5, 0.55));
               }

               Vec3d vec4 = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();

               for (RibbonCapacity.State2 state23 : this.state2s) {
                  state23.addPoint(vec4);
               }
            }
         }
      }
   }

   private void trackTarget(LivingEntity living3, Vec3d vec5) {
      World world2 = living3.getEntityWorld();
      if (this.lock != world2 || this.intValue2 != living3.getId() || this.vec3d != null && this.vec3d.squaredDistanceTo(vec5) > 64.0) {
         this.doubleValue = 0.0;
         SharedRenderEffects.PARTICLE_EMITTER_ENGINE.releaseOwner(2);
      }

      this.lock = world2;
      this.intValue2 = living3.getId();
      this.vec3d = vec5;
   }

   private void addParticle(Vec3d vec6, double d11, double d12, int i9) {
      this.snapshots.add(new TargetAura.Snapshot(vec6, d11, d12, i9));
   }

   private void addPoint(Vec3d vec7, double d13, int i10) {
      this.snapshot2s.add(new TargetAura.Snapshot2(vec7, d13, ColorMath.lerpColor(i10, i10 & 0xFF000000 | 16777215, 0.55)));
   }

   public static Vec3d wavePoint(Vec3d vec8, double d14, double d15, double d16, int i11, double d17, boolean flag6) {
      double d18 = d16 + i11 * Math.PI + (flag6 ? d17 * Math.PI * 4.0 : -(1.0 - d17) * Math.PI * 1.85);
      double d19 = Math.sin(d18 * 2.3 + d16 * 0.23 + i11);
      double d20 = d14 * (1.0 + 0.045 * d19);
      double d21 = flag6 ? d15 * (0.06 + 0.97 * d17) : 0.54 * d15 + Math.sin(d18 * 1.2) * d15 * 0.34;
      d21 += Math.sin(d18 * 1.7 - d16 * 0.31) * d15 * 0.025;
      return vec8.add(Math.cos(d18) * d20, d21, Math.sin(d18) * d20);
   }

   private void addOrbit(Vec3d vec9, double d22, double d23, double d24, int i12, int i13) {
      Vec3d vec10 = vec9.add(0.0, d23 * 0.55, 0.0);
      double d25 = d22 * 1.15;
      double d26 = this.width.getValue();

      for (int i14 = 0; i14 < 3; i14++) {
         double d27 = d24 * 0.18 + i14 * Math.PI * 2.0 / 3.0;
         double d28 = d24 * (1.0 + i14 * 0.17) + i14 * 2.1;
         int i15 = ColorMath.lerpColor(i12, i13, i14 / 2.0);

         for (int i16 = 0; i16 <= 48; i16++) {
            this.state2s[i14].add(orbitPoint(vec10, d25, d23, d27, i16 / 48.0 * Math.PI * 2.0), d26 * 1.3, ColorMath.fade(i15, 0.24));
         }

         for (int i17 = 0; i17 <= 32; i17++) {
            double d29 = i17 / 32.0;
            this.state2s[i14 + 3]
               .add(
                  orbitPoint(vec10, d25, d23, d27, d28 - (1.0 - d29) * Math.PI * 1.1),
                  d26 * fadeIn(d29) * 3.2,
                  ColorMath.fade(ColorMath.lerpColor(i13, i12, d29), 0.95 * Math.pow(d29, 0.65))
               );
         }

         this.addPoint(orbitPoint(vec10, d25, d23, d27, d28), d26 * 2.0, i15);
      }

      this.addParticle(vec9.add(0.0, 0.055, 0.0), d22 * 1.05, d26 * 2.0, ColorMath.fade(i13, 0.5));
   }

   public static Vec3d orbitPoint(Vec3d vec11, double d30, double d31, double d32, double d33) {
      double d34 = Math.toRadians(56.0);
      double d35 = Math.min(d30 * Math.sin(d34), d31 * 0.42);
      double d36 = Math.cos(d33);
      double d37 = Math.sin(d33);
      double d38 = d30 * Math.cos(d34) * d37;
      return vec11.add(Math.cos(d32) * d30 * d36 - Math.sin(d32) * d38, d35 * d37, Math.sin(d32) * d30 * d36 + Math.cos(d32) * d38);
   }

   private void addHelix(Vec3d vec12, double d39, double d40, double d41, int i18, int i19) {
      double d42 = this.width.getValue();

      for (int i20 = 0; i20 < 3; i20++) {
         double d43 = floor(d41 * 0.12 + i20 / 3.0);

         for (int i21 = 0; i21 <= 64; i21++) {
            double d44 = i21 / 64.0;
            double d45 = pulse(d44);
            double d46 = Math.exp(-square((d44 - d43) / 0.09));
            this.state2s[i20]
               .add(
                  spiralPoint(vec12, d39, d40, d41, i20, d44),
                  d42 * (1.6 + 1.6 * d44) * (1.0 + 0.7 * d46) * d45,
                  ColorMath.fade(ColorMath.lerpColor(i18, i19, d44), (0.38 + 0.57 * d46) * d45)
               );
         }

         this.addPoint(spiralPoint(vec12, d39, d40, d41, i20, d43), d42 * 1.9 * pulse(d43), ColorMath.lerpColor(i18, i19, d43));
      }

      this.addParticle(vec12.add(0.0, 0.055, 0.0), d39 * 0.8, d42 * 2.0, ColorMath.fade(i18, 0.55));
      this.addParticle(vec12.add(0.0, d40 * 1.1, 0.0), d39 * 1.36, d42 * 1.6, ColorMath.fade(i19, 0.32));
   }

   public static Vec3d spiralPoint(Vec3d vec13, double d47, double d48, double d49, int i22, double d50) {
      double d51 = d49 * 0.9 + i22 * Math.PI * 2.0 / 3.0 - d50 * Math.PI * 2.3;
      double d52 = d47 * (0.72 + 0.62 * Math.pow(d50, 1.3));
      return vec13.add(Math.cos(d51) * d52, d48 * (0.02 + 1.08 * d50), Math.sin(d51) * d52);
   }

   private static double pulse(double d53) {
      return Math.pow(Math.sin(Math.PI * Math.clamp(d53, 0.0, 1.0)), 0.6);
   }

   private void addRibbon(Vec3d vec14, double d54, double d55, double d56, int i23, int i24) {
      double d57 = this.width.getValue();
      double d58 = d56 * 0.45;
      double d59 = pulseRadius(d55, d58);
      double d60 = Math.sin(d58);
      double d61 = Math.abs(d60) * d55 * 0.32;
      double d62 = Math.min(1.0, d61 * 8.0);
      this.addParticle(vec14.add(0.0, d59, 0.0), d54 * 1.02, d57 * 2.6, ColorMath.fade(i23, 0.95));
      this.addParticle(vec14.add(0.0, d59, 0.0), d54 * 1.02, d57 * 7.0, ColorMath.fade(i24, 0.28));

      for (int i25 = 1; i25 <= 6 && d62 > 0.02; i25++) {
         double d63 = i25 / 6.0;
         this.addParticle(
            vec14.add(0.0, d59 - Math.signum(d60) * d61 * d63, 0.0),
            d54 * (1.02 - 0.04 * d63),
            d57 * 1.6,
            ColorMath.fade(ColorMath.lerpColor(i23, i24, d63), 0.55 * Math.pow(1.0 - d63, 1.4) * d62)
         );
      }

      for (int i26 = 0; i26 < 2; i26++) {
         double d64 = d56 * 1.1 + i26 * Math.PI;
         this.addPoint(vec14.add(Math.cos(d64) * d54 * 1.02, d59, Math.sin(d64) * d54 * 1.02), d57 * 1.8, i26 == 0 ? i23 : i24);
      }
   }

   public static double pulseRadius(double d65, double d66) {
      return 0.04 + (0.5 - 0.5 * Math.cos(d66)) * (d65 + 0.06);
   }

   private void addEnergy(Vec3d vec15, double d67, double d68, double d69, int i27, int i28) {
      double d70 = this.width.getValue();
      double d71 = d69 * 0.45;
      double d72 = Math.sin(d71);
      double d73 = d67 * 1.3 * (1.0 + 0.025 * Math.sin(d69 * 0.5));
      double d74 = d69 * 0.1;
      double d75 = pulseRadius(d68, d71);
      double d76 = Math.abs(d72) * d68 * 0.32;
      double d77 = Math.min(1.0, d76 * 8.0);
      this.y = d75;
      Vec3d vec16 = vec15.add(0.0, d75, 0.0);
      this.addStar(vec16, d73, d74, d69, i27, i28, 1.0, 1.0, 0, true);

      for (int i29 = 1; i29 <= 2 && d77 > 0.02; i29++) {
         double d78 = i29 / 2.0;
         this.addStar(
            vec15.add(0.0, d75 - Math.signum(d72) * d76 * d78, 0.0),
            d73 * (1.0 - 0.04 * d78),
            d74,
            d69,
            i27,
            i28,
            (i29 == 1 ? 0.42 : 0.16) * d77,
            0.7,
            i29 * 6,
            false
         );
      }

      this.addParticle(vec16, d73 * 1.12, d70 * 2.4, ColorMath.fade(i27, 0.85));
      this.addParticle(vec16, d73 * 1.24, d70 * 1.2, ColorMath.fade(i28, 0.45));

      for (int i30 = 1; i30 <= 4 && d77 > 0.02; i30++) {
         double d79 = i30 / 4.0;
         this.addParticle(
            vec15.add(0.0, d75 - Math.signum(d72) * d76 * d79, 0.0),
            d73 * 1.12 * (1.0 - 0.04 * d79),
            d70 * 1.4,
            ColorMath.fade(ColorMath.lerpColor(i27, i28, d79), 0.4 * Math.pow(1.0 - d79, 1.4) * d77)
         );
      }
   }

   private void addStar(Vec3d vec17, double d80, double d81, double d82, int i31, int i32, double d83, double d84, int i33, boolean flag7) {
      double d85 = this.width.getValue();

      for (int i34 = 0; i34 < 2; i34++) {
         int i35 = i34 == 0 ? i31 : i32;
         double d86 = floor(d82 * 0.09 * (i34 == 0 ? 1 : -1) + i34 * 0.5);

         for (int i36 = 0; i36 < 3; i36++) {
            Vec3d vec18 = starPoint(vec17, d80, d81, i34 + i36 * 2);
            Vec3d vec19 = starPoint(vec17, d80, d81, i34 + i36 * 2 + 2);

            for (int i37 = 0; i37 <= 16; i37++) {
               double d87 = i37 / 16.0;
               double d88 = (i36 + d87) / 3.0 - d86;
               double d89 = Math.exp(-square(d88 - Math.rint(d88)) / 0.006);
               this.state2s[i33 + i34 * 3 + i36]
                  .add(vec18.lerp(vec19, d87), d85 * (2.6 + 1.6 * d89) * d84, ColorMath.fade(i35, (0.72 + 0.28 * d89) * d83));
            }
         }

         if (flag7) {
            int i39 = (int)(d86 * 3.0);
            this.addPoint(
               starPoint(vec17, d80, d81, i34 + i39 * 2).lerp(starPoint(vec17, d80, d81, i34 + i39 * 2 + 2), d86 * 3.0 - i39), d85 * 2.3, i35
            );
         }
      }

      if (flag7) {
         for (int i38 = 0; i38 < 6; i38++) {
            this.addPoint(starPoint(vec17, d80, d81, i38), d85 * 1.5, i38 % 2 == 0 ? i31 : i32);
         }
      }
   }

   public static Vec3d starPoint(Vec3d vec20, double d90, double d91, int i40) {
      double d92 = d91 + Math.floorMod(i40, 6) * Math.PI / 3.0;
      return vec20.add(Math.cos(d92) * d90, 0.0, Math.sin(d92) * d90);
   }

   private static double floor(double d93) {
      return d93 - Math.floor(d93);
   }

   private static double square(double d94) {
      return d94 * d94;
   }

   private static double fadeIn(double d95) {
      return (0.12 + 0.88 * Math.pow(d95, 0.8)) * ParticleCurves.smoothstep(d95 / 0.08);
   }

   private static Vec3d helixPoint(Vec3d vec21, double d96, double d97, double d98, double d99, double d100, double d101) {
      double d102 = d99 - (1.0 - d101) * 2.4;
      double d103 = Math.sin(d102 * 2.1 + d100 * 0.7);
      double d104 = d96 * (1.0 + d103 * 0.045);
      return vec21.add(Math.cos(d102) * d104, d97 + d98 * 0.045 * Math.sin(d102 * 1.6), Math.sin(d102) * d104);
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, float f2, boolean flag8) {
      if (this.isEnabled() && this.flag && (!flag8 || this.flag2)) {
         long l = DebugProfiler.startTimer();
         effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);

         for (RibbonCapacity.State2 state24 : this.state2s) {
            effectGeometryRenderer.particleColored(state24, true);
         }

         for (TargetAura.Snapshot snapshot : this.snapshots) {
            effectGeometryRenderer.spriteAt(snapshot.center(), snapshot.radius(), snapshot.width(), snapshot.color());
         }

         for (TargetAura.Snapshot2 snapshot2 : this.snapshot2s) {
            Vec3d vec22 = snapshot2.center();
            effectGeometryRenderer.quad(vec22.x, vec22.y, vec22.z, snapshot2.size() * (flag8 ? 1.8 : 2.6), 0.0, ColorMath.fade(snapshot2.color(), flag8 ? 0.35 : 0.18));
            if (!flag8) {
               effectGeometryRenderer.quad(vec22.x, vec22.y, vec22.z, snapshot2.size(), 0.0, snapshot2.color());
            }
         }

         effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
         DebugProfiler.addSample("TargetAura", l);
      }
   }

   private void renderState(RibbonCapacity.State2 state25, Vec3d vec23, double d105, double d106, double d107, double d108, int i41, int i42) {
      for (int i43 = 0; i43 <= 32; i43++) {
         double d109 = i43 / 32.0;
         Vec3d vec24 = helixPoint(vec23, d105, d106, d107, d108, RenderClock.getTime(), d109);
         double d110 = this.width.getValue() * fadeIn(d109) * 3.4;
         int i44 = ColorMath.fade(ColorMath.lerpColor(i42, i41, d109), Math.pow(d109, 0.65));
         state25.add(vec24, d110, i44);
      }
   }

   @Override
   public void onDisable() {
      this.doubleValue = 0.0;
      this.intValue = 0;
      this.flag = false;
      this.y = Double.NaN;
      this.vec3d = null;
      this.lock = null;
      this.intValue2 = -1;
      this.snapshots.clear();
      this.snapshot2s.clear();

      for (RibbonCapacity.State2 state26 : this.state2s) {
         state26.clear();
      }

      this.smoothedValue.reset();
      SharedRenderEffects.PARTICLE_EMITTER_ENGINE.releaseOwner(2);
   }

   private record Snapshot(Vec3d center, double radius, double width, int color) {
   }

   private record Snapshot2(Vec3d center, double size, int color) {
   }
}
