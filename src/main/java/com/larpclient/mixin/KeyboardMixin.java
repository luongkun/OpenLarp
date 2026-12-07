package com.larpclient.mixin;

import com.larpclient.LarpClient;
import com.larpclient.module.WorldMenu;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Keyboard.class})
public abstract class KeyboardMixin {
   @Inject(
      method = {"onKey(JILnet/minecraft/client/input/KeyInput;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnKey(long l, int i, KeyInput keyInput, CallbackInfo callbackInfo) {
      if (l == MinecraftClient.getInstance().getWindow().getHandle()) {
         LarpClient larpClient = LarpClient.getInstance();
         if (larpClient != null && i == 1) {
            larpClient.onMouseButton(keyInput.key());
         }

         if (WorldMenu.keyPressed(i, keyInput)) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(
      method = {"onChar(JLnet/minecraft/client/input/CharInput;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnChar(long l2, CharInput charInput, CallbackInfo callbackInfo2) {
      if (l2 == MinecraftClient.getInstance().getWindow().getHandle() && WorldMenu.charTyped(charInput)) {
         callbackInfo2.cancel();
      }
   }
}
