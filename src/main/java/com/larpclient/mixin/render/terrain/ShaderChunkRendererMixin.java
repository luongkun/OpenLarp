package com.larpclient.mixin.render.terrain;

import com.larpclient.SodiumTerrainMaterialBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
   targets = {"net/caffeinemc/mods/sodium/client/render/chunk/ShaderChunkRenderer"},
   remap = false
)
public abstract class ShaderChunkRendererMixin {
   @Inject(
      method = {"compileProgram"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private void onCompileProgram(@Coerce Object obj, CallbackInfoReturnable<Object> callbackInfoReturnable) {
      Object obj2 = SodiumTerrainMaterialBridge.programFor(this, obj);
      if (obj2 != null) {
         callbackInfoReturnable.setReturnValue(obj2);
      }
   }

   @Inject(
      method = {"delete"},
      at = {@At("TAIL")},
      require = 0,
      remap = false
   )
   private void onDelete(CallbackInfo callbackInfo) {
      SodiumTerrainMaterialBridge.releaseFor(this);
   }
}
