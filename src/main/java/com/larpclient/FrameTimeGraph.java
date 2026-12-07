package com.larpclient;

public final class FrameTimeGraph {
   public static final int INT_VALUE = 120;
   private final double[] doubles = new double[120];
   private int intValue;
   private int intValue2;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private Object lock;
   private Object lock2;
   private boolean flag;

   public void clear() {
      this.intValue = this.intValue2 = 0;
      this.doubleValue = 0.0;
      this.flag = false;
      this.lock = this.lock2 = null;
   }

   public void reset() {
      this.flag = false;
   }

   public void recordValue(Object obj, Object obj2, double d, double d2, double d3) {
      if (obj != null && obj2 != null && Double.isFinite(d) && Double.isFinite(d2) && Double.isFinite(d3) && !(d3 <= 0.0)) {
         if (this.lock != obj || this.lock2 != obj2) {
            this.clear();
            this.lock = obj;
            this.lock2 = obj2;
         }

         if (!this.flag) {
            this.doubleValue2 = d;
            this.doubleValue3 = d2;
            this.flag = true;
         } else {
            double d4 = Math.hypot(d - this.doubleValue2, d2 - this.doubleValue3);
            this.doubleValue2 = d;
            this.doubleValue3 = d2;
            if (d4 > 16.0) {
               this.intValue = this.intValue2 = 0;
               this.doubleValue = 0.0;
            } else {
               double d5 = d4 * d3;
               if (!Double.isFinite(d5)) {
                  this.clear();
               } else {
                  if (this.intValue2 == 120) {
                     this.doubleValue = this.doubleValue - this.doubles[this.intValue];
                     this.doubles[this.intValue] = d5;
                     this.intValue = (this.intValue + 1) % 120;
                  } else {
                     this.doubles[(this.intValue + this.intValue2++) % 120] = d5;
                  }

                  this.doubleValue += d5;
               }
            }
         }
      } else {
         this.clear();
      }
   }

   public int getCount() {
      return this.intValue2;
   }

   public double sampleAt(int i) {
      if (i >= 0 && i < this.intValue2) {
         return this.doubles[(this.intValue + i) % 120];
      } else {
         throw new IndexOutOfBoundsException(i);
      }
   }

   public double latest() {
      return this.intValue2 == 0 ? 0.0 : this.sampleAt(this.intValue2 - 1);
   }

   public double average() {
      return this.intValue2 == 0 ? 0.0 : Math.max(0.0, this.doubleValue / this.intValue2);
   }
}
