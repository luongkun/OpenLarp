package com.larpclient.mixin.fakespawner;

import com.larpclient.VisualInventory;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Mouse;
import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Mouse.class})
public abstract class MouseMixin {
   @WrapOperation(
      method = {"onMouseScroll(JDD)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V"
      )}
   )
   private void wrapOnMouseScroll(PlayerInventory playerInventory, int i, Operation<Void> operation) {
      if (VisualInventory.isActive()) {
         VisualInventory.selectHotbar(i);
      } else {
         operation.call(new Object[]{playerInventory, i});
      }
   }

   @WrapOperation(
      method = {"onMouseScroll(JDD)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerInventory;getSelectedSlot()I"
      )}
   )
   private int wrapOnMouseScroll2(PlayerInventory playerInventory2, Operation<Integer> operation2) {
      return VisualInventory.realSlot((Integer)operation2.call(new Object[]{playerInventory2}));
   }
}
