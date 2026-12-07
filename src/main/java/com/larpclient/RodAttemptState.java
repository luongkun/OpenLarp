package com.larpclient;

public final class RodAttemptState {
   private RodAttemptState.Phase phase = RodAttemptState.Phase.IDLE;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private long longValue;
   private long longValue2;
   private long z;
   private int intValue;

   public RodAttemptState.Phase getPhase() {
      return this.phase;
   }

   public boolean isActive() {
      return this.phase != RodAttemptState.Phase.IDLE;
   }

   public void markHooked(long l) {
      this.reset();
      this.flag3 = true;
      this.z = l + 250000000L;
   }

   public boolean isHookExpired(long l2) {
      if (this.flag3 && l2 - this.z >= 0L) {
         this.flag3 = false;
      }

      return !this.flag3;
   }

   public void markThrown(long l3) {
      if (!this.isActive()) {
         this.flag = true;
         this.longValue = l3 + 250000000L;
      }
   }

   public boolean isThrowPending(long l4) {
      if (this.flag && l4 - this.longValue >= 0L) {
         this.flag = false;
      }

      return this.flag;
   }

   public void begin(long l5, long l6, boolean flag4) {
      if (this.isActive()) {
         throw new IllegalStateException("Rod attempt already active");
      } else {
         this.flag = false;
         this.flag2 = flag4;
         this.longValue2 = l5 + l6;
         this.intValue = 0;
         this.phase = RodAttemptState.Phase.SPAWN;
      }
   }

   public RodAttemptState.Action decide(long l7, boolean flag5, boolean flag6, boolean flag7, boolean flag8, boolean flag9) {
      if (!this.isActive()) {
         return RodAttemptState.Action.WAIT;
      } else if (l7 - this.longValue2 < 0L && ++this.intValue < 60) {
         if (this.phase == RodAttemptState.Phase.SPAWN) {
            if (!flag5) {
               return RodAttemptState.Action.WAIT;
            }

            this.phase = RodAttemptState.Phase.FLIGHT;
         }

         if (!flag5 || flag7) {
            return RodAttemptState.Action.RESTORE;
         } else if (this.phase == RodAttemptState.Phase.REMOVE) {
            return RodAttemptState.Action.WAIT;
         } else if (!flag6) {
            return !flag8 && !flag9 ? RodAttemptState.Action.WAIT : RodAttemptState.Action.RESTORE;
         } else if (!this.flag2) {
            return RodAttemptState.Action.RESTORE;
         } else {
            this.phase = RodAttemptState.Phase.REEL;
            return RodAttemptState.Action.REEL;
         }
      } else {
         return RodAttemptState.Action.RESTORE;
      }
   }

   public void confirmHook() {
      if (this.phase != RodAttemptState.Phase.REEL) {
         throw new IllegalStateException("No confirmed rod hook");
      } else {
         this.phase = RodAttemptState.Phase.REMOVE;
      }
   }

   public void reset() {
      this.phase = RodAttemptState.Phase.IDLE;
      this.flag = false;
      this.flag3 = false;
      this.intValue = 0;
   }

   public static enum Action {
      WAIT,
      RESTORE,
      REEL;
   }

   public static enum Phase {
      IDLE,
      SPAWN,
      FLIGHT,
      REEL,
      REMOVE;
   }

   public static final class State {
      private int intValue = -1;
      private int intValue2;

      public void select(int i) {
         if (i == this.intValue) {
            this.intValue2 = 0;
         } else if (++this.intValue2 >= 10) {
            this.intValue = -1;
            this.intValue2 = 0;
         }
      }

      public boolean isExpired(int i2) {
         return i2 >= 0 && i2 != this.intValue;
      }

      public void selectSlot(int i3) {
         this.intValue = i3;
         this.intValue2 = 0;
      }

      public void clear() {
         this.intValue = -1;
         this.intValue2 = 0;
      }
   }
}
