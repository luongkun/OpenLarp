package com.larpclient;

import com.larpclient.module.Module;
import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class MiningProgress {
   private static AutomationModule y;
   private static BlockPos blockPos;
   private static Object lock;
   private static Object lock2;
   private static int intValue = -1;
   private static int intValue2 = -1;
   private static int intValue3;
   private static ItemStack itemStack = ItemStack.EMPTY;
   private static boolean z;

   public static boolean isBreakable(BlockPos pos) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.world != null
         && client2.player != null
         && client2.world.isChunkLoaded(pos)
         && !client2.world.isOutOfHeightLimit(pos)
         && client2.world.getWorldBorder().contains(pos)) {
         BlockState state = client2.world.getBlockState(pos);
         return !state.isAir() && state.getFluidState().isEmpty() && state.getHardness(client2.world, pos) >= 0.0F;
      } else {
         return false;
      }
   }

   public static BlockHitResult rayHitAny(BlockPos pos2, double d) {
      return rayHitFor(null, pos2, d);
   }

   static BlockHitResult rayHitFor(AutomationModule automationModule, BlockPos pos3, double d2) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (!InteractionCoordinator.mayAct(automationModule)) {
         return null;
      } else {
         Vec3d vec = client3.player.getEyePos();
         double d3 = Math.min(d2, client3.player.getBlockInteractionRange());
         VoxelShape voxelShape = client3.world.getBlockState(pos3).getOutlineShape(client3.world, pos3);
         ArrayList list = new ArrayList();
         if (!voxelShape.isEmpty()) {
            list.add(voxelShape.getBoundingBox().getCenter().add(pos3.getX(), pos3.getY(), pos3.getZ()));
         }

         for (Direction direction : Direction.values()) {
            list.addAll(BlockPlacementController.facePoints(pos3, direction));
         }

         for (Vec3d vec2 : (Iterable<Vec3d>) (Iterable<?>) list) {
            Vec3d vec3 = vec2.subtract(vec);
            if (!(vec3.lengthSquared() > d3 * d3)) {
               BlockHitResult blockHitResult = client3.world
                  .raycast(new RaycastContext(vec, vec.add(vec3.normalize().multiply(d3)), ShapeType.OUTLINE, FluidHandling.NONE, client3.player));
               if (blockHitResult.getType() == Type.BLOCK && blockHitResult.getBlockPos().equals(pos3)) {
                  return blockHitResult;
               }
            }
         }

         return null;
      }
   }

   static boolean isReachable(BlockPos pos4, Vec3d vec4, double d4) {
      MinecraftClient client4 = MinecraftClient.getInstance();
      Vec3d vec5 = client4.player.getEyePos();
      Vec3d vec6 = vec4.subtract(vec5);
      double d5 = Math.min(d4, client4.player.getBlockInteractionRange());
      if (!(vec6.lengthSquared() > d5 * d5) && !(vec6.lengthSquared() < 1.0E-8)) {
         BlockHitResult blockHitResult2 = client4.world
            .raycast(new RaycastContext(vec5, vec5.add(vec6.normalize().multiply(d5)), ShapeType.OUTLINE, FluidHandling.NONE, client4.player));
         return blockHitResult2.getType() == Type.BLOCK && blockHitResult2.getBlockPos().equals(pos4);
      } else {
         return false;
      }
   }

   static BlockHitResult rayHit(BlockPos pos5, double d6) {
      MinecraftClient client5 = MinecraftClient.getInstance();
      Vec3d vec7 = client5.player.getEyePos();
      BlockHitResult blockHitResult3 = client5.world
         .raycast(
            new RaycastContext(
               vec7,
               vec7.add(client5.player.getRotationVector().multiply(Math.min(d6, client5.player.getBlockInteractionRange()))),
               ShapeType.OUTLINE,
               FluidHandling.NONE,
               client5.player
            )
         );
      return blockHitResult3.getType() == Type.BLOCK && blockHitResult3.getBlockPos().equals(pos5) ? blockHitResult3 : null;
   }

   static boolean mine(AutomationModule automationModule2, BlockPos pos6, double d7, boolean flag, float f, boolean flag2, BooleanSupplier condition) {
      if (automationModule2.canAct() && isBreakable(pos6)) {
         MinecraftClient client6 = MinecraftClient.getInstance();
         BlockPos pos7 = pos6.toImmutable();
         ClientWorld world2 = client6.world;
         ClientPlayerEntity player2 = client6.player;
         int i = client6.player.age;
         BlockState state2 = client6.world.getBlockState(pos7);
         BooleanSupplier condition2 = () -> automationModule2.canAct()
            && condition.getAsBoolean()
            && BlockPlacementController.isSameContext(world2, client6.world, player2, client6.player, i, client6.player == null ? -10 : client6.player.age)
            && isBreakable(pos7)
            && client6.world.getBlockState(pos7).equals(state2)
            && client6.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos7)) <= d7 * d7;
         BlockHitResult blockHitResult4 = flag ? rayHitFor(automationModule2, pos7, d7) : null;
         if (flag && blockHitResult4 == null) {
            stop(automationModule2);
            return false;
         } else {
            if (flag && InteractionCoordinator.isTurnOf(automationModule2)) {
               automationModule2.aimAt(blockHitResult4.getPos(), f);
            }

            InteractionCoordinator.submit(automationModule2, () -> {
               if (condition2.getAsBoolean()) {
                  BlockHitResult blockHitResult5 = flag ? rayHit(pos7, d7) : null;
                  if (!flag || blockHitResult5 != null) {
                     if (y != null && y != automationModule2) {
                        stop(y);
                     }

                     if (y != null && client6.player.getInventory().getSelectedSlot() != intValue2) {
                        stop(automationModule2);
                     } else {
                        if (y == null) {
                           y = automationModule2;
                           lock = client6.world;
                           lock2 = client6.player;
                           intValue = client6.player.getInventory().getSelectedSlot();
                        }

                        if (!pos7.equals(blockPos)) {
                           if (blockPos != null) {
                              ClientLog.debug(automationModule2.getName(), "Next block {}, {}, {}", pos7.getX(), pos7.getY(), pos7.getZ());
                           }

                           blockPos = pos7;
                           intValue2 = flag2 ? bestToolSlot(state2) : client6.player.getInventory().getSelectedSlot();
                           itemStack = client6.player.getInventory().getStack(intValue2);
                        }

                        if (flag2) {
                           client6.player.getInventory().setSelectedSlot(intValue2);
                        }

                        intValue3 = client6.player.age;
                        Direction direction2 = blockHitResult5 == null ? Direction.UP : blockHitResult5.getSide();
                        if (client6.interactionManager.updateBlockBreakingProgress(pos7, direction2)) {
                           client6.world.spawnBlockBreakingParticle(pos7, direction2);
                           client6.player.swingHand(Hand.MAIN_HAND);
                        }

                        automationModule2.setState("Mining " + pos7.getX() + ", " + pos7.getY() + ", " + pos7.getZ());
                     }
                  }
               }
            }, () -> condition2.getAsBoolean() && (!flag || rayHit(pos7, d7) != null));
            return true;
         }
      } else {
         stop(automationModule2);
         return false;
      }
   }

   private static int bestToolSlot(BlockState state3) {
      PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
      int i2 = playerInventory.getSelectedSlot();
      float f2 = playerInventory.getStack(i2).getMiningSpeedMultiplier(state3) + (playerInventory.getStack(i2).isSuitableFor(state3) ? 1000 : 0);

      for (int i3 = 0; i3 < 9; i3++) {
         ItemStack stack = playerInventory.getStack(i3);
         float f3 = stack.getMiningSpeedMultiplier(state3);
         if (stack.isSuitableFor(state3)) {
            f3 += 1000.0F;
         }

         if (f3 > f2) {
            f2 = f3;
            i2 = i3;
         }
      }

      return i2;
   }

   public static boolean canMine() {
      MinecraftClient client7 = MinecraftClient.getInstance();
      return !z
         && y != null
         && y.canAct()
         && client7.world == lock
         && client7.player == lock2
         && client7.player.age - intValue3 <= 1
         && isBreakable(blockPos)
         && client7.player.getInventory().getSelectedSlot() == intValue2;
   }

   public static void stop(Module module2) {
      if (y == module2) {
         MinecraftClient client8 = MinecraftClient.getInstance();

         try {
            z = true;
            if (client8.world == lock && client8.player == lock2 && client8.interactionManager != null) {
               if (!client8.options.attackKey.isPressed()) {
                  client8.interactionManager.cancelBlockBreaking();
               }

               if (!client8.options.attackKey.isPressed()
                  && intValue2 != intValue
                  && client8.player.getInventory().getSelectedSlot() == intValue2
                  && client8.player.getInventory().getStack(intValue2) == itemStack) {
                  client8.player.getInventory().setSelectedSlot(intValue);
               }
            }
         } finally {
            z = false;
            y = null;
            blockPos = null;
            lock = null;
            lock2 = null;
            intValue = -1;
            intValue2 = -1;
            itemStack = ItemStack.EMPTY;
         }
      }
   }

   private MiningProgress() {
   }
}
