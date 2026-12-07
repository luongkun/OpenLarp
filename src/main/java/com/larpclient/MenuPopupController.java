package com.larpclient;

public final class MenuPopupController {
   public static final int INT_VALUE = 240;
   private long longValue = -1L;
   private double doubleValue;
   private boolean flag;
   private boolean flag2;
   private MenuPopupAnimation.PopupFrame popupFrame = MenuPopupAnimation.PopupFrame.REST;

   public MenuPopupAnimation.PopupFrame getPopupFrame() {
      return this.popupFrame;
   }

   public double getProgress() {
      return this.doubleValue;
   }

   public boolean isOpen() {
      return this.flag2;
   }

   public MenuPopupAnimation.PopupFrame frame(long l, boolean flag3, boolean flag4) {
      if (this.flag2) {
         return this.popupFrame;
      } else if (!flag4) {
         this.close();
         return this.popupFrame;
      } else {
         if (flag3 && this.flag && this.longValue >= 0L && l >= this.longValue && l - this.longValue <= 500000000L) {
            this.doubleValue = this.doubleValue + (l - this.longValue) / 1000000.0;
         }

         this.longValue = l;
         this.flag = flag3;
         if (this.doubleValue >= 240.0) {
            this.close();
            return this.popupFrame;
         } else {
            if (flag3) {
               double d = AnimatedValue.Easing.BACK_OUT.apply(this.doubleValue / 240.0);
               this.popupFrame = new MenuPopupAnimation.PopupFrame(0.965 + 0.035 * d, 7.0 * (1.0 - d));
            }

            return this.popupFrame;
         }
      }
   }

   public void close() {
      this.flag2 = true;
      this.doubleValue = 240.0;
      this.popupFrame = MenuPopupAnimation.PopupFrame.REST;
   }
}
