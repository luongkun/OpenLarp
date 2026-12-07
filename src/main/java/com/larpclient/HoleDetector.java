package com.larpclient;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class HoleDetector {
   public static final int INT_VALUE = 4;

   public static boolean isEnclosed(BlockPos pos, int i, HoleDetector.BlockLookup blockLookup) {
      int i2 = i == 1 ? 1 : 0;
      int i3 = i == 2 ? 1 : 0;
      int i4 = i == 0 ? 1 : 3;

      for (int i5 = 0; i5 < i4; i5++) {
         BlockPos pos2 = pos.add(i2 * i5, 0, i3 * i5);
         if (blockLookup.stateAt(pos2) != HoleDetector.CellState.OPEN) {
            return false;
         }

         if (i != 2 && (blockLookup.stateAt(pos2.north()) != HoleDetector.CellState.FULL || blockLookup.stateAt(pos2.south()) != HoleDetector.CellState.FULL)) {
            return false;
         }

         if (i != 1 && (blockLookup.stateAt(pos2.east()) != HoleDetector.CellState.FULL || blockLookup.stateAt(pos2.west()) != HoleDetector.CellState.FULL)) {
            return false;
         }
      }

      return i == 0
         || blockLookup.stateAt(pos.add(-i2, 0, -i3)) == HoleDetector.CellState.FULL
            && blockLookup.stateAt(pos.add(i2 * 3, 0, i3 * 3)) == HoleDetector.CellState.FULL;
   }

   public static int depth(BlockPos pos3, int i6, HoleDetector.BlockLookup blockLookup2) {
      if (pos3.getY() <= i6 - 3 && blockLookup2.stateAt(pos3) == HoleDetector.CellState.OPEN) {
         for (int i7 = 0; i7 < 3; i7++) {
            byte b = 1;

            for (int i8 = 0; i8 < 4; i8++) {
               if (!isEnclosed(pos3.up(i8), i7, blockLookup2)) {
                  b = 0;
                  break;
               }
            }

            if (b != 0) {
               return i7;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static Box holeBox(BlockPos pos4, int i9) {
      return new Box(pos4.getX(), pos4.getY(), pos4.getZ(), pos4.getX() + (i9 == 1 ? 3 : 1), pos4.getY() + 4, pos4.getZ() + (i9 == 2 ? 3 : 1));
   }

   private HoleDetector() {
   }

   @FunctionalInterface
   public interface BlockLookup {
      HoleDetector.CellState stateAt(BlockPos var1);
   }

   public static enum CellState {
      OPEN,
      FULL,
      UNKNOWN;
   }
}
