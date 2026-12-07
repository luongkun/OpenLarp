package com.larpclient.mixin;

import com.larpclient.module.Module3DUI;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GameRenderer.class})
public abstract class GameRendererUpdateCameraMixin {
   @Inject(
      method = {"updateCamera(Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("HEAD")}
   )
   private void onUpdateCamera(CallbackInfo callbackInfo) {
      Module3DUI.tickStatic();
   }
}
