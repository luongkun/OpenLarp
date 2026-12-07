package com.larpclient;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class HoldHistory {
   private final ArrayDeque<Runnable> runnables = new ArrayDeque<>();
   private final int intValue;
   private long longValue;
   private boolean flag;
   private boolean flag2;

   public HoldHistory(int i) {
      if (i < 1) {
         throw new IllegalArgumentException("capacity");
      } else {
         this.intValue = i;
      }
   }

   public void begin(long l, long l2) {
      if (!this.flag && !this.flag2 && this.runnables.isEmpty() && l2 >= 0L) {
         this.longValue = l + l2;
         this.flag = true;
      } else {
         throw new IllegalStateException("Invalid hold start");
      }
   }

   public boolean addAction(Runnable task) {
      if (this.flag && !this.flag2 && this.runnables.size() < this.intValue) {
         this.runnables.addLast(Objects.requireNonNull(task));
         return true;
      } else {
         return false;
      }
   }

   public boolean isElapsed(long l3) {
      return this.flag && l3 - this.longValue >= 0L;
   }

   public boolean isHolding() {
      return this.flag;
   }

   public boolean isReleased() {
      return this.flag2;
   }

   public int size() {
      return this.runnables.size();
   }

   public void drain(BooleanSupplier condition) {
      if (!this.flag2) {
         this.flag = false;
         this.flag2 = true;

         try {
            while (!this.runnables.isEmpty() && condition.getAsBoolean()) {
               this.runnables.removeFirst().run();
            }
         } finally {
            this.runnables.clear();
            this.flag2 = false;
            this.longValue = 0L;
         }
      }
   }

   public void reset() {
      this.runnables.clear();
      this.flag = false;
      this.longValue = 0L;
   }
}
