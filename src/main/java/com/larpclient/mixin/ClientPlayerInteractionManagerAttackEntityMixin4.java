package com.larpclient.mixin;

import com.larpclient.SharedRenderEffects;
import com.larpclient.module.ClickPulse;
import com.larpclient.module.DamageMarkers;
import com.larpclient.module.HitSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerInteractionManager.class})
public class ClientPlayerInteractionManagerAttackEntityMixin4 {
   @Inject(
      method = {"attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("HEAD")}
   )
   private void onAttackEntity2(PlayerEntity player2, Entity entity2, CallbackInfo callbackInfo) {
      DamageMarkers damageMarkers = DamageMarkers.getDamageMarkers();
      if (damageMarkers != null && player2 == MinecraftClient.getInstance().player) {
         damageMarkers.onHit(entity2);
      }

      HitSounds hitSounds = HitSounds.getHitSounds();
      if (hitSounds != null && player2 == MinecraftClient.getInstance().player) {
         hitSounds.onHit(entity2);
      }

      ClickPulse clickPulse = ClickPulse.getClickPulse();
      if (clickPulse != null && player2 == MinecraftClient.getInstance().player) {
         clickPulse.onHit(entity2);
      }
   }

   @Inject(
      method = {"attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("TAIL")}
   )
   private void onAttackEntity(PlayerEntity player3, Entity entity3, CallbackInfo callbackInfo2) {
      if (entity3 instanceof LivingEntity living) {
         SharedRenderEffects.onHit(living);
      }
   }
}
