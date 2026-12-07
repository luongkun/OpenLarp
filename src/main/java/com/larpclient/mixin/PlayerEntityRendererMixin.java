package com.larpclient.mixin;

import com.larpclient.AvatarPoseHooks;
import com.larpclient.ClientLog;
import com.larpclient.KorbloxLegs;
import com.larpclient.PlayerCosmeticsFeature;
import com.larpclient.RobloxAvatarAccess;
import com.larpclient.SkinMarkerAccess;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityRenderer.class})
public abstract class PlayerEntityRendererMixin {
   @Inject(
      method = {"<init>(Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;Z)V"},
      at = {@At("TAIL")}
   )
   private void onInit(Context context, boolean flag, CallbackInfo callbackInfo) {
      PlayerEntityRenderer playerEntityRenderer = (PlayerEntityRenderer)((PlayerEntityRenderer) (Object) this);
      ((SkinMarkerAccess)playerEntityRenderer.getModel()).larp$markSkin();
      ((LivingEntityRendererInvoker)this).larp$addLayer(new PlayerCosmeticsFeature(playerEntityRenderer));
   }

   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderState(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo callbackInfo2) {
      try {
         AvatarPoseHooks.applyAvatar(playerLikeEntity, playerEntityRenderState);
      } catch (RuntimeException e) {
         AvatarPoseHooks.resetAvatar(playerEntityRenderState);
         ClientLog.errorOnce("Roblox", "Headless/Korblox extraction failed; native head and legs kept", e);
      }
   }

   @Mixin({PlayerEntityRenderState.class})
   public abstract static class q2a459f250e4cab16 implements RobloxAvatarAccess {
      @Unique
      private int intValue;
      @Unique
      private KorbloxLegs korbloxLegs;

      @Override
      public int larp$headless() {
         return this.intValue;
      }

      @Override
      public KorbloxLegs larp$korblox() {
         return this.korbloxLegs;
      }

      @Override
      public void larp$roblox(int i, KorbloxLegs korbloxLegs2) {
         this.intValue = i;
         this.korbloxLegs = korbloxLegs2;
      }
   }
}
