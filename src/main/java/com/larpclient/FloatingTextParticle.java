package com.larpclient;

public final class FloatingTextParticle {
   public FloatingTextParticle.Phase phase = FloatingTextParticle.Phase.RECYCLE;
   public String text = "";
   public double doubleValue;
   public double doubleValue2;
   public double doubleValue3;
   public double doubleValue4;
   public double doubleValue5;
   public double doubleValue6;
   public double doubleValue7;
   public double doubleValue8;
   public double doubleValue9;
   public double doubleValue10;
   public double doubleValue11;
   public double doubleValue12;
   public double doubleValue13;
   public double doubleValue14 = 1.0;
   public double doubleValue15;
   public double doubleValue16;
   public double doubleValue17;
   public double doubleValue18;
   public double doubleValue19;
   public double x;
   public int intValue;
   public boolean flag;

   public void reset() {
      if (this.phase == FloatingTextParticle.Phase.SPAWNING || this.phase == FloatingTextParticle.Phase.ACTIVE) {
         this.doubleValue15 = this.doubleValue13;
         this.doubleValue12 = 0.0;
         this.phase = FloatingTextParticle.Phase.DESPAWNING;
      }
   }

   public static enum Phase {
      SPAWNING,
      ACTIVE,
      DESPAWNING,
      RECYCLE;
   }
}
