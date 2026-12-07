package com.larpclient;

public final class FloatingTextAnimator {
   public static double smoothstep(double d) {
      d = Math.clamp(d, 0.0, 1.0);
      return d * d * (3.0 - 2.0 * d);
   }

   public static void animate(FloatingTextParticle floatingTextParticle, FloatingTextSettings floatingTextSettings, double d2) {
      floatingTextParticle.doubleValue10 += d2;
      floatingTextParticle.doubleValue12 += d2;
      switch (floatingTextParticle.phase) {
         case SPAWNING:
            floatingTextParticle.doubleValue13 = smoothstep(floatingTextParticle.doubleValue12 / floatingTextSettings.doubleValue12);
            if (floatingTextParticle.doubleValue12 >= floatingTextSettings.doubleValue12) {
               floatingTextParticle.phase = FloatingTextParticle.Phase.ACTIVE;
               floatingTextParticle.doubleValue12 = 0.0;
            }
            break;
         case ACTIVE:
            floatingTextParticle.doubleValue13 = 1.0;
            if (floatingTextParticle.doubleValue10 >= floatingTextParticle.doubleValue11) {
               floatingTextParticle.reset();
            }
            break;
         case DESPAWNING:
            floatingTextParticle.doubleValue13 = floatingTextParticle.doubleValue15 * (1.0 - smoothstep(floatingTextParticle.doubleValue12 / floatingTextSettings.doubleValue13));
            if (floatingTextParticle.doubleValue12 >= floatingTextSettings.doubleValue13) {
               floatingTextParticle.doubleValue13 = 0.0;
               floatingTextParticle.phase = FloatingTextParticle.Phase.RECYCLE;
               floatingTextParticle.flag = false;
            }
            break;
         case RECYCLE:
            floatingTextParticle.doubleValue13 = 0.0;
      }
      double d3 = switch (floatingTextSettings.mood) {
         case STATIC -> 0.0;
         case CALM -> 0.45;
         case FLOATING -> 1.0;
         case DREAMY -> 0.8;
         case CHAOTIC -> 2.0;
      };
      double d4 = floatingTextParticle.doubleValue10 * floatingTextParticle.doubleValue6 * floatingTextSettings.doubleValue10 * (floatingTextSettings.mood == FloatingTextSettings.Mood.DREAMY ? 0.5 : 1.0)
         + floatingTextParticle.doubleValue5;
      floatingTextParticle.doubleValue18 = Math.sin(d4) * floatingTextSettings.doubleValue9 * d3;
      floatingTextParticle.doubleValue17 = Math.sin(d4 * 0.63) * floatingTextSettings.doubleValue9 * d3 * 0.35;
      floatingTextParticle.doubleValue19 = Math.cos(d4 * 0.77) * floatingTextSettings.doubleValue9 * d3 * 0.25;
      floatingTextParticle.x = Math.sin(d4 * 0.7) * Math.toRadians(floatingTextSettings.doubleValue11) * d3;
      double d5 = floatingTextSettings.mood == FloatingTextSettings.Mood.DREAMY ? 0.045 : 0.012;
      floatingTextParticle.doubleValue14 = (0.7 + 0.3 * floatingTextParticle.doubleValue13) * (1.0 + Math.sin(d4 * 0.65) * d5 * d3);
      if (floatingTextSettings.mood != FloatingTextSettings.Mood.STATIC) {
         floatingTextParticle.doubleValue18 = floatingTextParticle.doubleValue18 - (1.0 - floatingTextParticle.doubleValue13) * 0.12;
      }
   }

   private FloatingTextAnimator() {
   }
}
