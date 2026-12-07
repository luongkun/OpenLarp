package com.larpclient.mixin;

import com.larpclient.module.NoJumpDelay;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntity.class})
public class LivingEntityTickMovementMixin {
   @Shadow
   private int jumpingCooldown;

   @Inject(
      method = {"tickMovement()V"},
      at = {@At("HEAD")}
   )
   private void onTickMovement(CallbackInfo callbackInfo) {
      this.jumpingCooldown = Math.min(this.jumpingCooldown, NoJumpDelay.jumpDelay((LivingEntity)((LivingEntity) (Object) this), this.jumpingCooldown));
   }

   @ModifyConstant(
      method = {"tickMovement()V"},
      constant = {@Constant(
         intValue = 10
      )},
      require = 1,
      allow = 1
   )
   private int modifyConstantTickMovement(int i) {
      return NoJumpDelay.jumpDelay((LivingEntity)((LivingEntity) (Object) this), i);
   }
}
