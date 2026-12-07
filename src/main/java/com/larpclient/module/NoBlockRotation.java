package com.larpclient.module;

import com.larpclient.ClientLog;
import net.minecraft.client.MinecraftClient;

public final class NoBlockRotation extends Module {
   private static volatile NoBlockRotation noBlockRotation;
   public static final long LONG_VALUE = 42L;
   private static volatile boolean flag;

   public NoBlockRotation() {
      super("No Block Rotation", "Keep randomized block textures facing consistently", Category.RENDER, -1);
      noBlockRotation = this;
   }

   public static boolean isActive() {
      return noBlockRotation != null && noBlockRotation.isEnabled() ? flag : false;
   }

   @Override
   public void onEnable() {
      flag = true;
      this.reloadTerrain();
   }

   @Override
   public void onDisable() {
      flag = false;
      this.reloadTerrain();
   }

   private void reloadTerrain() {
      MinecraftClient client2 = getMc();
      if (client2 != null && client2.world != null && client2.worldRenderer != null) {
         client2.worldRenderer.reload();
         ClientLog.debug("Terrain", "No Block Rotation: {} uniform seed; rebuilding chunk models", flag ? "enabled" : "disabled");
      }
   }
}
