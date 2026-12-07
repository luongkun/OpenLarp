package com.larpclient.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({MinecraftClient.class})
public interface MinecraftClientAccessor {
   @Accessor("attackCooldown")
   int larpAttackDelay();

   @Accessor("attackCooldown")
   void larpAttackDelay(int var1);

   @Accessor("itemUseCooldown")
   int larpUseDelay();

   @Accessor("itemUseCooldown")
   void larpUseDelay(int var1);
}
