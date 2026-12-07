package com.larpclient;

public final class ZoomController {
   public static final double DOUBLE_VALUE = 16.0;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private boolean flag4;
   private double doubleValue = Double.NaN;
   private double doubleValue2 = 4.0;
   private double doubleValue3 = 1.0;
   private long longValue;

   public void setHeld(boolean flag5) {
      this.flag = flag5;
      this.flag2 = flag5;
      this.flag3 = this.flag4 = false;
      this.doubleValue = Double.NaN;
      this.doubleValue3 = 1.0;
      this.longValue = 0L;
   }

   public void tick(boolean flag6, boolean flag7, boolean flag8, double d, boolean flag9) {
      if (!flag6) {
         this.setHeld(true);
      } else {
         double d2 = clampZoom(d);
         if (this.doubleValue != d2) {
            this.doubleValue = d2;
            this.doubleValue2 = d2;
         }

         if (!flag7) {
            this.flag = false;
         }

         if (this.flag) {
            this.flag2 = flag7;
            this.flag4 = false;
         } else {
            int i = flag7 && !this.flag2 ? 1 : 0;
            if (!flag8 && i != 0) {
               this.flag3 = !this.flag3;
            }

            boolean flag10 = flag8 ? flag7 : this.flag3;
            if (!flag10 && this.flag4 && !flag9) {
               this.doubleValue2 = this.doubleValue;
            }

            this.flag4 = flag10;
            this.flag2 = flag7;
         }
      }
   }

   public boolean isZoomed(double d3) {
      if (this.flag4 && Double.isFinite(d3) && d3 != 0.0) {
         this.doubleValue2 = clampZoom(this.doubleValue2 * Math.pow(1.2, Math.clamp(d3, -8.0, 8.0)));
         return true;
      } else {
         return false;
      }
   }

   public double animate(long l, double d4, boolean flag11) {
      double d5 = this.flag4 ? 1.0 / this.doubleValue2 : 1.0;
      if (!flag11 || d4 <= 0.0 || !Double.isFinite(d4)) {
         this.doubleValue3 = d5;
      } else if (this.longValue != 0L && l > this.longValue) {
         double d6 = Math.min((l - this.longValue) * 1.0E-9, 0.05);
         this.doubleValue3 = this.doubleValue3 + (d5 - this.doubleValue3) * -Math.expm1(-4.605170185988092 * d6 / d4);
         if (Math.abs(d5 - this.doubleValue3) < 1.0E-4) {
            this.doubleValue3 = d5;
         }
      }

      this.longValue = l;
      return this.doubleValue3;
   }

   public boolean isActive() {
      return this.flag4;
   }

   public double getTarget() {
      return this.doubleValue3;
   }

   public double getCurrent() {
      return this.doubleValue2;
   }

   public static double clampZoom(double d7) {
      return Double.isFinite(d7) ? Math.clamp(d7, 1.0, 16.0) : 4.0;
   }

   public static float zoomFov(float f, double d8) {
      if (Float.isFinite(f) && !(f <= 0.0F)) {
         double d9 = Math.clamp(f, 1.0F, 179.0F);
         double d10 = Double.isFinite(d8) ? Math.clamp(d8, 0.0625, 1.0) : 1.0;
         return d10 == 1.0 ? f : (float)Math.max(1.0, Math.toDegrees(2.0 * Math.atan(Math.tan(Math.toRadians(d9) * 0.5) * d10)));
      } else {
         return f;
      }
   }
}
