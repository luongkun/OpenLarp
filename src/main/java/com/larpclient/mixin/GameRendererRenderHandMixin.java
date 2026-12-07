package com.larpclient.mixin;

import com.larpclient.ViewController;
import com.larpclient.module.Freecam;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({GameRenderer.class})
public abstract class GameRendererRenderHandMixin {
   @ModifyExpressionValue(
      method = {"renderHand(FZLorg/joml/Matrix4f;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/option/Perspective;isFirstPerson()Z"
      )}
   )
   private boolean modifyValueRenderHand(boolean flag) {
      return ViewController.isFreecam() ? Freecam.isEnabledStatic() : flag;
   }
}
