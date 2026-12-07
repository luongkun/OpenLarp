package com.larpclient.mixin;

import com.larpclient.FlameParticles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HeldItemRenderer.class})
public final class HeldItemRendererMixin {
   @Inject(
      method = {"renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At("HEAD")}
   )
   private void onRenderItem(
      LivingEntity living, ItemStack stack, ItemDisplayContext itemDisplayContext, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int i, CallbackInfo callbackInfo
   ) {
      if (living == MinecraftClient.getInstance().player && itemDisplayContext.isFirstPerson() && !stack.isEmpty()) {
         FlameParticles.render(itemDisplayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? Arm.LEFT : Arm.RIGHT, matrices, orderedRenderCommandQueue, true);
      }
   }

   @Inject(
      method = {"renderArmHoldingItem(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;IFFLnet/minecraft/util/Arm;)V"},
      at = {@At("RETURN")}
   )
   private void onRenderArmHoldingItem(MatrixStack matrices2, OrderedRenderCommandQueue orderedRenderCommandQueue2, int i2, float f, float f2, Arm arm, CallbackInfo callbackInfo2) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.player != null) {
         ItemStack stack2 = arm == client2.player.getMainArm() ? client2.player.getMainHandStack() : client2.player.getOffHandStack();
         FlameParticles.render(arm, matrices2, orderedRenderCommandQueue2, !stack2.isEmpty());
      }
   }

   @Inject(
      method = {"renderArm(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/util/Arm;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/util/math/MatrixStack;pop()V",
         shift = Shift.BEFORE
      )},
      require = 1,
      allow = 1
   )
   private void onRenderArm(MatrixStack matrices3, OrderedRenderCommandQueue orderedRenderCommandQueue3, int i3, Arm arm2, CallbackInfo callbackInfo3) {
      FlameParticles.render(arm2, matrices3, orderedRenderCommandQueue3, true);
   }
}
