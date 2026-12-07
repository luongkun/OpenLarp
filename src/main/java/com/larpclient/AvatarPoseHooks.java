package com.larpclient;

import com.larpclient.module.HeadlessKorblox;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.item.ItemStack;

public final class AvatarPoseHooks {
   private AvatarPoseHooks() {
   }

   public static void applyAvatar(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState) {
      RobloxAvatarAccess robloxAvatarAccess = (RobloxAvatarAccess)playerEntityRenderState;
      robloxAvatarAccess.larp$roblox(0, null);
      HeadlessKorblox headlessKorblox = HeadlessKorblox.getHeadlessKorblox();
      int i = headlessKorblox == null ? 0 : headlessKorblox.headlessFlags(playerLikeEntity);
      KorbloxLegs korbloxLegs = headlessKorblox == null ? null : headlessKorblox.korbloxFor(playerLikeEntity);
      if (korbloxLegs != null && !KorbloxLegRenderer.ensureTexture()) {
         korbloxLegs = null;
      }

      robloxAvatarAccess.larp$roblox(i, korbloxLegs);
      if (i == 2) {
         clearHeldItems(playerEntityRenderState);
      }
   }

   public static void clearHeldItems(BipedEntityRenderState bipedEntityRenderState) {
      bipedEntityRenderState.equippedHeadStack = ItemStack.EMPTY;
      bipedEntityRenderState.headItemRenderState.clear();
      bipedEntityRenderState.wearingSkullType = null;
      bipedEntityRenderState.wearingSkullProfile = null;
   }

   public static boolean applyLegVisibility(PlayerEntityModel playerEntityModel, boolean flag, int i2, KorbloxLegs korbloxLegs2) {
      int i3 = flag && i2 != 0 && playerEntityModel.head.visible ? 1 : 0;
      if (i3 != 0) {
         playerEntityModel.head.visible = false;
      }

      if (korbloxLegs2 != null) {
         if (korbloxLegs2.right()) {
            playerEntityModel.rightLeg.visible = false;
         }

         if (korbloxLegs2.left()) {
            playerEntityModel.leftLeg.visible = false;
         }
      }

      return i3 != 0;
   }

   public static void resetAvatar(PlayerEntityRenderState playerEntityRenderState2) {
      ((RobloxAvatarAccess)playerEntityRenderState2).larp$roblox(0, null);
   }
}
