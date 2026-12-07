package com.larpclient.mixin;

import com.larpclient.LarpClient;
import com.larpclient.module.WorldMenu;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Mouse.class})
public abstract class MouseOnMouseButtonMixin {
   @Inject(
      method = {"onMouseButton(JLnet/minecraft/client/input/MouseInput;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnMouseButton(long l, MouseInput mouseInput, int i, CallbackInfo callbackInfo) {
      if (l == MinecraftClient.getInstance().getWindow().getHandle()) {
         LarpClient larpClient = LarpClient.getInstance();
         if (larpClient != null && i == 1) {
            larpClient.onKey(mouseInput.button());
         }

         if (WorldMenu.mouseReleasedStatic(mouseInput, i)) {
            callbackInfo.cancel();
         }
      }
   }
}
