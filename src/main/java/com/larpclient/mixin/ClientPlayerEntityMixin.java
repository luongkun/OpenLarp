package com.larpclient.mixin;

import com.larpclient.module.AutoTotem;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerEntity.class})
public class ClientPlayerEntityMixin {
   @Inject(
      method = {"tickMovement()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MinecraftClient;getTutorialManager()Lnet/minecraft/client/tutorial/TutorialManager;"
      )}
   )
   private void onTickMovement(CallbackInfo callbackInfo) {
      ClientPlayerEntity player = (ClientPlayerEntity)((ClientPlayerEntity) (Object) this);
      if (AutoTotem.isSwapping(player)) {
         player.input.playerInput = PlayerInput.DEFAULT;
         player.input.movementVector = Vec2f.ZERO;
      }
   }
}
