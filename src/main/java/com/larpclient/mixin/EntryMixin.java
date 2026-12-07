package com.larpclient.mixin;

import com.larpclient.module.Backtrack;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"net/minecraft/network/PacketApplyBatcher$Entry"}
)
public abstract class EntryMixin {
   @Shadow
   @Final
   private PacketListener listener;
   @Shadow
   @Final
   private Packet<?> packet;

   @Shadow
   public abstract void apply();

   @Inject(
      method = {"apply()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onApply(CallbackInfo callbackInfo) {
      if (!Backtrack.isHolding() && Backtrack.shouldHold(this.packet, this.listener, this::apply)) {
         callbackInfo.cancel();
      }
   }
}
