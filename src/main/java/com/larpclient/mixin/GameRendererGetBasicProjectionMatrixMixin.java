package com.larpclient.mixin;

import com.larpclient.module.StretchedRes;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({GameRenderer.class})
public class GameRendererGetBasicProjectionMatrixMixin {
   @ModifyArg(
      method = {"getBasicProjectionMatrix(F)Lorg/joml/Matrix4f;"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/joml/Matrix4f;perspective(FFFF)Lorg/joml/Matrix4f;"
      )},
      index = 1
   )
   private float modifyArgGetBasicProjectionMatrix(float f) {
      return f / StretchedRes.aspectScale();
   }
}
