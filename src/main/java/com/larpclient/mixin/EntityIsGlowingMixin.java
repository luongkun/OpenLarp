package com.larpclient.mixin;

import com.larpclient.module.Removals;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public class EntityIsGlowingMixin {
   @Inject(
      method = {"isGlowing()Z"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onIsGlowing(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (((Entity)((Entity) (Object) this)).getEntityWorld().isClient() && Removals.isHidden("glowing")) {
         callbackInfoReturnable.setReturnValue(false);
      }
   }
}
