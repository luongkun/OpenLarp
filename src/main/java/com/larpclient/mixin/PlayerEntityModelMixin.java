package com.larpclient.mixin;

import com.larpclient.AvatarPoseHooks;
import com.larpclient.RobloxAvatarAccess;
import com.larpclient.SkinMarkerAccess;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityModel.class})
public abstract class PlayerEntityModelMixin implements SkinMarkerAccess {
   private static final String TEXT = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V";
   @Unique
   private boolean flag;
   @Unique
   private boolean flag2;

   @Override
   public void larp$markSkin() {
      this.flag = true;
   }

   @Inject(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V"},
      at = {@At("HEAD")}
   )
   private void onSetAngles(PlayerEntityRenderState playerEntityRenderState, CallbackInfo callbackInfo) {
      if (this.flag2) {
         ((PlayerEntityModel)((PlayerEntityModel) (Object) this)).head.visible = true;
         this.flag2 = false;
      }
   }

   @Inject(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V"},
      at = {@At("TAIL")}
   )
   private void onSetAngles2(PlayerEntityRenderState playerEntityRenderState2, CallbackInfo callbackInfo2) {
      RobloxAvatarAccess robloxAvatarAccess = (RobloxAvatarAccess)playerEntityRenderState2;
      if (AvatarPoseHooks.applyLegVisibility((PlayerEntityModel)((PlayerEntityModel) (Object) this), this.flag, robloxAvatarAccess.larp$headless(), robloxAvatarAccess.larp$korblox())) {
         this.flag2 = true;
      }
   }
}
