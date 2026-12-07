package com.larpclient;

public final class StartupTimeline {
   public static final StartupTimeline INSTANCE = new StartupTimeline();
   public static final int INT_VALUE = 900;
   public static final int INT_VALUE2 = 750;
   public static final int INT_VALUE3 = 75;
   public static final int INT_VALUE4 = 750 + "Larp Client".length() * 75 + 425;
   public static final int INT_VALUE5 = 400;
   public static final int INT_VALUE6 = 500;
   private long longValue = -1L;
   private long longValue2 = -1L;

   public void begin(long l) {
      if (this.longValue < 0L) {
         this.longValue = l;
      }
   }

   public void start(long l2) {
      if (this.longValue2 < 0L) {
         this.longValue2 = l2;
      }
   }

   public boolean isStarted() {
      return this.longValue2 >= 0L;
   }

   public double elapsedMs(long l3) {
      return this.longValue < 0L ? 0.0 : Math.max(0L, l3 - this.longValue) / 1000000.0;
   }

   public double loadedMs(long l4) {
      return this.longValue >= 0L && this.longValue2 >= 0L
         ? Math.max(0L, l4 - Math.max(this.longValue2, this.longValue + INT_VALUE4 * 1000000L)) / 1000000.0
         : 0.0;
   }

   public double fadeIn(long l5, boolean flag) {
      return flag ? smoothstep(this.elapsedMs(l5) / 450.0) : 1.0;
   }

   public double logoScale(long l6, boolean flag2) {
      return flag2 ? 0.82 + 0.18 * easeOut(this.elapsedMs(l6) / 900.0) : 1.0;
   }

   public double brandAlpha(long l7, boolean flag3) {
      return flag3 ? (-Math.PI * 2) * (1.0 - easeOut(this.elapsedMs(l7) / 900.0)) : 0.0;
   }

   public int revealedChars(long l8, boolean flag4) {
      return flag4 ? Math.clamp((long)((int)((this.elapsedMs(l8) - 750.0) / 75.0)), 0, "Larp Client".length()) : "Larp Client".length();
   }

   public double backgroundAlpha(long l9, boolean flag5) {
      return this.longValue2 < 0L ? 1.0 : (flag5 ? 1.0 - smoothstep(this.loadedMs(l9) / 400.0) : 0.0);
   }

   public double menuAlpha(long l10, boolean flag6) {
      if (this.longValue2 < 0L) {
         return 0.0;
      } else {
         return flag6 ? smoothstep((this.loadedMs(l10) - 400.0) / 500.0) : 1.0;
      }
   }

   public boolean isFinished(long l11, boolean flag7) {
      return this.menuAlpha(l11, flag7) >= 1.0;
   }

   public StartupTimeline.Phase phase(long l12, boolean flag8) {
      if (this.longValue < 0L) {
         return StartupTimeline.Phase.STARTUP;
      } else if (this.longValue2 >= 0L && (!flag8 || !(this.elapsedMs(l12) < INT_VALUE4))) {
         if (this.backgroundAlpha(l12, flag8) > 0.0) {
            return StartupTimeline.Phase.BRAND_FADE;
         } else {
            return this.isFinished(l12, flag8) ? StartupTimeline.Phase.MENU_ACTIVE : StartupTimeline.Phase.BACKGROUND_REVEAL;
         }
      } else {
         return StartupTimeline.Phase.LOADING;
      }
   }

   public static double smoothstep(double d) {
      d = Math.clamp(d, 0.0, 1.0);
      return d * d * (3.0 - 2.0 * d);
   }

   private static double easeOut(double d2) {
      d2 = Math.clamp(d2, 0.0, 1.0);
      return 1.0 - Math.pow(1.0 - d2, 3.0);
   }

   public static enum Phase {
      STARTUP,
      LOADING,
      BRAND_FADE,
      BACKGROUND_REVEAL,
      MENU_ACTIVE;
   }
}
