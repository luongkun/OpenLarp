package com.larpclient.mixin;

import com.larpclient.GroundedStateAccess;
import com.larpclient.NametagPose;
import com.larpclient.module.ItemPhysic;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemEntityRenderer.class})
public abstract class ItemEntityRendererMixin {
   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderState(ItemEntity itemEntity, ItemEntityRenderState itemEntityRenderState, float f, CallbackInfo callbackInfo) {
      ((GroundedStateAccess)itemEntityRenderState).larp$setGrounded(itemEntity.isOnGround());
      ((GroundedStateAccess)itemEntityRenderState).larp$setFloating(!itemEntity.isOnGround() && itemEntity.isTouchingWater());
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/ItemEntityRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/ItemStackEntityRenderState;Lnet/minecraft/util/math/random/Random;Lnet/minecraft/util/math/Box;)V"
      )}
   )
   private void onRender(ItemEntityRenderState itemEntityRenderState2, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, CameraRenderState cameraRenderState, CallbackInfo callbackInfo2) {
      ItemPhysic itemPhysic = ItemPhysic.getItemPhysic();
      if (itemPhysic != null && itemPhysic.isRuntimeActive()) {
         Box box = itemEntityRenderState2.itemRenderState.getModelBoundingBox();
         float f2 = (float)Math.sin(itemEntityRenderState2.age / 10.0F + itemEntityRenderState2.uniqueOffset) * 0.1F + 0.1F;
         float f3 = -((float)box.minY) + 0.0625F;
         float f4 = ItemEntity.getRotation(itemEntityRenderState2.age, itemEntityRenderState2.uniqueOffset);
         matrices.multiply(RotationAxis.POSITIVE_Y.rotation(-f4));
         matrices.translate(0.0F, -f2 - f3, 0.0F);
         GroundedStateAccess groundedStateAccess = (GroundedStateAccess)itemEntityRenderState2;
         NametagPose.Pose pose2 = NametagPose.pose(
            groundedStateAccess.larp$isGrounded(), groundedStateAccess.larp$isFloating(), itemPhysic.isPhysics(), itemEntityRenderState2.age, itemEntityRenderState2.uniqueOffset, box.minY, box.minZ, box.maxZ
         );
         matrices.translate(0.0, pose2.height(), 0.0);
         if (pose2.billboard()) {
            matrices.multiply(cameraRenderState.orientation);
            matrices.scale(1.1F, 1.1F, 1.0F);
         } else {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation((float)pose2.yaw()));
            matrices.multiply(RotationAxis.POSITIVE_X.rotation((float)pose2.pitch()));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotation((float)pose2.roll()));
         }
      }
   }

   @Mixin({ItemEntityRenderState.class})
   public abstract static class qe256507c28a034f1 implements GroundedStateAccess {
      @Unique
      private boolean flag;
      @Unique
      private boolean flag2;

      @Override
      public void larp$setGrounded(boolean flag3) {
         this.flag = flag3;
      }

      @Override
      public boolean larp$isGrounded() {
         return this.flag;
      }

      @Override
      public void larp$setFloating(boolean flag4) {
         this.flag2 = flag4;
      }

      @Override
      public boolean larp$isFloating() {
         return this.flag2;
      }
   }
}
