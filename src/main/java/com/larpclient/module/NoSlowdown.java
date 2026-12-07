package com.larpclient.module;

import java.util.Set;

public class NoSlowdown extends Module {
   private final BooleanSetting items = this.addSetting(new BooleanSetting("Items", "No item use slowdown", true));
   private final BooleanSetting webs = this.addSetting(new BooleanSetting("Webs", "No cobweb slowdown", true));
   private final BooleanSetting soulSand = this.addSetting(new BooleanSetting("Soul Sand", "No soul sand slowdown", true));
   private static NoSlowdown noSlowdown;

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   public NoSlowdown() {
      super("NoSlowdown", "Reduce item and block slowdown", Category.MOVEMENT, -1);
      noSlowdown = this;
   }

   public static NoSlowdown getNoSlowdown() {
      return noSlowdown;
   }

   public boolean affectsItems() {
      return this.isEnabled() ? this.isRuntimeActive() && this.items.getValue() : false;
   }

   public boolean affectsWebs() {
      return this.isEnabled() ? this.isRuntimeActive() && this.webs.getValue() : false;
   }

   public boolean affectsSoulSand() {
      return this.isEnabled() ? this.isRuntimeActive() && this.soulSand.getValue() : false;
   }
}
