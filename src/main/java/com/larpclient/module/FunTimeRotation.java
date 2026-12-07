package com.larpclient.module;

import java.security.SecureRandom;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

public final class FunTimeRotation implements RotationEngine {
   private final SecureRandom secureRandom = new SecureRandom();
   private float floatValue;
   private float floatValue2;
   private float floatValue3 = 0.0F;
   private float floatValue4 = 0.0F;

   @Override
   public RotationAngles rotate(RotationAngles rotationAngles, RotationAngles rotationAngles2, LivingEntity living, boolean flag, boolean flag2) {
      if (rotationAngles != null && rotationAngles2 != null) {
         this.floatValue += 0.065F;
         this.floatValue2 += 0.045F;
         float f = (float)(Math.sin(this.floatValue) * 0.8F + Math.cos(this.floatValue * 0.5) * 0.4F);
         float f2 = (float)(Math.cos(this.floatValue2) * 0.5);
         float f3 = RotationMath.snap(rotationAngles.yaw, rotationAngles2.yaw + f);
         float f4 = MathHelper.clamp(rotationAngles2.pitch + f2, -90.0F, 90.0F);
         float f5 = f3 - rotationAngles.yaw;
         float f6 = f4 - rotationAngles.pitch;
         float f7 = (float)Math.hypot(f5, f6);
         float f8 = flag2 ? this.randomRange(40.0F, 60.0F) : this.randomRange(55.0F, 85.0F);
         float f9 = flag2 ? this.randomRange(25.0F, 40.0F) : this.randomRange(35.0F, 55.0F);
         this.floatValue3 = MathHelper.lerp(0.3F, this.floatValue3, f8);
         this.floatValue4 = MathHelper.lerp(0.3F, this.floatValue4, f9);
         float f10 = MathHelper.clamp(f5, -this.floatValue3, this.floatValue3);
         float f11 = MathHelper.clamp(f6, -this.floatValue4, this.floatValue4);
         if (f7 < 6.0F) {
            float f12 = Math.max(0.4F, f7 / 6.0F);
            f10 *= f12;
            f11 *= f12;
         }

         return new RotationAngles(rotationAngles.yaw + f10, MathHelper.clamp(rotationAngles.pitch + f11, -90.0F, 90.0F));
      } else {
         return rotationAngles != null ? rotationAngles : rotationAngles2;
      }
   }

   private float randomRange(float f13, float f14) {
      return f13 + this.secureRandom.nextFloat() * (f14 - f13);
   }

   @Override
   public void reset() {
      this.floatValue = this.floatValue2 = this.floatValue3 = this.floatValue4 = 0.0F;
   }
}
