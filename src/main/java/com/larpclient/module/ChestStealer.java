package com.larpclient.module;

import com.larpclient.ClientLog;
import java.util.BitSet;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public class ChestStealer extends Module {
   private final NumberSetting delay = this.addSetting(new NumberSetting("Delay", "Ticks between items", 2.0, 0.0, 10.0, 1.0));
   private int x;
   private GenericContainerScreenHandler z;
   private ItemStack[] itemStacks;
   private final BitSet bitSet = new BitSet();
   private boolean flag;

   public ChestStealer() {
      super("ChestStealer", "Automatically loot chests", Category.PLAYER, -1);
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   private void reset() {
      this.x = 0;
      this.z = null;
      this.itemStacks = null;
      this.bitSet.clear();
      this.flag = false;
   }

   private void steal(GenericContainerScreenHandler genericContainerScreenHandler) {
      if (genericContainerScreenHandler != this.z) {
         this.reset();
         this.z = genericContainerScreenHandler;
      }

      int i = this.itemStacks != null && this.itemStacks.length == genericContainerScreenHandler.slots.size() ? 0 : 1;
      if (i == 0) {
         for (int i2 = 0; i2 < this.itemStacks.length; i2++) {
            if (!ItemStack.areEqual(this.itemStacks[i2], genericContainerScreenHandler.getSlot(i2).getStack())) {
               i = 1;
               break;
            }
         }
      }

      if (i != 0) {
         this.itemStacks = new ItemStack[genericContainerScreenHandler.slots.size()];

         for (int i3 = 0; i3 < this.itemStacks.length; i3++) {
            this.itemStacks[i3] = genericContainerScreenHandler.getSlot(i3).getStack().copy();
         }

         this.bitSet.clear();
         this.flag = false;
      }
   }

   private boolean hasRoom(GenericContainerScreenHandler genericContainerScreenHandler2, ItemStack stack, int i4) {
      for (int i5 = i4; i5 < genericContainerScreenHandler2.slots.size(); i5++) {
         Slot slot2 = genericContainerScreenHandler2.getSlot(i5);
         ItemStack stack2 = slot2.getStack();
         if (stack2.isEmpty()) {
            if (slot2.canInsert(stack) && slot2.getMaxItemCount(stack) > 0) {
               return true;
            }
         } else if (stack.isStackable() && ItemStack.areItemsAndComponentsEqual(stack, stack2) && stack2.getCount() < slot2.getMaxItemCount(stack2)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onTick() {
      if (!(this.isInGame() && mc.player.currentScreenHandler instanceof GenericContainerScreenHandler genericContainerScreenHandler3)) {
         this.reset();
      } else if (AutoSell.isSellMenuOpen(genericContainerScreenHandler3)) {
         this.reset();
      } else {
         this.steal(genericContainerScreenHandler3);
         if (this.x > 0) {
            this.x--;
         } else if (mc.interactionManager != null) {
            int i7 = genericContainerScreenHandler3.getRows() * 9;
            byte b = 0;

            for (int i6 = 0; i6 < i7; i6++) {
               Slot slot3 = genericContainerScreenHandler3.getSlot(i6);
               ItemStack stack3 = slot3.getStack();
               if (!stack3.isEmpty()) {
                  b = 1;
                  if (!this.bitSet.get(i6) && slot3.canTakeItems(mc.player) && this.hasRoom(genericContainerScreenHandler3, stack3, i7)) {
                     this.bitSet.set(i6);
                     mc.interactionManager.clickSlot(genericContainerScreenHandler3.syncId, i6, 0, SlotActionType.QUICK_MOVE, mc.player);
                     this.x = this.delay.getValue().intValue();
                     return;
                  }
               }
            }

            if (b == 0) {
               mc.player.closeHandledScreen();
               this.reset();
            } else if (!this.flag) {
               this.flag = true;
               ClientLog.debug("ChestStealer", "Waiting for inventory capacity or container update");
            }
         }
      }
   }
}
