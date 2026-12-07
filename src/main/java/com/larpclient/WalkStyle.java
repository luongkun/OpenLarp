package com.larpclient;

import com.larpclient.module.Category;
import com.larpclient.module.Emotes;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.NumberSetting;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;

public final class WalkStyle extends Module {
   private static WalkStyle walkStyle;
   private final ModeSetting style = this.addSetting(
      new ModeSetting(
         "Style",
         "Local walking choreography",
         "Natural",
         "Natural",
         "Swagger",
         "Robot",
         "Sneaky",
         "Hands in pockets",
         "Ninja run",
         "Zombie",
         "Bouncy",
         "Runway"
      )
   );
   private final NumberSetting strength = this.addSetting(new NumberSetting("Strength", "Animation strength in percent", 100.0, 30.0, 150.0, 5.0));
   private int intValue = Integer.MIN_VALUE;
   private boolean flag;

   public WalkStyle() {
      super("Walk Style", "Walking animations with articulated knees and elbows", Category.RENDER, -1);
      walkStyle = this;
   }

   public static WalkStyle getWalkStyle() {
      return walkStyle;
   }

   @Override
   public void onTick() {
      this.intValue = this.isInGame() ? getMc().player.getId() : Integer.MIN_VALUE;
      this.flag = this.isInGame() && !getMc().options.getPerspective().isFirstPerson();
   }

   @Override
   public void onEnable() {
      this.onTick();
      ClientLog.debug("WalkStyle", "Local articulated walking activated");
   }

   @Override
   public void onDisable() {
      this.intValue = Integer.MIN_VALUE;
   }

   public float[] pose(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState) {
      return this.isRuntimeActive()
            && this.flag
            && playerEntityRenderState.id == this.intValue
            && !playerEntityRenderState.hasVehicle
            && !playerEntityRenderState.isGliding
            && !playerEntityRenderState.isSwimming
            && !Emotes.isPlaying(playerEntityRenderState)
         ? poseFor(this.style.getValue(), this.strength.getValue().floatValue(), playerEntityModel, playerEntityRenderState)
         : null;
   }

