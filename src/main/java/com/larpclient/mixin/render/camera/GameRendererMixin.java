package com.larpclient.mixin.render.camera;

import com.larpclient.AutoTunnel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({GameRenderer.class})
public abstract class GameRendererMixin {
   @WrapOperation(
      method = {"render(Lnet/minecraft/client/render/RenderTickCounter;Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MinecraftClient;openGameMenu(Z)V"
      )}
   )
   private void wrapRender(MinecraftClient client2, boolean flag, Operation<Void> operation) {
      if (!AutoTunnel.isActiveTunnel()) {
         operation.call(new Object[]{client2, flag});
      }
   }
}
