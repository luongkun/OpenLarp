package com.larpclient.mixin;

import com.larpclient.module.XRay;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.client.render.block.BlockModelRenderer.LightmapCache;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BlockModelRenderer.class})
public abstract class BlockModelRendererMixin {
   private static final String TEXT = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;renderModelFaceFlat(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;IIZLcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Ljava/util/List;Lnet/minecraft/client/renderer/block/ModelBlockRenderer$CommonRenderStorage;)V";

   @Inject(
      method = {"renderSmooth(Lnet/minecraft/world/BlockRenderView;Ljava/util/List;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;ZI)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderSmooth(
      BlockRenderView blockRenderView,
      List<BlockModelPart> list,
      BlockState state2,
      BlockPos pos,
      MatrixStack matrices,
      VertexConsumer consumer,
      boolean flag,
      int i,
      CallbackInfo callbackInfo
   ) {
      if (XRay.isSeeThroughActive() && XRay.contains(state2.getBlock())) {
         ((BlockModelRenderer)((BlockModelRenderer) (Object) this)).renderFlat(blockRenderView, list, state2, pos, matrices, consumer, flag, i);
         callbackInfo.cancel();
      }
   }

   @WrapOperation(
      method = {"renderFlat(Lnet/minecraft/world/BlockRenderView;Ljava/util/List;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;ZI)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/block/BlockModelRenderer;renderQuadsFlat(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;IIZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Ljava/util/List;Lnet/minecraft/client/render/block/BlockModelRenderer$LightmapCache;)V"
      )}
   )
   private void wrapRenderFlat(
      BlockModelRenderer blockModelRenderer,
      BlockRenderView blockRenderView2,
      BlockState state3,
      BlockPos pos2,
      int i2,
      int i3,
      boolean flag2,
      MatrixStack matrices2,
      VertexConsumer consumer2,
      List<BakedQuad> list2,
      LightmapCache lightmapCache,
      Operation<Void> operation
   ) {
      boolean flag3 = XRay.isSeeThroughActive() && XRay.contains(state3.getBlock());
      operation.call(new Object[]{blockModelRenderer, blockRenderView2, state3, pos2, flag3 ? 15728880 : i2, i3, flag2 && !flag3, matrices2, consumer2, list2, lightmapCache});
   }
}
