package com.larpclient;

import java.util.Objects;
import java.util.function.LongSupplier;

public final class AnimatedValue {
   private final LongSupplier y;
   private double doubleValue;
   private double doubleValue2;
   private long longValue;
   private double doubleValue3 = 1.0;
   private AnimatedValue.Easing easing = AnimatedValue.Easing.CUBIC_OUT;

   public AnimatedValue(double d) {
      this(d, System::nanoTime);
   }

   public AnimatedValue(double d2, LongSupplier longSupplier) {
      this.y = Objects.requireNonNull(longSupplier);
      this.doubleValue = this.doubleValue2 = d2;
      this.longValue = longSupplier.getAsLong();
   }

   public void snapTo(double d3) {
      this.doubleValue = this.doubleValue2 = d3;
      this.longValue = this.y.getAsLong();
   }

   public double current() {
      return this.doubleValue + (this.doubleValue2 - this.doubleValue) * this.easing.apply((this.y.getAsLong() - this.longValue) / this.doubleValue3);
   }

   public void animateTo(int i) {
      if (this.current() >= 1.0) {
         this.snapTo(0.0);
      }

      this.valueWithEasing(1.0, i, AnimatedValue.Easing.CUBIC_OUT);
   }

   public double value(double d4, int i2) {
      return this.valueWithEasing(d4, i2, AnimatedValue.Easing.CUBIC_OUT);
   }

   public double valueWithEasing(double d5, int i3, AnimatedValue.Easing easing2) {
      if (this.doubleValue2 != d5) {
         this.doubleValue = this.current();
         this.doubleValue2 = d5;
         this.longValue = this.y.getAsLong();
         this.doubleValue3 = Math.max(1, i3) * 1000000.0;
         this.easing = easing2;
      }

      return this.current();
   }

   public static enum Easing {
      LINEAR,
      QUAD_IN,
      QUAD_OUT,
      QUAD_IN_OUT,
      CUBIC_IN,
      CUBIC_OUT,
      CUBIC_IN_OUT,
      EXPO_OUT,
      SINE_OUT,
      BACK_OUT;

      public double apply(double d6) {
         double d7 = Math.clamp(d6, 0.0, 1.0);

         return switch (this) {
            case LINEAR -> d7;
            case QUAD_IN -> d7 * d7;
            case QUAD_OUT -> 1.0 - (1.0 - d7) * (1.0 - d7);
            case QUAD_IN_OUT -> d7 < 0.5 ? 2.0 * d7 * d7 : 1.0 - Math.pow(-2.0 * d7 + 2.0, 2.0) / 2.0;
            case CUBIC_IN -> d7 * d7 * d7;
            case CUBIC_OUT -> 1.0 - Math.pow(1.0 - d7, 3.0);
            case CUBIC_IN_OUT -> d7 < 0.5 ? 4.0 * d7 * d7 * d7 : 1.0 - Math.pow(-2.0 * d7 + 2.0, 3.0) / 2.0;
            case EXPO_OUT -> d7 == 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * d7);
            case SINE_OUT -> Math.sin(d7 * Math.PI / 2.0);
            case BACK_OUT -> 1.0 + 2.70158 * Math.pow(d7 - 1.0, 3.0) + 1.70158 * Math.pow(d7 - 1.0, 2.0);
         };
      }
   }
}
