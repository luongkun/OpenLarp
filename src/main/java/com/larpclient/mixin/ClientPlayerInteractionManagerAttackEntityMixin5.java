package com.larpclient.mixin;

import com.larpclient.InteractionCoordinator;
import com.larpclient.ViewController;
import com.larpclient.module.Aura;
import com.larpclient.module.AutoTool;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerInteractionManager.class})
public class ClientPlayerInteractionManagerAttackEntityMixin5 {
   @Shadow
   private void syncSelectedSlot() {
      throw new AssertionError();
   }

   @Inject(
      method = {"attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onAttackEntity(PlayerEntity player2, Entity entity2, CallbackInfo callbackInfo) {
      if (!InteractionCoordinator.manualAttack(entity2)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;", "interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;", "interactEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;", "interactEntityAtLocation(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/hit/EntityHitResult;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onInteractBlock(CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (Aura.isActiveStatic() || !InteractionCoordinator.isManualTurn()) {
         callbackInfoReturnable.setReturnValue(ActionResult.PASS);
      }
   }

   @Inject(
      method = {"attackWithPiercingWeapon(Lnet/minecraft/component/type/PiercingWeaponComponent;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onAttackWithPiercingWeapon(CallbackInfo callbackInfo2) {
      if (!InteractionCoordinator.isManualTurn()) {
         callbackInfo2.cancel();
      }
   }

   @Inject(
      method = {"attackBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z", "updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onAttackBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> callbackInfoReturnable2) {
      if (ViewController.isFreecam()) {
         callbackInfoReturnable2.setReturnValue(false);
      } else if (AutoTool.isSwitching(pos)) {
         this.syncSelectedSlot();
      }
   }
}
