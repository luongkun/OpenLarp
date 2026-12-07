package com.larpclient;

public final class ClickScheduler {
   private long longValue;

   public boolean isDue(long l) {
      return l >= this.longValue;
   }

   public void reset() {
      this.longValue = 0L;
   }

   public void schedule(long l2, double d, double d2, double d3) {
      this.longValue = l2 + delayMs(d, d2, d3);
   }

   public static long delayMs(double d4, double d5, double d6) {
      double d7 = Math.clamp(d5, 1.0, 20.0);
      double d8 = Math.clamp(d4, 1.0, d7);
      double d9 = d8 + (d7 - d8) * Math.clamp(d6, 0.0, 1.0);
      return (long)Math.ceil(1.0E9 / d9);
   }
}
