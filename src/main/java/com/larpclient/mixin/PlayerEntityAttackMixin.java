package com.larpclient.mixin;

import com.larpclient.module.AimAssist;
import com.larpclient.module.WTap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntity.class})
public class PlayerEntityAttackMixin {
   @Inject(
      method = {"attack(Lnet/minecraft/entity/Entity;)V"},
      at = {@At("HEAD")}
   )
   private void onAttack3(Entity entity2, CallbackInfo callbackInfo) {
      WTap.onAttackStart((PlayerEntity)((PlayerEntity) (Object) this), entity2);
   }

   @Inject(
      method = {"attack(Lnet/minecraft/entity/Entity;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;beforePlayerAttack()V"
      )},
      require = 1,
      allow = 1
   )
   private void onAttack2(Entity entity3, CallbackInfo callbackInfo2) {
      WTap.onHitConfirmed((PlayerEntity)((PlayerEntity) (Object) this), entity3);
      AimAssist.onAttack((PlayerEntity)((PlayerEntity) (Object) this), entity3);
   }

   @Inject(
      method = {"attack(Lnet/minecraft/entity/Entity;)V"},
      at = {@At("RETURN")}
   )
   private void onAttack(Entity entity4, CallbackInfo callbackInfo3) {
      WTap.onAttack((PlayerEntity)((PlayerEntity) (Object) this), entity4);
   }
}
