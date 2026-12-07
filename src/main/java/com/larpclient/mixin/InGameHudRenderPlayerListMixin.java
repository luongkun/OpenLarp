package com.larpclient.mixin;

import com.larpclient.module.GUIAnimation;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({InGameHud.class})
public class InGameHudRenderPlayerListMixin {
   @ModifyExpressionValue(
      method = {"renderPlayerList(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/option/KeyBinding;isPressed()Z"
      )}
   )
   private boolean modifyValueRenderPlayerList(boolean flag) {
      GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
      return gUIAnimation != null && gUIAnimation.animatesPlayerList() ? flag || gUIAnimation.playerListProgress() > 0.001 : flag;
   }
}
