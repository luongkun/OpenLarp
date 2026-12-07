package com.larpclient;

import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class TerrainAlterationCheck {
   public static boolean isAltered(BlockPos pos, ToIntFunction<BlockPos> toIntFunction, Function<BlockPos, BlockState> fn) {
      int i = toIntFunction.applyAsInt(pos);
      if (i >= 3 && i <= 5 && !isPlayerMade(fn.apply(pos))) {
         byte b = 0;

         for (Direction direction : Direction.values()) {
            BlockPos pos2 = pos.offset(direction);
            int i2 = toIntFunction.applyAsInt(pos2);
            if (i2 < 0 || i2 > i || isPlayerMade(fn.apply(pos2))) {
               return false;
            }

            b = (byte)(b | (i2 == i - 1 ? 1 : 0));
         }

         return b != 0;
      } else {
         return false;
      }
   }

   private static boolean isPlayerMade(BlockState state) {
      return state.getLuminance() > 0 || state.isOf(Blocks.MAGMA_BLOCK) || state.isOf(Blocks.CRYING_OBSIDIAN);
   }

   private TerrainAlterationCheck() {
   }
}
