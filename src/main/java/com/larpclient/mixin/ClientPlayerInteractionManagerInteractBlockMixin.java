package com.larpclient.mixin;

import com.larpclient.module.AntiTrap;
import com.larpclient.module.IgnoreEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerInteractionManager.class})
public class ClientPlayerInteractionManagerInteractBlockMixin {
   @Inject(
      method = {"interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onInteractBlock(ClientPlayerEntity player2, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      ClientWorld world2 = MinecraftClient.getInstance().world;
      if (world2 != null && AntiTrap.ignoresBlock(world2.getBlockState(blockHitResult.getBlockPos())) && !player2.isSneaking()) {
         callbackInfoReturnable.setReturnValue(ActionResult.FAIL);
      }
   }

   @Inject(
      method = {"interactEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onInteractEntity(PlayerEntity player3, Entity entity2, Hand hand2, CallbackInfoReturnable<ActionResult> callbackInfoReturnable2) {
      if (AntiTrap.ignoresEntity(entity2) || IgnoreEntity.isIgnored(entity2)) {
         callbackInfoReturnable2.setReturnValue(ActionResult.FAIL);
      }
   }

   @Inject(
      method = {"interactEntityAtLocation(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/hit/EntityHitResult;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onInteractEntityAtLocation(PlayerEntity player4, Entity entity3, EntityHitResult entityHitResult, Hand hand3, CallbackInfoReturnable<ActionResult> callbackInfoReturnable3) {
      if (AntiTrap.ignoresEntity(entity3) || IgnoreEntity.isIgnored(entity3)) {
         callbackInfoReturnable3.setReturnValue(ActionResult.FAIL);
      }
   }
}
