package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ShopMenuMacro;
import java.util.List;
import java.util.Set;
import net.minecraft.text.Text;

public final class HomeMacro extends Module {
   private final NumberSetting homeSlot = this.addSetting(new NumberSetting("Home Slot", "Numbered home to delete and set again", 1.0, 1.0, 5.0, 1.0));
   private final BooleanSetting chatFeedback = this.addSetting(new BooleanSetting("Chat Feedback", "Confirm when the replacement command is sent", true));
   private Object y;
   private Object lock;
   private Object lock2;
   private final ShopMenuMacro.Backoff backoff = new ShopMenuMacro.Backoff();
   private int intValue;

   public HomeMacro() {
      super("Home Macro", "Delete a numbered home, then set it again after one second", Category.PLAYER, -1);
   }

   @Override
   public String getDisplayName() {
      return "Home Macro";
   }

   public List<Setting<?>> getHomeSlot() {
      return List.of(this.homeSlot, this.chatFeedback);
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      return this.backoff.isReady() ? "Replacing Home " + this.intValue : "";
   }

   @Override
   public void onEnable() {
      this.onDisable();
      if (this.isInGame() && mc.player.networkHandler != null) {
         this.y = mc.player;
         this.lock = mc.world;
         this.lock2 = mc.player.networkHandler;
         this.intValue = this.homeSlot.getValue().intValue();
         this.backoff.begin(this.intValue, System.nanoTime());
         mc.player.networkHandler.sendChatCommand("delhome " + this.intValue);
         ClientLog.debug("HomeMacro", "Delete sent for home {}; replacement waits one second", this.intValue);
      } else {
         this.disable();
      }
   }

   @Override
   public void onTick() {
      if (this.backoff.isReady()) {
         if (this.isInGame() && mc.player == this.y && mc.world == this.lock && mc.player.networkHandler == this.lock2 && mc.player.isAlive()) {
            int i = this.backoff.nextDelay(System.nanoTime());
            if (i != 0) {
               mc.player.networkHandler.sendChatCommand("sethome " + this.intValue);
               if (this.chatFeedback.getValue()) {
                  mc.getMessageHandler().onGameMessage(Text.literal("[LARP] Home " + this.intValue + " replacement command sent."), false);
               }

               ClientLog.debug("HomeMacro", "Replacement command sent for home {}", this.intValue);
               this.disable();
            }
         } else {
            ClientLog.debug("HomeMacro", "Replacement cancelled because the active session changed");
            this.disable();
         }
      }
   }

   @Override
   public void onDisable() {
      this.backoff.reset();
      this.intValue = 0;
      this.y = this.lock = this.lock2 = null;
   }
}
