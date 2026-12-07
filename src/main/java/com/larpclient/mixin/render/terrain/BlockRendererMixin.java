package com.larpclient.mixin.render.terrain;

import com.larpclient.SodiumTerrainMaterialBridge;
import com.larpclient.TerrainMaterialClassifier;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(
   targets = {"net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer"},
   remap = false
)
public abstract class BlockRendererMixin {
   @Unique
   private BlockView blockView;

   @Inject(
      method = {"prepare"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private void onPrepare(@Coerce Object obj, @Coerce Object obj2, @Coerce Object obj3, CallbackInfo callbackInfo) {
      this.blockView = obj2 instanceof BlockView blockView2 ? blockView2 : null;
   }

   @Inject(
      method = {"release"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private void onRelease(CallbackInfo callbackInfo2) {
      this.blockView = null;
      TerrainMaterialClassifier.clearIfActive();
   }

   @Inject(
      method = {"renderModel"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private void onRenderModel(@Coerce Object obj4, BlockState state, BlockPos pos, BlockPos pos2, CallbackInfo callbackInfo3) {
      TerrainMaterialClassifier.classify(state, pos2, this.blockView, pos);
   }

   @Inject(
      method = {"renderModel"},
      at = {@At("RETURN")},
      require = 0,
      remap = false
   )
   private void onRenderModel2(@Coerce Object obj5, BlockState state2, BlockPos pos3, BlockPos pos4, CallbackInfo callbackInfo4) {
      TerrainMaterialClassifier.clearIfActive();
   }

   @Inject(
      method = {"bufferQuad"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/vertex/builder/ChunkMeshBufferBuilder;push([Lnet/caffeinemc/mods/sodium/client/render/chunk/vertex/format/ChunkVertexEncoder$Vertex;I)V"
      )},
      require = 0,
      remap = false
   )
   private void onBufferQuad(@Coerce Object obj6, float[] fs, @Coerce Object obj7, CallbackInfo callbackInfo5) {
      SodiumTerrainMaterialBridge.applyMaterial(this);
   }
}
