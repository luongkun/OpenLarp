package com.larpclient.module;

import java.security.SecureRandom;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

public final class SlothRotation implements RotationEngine {
   private final SecureRandom secureRandom = new SecureRandom();
   private int intValue;
   private int intValue2;
   private float floatValue;
   private float floatValue2;

   @Override
   public RotationAngles rotate(RotationAngles rotationAngles, RotationAngles rotationAngles2, LivingEntity living, boolean flag, boolean flag2) {
      this.intValue++;
      this.intValue2++;
      float f = RotationMath.quantize(rotationAngles.yaw, rotationAngles2.yaw);
      float f2 = rotationAngles2.pitch - rotationAngles.pitch;
      if (this.intValue % 5 == 0) {
         float f3 = flag2 ? this.randomRange(-1.0F, 1.0F) : this.randomRange(-3.0F, 3.0F);
         float f4 = flag2 ? this.randomRange(-0.5F, 0.5F) : this.randomRange(-1.5F, 1.5F);
         if (Math.abs(f) < 8.0F && Math.abs(f2) < 6.0F) {
            f3 *= 0.2F;
            f4 *= 0.2F;
         }

         float f5 = this.intValue2 > 20 ? 0.45F : 0.25F;
         this.floatValue = MathHelper.lerp(f5, this.floatValue, f3);
         this.floatValue2 = MathHelper.lerp(f5, this.floatValue2, f4);
      }

      float f7 = flag ? this.randomRange(80.0F, 130.0F) : this.randomRange(50.0F, 80.0F);
      float f8 = flag ? this.randomRange(50.0F, 80.0F) : this.randomRange(30.0F, 50.0F);
      float f9 = MathHelper.clamp(f + this.floatValue, -f7, f7);
      float f6 = MathHelper.clamp(f2 + this.floatValue2, -f8, f8);
      return new RotationAngles(rotationAngles.yaw + f9, MathHelper.clamp(rotationAngles.pitch + f6, -90.0F, 90.0F));
   }

   private float randomRange(float f10, float f11) {
      return f10 + this.secureRandom.nextFloat() * (f11 - f10);
   }

   @Override
   public void reset() {
      this.intValue = 0;
      this.intValue2 = 0;
      this.floatValue = 0.0F;
      this.floatValue2 = 0.0F;
   }

   @Override
   public void targetChanged(LivingEntity living2) {
      this.intValue2 = 0;
   }
}
