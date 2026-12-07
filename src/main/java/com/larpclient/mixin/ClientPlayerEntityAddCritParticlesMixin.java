package com.larpclient.mixin;

import com.larpclient.module.HitFX;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerEntity.class})
public class ClientPlayerEntityAddCritParticlesMixin {
   @Inject(
      method = {"addCritParticles(Lnet/minecraft/entity/Entity;)V", "addEnchantedHitParticles(Lnet/minecraft/entity/Entity;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onAddCritParticles(Entity entity2, CallbackInfo callbackInfo) {
      HitFX hitFX = HitFX.getHitFX();
      if (hitFX != null && hitFX.isOperational()) {
         callbackInfo.cancel();
      }
   }
}
