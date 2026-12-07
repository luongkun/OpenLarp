package com.larpclient.mixin;

import com.larpclient.module.GUIAnimation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud.Backend;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   targets = {"net/minecraft/client/gui/hud/ChatHud$1"}
)
public class ChatHudTextConsumerMixin {
   @WrapOperation(
      method = {"accept"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/ChatHud$Backend;text(IFLnet/minecraft/text/OrderedText;)Z"
      )}
   )
   private boolean wrapAccept(Backend backend, int i, float f, OrderedText orderedText, Operation<Boolean> operation, @Local(argsOnly = true) Visible visible) {
      GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (gUIAnimation != null && gUIAnimation.animatesChat() && !(client2.currentScreen instanceof ChatScreen)) {
         double d = Math.clamp((client2.inGameHud.getTicks() - visible.addedTime() + client2.getRenderTickCounter().getTickProgress(false)) / 9.0, 0.0, 1.0);
         float f2 = (float)(1.0 - Math.pow(1.0 - d, 3.0));
         float f3 = -8.0F * (1.0F - f2);
         backend.updatePose(arg -> arg.translate(f3, 0.0F));

         boolean flag;
         try {
            flag = (Boolean)operation.call(new Object[]{backend, i, f * f2, orderedText});
         } finally {
            backend.updatePose(arg -> arg.translate(-f3, 0.0F));
         }

         return flag;
      } else {
         return (Boolean)operation.call(new Object[]{backend, i, f, orderedText});
      }
   }
}
