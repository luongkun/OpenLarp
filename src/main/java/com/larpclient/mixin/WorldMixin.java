package com.larpclient.mixin;

import com.larpclient.module.TimeChanger;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({World.class})
public class WorldMixin {
   @Inject(
      method = {"getTimeOfDay()J"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetTimeOfDay(CallbackInfoReturnable<Long> callbackInfoReturnable) {
      TimeChanger timeChanger = TimeChanger.getTimeChanger();
      if ((Object) this instanceof ClientWorld && timeChanger != null && timeChanger.isRuntimeActive()) {
         callbackInfoReturnable.setReturnValue(TimeChanger.withDayTime((Long)callbackInfoReturnable.getReturnValue(), timeChanger.timeOfDay()));
      }
   }
}
