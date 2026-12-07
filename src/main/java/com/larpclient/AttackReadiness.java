package com.larpclient;

public final class AttackReadiness {
   public static AttackReadiness.State evaluate(int i, boolean flag, boolean flag2) {
      if (flag && i >= 0 && i <= 20) {
         return flag2 ? AttackReadiness.State.READY : AttackReadiness.State.WAIT;
      } else {
         return AttackReadiness.State.CANCEL;
      }
   }

   private AttackReadiness() {
   }

   public static enum State {
      CANCEL,
      WAIT,
      READY;
   }
}
