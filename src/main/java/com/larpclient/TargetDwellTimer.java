package com.larpclient;

public final class TargetDwellTimer {
   private Object lock;
   private long longValue;
   private long longValue2;
   private long longValue3 = Long.MIN_VALUE;

   public boolean hasDwelled(Object obj, long l, int i) {
      if (obj == null) {
         this.reset();
         return false;
      } else {
         if (obj != this.lock || l < this.longValue2) {
            this.lock = obj;
            this.longValue = l;
            this.longValue3 = Long.MIN_VALUE;
         }

         this.longValue2 = l;
         return l != this.longValue3 && l - this.longValue >= Math.max(0, i);
      }
   }

   public void refresh(Object obj2, long l2) {
      if (obj2 == this.lock) {
         this.longValue = this.longValue2 = this.longValue3 = l2;
      }
   }

   public void reset() {
      this.lock = null;
      this.longValue = this.longValue2 = 0L;
      this.longValue3 = Long.MIN_VALUE;
   }
}
