package com.larpclient.mixin;

import com.larpclient.module.HitFX;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ParticleManager.class})
public class ParticleManagerMixin {
   @Inject(
      method = {"addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onAddParticle(
      ParticleEffect particleEffect, double d, double d2, double d3, double d4, double d5, double d6, CallbackInfoReturnable<Particle> callbackInfoReturnable
   ) {
      ParticleType particleType = particleEffect.getType();
      HitFX hitFX = HitFX.getHitFX();
      if (hitFX != null
         && hitFX.isRuntimeActive()
         && (
            particleType == ParticleTypes.SMOKE
               || particleType == ParticleTypes.LARGE_SMOKE
               || particleType == ParticleTypes.WHITE_SMOKE
               || particleType == ParticleTypes.CAMPFIRE_COSY_SMOKE
               || particleType == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE
               || particleType == ParticleTypes.CRIT
               || particleType == ParticleTypes.ENCHANTED_HIT
               || particleType == ParticleTypes.DAMAGE_INDICATOR
               || particleType == ParticleTypes.SWEEP_ATTACK
         )) {
         callbackInfoReturnable.setReturnValue(null);
      }
   }
}
