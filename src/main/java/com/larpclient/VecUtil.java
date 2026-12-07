package com.larpclient;

import com.larpclient.module.AntiKnockback;
import com.larpclient.module.ModuleManager;
import net.minecraft.util.math.Vec3d;

public final class VecUtil {
   public static Vec3d scale(Vec3d vec, double d, double d2) {
      return new Vec3d(vec.x * d, vec.y * d2, vec.z * d);
   }

   public static Vec3d applyKnockback(Vec3d vec2, boolean flag) {
      LarpClient larpClient = LarpClient.getInstance();
      if (larpClient != null && larpClient.getModuleManager() != null) {
         ModuleManager moduleManager = larpClient.getModuleManager();
         AntiKnockback antiKnockback = moduleManager.get(AntiKnockback.class);
         return antiKnockback != null && antiKnockback.isRuntimeActive() ? scale(vec2, antiKnockback.horizontalScale(), antiKnockback.verticalScale()) : vec2;
      } else {
         return vec2;
      }
   }

   private VecUtil() {
   }
}
