package com.larpclient;

public final class ConsumeController {
   private ConsumeController.Owner owner;
   private ConsumeController.Callback callback;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private boolean flag;

   public boolean isOwner(ConsumeController.Owner owner2) {
      return this.owner == owner2;
   }

   public void tick(ConsumeController.Owner owner3, ConsumeController.Callback callback2, int i) {
      if (this.owner != null && (!this.callback.current() || this.callback.player() != callback2.player())) {
         this.stop();
      }

      if (callback2.allowed() && i >= 0) {
         if (this.owner != null && this.owner != owner3) {
            if (owner3 != ConsumeController.Owner.GOLDEN_APPLE) {
               return;
            }

            this.stop();
         }

         if (this.owner != owner3) {
            if (!callback2.usingItem() && !callback2.manualUse() && callback2.usable(i)) {
               this.owner = owner3;
               this.callback = callback2;
               this.intValue = callback2.selected();
               this.intValue2 = i;
               this.intValue3 = callback2.tick();
               this.flag = false;
               callback2.select(this.intValue2);
               callback2.holdUse(true);
            }
         } else if (!this.callback.manualUse() && this.callback.selected() == this.intValue2 && this.callback.usable(this.intValue2)) {
            if (this.callback.usingItem()) {
               this.flag = true;
            } else if (this.flag || this.callback.tick() - this.intValue3 >= 8) {
               this.stop();
               return;
            }

            this.callback.holdUse(true);
         } else {
            this.stop();
         }
      } else {
         this.release(owner3);
      }
   }

   public void release(ConsumeController.Owner owner4) {
      if (this.owner == owner4) {
         this.stop();
      }
   }

   public void stop() {
      ConsumeController.Callback callback3 = this.callback;
      int i2 = this.intValue;
      int i3 = this.intValue2;
      this.owner = null;
      this.callback = null;
      this.flag = false;
      if (callback3 != null) {
         try {
            callback3.releaseUse();
         } finally {
            if (callback3.current() && !callback3.manualUse() && callback3.selected() == i3) {
               callback3.select(i2);
            }
         }
      }
   }

   public interface Callback {
      Object player();

      int tick();

      boolean current();

      boolean allowed();

      int selected();

      void select(int var1);

      boolean usable(int var1);

      boolean usingItem();

      boolean manualUse();

      void holdUse(boolean var1);

      void releaseUse();
   }

   public static enum Owner {
      FOOD,
      GOLDEN_APPLE;
   }
}
