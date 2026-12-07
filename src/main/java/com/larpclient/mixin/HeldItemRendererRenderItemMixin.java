package com.larpclient.mixin;

import com.larpclient.BladeGeometry;
import com.larpclient.CosmeticSubmissionHandler;
import com.larpclient.ViewModelHandBounds;
import com.larpclient.WeaponTrailRenderer;
import com.larpclient.module.Animations;
import com.larpclient.module.ViewModel;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.SwingAnimationType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HeldItemRenderer.class})
public class HeldItemRendererRenderItemMixin {
   @Unique
   private float floatValue;
   @Unique
   private float floatValue2;
   @Unique
   private Hand hand = Hand.MAIN_HAND;

   @Inject(
      method = {"renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At("HEAD")}
   )
   private void onRenderItem2(
      LivingEntity living, ItemStack stack, ItemDisplayContext itemDisplayContext, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int i, CallbackInfo callbackInfo
   ) {
      matrices.push();
      if (itemDisplayContext.isFirstPerson() && living == MinecraftClient.getInstance().player) {
         ViewModel viewModel = ViewModel.getViewModel();
         if (viewModel != null && viewModel.isRuntimeActive()) {
            viewModel.applyRotation(matrices, this.hand, itemDisplayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
         }

         Animations animations = Animations.getAnimations();
         if (animations != null && !stack.isEmpty() && !stack.contains(DataComponentTypes.MAP_ID)) {
            animations.applySpin(matrices);
         }
      }
   }

   @Inject(
      method = {"renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At("RETURN")}
   )
   private void onRenderItem3(
      LivingEntity living2, ItemStack stack2, ItemDisplayContext itemDisplayContext2, MatrixStack matrices2, OrderedRenderCommandQueue orderedRenderCommandQueue2, int i2, CallbackInfo callbackInfo2
   ) {
      matrices2.pop();
   }

   @Redirect(
      method = {"renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/ItemRenderState;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;III)V"
      )}
   )
   private void redirectRenderItem(
      ItemRenderState itemRenderState,
      MatrixStack matrices3,
      OrderedRenderCommandQueue orderedRenderCommandQueue3,
      int i3,
      int i4,
      int i5,
      LivingEntity living3,
      ItemStack stack3,
      ItemDisplayContext itemDisplayContext3,
      MatrixStack matrices4,
      OrderedRenderCommandQueue orderedRenderCommandQueue4,
      int i6
   ) {
      OrderedRenderCommandQueue orderedRenderCommandQueue5 = itemDisplayContext3.isFirstPerson() && living3 == MinecraftClient.getInstance().player
         ? CosmeticSubmissionHandler.wrapCommandQueue(orderedRenderCommandQueue3)
         : orderedRenderCommandQueue3;
      if (itemDisplayContext3.isFirstPerson() && living3 == MinecraftClient.getInstance().player) {
         ViewModelHandBounds.trackItem(this.hand, itemDisplayContext3 == ItemDisplayContext.FIRST_PERSON_LEFT_HAND, matrices3, itemRenderState);
      }

      if (itemDisplayContext3.isFirstPerson() && living3 == MinecraftClient.getInstance().player) {
         WeaponTrailRenderer.wrapItemRender(itemRenderState, matrices3, orderedRenderCommandQueue5, orderedRenderCommandQueue3, stack3, itemDisplayContext3, this.hand, this.floatValue, this.floatValue2, i3, i4, i5);
      } else {
         itemRenderState.render(matrices3, orderedRenderCommandQueue5, i3, i4, i5);
      }
   }

   @Shadow
   private void swingArm(float f, MatrixStack matrices5, int i7, Arm arm) {
      throw new AssertionError("Mixin shadow");
   }

   @Shadow
   private void applyEquipOffset(MatrixStack matrices6, Arm arm2, float f2) {
      throw new AssertionError("Mixin shadow");
   }

   @Redirect(
      method = {"renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;swingArm(FLnet/minecraft/client/util/math/MatrixStack;ILnet/minecraft/util/Arm;)V",
         ordinal = 2
      )},
      require = 1,
      allow = 1
   )
   private void redirectRenderFirstPersonItem(HeldItemRenderer heldItemRenderer, float f3, MatrixStack matrices7, int i8, Arm arm3) {
      Animations animations2 = Animations.getAnimations();
      if (animations2 != null && animations2.isAnimated(arm3)) {
         animations2.applySwing(matrices7, arm3, f3);
      } else {
         this.swingArm(f3, matrices7, i8, arm3);
      }
   }

   @Redirect(
      method = {"renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V",
         ordinal = 4
      )},
      require = 1,
      allow = 1
   )
   private void redirectRenderFirstPersonItem2(
      HeldItemRenderer heldItemRenderer2,
      MatrixStack matrices8,
      Arm arm4,
      float f4,
      AbstractClientPlayerEntity abstractClientPlayerEntity,
      float f5,
      float f6,
      Hand hand2,
      float f7,
      ItemStack stack4,
      float f8,
      MatrixStack matrices9,
      OrderedRenderCommandQueue orderedRenderCommandQueue6,
      int i9
   ) {
      Animations animations3 = Animations.getAnimations();
      boolean flag = animations3 != null && animations3.isAnimated(arm4) && stack4.getSwingAnimation().type() == SwingAnimationType.WHACK;
      if (!flag) {
         this.applyEquipOffset(matrices8, arm4, f4);
      }
   }

