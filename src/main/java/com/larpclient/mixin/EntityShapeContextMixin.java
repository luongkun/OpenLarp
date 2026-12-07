package com.larpclient.mixin;

import com.larpclient.module.Jesus;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.CollisionView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EntityShapeContext.class})
public class EntityShapeContextMixin {
   @Inject(
      method = {"getCollisionShape(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/CollisionView;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/shape/VoxelShape;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetCollisionShape(BlockState state, CollisionView collisionView, BlockPos pos, CallbackInfoReturnable<VoxelShape> callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(Jesus.waterShape(state, collisionView, pos, (EntityShapeContext)((EntityShapeContext) (Object) this), (VoxelShape)callbackInfoReturnable.getReturnValue()));
   }
}
