package com.larpclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.random.RandomGenerator;

public final class HudParticleField {
   public static final int INT_VALUE = 118;
   private final List<HudParticleField.Particle> particles = new ArrayList<>();

   public List<HudParticleField.Particle> unmodifiableList() {
      return Collections.unmodifiableList(this.particles);
   }

   public void clear() {
      this.particles.clear();
   }

   public void tick(double d, RandomGenerator random2) {
      double d2 = Math.clamp(d / 6.0, 0.0, 1.0);
      if (!(d <= 0.05)) {
         while (this.particles.size() > 80) {
            this.particles.removeFirst();
         }

         int i = 24 + (int)Math.round(d2 * 14.0);

         for (int i2 = 0; i2 < i; i2++) {
            double d3 = random2.nextDouble(Math.PI * 2);
            double d4 = 2.0 * (random2.nextDouble(62.0, 118.0) + d2 * 48.0);
            double d5 = random2.nextDouble(0.0, 8.0);
            this.particles
               .add(
                  new HudParticleField.Particle(
                     Math.cos(d3) * d5,
                     Math.sin(d3) * d5,
                     Math.cos(d3) * d4,
                     Math.sin(d3) * d4,
                     random2.nextDouble(8.4, 14.8),
                     random2.nextDouble(0.62, 0.92),
                     random2.nextBoolean()
                  )
               );
         }
      }
   }

   public void prune(double d6) {
      double d7 = Math.clamp(d6, 0.0, 0.25);

      while (d7 > 0.0) {
         double d8 = Math.min(0.008333333333333333, d7);

         for (HudParticleField.Particle particle : this.particles) {
            particle.doubleValue5 += d8;
            particle.doubleValue = particle.doubleValue + particle.doubleValue3 * d8;
            particle.doubleValue2 = particle.doubleValue2 + particle.doubleValue4 * d8;
            particle.doubleValue3 = particle.doubleValue3 * Math.max(0.0, 1.0 - 3.2 * d8);
            particle.doubleValue4 = particle.doubleValue4 * Math.max(0.0, 1.0 - 3.2 * d8) + 16.0 * d8;
         }

         d7 -= d8;
      }

      this.particles.removeIf(arg -> arg.doubleValue5 >= arg.doubleValue6);
   }

   public static final class Particle {
      public double doubleValue;
      public double doubleValue2;
      public double doubleValue3;
      public double doubleValue4;
      public double doubleValue5;
      public final double z;
      public final double doubleValue6;
      public final boolean flag;

      private Particle(double d9, double d10, double d11, double d12, double d13, double d14, boolean flag2) {
         this.doubleValue = d9;
         this.doubleValue2 = d10;
         this.doubleValue3 = d11;
         this.doubleValue4 = d12;
         this.z = d13;
         this.doubleValue6 = d14;
         this.flag = flag2;
      }
   }
}
