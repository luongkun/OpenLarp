package com.larpclient.mixin.render.camera;

import com.larpclient.AutoTunnel;
import com.larpclient.MiningProgress;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Overlay;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({MinecraftClient.class})
public abstract class MinecraftClientMixin {
   @WrapOperation(
      method = {"render(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screen/Screen;shouldPause()Z"
      )}
   )
   private boolean wrapRender2(Screen screen2, Operation<Boolean> operation) {
      return (Boolean)operation.call(new Object[]{screen2}) && !AutoTunnel.isActiveTunnel();
   }

   @WrapOperation(
      method = {"render(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screen/Overlay;pausesGame()Z"
      )}
   )
   private boolean wrapRender(Overlay overlay, Operation<Boolean> operation2) {
      return (Boolean)operation2.call(new Object[]{overlay}) && !AutoTunnel.isActiveTunnel();
   }

   @WrapOperation(
      method = {"handleBlockBreaking(Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;cancelBlockBreaking()V"
      )}
   )
   private void wrapHandleBlockBreaking(ClientPlayerInteractionManager clientPlayerInteractionManager, Operation<Void> operation3) {
      if (!MiningProgress.canMine()) {
         operation3.call(new Object[]{clientPlayerInteractionManager});
      }
   }
}
