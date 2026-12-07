package com.larpclient.mixin.fakespawner;

import com.larpclient.VisualInventory;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({InGameHud.class})
public abstract class InGameHudMixin {
   @WrapOperation(
      method = {"renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerInventory;getStack(I)Lnet/minecraft/item/ItemStack;"
      )}
   )
   private ItemStack wrapRenderHotbar(PlayerInventory playerInventory, int i, Operation<ItemStack> operation) {
      int i2 = VisualInventory.isActive() ? VisualInventory.mapSlot(i) : i;
      return i2 < 0 ? ItemStack.EMPTY : VisualInventory.displayStackFor(i2, (ItemStack)operation.call(new Object[]{playerInventory, i2}));
   }

   @WrapOperation(
      method = {"renderHotbar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerInventory;getSelectedSlot()I"
      )}
   )
   private int wrapRenderHotbar2(PlayerInventory playerInventory2, Operation<Integer> operation2) {
      return VisualInventory.realSlot((Integer)operation2.call(new Object[]{playerInventory2}));
   }
}
