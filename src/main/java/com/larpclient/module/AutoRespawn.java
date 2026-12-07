package com.larpclient.module;

import com.larpclient.ClientLog;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;

public class AutoRespawn extends Module {
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;

   public AutoRespawn() {
      super("AutoRespawn", "Respawn automatically", Category.PLAYER, -1);
   }

   @Override
   protected boolean canActivateWhileDead() {
      return true;
   }

   @Override
   public void onEnable() {
      this.respawn();
      ClientLog.info("AutoRespawn", "Active; waiting for death or respawn confirmation");
   }

   @Override
   public void onDisable() {
      this.respawn();
   }

   @Override
   public void suspendForDisconnect() {
      this.respawn();
      super.suspendForDisconnect();
   }

   private void respawn() {
      if (!this.isInGame() || mc.player != this.clientPlayerEntity || mc.world != this.clientWorld || mc.player.isAlive()) {
         this.clientPlayerEntity = null;
         this.clientWorld = null;
      }
   }

   @Override
   public void onTick() {
      this.respawn();
      if (this.isInGame() && mc.player.isDead() && this.clientPlayerEntity == null) {
         this.clientPlayerEntity = mc.player;
         this.clientWorld = mc.world;
         mc.player.requestRespawn();
         mc.setScreen(null);
         ClientLog.info("AutoRespawn", "Requested respawn; waiting for server confirmation");
      }
   }
}
