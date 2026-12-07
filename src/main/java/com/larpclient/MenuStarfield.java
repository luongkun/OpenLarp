package com.larpclient;

import java.util.Random;

public final class MenuStarfield {
   public static final int INT_VALUE = 160;
   private final MenuStarfield.Star[] stars = new MenuStarfield.Star[160];
   private long longValue;
   private double doubleValue;

   public MenuStarfield() {
      Random random = new Random(14044L);

      for (int i = 0; i < this.stars.length; i++) {
         this.stars[i] = new MenuStarfield.Star(random.nextDouble(), random.nextDouble(), 0.25 + random.nextDouble() * 0.75, random.nextDouble() * Math.PI * 2.0);
      }
   }

   public void tick(long l, boolean flag) {
      if (flag && this.longValue != 0L && l > this.longValue && l - this.longValue <= 500000000L) {
         this.doubleValue = this.doubleValue + Math.min(0.1, (l - this.longValue) / 1.0E9);
      }

      this.longValue = l;
   }

   public double getTime() {
      return this.doubleValue;
   }

   public MenuStarfield.Star star(int i2) {
      return this.stars[i2];
   }

   public static double floor(double d) {
      return d - Math.floor(d);
   }

   public record Star(double x, double y, double depth, double phase) {
   }
}
