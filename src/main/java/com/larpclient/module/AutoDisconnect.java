package com.larpclient.module;

import net.minecraft.text.Text;

public class AutoDisconnect extends Module {
   private final NumberSetting health = this.addSetting(new NumberSetting("Health", "Disconnect below health", 4.0, 1.0, 20.0, 0.5));

   public AutoDisconnect() {
      super("AutoDisconnect", "Disconnect at low health", Category.PLAYER, -1);
   }

   @Override
   public void onTick() {
      double d;
      float f;
      if (this.isInGame()
         && ((d = mc.player.getHealth() - this.health.getValue()) == 0.0 ? 0 : (d < 0.0 ? -1 : 1)) <= 0
         && ((f = mc.player.getHealth() - 0.0F) == 0.0F ? 0 : (f < 0.0F ? -1 : 1)) > 0) {
         mc.player.networkHandler.getConnection().disconnect(Text.literal("LarpClient AutoDisconnect - Health too low!"));
         this.disable();
      }
   }
}
