package com.larpclient;

import com.larpclient.module.Aura;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public final class ControlCategory {
   public static LivingEntity currentTarget(String text) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      LivingEntity living = null;
      if (text.equals("Auto") || text.equals("Aura")) {
         Aura aura = Aura.getAura();
         if (aura != null) {
            living = aura.getLivingEntity();
         }
      }

      if (living == null && (text.equals("Auto") || text.equals("Combat"))) {
         living = SharedRenderEffects.getLivingEntity();
      }

      if (living == null
         && (text.equals("Auto") || text.equals("Crosshair"))
         && client2.crosshairTarget instanceof EntityHitResult entityHitResult
         && entityHitResult.getEntity() instanceof LivingEntity living2) {
         living = living2;
      }

      return living != null && living.isAlive() && living.getEntityWorld() == client2.world && client2.player != null && living.squaredDistanceTo(client2.player) < 4096.0
         ? living
         : null;
   }
}
