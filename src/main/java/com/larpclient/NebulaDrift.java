package com.larpclient;

public final class NebulaDrift {
   private double doubleValue;
   private double doubleValue2;
   private long longValue;

   public void tick(double d, double d2, long l, boolean flag) {
      if (!flag) {
         this.doubleValue = this.doubleValue2 = 0.0;
         this.longValue = l;
      } else {
         double d3 = this.longValue != 0L && l > this.longValue && l - this.longValue <= 500000000L ? (l - this.longValue) / 1.0E9 : 0.0;
         this.longValue = l;
         double d4 = 1.0 - Math.exp(-Math.min(0.1, d3) / 0.16);
         this.doubleValue = this.doubleValue + (clampUnit(d) - this.doubleValue) * d4;
         this.doubleValue2 = this.doubleValue2 + (clampUnit(d2) - this.doubleValue2) * d4;
      }
   }

   private static double clampUnit(double d5) {
      return Double.isFinite(d5) ? Math.clamp(d5, -1.0, 1.0) : 0.0;
   }

   public double getOffsetX() {
      return this.doubleValue;
   }

   public double getOffsetY() {
      return this.doubleValue2;
   }
}
