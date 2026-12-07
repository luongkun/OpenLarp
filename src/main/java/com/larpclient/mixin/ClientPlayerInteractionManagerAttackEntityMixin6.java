package com.larpclient.mixin;

import com.larpclient.module.ShieldBreaker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {ClientPlayerInteractionManager.class},
   priority = 900
)
public abstract class ClientPlayerInteractionManagerAttackEntityMixin6 {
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
      if (player2 == MinecraftClient.getInstance().player && player2 instanceof ClientPlayerEntity player3) {
         ShieldBreaker.onAttack(player3, entity2);
      }
   }
}
