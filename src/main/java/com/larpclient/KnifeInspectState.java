package com.larpclient;

public final class KnifeInspectState {
   private static final double DOUBLE_VALUE = 0.5;
   private Object lock;
   private KnifeType knifeType;
   private KnifeInspectState.Phase phase = KnifeInspectState.Phase.IDLE;
   private double z;
   private double doubleValue = Double.NaN;
   private double doubleValue2;
   private final KnifeInspectState.Pose pose = new KnifeInspectState.Pose();

   public KnifeInspectState.Phase getPhase() {
      return this.phase;
   }

   public void reset() {
      this.lock = null;
      this.knifeType = null;
      this.doubleValue = Double.NaN;
      this.phase = KnifeInspectState.Phase.IDLE;
   }

   public void attack() {
      if (this.lock != null) {
         this.phase = KnifeInspectState.Phase.ATTACK;
      }
   }

   public boolean isAnimating(double d, double d2) {
      if (this.lock != null && this.phase == KnifeInspectState.Phase.IDLE) {
         this.phase = KnifeInspectState.Phase.INSPECT;
         this.z = d;
         this.doubleValue2 = this.knifeType.doubleValue2 / (this.knifeType.doubleValue3 * Math.clamp(Double.isFinite(d2) ? d2 : 2.0, 0.5, 2.0));
         return true;
      } else {
         return false;
      }
   }

   public KnifeInspectState.Pose pose(Object obj, KnifeType knifeType2, double d3, float f, boolean flag2) {
      int i = this.pose.intValue == 2 ? 1 : 0;
      this.pose.reset();
      if (obj == null) {
         this.reset();
         return this.pose;
      } else {
         if (!Double.isFinite(d3)) {
            d3 = 0.0;
         }

         if (obj != this.lock || knifeType2 != this.knifeType) {
            i = 0;
            this.lock = obj;
            this.knifeType = knifeType2;
            this.phase = KnifeInspectState.Phase.EQUIP;
            this.z = d3;
         } else if (Double.isFinite(this.doubleValue) && (d3 < this.doubleValue || d3 - this.doubleValue > 0.500001)) {
            i = 0;
            this.phase = KnifeInspectState.Phase.IDLE;
         }

         this.doubleValue = d3;
         f = Float.isFinite(f) ? Math.clamp(f, 0.0F, 1.0F) : 0.0F;
         this.pose.flag = i != 0 && (this.phase == KnifeInspectState.Phase.ATTACK || f > 0.0F);
         if (f > 0.0F) {
            this.phase = KnifeInspectState.Phase.ATTACK;
         } else if (this.phase == KnifeInspectState.Phase.ATTACK) {
            this.phase = KnifeInspectState.Phase.IDLE;
         }

         if (this.phase == KnifeInspectState.Phase.EQUIP) {
            float f2 = (float)Math.clamp((d3 - this.z) / this.knifeType.doubleValue, 0.0, 1.0);
            this.pose.intValue = 1;
            this.pose.floatValue2 = f2;
            if (f2 >= 1.0F) {
               this.phase = KnifeInspectState.Phase.IDLE;
            }
         } else if (this.phase == KnifeInspectState.Phase.INSPECT) {
            float f3 = (float)Math.clamp((d3 - this.z) / this.doubleValue2, 0.0, 1.0);
            this.pose.intValue = 2;
            this.pose.floatValue2 = f3;
            if (f3 >= 1.0F) {
               this.phase = KnifeInspectState.Phase.IDLE;
               this.pose.reset();
            }
         } else if (this.phase == KnifeInspectState.Phase.ATTACK) {
            this.pose.intValue = 3;
            this.pose.floatValue2 = f;
         }

         if (flag2 && this.phase == KnifeInspectState.Phase.IDLE) {
            this.pose.floatValue = this.pose.floatValue + 0.003F * (float)Math.sin(d3 * 1.8);
         }

         return this.pose;
      }
   }

   public static enum Phase {
      EQUIP,
      IDLE,
      INSPECT,
      ATTACK;
   }

   public static final class Pose {
      public float floatValue;
      public float floatValue2;
      public int intValue;
      public boolean flag;

      private void reset() {
         this.floatValue = this.floatValue2 = 0.0F;
         this.intValue = 0;
         this.flag = false;
      }
   }
}
