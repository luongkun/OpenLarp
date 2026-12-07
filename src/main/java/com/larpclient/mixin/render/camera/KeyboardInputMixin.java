package com.larpclient.mixin.render.camera;

import com.larpclient.AutoTunnel;
import com.larpclient.HumanizedMovement;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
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
      PlayerInput playerInput2 = AutoTunnel.getPlayerInput();
      if (playerInput2 != null) {
         this.playerInput = playerInput2;
         this.movementVector = HumanizedMovement.movementOf(playerInput2);
      }
   }
}
