package com.larpclient.mixin.fakespawner;

import com.larpclient.ChatMessages;
import com.larpclient.ClientLog;
import com.larpclient.FakeSpawnerController;
import com.larpclient.VisualInventory;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({CreativeInventoryScreen.class})
public abstract class CreativeInventoryScreenMixin {
   @Shadow
   private Slot deleteItemSlot;

   @WrapMethod(
      method = {"onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V"}
   )
   private void wrapMethodOnMouseClick(Slot slot2, int i, int i2, SlotActionType slotActionType, Operation<Void> operation) {
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      if (!VisualInventory.isActive()) {
         operation.call(new Object[]{slot2, i, i2, slotActionType});
      } else if (!VisualInventory.isLocked()) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         Slot slot3 = VisualInventory.unwrapCreative(slot2);
         if (slot3 != null && !(slot3 instanceof VisualInventory.SlotImpl) && slot3.inventory == client2.player.getInventory()) {
            for (Slot slot4 : client2.player.playerScreenHandler.slots) {
               if (slot4.inventory == slot3.inventory && slot4.getIndex() == slot3.getIndex()) {
                  slot3 = slot4;
                  break;
               }
            }
         }

         boolean flag = false;
         int i3 = slotActionType == SlotActionType.SWAP && slot3 instanceof VisualInventory.SlotImpl && i2 >= 0 && i2 < 9 ? VisualInventory.mapSlot(i2) : i2;
         if (slot2 == this.deleteItemSlot && slotActionType == SlotActionType.QUICK_MOVE) {
            for (Slot slot5 : client2.player.playerScreenHandler.slots) {
               if (!fakeSpawnerController.interceptHandlerClick(client2.player.playerScreenHandler, slot5.id, i2, slotActionType)) {
                  flag = true;
                  break;
               }
            }
         }

         if (slotActionType != SlotActionType.PICKUP || !fakeSpawnerController.interceptPickup(client2.player.playerScreenHandler, slot3, i2)) {
            if (!flag
               && !VisualInventory.isHiddenSlot(slot3)
               && (
                  slot3 == null
                     || slot3.inventory != client2.player.getInventory()
                     || fakeSpawnerController.interceptHandlerClick(client2.player.playerScreenHandler, slot3.id, i3, slotActionType)
               )
               && (slotActionType != SlotActionType.PICKUP_ALL || !fakeSpawnerController.isHiddenStack(client2.player.playerScreenHandler.getCursorStack()))) {
               if (slotActionType == SlotActionType.SWAP && i2 >= 0 && i2 < 9 && slot3 instanceof VisualInventory.SlotImpl) {
                  VisualInventory.swapToHotbar(client2.player.playerScreenHandler, slot3, i2);
               } else {
                  VisualInventory.onSlotClick(slot3);
                  fakeSpawnerController.runVisual(() -> operation.call(new Object[]{slot2, i, i2, slotActionType}));
               }
            } else {
               ClientLog.debug(
                  "FakeSpawner",
                  "Creative input blocked type={} nativeSlot={} physical={} clearReserved={}",
                  slotActionType,
                  slot3 == null ? -1 : slot3.id,
                  slot3 == null ? -1 : slot3.getIndex(),
                  flag
               );
               ChatMessages.show(Text.literal("This slot is reserved or awaiting real items. Move an available stack instead."), true);
            }
         }
      }
   }
}
