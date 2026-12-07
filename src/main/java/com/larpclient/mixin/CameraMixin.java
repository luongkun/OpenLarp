package com.larpclient.mixin;

import com.larpclient.ViewController;
import com.larpclient.module.Freelook;
import com.larpclient.module.GUIAnimation;
import com.larpclient.module.Module3DUI;
import com.larpclient.module.Removals;
import com.larpclient.module.SmoothCamera;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Camera.class})
public abstract class CameraMixin {
   @Unique
   private float floatValue = 4.0F;
   @Shadow
   private float cameraY;
   @Shadow
   private float lastCameraY;

   @Shadow
   protected abstract void setRotation(float var1, float var2);

   @Shadow
   protected abstract void moveBy(float var1, float var2, float var3);

   @Invoker("clipToSpace")
   protected abstract float invokeGetMaxZoom(float var1);

   @Shadow
   protected abstract void setPos(double var1, double var3, double var5);

   @Inject(
      method = {"update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V",
         shift = Shift.AFTER
      ), @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/Camera;setPos(Lnet/minecraft/util/math/Vec3d;)V",
         shift = Shift.AFTER
      )}
   )
   private void onUpdate3(CallbackInfo callbackInfo) {
      if (!ViewController.isIndependentView()) {
         SmoothCamera smoothCamera = SmoothCamera.getSmoothCamera();
         if (smoothCamera != null) {
            Camera camera = (Camera)((Camera) (Object) this);
            Vec3d vec = smoothCamera.smoothPosition(camera, camera.getCameraPos());
            this.setPos(vec.x, vec.y, vec.z);
         }
      }
   }

   @ModifyArg(
      method = {"update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/Camera;clipToSpace(F)F"
      )},
      index = 0
   )
   private float modifyArgUpdate(float f) {
      this.floatValue = f;
      GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
      return gUIAnimation != null && gUIAnimation.isSmoothCameraActive() ? f * gUIAnimation.cameraTransition(true) : f;
   }

   @Inject(
      method = {"update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V"},
      at = {@At("TAIL")}
   )
   private void onUpdate2(CallbackInfo callbackInfo2) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      GUIAnimation gUIAnimation2 = GUIAnimation.getGUIAnimation();
      if (gUIAnimation2 != null && gUIAnimation2.isSmoothCameraActive() && client2.options.getPerspective().isFirstPerson() && client2.player != null && !client2.player.isSleeping()) {
         float f2 = gUIAnimation2.cameraTransition(false);
         if (f2 > 0.001F) {
            this.moveBy(-this.invokeGetMaxZoom(this.floatValue * f2), 0.0F, 0.0F);
         }
      }
   }

   @Inject(
      method = {"update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V"},
      at = {@At("TAIL")}
   )
   private void onUpdate4(World world2, Entity entity2, boolean flag, boolean flag2, float f3, CallbackInfo callbackInfo3) {
      Entity entity3 = ((Camera)((Camera) (Object) this)).getFocusedEntity();
      if (ViewController.isFreecam()) {
         Vec3d vec3 = ViewController.cameraPos(((Camera)((Camera) (Object) this)).getLastTickProgress());
         this.setRotation(ViewController.getYawOffset(), ViewController.getY());
         this.setPos(vec3.x, vec3.y, vec3.z);
      } else if (ViewController.isIndependentView() && entity3 != null) {
         MinecraftClient client3 = MinecraftClient.getInstance();
         float f9 = ViewController.getYawOffset();
         float f10 = ViewController.getY();
         this.setRotation(f9, f10);
         Vec3d vec4 = entity3.getLerpedPos(f3).add(0.0, entity3.getStandingEyeHeight(), 0.0);
         SmoothCamera smoothCamera2 = SmoothCamera.getSmoothCamera();
         if (smoothCamera2 != null) {
            vec4 = smoothCamera2.smoothPosition((Camera)((Camera) (Object) this), vec4);
         }

         this.setPos(vec4.x, vec4.y, vec4.z);
         if (!client3.options.getPerspective().isFirstPerson()) {
            float f11 = 4.0F;
            float f8 = 1.0F;
            if (entity3 instanceof LivingEntity living) {
               f11 = (float)living.getAttributeValue(EntityAttributes.CAMERA_DISTANCE);
               f8 = living.getScale();
            }

            this.moveBy(-this.invokeGetMaxZoom(f11 * f8), 0.0F, 0.0F);
         }
      } else if (Freelook.isActive() && entity3 != null) {
         float f4 = Freelook.getYaw();
         float f5 = Freelook.getPitch();
         float f6 = Freelook.distance();
         float f7 = ((Camera)((Camera) (Object) this)).getLastTickProgress();
         Vec3d vec2 = entity3.getLerpedPos(f7);
         double d = vec2.y + entity3.getStandingEyeHeight();
         this.setRotation(f4, f5);
         this.setPos(vec2.x, d, vec2.z);
         this.moveBy(-f6, 0.0F, 0.0F);
      }
   }

   @Inject(
      method = {"update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V"},
      at = {@At("HEAD")}
   )
   private void onUpdate5(CallbackInfo callbackInfo4) {
      Module3DUI.tickStatic();
   }

   @Inject(
      method = {"update(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;ZZF)V"},
      at = {@At("TAIL")}
   )
   private void onUpdate(CallbackInfo callbackInfo5) {
      Module3DUI module3DUI = Module3DUI.getModule3DUI();
      if (module3DUI != null) {
         Camera camera2 = (Camera)((Camera) (Object) this);
         float f12 = camera2.getLastTickProgress();
         Module3DUI.Snapshot2 snapshot2 = module3DUI.snapshot(
            camera2.getCameraPos(), camera2.getYaw(), camera2.getPitch(), camera2.getFocusedEntity(), f12, MathHelper.lerp(f12, this.lastCameraY, this.cameraY)
         );
         if (snapshot2 != null) {
            this.setRotation(snapshot2.yaw(), snapshot2.pitch());
            this.setPos(snapshot2.x(), snapshot2.y(), snapshot2.z());
         }
      }
   }

   @Inject(
      method = {"clipToSpace(F)F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onClipToSpace(float f13, CallbackInfoReturnable<Float> callbackInfoReturnable) {
      if (Removals.isHidden("clip")) {
         callbackInfoReturnable.setReturnValue(f13);
      }
   }
}
