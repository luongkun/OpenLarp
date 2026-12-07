package com.larpclient.mixin;

import com.larpclient.module.FakeLag;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerEntity.class})
public class ClientPlayerEntitySendMovementPacketsMixin {
   @Shadow
   private int ticksSinceLastPositionPacketSent;
   @Shadow
   private float lastPitchClient;
   @Shadow
   private float lastYawClient;

   @Inject(
      method = {"sendMovementPackets()V"},
      at = {@At("HEAD")}
   )
   private void onSendMovementPackets(CallbackInfo callbackInfo) {
      if (FakeLag.isSameSession((ClientPlayerEntity)((ClientPlayerEntity) (Object) this))) {
         this.ticksSinceLastPositionPacketSent = 20;
         this.lastPitchClient = Float.NaN;
         this.lastYawClient = Float.NaN;
      }
   }
}
