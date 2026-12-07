package com.larpclient.mixin;

import com.larpclient.module.BaseFinder;
import com.larpclient.module.HolesESP;
import com.larpclient.module.PrimeChunkFinder;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientWorld.class})
public abstract class ClientWorldMixin {
   @Inject(
      method = {"handleBlockUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V"},
      at = {@At("HEAD")}
   )
   private void onHandleBlockUpdate3(BlockPos pos, BlockState state, int i, CallbackInfo callbackInfo) {
      BaseFinder.onBlockUpdate((ClientWorld)((ClientWorld) (Object) this), pos, state);
   }

   @Inject(
      method = {"handleBlockUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V"},
      at = {@At("HEAD")}
   )
   private void onHandleBlockUpdate2(BlockPos pos2, BlockState state2, int i2, CallbackInfo callbackInfo2) {
      PrimeChunkFinder.onBlockUpdate((ClientWorld)((ClientWorld) (Object) this), pos2, state2);
   }

   @Inject(
      method = {"handleBlockUpdate(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)V"},
      at = {@At("TAIL")}
   )
   private void onHandleBlockUpdate(BlockPos pos3, BlockState state3, int i3, CallbackInfo callbackInfo3) {
      HolesESP.onBlockUpdate((ClientWorld)((ClientWorld) (Object) this), pos3);
   }
}
