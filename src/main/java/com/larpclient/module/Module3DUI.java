package com.larpclient.module;

import com.larpclient.AnimatedValue;
import com.larpclient.ClientLog;
import com.larpclient.GuiWarp;
import com.larpclient.ViewController;
import com.larpclient.mixin.HandledScreenHooksAccessor;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class Module3DUI extends Module {
   private static Module3DUI module3DUI;
   private final ModeSetting screens = this.addSetting(new ModeSetting("Screens", "Which menus open in 3D", "Inventory", "Inventory", "All Containers"));
   private final ModeSetting side = this.addSetting(
      new ModeSetting("Side", "Screen side for the menu; the camera moves over the opposite shoulder", "Right", "Right", "Left")
   );
   private final NumberSetting menuAngle = this.addSetting(
      new NumberSetting("Menu Angle", "Degrees the menu turns toward the center of the view", 14.0, 0.0, 45.0, 1.0)
   );
   private final NumberSetting menuScreenHeight = this.addSetting(
      new NumberSetting("Menu Screen Height", "On-screen menu height, tabs included, as a percent of the screen", 76.0, 30.0, 90.0, 1.0)
   );
   private final NumberSetting cameraDistance = this.addSetting(
      new NumberSetting("Camera Distance", "Camera distance behind the player in blocks", 1.1, 0.6, 4.0, 0.1)
   );
   private final NumberSetting cameraOffset = this.addSetting(new NumberSetting("Camera Offset", "Sideways camera offset in blocks", 0.5, 0.0, 1.5, 0.05));
   private final NumberSetting cameraHeight = this.addSetting(
      new NumberSetting("Camera Height", "Camera height relative to the torso in blocks", 0.1, -0.6, 0.6, 0.05)
   );
   private final NumberSetting cameraPitch = this.addSetting(
      new NumberSetting("Camera Pitch", "Camera pitch in degrees; positive looks down", 3.0, -15.0, 40.0, 1.0)
   );
   private final NumberSetting transition = this.addSetting(
      new NumberSetting("Transition", "Camera and menu transition in milliseconds", 320.0, 0.0, 800.0, 10.0)
   );
   private final BooleanSetting dimBackground = this.addSetting(
      new BooleanSetting("Dim Background", "Keep the vanilla darkened backdrop behind the menu", false)
   );
   private final BooleanSetting showHud = this.addSetting(new BooleanSetting("Show HUD", "Keep the hotbar and HUD visible while a 3D menu is open", true));
   private final ModeSetting playerFacing = this.addSetting(
      new ModeSetting(
         "Player Facing",
         "Where your player turns while a 3D menu is open: its own way, around to look at you, or by Player Turn. Only you see it",
         "Forward",
         "Forward",
         "Camera",
         "Custom"
      )
   );
   private final NumberSetting playerTurn = this.addSetting(
      new NumberSetting("Player Turn", "Degrees your player turns from its own facing; 180 faces the camera", 180.0, -180.0, 180.0, 5.0)
   );
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private Perspective perspective;
   private boolean flag;
   private static final double x = 3.5;

   public Module3DUI() {
      super("3D UI", "Third person shoulder view with your inventory in 3D beside you", Category.RENDER, -1);
      module3DUI = this;
      this.playerTurn.visibleWhen(() -> this.playerFacing.is("Custom"));
   }

   public static Module3DUI getModule3DUI() {
      return module3DUI;
   }

   private boolean isAvailable() {
      MinecraftClient client2 = getMc();
      ClientPlayerEntity player2 = client2.player;
      return this.isRuntimeActive()
         && player2 != null
         && client2.world != null
         && player2.isAlive()
         && !player2.isSleeping()
         && !player2.isSpectator()
         && !ViewController.isFreecam()
         && !Freelook.isActive();
   }

   public boolean appliesTo(Screen screen2) {
      if (!this.isEnabled()) {
         return false;
      } else {
         return screen2 instanceof HandledScreen && this.isAvailable()
            ? this.screens.is("All Containers") || screen2 instanceof InventoryScreen || screen2 instanceof CreativeInventoryScreen
            : false;
      }
   }

   private double progress() {
      boolean flag2 = this.appliesTo(getMc().currentScreen);
      double d = this.animatedValue.valueWithEasing(flag2 ? 1.0 : 0.0, this.transition.getValue().intValue(), AnimatedValue.Easing.CUBIC_OUT);
      return Math.clamp(d, 0.0, 1.0);
   }

   public static void tickStatic() {
      Module3DUI module3DUI2 = module3DUI;
      if (module3DUI2 != null) {
         module3DUI2.tick();
      }
   }

   private void tick() {
      if (!this.isAvailable()) {
         this.release("view unavailable");
         this.animatedValue.snapTo(0.0);
      } else {
         double d2 = this.progress();
         if (d2 <= 0.001 && !this.appliesTo(getMc().currentScreen)) {
            this.release("closed");
         } else {
            GameOptions gameOptions = getMc().options;
            if (this.perspective == null) {
               this.perspective = gameOptions.getPerspective();
               ClientLog.debug("Camera", "3D UI view engaged from {}", this.perspective);
            } else if (gameOptions.getPerspective() != Perspective.THIRD_PERSON_BACK) {
               ClientLog.debug("Camera", "3D UI view yielded to perspective {}", gameOptions.getPerspective());
               this.perspective = null;
               this.animatedValue.snapTo(0.0);
               return;
            }

            if (gameOptions.getPerspective() != Perspective.THIRD_PERSON_BACK) {
               gameOptions.setPerspective(Perspective.THIRD_PERSON_BACK);
            }
         }
      }
   }

   private void release(String text) {
      if (this.perspective != null) {
         GameOptions gameOptions2 = getMc().options;
         if (gameOptions2.getPerspective() == Perspective.THIRD_PERSON_BACK) {
            gameOptions2.setPerspective(this.perspective);
         }

         ClientLog.debug("Camera", "3D UI view released ({}), perspective {}", text, gameOptions2.getPerspective());
         this.perspective = null;
      }
   }

   public Module3DUI.Snapshot2 snapshot(Vec3d vec, float f, float f2, Entity entity2, float f3, float f4) {
      if (this.isEnabled()) {
         if (this.perspective != null && entity2 != null) {
            double d3 = this.progress();
            if (d3 <= 0.001) {
               return null;
            } else {
               Vec3d vec2 = entity2.getLerpedPos(f3);
               Vec3d vec3 = this.perspective.isFirstPerson() ? vec2.add(0.0, f4, 0.0) : vec;
               float f5 = entity2 instanceof LivingEntity living ? living.getScale() : 1.0F;
               float f7 = entity2.getYaw(f3);
               float f6 = this.cameraPitch.getValue().floatValue();
               double d4 = Math.toRadians(f7);
               double d5 = Math.toRadians(f6);
               Vec3d vec4 = new Vec3d(-Math.sin(d4) * Math.cos(d5), -Math.sin(d5), Math.cos(d4) * Math.cos(d5));
               Vec3d vec5 = new Vec3d(-Math.cos(d4), 0.0, -Math.sin(d4));
               Vec3d vec6 = vec2.add(0.0, entity2.getHeight() * 0.6 + this.cameraHeight.getValue() * f5, 0.0);
               double d6 = (this.side.is("Right") ? 1 : -1) * this.cameraOffset.getValue() * f5;
               Vec3d vec7 = vec6.subtract(vec4.multiply(this.cameraDistance.getValue() * f5)).add(vec5.multiply(d6));
               BlockHitResult blockHitResult = entity2.getEntityWorld().raycast(new RaycastContext(vec6, vec7, ShapeType.VISUAL, FluidHandling.NONE, entity2));
               if (blockHitResult.getType() != Type.MISS) {
                  Vec3d vec8 = blockHitResult.getPos().subtract(vec6);
                  double d7 = vec8.length();
                  vec7 = d7 < 1.0E-4 ? vec6 : vec6.add(vec8.multiply(Math.max(0.0, d7 - 0.2) / d7));
               }

               float f8 = (float)d3;
               Vec3d vec9 = vec3.lerp(vec7, f8);
               return new Module3DUI.Snapshot2(
                  vec9.x, vec9.y, vec9.z, f + MathHelper.wrapDegrees(f7 - f) * f8, MathHelper.lerp(f8, f2, f6)
               );
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private Module3DUI.Snapshot poseFor(Entity entity3, float f9) {
      if (this.perspective != null && !this.playerFacing.is("Forward") && entity3 != null && entity3 == getMc().player) {
         float f10 = (float)this.progress();
         if (f10 <= 0.001) {
            return null;
         } else if (this.playerFacing.is("Custom")) {
            return new Module3DUI.Snapshot(entity3.getYaw(f9) + this.playerTurn.getValue().floatValue(), Float.NaN, f10);
         } else {
            Vec3d vec10 = getMc().gameRenderer.getCamera().getCameraPos();
            Vec3d vec11 = entity3.getCameraPosVec(f9);
            double d8 = vec10.x - vec11.x;
            double d9 = vec10.y - vec11.y;
            double d10 = vec10.z - vec11.z;
            return new Module3DUI.Snapshot(
               (float)Math.toDegrees(Math.atan2(-d8, d10)), (float)(-Math.toDegrees(Math.atan2(d9, Math.hypot(d8, d10)))), f10
            );
         }
      } else {
         return null;
      }
   }

   public static void applyPose(Entity entity4, LivingEntityRenderState livingEntityRenderState, float f11) {
      if (module3DUI != null && module3DUI.isEnabled()) {
         Module3DUI module3DUI3 = module3DUI;
         Module3DUI.Snapshot snapshot2 = module3DUI3 == null ? null : module3DUI3.poseFor(entity4, f11);
         if (snapshot2 != null) {
            float f12 = livingEntityRenderState.bodyYaw;
            float f13 = f12 + livingEntityRenderState.relativeHeadYaw;
            float f14 = snapshot2.weight();
            float f15 = f12 + MathHelper.wrapDegrees(snapshot2.yaw() - f12) * f14;
            float f16 = f13 + MathHelper.wrapDegrees(snapshot2.yaw() - f13) * f14;
            livingEntityRenderState.bodyYaw = f15;
            livingEntityRenderState.relativeHeadYaw = MathHelper.wrapDegrees(f16 - f15);
            if (!Float.isNaN(snapshot2.pitch())) {
               livingEntityRenderState.pitch = MathHelper.lerp(f14, livingEntityRenderState.pitch, snapshot2.pitch());
            }
         }
      }
   }

   public static float bodyYaw(Entity entity5, float f17, float f18) {
      if (module3DUI != null && module3DUI.isEnabled()) {
         Module3DUI module3DUI4 = module3DUI;
         Module3DUI.Snapshot snapshot3 = module3DUI4 == null ? null : module3DUI4.poseFor(entity5, f18);
         return snapshot3 == null ? f17 : f17 + MathHelper.wrapDegrees(snapshot3.yaw() - f17) * snapshot3.weight();
      } else {
         return f17;
      }
   }

   public static GuiWarp.TiltWarp applyWarp(Screen screen3) {
      Module3DUI module3DUI5 = module3DUI;
      GuiWarp.TiltWarp tiltWarp = module3DUI5 == null ? null : module3DUI5.warpFor(screen3);
      GuiWarp.beginWarp(screen3, tiltWarp);
      return tiltWarp;
   }

   private GuiWarp.TiltWarp warpFor(Screen screen4) {
      if (this.perspective != null && this.appliesTo(screen4)) {
         double d11 = this.progress();
         if (d11 <= 0.001) {
            return null;
         } else {
            double[] ds = GuiWarp.bounds(screen4);
            if (ds == null) {
               HandledScreenHooksAccessor handledScreenHooksAccessor = (HandledScreenHooksAccessor)screen4;
               ds = new double[]{
                  handledScreenHooksAccessor.larpLeftPos(), handledScreenHooksAccessor.larpTopPos(), handledScreenHooksAccessor.larpLeftPos() + handledScreenHooksAccessor.larpImageWidth(), handledScreenHooksAccessor.larpTopPos() + handledScreenHooksAccessor.larpImageHeight()
               };
            }

            double d27 = ds[0];
            double d12 = ds[1];
            double d13 = ds[2];
            double d14 = ds[3];
            double d15 = (d27 + d13) / 2.0;
            double d16 = (d12 + d14) / 2.0;
            int i = this.side.is("Right") ? 1 : -1;
            double d17 = -i * Math.toRadians(this.menuAngle.getValue());
            double d18 = 3.5 * Math.max(1.0, (d13 - d27) / 2.0);
            double[] ds2 = GuiWarp.TiltWarp.ofAsXt_Type_n(d15, d16, 0.0, 0.0, 1.0, d17, d18).bounds(d27, d12, d13, d14);
            double d19 = 8.0;
            double d20 = screen4.width;
            double d21 = screen4.height;
            double d22 = Math.min(
               Math.min(this.menuScreenHeight.getValue() / 100.0 * d21, d21 - 2.0 * d19) / (ds2[3] - ds2[1]),
               (d20 * 0.5 - d19) / (ds2[2] - ds2[0])
            );
            double d23 = i > 0 ? d20 * 0.71 : d20 * 0.29;
            double d24 = d23 - d22 * (ds2[0] + ds2[2]) / 2.0;
            d24 = i > 0 ? Math.min(d24, d20 - d19 - d22 * ds2[2]) : Math.max(d24, d19 - d22 * ds2[0]);
            double d25 = d21 / 2.0 - d22 * (ds2[1] + ds2[3]) / 2.0;
            if (d11 >= 0.999 && !this.flag) {
               this.flag = true;
               ClientLog.debug(
                  "GUI",
                  "3D UI menu settled: {} content {}..{} x {}..{} (measured={}), scale {}, target {} {} in {}x{}",
                  screen4.getClass().getSimpleName(),
                  Math.round(d27),
                  Math.round(d13),
                  Math.round(d12),
                  Math.round(d14),
                  GuiWarp.bounds(screen4) != null,
                  String.format(Locale.ROOT, "%.2f", d22),
                  Math.round(d24),
                  Math.round(d25),
                  screen4.width,
                  screen4.height
               );
            } else if (d11 < 0.5) {
               this.flag = false;
            }

            double d26 = MathHelper.lerp(d11, 1.0, d22);
            return GuiWarp.TiltWarp.ofAsXt_Type_n(
               d15, d16, MathHelper.lerp(d11, d15, d24), MathHelper.lerp(d11, d16, d25), d26, d17 * d11, d18 * d26
            );
         }
      } else {
         return null;
      }
   }

   public static void drawBackdrop(DrawContext context, int i2, int i3) {
      Module3DUI module3DUI6 = module3DUI;
      if (module3DUI6 != null) {
         float f19 = module3DUI6.dimBackground.getValue() ? 1.0F : (float)(1.0 - module3DUI6.progress());
         if (!(f19 <= 0.01F)) {
            context.fillGradient(0, 0, i2, i3, fade(-1072689136, f19), fade(-804253680, f19));
         }
      }
   }

   private static int fade(int i4, float f20) {
      return Math.round((i4 >>> 24) * f20) << 24 | i4 & 16777215;
   }

   public static boolean isActiveScreen() {
      if (module3DUI != null && module3DUI.isEnabled()) {
         Module3DUI module3DUI7 = module3DUI;
         return module3DUI7 != null && !module3DUI7.showHud.getValue() && module3DUI7.perspective != null && module3DUI7.appliesTo(getMc().currentScreen);
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      ClientLog.debug(
         "Camera",
         "3D UI active: screens={}, side={}, player facing={}{}",
         this.screens.getValue(),
         this.side.getValue(),
         this.playerFacing.getValue(),
         this.playerFacing.is("Custom") ? " " + this.playerTurn.getValue().intValue() + " degrees" : ""
      );
   }

   @Override
   public void onDisable() {
      this.release("module inactive");
      this.animatedValue.snapTo(0.0);
      GuiWarp.beginWarp(null, null);
   }

   private record Snapshot(float yaw, float pitch, float weight) {
   }

   public record Snapshot2(double x, double y, double z, float yaw, float pitch) {
   }
}
