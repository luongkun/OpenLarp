package com.larpclient.module;

import com.larpclient.ConsumeController;
import com.larpclient.ConsumeScheduler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.ItemStack;

public class AutoEat extends Module {
   private final NumberSetting hunger = this.addSetting(new NumberSetting("Hunger", "Eat below this hunger", 14.0, 1.0, 20.0, 1.0));

   public AutoEat() {
      super("AutoEat", "Automatically eat food", Category.PLAYER, -1);
   }

   @Override
   public void onTick() {
      double d;
      if (this.isInGame() && ((d = mc.player.getHungerManager().getFoodLevel() - this.hunger.getValue()) == 0.0 ? 0 : (d < 0.0 ? -1 : 1)) < 0) {
         int i = -1;
         int i2 = 0;

         for (int i3 = 0; i3 < 9; i3++) {
            ItemStack stack = mc.player.getInventory().getStack(i3);
            FoodComponent foodComponent = stack.get(DataComponentTypes.FOOD);
            if (!stack.isEmpty() && foodComponent != null && foodComponent.nutrition() > i2) {
               i2 = foodComponent.nutrition();
               i = i3;
            }
         }

         ConsumeScheduler.eat(ConsumeController.Owner.FOOD, i, arg -> arg.get(DataComponentTypes.FOOD) != null);
      } else {
         this.onDisable();
      }
   }

   @Override
   public void onDisable() {
      ConsumeScheduler.release(ConsumeController.Owner.FOOD);
   }
}
