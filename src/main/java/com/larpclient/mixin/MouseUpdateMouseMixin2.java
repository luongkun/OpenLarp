package com.larpclient.mixin;

import com.larpclient.AimAssistMath;
import com.larpclient.module.AimAssist;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({Mouse.class})
public abstract class MouseUpdateMouseMixin2 {
   @ModifyArgs(
      method = {"updateMouse(D)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"
      )},
      order = 1100,
      require = 1,
      allow = 1
   )
   private void modifyArgsUpdateMouse(Args args, double d) {
      AimAssistMath.Delta delta = AimAssist.correction(MinecraftClient.getInstance().player, (Double)args.get(0), (Double)args.get(1), d);
      args.set(0, (Double)args.get(0) + delta.yaw());
      args.set(1, (Double)args.get(1) + delta.pitch());
   }
}
