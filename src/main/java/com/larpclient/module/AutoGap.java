package com.larpclient.module;

import com.larpclient.ConsumeController;
import com.larpclient.ConsumeScheduler;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class AutoGap extends Module {
   private final NumberSetting health = this.addSetting(new NumberSetting("Health", "Eat below this HP", 14.0, 2.0, 20.0, 1.0));
   private final BooleanSetting goldenApple = this.addSetting(new BooleanSetting("Golden Apple", "Use golden apples", true));
   private final BooleanSetting enchanted = this.addSetting(new BooleanSetting("Enchanted", "Use enchanted golden apples", true));

   public AutoGap() {
      super("AutoGap", "Automatically eat golden apples", Category.PLAYER, -1);
   }

   @Override
   public void onTick() {
      double d;
      if (this.isInGame() && ((d = mc.player.getHealth() - this.health.getValue()) == 0.0 ? 0 : (d < 0.0 ? -1 : 1)) <= 0) {
         int i = this.enchanted.getValue() ? this.countOf(Items.ENCHANTED_GOLDEN_APPLE) : -1;
         if (i == -1 && this.goldenApple.getValue()) {
            i = this.countOf(Items.GOLDEN_APPLE);
         }

         ConsumeScheduler.eat(
            ConsumeController.Owner.GOLDEN_APPLE,
            i,
            arg -> this.goldenApple.getValue() && arg.isOf(Items.GOLDEN_APPLE) || this.enchanted.getValue() && arg.isOf(Items.ENCHANTED_GOLDEN_APPLE)
         );
      } else {
         this.onDisable();
      }
   }

   @Override
   public void onDisable() {
      ConsumeScheduler.release(ConsumeController.Owner.GOLDEN_APPLE);
   }

   private int countOf(Item item2) {
      for (int i2 = 0; i2 < 9; i2++) {
         if (mc.player.getInventory().getStack(i2).isOf(item2)) {
            return i2;
         }
      }

      return -1;
   }
}
