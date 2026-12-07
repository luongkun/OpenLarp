package com.larpclient.mixin.render.terrain;

import com.larpclient.SnowSubdivision;
import com.larpclient.TerrainMaterialClassifier;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.chunk.SectionBuilder;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({SectionBuilder.class})
public abstract class SectionBuilderMixin {
   @WrapOperation(
      method = {"build(Lnet/minecraft/util/math/ChunkSectionPos;Lnet/minecraft/client/render/chunk/ChunkRendererRegion;Lcom/mojang/blaze3d/systems/VertexSorter;Lnet/minecraft/client/render/chunk/BlockBufferAllocatorStorage;)Lnet/minecraft/client/render/chunk/SectionBuilder$RenderData;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/block/BlockRenderManager;renderBlock(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;ZLjava/util/List;)V"
      )}
   )
   private void wrapBuild(
      BlockRenderManager blockRenderManager,
      BlockState state,
      BlockPos pos,
      BlockRenderView blockRenderView,
      MatrixStack matrices,
      VertexConsumer consumer,
      boolean flag,
      List<BlockModelPart> list,
      Operation<Void> operation
   ) {
      TerrainMaterialClassifier.classifyAt(state, pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, blockRenderView, pos);

      try {
         operation.call(new Object[]{blockRenderManager, state, pos, blockRenderView, matrices, SnowSubdivision.wrap(consumer), flag, list});
      } finally {
         TerrainMaterialClassifier.clear();
      }
   }
}
