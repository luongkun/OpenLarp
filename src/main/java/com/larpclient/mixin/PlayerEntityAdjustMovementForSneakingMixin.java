package com.larpclient.mixin;

import com.larpclient.module.Scaffold;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({PlayerEntity.class})
public abstract class PlayerEntityAdjustMovementForSneakingMixin {
   @Shadow
   protected abstract boolean clipAtLedge();

   @Redirect(
      method = {"adjustMovementForSneaking(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/entity/MovementType;)Lnet/minecraft/util/math/Vec3d;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;clipAtLedge()Z"
      )}
   )
   private boolean redirectAdjustMovementForSneaking(PlayerEntity player2) {
      return this.clipAtLedge() || Scaffold.shouldSafeWalk(player2);
   }
}
