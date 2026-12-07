package com.larpclient.mixin;

import com.larpclient.module.NoSlowdown;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerEntity.class})
public class ClientPlayerEntityGetActiveItemSpeedMultiplierMixin {
   @Inject(
      method = {"getActiveItemSpeedMultiplier()F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetActiveItemSpeedMultiplier(CallbackInfoReturnable<Float> callbackInfoReturnable) {
      NoSlowdown noSlowdown = NoSlowdown.getNoSlowdown();
      if (noSlowdown != null && noSlowdown.affectsItems()) {
         callbackInfoReturnable.setReturnValue(1.0F);
      }
   }
}
