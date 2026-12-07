package com.larpclient.mixin;

import com.larpclient.module.Performance;
import net.minecraft.client.option.InactivityFpsLimiter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({InactivityFpsLimiter.class})
public abstract class InactivityFpsLimiterMixin {
   @Inject(
      method = {"update()I"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onUpdate(CallbackInfoReturnable<Integer> callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(Performance.fpsLimit(callbackInfoReturnable.getReturnValueI()));
   }
}
