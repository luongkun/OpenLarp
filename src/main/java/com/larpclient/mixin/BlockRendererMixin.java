package com.larpclient.mixin;

import com.larpclient.module.XRay;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
   targets = {"net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer"},
   remap = false
)
public abstract class BlockRendererMixin {
   @Unique
   private boolean flag;

   @Inject(
      method = {"renderModel"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private void onRenderModel(BlockStateModel blockStateModel, BlockState state, BlockPos pos, BlockPos pos2, CallbackInfo callbackInfo) {
      this.flag = XRay.isSeeThroughActive() && XRay.contains(state.getBlock());
   }

   @ModifyArg(
      method = {"renderModel"},
      require = 0,
      remap = false,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer;prepareAoInfo(Z)V"
      )}
   )
   private boolean modifyArgRenderModel(boolean flag2) {
      return flag2 && !this.flag;
   }

   @ModifyArg(
      method = {"processQuad"},
      index = 2,
      require = 0,
      remap = false,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer;shadeQuad(Lnet/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl;Lnet/caffeinemc/mods/sodium/client/model/light/LightMode;ZLnet/caffeinemc/mods/sodium/client/render/model/SodiumShadeMode;)V"
      )}
   )
   private boolean modifyArgProcessQuad(boolean flag3) {
      return flag3 || this.flag;
   }
}
