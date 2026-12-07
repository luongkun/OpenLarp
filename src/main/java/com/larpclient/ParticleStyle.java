package com.larpclient;

import net.minecraft.util.math.Vec3d;

public final class ParticleStyle {
   public ParticleStyle.Physics physics = ParticleStyle.Physics.NONE;
   public double doubleValue = Double.NaN;
   public Vec3d y = new Vec3d(0.0, 1.0, 0.0);
   public ParticleStyle.Atlas atlas = ParticleStyle.Atlas.DEFAULT;
   public ParticleStyle.EmitterShape emitterShape = ParticleStyle.EmitterShape.POINT;
   public ParticleEmitterEngine.Shape shape = ParticleEmitterEngine.Shape.Glow;
   public ParticleStyle.Blend blend = ParticleStyle.Blend.ADDITIVE;
   public ParticleCurves.FadeCurve fadeCurve = ParticleCurves.FadeCurve.SMOOTH;
   public ParticleCurves.ScaleCurve scaleCurve = ParticleCurves.ScaleCurve.POP;
   public int intValue = 8;
   public int intValue2 = -1;
   public int intValue3 = -1;
   public int intValue4;
   public double x = 0.3;
   public double doubleValue2 = 0.65;
   public double doubleValue3 = 0.04;
   public double doubleValue4 = 0.1;
   public double z = 1.0;
   public double doubleValue5 = 1.0;
   public double doubleValue6 = 1.0;
   public double doubleValue7 = 0.7;
   public double doubleValue8 = 1.0;
   public double doubleValue9 = 0.3;
   public double doubleValue10 = 0.4;
   public double doubleValue11 = 1.2;
   public double doubleValue12;
   public double doubleValue13 = 0.2;
   public double doubleValue14;
   public double doubleValue15 = 3.0;
   public double doubleValue16;
   public double doubleValue17;
   public double doubleValue18;
   public double doubleValue19 = 1.0;
   public double doubleValue20 = 0.035;
   public double doubleValue21;
   public double doubleValue22;
   public double doubleValue23;
   public double doubleValue24 = 5.0;
   public int intValue5 = 2048;
   public double doubleValue25 = Double.NaN;
   public boolean flag;
   public boolean flag2;
   public double doubleValue26 = 1.0;
   public double doubleValue27 = Double.NaN;
   public boolean flag3 = true;

   public static enum Atlas {
      DEFAULT("effects.png"),
      HITFX("hitfx.png"),
      BLOOM("bloom.png");

      public final String text;

      private Atlas(String text2) {
         this.text = text2;
      }
   }

   public static enum Blend {
      ALPHA,
      ADDITIVE,
      PREMULTIPLIED_ALPHA;
   }

   public static enum EmitterShape {
      POINT,
      BOX,
      SPHERE,
      CYLINDER,
      RING;
   }

   public static enum Physics {
      NONE,
      BOUNCE,
      SETTLE;
   }
}