   @Inject(
      method = {"renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderFirstPersonItem(
      AbstractClientPlayerEntity abstractClientPlayerEntity2,
      float f9,
      float f10,
      Hand hand3,
      float f11,
      ItemStack stack5,
      float f12,
      MatrixStack matrices10,
      OrderedRenderCommandQueue orderedRenderCommandQueue7,
      int i10,
      CallbackInfo callbackInfo3
   ) {
      this.hand = hand3;
      this.floatValue = f11;
      this.floatValue2 = f12;
      if (BladeGeometry.renderHeldItem(abstractClientPlayerEntity2, hand3, stack5, f11, f12, f9, matrices10, orderedRenderCommandQueue7, i10)) {
         callbackInfo3.cancel();
      } else {
         matrices10.push();
         ViewModel viewModel2 = ViewModel.getViewModel();
         if (viewModel2 != null && viewModel2.isRuntimeActive()) {
            boolean flag2 = hand3 == Hand.MAIN_HAND ? abstractClientPlayerEntity2.getMainArm() == Arm.LEFT : abstractClientPlayerEntity2.getMainArm() != Arm.LEFT;
            viewModel2.applyOffset(matrices10, hand3, flag2);
         }
      }
   }

   @Inject(
      method = {"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"},
      at = {@At("HEAD")}
   )
   private void onRenderItem(float f13, MatrixStack matrices11, OrderedRenderCommandQueue orderedRenderCommandQueue8, ClientPlayerEntity player2, int i11, CallbackInfo callbackInfo4) {
      ViewModelHandBounds.updateProjection();
   }

   @WrapOperation(
      method = {"renderArmHoldingItem(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;IFFLnet/minecraft/util/Arm;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/PlayerEntityRenderer;renderRightArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;Z)V"
      )},
      require = 1,
      allow = 1
   )
   private void wrapRenderArmHoldingItem(
      PlayerEntityRenderer playerEntityRenderer, MatrixStack matrices12, OrderedRenderCommandQueue orderedRenderCommandQueue9, int i12, Identifier id, boolean flag3, Operation<Void> operation
   ) {
      applyViewModel(matrices12, false);
      operation.call(new Object[]{playerEntityRenderer, matrices12, orderedRenderCommandQueue9, i12, id, flag3});
      ViewModelHandBounds.trackArm(Hand.MAIN_HAND, false, matrices12, ((net.minecraft.client.render.entity.model.PlayerEntityModel) playerEntityRenderer.getModel()).rightArm);
   }

   @WrapOperation(
      method = {"renderArmHoldingItem(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;IFFLnet/minecraft/util/Arm;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/PlayerEntityRenderer;renderLeftArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Identifier;Z)V"
      )},
      require = 1,
      allow = 1
   )
   private void wrapRenderArmHoldingItem2(
      PlayerEntityRenderer playerEntityRenderer2, MatrixStack matrices13, OrderedRenderCommandQueue orderedRenderCommandQueue10, int i13, Identifier id2, boolean flag4, Operation<Void> operation2
   ) {
      applyViewModel(matrices13, true);
      operation2.call(new Object[]{playerEntityRenderer2, matrices13, orderedRenderCommandQueue10, i13, id2, flag4});
      ViewModelHandBounds.trackArm(Hand.MAIN_HAND, true, matrices13, ((net.minecraft.client.render.entity.model.PlayerEntityModel) playerEntityRenderer2.getModel()).leftArm);
   }

   @Unique
   private static void applyViewModel(MatrixStack matrices14, boolean flag5) {
      ViewModel viewModel3 = ViewModel.getViewModel();
      if (viewModel3 != null && viewModel3.isRuntimeActive()) {
         viewModel3.applyTransform(matrices14, Hand.MAIN_HAND, flag5);
      }
   }

   @Inject(
      method = {"renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At("RETURN")}
   )
   private void onRenderFirstPersonItem2(
      AbstractClientPlayerEntity abstractClientPlayerEntity3,
      float f14,
      float f15,
      Hand hand4,
      float f16,
      ItemStack stack6,
      float f17,
      MatrixStack matrices15,
      OrderedRenderCommandQueue orderedRenderCommandQueue11,
      int i14,
      CallbackInfo callbackInfo5
   ) {
      matrices15.pop();
   }
}
