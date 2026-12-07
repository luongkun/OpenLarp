package com.larpclient.mixin;

import com.larpclient.InteractionCoordinator;
import com.larpclient.module.AutoClicker;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({MinecraftClient.class})
public abstract class MinecraftClientDoAttackMixin {
   @Inject(
      method = {"doAttack()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onDoAttack(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      AutoClicker autoClicker = AutoClicker.getAutoClicker();
      if (autoClicker != null && autoClicker.canLeftClick() && !autoClicker.isClicking() && !InteractionCoordinator.isBusy()) {
         callbackInfoReturnable.setReturnValue(false);
      }
   }

   @Inject(
      method = {"doItemUse()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onDoItemUse(CallbackInfo callbackInfo) {
      AutoClicker autoClicker2 = AutoClicker.getAutoClicker();
      if (autoClicker2 != null && autoClicker2.isRightEnabled() && !autoClicker2.isClicking() && !InteractionCoordinator.isBusy()) {
         callbackInfo.cancel();
      }
   }

   @WrapMethod(
      method = {"handleBlockBreaking(Z)V"}
   )
   private void wrapMethodHandleBlockBreaking(boolean flag, Operation<Void> operation) {
      AutoClicker autoClicker3 = AutoClicker.getAutoClicker();
      if (autoClicker3 == null) {
         operation.call(new Object[]{flag});
      } else {
         autoClicker3.tick(arg -> operation.call(new Object[]{arg}), flag);
      }
   }

   @WrapOperation(
      method = {"handleInputEvents()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/option/KeyBinding;isPressed()Z"
      )}
   )
   private boolean wrapHandleInputEvents(KeyBinding keyBinding, Operation<Boolean> operation2) {
      AutoClicker autoClicker4 = AutoClicker.getAutoClicker();
      return (Boolean)operation2.call(new Object[]{keyBinding}) || keyBinding == MinecraftClient.getInstance().options.useKey && autoClicker4 != null && autoClicker4.canRightClick();
   }
}
