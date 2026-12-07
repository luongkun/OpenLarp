package com.larpclient;

public final class InventorySlotSnapshot {
   private final int[] ints = new int[36];
   private final boolean[] booleans = new boolean[36];
   private long longValue = -1L;
   private long longValue2 = -1L;
   private long longValue3;
   private int[] ints2;

   public InventorySlotSnapshot() {
      int i = 0;

      while (i < 36) {
         this.ints[i] = i++;
      }
   }

   public int[] diffBetween(long l, long l2) {
      if (this.ints2 != null && l == this.longValue && l2 == this.longValue2) {
         return this.ints2;
      } else {
         boolean[] flags = new boolean[36];
         boolean[] flags2 = new boolean[36];

         for (int i2 = 0; i2 < 36; i2++) {
            flags[i2] = (l & 1L << i2) != 0L;
            flags2[i2] = (l2 & 1L << i2) != 0L;
         }

         this.diff(flags, flags2);
         this.longValue = l;
         this.longValue2 = l2;
         this.ints2 = this.snapshotFlags(flags2);
         this.longValue3++;
         return this.ints2;
      }
   }

   public long getStamp() {
      return this.longValue3;
   }

   public void restore(int[] is) {
      if (is.length != 36) {
         throw new IllegalArgumentException("Expected 36 slots");
      } else {
         System.arraycopy(is, 0, this.ints, 0, 36);
         this.ints2 = null;
      }
   }

   public void diff(boolean[] flags3, boolean[] flags4) {
      this.ints2 = null;
      if (flags3.length == 36 && flags4.length == 36) {
         boolean[] flags5 = new boolean[36];

         for (int i3 = 0; i3 < 36; i3++) {
            int i4 = this.ints[i3];
            if (i4 >= 0 && !flags4[i4] && !flags5[i4]) {
               flags5[i4] = true;
            } else {
               this.ints[i3] = -1;
               this.booleans[i3] = false;
            }
         }

         for (int i6 = 0; i6 < 9; i6++) {
            if (this.ints[i6] < 0) {
               for (int i8 = 9; i8 < 36; i8++) {
                  int i5 = this.ints[i8];
                  if (i5 >= 0 && flags3[i5] && !this.booleans[i8]) {
                     this.ints[i6] = i5;
                     this.ints[i8] = -1;
                     break;
                  }
               }
            }
         }

         for (int i7 = 0; i7 < 36; i7++) {
            if (!flags4[i7] && !flags5[i7]) {
               int i9 = this.ints[i7] < 0 ? i7 : this.freeSlot();
               if (i9 < 0) {
                  break;
               }

               this.ints[i9] = i7;
               flags5[i7] = true;
            }
         }
      } else {
         throw new IllegalArgumentException("Expected 36 slots");
      }
   }

   private int freeSlot() {
      for (int i10 = 0; i10 < 36; i10++) {
         if (this.ints[i10] < 0) {
            return i10;
         }
      }

      return -1;
   }

   public int[] snapshotFlags(boolean[] flags6) {
      int[] is2 = (int[])this.ints.clone();

      for (int i11 = 0; i11 < 36; i11++) {
         if (is2[i11] >= 0 && flags6[is2[i11]]) {
            is2[i11] = -1;
         }
      }

      return is2;
   }

   public void assignSlot(int i12, int i13) {
      if (i12 >= 0 && i12 < 36 && i13 >= 0 && i13 < 36) {
         this.ints2 = null;
         int i14 = this.ints[i12];
         byte b = 0;

         for (int i15 = 0; i15 < 36; i15++) {
            if (i15 != i12 && this.ints[i15] == i13) {
               this.ints[i15] = i14;
               this.booleans[i15] = false;
               b = 1;
               break;
            }
         }

         this.ints[i12] = i13;
         this.booleans[i12] = true;
         if (b == 0 && i14 >= 0 && i14 != i13) {
            int i16 = this.freeSlot();
            if (i16 >= 0) {
               this.ints[i16] = i14;
               this.booleans[i16] = false;
            }
         }
      }
   }

   public void setSlot(int i17, int i18) {
      this.ints2 = null;

      for (int i19 = 0; i19 < 36; i19++) {
         if (this.ints[i19] == i17) {
            this.ints[i19] = i18;
         } else if (this.ints[i19] == i18) {
            this.ints[i19] = i17;
         }
      }
   }
}
