package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.BlockRenderLayers;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos.Mutable;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public final class TerrainMaterialClassifier {
   private static final int INT_VALUE = 1;
   private static final int INT_VALUE2 = 2;
   private static final int INT_VALUE3 = 3;
   private static final int INT_VALUE4 = 4;
   private static final Set<String> STRING_SET = Set.of(
      "short_grass",
      "tall_grass",
      "short_dry_grass",
      "tall_dry_grass",
      "fern",
      "large_fern",
      "dead_bush",
      "sweet_berry_bush",
      "azalea",
      "flowering_azalea",
      "pink_petals",
      "leaf_litter",
      "wildflowers",
      "bush",
      "firefly_bush",
      "cactus_flower",
      "torchflower_crop",
      "pitcher_crop",
      "pitcher_plant"
   );
   private static final ThreadLocal<TerrainMaterialClassifier.Snapshot> THREAD_LOCAL = new ThreadLocal<>();
   private static final ThreadLocal<Integer> THREAD_LOCAL2 = new ThreadLocal<>();
   private static final ThreadLocal<TerrainMaterialClassifier.Snapshot2> z = new ThreadLocal<>();
   private static volatile boolean flag;
   private static volatile int intValue = 3;
   public static final int INT_VALUE5 = 252;
   public static final int INT_VALUE6 = 251;
   public static final int INT_VALUE7 = 249;
   private static volatile boolean flag2;
   private static volatile boolean flag3;
   private static volatile boolean flag4;
   private static volatile boolean flag5;
   private static volatile boolean flag6;

   public static void refreshFlags() {
      SnowGround snowGround = SnowGround.getSnowGround();
      flag = snowGround != null && snowGround.isRuntimeActive();
      intValue = snowGround != null && snowGround.qualityLevel() >= 2 ? 3 : 2;
      WavingFoliage wavingFoliage = WavingFoliage.getWavingFoliage();
      flag2 = wavingFoliage != null && wavingFoliage.isRuntimeActive();
      flag3 = flag2 && wavingFoliage.leaves.getValue();
      flag4 = flag3 && wavingFoliage.trees.getValue();
      flag5 = flag2 && wavingFoliage.plants.getValue();
      RealisticWater realisticWater = RealisticWater.getRealisticWater();
      flag6 = realisticWater != null && realisticWater.isRuntimeActive();
   }

   public static void classifyHeight(BlockState state2, float f, BlockView blockView, BlockPos pos) {
      classifyAt(state2, 0.0F, f, 0.0F, blockView, pos);
   }

   public static void classifyAt(BlockState state3, float f2, float f3, float f4, BlockView blockView2, BlockPos pos2) {
      THREAD_LOCAL.remove();
      z.remove();
      if (flag && WetReflectionEffect.isSodiumReady() && state3.getFluidState().isEmpty()) {
         VoxelShape voxelShape = state3.getCollisionShape(blockView2, pos2);
         if (!voxelShape.isEmpty()) {
            float f5 = (float)voxelShape.getMax(Axis.Y);
            boolean flag7 = blockView2.getBlockState(pos2.up()).isSideSolidFullSquare(blockView2, pos2.up(), Direction.DOWN);
            ArrayList list = new ArrayList();
            if (!flag7) {
               for (int i = 0; i <= 1; i++) {
                  for (int i2 = -1; i2 <= 1; i2++) {
                     for (int i3 = -1; i3 <= 1; i3++) {
                        if (i2 != 0 || i != 0 || i3 != 0) {
                           BlockPos pos3 = pos2.add(i2, i, i3);
                           BlockState state4 = blockView2.getBlockState(pos3);
                           if (!state4.isAir()) {
                              for (Box box : state4.getCollisionShape(blockView2, pos3).getBoundingBoxes()) {
                                 if (!(i + box.minY > f5 + 0.55F) && !(i + box.maxY <= f5 + 0.001)) {
                                    list.add(box.offset(i2, i, i3));
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            z.set(
               new TerrainMaterialClassifier.Snapshot2(
                  f2,
                  f3,
                  f4,
                  flag7 ? Float.POSITIVE_INFINITY : f3 + f5,
                  BlockRenderLayers.getBlockLayer(state3) == BlockRenderLayer.SOLID,
                  List.copyOf(list)
               )
            );
         }
      }

      if (flag2 && !WetReflectionEffect.isEnabled()) {
         int i4 = materialOf(state3);
         if ((i4 != 1 && i4 != 2 || flag3) && (i4 != 3 || flag5) && (i4 != 4 || flag4) && i4 != 0) {
            float f6 = flag4 && (i4 == 4 || i4 == 1) ? wetness(state3, i4, blockView2, pos2) : -1.0F;
            if (i4 != 4 || !(f6 < 0.0F)) {
               int i5 = state3.contains(Properties.DOUBLE_BLOCK_HALF) && state3.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? 1 : 0;
               THREAD_LOCAL.set(new TerrainMaterialClassifier.Snapshot(i4, f3, f6, i5 != 0));
            }
         }
      }
   }

   public static void clear() {
      THREAD_LOCAL.remove();
      z.remove();
   }

   static boolean isWetActive() {
      return flag && WetReflectionEffect.isSodiumReady();
   }

   public static void classify(BlockState state5, BlockPos pos4, BlockView blockView3, BlockPos pos5) {
      if (flag) {
         if (blockView3 != null && BlockRenderLayers.getBlockLayer(state5) != BlockRenderLayer.TRANSLUCENT) {
            classifyAt(state5, pos4.getX(), pos4.getY(), pos4.getZ(), blockView3, pos5);
         } else {
            clear();
         }
      }
   }

   public static void clearIfActive() {
      if (flag) {
         clear();
      }
   }

   static boolean hasCurrent() {
      return flag && z.get() != null;
   }

   public static boolean hasMaterial() {
      TerrainMaterialClassifier.Snapshot2 snapshot2 = z.get();
      return flag && snapshot2 != null && Float.isFinite(snapshot2.top) && THREAD_LOCAL.get() == null;
   }

   public static int faceIndex(BakedQuad bakedQuad, int[] is) {
      TerrainMaterialClassifier.Snapshot2 snapshot22 = z.get();
      if (flag && snapshot22 != null && Float.isFinite(snapshot22.top) && snapshot22.solid && THREAD_LOCAL.get() == null && bakedQuad.face() != Direction.DOWN) {
         int i6 = 0;
         int i7 = 0;

         for (int i8 = 0; i8 < 4; i8++) {
            if (Math.abs(bakedQuad.getPosition(i8).y() + snapshot22.y - snapshot22.top) < 0.001F) {
               i6++;
            }

            i7 = Math.max(i7, is[i8] >>> 16 & 65535);
         }

         return i6 >= 2 && i7 >= 224 ? intValue : 0;
      } else {
         return 0;
      }
   }

   public static int packLight(int i9, float f7) {
      return pack(i9, Float.NaN, f7, Float.NaN);
   }

   public static int pack(int i10, float f8, float f9, float f10) {
      TerrainMaterialClassifier.Snapshot snapshot = THREAD_LOCAL.get();
      if (snapshot == null) {
         TerrainMaterialClassifier.Snapshot2 snapshot23 = z.get();
         if (snapshot23 == null) {
            return i10;
         } else {
            short s = 251;
            if (f9 >= snapshot23.top - 0.001F) {
               s = 252;
               float f15 = f8 - snapshot23.x;
               float f13 = f10 - snapshot23.z;

               for (Box box2 : snapshot23.blockers) {
                  if (f15 >= box2.minX - 0.001 && f15 <= box2.maxX + 0.001 && f13 >= box2.minZ - 0.001 && f13 <= box2.maxZ + 0.001) {
                     s = 249;
                     break;
                  }
               }
            }

            return i10 & 16777215 | s << 24;
         }
      } else {
         float f11 = Math.clamp(f9 - snapshot.blockY, 0.0F, 1.0F);
         int i11;
         if (snapshot.height >= 0.0F) {
            float f12 = snapshot.height + f11;
            i11 = snapshot.kind == 4 ? 100 + Math.clamp((long)Math.round(f12 * 2.0F), 0, 49) : 2 + Math.clamp((long)Math.round(f12 * 4.0F), 0, 97);
         } else if (snapshot.kind == 1) {
            i11 = 254;
         } else if (snapshot.kind == 2) {
            i11 = 253;
         } else {
            float f14 = snapshot.upper ? 1.0F + f11 * 0.8F : f11;
            if (f14 < 0.001F) {
               return i10;
            }

            i11 = 150 + Math.clamp((long)Math.round(f14 * 50.0F), 0, 90);
         }

         return i10 & 16777215 | i11 << 24;
      }
   }

   public static void classifyFluid(BlockView blockView4, BlockPos pos6, FluidState fluidState) {
      THREAD_LOCAL2.remove();
      if (flag6 && !WetReflectionEffect.isEnabled() && fluidState.isIn(FluidTags.WATER)) {
         short s2;
         if (VolumetricWaterEngine.isWaterSurface(pos6)) {
            s2 = 150;
         } else if (!fluidState.isStill() && fluidState.contains(FlowableFluid.FALLING) && fluidState.get(FlowableFluid.FALLING)) {
            s2 = 160;
         } else {
            Vec3d vec = fluidState.getVelocity(blockView4, pos6);
            s2 = (short)(vec.x == 0.0 && vec.z == 0.0 ? 224 : 192 + ((int)Math.round(Math.atan2(vec.z, vec.x) * 32.0 / (Math.PI * 2)) & 31));
         }

         THREAD_LOCAL2.set(Integer.valueOf(s2));
      }
   }

   public static int unpack(int i12) {
      Integer integer = THREAD_LOCAL2.get();
      return integer == null ? i12 : i12 & 16777215 | integer << 24;
   }

   public static void remove() {
      THREAD_LOCAL2.remove();
   }

   private static int materialOf(BlockState state6) {
      String text = Registries.BLOCK.getId(state6.getBlock()).getPath();
      if (text.endsWith("_leaves")) {
         return 1;
      } else if (text.equals("vine")) {
         return 2;
      } else if ((text.endsWith("_log") || text.endsWith("_stem")) && !text.startsWith("stripped_")) {
         return 4;
      } else {
         return !STRING_SET.contains(text)
               && !text.endsWith("_sapling")
               && !state6.isIn(BlockTags.FLOWERS)
               && !state6.isIn(BlockTags.CROPS)
               && !(state6.getBlock() instanceof CropBlock)
            ? 0
            : 3;
      }
   }

   private static boolean isFoliage(BlockState state7) {
      return materialOf(state7) == 1 && (!state7.contains(Properties.PERSISTENT) || !state7.get(Properties.PERSISTENT));
   }

   private static float wetness(BlockState state8, int i13, BlockView blockView5, BlockPos pos7) {
      if (i13 == 1 && !isFoliage(state8)) {
         return -1.0F;
      } else {
         Mutable mutable = pos7.mutableCopy();
         int i14 = 0;
         if (i13 == 1) {
            byte b;
            for (b = 0; i14 < 24; i14++) {
               mutable.move(0, -1, 0);
               BlockState state9 = blockView5.getBlockState(mutable);
               if (materialOf(state9) == 4) {
                  i14++;
                  b = 1;
                  break;
               }

               if (!state9.isAir() && materialOf(state9) != 1) {
                  return -1.0F;
               }
            }

            if (b == 0) {
               return -1.0F;
            }
         } else {
            Mutable mutable2 = pos7.mutableCopy();

            for (int i16 = 0; i16 < 24 && materialOf(blockView5.getBlockState(mutable2.up())) == 4; i16++) {
               mutable2.move(0, 1, 0);
            }

            byte b2 = 0;

            for (Direction direction : Direction.values()) {
               if (direction != Direction.DOWN && isFoliage(blockView5.getBlockState(mutable2.offset(direction)))) {
                  b2 = 1;
                  break;
               }
            }

            if (b2 == 0) {
               return -1.0F;
            }
         }

         int i15;
         for (i15 = 0; i15 < 24 && materialOf(blockView5.getBlockState(mutable.down())) == 4; i15++) {
            mutable.move(0, -1, 0);
         }

         return i14 + i15;
      }
   }

   private TerrainMaterialClassifier() {
   }

   private record Snapshot(int kind, float blockY, float height, boolean upper) {
   }

   private record Snapshot2(float x, float y, float z, float top, boolean solid, List<Box> blockers) {
   }
}
