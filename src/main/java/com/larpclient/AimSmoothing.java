package com.larpclient;

public final class AimSmoothing {
   public static final double DOUBLE_VALUE = 0.05;
   public static final double DOUBLE_VALUE2 = 0.35;
   private static final double DOUBLE_VALUE3 = 720.0;

   public static double wrapDegrees(double d) {
      return d - Math.floor((d + 180.0) / 360.0) * 360.0;
   }

   public static double angularError(double d2, double d3, boolean flag2) {
      return Math.hypot(wrapDegrees(d2), flag2 ? d3 : 0.0);
   }

   public static boolean isWithinDeadzone(double d4, double d5) {
      return Double.isFinite(d4) && d4 <= Math.clamp(d5, 0.0, 180.0) / 2.0;
   }

   public static boolean shouldCorrect(double d6, int i, double d7, int i2, boolean flag3) {
      double d8 = flag3 ? Math.max(2.0, d7 * 0.15) : 0.0;
      return d6 < d7 - d8 - 1.0E-7 || !flag3 && Math.abs(d6 - d7) <= 1.0E-7 && i < i2;
   }

   public static boolean isOvershoot(double d9, double d10, double d11, double d12, boolean flag4) {
      return d9 * d11 < -1.0E-5 || flag4 && d10 * d12 < -1.0E-5;
   }

   private AimSmoothing() {
   }

   public static final class Filter {
      private double doubleValue;
      private double doubleValue2;

      public double angularError(double d13, double d14, double d15) {
         if (Double.isFinite(d13) && Double.isFinite(d14) && Double.isFinite(d15) && !(d14 <= 0.0) && !(d15 <= 0.0)) {
            double d16 = Math.min(d14, 0.05);
            if (Math.abs(d13) <= 0.35) {
               this.reset();
               return 0.0;
            } else {
               double d17 = Math.clamp(d13 * 8.0, -d15, d15);
               if (this.doubleValue * d13 < 0.0) {
                  this.doubleValue = 0.0;
               }

               this.doubleValue = Math.clamp(this.doubleValue, -d15, d15);
               double d18 = this.doubleValue;
               this.doubleValue = this.doubleValue + Math.clamp(d17 - this.doubleValue, -720.0 * d16, 720.0 * d16);
               double d19 = (d18 + this.doubleValue) * 0.5 * d16;
               return Math.copySign(Math.min(Math.min(Math.abs(d19), d15 * d16), Math.max(0.0, Math.abs(d13) - 0.35)), d13);
            }
         } else {
            this.reset();
            return 0.0;
         }
      }

      public float smooth(float f, double d20, boolean flag5) {
         double d21 = f + d20 + this.doubleValue2;
         if (flag5) {
            d21 = Math.clamp(d21, -90.0, 90.0);
         }

         float f2 = (float)d21;
         this.doubleValue2 = d21 - f2;
         return f2;
      }

      public void reset() {
         this.doubleValue = this.doubleValue2 = 0.0;
      }

      public double getVelocity() {
         return this.doubleValue;
      }
   }

   public static final class Timer {
      private long longValue;
      private boolean flag;

      public double elapsedSeconds(long l) {
         long l2 = this.longValue == 0L ? 0L : l - this.longValue;
         this.flag = this.longValue != 0L && (l2 <= 0L || l2 > 250000000L);
         this.longValue = l;
         return l2 <= 0L ? 0.0 : Math.min(l2 / 1.0E9, 0.05);
      }

      public boolean isRunning() {
         return this.flag;
      }

      public void reset() {
         this.longValue = 0L;
         this.flag = false;
      }
   }
}
