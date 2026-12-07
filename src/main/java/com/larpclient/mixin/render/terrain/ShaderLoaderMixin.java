package com.larpclient.mixin.render.terrain;

import com.larpclient.SodiumTerrainMaterialBridge;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
   targets = {"net/caffeinemc/mods/sodium/client/gl/shader/ShaderLoader"},
   remap = false
)
public abstract class ShaderLoaderMixin {
   @Inject(
      method = {"getShaderSource"},
      at = {@At("RETURN")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void onGetShaderSource(Identifier id, CallbackInfoReturnable<String> callbackInfoReturnable) {
      String text = (String)callbackInfoReturnable.getReturnValue();
      String text2 = SodiumTerrainMaterialBridge.patchSource(id, text);
      if (text2 != text) {
         callbackInfoReturnable.setReturnValue(text2);
      }
   }
}
