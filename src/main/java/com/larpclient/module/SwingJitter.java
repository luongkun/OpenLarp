package com.larpclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

public final class SwingJitter {
   private static final long LONG_VALUE = 350L;
   private int intValue;
   private int intValue2 = 40;
   private int intValue3 = 35;
   private boolean flag;
   private long longValue;
   private int intValue4;
   private float floatValue;
   private float floatValue2;

   public void tick() {
      this.intValue++;
   }

   public void setInterval(int i) {
      this.intValue2 = Math.max(10, i);
      if (this.intValue3 == 35 || this.intValue3 < 10) {
         this.randomizeInterval();
      }
   }

   private void randomizeInterval() {
      int i2 = Math.max(2, this.intValue2 / 5);
      this.intValue3 = this.intValue2 + (int)((Math.random() - 0.5) * 2.0 * i2);
   }

   public void maybeSwing() {
      if (!this.flag && this.intValue >= this.intValue3) {
         this.flag = true;
         this.longValue = System.currentTimeMillis();
         this.intValue = 0;
         this.intValue4 = 0;
         this.randomizeInterval();
         float f = Math.random() < 0.5 ? -1.0F : 1.0F;
         float f2 = Math.random() < 0.5 ? -1.0F : 1.0F;
         this.floatValue = f * (2.2F + (float)(Math.random() * 2.3));
         this.floatValue2 = f2 * (1.2F + (float)(Math.random() * 1.8));
      }

      if (this.flag) {
         long l = System.currentTimeMillis() - this.longValue;
         MinecraftClient client2 = MinecraftClient.getInstance();
         ClientPlayerEntity player2 = client2 == null ? null : client2.player;
         if (player2 != null && this.intValue4 == 0 && l >= 60L) {
            player2.swingHand(Hand.MAIN_HAND);
            this.intValue4++;
         }

         if (l >= 350L) {
            this.flag = false;
            this.floatValue = 0.0F;
            this.floatValue2 = 0.0F;
         }
      }
   }

   public RotationAngles apply(RotationAngles rotationAngles) {
      if (rotationAngles != null && this.flag) {
         long l2 = System.currentTimeMillis() - this.longValue;
         float f3 = Math.min(1.0F, (float)l2 / 350.0F);
         float f4 = (float)Math.sin(f3 * Math.PI);
         return new RotationAngles(rotationAngles.yaw + this.floatValue * f4, MathHelper.clamp(rotationAngles.pitch + this.floatValue2 * f4, -90.0F, 90.0F));
      } else {
         return rotationAngles;
      }
   }

   public void reset() {
      this.intValue = 0;
      this.flag = false;
      this.intValue4 = 0;
      this.floatValue = 0.0F;
      this.floatValue2 = 0.0F;
      this.randomizeInterval();
   }

   public boolean isActive() {
      return this.flag;
   }
}
