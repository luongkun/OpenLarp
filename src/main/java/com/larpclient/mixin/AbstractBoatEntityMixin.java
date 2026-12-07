package com.larpclient.mixin;

import com.larpclient.module.BoatFly;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({AbstractBoatEntity.class})
public abstract class AbstractBoatEntityMixin {
   @Shadow
   private float yawVelocity;

   @Inject(
      method = {"updatePaddles()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onUpdatePaddles(CallbackInfo callbackInfo) {
      if (BoatFly.isFlying((AbstractBoatEntity)((AbstractBoatEntity) (Object) this))) {
         this.yawVelocity = 0.0F;
         callbackInfo.cancel();
      }
   }
}
