package com.larpclient.mixin;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({ClientPlayerInteractionManager.class})
public interface ClientPlayerInteractionManagerAccessor {
   @Invoker("syncSelectedSlot")
   void larpSyncCarriedItem();

   @Accessor("blockBreakingCooldown")
   int larpDestroyDelay();

   @Accessor("blockBreakingCooldown")
   void larpDestroyDelay(int var1);
}
