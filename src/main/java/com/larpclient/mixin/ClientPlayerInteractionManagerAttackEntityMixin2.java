package com.larpclient.mixin;

import com.larpclient.CombatState;
import com.larpclient.module.Mace;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class ClientPlayerInteractionManagerAttackEntityMixin2 {
   @Inject(
      method = {"attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;syncSelectedSlot()V"
      )},
      require = 1,
      allow = 1
   )
   private void onAttackEntity(PlayerEntity player2, Entity entity2, CallbackInfo callbackInfo) {
      Mace mace = Mace.getMace();
      if (player2 == MinecraftClient.getInstance().player
         && player2 instanceof ClientPlayerEntity player3
         && mace != null
         && mace.isRuntimeActive()
         && !CombatState.isInWorld(player3)) {
         mace.onAttack(player3, entity2);
      }
   }

   @Inject(
      method = {"attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("TAIL")},
      require = 1,
      allow = 1
   )
   private void onAttackEntity2(PlayerEntity player4, Entity entity3, CallbackInfo callbackInfo2) {
      Mace mace2 = Mace.getMace();
      if (player4 == MinecraftClient.getInstance().player && player4 instanceof ClientPlayerEntity player5 && mace2 != null && mace2.isRuntimeActive()) {
         mace2.onAxeHit(player5, entity3);
      }
   }
}
