package com.larpclient;

import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;

public final class ToolSelector {
   public static ToolSelector.ToolScore score(ItemStack stack, BlockState state, boolean flag2) {
      double d = stack.getMiningSpeedMultiplier(state);
      if (d > 1.0) {
         for (RegistryEntry registryEntry : stack.getEnchantments().getEnchantments()) {
            if (registryEntry.matchesKey(Enchantments.EFFICIENCY)) {
               int i = stack.getEnchantments().getLevel(registryEntry);
               d += (double)i * i + 1.0;
            }
         }
      }

      int i2 = flag2 && stack.isDamageable() && stack.getMaxDamage() - stack.getDamage() <= 1 ? 0 : 1;
      return new ToolSelector.ToolScore(d, !state.isToolRequired() || stack.isSuitableFor(state), i2 != 0);
   }

   public static int bestSlot(List<ToolSelector.ToolScore> list, int i3) {
      int i4 = i3;

      for (int i5 = 0; i5 < list.size(); i5++) {
         ToolSelector.ToolScore toolScore = list.get(i5);
         ToolSelector.ToolScore toolScore2 = list.get(i4);
         if (toolScore.usable() && (!toolScore2.usable() || toolScore.harvest() && !toolScore2.harvest() || toolScore.harvest() == toolScore2.harvest() && toolScore.speed() > toolScore2.speed())) {
            i4 = i5;
         }
      }

      return i4;
   }

   private ToolSelector() {
   }

   public static final class SwapState {
      private int intValue = -1;
      private int intValue2 = -1;
      private boolean flag;

      public void reset() {
         this.intValue = this.intValue2 = -1;
         this.flag = true;
      }

      public int swapTo(int i6, int i7) {
         if (this.intValue2 >= 0 && i6 != this.intValue2) {
            this.reset();
         }

         if (!this.flag && i6 != i7) {
            if (this.intValue < 0) {
               this.intValue = i6;
            }

            this.intValue2 = i7;
            return i7;
         } else {
            return i6;
         }
      }

      public int restoreSlot(int i8, boolean flag3) {
         int i9 = flag3 && i8 == this.intValue2 && this.intValue >= 0 ? this.intValue : i8;
         this.intValue = this.intValue2 = -1;
         this.flag = false;
         return i9;
      }
   }

   public record ToolScore(double speed, boolean harvest, boolean usable) {
   }
}
