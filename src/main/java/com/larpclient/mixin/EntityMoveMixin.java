package com.larpclient.mixin;

import com.larpclient.module.AirStuck;
import com.larpclient.module.ElytraMotion;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class})
public class EntityMoveMixin {
   @Inject(
      method = {"move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onMove(MovementType movementType, Vec3d vec, CallbackInfo callbackInfo) {
      if ((Object) this == MinecraftClient.getInstance().player) {
         AirStuck airStuck = AirStuck.getAirStuck();
         ElytraMotion elytraMotion = ElytraMotion.getElytraMotion();
         if (airStuck != null && airStuck.isFrozen() || elytraMotion != null && elytraMotion.isActive()) {
            ((Entity)((Entity) (Object) this)).setVelocity(Vec3d.ZERO);
            callbackInfo.cancel();
         }
      }
   }
}
