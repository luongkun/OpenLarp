package com.larpclient;

public final class TotemClickPlanner {
   public static TotemClickPlanner.Click plan(int i, boolean flag, int i2, boolean flag2, boolean flag3, int i3, boolean flag4) {
      if (i < 0 || !flag || i2 == 40) {
         return null;
      } else if (!flag2) {
         return new TotemClickPlanner.Click(i, 40);
      } else if (flag3 && i3 >= 1 && i3 <= 9 && !flag4) {
         int i4 = i3 - 1;
         return i2 == i4 ? null : new TotemClickPlanner.Click(i, i4);
      } else {
         return null;
      }
   }

   public static boolean isIdle(boolean flag5, boolean flag6, boolean flag7, boolean flag8, boolean flag9, boolean flag10, boolean flag11) {
      return !flag5 && !flag6 && !flag7 && !flag8 && !flag9 && !flag10 && !flag11;
   }

   private TotemClickPlanner() {
   }

   public record Click(int menuSlot, int button) {
   }
}
