package com.larpclient.module;

import com.larpclient.ClientLog;

public final class ItemPhysic extends Module {
   private static ItemPhysic itemPhysic;
   private final ModeSetting physics = this.addSetting(new ModeSetting("Physics", "Dropped-item presentation", "Normal", "Normal", "2D"));

   public ItemPhysic() {
      super("Item Physic", "Rest dropped items on the ground, float them in water and tumble them in the air", Category.VISUALS, -1);
      itemPhysic = this;
   }

   public static ItemPhysic getItemPhysic() {
      return itemPhysic;
   }

   public boolean isPhysics() {
      return this.physics.is("2D");
   }

   @Override
   public void onEnable() {
      ClientLog.info("ItemPhysic", "Dropped-item render choreography enabled; native physics retained");
   }
}
