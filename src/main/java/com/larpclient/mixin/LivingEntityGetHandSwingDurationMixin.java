package com.larpclient.mixin;

import com.larpclient.module.Animations;
import com.larpclient.module.SwordModels;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntity.class})
public class LivingEntityGetHandSwingDurationMixin {
   @Inject(
      method = {"getHandSwingDuration()I"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetHandSwingDuration(CallbackInfoReturnable<Integer> callbackInfoReturnable) {
      if ((Object) this instanceof ClientPlayerEntity player2 && (Object) this == MinecraftClient.getInstance().player) {
         SwordModels swordModels = SwordModels.getY();
         Hand hand = player2.preferredHand == null ? Hand.MAIN_HAND : player2.preferredHand;
         if (swordModels == null || !swordModels.rendersCustom(player2.getStackInHand(hand))) {
            Animations animations = Animations.getAnimations();
            if (animations != null && animations.isRuntimeActive() && animations.isSlow()) {
               callbackInfoReturnable.setReturnValue(animations.swingDuration((Integer)callbackInfoReturnable.getReturnValue()));
            }
         }
      }
   }
}
