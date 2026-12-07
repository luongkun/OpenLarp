package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.mixin.ClientPlayerInteractionManagerAccessor;
import java.util.Set;

public final class NoBreakDelay extends Module {
   public NoBreakDelay() {
      super("No Break Delay", "Remove the delay between breaking blocks", Category.PLAYER, -1);
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      return this.isEnabled() ? "Ready immediately" : "";
   }

   @Override
   public void onEnable() {
      ClientLog.debug("NoBreakDelay", "Enabled; the native post-break delay is cleared each tick");
   }

   @Override
   public void onTick() {
      if (mc.interactionManager instanceof ClientPlayerInteractionManagerAccessor clientPlayerInteractionManagerAccessor && clientPlayerInteractionManagerAccessor.larpDestroyDelay() > 0) {
         clientPlayerInteractionManagerAccessor.larpDestroyDelay(0);
      }
   }
}
