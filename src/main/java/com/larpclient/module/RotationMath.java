package com.larpclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RotationMath {
   private RotationMath() {
   }

   public static float gcd() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2 != null && client2.options != null && client2.options.getMouseSensitivity() != null) {
         double d = client2.options.getMouseSensitivity().getValue();
         double d2 = d * 0.6F + 0.2F;
         return (float)(d2 * d2 * d2 * 1.2F);
      } else {
         return 0.00405F;
      }
   }

   public static float quantize(float f, float f2) {
      float f3 = f2 - f;

      while (f3 > 180.0F) {
         f3 -= 360.0F;
      }

      while (f3 < -180.0F) {
         f3 += 360.0F;
      }

      return f3;
   }

   public static float snap(float f4, float f5) {
      return f4 + quantize(f4, f5);
   }

   public static RotationAngles anglesTo(Vec3d vec) {
      ClientPlayerEntity player2 = MinecraftClient.getInstance().player;
      double d3 = vec.x - player2.getX();
      double d4 = vec.y - (player2.getY() + player2.getEyeHeight(player2.getPose()));
      double d5 = vec.z - player2.getZ();
      double d6 = Math.sqrt(d3 * d3 + d5 * d5);
      float f6 = (float)Math.toDegrees(Math.atan2(d5, d3)) - 90.0F;
      float f7 = (float)(-Math.toDegrees(Math.atan2(d4, d6)));
      return new RotationAngles(f6, f7);
   }

   public static RotationAngles snapToGrid(RotationAngles rotationAngles, RotationAngles rotationAngles2) {
      float f8 = gcd();
      if (!(f8 <= 1.0E-6F) && Float.isFinite(f8)) {
         float f9 = quantize(rotationAngles.yaw, rotationAngles2.yaw);
         float f10 = rotationAngles2.pitch - rotationAngles.pitch;
         int i = Math.round(f9 / f8);
         int i2 = Math.round(f10 / f8);
         if (i == 0 && Math.abs(f9) >= f8 * 0.25F && Math.abs(f9) > 0.001F) {
            i = (int)Math.signum(f9);
         }

         if (i2 == 0 && Math.abs(f10) >= f8 * 0.25F && Math.abs(f10) > 0.001F) {
            i2 = (int)Math.signum(f10);
         }

         return new RotationAngles(rotationAngles.yaw + i * f8, MathHelper.clamp(rotationAngles.pitch + i2 * f8, -90.0F, 90.0F));
      } else {
         return rotationAngles2;
      }
   }

   public static float wrapDelta(float f11, float f12) {
      float f13 = gcd();
      return !(f13 <= 1.0E-6F) && Float.isFinite(f13) ? f11 + Math.round((f12 - f11) / f13) * f13 : f12;
   }

   public static Vec3d directionOf(float f14, float f15) {
      float f16 = f15 * (float) (Math.PI / 180.0);
      float f17 = -f14 * (float) (Math.PI / 180.0);
      float f18 = MathHelper.cos(f17);
      float f19 = MathHelper.sin(f17);
      float f20 = MathHelper.cos(f16);
      float f21 = MathHelper.sin(f16);
      return new Vec3d(f19 * f20, -f21, f18 * f20);
   }
}
