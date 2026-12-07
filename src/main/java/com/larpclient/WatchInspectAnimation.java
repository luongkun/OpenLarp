package com.larpclient;

public final class WatchInspectAnimation {
   public static final double DOUBLE_VALUE = 0.14;
   private static final WatchInspectAnimation.PhaseWeight PHASE_WEIGHT = new WatchInspectAnimation.PhaseWeight(0.0F, 0.0F);
   private float floatValue;
   private float floatValue2;
   private float floatValue3;
   private double doubleValue = Double.NaN;

   public void reset() {
      this.floatValue = this.floatValue2 = this.floatValue3 = 0.0F;
      this.doubleValue = Double.NaN;
   }

   public WatchInspectAnimation.PhaseWeight weightFor(KnifeInspectState.Pose pose, double d) {
      if (pose.intValue == 2) {
         this.doubleValue = Double.NaN;
         this.floatValue = pose.floatValue2;
         this.floatValue2 = KnifeInspectPose.ease(this.floatValue);
         return new WatchInspectAnimation.PhaseWeight(this.floatValue, this.floatValue2);
      } else {
         if (pose.flag && this.floatValue2 > 0.0F) {
            this.doubleValue = d;
            this.floatValue3 = this.floatValue2;
            ClientLog.debug("SwordModels", "Watch inspect interrupted at phase {}, releasing over {}s", String.format("%.2f", this.floatValue), 0.14);
         }

         this.floatValue2 = 0.0F;
         if (Double.isFinite(this.doubleValue) && Double.isFinite(d)) {
            float f = (float)Math.clamp((d - this.doubleValue) / 0.14, 0.0, 1.0);
            if (!(f >= 1.0F) && !(d < this.doubleValue)) {
               float f2 = 1.0F - f * f * (3.0F - 2.0F * f);
               return new WatchInspectAnimation.PhaseWeight(this.floatValue, this.floatValue3 * f2);
            } else {
               this.doubleValue = Double.NaN;
               return PHASE_WEIGHT;
            }
         } else {
            return PHASE_WEIGHT;
         }
      }
   }

   public record PhaseWeight(float phase, float weight) {
   }
}
