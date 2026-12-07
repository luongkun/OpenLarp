package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import com.larpclient.FakeSpawnerTransaction;
import com.larpclient.VisualInventory;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({MinecraftClient.class})
public abstract class MinecraftClientMixin {
   @WrapOperation(
      method = {"handleInputEvents()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/option/KeyBinding;wasPressed()Z"
      )}
   )
   private boolean wrapHandleInputEvents(KeyBinding keyBinding, Operation<Boolean> operation) {
      boolean flag = (Boolean)operation.call(new Object[]{keyBinding});
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (flag && VisualInventory.isActive()) {
         FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
         boolean flag2 = fakeSpawnerController.isHiddenIndex(client2.player.getInventory().getSelectedSlot());
         if (keyBinding == client2.options.dropKey && flag2) {
            return false;
         } else {
            return keyBinding == client2.options.swapHandsKey && (flag2 || fakeSpawnerController.isHiddenIndex(40) || FakeSpawnerTransaction.isActive()) ? false : flag;
         }
      } else {
         return flag;
      }
   }

   @WrapOperation(
      method = {"handleInputEvents()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V"
      )}
   )
   private void wrapHandleInputEvents2(PlayerInventory playerInventory, int i, Operation<Void> operation2) {
      if (VisualInventory.isActive()) {
         VisualInventory.selectHotbar(i);
      } else {
         operation2.call(new Object[]{playerInventory, i});
      }
   }
}
