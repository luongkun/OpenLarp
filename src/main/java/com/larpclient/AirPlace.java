package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.NumberSetting;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class AirPlace extends AutomationModule {
   private final BooleanSetting legit = this.bool("Legit", "Repeat normal crosshair placement at normal use speed", false);
   private final NumberSetting range = this.number("Range", "Distance along your view to search for a supported position", 4.5, 1.0, 6.0, 0.5);
   private final NumberSetting delay = this.number("Delay", "Ticks between placement attempts", 4.0, 0.0, 20.0, 1.0);
   private int intValue;

   public AirPlace() {
      super("Air Place", "Place held blocks along your crosshair using nearby support faces");
   }

   @Override
   public void onTick() {
      if (!this.canAct() || !mc.options.useKey.isPressed()) {
         BlockPlacementController.cancel(this);
      } else if (mc.player.age >= this.intValue && mc.player.getMainHandStack().getItem() instanceof BlockItem) {
         if (this.legit.getValue()) {
            if (mc.crosshairTarget instanceof BlockHitResult blockHitResult2 && blockHitResult2.getType() == Type.BLOCK) {
               BlockPos pos5 = blockHitResult2.getBlockPos().offset(blockHitResult2.getSide());
               BlockPlacementController.place(
                  this,
                  pos5,
                  mc.player.getMainHandStack().getItem(),
                  this.range.getValue(),
                  false,
                  false,
                  () -> this.canAct() && mc.options.useKey.isPressed(),
                  arg -> {
                     this.intValue = mc.player.age + Math.max(4, this.delay.getValue().intValue());
                     this.setState(arg ? "Placed" : "Placement rejected");
                  }
               );
            }
         } else {
            BlockPos pos = null;
            if (mc.crosshairTarget instanceof BlockHitResult blockHitResult && blockHitResult.getType() == Type.BLOCK) {
               BlockPos pos6 = blockHitResult.getBlockPos().offset(blockHitResult.getSide());
               if (BlockPlacementController.isPlaceable2(pos6)) {
                  pos = pos6;
               }
            }

            if (pos == null) {
               Vec3d vec = mc.player.getEyePos();
               Vec3d vec2 = mc.player.getRotationVector();
               BlockPos pos2 = null;
               double d = Math.min(this.range.getValue(), mc.player.getBlockInteractionRange());

               for (double d2 = 0.5; d2 <= d; d2 += 0.25) {
                  BlockPos pos3 = BlockPos.ofFloored(vec.add(vec2.multiply(d2)));
                  if (!pos3.equals(pos2)) {
                     pos2 = pos3;
                     if (this.findSupportHit(pos3) != null) {
                        pos = pos3;
                        break;
                     }
                  }
               }
            }

            if (pos == null) {
               this.setState("No supported position along view");
            } else {
               BlockPos pos4 = pos.toImmutable();
               Item item2 = mc.player.getMainHandStack().getItem();
               ClientWorld world2 = mc.world;
               ClientPlayerEntity player2 = mc.player;
               int i = mc.player.age;
               InteractionCoordinator.submit(
                  this,
                  () -> {
                     BlockHitResult blockHitResult3 = this.findSupportHit(pos4);
                     if (blockHitResult3 != null) {
                        boolean flag = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockHitResult3).isAccepted();
                        if (flag) {
                           mc.player.swingHand(Hand.MAIN_HAND);
                        }

                        this.intValue = mc.player.age + Math.max(1, this.delay.getValue().intValue());
                        this.setState(flag ? "Placed" : "Server or placement context rejected action");
                     }
                  },
                  () -> this.canAct()
                     && mc.options.useKey.isPressed()
                     && mc.player.getMainHandStack().isOf(item2)
                     && BlockPlacementController.isSameContext(world2, mc.world, player2, mc.player, i, mc.player.age)
                     && pos4.equals(this.resolveTarget(pos4))
                     && this.findSupportHit(pos4) != null
               );
            }
         }
      }
   }

   private BlockPos resolveTarget(BlockPos pos7) {
      if (mc.crosshairTarget instanceof BlockHitResult blockHitResult4 && blockHitResult4.getType() == Type.BLOCK && blockHitResult4.getBlockPos().offset(blockHitResult4.getSide()).equals(pos7)) {
         return pos7;
      } else {
         Vec3d vec3 = mc.player.getEyePos();

         for (double d3 = 0.5; d3 <= Math.min(this.range.getValue(), mc.player.getBlockInteractionRange()); d3 += 0.25) {
            if (BlockPos.ofFloored(vec3.add(mc.player.getRotationVector().multiply(d3))).equals(pos7)) {
               return pos7;
            }
         }

         return null;
      }
   }

   private BlockHitResult findSupportHit(BlockPos pos8) {
      if (BlockPlacementController.isPlaceable2(pos8) && mc.player.getMainHandStack().getItem() instanceof BlockItem blockItem) {
         for (Direction direction : Direction.values()) {
            BlockPos pos9 = pos8.offset(direction);
            if (mc.world.isChunkLoaded(pos9)) {
               BlockState state = mc.world.getBlockState(pos9);
               if (!state.isReplaceable() && !state.getCollisionShape(mc.world, pos9).isEmpty()) {
                  Direction direction2 = direction.getOpposite();
                  Vec3d vec4 = Vec3d.ofCenter(pos9).add(direction2.getOffsetX() * 0.5, direction2.getOffsetY() * 0.5, direction2.getOffsetZ() * 0.5);
                  double d4 = Math.min(this.range.getValue(), mc.player.getBlockInteractionRange());
                  if (!(mc.player.getEyePos().squaredDistanceTo(vec4) > d4 * d4)) {
                     BlockHitResult blockHitResult5 = new BlockHitResult(vec4, direction2, pos9, false);
                     ItemPlacementContext itemPlacementContext = new ItemPlacementContext(mc.player, Hand.MAIN_HAND, mc.player.getMainHandStack(), blockHitResult5);
                     if (itemPlacementContext.canPlace() && itemPlacementContext.getBlockPos().equals(pos8)) {
                        BlockState state2 = blockItem.getBlock().getPlacementState(itemPlacementContext);
                        if (state2 != null && state2.canPlaceAt(mc.world, pos8) && mc.world.canPlace(state2, pos8, ShapeContext.ofPlacement(mc.player))) {
                           return blockHitResult5;
                        }
                     }
                  }
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.intValue = 0;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      BlockPlacementController.cancel(this);
      this.intValue = 0;
   }
}
