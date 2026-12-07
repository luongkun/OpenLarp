package com.larpclient.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ClientPlayerEntity.class})
public interface ClientPlayerEntityAccessor {
   @Accessor("lastPlayerInput")
   PlayerInput larpLastSentInput();

   @Accessor("lastSprinting")
   boolean larpWasSprinting();

   @Accessor("lastYawClient")
   float larpYRotLast();

   @Accessor("lastPitchClient")
   float larpXRotLast();
}
