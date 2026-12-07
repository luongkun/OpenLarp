package com.larpclient.module;

import java.util.Set;
import java.util.UUID;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;

public class NoFall extends Module {
   private static NoFall noFall;
   private volatile int intValue;

   public NoFall() {
      super("NoFall", "Try to reduce fall damage", Category.MOVEMENT, -1);
      noFall = this;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   public static boolean shouldPrevent(boolean flag) {
      if (noFall != null && noFall.isEnabled()) {
         ClientPlayerEntity player2 = getMc().player;
         return flag
            || noFall != null
               && noFall.isRuntimeActive()
               && player2 != null
               && player2.isAlive()
               && player2.fallDistance > 2.0
               && player2.getVelocity().y < 0.0
               && !player2.isGliding()
               && !player2.getAbilities().flying
               && !player2.hasVehicle()
               && !player2.isTouchingWater()
               && !player2.isInLava();
      } else {
         return flag;
      }
   }

   @Override
   public String getStatus() {
      return this.isRuntimeActive() ? "Fall protection active" : "Inactive";
   }

   @Override
   public void onEnable() {
      this.intValue++;
   }

   @Override
   public void onDisable() {
      this.intValue++;
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         IntegratedServer integratedServer = mc.getServer();
         if (integratedServer != null) {
            UUID uuid = mc.player.getUuid();
            int i = this.intValue;
            integratedServer.execute(() -> {
               ServerPlayerEntity serverPlayerEntity = integratedServer.getPlayerManager().getPlayer(uuid);
               if (this.intValue == i && serverPlayerEntity != null && serverPlayerEntity.isAlive()) {
                  serverPlayerEntity.fallDistance = 0.0;
               }
            });
         }
      }
   }
}
