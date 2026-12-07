package com.larpclient;

import java.util.random.RandomGenerator;

public final class FloatingTextSpawner {
   private final double doubleValue;

   public FloatingTextSpawner(RandomGenerator random2) {
      this.doubleValue = random2.nextDouble() * Math.PI * 2.0;
   }

   public boolean trySpawn(FloatingTextParticle floatingTextParticle, FloatingTextParticle[] floatingTextParticles, FloatingTextSettings floatingTextSettings, RandomGenerator random3, double d, boolean flag2) {
      double d2 = floatingTextSettings.doubleValue5 * (floatingTextSettings.mood == FloatingTextSettings.Mood.DREAMY ? 1.2 : 1.0);

      for (int i = 0; i < 96; i++) {
         double d3;
         if (flag2 && random3.nextDouble() < 0.38) {
            d3 = d + random3.nextGaussian() * 0.9;
         } else if (random3.nextDouble() < 0.45) {
            d3 = this.doubleValue + random3.nextInt(3) * 2.1 + random3.nextGaussian() * 0.48;
         } else {
            d3 = random3.nextDouble() * Math.PI * 2.0;
         }

         double d4 = floatingTextSettings.minDistance();
         double d5 = floatingTextSettings.maxDistance();
         double d6 = Math.sqrt(d4 * d4 + random3.nextDouble() * (d5 * d5 - d4 * d4));
         double d7 = Math.sin(d3) * d6;
         double d8 = Math.cos(d3) * d6;
         double d9 = floatingTextSettings.minScale() + random3.nextDouble() * (floatingTextSettings.maxScale() - floatingTextSettings.minScale());
         byte b = 1;

         for (FloatingTextParticle floatingTextParticle2 : floatingTextParticles) {
            if (floatingTextParticle2 != floatingTextParticle && floatingTextParticle2.flag) {
               double d10 = d7 - floatingTextParticle2.doubleValue;
               double d11 = d9 - floatingTextParticle2.doubleValue2;
               double d12 = d8 - floatingTextParticle2.doubleValue3;
               if (d10 * d10 + d11 * d11 + d12 * d12 < d2 * d2) {
                  b = 0;
                  break;
               }
            }
         }

         if (b != 0) {
            floatingTextParticle.doubleValue = d7;
            floatingTextParticle.doubleValue2 = d9;
            floatingTextParticle.doubleValue3 = d8;
            return true;
         }
      }

      return false;
   }
}
