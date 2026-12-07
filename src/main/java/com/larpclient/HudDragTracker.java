package com.larpclient;

public final class HudDragTracker {
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private int intValue;

   public void begin(double d, double d2) {
      this.doubleValue = this.doubleValue3 = d;
      this.doubleValue2 = this.doubleValue4 = d2;
      this.intValue = 0;
   }

   public HudLayoutMath.Snap snap(double d3, double d4, boolean flag, double d5) {
      if (flag) {
         if (this.intValue == 0 && Math.max(Math.abs(d3 - this.doubleValue3), Math.abs(d4 - this.doubleValue4)) > 2.0) {
            this.intValue = Math.abs(d3 - this.doubleValue3) >= Math.abs(d4 - this.doubleValue4) ? 1 : 2;
         }

         if (this.intValue == 1) {
            d4 = this.doubleValue4;
         }

         if (this.intValue == 2) {
            d3 = this.doubleValue3;
         }
      } else {
         this.intValue = 0;
      }

      double d6 = 1.0 - Math.pow(0.85, Math.clamp(d5, 0.0, 0.25) * 60.0);
      this.doubleValue = this.doubleValue + (d3 - this.doubleValue) * d6;
      this.doubleValue2 = this.doubleValue2 + (d4 - this.doubleValue2) * d6;
      if (Math.abs(d3 - this.doubleValue) < 0.25) {
         this.doubleValue = d3;
      }

      if (Math.abs(d4 - this.doubleValue2) < 0.25) {
         this.doubleValue2 = d4;
      }

      return new HudLayoutMath.Snap((int)Math.round(this.doubleValue), (int)Math.round(this.doubleValue2), -1, -1);
   }

   public static double resizeScale(HudLayoutMath.ResizeDrag resizeDrag, double d7, double d8) {
      double d9 = (d7 - resizeDrag.mouseX()) / Math.max(20.0, resizeDrag.bounds().width() / resizeDrag.initialScale());
      double d10 = (d8 - resizeDrag.mouseY()) / Math.max(20.0, resizeDrag.bounds().height() / resizeDrag.initialScale());
      return Math.clamp(Math.round((resizeDrag.initialScale() + (Math.abs(d9) > Math.abs(d10) ? d9 : d10)) / 0.02) * 0.02, 0.5, 2.5);
   }
}
