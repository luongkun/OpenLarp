package com.larpclient;

public final class WorldChangeDetector {
   private Object lock;
   private Object lock2;
   private boolean flag;

   public boolean hasChanged(Object obj, Object obj2, boolean flag2) {
      int i = this.lock == obj && this.lock2 == obj2 && this.flag == flag2 ? 0 : 1;
      this.lock = obj;
      this.lock2 = obj2;
      this.flag = flag2;
      return i != 0;
   }
}
