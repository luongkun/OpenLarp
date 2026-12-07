package com.larpclient.mixin;

import com.larpclient.FreecamMotion;
import com.larpclient.ViewController;
import com.larpclient.module.Freecam;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({KeyboardInput.class})
public abstract class KeyboardInputMixin extends Input {
   @Inject(
      method = {"tick()V"},
      at = {@At("TAIL")}
   )
   private void onTick(CallbackInfo callbackInfo) {
      if (ViewController.isFreecam()) {
         this.playerInput = Freecam.filterInput(this.playerInput);
         this.movementVector = FreecamMotion.movementOf(this.playerInput);
      }
   }
}
