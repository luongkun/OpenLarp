package com.larpclient;

import net.minecraft.util.math.MathHelper;

public final class ClickTiming {
   private long longValue = Long.MIN_VALUE;
   private int intValue;

   public static float[] jitterAngles(float f, float f2, float f3, float f4, double d) {
      float f5 = MathHelper.wrapDegrees(f3 - f);
      float f6 = MathHelper.clamp(f4, -90.0F, 90.0F) - f2;
      double d2 = Math.hypot(f5, f6);
      double d3 = d2 == 0.0 ? 1.0 : Math.min(1.0, Math.max(1.0, d) / d2);
      return new float[]{f + (float)(f5 * d3), MathHelper.clamp(f2 + (float)(f6 * d3), -90.0F, 90.0F)};
   }

   public void recordClick(long l, boolean flag) {
      if (l != this.longValue) {
         this.intValue = flag ? (this.longValue == l - 1L ? Math.min(5, this.intValue + 1) : 1) : 0;
         this.longValue = l;
      }
   }

   public boolean isTickLimitReached(long l2, int i) {
      return l2 == this.longValue && this.intValue >= Math.max(1, i);
   }

   public void reset() {
      this.longValue = Long.MIN_VALUE;
      this.intValue = 0;
   }
}
