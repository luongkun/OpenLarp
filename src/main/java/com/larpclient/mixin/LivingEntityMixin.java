package com.larpclient.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({LivingEntity.class})
public class LivingEntityMixin {
   @Redirect(
      method = {"tickStatusEffects()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;addParticleClient(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V"
      )},
      require = 1
   )
   private void redirectTickStatusEffects(World world2, ParticleEffect particleEffect, double d, double d2, double d3, double d4, double d5, double d6) {
      if ((Object) this != MinecraftClient.getInstance().player) {
         world2.addParticleClient(particleEffect, d, d2, d3, d4, d5, d6);
      }
   }
}
