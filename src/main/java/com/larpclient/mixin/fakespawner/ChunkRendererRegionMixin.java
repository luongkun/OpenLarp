package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.render.chunk.ChunkRendererRegion;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ChunkRendererRegion.class})
public abstract class ChunkRendererRegionMixin {
   @Shadow
   @Final
   private World world;

   @Inject(
      method = {"getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetBlockState(BlockPos pos, CallbackInfoReturnable<BlockState> callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(
         FakeSpawnerController.getInstance().maskedState(pos, FakeSpawnerController.getInstance().visibleState(pos, (BlockState)callbackInfoReturnable.getReturnValue()))
      );
   }

   @Inject(
      method = {"getBlockEntity(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/entity/BlockEntity;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetBlockEntity(BlockPos pos2, CallbackInfoReturnable<BlockEntity> callbackInfoReturnable2) {
      MobSpawnerBlockEntity mobSpawnerBlockEntity = FakeSpawnerController.getInstance().spawnerEntityAt(this.world, pos2);
      if (mobSpawnerBlockEntity != null) {
         callbackInfoReturnable2.setReturnValue(mobSpawnerBlockEntity);
      }
   }
}
