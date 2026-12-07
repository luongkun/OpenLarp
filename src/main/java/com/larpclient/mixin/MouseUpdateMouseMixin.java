package com.larpclient.mixin;

import com.larpclient.module.Freecam;
import com.larpclient.module.WorldMenu;
import com.larpclient.module.Zoom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({Mouse.class})
public abstract class MouseUpdateMouseMixin {
   @ModifyArgs(
      method = {"updateMouse(D)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"
      )}
   )
   private void modifyArgsUpdateMouse(Args args) {
      double d = Zoom.fovScale();
      args.set(0, (Double)args.get(0) * d);
      args.set(1, (Double)args.get(1) * d);
   }

   @Inject(
      method = {"onMouseScroll(JDD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnMouseScroll(long l, double d2, double d3, CallbackInfo callbackInfo) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (l == client2.getWindow().getHandle() && d3 != 0.0) {
         double d4 = (client2.options.getDiscreteMouseScroll().getValue() ? Math.signum(d3) : d3) * client2.options.getMouseWheelSensitivity().getValue();
         if (client2.currentScreen == null && client2.getOverlay() == null && (WorldMenu.isReachable(d4) || Zoom.onScroll(d4) || Freecam.onScroll(d4))) {
            callbackInfo.cancel();
         }
      }
   }
}
