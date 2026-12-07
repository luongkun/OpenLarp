package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({World.class})
public abstract class WorldMixin {
   @Inject(
      method = {"getBlockEntity(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/entity/BlockEntity;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetBlockEntity(BlockPos pos, CallbackInfoReturnable<BlockEntity> callbackInfoReturnable) {
      if ((Object) this instanceof ClientWorld world2) {
         MobSpawnerBlockEntity mobSpawnerBlockEntity = FakeSpawnerController.getInstance().spawnerEntityAt(world2, pos);
         if (mobSpawnerBlockEntity != null) {
            callbackInfoReturnable.setReturnValue(mobSpawnerBlockEntity);
         }
      }
   }
}
