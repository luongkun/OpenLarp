package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.EffectDrawBuffers;
import com.larpclient.GlyphAtlas;
import com.larpclient.GuiTheme;
import com.larpclient.ParticleCurves;
import com.larpclient.RenderClock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.Vec3d;

public final class PearlParticles extends Module {
   private static PearlParticles pearlParticles;
   private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Particle tint", -8866817));
   private final NumberSetting spawnRate = this.number("Spawn Rate", "Particles per pearl each tick", 10.0, 1.0, 10.0, 1.0);
   private final NumberSetting size = this.number("Size", "Billboard width in blocks", 0.3, 0.05, 0.5, 0.01);
   private final NumberSetting lifetime = this.number("Lifetime", "Seconds", 0.5, 0.5, 3.0, 0.1);
   private final NumberSetting spread = this.number("Spread", "Initial velocity spread", 0.2, 0.01, 0.2, 0.01);
   private final NumberSetting gravity = this.number("Gravity", "Downward acceleration per tick", 0.008, 0.0, 0.03, 0.001);
   private final NumberSetting fadeSpeed = this.number("Fade Speed", "Opacity fade exponent", 2.0, 0.3, 2.0, 0.1);
   private final BooleanSetting colorAnimation = this.addSetting(new BooleanSetting("Color Animation", "Animate the theme gradient", false));
   private final HashMap<Integer, EnderPearlEntity> enderPearlEntityByInteger = new HashMap<>();
   private final ArrayList<PearlParticles.State> states = new ArrayList<>();
   private final Random random = new Random();
   private Object lock;
   private Object x;
   private Vec3d vec3d;
   private int intValue;

   public PearlParticles() {
      super("Pearl Particles", "Add glowing trails to ender pearls", Category.VISUALS, -1);
      pearlParticles = this;
      this.color.visibleWhen(() -> !this.colorAnimation.getValue());
   }

   public List<Setting<?>> particleSettings() {
      return List.of(this.spawnRate, this.size, this.lifetime);
   }

   public List<Setting<?>> getColorAnimation() {
      return List.of(this.colorAnimation, this.color);
   }

   public List<Setting<?>> motionSettings() {
      return List.of(this.spread, this.gravity, this.fadeSpeed);
   }

