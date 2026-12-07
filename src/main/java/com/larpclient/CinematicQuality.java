package com.larpclient;

public enum CinematicQuality {
   SUBTLE(5.0, 48, 12.0, 0.6, 0.38, 12, 0.32),
   BALANCED(8.0, 96, 16.0, 0.82, 0.55, 18, 0.44),
   CINEMATIC(10.0, 128, 18.0, 0.94, 0.65, 24, 0.5);

   public final double doubleValue;
   public final double doubleValue2;
   public final double doubleValue3;
   public final double doubleValue4;
   public final double doubleValue5;
   public final int intValue;
   public final int intValue2;

   private CinematicQuality(double d, int i, double d2, double d3, double d4, int i2, double d5) {
      this.doubleValue = d;
      this.intValue = i;
      this.doubleValue2 = d2;
      this.doubleValue3 = d3;
      this.doubleValue4 = d4;
      this.intValue2 = i2;
      this.doubleValue5 = d5;
   }

   public int sampleCount() {
      return Math.min(this.intValue, RenderQuality.scaleBudget(this.intValue));
   }

   public int particleBudget() {
      return Math.max(8, RenderQuality.scaleBudget(this.intValue2));
   }

   public boolean isEnabled() {
      return RenderQuality.level != BloomQuality.Level.Off;
   }

   public static CinematicQuality fromName(String text) {
      return switch (text) {
         case "Subtle" -> SUBTLE;
         case "Cinematic" -> CINEMATIC;
         default -> BALANCED;
      };
   }
}
