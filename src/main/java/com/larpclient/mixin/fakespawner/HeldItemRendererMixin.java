package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HeldItemRenderer.class})
public abstract class HeldItemRendererMixin {
   @Shadow
   private ItemStack mainHand;
   @Shadow
   private ItemStack offHand;

   @Inject(
      method = {"resetEquipProgress(Lnet/minecraft/util/Hand;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onResetEquipProgress(Hand hand, CallbackInfo callbackInfo) {
      if (FakeSpawnerController.getInstance().isHoldingFake(hand)) {
         ClientPlayerEntity player2 = MinecraftClient.getInstance().player;
         if (hand == Hand.MAIN_HAND) {
            this.mainHand = player2.getMainHandStack();
         } else {
            this.offHand = player2.getOffHandStack();
         }

         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"updateHeldItems()V"},
      at = {@At("HEAD")}
   )
   private void onUpdateHeldItems(CallbackInfo callbackInfo2) {
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      ClientPlayerEntity player3 = MinecraftClient.getInstance().player;
      if (fakeSpawnerController.isHoldingFake(Hand.MAIN_HAND)) {
         this.mainHand = player3.getMainHandStack();
      }

      if (fakeSpawnerController.isHoldingFake(Hand.OFF_HAND)) {
         this.offHand = player3.getOffHandStack();
      }
   }
}
