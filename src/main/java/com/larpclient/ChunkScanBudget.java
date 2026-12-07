package com.larpclient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ChunkScanBudget<C> {
   private C lock;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private int intValue5;
   private List<int[]> list = List.of();

   public void reset() {
      this.lock = null;
      this.intValue3 = this.intValue4 = 0;
   }

   public void complete(int i, int i2) {
      if (this.lock != null && this.intValue == i && this.intValue2 == i2) {
         this.lock = null;
      }
   }

   public void schedule(ChunkScanBudget.Callback<C> callback, int i3, int i4, int i5, int i6) {
      if (i5 >= 1 && i5 <= 12 && i6 >= 1 && i6 <= 8) {
         if (this.intValue5 != i5) {
            ArrayList<int[]> list2 = new ArrayList<>();

            for (int i7 = -i5; i7 <= i5; i7++) {
               for (int i8 = -i5; i8 <= i5; i8++) {
                  list2.add(new int[]{i7, i8});
               }
            }

            list2.sort(Comparator.comparingInt(arg -> arg[0] * arg[0] + arg[1] * arg[1]));
            this.list = List.copyOf(list2);
            this.intValue5 = i5;
            this.intValue4 = 0;
         }

         int i12 = 0;
         int i13 = 0;
         int i14 = 0;
         int i9 = 2 * i5 + 1;
         int i10 = i9 * i9;
         if (this.lock != null) {
            i12++;
            if (Math.abs((long)this.intValue - i3) > i5
               || Math.abs((long)this.intValue2 - i4) > i5
               || callback.loaded(this.intValue, this.intValue2) != this.lock) {
               this.lock = null;
            }
         }

         while (i12 < 16 && i13 < 64 && i14 < i6) {
            if (this.lock == null) {
               int i11 = this.intValue4++ % i10;
               this.intValue4 %= i10;
               this.intValue = i3 + this.list.get(i11)[0];
               this.intValue2 = i4 + this.list.get(i11)[1];
               i12++;
               if (!callback.due(this.intValue, this.intValue2)) {
                  continue;
               }

               this.lock = callback.loaded(this.intValue, this.intValue2);
               if (this.lock == null) {
                  continue;
               }

               this.intValue3 = 0;
               callback.begin(this.lock);
            }

            if (this.intValue3 >= callback.sections(this.lock)) {
               callback.finish(this.intValue, this.intValue2);
               this.lock = null;
            } else {
               int i15 = this.intValue3++;
               i13++;
               if (callback.candidate(this.lock, i15)) {
                  i14++;
                  callback.scan(this.lock, i15);
               }
            }
         }
      } else {
         throw new IllegalArgumentException("Invalid chunk scan budget");
      }
   }

   public interface Callback<C> {
      C loaded(int var1, int var2);

      boolean due(int var1, int var2);

      int sections(C var1);

      boolean candidate(C var1, int var2);

      void begin();

      default void begin(C c) {
         this.begin();
      }

      void scan(C var1, int var2);

      void finish(int var1, int var2);
   }
}
