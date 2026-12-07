package com.larpclient.mixin;

import com.larpclient.module.NoSlowdown;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public abstract class EntitySlowMovementMixin {
   @Inject(
      method = {"slowMovement(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSlowMovement(BlockState state, Vec3d vec, CallbackInfo callbackInfo) {
      NoSlowdown noSlowdown = NoSlowdown.getNoSlowdown();
      if ((Object) this == MinecraftClient.getInstance().player && noSlowdown != null && noSlowdown.affectsWebs() && state.isOf(Blocks.COBWEB)) {
         ((Entity)((Entity) (Object) this)).onLanding();
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"getVelocityMultiplier()F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetVelocityMultiplier(CallbackInfoReturnable<Float> callbackInfoReturnable) {
      NoSlowdown noSlowdown2 = NoSlowdown.getNoSlowdown();
      Entity entity2 = (Entity)((Entity) (Object) this);
      if (entity2 == MinecraftClient.getInstance().player && noSlowdown2 != null && noSlowdown2.affectsSoulSand()) {
         BlockState state2 = entity2.getEntityWorld().getBlockState(entity2.getBlockPos());
         BlockState state3 = entity2.getEntityWorld().getBlockState(entity2.getVelocityAffectingPos());
         if (state2.isOf(Blocks.SOUL_SAND) || state2.getBlock().getVelocityMultiplier() == 1.0F && state3.isOf(Blocks.SOUL_SAND)) {
            callbackInfoReturnable.setReturnValue(1.0F);
         }
      }
   }
}
