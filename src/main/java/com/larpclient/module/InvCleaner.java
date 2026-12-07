package com.larpclient.module;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class InvCleaner extends Module {
   private final BooleanSetting dirt = this.addSetting(new BooleanSetting("Dirt", "Drop dirt blocks", true));
   private final BooleanSetting cobble = this.addSetting(new BooleanSetting("Cobble", "Drop cobblestone", true));
   private final BooleanSetting gravel = this.addSetting(new BooleanSetting("Gravel", "Drop gravel", true));
   private final BooleanSetting seeds = this.addSetting(new BooleanSetting("Seeds", "Drop seeds", true));
   private final BooleanSetting rottenFlesh = this.addSetting(new BooleanSetting("Rotten Flesh", "Drop rotten flesh", true));
   private int intValue = 0;

   public InvCleaner() {
      super("InvCleaner", "Automatically drop junk items", Category.PLAYER, -1);
   }

   @Override
   public void onTick() {
      if (this.isInGame() && mc.currentScreen == null) {
         if (this.intValue > 0) {
            this.intValue--;
         } else {
            for (int i = 0; i < 36; i++) {
               ItemStack stack = mc.player.getInventory().getStack(i);
               if (!stack.isEmpty() && this.isJunk(stack)) {
                  int i2 = i < 9 ? i + 36 : i;
                  mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i2, 1, SlotActionType.THROW, mc.player);
                  this.intValue = 3;
                  return;
               }
            }
         }
      }
   }

   private boolean isJunk(ItemStack stack2) {
      Item item2 = stack2.getItem();
      if (!this.dirt.getValue() || item2 != Items.DIRT && item2 != Items.COARSE_DIRT) {
         if (this.cobble.getValue() && item2 == Items.COBBLESTONE) {
            return true;
         } else if (!this.gravel.getValue() || item2 != Items.GRAVEL && item2 != Items.FLINT) {
            return !this.seeds.getValue()
                  || item2 != Items.WHEAT_SEEDS && item2 != Items.BEETROOT_SEEDS && item2 != Items.MELON_SEEDS && item2 != Items.PUMPKIN_SEEDS
               ? this.rottenFlesh.getValue() && item2 == Items.ROTTEN_FLESH
               : true;
         } else {
            return true;
         }
      } else {
         return true;
      }
   }
}
