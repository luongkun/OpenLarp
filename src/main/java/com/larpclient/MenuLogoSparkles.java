package com.larpclient;

public final class MenuLogoSparkles {
   public static final int INT_VALUE = 6;
   public static final int INT_VALUE2 = 96;
   public static final int INT_VALUE3 = 18;
   public static final int INT_VALUE4 = 4;
   private static final double[] DOUBLES = new double[]{0.0, 0.67, 0.9, 0.975, 1.0};
   private static final double[] DOUBLES2 = new double[]{0.0, 0.08, 0.5, 1.0, 0.35};
   public static final int INT_VALUE5 = -16185079;
   private final MenuStarfield menuStarfield = new MenuStarfield();
   private double doubleValue;

   public void tick(long l, boolean flag, double d) {
      double d2 = this.menuStarfield.getTime();
      this.menuStarfield.tick(l, flag && d > 0.0);
      this.doubleValue = this.doubleValue + (this.menuStarfield.getTime() - d2) * Math.clamp(d, 0.0, 1.0);
   }

   public double getTime() {
      return this.doubleValue;
   }

   public static double menuWidth(int i, int i2) {
      return Math.max(0.0, Math.min(i * 0.34, (i - RootMenuLayout.calculate(i, i2).menuWidth()) / 2.0 - 18.0));
   }

   public static double flicker(double d3, double d4, int i3, boolean flag2) {
      double d5 = flag2 ? 1.8 : 0.0;
      double d6 = 0.7 + 0.15 * Math.sin(d3 * 4.5 + d4 * 0.075 + d5) + 0.08 * Math.sin(d3 * 8.2 - d4 * 0.045 + d5 * 0.6 + i3 * 0.19);
      return d6 * (1.0 - i3 * 0.133);
   }

   public static int glowRadiusDefault(double d7, int i4, boolean flag3) {
      return glowRadius(d7, i4, flag3, 1.0);
   }

   public static double keyframe(int i5) {
      return DOUBLES[i5];
   }

   public static int glowRadius(double d8, int i6, boolean flag4, double d9) {
      double d10 = 0.5 + 0.5 * Math.cos(d8 * 3.8 + (flag4 ? 1.5 : -0.6));
      double d11 = 0.0;

      for (int i7 = 1; i7 < DOUBLES.length; i7++) {
         if (d9 <= DOUBLES[i7]) {
            double d12 = Math.clamp((d9 - DOUBLES[i7 - 1]) / (DOUBLES[i7] - DOUBLES[i7 - 1]), 0.0, 1.0);
            d11 = DOUBLES2[i7 - 1] + (DOUBLES2[i7] - DOUBLES2[i7 - 1]) * d12;
            break;
         }
      }

      double d14 = 8.0 + i6 * 0.65 + d10 * 2.0;
      double d13 = 17.0 + i6 * 2.4 + d10 * (9.0 + i6 * 0.6);
      int i8 = (int)Math.round(d14 + (d13 - d14) * d11);
      return 0xFF000000 | i8 << 16 | i8 << 8 | i8;
   }

   public MenuLogoSparkles.Sparkle sparkleAt(int i9, int i10, int i11) {
      return sparkle(i9, i10, i11, this.doubleValue);
   }

   public static MenuLogoSparkles.Sparkle sparkle(int i12, int i13, int i14, double d15) {
      int i15 = i12 % 2 != 0 ? 1 : 0;
      double d16 = 0.25 + hash(i12, 3) * 0.75;
      double d17 = 8.0 + d16 * 15.0;
      double d18 = menuWidth(i13, i14);
      double d19 = d17 * 0.72;
      if (d18 < d19 * 2.0 + 6.0) {
         return new MenuLogoSparkles.Sparkle(0.0, 0.0, d17, 0.0, 0.0);
      } else {
         double d20 = MenuStarfield.floor((i12 / 2 + hash(i12, 7) * 0.45) / 9.0 + d15 * (0.008 + d16 * 0.009));
         double d21 = -d19 + d20 * (i14 + d19 * 2.0);
         double d22 = 0.12 + hash(i12, 11) * 0.68;
         double d23 = Math.sin(d15 * 0.13 + i12 * 1.7) * d18 * 0.035;
         double d24 = Math.clamp(d18 * d22 + d23, d19 + 2.0, d18 - d19 - 2.0);
         if (i15 != 0) {
            d24 = i13 - d24;
         }

         double d25 = Math.clamp(d20 * 12.0, 0.0, 1.0) * Math.clamp((1.0 - d20) * 12.0, 0.0, 1.0);
         double d26 = (i12 % 3 == 0 ? -1 : 1) * (0.1 + hash(i12, 17) * 0.12);
         return new MenuLogoSparkles.Sparkle(d24, d21, d17, hash(i12, 19) * Math.PI * 2.0 + d15 * d26, (0.09 + d16 * 0.17) * d25);
      }
   }

   private static double hash(int i16, int i17) {
      long l2 = (i16 + 1L) * 1103515245L + i17 * 12345L;
      l2 = (l2 ^ l2 >>> 16) * 73244475L;
      return (l2 & 16777215L) / 1.6777216E7;
   }

   public record Sparkle(double x, double y, double size, double rotation, double alpha) {
   }
}
