package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClientLog;
import com.larpclient.InteractionCoordinator;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.attribute.EnvironmentAttributes;

public final class AnchorTap extends Module {
   private static AnchorTap anchorTap;
   private final NumberSetting delay = this.addSetting(new NumberSetting("Delay", "Ticks between executed anchor steps", 0.0, 0.0, 20.0, 1.0));
   private final BooleanSetting safeAnchor = this.addSetting(
      new BooleanSetting("Safe Anchor", "Place an obsidian shield between you and the anchor before detonation", false)
   );
   private final BooleanSetting airReplace = this.addSetting(new BooleanSetting("Air Replace", "Replace the removed anchor once after detonation", false));
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Reach capped by native block interaction distance", 4.1, 1.0, 6.0, 0.1));
   private final ModeSetting rotation = this.addSetting(
      new ModeSetting("Rotation", "Visible turns the real view; Crosshair waits for your aim", "Visible", "Visible", "Crosshair")
   );
   private final BooleanSetting autoSwitch = this.addSetting(
      new BooleanSetting("Auto Switch", "Use hotbar items and restore the selected slot after each step", true)
   );
   private AnchorTap.Stage stage = AnchorTap.Stage.IDLE;
   private BlockPos blockPos;
   private boolean flag;
   private long longValue;
   private long longValue2;
   private String text = "Aim at an anchor and press Use";

   public AnchorTap() {
      super("AnchorTap", "Charge and explode an anchor with the use key", Category.COMBAT, -1);
      anchorTap = this;
   }

