package com.larpclient.mixin.fakespawner.sodium;

import com.larpclient.FakeSpawnerController;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(
   targets = {"net/caffeinemc/mods/sodium/client/world/LevelSlice"},
   remap = false
)
public abstract class LevelSliceMixin {
   @Inject(
      target = {@Desc(
         args = {int.class, int.class, int.class},
         ret = BlockState.class,
         value = "getBlockState"
      )},
      at = {@At("RETURN")},
      cancellable = true,
      remap = false
   )
   private void onGetBlockState(int i, int i2, int i3, CallbackInfoReturnable<BlockState> callbackInfoReturnable) {
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      long l = BlockPos.asLong(i, i2, i3);
      callbackInfoReturnable.setReturnValue(fakeSpawnerController.maskBlock(l, fakeSpawnerController.maskBlockFast(l, (BlockState)callbackInfoReturnable.getReturnValue())));
   }
}
