package com.larpclient.module;

import java.security.SecureRandom;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

public final class MatrixRotation implements RotationEngine {
   private final SecureRandom secureRandom = new SecureRandom();
   private float floatValue = 0.0F;
   private float floatValue2 = 0.0F;

   @Override
   public RotationAngles rotate(RotationAngles rotationAngles, RotationAngles rotationAngles2, LivingEntity living, boolean flag, boolean flag2) {
      if (rotationAngles != null && rotationAngles2 != null) {
         float f = RotationMath.quantize(rotationAngles.yaw, rotationAngles2.yaw);
         float f2 = rotationAngles2.pitch - rotationAngles.pitch;
         float f3 = (float)Math.hypot(f, f2);
         float f4;
         if (!flag2) {
            f4 = this.randomRange(45.0F, 65.0F);
         } else if (flag) {
            f4 = this.randomRange(35.0F, 50.0F);
         } else {
            f4 = this.randomRange(28.0F, 42.0F);
         }

         this.floatValue = MathHelper.lerp(0.35F, this.floatValue, f4);
         this.floatValue2 = MathHelper.lerp(0.3F, this.floatValue2, f4 * 0.75F);
         float f5 = MathHelper.clamp(f, -this.floatValue, this.floatValue);
         float f6 = MathHelper.clamp(f2, -this.floatValue2, this.floatValue2);
         if (f3 < 8.0F) {
            float f7 = Math.max(0.45F, f3 / 8.0F);
            f5 *= f7;
            f6 *= f7;
         }

         return new RotationAngles(rotationAngles.yaw + f5, MathHelper.clamp(rotationAngles.pitch + f6, -90.0F, 90.0F));
      } else {
         return rotationAngles != null ? rotationAngles : rotationAngles2;
      }
   }

   private float randomRange(float f8, float f9) {
      return f8 + this.secureRandom.nextFloat() * (f9 - f8);
   }

   @Override
   public void reset() {
      this.floatValue = 0.0F;
      this.floatValue2 = 0.0F;
   }
}
