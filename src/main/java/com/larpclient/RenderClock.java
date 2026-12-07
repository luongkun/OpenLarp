package com.larpclient;

public final class RenderClock {
   private static long longValue;
   private static double doubleValue;
   private static double doubleValue2;
   private static float floatValue;

   public static void tick() {
      longValue++;
   }

   public static void update(float f) {
      floatValue = Math.clamp(f, 0.0F, 1.0F);
      double d = ((float)longValue + floatValue) * 0.05;
      doubleValue2 = Math.clamp(d - doubleValue, 0.0, 0.1);
      doubleValue = d;
   }

   public static double getTime() {
      return doubleValue;
   }

   public static double getFrameDelta() {
      return doubleValue2;
   }

   public static float getTickDelta() {
      return floatValue;
   }

   public static double tickSeconds() {
      return longValue * 0.05;
   }

   private RenderClock() {
   }
}
