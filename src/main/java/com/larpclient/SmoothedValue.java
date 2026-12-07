package com.larpclient;

public final class SmoothedValue {
   private double doubleValue = Double.NaN;
   private double doubleValue2;
   private double doubleValue3;

   public double smooth(double d, double d2) {
      if (Double.isFinite(this.doubleValue)) {
         this.doubleValue3 = this.doubleValue3 + Math.max(0.0, d - this.doubleValue) * this.doubleValue2 * Math.PI * 2.0;
      }

      this.doubleValue = d;
      this.doubleValue2 = d2;
      return this.doubleValue3;
   }

   public void reset() {
      this.doubleValue = Double.NaN;
      this.doubleValue3 = 0.0;
      this.doubleValue2 = 0.0;
   }
}
