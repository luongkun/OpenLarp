package com.larpclient;

public final class RenderQuality {
   public static BloomQuality.Level level = BloomQuality.Level.Medium;

   public static int scaleBudget(int i) {
      if (i <= 0) {
         return 0;
      } else {
         double d = switch (level) {
            case Off, Medium -> 0.7;
            case Low -> 0.45;
            case High -> 0.9;
            case Ultra -> 1.0;
         };
         return Math.max(1, (int)Math.ceil(i * d));
      }
   }

   public static boolean isMediumOrHigher() {
      return level.ordinal() >= BloomQuality.Level.Medium.ordinal();
   }

   private RenderQuality() {
   }
}
