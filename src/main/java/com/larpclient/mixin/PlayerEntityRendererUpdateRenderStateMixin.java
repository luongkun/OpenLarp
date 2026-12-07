package com.larpclient.mixin;

import com.larpclient.module.PlayerModel;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityRenderer.class})
public class PlayerEntityRendererUpdateRenderStateMixin {
   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderState(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo callbackInfo) {
      PlayerModel playerModel = PlayerModel.getPlayerModel();
      if (playerModel != null && playerLikeEntity == MinecraftClient.getInstance().player) {
         playerModel.setRenderState(null);
         if (playerModel.isReady()) {
            playerEntityRenderState.invisible = true;
            playerEntityRenderState.invisibleToPlayer = true;
            playerEntityRenderState.equippedHeadStack = playerEntityRenderState.equippedLegsStack = playerEntityRenderState.equippedFeetStack = ItemStack.EMPTY;
            if (!playerEntityRenderState.equippedChestStack.contains(DataComponentTypes.GLIDER)) {
               playerEntityRenderState.equippedChestStack = ItemStack.EMPTY;
            }

            playerEntityRenderState.leftShoulderParrotVariant = playerEntityRenderState.rightShoulderParrotVariant = null;
            playerModel.setRenderState(playerEntityRenderState);
         }
      }
   }
}
