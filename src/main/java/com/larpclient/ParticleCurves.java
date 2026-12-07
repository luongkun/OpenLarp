package com.larpclient;

public final class ParticleCurves {
   public static double smoothstep(double d) {
      d = Math.clamp(d, 0.0, 1.0);
      return d * d * (3.0 - 2.0 * d);
   }

   private ParticleCurves() {
   }

   public static enum FadeCurve {
      LINEAR,
      SMOOTH,
      FADE_IN_OUT,
      HOLD_FADE,
      QUICK_FADE;

      public double apply(double d2) {
         d2 = Math.clamp(d2, 0.0, 1.0);

         return switch (this) {
            case LINEAR -> 1.0 - d2;
            case SMOOTH -> ParticleCurves.smoothstep(Math.min(d2 / 0.08, 1.0)) * ParticleCurves.smoothstep(1.0 - d2);
            case FADE_IN_OUT -> ParticleCurves.smoothstep(Math.min(d2 / 0.15, 1.0)) * ParticleCurves.smoothstep(Math.min((1.0 - d2) / 0.55, 1.0));
            case HOLD_FADE -> ParticleCurves.smoothstep(Math.min(d2 / 0.06, 1.0)) * ParticleCurves.smoothstep(Math.min((1.0 - d2) / 0.3, 1.0));
            case QUICK_FADE -> ParticleCurves.smoothstep(Math.min(d2 / 0.04, 1.0)) * Math.pow(1.0 - d2, 3.0);
         };
      }
   }

   public static enum ScaleCurve {
      CONSTANT,
      SHRINK,
      GROW,
      POP,
      PULSE;

      public double apply(double d3) {
         d3 = Math.clamp(d3, 0.0, 1.0);

         return switch (this) {
            case CONSTANT -> 1.0;
            case SHRINK -> 1.0 - d3;
            case GROW -> 0.15 + 0.85 * ParticleCurves.smoothstep(d3);
            case POP -> (d3 < 0.16 ? 1.18 * ParticleCurves.smoothstep(d3 / 0.16) : 1.0 + 0.18 * Math.exp(-(d3 - 0.16) * 15.0))
               * Math.min(1.0, (1.0 - d3) / 0.25);
            case PULSE -> (0.8 + 0.2 * Math.sin(d3 * Math.PI * 6.0)) * Math.min(1.0, d3 / 0.08);
         };
      }
   }
}
