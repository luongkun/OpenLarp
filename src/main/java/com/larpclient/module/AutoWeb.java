package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.PlacementPreview;
import com.larpclient.RotationArbiter;
import com.larpclient.ViewController;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Type;

public final class AutoWeb extends BlockPlacementController.PlacementModule implements PlacementPreview.Callback {
   private final PlacementPreview placementPreview = new PlacementPreview(this, var1 -> this.addSetting(var1));
   private static AutoWeb autoWeb;
   private Object lock;
   private Object z;
   private int intValue;
   private final BooleanSetting legs = this.bool("Legs", "Place webs at the opponent's feet", true);
   private final BooleanSetting head = this.bool("Head", "Place webs at the opponent's head", true);
   private final BooleanSetting surround = this.bool("Surround", "Web the lower perimeter", false);
   private final BooleanSetting upperSurround = this.bool("Upper Surround", "Web the upper perimeter", false);
   private final BooleanSetting webPredict = this.bool("Web Predict", "Predict movement unless the target is already in webs", false);
   private final NumberSetting predictTicks = this.number("Predict Ticks", "Ticks of displacement prediction", 2.0, 0.0, 10.0, 0.5);
   private final BooleanSetting x = this.bool("Integrate With Trap", "Choose the footprint used by the active AutoTrap", false);
   private final BooleanSetting autoSign = this.bool("Auto Sign", "Use ordinary hotbar signs at head positions instead of head webs", false);

   @Override
   public PlacementPreview placementHighlight() {
      return this.placementPreview;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.placementPreview.onToggle();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.placementPreview.clearFades();
      this.reset();
   }

   public AutoWeb() {
      super("AutoWeb", "Place cobwebs around opponents");
      autoWeb = this;
      this.predictTicks.visibleWhen(this.webPredict::getValue);
      this.rotation.onChanged(arg -> {
         BlockPlacementController.cancel(this);
         this.reset();
      });
   }

   public static AutoWeb getAutoWeb() {
      return autoWeb;
   }

   @Override
   protected void aim(float f, float f2) {
      if (this.isEnabled() && ViewController.isOwner(ViewController.Owner.AUTOWEB)) {
         super.aim(f, f2);
         if (RotationArbiter.isOwnedBy(RotationArbiter.Owner.PLACEMENT)) {
            this.lock = mc.player;
            this.z = mc.world;
            this.intValue = mc.player.age;
            ViewController.acquire(ViewController.Owner.AUTOWEB);
         } else {
            this.reset();
         }
      }
   }

   private void reset() {
      this.lock = this.z = null;
      ViewController.tick(ViewController.Owner.AUTOWEB);
   }

   public boolean isVisibleMode() {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && this.rotation.is("Visible")
            && mc.player != null
            && this.lock == mc.player
            && this.z == mc.world
            && mc.player.age >= this.intValue
            && mc.player.age - this.intValue <= 1
            && (!this.pauseUsingItem.getValue() || !mc.player.isUsingItem())
            && (!this.pauseMining.getValue() || !mc.options.attackKey.isPressed())
         : false;
   }

   public float headYaw(float f3) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && ViewController.getOwner() == ViewController.Owner.AUTOWEB && RotationArbiter.isOwnedBy(RotationArbiter.Owner.PLACEMENT)) {
            mc.player.setHeadYaw(mc.player.getYaw());
            return mc.player.getYaw();
         } else {
            return f3;
         }
      } else {
         return f3;
      }
   }

   private boolean isWebbed(PlayerEntity player2) {
      for (BlockPos pos : AutoTrap.surroundingSpots(player2, player2.getEntityPos())) {
         if (mc.world.getBlockState(pos).isOf(Blocks.COBWEB)) {
            return true;
         }
      }

      return false;
   }

   private Item getItem() {
      for (int i = 0; i < 9; i++) {
         Item item2 = mc.player.getInventory().getStack(i).getItem();
         if (item2 instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractSignBlock) {
            return item2;
         }
      }

      return null;
   }

   @Override
   public void onTick() {
      this.placementPreview.setTarget(null);
      BlockPlacementController.cancel(this);
      boolean flag = this.isReady();
      if (flag || this.placementPreview.isZ() && this.isInputFree()) {
         PlayerEntity player3 = this.getPlayerEntity();
         if (player3 == null) {
            this.setState("Waiting for a target");
         } else {
            Vec3d vec = AutoTrap.predictPosition(player3, this.webPredict.getValue() && !this.isWebbed(player3) ? this.predictTicks.getValue() : 0.0);
            List list = AutoTrap.surroundingSpots(player3, vec);
            AutoTrap autoTrap = AutoTrap.getAutoTrap();
            if (this.x.getValue() && autoTrap != null && autoTrap.isRuntimeActive()) {
               LinkedHashSet linkedHashSet = new LinkedHashSet();

               for (BlockPos pos2 : autoTrap.trapSpots(player3)) {
                  if (pos2.getY() == ((BlockPos)list.getFirst()).getY() - 1) {
                     linkedHashSet.add(pos2.up());
                  }
               }

               if (!linkedHashSet.isEmpty()) {
                  list = new ArrayList(linkedHashSet);
               }
            }

            Item item3 = this.autoSign.getValue() ? this.getItem() : null;
            LinkedHashSet linkedHashSet2 = new LinkedHashSet();
            LinkedHashSet linkedHashSet3 = new LinkedHashSet();

            for (BlockPos pos3 : (Iterable<BlockPos>) (Iterable<?>) list) {
               if (this.legs.getValue()) {
                  linkedHashSet2.add(pos3);
               }

               if (item3 != null) {
                  linkedHashSet3.add(pos3.up());
               } else if (this.head.getValue()) {
                  linkedHashSet2.add(pos3.up());
               }

               for (Direction direction : Type.HORIZONTAL) {
                  BlockPos pos4 = pos3.offset(direction);
                  if (!list.contains(pos4)) {
                     if (this.surround.getValue()) {
                        linkedHashSet2.add(pos4);
                     }

                     if (this.upperSurround.getValue()) {
                        linkedHashSet2.add(pos4.up());
                     }
                  }
               }
            }

            if (BlockPlacementController.slotOf(Items.COBWEB, this.autoSwitch.getValue()) != -1) {
               for (BlockPos pos5 : (Iterable<BlockPos>) (Iterable<?>) linkedHashSet2) {
                  if (flag ? this.placeVisible(pos5, Items.COBWEB, player3) : this.canPlaceAt(pos5, Items.COBWEB)) {
                     this.placementPreview.setTarget(pos5);
                     if (flag) {
                        this.setState("Preparing web placement");
                     }

                     return;
                  }
               }
            }

            if (item3 != null) {
               for (BlockPos pos6 : (Iterable<BlockPos>) (Iterable<?>) linkedHashSet3) {
                  if (flag ? this.placeVisible(pos6, item3, player3) : this.canPlaceAt(pos6, item3)) {
                     this.placementPreview.setTarget(pos6);
                     if (flag) {
                        this.setState("Preparing sign placement");
                     }

                     return;
                  }
               }
            }

            this.setState(
               BlockPlacementController.slotOf(Items.COBWEB, this.autoSwitch.getValue()) == -1
                  ? "Cobwebs missing from hotbar"
                  : "No reachable empty web position: " + BlockPlacementController.statusOf(this)
            );
         }
      }
   }
}
