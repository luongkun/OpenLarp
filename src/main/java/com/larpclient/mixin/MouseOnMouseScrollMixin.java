package com.larpclient.mixin;

import com.larpclient.module.RodSwap;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Mouse.class})
public abstract class MouseOnMouseScrollMixin {
   @Inject(
      method = {"onMouseScroll(JDD)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V"
      )}
   )
   private void onOnMouseScroll(long l, double d, double d2, CallbackInfo callbackInfo) {
      RodSwap.onManualSlot();
   }
}
