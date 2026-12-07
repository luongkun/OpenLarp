package com.larpclient;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.StainedGlassPaneBlock;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction.Axis;

public final class BaseBlockClassifier {
   private static final Set<Block> BLOCK_SET = Set.of(
      Blocks.BEACON, Blocks.RESPAWN_ANCHOR, Blocks.ENCHANTING_TABLE, Blocks.CRAFTER, Blocks.OBSERVER, Blocks.CONDUIT
   );
   private static final Set<Block> BLOCK_SET2 = Set.of(Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.BARREL, Blocks.HOPPER, Blocks.DISPENSER, Blocks.DROPPER);
   private static final Set<Block> BLOCK_SET3 = Set.of(
      Blocks.CRAFTING_TABLE,
      Blocks.FURNACE,
      Blocks.BLAST_FURNACE,
      Blocks.SMOKER,
      Blocks.ANVIL,
      Blocks.CHIPPED_ANVIL,
      Blocks.DAMAGED_ANVIL,
      Blocks.BREWING_STAND,
      Blocks.SMITHING_TABLE,
      Blocks.LOOM,
      Blocks.STONECUTTER,
      Blocks.GRINDSTONE,
      Blocks.CARTOGRAPHY_TABLE,
      Blocks.FLETCHING_TABLE,
      Blocks.COMPOSTER
   );
   private static final Set<Block> BLOCK_SET4 = Set.of(
      Blocks.GLASS,
      Blocks.GLASS_PANE,
      Blocks.TINTED_GLASS,
      Blocks.IRON_BLOCK,
      Blocks.GOLD_BLOCK,
      Blocks.DIAMOND_BLOCK,
      Blocks.EMERALD_BLOCK,
      Blocks.NETHERITE_BLOCK,
      Blocks.REDSTONE_BLOCK,
      Blocks.POLISHED_DEEPSLATE,
      Blocks.DEEPSLATE_BRICKS,
      Blocks.DEEPSLATE_TILES
   );

   public static boolean isBaseBlock(BlockState state2) {
      return (state2.isOf(Blocks.BEEHIVE) || state2.isOf(Blocks.BEE_NEST)) && state2.get(Properties.HONEY_LEVEL) == 5;
   }

   public static BaseBlockClassifier.Kind classify(BlockState state3, int i, boolean flag) {
      Block block2 = state3.getBlock();
      if (block2 instanceof ShulkerBoxBlock || BLOCK_SET.contains(block2) || isBaseBlock(state3)) {
         return BaseBlockClassifier.Kind.DEDICATED;
      } else if (state3.isOf(Blocks.ENDER_CHEST)) {
         return flag ? BaseBlockClassifier.Kind.STORAGE : BaseBlockClassifier.Kind.DEDICATED;
      } else if (BLOCK_SET2.contains(block2)) {
         return BaseBlockClassifier.Kind.STORAGE;
      } else if (BLOCK_SET3.contains(block2)) {
         return BaseBlockClassifier.Kind.UTILITY;
      } else if (!BLOCK_SET4.contains(block2) && !(block2 instanceof StainedGlassBlock) && !(block2 instanceof StainedGlassPaneBlock)) {
         if (state3.isOf(Blocks.DEEPSLATE) && state3.get(Properties.AXIS) != Axis.Y) {
            return BaseBlockClassifier.Kind.ALTERED;
         } else {
            return state3.isOf(Blocks.COBBLED_DEEPSLATE) || i >= 16 && state3.isOf(Blocks.DEEPSLATE)
               ? BaseBlockClassifier.Kind.ALTERED
               : BaseBlockClassifier.Kind.NONE;
         }
      } else {
         return BaseBlockClassifier.Kind.CRAFTED;
      }
   }

   public static final class ChunkTally {
      private final Map<Integer, BaseBlockClassifier.ChunkTally.SectionTally> sectionTallyByInteger = new HashMap<>();

      public void clear() {
         this.sectionTallyByInteger.clear();
      }

      public int size() {
         return this.sectionTallyByInteger.size();
      }

