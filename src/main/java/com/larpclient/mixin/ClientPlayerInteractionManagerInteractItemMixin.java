package com.larpclient.mixin;

import com.larpclient.CombatState;
import com.larpclient.module.AutoDrain;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class ClientPlayerInteractionManagerInteractItemMixin {
   @Inject(
      method = {"interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")}
   )
   private void onInteractItem(PlayerEntity player2, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      AutoDrain.onUseBucket(player2, hand);
   }

   @Inject(
      method = {"interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("RETURN")}
   )
   private void onInteractItem2(PlayerEntity player3, Hand hand2, CallbackInfoReturnable<ActionResult> callbackInfoReturnable2) {
      CombatState.setTarget(player3);
   }

   @Inject(
      method = {"interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("RETURN")}
   )
   private void onInteractBlock(ClientPlayerEntity player4, Hand hand3, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable3) {
      CombatState.setTarget(player4);
   }

   @Inject(
      method = {"interactEntityAtLocation(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/hit/EntityHitResult;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("RETURN")}
   )
   private void onInteractEntityAtLocation(PlayerEntity player5, Entity entity2, EntityHitResult entityHitResult, Hand hand4, CallbackInfoReturnable<ActionResult> callbackInfoReturnable4) {
      CombatState.setTarget(player5);
   }

   @Inject(
      method = {"interactEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("RETURN")}
   )
   private void onInteractEntity(PlayerEntity player6, Entity entity3, Hand hand5, CallbackInfoReturnable<ActionResult> callbackInfoReturnable5) {
      CombatState.setTarget(player6);
   }

   @Inject(
      method = {"stopUsingItem(Lnet/minecraft/entity/player/PlayerEntity;)V"},
      at = {@At("RETURN")}
   )
   private void onStopUsingItem(PlayerEntity player7, CallbackInfo callbackInfo) {
      CombatState.setTarget(player7);
   }
}
