package com.larpclient.mixin;

import com.larpclient.module.XRay;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(
   targets = {"net/caffeinemc/mods/sodium/client/render/model/AbstractBlockRenderContext"},
   remap = false
)
public abstract class AbstractBlockRenderContextMixin {
   @WrapOperation(
      method = {"shouldDrawSide"},
      require = 0,
      remap = false,
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/block/BlockState;getCullingFace(Lnet/minecraft/util/math/Direction;)Lnet/minecraft/util/shape/VoxelShape;",
         remap = true
      )}
   )
   private VoxelShape wrapShouldDrawSide(BlockState state, Direction direction, Operation<VoxelShape> operation) {
      return XRay.isSeeThroughActive() && !XRay.contains(state.getBlock()) ? VoxelShapes.empty() : (VoxelShape)operation.call(new Object[]{state, direction});
   }
}
