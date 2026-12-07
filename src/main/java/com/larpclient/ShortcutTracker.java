package com.larpclient;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

public final class ShortcutTracker<T> {
   private final boolean[] booleans;
   private final boolean[] booleans2;
   private final boolean[] booleans3;
   private final LinkedHashSet<T> objectSet = new LinkedHashSet<>();

   public ShortcutTracker(int i) {
      this.booleans = new boolean[i];
      this.booleans2 = new boolean[i];
      this.booleans3 = new boolean[i];
   }

   public void markPressed(int i2) {
      if (i2 > 0 && i2 < this.booleans3.length) {
         this.booleans3[i2] = true;
      }
   }

   public void markReleased(int i3) {
      if (i3 > 0 && i3 < this.booleans3.length) {
         this.booleans[i3] = true;
         this.booleans3[i3] = false;
      }
   }

   public void clearPressed() {
      Arrays.fill(this.booleans3, false);
   }

   public void clear() {
      this.objectSet.clear();
      Arrays.fill(this.booleans2, false);
   }

   public void add(T t) {
      if (t != null) {
         this.objectSet.add(t);
      }
   }

   public void recordValue(T t2, int i4, boolean flag) {
      if (i4 > 0 && i4 < this.booleans2.length) {
         this.booleans2[i4] = flag;
         if (this.booleans3[i4] || flag && !this.booleans[i4]) {
            this.add(t2);
         }
      }
   }

   public List<T> drain() {
      System.arraycopy(this.booleans2, 0, this.booleans, 0, this.booleans2.length);
      this.clearPressed();
      return List.copyOf(this.objectSet);
   }
}
