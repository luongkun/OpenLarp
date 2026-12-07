package com.larpclient.module;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

public interface RotationEngine {
   RotationAngles rotate(RotationAngles var1, RotationAngles var2, LivingEntity var3, boolean var4, boolean var5);

   default int ticksToReach(RotationAngles rotationAngles, RotationAngles rotationAngles2) {
      if (rotationAngles != null && rotationAngles2 != null) {
         float f = Math.abs(RotationMath.quantize(rotationAngles.yaw, rotationAngles2.yaw));
         float f2 = Math.abs(rotationAngles2.pitch - rotationAngles.pitch);
         float f3 = Math.max(1.0F, this.yawSpeed());
         float f4 = Math.max(1.0F, this.pitchSpeed());
         return MathHelper.clamp((int)Math.ceil(Math.max(f / f3, f2 / f4)), 0, 8);
      } else {
         return 0;
      }
   }

   default float yawSpeed() {
      return 30.0F;
   }

   default float pitchSpeed() {
      return 18.0F;
   }

   default void reset() {
   }

   default void targetChanged(LivingEntity living) {
   }
}
