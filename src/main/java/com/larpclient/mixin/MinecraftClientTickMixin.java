package com.larpclient.mixin;

import com.larpclient.ClientLog;
import com.larpclient.LarpClient;
import com.larpclient.module.Mace;
import com.larpclient.module.Module;
import com.larpclient.module.RodSwap;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftClient.class})
public abstract class MinecraftClientTickMixin {
   @Inject(
      method = {"tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/InGameHud;tick(Z)V"
      )}
   )
   private void onTick(CallbackInfo callbackInfo) {
      LarpClient larpClient = LarpClient.getInstance();
      if (larpClient != null && larpClient.getModuleManager() != null) {
         larpClient.getModuleManager().enforceAuthorization();
         RodSwap rodSwap = larpClient.getModuleManager().get(RodSwap.class);
         if (rodSwap != null && rodSwap.isRuntimeActive()) {
            runSafely(rodSwap, rodSwap::tick);
         }

         Mace mace = Mace.getMace();
         if (mace != null && mace.isRuntimeActive()) {
            runSafely(mace, Mace::tickRestore);
         }
      }
   }

   @Unique
   private static void runSafely(Module module2, Runnable task) {
      try {
         task.run();
      } catch (RuntimeException e) {
         ClientLog.error("Combat", "Pre-input tick failed; releasing " + module2.getName(), e);
         module2.disable();
      }
   }
}
