package com.larpclient;

public final class PearlCatchAttempt {
   public static final int INT_VALUE = 30;
   private PearlCatchAttempt.Phase phase = PearlCatchAttempt.Phase.IDLE;
   private boolean flag;
   private long longValue;
   private long longValue2;
   private long longValue3 = -1L;

   public PearlCatchAttempt.Phase getPhase() {
      return this.phase;
   }

   public boolean isActive() {
      return this.phase != PearlCatchAttempt.Phase.IDLE;
   }

   public boolean tryFire() {
      if (this.isActive()) {
         return false;
      } else {
         this.flag = true;
         return true;
      }
   }

   public boolean consumeFired() {
      boolean flag2 = this.flag;
      this.flag = false;
      return flag2;
   }

   public void markLanding(long l) {
      if (this.longValue3 < 0L) {
         this.longValue3 = l;
      }
   }

   public boolean hasLanded() {
      return this.longValue3 >= 0L;
   }

   public boolean isLandingStale(long l2) {
      return this.longValue3 >= 0L && l2 - this.longValue3 > 30L;
   }

   public void clearLanding() {
      this.longValue3 = -1L;
   }

   public void begin(long l3, int i) {
      if (this.isActive()) {
         throw new IllegalStateException("Pearl catch already active");
      } else {
         this.flag = false;
         this.longValue3 = -1L;
         this.phase = PearlCatchAttempt.Phase.PEARL;
         this.longValue = l3 + i;
      }
   }

   public void onPearl(long l4, int i2) {
      if (this.phase != PearlCatchAttempt.Phase.PEARL) {
         throw new IllegalStateException("No pearl throw pending");
      } else {
         this.phase = PearlCatchAttempt.Phase.CHARGE;
         this.longValue2 = l4;
         this.longValue = l4 + i2;
      }
   }

   public void onCharge(long l5, int i3) {
      if (this.phase != PearlCatchAttempt.Phase.CHARGE) {
         throw new IllegalStateException("No wind charge pending");
      } else {
         this.longValue = l5 + i3;
      }
   }

   public void cancelCharge() {
      if (this.phase != PearlCatchAttempt.Phase.CHARGE) {
         throw new IllegalStateException("No wind charge pending");
      } else {
         this.phase = PearlCatchAttempt.Phase.IDLE;
      }
   }

   public long chargeTicks(long l6) {
      return this.phase == PearlCatchAttempt.Phase.CHARGE ? l6 - this.longValue2 : -1L;
   }

   public boolean isTimedOut(long l7) {
      return this.isActive() && l7 - this.longValue >= 0L;
   }

   public void reset() {
      this.phase = PearlCatchAttempt.Phase.IDLE;
      this.flag = false;
      this.longValue3 = -1L;
   }

   public static enum Phase {
      IDLE,
      PEARL,
      CHARGE;
   }
}