      public void countAtY(BlockState state4, int i2, boolean flag2, boolean flag3) {
         this.count(state4, 0, i2, 0, flag2, flag3);
      }

      public void count(BlockState state5, int i3, int i4, int i5, boolean flag4, boolean flag5) {
         BaseBlockClassifier.Kind kind = BaseBlockClassifier.classify(state5, i4, flag4);
         if (kind != BaseBlockClassifier.Kind.NONE && (kind != BaseBlockClassifier.Kind.ALTERED || flag5)) {
            BaseBlockClassifier.ChunkTally.SectionTally sectionTally = this.sectionTallyByInteger
               .computeIfAbsent(i4 >> 4, arg -> new BaseBlockClassifier.ChunkTally.SectionTally(i4));
            if (state5.isOf(Blocks.ENDER_CHEST) && !flag4) {
               sectionTally.intValue7++;
            }

            if (kind != BaseBlockClassifier.Kind.ALTERED) {
               sectionTally.add(i3, i4, i5);
            }

            switch (kind) {
               case STORAGE:
                  sectionTally.intValue++;
                  break;
               case UTILITY:
                  sectionTally.intValue2++;
                  break;
               case CRAFTED:
                  sectionTally.intValue3++;
                  break;
               case ALTERED:
                  sectionTally.intValue4++;
                  break;
               case DEDICATED:
                  sectionTally.intValue5++;
                  if (sectionTally.text.isEmpty()) {
                     sectionTally.text = state5.getBlock().getName().getString();
                     sectionTally.intValue6 = i4;
                  }
            }
         }
      }

      public BaseEvidence evidenceDefault(String text2, int i6, int i7) {
         return this.evidence(text2, i6, i7, 1);
      }

      public BaseEvidence evidence(String text3, int i8, int i9, int i10) {
         BaseEvidence baseEvidence = BaseEvidence.EMPTY;

         for (BaseBlockClassifier.ChunkTally.SectionTally sectionTally2 : this.sectionTallyByInteger.values()) {
            BaseEvidence baseEvidence2 = sectionTally2.getBaseEvidence();
            boolean flag6 = baseEvidence2.qualifies(text3, i8, i9, i10);
            boolean flag7 = baseEvidence.qualifies(text3, i8, i9, i10);
            if (flag6 && !flag7 || flag6 == flag7 && (baseEvidence2.weight() > baseEvidence.weight() || baseEvidence2.weight() == baseEvidence.weight() && baseEvidence2.sampleY() < baseEvidence.sampleY())) {
               baseEvidence = baseEvidence2;
            }
         }

         return baseEvidence;
      }

      private static final class SectionTally {
         int intValue;
         int intValue2;
         int intValue3;
         int intValue4;
         int intValue5;
         int intValue6;
         int intValue7;
         String text = "";
         int intValue8 = 16;
         int intValue9 = Integer.MAX_VALUE;
         int intValue10 = 16;
         int intValue11;
         int intValue12 = Integer.MIN_VALUE;
         int intValue13;

         SectionTally(int i11) {
            this.intValue6 = i11;
         }

         void add(int i12, int i13, int i14) {
            this.intValue8 = Math.min(this.intValue8, i12);
            this.intValue9 = Math.min(this.intValue9, i13);
            this.intValue10 = Math.min(this.intValue10, i14);
            this.intValue11 = Math.max(this.intValue11, i12 + 1);
            this.intValue12 = Math.max(this.intValue12, i13 + 1);
            this.intValue13 = Math.max(this.intValue13, i14 + 1);
         }

         BaseEvidence getBaseEvidence() {
            Box box = this.intValue9 == Integer.MAX_VALUE
               ? null
               : new Box(this.intValue8, this.intValue9, this.intValue10, this.intValue11, this.intValue12, this.intValue13);
            return new BaseEvidence(
               this.intValue, this.intValue2, this.intValue3, this.intValue4, this.intValue5, this.intValue6, this.text, box, this.intValue7
            );
         }
      }
   }

   public static enum Kind {
      NONE,
      STORAGE,
      UTILITY,
      CRAFTED,
      ALTERED,
      DEDICATED;
   }
}
