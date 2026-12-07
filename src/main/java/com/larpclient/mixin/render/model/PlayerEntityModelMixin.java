package com.larpclient.mixin.render.model;

import com.larpclient.PlayerJointTransforms;
import com.larpclient.WalkRigAccess;
import com.larpclient.WalkStyle;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityModel.class})
public abstract class PlayerEntityModelMixin implements WalkRigAccess {
   @Unique
   private PlayerJointTransforms playerJointTransforms;

   @Unique
   @Override
   public void larpRestoreWalkRig() {
      if (this.playerJointTransforms != null) {
         this.playerJointTransforms.reset();
      }
   }

   @Unique
   @Override
   public void larpApplyJoints(float[] fs, PlayerEntityRenderState playerEntityRenderState) {
      if (this.playerJointTransforms == null) {
         this.playerJointTransforms = new PlayerJointTransforms((PlayerEntityModel)((PlayerEntityModel) (Object) this));
      }

      this.playerJointTransforms.apply(fs, playerEntityRenderState);
   }

   @Inject(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V"},
      at = {@At("HEAD")}
   )
   private void onSetAngles2(PlayerEntityRenderState playerEntityRenderState2, CallbackInfo callbackInfo) {
      if (this.playerJointTransforms != null) {
         this.playerJointTransforms.reset();
      }
   }

   @Inject(
      method = {"setArmAngle(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/util/Arm;Lnet/minecraft/client/util/math/MatrixStack;)V"},
      at = {@At("RETURN")}
   )
   private void onSetArmAngle(PlayerEntityRenderState playerEntityRenderState3, Arm arm, MatrixStack matrices, CallbackInfo callbackInfo2) {
      if (this.playerJointTransforms != null) {
         this.playerJointTransforms.applyArm(arm, matrices);
      }
   }

   @Inject(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V"},
      at = {@At("TAIL")}
   )
   private void onSetAngles(PlayerEntityRenderState playerEntityRenderState4, CallbackInfo callbackInfo3) {
      WalkStyle walkStyle = WalkStyle.getWalkStyle();
      if (walkStyle != null) {
         PlayerEntityModel playerEntityModel = (PlayerEntityModel)((PlayerEntityModel) (Object) this);
         float[] fs2 = walkStyle.pose(playerEntityModel, playerEntityRenderState4);
         if (fs2 != null) {
            if (this.playerJointTransforms == null) {
               this.playerJointTransforms = new PlayerJointTransforms(playerEntityModel);
            }

            this.playerJointTransforms.apply(fs2, playerEntityRenderState4);
         }
      }
   }
}
