package com.larpclient.mixin;

import com.larpclient.ViewController;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Input.class})
public class InputMixin {
   @Inject(
      method = {"jump()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onJump(CallbackInfo callbackInfo) {
      if (ViewController.isFreecam()) {
         callbackInfo.cancel();
      }
   }
}
