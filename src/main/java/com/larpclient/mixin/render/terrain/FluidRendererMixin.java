package com.larpclient.mixin.render.terrain;

import com.larpclient.TerrainMaterialClassifier;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.FluidRenderer;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({FluidRenderer.class})
public abstract class FluidRendererMixin {
   @WrapMethod(
      method = {"render(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/client/render/VertexConsumer;Lnet/minecraft/block/BlockState;Lnet/minecraft/fluid/FluidState;)V"}
   )
   private void wrapMethodRender(BlockRenderView blockRenderView, BlockPos pos, VertexConsumer consumer, BlockState state, FluidState fluidState, Operation<Void> operation) {
      TerrainMaterialClassifier.classifyFluid(blockRenderView, pos, fluidState);

      try {
         operation.call(new Object[]{blockRenderView, pos, consumer, state, fluidState});
      } finally {
         TerrainMaterialClassifier.remove();
      }
   }

   @ModifyArg(
      method = {"vertex(Lnet/minecraft/client/render/VertexConsumer;FFFFFFFFI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/VertexConsumer;color(FFFF)Lnet/minecraft/client/render/VertexConsumer;"
      )},
      index = 3
   )
   private float modifyArgVertex(float f) {
      return (TerrainMaterialClassifier.unpack(-16777216) >>> 24) / 255.0F;
   }
}
