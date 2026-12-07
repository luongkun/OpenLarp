package com.larpclient;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class DurationHistory {
   private final ArrayDeque<DurationHistory.DeadlineAction> deadlineActions = new ArrayDeque<>();
   private final int intValue;
   private boolean flag;

   public DurationHistory(int i) {
      if (i < 1) {
         throw new IllegalArgumentException("capacity");
      } else {
         this.intValue = i;
      }
   }

   public boolean schedule(long l, long l2, Runnable task) {
      if (l2 < 0L) {
         throw new IllegalArgumentException("duration");
      } else if (!this.flag && this.deadlineActions.size() < this.intValue) {
         this.deadlineActions.addLast(new DurationHistory.DeadlineAction(l + l2, Objects.requireNonNull(task)));
         return true;
      } else {
         return false;
      }
   }

   public int size() {
      return this.deadlineActions.size();
   }

   public boolean isRunning() {
      return this.flag;
   }

   public void clear() {
      this.deadlineActions.clear();
   }

   public void tick(long l3, boolean flag2, BooleanSupplier condition) {
      if (!this.flag) {
         this.flag = true;

         try {
            while (!this.deadlineActions.isEmpty() && condition.getAsBoolean() && (flag2 || l3 - this.deadlineActions.peekFirst().deadline() >= 0L)) {
               this.deadlineActions.removeFirst().action().run();
            }

            if (!condition.getAsBoolean()) {
               this.deadlineActions.clear();
            }
         } catch (Error | RuntimeException e) {
            this.deadlineActions.clear();
            throw e;
         } finally {
            this.flag = false;
         }
      }
   }

   private record DeadlineAction(long deadline, Runnable action) {
   }
}