   public static float[] poseFor(String text, float f, PlayerEntityModel playerEntityModel2, PlayerEntityRenderState playerEntityRenderState2) {
      float f2 = Math.min(1.0F, playerEntityRenderState2.limbSwingAmplitude) * f / 100.0F;
      if (f2 < 0.02F) {
         return null;
      } else {
         float f3 = playerEntityRenderState2.limbSwingAnimationProgress * 0.6662F;
         float f4 = (float)Math.sin(f3);
         float f5 = (float)Math.cos(f3);
         float f6 = Math.max(0.0F, f4);
         float f7 = Math.max(0.0F, -f4);
         float f8 = 0.3F + Math.max(0.0F, -f5) * 0.4F;
         float f9 = 0.3F + Math.max(0.0F, f5) * 0.4F;
         float f10 = f6 * 1.1F;
         float f11 = f7 * 1.1F;
         switch (text) {
            case "Swagger":
               playerEntityModel2.body.yaw += f4 * 0.28F * f2;
               playerEntityModel2.rightArm.pitch = f5 * 1.25F * f2;
               playerEntityModel2.leftArm.pitch = -f5 * 1.25F * f2;
               playerEntityModel2.rightArm.roll += 0.18F * f2;
               playerEntityModel2.leftArm.roll -= 0.18F * f2;
               playerEntityModel2.head.roll += f4 * 0.08F * f2;
               f8 = 0.45F + Math.max(0.0F, -f5) * 0.4F;
               f9 = 0.45F + Math.max(0.0F, f5) * 0.4F;
               f10 = f6 * 0.9F;
               f11 = f7 * 0.9F;
               break;
            case "Robot":
               float f12 = Math.round(f5 * 2.0F) / 2.0F;
               playerEntityModel2.rightArm.pitch = f12 * 0.8F * f2;
               playerEntityModel2.leftArm.pitch = -f12 * 0.8F * f2;
               playerEntityModel2.rightArm.roll = playerEntityModel2.leftArm.roll = 0.0F;
               playerEntityModel2.rightLeg.pitch = -f12 * 0.7F * f2;
               playerEntityModel2.leftLeg.pitch = f12 * 0.7F * f2;
               playerEntityModel2.head.yaw = playerEntityModel2.head.pitch = 0.0F;
               f9 = 1.57F;
               f8 = 1.57F;
               f10 = Math.max(0.0F, f12) * 0.6F;
               f11 = Math.max(0.0F, -f12) * 0.6F;
               break;
            case "Sneaky":
               playerEntityModel2.rightArm.pitch = (-0.7F + f5 * 0.25F) * f2;
               playerEntityModel2.leftArm.pitch = (-0.7F - f5 * 0.25F) * f2;
               playerEntityModel2.rightArm.roll -= 0.1F * f2;
               playerEntityModel2.leftArm.roll += 0.1F * f2;
               playerEntityModel2.body.pitch += 0.2F * f2;
               playerEntityModel2.head.pitch += 0.15F * f2;
               playerEntityModel2.rightLeg.pitch = f5 * 0.7F * f2;
               playerEntityModel2.leftLeg.pitch = -f5 * 0.7F * f2;
               f9 = 1.5F;
               f8 = 1.5F;
               f10 = 0.7F + f6 * 0.5F;
               f11 = 0.7F + f7 * 0.5F;
               break;
            case "Hands in pockets":
               playerEntityModel2.rightArm.pitch = playerEntityModel2.leftArm.pitch = 0.2F * f2;
               playerEntityModel2.rightArm.roll = 0.05F;
               playerEntityModel2.leftArm.roll = -0.05F;
               playerEntityModel2.rightLeg.pitch *= 0.75F;
               playerEntityModel2.leftLeg.pitch *= 0.75F;
               playerEntityModel2.head.roll += f4 * 0.05F * f2;
               f9 = 0.9F;
               f8 = 0.9F;
               f10 = f6 * 0.6F;
               f11 = f7 * 0.6F;
               break;
            case "Ninja run":
               playerEntityModel2.rightArm.pitch = playerEntityModel2.leftArm.pitch = 1.25F * f2;
               playerEntityModel2.rightArm.roll = 0.2F * f2;
               playerEntityModel2.leftArm.roll = -0.2F * f2;
               playerEntityModel2.body.pitch += 0.35F * f2;
               playerEntityModel2.head.pitch -= 0.2F * f2;
               playerEntityModel2.rightLeg.pitch = f5 * 1.6F * f2;
               playerEntityModel2.leftLeg.pitch = -f5 * 1.6F * f2;
               f9 = 0.1F;
               f8 = 0.1F;
               f10 = f6 * 1.5F;
               f11 = f7 * 1.5F;
               break;
            case "Zombie":
               playerEntityModel2.rightArm.pitch = -1.45F + f4 * 0.06F;
               playerEntityModel2.leftArm.pitch = -1.45F - f4 * 0.06F;
               playerEntityModel2.rightLeg.pitch *= 0.45F;
               playerEntityModel2.leftLeg.pitch *= 0.45F;
               playerEntityModel2.head.roll += f4 * 0.12F * f2;
               playerEntityModel2.body.roll += f4 * 0.05F * f2;
               f9 = 0.15F;
               f8 = 0.15F;
               f10 = f6 * 0.3F;
               f11 = f7 * 0.3F;
               break;
            case "Bouncy":
               playerEntityModel2.rightArm.pitch = f5 * 1.3F * f2;
               playerEntityModel2.leftArm.pitch = -f5 * 1.3F * f2;
               playerEntityModel2.rightLeg.pitch = f5 * 1.5F * f2;
               playerEntityModel2.leftLeg.pitch = -f5 * 1.5F * f2;
               playerEntityModel2.head.pitch = playerEntityModel2.head.pitch + Math.abs(f4) * 0.12F * f2;
               f9 = 0.8F;
               f8 = 0.8F;
               f10 = f6 * 1.6F;
               f11 = f7 * 1.6F;
               break;
            case "Runway":
               playerEntityModel2.body.roll += f4 * 0.1F * f2;
               playerEntityModel2.body.yaw += f4 * 0.12F * f2;
               playerEntityModel2.rightArm.pitch = f5 * 0.45F * f2;
               playerEntityModel2.leftArm.pitch = -f5 * 0.45F * f2;
               playerEntityModel2.rightLeg.yaw = -0.18F * f2;
               playerEntityModel2.leftLeg.yaw = 0.18F * f2;
               playerEntityModel2.head.roll -= f4 * 0.04F * f2;
               f9 = 0.25F;
               f8 = 0.25F;
               f10 = f6 * 0.7F;
               f11 = f7 * 0.7F;
         }

         return new float[]{-f8 * f2, -f9 * f2, f10 * f2, f11 * f2};
      }
   }
}
