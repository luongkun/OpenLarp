package com.larpclient.mixin;

import com.larpclient.CombatState;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntity.class})
public abstract class PlayerEntityMixin {
   @Inject(
      method = {"beforePlayerAttack()V"},
      at = {@At("RETURN")}
   )
   private void onBeforePlayerAttack(CallbackInfo callbackInfo) {
      CombatState.setTarget((PlayerEntity)((PlayerEntity) (Object) this));
   }
}
