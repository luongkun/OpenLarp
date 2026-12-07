package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({WorldChunk.class})
public abstract class WorldChunkMixin {
   @Shadow
   @Final
   private World world;

   @Redirect(
      method = {"createBlockEntity(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/entity/BlockEntity;", "loadBlockEntity(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/nbt/NbtCompound;)Lnet/minecraft/block/entity/BlockEntity;", "setBlockEntity(Lnet/minecraft/block/entity/BlockEntity;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/chunk/WorldChunk;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"
      )}
   )
   private BlockState redirectCreateBlockEntity(WorldChunk worldChunk, BlockPos pos) {
      if (this.world instanceof ClientWorld && FakeSpawnerController.getInstance().isFakeAt(pos)) {
         int i = worldChunk.getSectionIndex(pos.getY());
         return i >= 0 && i < worldChunk.getSectionArray().length
            ? worldChunk.getSection(i).getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15)
            : Blocks.AIR.getDefaultState();
      } else {
         return worldChunk.getBlockState(pos);
      }
   }
}
