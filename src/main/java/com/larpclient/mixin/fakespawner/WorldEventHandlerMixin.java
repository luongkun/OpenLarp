package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.WorldEventHandler;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({WorldEventHandler.class})
public abstract class WorldEventHandlerMixin {
   @WrapOperation(
      method = {"processWorldEvent(ILnet/minecraft/util/math/BlockPos;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/block/Block;getStateFromRawId(I)Lnet/minecraft/block/BlockState;",
         ordinal = 0
      )}
   )
   private BlockState wrapProcessWorldEvent(int i, Operation<BlockState> operation, int i2, BlockPos pos, int i3) {
      return FakeSpawnerController.getInstance().visibleState(pos, (BlockState)operation.call(new Object[]{i}));
   }
}
