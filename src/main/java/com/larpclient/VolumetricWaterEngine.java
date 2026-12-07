package com.larpclient;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class VolumetricWaterEngine {
   public static final int INT_VALUE = 4096;
   private static final int z = 16384;
   private static final int INT_VALUE2 = 48;
   private static final int INT_VALUE3 = 8192;
   private static final double DOUBLE_VALUE = 0.1;
   private static final double DOUBLE_VALUE2 = 0.064;
   private static final double DOUBLE_VALUE3 = 0.18;
   private static final double[] DOUBLES = new double[4096];
   private static final double[] DOUBLES2 = new double[4096];
   private static final double[] DOUBLES3 = new double[4096];
   private static final double[] DOUBLES4 = new double[4096];
   private static final double[] DOUBLES5 = new double[4096];
   private static final double[] DOUBLES6 = new double[4096];
   private static final double[] DOUBLES7 = new double[4096];
   private static final double[] DOUBLES8 = new double[4096];
   private static final double[] DOUBLES9 = new double[4096];
   private static final double[] DOUBLES10 = new double[4096];
   private static final double[] DOUBLES11 = new double[4096];
   private static final double[] DOUBLES12 = new double[4096];
   private static final double[] DOUBLES13 = new double[4096];
   private static final double[] y = new double[4096];
   private static final double[] DOUBLES14 = new double[4096];
   private static final int[] x = new int[16384];
   private static final int[] INTS = new int[4096];
   private static final int[] INTS2 = new int[4096];
   private static final int[] INTS3 = new int[4096];
   private static final int[] INTS4 = new int[4096];
   private static final Set<Long> LONG_SET = ConcurrentHashMap.newKeySet();
   private static final Map<Long, List<Box>> LIST_BY_LONG = new HashMap<>();
   private static final Map<Long, Long> LONG_BY_LONG = new HashMap<>();
   private static ClientWorld clientWorld;
   private static int intValue;
   private static long longValue;
   private static boolean flag;

   private static boolean isActive() {
      RealisticWater realisticWater = RealisticWater.getRealisticWater();
      return realisticWater != null && realisticWater.isRuntimeActive() && realisticWater.volumetric.getValue() && !WetReflectionEffect.isEnabled();
   }

   public static int getRevision() {
      return intValue;
   }

   public static boolean isWaterSurface(BlockPos pos) {
      return isActive() && LONG_SET.contains(pos.asLong());
   }

   public static double cellSize() {
      return 0.064;
   }

   public static double heightAt(int i, float f) {
      return DOUBLES4[i] + (DOUBLES[i] - DOUBLES4[i]) * f;
   }

   public static double velocityX(int i2, float f2) {
      return DOUBLES5[i2] + (DOUBLES2[i2] - DOUBLES5[i2]) * f2;
   }

   public static double velocityZ(int i3, float f3) {
      return DOUBLES6[i3] + (DOUBLES3[i3] - DOUBLES6[i3]) * f3;
   }

   public static void onBlockUpdate(BlockPos pos2, BlockState state, BlockState state2) {
      if (isActive()) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         if (client2 != null
            && client2.world != null
            && client2.player != null
            && !(client2.player.squaredDistanceTo(pos2.getX() + 0.5, pos2.getY() + 0.5, pos2.getZ() + 0.5) > 49.0)) {
            trackWorld(client2.world);
            boolean flag2 = state.getFluidState().isIn(FluidTags.WATER);
            boolean flag3 = state2.getFluidState().isIn(FluidTags.WATER);
            if (!state.isAir() && !flag2 && state2.isAir()) {
               if (LONG_BY_LONG.size() < 128) {
                  LONG_BY_LONG.put(pos2.asLong(), longValue + 20L);
               }

               for (Direction direction : Direction.values()) {
                  if (client2.world.getFluidState(pos2.offset(direction)).isIn(FluidTags.WATER)) {
                     markColumn(pos2);
                     break;
                  }
               }
            }

            if (flag3 && (!flag2 || state2.getFluidState().isStill() && !state.getFluidState().isStill())) {
               byte b = 0;

               for (Direction direction2 : Direction.values()) {
                  if (LONG_SET.contains(pos2.offset(direction2).asLong())) {
                     b = 1;
                     break;
                  }
               }

               int i4 = !client2.player.getMainHandStack().isOf(Items.WATER_BUCKET)
                     && !client2.player.getOffHandStack().isOf(Items.WATER_BUCKET)
                     && !client2.player.getMainHandStack().isOf(Items.BUCKET)
                     && !client2.player.getOffHandStack().isOf(Items.BUCKET)
                  ? 0
                  : 1;
               int i5 = client2.crosshairTarget instanceof BlockHitResult blockHitResult
                     && (pos2.equals(blockHitResult.getBlockPos()) || pos2.equals(blockHitResult.getBlockPos().offset(blockHitResult.getSide())))
                  ? 1
                  : 0;
               int i6 = state2.getFluidState().isStill() && client2.options.useKey.isPressed() && i4 != 0 && i5 != 0 ? 1 : 0;
               if (i6 != 0) {
                  markDirty(pos2, true);
               } else if (LONG_BY_LONG.containsKey(pos2.asLong())) {
                  markColumn(pos2);
               } else if (b != 0) {
                  rerender(pos2);
               }
            }

            if (!flag3) {
               LONG_SET.remove(pos2.asLong());
            }
         }
      }
   }

   private static void rerender(BlockPos pos3) {
      if (LONG_SET.size() < 4096 && LONG_SET.add(pos3.asLong())) {
         MinecraftClient client3 = MinecraftClient.getInstance();
         if (client3 != null && client3.world != null) {
            client3.worldRenderer.scheduleChunkRenders3x3x3(pos3.getX() >> 4, pos3.getY() >> 4, pos3.getZ() >> 4);
         }
      }
   }

   private static void markColumn(BlockPos pos4) {
      markDirty(pos4, false);
   }

   private static void markDirty(BlockPos pos5, boolean flag4) {
      if (flag4 || !LONG_SET.contains(pos5.asLong())) {
         if (intValue + 1000 > 4096) {
            if (!flag) {
               ClientLog.info("TerrainMaterials", "Volumetric water capacity reached ({} droplets); further pours retain native water", 4096);
               flag = true;
            }
         } else {
            for (int i7 = 0; i7 < 10; i7++) {
               for (int i8 = 0; i8 < 10; i8++) {
                  for (int i9 = 0; i9 < 10; i9++) {
                     int i10 = intValue++;
                     double d = ((i9 * 7 + i7 * 13 + i8 * 17) % 11 - 5) * 5.0E-4;
                     DOUBLES[i10] = DOUBLES4[i10] = pos5.getX() + (i9 + 0.5) * 0.1 + d;
                     DOUBLES2[i10] = DOUBLES5[i10] = pos5.getY() + (i7 + 0.5) * 0.1 - d;
                     DOUBLES3[i10] = DOUBLES6[i10] = pos5.getZ() + (i8 + 0.5) * 0.1;
                     DOUBLES7[i10] = DOUBLES8[i10] = DOUBLES9[i10] = 0.0;
                  }
               }
            }

            rerender(pos5);
            ClientLog.debug("TerrainMaterials", "Volumetric pour accepted at {}; droplets={}", pos5, intValue);
         }
      }
   }

   public static void tick(MinecraftClient client4) {
      if (!isActive()) {
         if (intValue > 0 || !LONG_SET.isEmpty()) {
            reset();
         }
      } else if (client4.world != null && client4.player != null && !client4.isPaused()) {
         trackWorld(client4.world);
         longValue++;
         LONG_BY_LONG.entrySet().removeIf(arg -> arg.getValue() < longValue);
         if (intValue != 0) {
            System.arraycopy(DOUBLES, 0, DOUBLES4, 0, intValue);
            System.arraycopy(DOUBLES2, 0, DOUBLES5, 0, intValue);
            System.arraycopy(DOUBLES3, 0, DOUBLES6, 0, intValue);
            LIST_BY_LONG.clear();

            for (int i11 = 0; i11 < 2; i11++) {
               sampleArea(client4, 0.025);
            }
         }
      }
   }

   private static void trackWorld(ClientWorld world2) {
      if (clientWorld != world2) {
         reset();
         clientWorld = world2;
      }
   }

   private static void sampleArea(MinecraftClient client5, double d2) {
      for (int i12 = 0; i12 < intValue; i12++) {
         DOUBLES10[i12] = DOUBLES[i12];
         DOUBLES11[i12] = DOUBLES2[i12];
         DOUBLES12[i12] = DOUBLES3[i12];
         if (!clientWorld.isChunkLoaded(BlockPos.ofFloored(DOUBLES[i12], DOUBLES2[i12], DOUBLES3[i12]))) {
            DOUBLES7[i12] = DOUBLES8[i12] = DOUBLES9[i12] = 0.0;
         } else {
            DOUBLES8[i12] = Math.max(-6.0, DOUBLES8[i12] - 9.8 * d2);
            double d3 = DOUBLES[i12];
            double d4 = DOUBLES2[i12];
            double d5 = DOUBLES3[i12];
            DOUBLES[i12] = DOUBLES[i12] + DOUBLES7[i12] * d2;
            DOUBLES2[i12] = DOUBLES2[i12] + DOUBLES8[i12] * d2;
            DOUBLES3[i12] = DOUBLES3[i12] + DOUBLES9[i12] * d2;
            sampleColumn(i12, d3, d4, d5);
         }
      }

      for (int i19 = 0; i19 < 2; i19++) {
         clearCells();
         Arrays.fill(DOUBLES13, 0, intValue, 0.0);
         Arrays.fill(y, 0, intValue, 0.0);
         Arrays.fill(DOUBLES14, 0, intValue, 0.0);

         label106:
         for (int i20 = 0; i20 < intValue; i20++) {
            int i13 = 0;

            for (int i23 = -1; i23 <= 1; i23++) {
               for (int i14 = -1; i14 <= 1; i14++) {
                  for (int i24 = -1; i24 <= 1; i24++) {
                     int i15 = INTS2[i20] + i24;
                     int i16 = INTS3[i20] + i14;
                     int i17 = INTS4[i20] + i23;

                     for (int i18 = x[hashCell(i15, i16, i17)]; i18 >= 0; i18 = INTS[i18]) {
                        if (i18 != i20 && INTS2[i18] == i15 && INTS3[i18] == i16 && INTS4[i18] == i17) {
                           double d6 = DOUBLES[i20] - DOUBLES[i18];
                           double d7 = DOUBLES2[i20] - DOUBLES2[i18];
                           double d8 = DOUBLES3[i20] - DOUBLES3[i18];
                           double d9 = d6 * d6 + d7 * d7 + d8 * d8;
                           if (!(d9 <= 1.0E-10) && !(d9 > 0.0289)) {
                              if (++i13 > 48) {
                                 continue label106;
                              }

                              double d10 = Math.sqrt(d9);
                              double d11 = d10 < 0.1 ? (0.1 - d10) * 0.22 : -(d10 - 0.1) * 0.014 * (1.0 - d10 / 0.17);
                              double d12 = d11 / d10;
                              DOUBLES13[i20] = DOUBLES13[i20] + d6 * d12;
                              y[i20] = y[i20] + d7 * d12;
                              DOUBLES14[i20] = DOUBLES14[i20] + d8 * d12;
                           }
                        }
                     }
                  }
               }
            }
         }

         for (int i21 = 0; i21 < intValue; i21++) {
            double d13 = DOUBLES[i21];
            double d14 = DOUBLES2[i21];
            double d15 = DOUBLES3[i21];
            DOUBLES[i21] = DOUBLES[i21] + Math.clamp(DOUBLES13[i21], -0.015, 0.015);
            DOUBLES2[i21] = DOUBLES2[i21] + Math.clamp(y[i21], -0.015, 0.015);
            DOUBLES3[i21] = DOUBLES3[i21] + Math.clamp(DOUBLES14[i21], -0.015, 0.015);
            sampleColumn(i21, d13, d14, d15);
         }
      }

      Box box = client5.player.getBoundingBox().expand(0.064);
      Vec3d vec = client5.player.getVelocity();

      for (int i22 = 0; i22 < intValue; i22++) {
         DOUBLES7[i22] = (DOUBLES[i22] - DOUBLES10[i22]) / d2;
         DOUBLES8[i22] = (DOUBLES2[i22] - DOUBLES11[i22]) / d2;
         DOUBLES9[i22] = (DOUBLES3[i22] - DOUBLES12[i22]) / d2;
         if (box.contains(DOUBLES[i22], DOUBLES2[i22], DOUBLES3[i22])) {
            DOUBLES7[i22] = DOUBLES7[i22] + vec.x * 3.0;
            DOUBLES9[i22] = DOUBLES9[i22] + vec.z * 3.0;
            DOUBLES8[i22] = DOUBLES8[i22] + Math.max(0.0, vec.y) * 2.0;
         }

         DOUBLES7[i22] = Math.clamp(DOUBLES7[i22] * 0.99, -6.0, 6.0);
         DOUBLES8[i22] = Math.clamp(DOUBLES8[i22] * 0.99, -6.0, 6.0);
         DOUBLES9[i22] = Math.clamp(DOUBLES9[i22] * 0.99, -6.0, 6.0);
         if (!Double.isFinite(DOUBLES[i22] + DOUBLES2[i22] + DOUBLES3[i22]) || DOUBLES2[i22] < clientWorld.getBottomY() - 8) {
            decay(i22--);
         }
      }
   }

   private static void clearCells() {
      Arrays.fill(x, -1);
      int i25 = 0;

      while (i25 < intValue) {
         INTS2[i25] = (int)Math.floor(DOUBLES[i25] / 0.18);
         INTS3[i25] = (int)Math.floor(DOUBLES2[i25] / 0.18);
         INTS4[i25] = (int)Math.floor(DOUBLES3[i25] / 0.18);
         int i26 = hashCell(INTS2[i25], INTS3[i25], INTS4[i25]);
         INTS[i25] = x[i26];
         x[i26] = i25++;
      }
   }

   private static int hashCell(int i27, int i28, int i29) {
      return (i27 * 73856093 ^ i28 * 19349663 ^ i29 * 83492791) & 16383;
   }

   private static void sampleColumn(int i30, double d16, double d17, double d18) {
      int i31 = (int)Math.floor(DOUBLES[i30]);
      int i32 = (int)Math.floor(DOUBLES2[i30]);
      int i33 = (int)Math.floor(DOUBLES3[i30]);

      for (int i34 = -1; i34 <= 1; i34++) {
         for (int i35 = -1; i35 <= 1; i35++) {
            for (int i36 = -1; i36 <= 1; i36++) {
               BlockPos pos6 = new BlockPos(i31 + i36, i32 + i35, i33 + i34);
               List list = LIST_BY_LONG.get(pos6.asLong());
               if (list == null) {
                  if (LIST_BY_LONG.size() >= 8192 || !clientWorld.isChunkLoaded(pos6)) {
                     DOUBLES[i30] = d16;
                     DOUBLES2[i30] = d17;
                     DOUBLES3[i30] = d18;
                     DOUBLES7[i30] = DOUBLES8[i30] = DOUBLES9[i30] = 0.0;
                     return;
                  }

                  list = clientWorld.getBlockState(pos6).getCollisionShape(clientWorld, pos6).getBoundingBoxes();
                  LIST_BY_LONG.put(pos6.asLong(), list);
               }

               for (Box box2 : (Iterable<Box>) (Iterable<?>) list) {
                  double d19 = 0.0352;
                  double d20 = box2.minX + pos6.getX() - d19;
                  double d21 = box2.maxX + pos6.getX() + d19;
                  double d22 = box2.minY + pos6.getY() - d19;
                  double d23 = box2.maxY + pos6.getY() + d19;
                  double d24 = box2.minZ + pos6.getZ() - d19;
                  double d25 = box2.maxZ + pos6.getZ() + d19;
                  if (!(DOUBLES[i30] <= d20)
                     && !(DOUBLES[i30] >= d21)
                     && !(DOUBLES2[i30] <= d22)
                     && !(DOUBLES2[i30] >= d23)
                     && !(DOUBLES3[i30] <= d24)
                     && !(DOUBLES3[i30] >= d25)) {
                     byte b2 = 0;
                     double d26 = DOUBLES[i30] - d20;
                     double d27 = d21 - DOUBLES[i30];
                     if (d27 < d26) {
                        d26 = d27;
                        b2 = 1;
                     }

                     d27 = DOUBLES2[i30] - d22;
                     if (d27 < d26) {
                        d26 = d27;
                        b2 = 2;
                     }

                     d27 = d23 - DOUBLES2[i30];
                     if (d27 < d26) {
                        d26 = d27;
                        b2 = 3;
                     }

                     d27 = DOUBLES3[i30] - d24;
                     if (d27 < d26) {
                        d26 = d27;
                        b2 = 4;
                     }

                     d27 = d25 - DOUBLES3[i30];
                     if (d27 < d26) {
                        b2 = 5;
                     }

                     switch (b2) {
                        case 0:
                           DOUBLES[i30] = d20 - 1.0E-4;
                           DOUBLES7[i30] = Math.min(0.0, DOUBLES7[i30]) * 0.15;
                           break;
                        case 1:
                           DOUBLES[i30] = d21 + 1.0E-4;
                           DOUBLES7[i30] = Math.max(0.0, DOUBLES7[i30]) * 0.15;
                           break;
                        case 2:
                           DOUBLES2[i30] = d22 - 1.0E-4;
                           DOUBLES8[i30] = Math.min(0.0, DOUBLES8[i30]) * 0.08;
                           break;
                        case 3:
                           DOUBLES2[i30] = d23 + 1.0E-4;
                           DOUBLES8[i30] = Math.max(0.0, DOUBLES8[i30]) * 0.08;
                           DOUBLES7[i30] = DOUBLES7[i30] * 0.97;
                           DOUBLES9[i30] = DOUBLES9[i30] * 0.97;
                           break;
                        case 4:
                           DOUBLES3[i30] = d24 - 1.0E-4;
                           DOUBLES9[i30] = Math.min(0.0, DOUBLES9[i30]) * 0.15;
                           break;
                        case 5:
                           DOUBLES3[i30] = d25 + 1.0E-4;
                           DOUBLES9[i30] = Math.max(0.0, DOUBLES9[i30]) * 0.15;
                     }
                  }
               }
            }
         }
      }
   }

   private static void decay(int i37) {
      int i38 = --intValue;
      DOUBLES[i37] = DOUBLES[i38];
      DOUBLES2[i37] = DOUBLES2[i38];
      DOUBLES3[i37] = DOUBLES3[i38];
      DOUBLES4[i37] = DOUBLES4[i38];
      DOUBLES5[i37] = DOUBLES5[i38];
      DOUBLES6[i37] = DOUBLES6[i38];
      DOUBLES7[i37] = DOUBLES7[i38];
      DOUBLES8[i37] = DOUBLES8[i38];
      DOUBLES9[i37] = DOUBLES9[i38];
   }

   public static void reset() {
      int i39 = !LONG_SET.isEmpty() ? 1 : 0;
      intValue = 0;
      longValue = 0L;
      flag = false;
      LONG_SET.clear();
      LIST_BY_LONG.clear();
      LONG_BY_LONG.clear();
      clientWorld = null;
      if (i39 != 0) {
         WetReflectionEffect.reloadTerrain();
      }

      DropletSurfaceRenderer.close();
   }

   private VolumetricWaterEngine() {
   }
}