   public static boolean isHoldingUse() {
      if (anchorTap != null && anchorTap.isEnabled()) {
         AnchorTap anchorTap2 = anchorTap;
         if (anchorTap2 != null && anchorTap2.isRuntimeActive() && InteractionCoordinator.canAct()) {
            return anchorTap2.stage != AnchorTap.Stage.IDLE
               ? true
               : mc.crosshairTarget instanceof BlockHitResult blockHitResult
                  && mc.options.useKey.isPressed()
                  && mc.world.getBlockState(blockHitResult.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public String getStatus() {
      return this.text;
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.INTENT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onTick() {
      BlockPlacementController.cancel(this);
      if (InteractionCoordinator.canAct() && mc.isWindowFocused()) {
         boolean flag2 = mc.options.useKey.isPressed();
         if (flag2
            && !this.flag
            && this.stage == AnchorTap.Stage.IDLE
            && mc.crosshairTarget instanceof BlockHitResult blockHitResult2
            && mc.world.getBlockState(blockHitResult2.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR)) {
            this.blockPos = blockHitResult2.getBlockPos().toImmutable();
            this.stage = AnchorTap.Stage.CHARGE;
            this.longValue = mc.world.getTime();
            this.longValue2 = 0L;
            ClientLog.debug("AnchorTap", "Anchor cycle started at {}", this.blockPos);
         }

         this.flag = flag2;
         if (this.stage != AnchorTap.Stage.IDLE && this.blockPos != null) {
            long l = mc.world.getTime();
            if (mc.world.isChunkLoaded(this.blockPos) && !mc.player.isUsingItem()) {
               if (l - this.longValue > 40L) {
                  this.fail("Anchor response timed out");
               } else if (l >= this.longValue2) {
                  BlockState state = mc.world.getBlockState(this.blockPos);
                  boolean flag3 = state.isOf(Blocks.RESPAWN_ANCHOR);
                  switch (this.stage) {
                     case CHARGE:
                        if (!flag3) {
                           this.fail("Anchor no longer exists");
                           return;
                        }

                        if (state.get(RespawnAnchorBlock.CHARGES) > 0) {
                           this.setStage(AnchorTap.Stage.SHIELD);
                           return;
                        }

                        this.placeAnchor(
                           Items.GLOWSTONE,
                           AnchorTap.Stage.WAIT_CHARGE,
                           () -> mc.world.getBlockState(this.blockPos).isOf(Blocks.RESPAWN_ANCHOR)
                              && mc.world.getBlockState(this.blockPos).get(RespawnAnchorBlock.CHARGES) == 0
                        );
                        break;
                     case WAIT_CHARGE:
                        if (!flag3) {
                           this.fail("Anchor removed before charging");
                        } else if (state.get(RespawnAnchorBlock.CHARGES) > 0) {
                           this.setStage(AnchorTap.Stage.SHIELD);
                        } else if (l - this.longValue > 8L) {
                           this.fail("Anchor charge not confirmed");
                        }
                        break;
                     case SHIELD:
                        if (!this.safeAnchor.getValue()) {
                           this.setStage(AnchorTap.Stage.EXPLODE);
                           return;
                        }

                        BlockPos pos = this.getBlockPos();
                        if (!BlockPlacementController.isPlaceable2(pos)) {
                           BlockState state2 = mc.world.getBlockState(pos);
                           if (!state2.isOf(Blocks.OBSIDIAN) && !state2.isOf(Blocks.CRYING_OBSIDIAN) && !state2.isOf(Blocks.BEDROCK)) {
                              this.fail("Safe Anchor shield position occupied by another block");
                           } else {
                              this.setStage(AnchorTap.Stage.EXPLODE);
                           }

                           return;
                        }

                        if (mc.player.getBoundingBox().intersects(new Box(pos))) {
                           this.fail("No safe shield position outside your body");
                           return;
                        }

                        if (BlockPlacementController.slotOf(Items.OBSIDIAN, this.autoSwitch.getValue()) == -1) {
                           this.fail("Safe Anchor requires hotbar obsidian");
                           return;
                        }

                        boolean flag5 = BlockPlacementController.place(
                           this,
                           pos,
                           Items.OBSIDIAN,
                           this.range.getValue(),
                           this.rotation.is("Visible"),
                           this.autoSwitch.getValue(),
                           () -> this.stage == AnchorTap.Stage.SHIELD && this.isAnchor() && !mc.player.getBoundingBox().intersects(new Box(pos)),
                           arg -> {
                              if (arg) {
                                 this.longValue2 = mc.world.getTime() + Math.max(1, this.delay.getValue().intValue());
                                 this.text = "Waiting for obsidian shield";
                              }
                           }
                        );
                        if (!flag5) {
                           this.text = "Aim at a reachable shield support";
                        }
                        break;
                     case EXPLODE:
                        if (!this.isAnchor()) {
                           this.fail("Charged anchor no longer exists");
                           return;
                        }

                        if (mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, this.blockPos)) {
                           this.fail("Anchors set spawn here; detonation skipped");
                           return;
                        }

                        if (mc.player.getOffHandStack().isOf(Items.GLOWSTONE) && state.get(RespawnAnchorBlock.CHARGES) < 4) {
                           this.text = "Move offhand glowstone before detonation";
                           return;
                        }

                        Item item2 = this.getItem();
                        if (item2 == null) {
                           this.fail("A non-glowstone hotbar item is required");
                           return;
                        }

                        this.placeAnchor(
                           item2,
                           AnchorTap.Stage.WAIT_REMOVE,
                           () -> this.isAnchor()
                              && (
                                 !mc.player.getOffHandStack().isOf(Items.GLOWSTONE)
                                    || mc.world.getBlockState(this.blockPos).get(RespawnAnchorBlock.CHARGES) == 4
                              )
                              && !mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, this.blockPos)
                        );
                        break;
                     case WAIT_REMOVE:
                        if (!flag3) {
                           if (this.airReplace.getValue() && BlockPlacementController.isPlaceable2(this.blockPos)) {
                              this.setStage(AnchorTap.Stage.REPLACE);
                           } else {
                              this.fail("Anchor cycle complete");
                           }
                        } else if (l - this.longValue > 8L) {
                           this.fail("Anchor removal not confirmed");
                        }
                        break;
                     case REPLACE:
                        if (!BlockPlacementController.isPlaceable2(this.blockPos)) {
                           this.fail("Replacement position occupied");
                           return;
                        }

                        if (BlockPlacementController.slotOf(Items.RESPAWN_ANCHOR, this.autoSwitch.getValue()) == -1) {
                           this.fail("Replacement anchor missing from hotbar");
                           return;
                        }

                        boolean flag4 = BlockPlacementController.place(
                           this,
                           this.blockPos,
                           Items.RESPAWN_ANCHOR,
                           this.range.getValue(),
                           this.rotation.is("Visible"),
                           this.autoSwitch.getValue(),
                           () -> this.stage == AnchorTap.Stage.REPLACE && BlockPlacementController.isPlaceable2(this.blockPos),
                           arg -> {
                              if (arg) {
                                 this.setStage(AnchorTap.Stage.WAIT_REPLACE);
                              }
                           }
                        );
                        if (!flag4) {
                           this.text = "Aim at a reachable replacement support";
                        }
                        break;
                     case WAIT_REPLACE:
                        if (flag3) {
                           this.fail("Anchor replacement complete");
                        } else if (l - this.longValue > 8L) {
                           this.fail("Anchor replacement not confirmed");
                        }
                  }
               }
            } else {
               this.fail("Anchor cycle cancelled");
            }
         }
      } else {
         this.fail("Anchor interaction suspended");
      }
   }

   private BlockPos getBlockPos() {
      Vec3d vec = mc.player.getEntityPos().subtract(Vec3d.ofCenter(this.blockPos));
      Direction direction = Math.abs(vec.x) > Math.abs(vec.z)
         ? (vec.x >= 0.0 ? Direction.EAST : Direction.WEST)
         : (vec.z >= 0.0 ? Direction.SOUTH : Direction.NORTH);
      return this.blockPos.offset(direction);
   }

   private boolean isAnchor() {
      return this.blockPos != null
         && mc.world.getBlockState(this.blockPos).isOf(Blocks.RESPAWN_ANCHOR)
         && mc.world.getBlockState(this.blockPos).get(RespawnAnchorBlock.CHARGES) > 0;
   }

   private Item getItem() {
      ItemStack stack = mc.player.getMainHandStack();
      if (!stack.isOf(Items.GLOWSTONE)) {
         return stack.getItem();
      } else {
         if (this.autoSwitch.getValue()) {
            for (int i = 0; i < 9; i++) {
               ItemStack stack2 = mc.player.getInventory().getStack(i);
               if (!stack2.isOf(Items.GLOWSTONE)) {
                  return stack2.getItem();
               }
            }
         }

         return null;
      }
   }

   private void placeAnchor(Item item3, AnchorTap.Stage stage2, BooleanSupplier condition) {
      if (BlockPlacementController.slotOf(item3, this.autoSwitch.getValue()) == -1) {
         this.fail("Required anchor item missing from hotbar");
      } else {
         AnchorTap.Stage stage3 = this.stage;
         boolean flag6 = BlockPlacementController.placeFacing(
            this,
            this.blockPos,
            item3,
            this.range.getValue(),
            this.rotation.is("Visible"),
            this.autoSwitch.getValue(),
            () -> this.stage == stage3 && condition.getAsBoolean(),
            arg2 -> {
               if (arg2) {
                  this.setStage(stage2);
                  this.longValue2 = mc.world.getTime() + Math.max(1, this.delay.getValue().intValue());
               } else {
                  this.text = "Anchor interaction rejected; retrying";
               }
            }
         );
         if (!flag6) {
            this.text = "Aim at the anchor within native reach";
         }
      }
   }

   private void setStage(AnchorTap.Stage stage4) {
      this.stage = stage4;
      this.longValue = mc.world.getTime();
      this.text = stage4.name().toLowerCase().replace('_', ' ');
   }

   private void fail(String text2) {
      BlockPlacementController.cancel(this);
      if (this.stage != AnchorTap.Stage.IDLE) {
         ClientLog.debug("AnchorTap", "{}", text2);
      }

      this.stage = AnchorTap.Stage.IDLE;
      this.blockPos = null;
      this.longValue = 0L;
      this.longValue2 = 0L;
      this.text = text2;
   }

   @Override
   public void onEnable() {
      this.flag = mc.player != null && mc.options.useKey.isPressed();
      this.fail("Aim at an anchor and press Use");
      ClientLog.debug("AnchorTap", "Anchor use handler active");
   }

   @Override
   public void onDisable() {
      this.fail("Anchor intents cleared");
      this.flag = false;
   }

   private static enum Stage {
      IDLE,
      CHARGE,
      WAIT_CHARGE,
      SHIELD,
      EXPLODE,
      WAIT_REMOVE,
      REPLACE,
      WAIT_REPLACE;
   }
}
