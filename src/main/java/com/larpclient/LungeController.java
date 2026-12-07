package com.larpclient;

import java.util.List;
import java.util.Locale;

public final class LungeController {
   public static final int INT_VALUE = 5;
   public static final int INT_VALUE2 = 4;
   public static final int INT_VALUE3 = 1000;

   public static int sprintDelay(boolean flag) {
      return flag ? 4 : 0;
   }

   public static int chargeTicks(int i, float f, float f2, int i2) {
      if (!(f2 <= 0.0F) && f > 0.0F) {
         for (int i3 = 0; i3 < 1000; i3++) {
            if (!((i + i3 + i2) / f < f2)) {
               return i3;
            }
         }

         return 1000;
      } else {
         return 0;
      }
   }

   public static boolean needsReset(LungeController.Snapshot snapshot, boolean flag2, LungeController.SprintState sprintState) {
      return !flag2 && !snapshot.sameItem() && sprintState == LungeController.SprintState.RESET;
   }

   public static int waitTicks(LungeController.Snapshot snapshot2, boolean flag3, LungeController.SprintState sprintState2, int i4, float f3, boolean flag4) {
      return !needsReset(snapshot2, flag3, sprintState2)
         ? chargeTicks(i4, f3, snapshot2.minimum(), sprintDelay(flag4))
         : 1 + chargeTicks(0, snapshot2.delay(), snapshot2.minimum(), flag4 ? 5 : 0);
   }

   public static int cooldownTicks(float f4, float f5) {
      return chargeTicks(0, f4, f5, 5);
   }

   public static LungeController.Snapshot2 plan(
      List<LungeController.Snapshot> list, int i5, LungeController.SprintState sprintState3, int i6, float f6, boolean flag5
   ) {
      LungeController.Snapshot snapshot3 = null;
      int i7 = 1000;

      for (LungeController.Snapshot snapshot4 : list) {
         int i8 = snapshot4.slot() == i5 ? 1 : 0;
         int i9 = waitTicks(snapshot4, i8 != 0, sprintState3, i6, f6, flag5);
         if (snapshot3 == null || isBetter(snapshot4, i8 != 0, i9, snapshot3, snapshot3.slot() == i5, i7)) {
            snapshot3 = snapshot4;
            i7 = i9;
         }
      }

      return snapshot3 == null
         ? null
         : new LungeController.Snapshot2(snapshot3.slot(), i7, snapshot3.slot() != i5, snapshot3.lunge(), needsReset(snapshot3, snapshot3.slot() == i5, sprintState3));
   }

   private static boolean isBetter(LungeController.Snapshot snapshot5, boolean flag6, int i10, LungeController.Snapshot snapshot6, boolean flag7, int i11) {
      if (i10 != i11) {
         return i10 < i11;
      } else if (flag6 != flag7) {
         return flag6;
      } else if (snapshot5.breaks() != snapshot6.breaks()) {
         return !snapshot5.breaks();
      } else if (snapshot5.lunge() != snapshot6.lunge()) {
         return snapshot5.lunge() > snapshot6.lunge();
      } else {
         return snapshot5.durability() != snapshot6.durability() ? snapshot5.durability() > snapshot6.durability() : snapshot5.slot() < snapshot6.slot();
      }
   }

   public static String blockReason(int i12, boolean flag8, boolean flag9, boolean flag10, boolean flag11) {
      if (flag10) {
         return "Lunge does not work while riding";
      } else if (flag11) {
         return "Lunge does not work while gliding";
      } else if (flag9) {
         return "Lunge does not work in water";
      } else {
         return !flag8 && i12 < 7 ? "Lunge needs 7 food (you have " + i12 + ")" : null;
      }
   }

   public static String formatSeconds(int i13) {
      return String.format(Locale.ROOT, "%.2f s", Math.max(0, i13) / 20.0);
   }

   private LungeController() {
   }

   public record Snapshot(int slot, float delay, float minimum, int lunge, int durability, boolean breaks, boolean sameItem) {
   }

   public record Snapshot2(int slot, int ticks, boolean swap, int lunge, boolean resets) {
   }

   public static enum SprintState {
      KEPT,
      RESET;
   }
}
