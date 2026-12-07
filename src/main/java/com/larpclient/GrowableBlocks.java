package com.larpclient;

import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos.Mutable;

public final class GrowableBlocks {
   public static boolean isCrop(BlockState state2) {
      return state2.isOf(Blocks.KELP)
         || state2.isOf(Blocks.KELP_PLANT)
         || state2.isOf(Blocks.BAMBOO)
         || state2.isOf(Blocks.SWEET_BERRY_BUSH)
         || state2.isOf(Blocks.VINE)
         || state2.isOf(Blocks.POINTED_DRIPSTONE);
   }

   public static GrowableBlocks.Kind classify(BlockState state3, BlockPos pos, Function<BlockPos, BlockState> fn) {
      if (!state3.isOf(Blocks.KELP) && !state3.isOf(Blocks.KELP_PLANT)) {
         if (state3.isOf(Blocks.BAMBOO)) {
            if (fn.apply(pos.down()).isOf(Blocks.BAMBOO)) {
               return null;
            } else {
               return runLength(pos, Direction.UP, fn, Blocks.BAMBOO) >= 12 ? GrowableBlocks.Kind.BAMBOO : null;
            }
         } else if (state3.isOf(Blocks.SWEET_BERRY_BUSH)) {
            return state3.get(Properties.AGE_3) == 3 ? GrowableBlocks.Kind.BERRIES : null;
         } else if (state3.isOf(Blocks.VINE)) {
            if (fn.apply(pos.up()).isOf(Blocks.VINE)) {
               return null;
            } else {
               return runLength(pos, Direction.DOWN, fn, Blocks.VINE) >= 7 ? GrowableBlocks.Kind.VINES : null;
            }
         } else if (state3.isOf(Blocks.POINTED_DRIPSTONE) && state3.get(Properties.VERTICAL_DIRECTION) == Direction.DOWN) {
            BlockState state4 = fn.apply(pos.up());
            if (state4.isOf(Blocks.POINTED_DRIPSTONE) && state4.get(Properties.VERTICAL_DIRECTION) == Direction.DOWN) {
               return null;
            } else {
               return runLength(
                        pos,
                        Direction.DOWN,
                        arg -> {
                           BlockState state5 = fn.apply(arg);
                           return state5.isOf(Blocks.POINTED_DRIPSTONE) && state5.get(Properties.VERTICAL_DIRECTION) != Direction.DOWN
                              ? Blocks.AIR.getDefaultState()
                              : state5;
                        },
                        Blocks.POINTED_DRIPSTONE
                     )
                     >= 5
                  ? GrowableBlocks.Kind.DRIPSTONE
                  : null;
            }
         } else {
            return null;
         }
      } else if (isKelp(fn.apply(pos.up()))) {
         return null;
      } else {
         int i = runLength(pos, Direction.DOWN, fn, Blocks.KELP, Blocks.KELP_PLANT);
         return i >= 14 || state3.isOf(Blocks.KELP) && state3.get(Properties.AGE_25) == 25 && i >= 8 ? GrowableBlocks.Kind.KELP : null;
      }
   }

   private static boolean isKelp(BlockState state6) {
      return state6.isOf(Blocks.KELP) || state6.isOf(Blocks.KELP_PLANT);
   }

   public static int runLength(BlockPos pos2, Direction direction, Function<BlockPos, BlockState> fn2, Block... var3) {
      int i2 = 1;

      for (Mutable mutable = pos2.mutableCopy(); i2 < 40; i2++) {
         mutable.move(direction);
         BlockState state7 = fn2.apply(mutable);
         byte b = 0;

         for (Block block2 : var3) {
            if (state7.isOf(block2)) {
               b = 1;
               break;
            }
         }

         if (b == 0) {
            break;
         }
      }

      return i2;
   }

   public static boolean isGrowable(BlockState state8, int i3, BlockPos pos3, Function<BlockPos, BlockState> fn3) {
      if (i3 == 5 && (state8.isAir() || state8.isOf(Blocks.AMETHYST_CLUSTER))) {
         for (int i4 = -1; i4 <= 1; i4++) {
            for (int i5 = -1; i5 <= 1; i5++) {
               for (int i6 = -1; i6 <= 1; i6++) {
                  if (i4 != 0 || i5 != 0 || i6 != 0) {
                     BlockState state9 = fn3.apply(pos3.add(i4, i5, i6));
                     if (state9.isOf(Blocks.AMETHYST_BLOCK) || state9.isOf(Blocks.BUDDING_AMETHYST)) {
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private GrowableBlocks() {
   }

   public static enum Kind {
      KELP,
      BAMBOO,
      BERRIES,
      VINES,
      DRIPSTONE;
   }
}
