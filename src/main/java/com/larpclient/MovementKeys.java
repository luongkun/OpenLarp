package com.larpclient;

import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;

public final class MovementKeys {
   public static boolean shouldReset(boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7, boolean flag8, float f, boolean flag9) {
      return flag3 && flag4 && flag5 && flag6 && !flag7 && !flag8 && Float.isFinite(f) && f > 0.9F && flag9;
   }

   public static PlayerInput forwardOnly(PlayerInput playerInput) {
      return new PlayerInput(false, playerInput.backward(), playerInput.left(), playerInput.right(), playerInput.jump(), playerInput.sneak(), false);
   }

   public static Vec2f movementOf(PlayerInput playerInput2) {
      return new Vec2f((playerInput2.left() ? 1 : 0) - (playerInput2.right() ? 1 : 0), (playerInput2.forward() ? 1 : 0) - (playerInput2.backward() ? 1 : 0)).normalize();
   }

   private MovementKeys() {
   }

   public static final class TapTracker {
      private int intValue;
      private int intValue2 = Integer.MIN_VALUE;
      private boolean flag;

      public void schedule(int i) {
         if (this.intValue == 0 && !this.flag) {
            this.intValue = Math.clamp((long)i, 1, 3);
         }
      }

      public boolean consume(int i2, boolean flag10) {
         if (!flag10) {
            this.reset();
            return false;
         } else {
            if (i2 != this.intValue2) {
               this.intValue2 = i2;
               this.flag = this.intValue > 0;
               if (this.flag) {
                  this.intValue--;
               }
            }

            return this.flag;
         }
      }

      public boolean isTick(int i3) {
         return this.flag && this.intValue2 == i3;
      }

      public boolean isActive() {
         return this.intValue > 0 || this.flag;
      }

      public void reset() {
         this.intValue = 0;
         this.flag = false;
         this.intValue2 = Integer.MIN_VALUE;
      }
   }

   public static final class WorldGuard {
      private Object lock;
      private Object lock2;
      private boolean flag;
      private boolean flag2;

      public void begin(Object obj, Object obj2, boolean flag11) {
         this.lock = obj;
         this.lock2 = obj2;
         this.flag = flag11;
         this.flag2 = false;
      }

      public void confirm(Object obj3, Object obj4) {
         if (this.lock == obj3 && this.lock2 == obj4) {
            this.flag2 = true;
         }
      }

      public boolean isConfirmed(Object obj5, Object obj6) {
         int i4 = this.flag && this.flag2 && this.lock == obj5 && this.lock2 == obj6 ? 1 : 0;
         this.reset();
         return i4 != 0;
      }

      public void reset() {
         this.lock = this.lock2 = null;
         this.flag = this.flag2 = false;
      }
   }
}