   private NumberSetting number(String text, String text2, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text, text2, d, d2, d3, d4));
   }

   public static PearlParticles getPearlParticles() {
      return pearlParticles;
   }

   public void clear() {
      this.enderPearlEntityByInteger.clear();
      this.states.clear();
      this.lock = this.x = null;
      this.vec3d = null;
      this.intValue = 0;
   }

   @Override
   public void onEnable() {
      this.clear();
      ClientLog.info("PearlParticles", "Enabled; max 32 observed pearls, 4096 particles; source bloom sprite");
   }

   @Override
   public void onDisable() {
      this.clear();
   }

   @Override
   public void onTick() {
      if (this.isRuntimeActive() && this.isInGame()) {
         Vec3d vec = this.getPlayer().getEntityPos();
         double d7;
         if (this.lock != getMc().world
            || this.x != this.getPlayer()
            || this.vec3d != null && ((d7 = vec.squaredDistanceTo(this.vec3d) - 256.0) == 0.0 ? 0 : (d7 < 0.0 ? -1 : 1)) > 0) {
            this.clear();
         }

         this.lock = getMc().world;
         this.x = this.getPlayer();
         this.vec3d = vec;
         double d5 = RenderClock.tickSeconds();
         this.enderPearlEntityByInteger
            .entrySet()
            .removeIf(arg -> getMc().world.getEntityById(arg.getKey()) != arg.getValue() || arg.getValue().isRemoved());
         HashSet set = new HashSet();
         int i = 0;

         for (Entity entity2 : getMc().world.getEntities()) {
            if (entity2 instanceof EnderPearlEntity enderPearlEntity && !enderPearlEntity.isRemoved() && !(enderPearlEntity.squaredDistanceTo(this.getPlayer()) > 16384.0)) {
               if (++i > 32) {
                  break;
               }

               set.add(enderPearlEntity.getId());
               if (this.enderPearlEntityByInteger.get(enderPearlEntity.getId()) == enderPearlEntity) {
                  double d6 = this.spread.getValue();

                  for (int i2 = 0; i2 < this.spawnRate.getValue().intValue() && this.states.size() < 4096; i2++) {
                     this.states
                        .add(
                           new PearlParticles.State(
                              enderPearlEntity.getEntityPos(),
                              new Vec3d(
                                 (this.random.nextDouble() * 2.0 - 1.0) * d6,
                                 (this.random.nextDouble() * 2.0 - 1.0) * d6 * 0.25,
                                 (this.random.nextDouble() * 2.0 - 1.0) * d6
                              ),
                              this.gravity.getValue(),
                              d5,
                              this.intValue++
                           )
                        );
                  }
               }

               if (this.enderPearlEntityByInteger.size() < 32 || this.enderPearlEntityByInteger.containsKey(enderPearlEntity.getId())) {
                  this.enderPearlEntityByInteger.put(enderPearlEntity.getId(), enderPearlEntity);
               }
            }
         }

         this.enderPearlEntityByInteger.keySet().retainAll(set);
         this.states.removeIf(arg2 -> arg2.isAlive(d5, this.lifetime.getValue()));
      } else {
         this.clear();
      }
   }

   public boolean tick(double d8) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && this.isInGame() && this.lock == getMc().world) {
            for (PearlParticles.State state2 : this.states) {
               double d9 = this.fade(state2, d8);
               if (d9 >= 0.001 && ColorMath.fade(this.colorAt(state2, d8), d9) >>> 24 != 0) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private double fade(PearlParticles.State state3, double d10) {
      double d11 = Math.clamp((d10 - state3.doubleValue2) / this.lifetime.getValue(), 0.0, 1.0);
      return Math.pow(1.0 - d11, this.fadeSpeed.getValue());
   }

   private int colorAt(PearlParticles.State state4, double d12) {
      return this.colorAnimation.getValue()
         ? ColorMath.lerpColor(GuiTheme.intValue, GuiTheme.intValue2, 0.5 + 0.5 * Math.sin(d12 * 2.0 + state4.intValue * 0.04))
         : this.color.getValue();
   }

   public void render(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers, CameraRenderState cameraRenderState, double d13, boolean flag) {
      if (this.isEnabled() && this.isRuntimeActive() && this.lock == getMc().world) {
         GlyphAtlas glyphAtlas = new GlyphAtlas(matrices, effectDrawBuffers, cameraRenderState);

         for (PearlParticles.State state5 : this.states) {
            double d14 = this.fade(state5, d13);
            if (!(d14 < 0.001)) {
               Vec3d vec2 = state5.vec3d2.lerp(state5.vec3d, RenderClock.getTickDelta());
               int i3 = this.colorAt(state5, d13);
               double d15 = Math.clamp((d13 - state5.doubleValue2) / this.lifetime.getValue(), 0.0, 1.0);
               i3 = ColorMath.lerpColor(i3, i3 & 0xFF000000 | 16777215, 0.22 * Math.pow(1.0 - d15, 4.0));
               glyphAtlas.renderPoint(vec2, spread(this.size.getValue(), d15, state5.intValue), ColorMath.fade(i3, d14));
            }
         }
      }
   }

   public static double spread(double d16, double d17, int i4) {
      int i5 = i4 * -1640531527;
      i5 ^= i5 >>> 16;
      double d18 = 0.74 + 0.26 * (i5 >>> 8 & 65535) / 65535.0;
      return d16 * d18 * (1.0 - 0.55 * ParticleCurves.smoothstep(d17));
   }

   private static final class State {
      Vec3d vec3d;
      Vec3d vec3d2;
      Vec3d vec3d3;
      final double doubleValue;
      final double doubleValue2;
      final int intValue;

      State(Vec3d vec3, Vec3d vec4, double d19, double d20, int i6) {
         this.vec3d = this.vec3d2 = vec3;
         this.vec3d3 = vec4;
         this.doubleValue = d19;
         this.doubleValue2 = d20;
         this.intValue = i6;
      }

      boolean isAlive(double d21, double d22) {
         this.vec3d2 = this.vec3d;
         this.vec3d = this.vec3d.add(this.vec3d3);
         this.vec3d3 = this.vec3d3.add(0.0, -this.doubleValue, 0.0).multiply(0.96);
         return d21 - this.doubleValue2 >= d22;
      }
   }
}
