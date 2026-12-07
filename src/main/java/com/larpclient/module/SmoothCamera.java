package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ViewController;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class SmoothCamera extends Module {
   private static SmoothCamera smoothCamera;
   private final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "How the camera follows movement", "Default", "Default", "Smooth"));
   private final BooleanSetting enableFirstPov = this.addSetting(new BooleanSetting("Enable First POV", "Also smooth camera movement in first person", false));
   private final BooleanSetting resetOnPerspective = this.addSetting(
      new BooleanSetting("Reset On Perspective", "Reset smoothing when switching perspective", true)
   );
   private final NumberSetting horizontalFactor = this.number("Horizontal Factor", "Higher values add more horizontal lag", 0.9);
   private final NumberSetting verticalFactor = this.number("Vertical Factor", "Higher values add more vertical lag", 0.93);
   private final NumberSetting smoothHorizontalSpeed = this.addSetting(
      new NumberSetting("Smooth Horizontal Speed", "Horizontal follow speed in blocks per second", 2.2, 0.1, 10.0, 0.1)
   );
   private final NumberSetting smoothVerticalSpeed = this.addSetting(
      new NumberSetting("Smooth Vertical Speed", "Higher values make vertical movement catch up faster", 1.4, 0.1, 10.0, 0.1)
   );
   private final SmoothCamera.State state = new SmoothCamera.State();
   private Object lock;
   private Object lock2;
   private Object lock3;
   private Vec3d vec3d;
   private long x;

   public SmoothCamera() {
      super("SmoothCamera", "Smooth camera movement as you move", Category.PLAYER, -1);
      smoothCamera = this;
      this.horizontalFactor.visibleWhen(() -> this.mode.is("Default"));
      this.verticalFactor.visibleWhen(() -> this.mode.is("Default"));
      this.smoothHorizontalSpeed.visibleWhen(() -> this.mode.is("Smooth"));
      this.smoothVerticalSpeed.visibleWhen(() -> this.mode.is("Smooth"));

      for (Setting setting : this.getSettings()) {
         setting.onChanged(arg -> this.reset());
      }
   }

   public static SmoothCamera getSmoothCamera() {
      return smoothCamera;
   }

   public static boolean isTransitionOwner(ViewController.Owner owner) {
      return owner == ViewController.Owner.NONE
         || owner == ViewController.Owner.AURA
         || owner == ViewController.Owner.AUTOTRAP
         || owner == ViewController.Owner.AUTOWEB
         || owner == ViewController.Owner.AUTOANCHOR
         || owner == ViewController.Owner.MACE
         || owner == ViewController.Owner.AUTOCRYSTAL
         || owner == ViewController.Owner.PEARLCATCH
         || owner == ViewController.Owner.WINDHOP;
   }

   private NumberSetting number(String text, String text2, double d) {
      return this.addSetting(new NumberSetting(text, text2, d, 0.0, 1.0, 0.01) {
         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, "%.2f", this.getValue());
         }
      });
   }

   public Vec3d smoothPosition(Camera camera2, Vec3d vec) {
      if (!this.isEnabled()) {
         return vec;
      } else {
         MinecraftClient client2 = getMc();
         if (this.isRuntimeActive()
            && client2 != null
            && client2.world != null
            && client2.player != null
            && client2.player.isAlive()
            && camera2.getFocusedEntity() != null
            && !(camera2.getFocusedEntity() instanceof LivingEntity living && living.isSleeping())
            && !mc.gameRenderer.isRenderingPanorama()
            && isTransitionOwner(ViewController.getOwner())
            && (!client2.options.getPerspective().isFirstPerson() || this.enableFirstPov.getValue())) {
            long l = System.nanoTime();
            Perspective perspective2 = client2.options.getPerspective();
            double d2 = (l - this.x) * 1.0E-9;
            int i = this.lock == client2.world
                  && this.lock2 == camera2.getFocusedEntity()
                  && (!this.resetOnPerspective.getValue() || this.lock3 == perspective2)
                  && this.vec3d != null
                  && !(this.vec3d.squaredDistanceTo(vec) > 256.0)
                  && !(d2 > 0.25)
               ? 0
               : 1;
            this.lock = client2.world;
            this.lock2 = camera2.getFocusedEntity();
            this.lock3 = perspective2;
            this.vec3d = vec;
            this.x = l;
            if (i != 0) {
               this.state.reset();
            }

            return this.state
               .smooth(
                  vec,
                  d2,
                  this.mode.is("Smooth"),
                  this.horizontalFactor.getValue(),
                  this.verticalFactor.getValue(),
                  this.smoothHorizontalSpeed.getValue(),
                  this.smoothVerticalSpeed.getValue()
               );
         } else {
            this.reset();
            return vec;
         }
      }
   }

   private void reset() {
      this.state.reset();
      this.lock = this.lock2 = this.lock3 = null;
      this.vec3d = null;
      this.x = 0L;
   }

   @Override
   public void onEnable() {
      this.reset();
      ClientLog.debug("SmoothCamera", "Position smoothing enabled; mode={}, first POV={}", this.mode.getValue(), this.enableFirstPov.getValue());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   public static final class State {
      public static final double DOUBLE_VALUE = 1.0;
      private Vec3d vec3d;
      private double doubleValue;

      public void reset() {
         this.vec3d = null;
         this.doubleValue = 0.0;
      }

      public Vec3d smooth(Vec3d vec2, double d3, boolean flag, double d4, double d5, double d6, double d7) {
         if (!Double.isFinite(vec2.x) || !Double.isFinite(vec2.y) || !Double.isFinite(vec2.z)) {
            this.reset();
            return vec2;
         } else if (this.vec3d == null) {
            this.vec3d = vec2;
            return vec2;
         } else {
            double d8 = Math.clamp(d3, 0.0, 0.05);
            if (d8 <= 0.0) {
               return this.vec3d;
            } else if (!flag) {
               double d21 = Math.pow(d4, d8 * 60.0);
               double d22 = Math.pow(d5, d8 * 60.0);
               this.vec3d = new Vec3d(
                  vec2.x + (this.vec3d.x - vec2.x) * d21, vec2.y + (this.vec3d.y - vec2.y) * d22, vec2.z + (this.vec3d.z - vec2.z) * d21
               );
               return this.vec3d;
            } else {
               double d9 = vec2.x - this.vec3d.x;
               double d10 = vec2.z - this.vec3d.z;
               double d11 = Math.hypot(d9, d10);
               double d12 = Math.max(d6 * d8, d11 - 1.0);
               double d13 = !(d11 <= d12) && !(d11 < 1.0E-5) ? d12 / d11 : 1.0;
               double d14 = this.vec3d.y;
               if (Math.abs(vec2.y - d14) > 6.0) {
                  double d15 = d7 * d8 * 4.0;
                  d14 += Math.clamp(vec2.y - d14, -d15, d15);
                  this.doubleValue = 0.0;
               } else {
                  double d23 = 2.0 / Math.max(0.06, 0.42 / Math.max(0.1, d7));
                  double d16 = d23 * d8;
                  double d17 = 1.0 / (1.0 + d16 + 0.48 * d16 * d16 + 0.235 * d16 * d16 * d16);
                  double d18 = d14 - vec2.y;
                  double d19 = (this.doubleValue + d23 * d18) * d8;
                  this.doubleValue = (this.doubleValue - d23 * d19) * d17;
                  double d20 = vec2.y + (d18 + d19) * d17;
                  if (vec2.y - d14 > 0.0 == d20 > vec2.y) {
                     d20 = vec2.y;
                     this.doubleValue = 0.0;
                  }

                  d14 = d20;
               }

               this.vec3d = new Vec3d(this.vec3d.x + d9 * d13, d14, this.vec3d.z + d10 * d13);
               return this.vec3d;
            }
         }
      }
   }
}
