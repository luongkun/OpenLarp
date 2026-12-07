package com.larpclient.module;

import com.larpclient.InputUtil;
import java.util.Set;
import net.minecraft.util.math.Vec3d;

public final class AirStuck extends Module {
   private static AirStuck airStuck;

   public AirStuck() {
      super("AirStuck", "Hold your position", Category.MOVEMENT, -1);
      airStuck = this;
   }

   public static AirStuck getAirStuck() {
      return airStuck;
   }

   public boolean isFrozen() {
      return this.isEnabled() ? this.isRuntimeActive() && this.isInGame() && InputUtil.canControl() && !mc.player.hasVehicle() : false;
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.CONSTRAINT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onTick() {
      if (this.isFrozen()) {
         mc.player.setVelocity(Vec3d.ZERO);
      }
   }

   @Override
   public String getStatus() {
      return this.isFrozen() ? "Holding" : "";
   }
}
