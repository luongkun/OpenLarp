package com.larpclient;

public final class LogoWave {
   public static final int INT_VALUE = 4;

   private static double softSign(double d, double d2) {
      return d != 0.0 && d2 != 0.0 && Math.signum(d) == Math.signum(d2) ? 2.0 * d * d2 / (d + d2) : 0.0;
   }

   public static double wave(double d3, double d4, double d5, double d6, double d7) {
      d7 = Math.clamp(d7, 0.0, 1.0);
      double d8 = d5 - d4;
      double d9 = softSign(d4 - d3, d8);
      double d10 = softSign(d8, d6 - d5);
      double d11 = d7 * d7;
      double d12 = d11 * d7;
      double d13 = (2.0 * d12 - 3.0 * d11 + 1.0) * d4
         + (d12 - 2.0 * d11 + d7) * d9
         + (-2.0 * d12 + 3.0 * d11) * d5
         + (d12 - d11) * d10;
      return Math.clamp(d13, Math.min(d4, d5), Math.max(d4, d5));
   }

   private LogoWave() {
   }
}
