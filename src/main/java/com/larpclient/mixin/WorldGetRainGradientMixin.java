package com.larpclient.mixin;

import com.larpclient.module.NoWeather;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({World.class})
public class WorldGetRainGradientMixin {
   @Inject(
      method = {"getRainGradient(F)F", "getThunderGradient(F)F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetRainGradient(float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
      if ((Object) this instanceof ClientWorld && NoWeather.isActive()) {
         callbackInfoReturnable.setReturnValue(0.0F);
      }
   }
}
