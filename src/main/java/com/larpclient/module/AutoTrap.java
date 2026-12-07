package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClientLog;
import com.larpclient.PlacementPreview;
import com.larpclient.RotationArbiter;
import com.larpclient.RotationSmoother;
import com.larpclient.TrapPlacementState;
import com.larpclient.ViewController;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Direction.Type;

public final class AutoTrap extends BlockPlacementController.PlacementModule implements PlacementPreview.Callback {
   private final PlacementPreview placementPreview = new PlacementPreview(this, var1 -> this.addSetting(var1), 0.75, 0.35);
   private static AutoTrap autoTrap;
   private final ModeSetting mode = this.addSetting(
      new ModeSetting("Mode", "Legit aims smoothly; Blatant aims directly every tick. Both keep your view free", "Legit", "Legit", "Blatant")
   );
   private final ModeSetting blocks = this.addSetting(
      new ModeSetting("Blocks", "Hotbar trap building material", "Obsidian", "Obsidian", "Crying Obsidian", "Ender Chest", "Stone", "Oak Planks", "Held Block")
   );
   private final BooleanSetting onlyStanding = this.bool("Only Standing", "Pause self trapping while standing on the ground", true);
   private final ModeSetting trapMode = this.addSetting(
      new ModeSetting("Trap Mode", "Lower perimeter, upper perimeter or full enclosure", "Full", "Full", "Legs", "Head") {
         @Override
         public String getDisplayName() {
            return "Trap Pattern";
         }
      }
   );
   private final BooleanSetting trapPredict = this.bool("Trap Predict", "Predict opponent displacement before choosing the trap footprint", false);
   private final NumberSetting predictTicks = this.number("Predict Ticks", "Ticks of displacement prediction", 2.0, 0.0, 10.0, 0.5);
   private final BooleanSetting predictSort = this.bool("Predict Sort", "Build blocks closest to the predicted opponent first", true);
   private final NumberSetting placementPreview2 = this.number("Placement Preview", "Ticks to show the next block before placing", 6.0, 2.0, 40.0, 1.0);
   private final NumberSetting turnSpeed = this.number("Turn Speed", "Maximum player aim turn speed in degrees per second", 180.0, 30.0, 360.0, 15.0);
   private final TrapPlacementState trapPlacementState = new TrapPlacementState();
   private final RotationSmoother rotationSmoother = new RotationSmoother();
   private PlayerEntity y;
   private Object x;
   private Object lock;
   private BlockPos blockPos;
   private int intValue;
   private Vec3d vec3d;

   @Override
   public PlacementPreview placementHighlight() {
      return this.placementPreview;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.reset();
      this.placementPreview.onToggle();
      ClientLog.info(
         this.getName(),
         "Placement mode={}; Legit preview={} ticks, delay={} ticks, turn cap={} degrees/s; Blatant uses direct turns and one native action per tick; mouse look stays free and movement stays manual",
         this.mode.getValue(),
         this.placementPreview2.getValue(),
         this.delayPerAction.getValue(),
         this.turnSpeed.getValue()
      );
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.reset();
      this.placementPreview.clearFades();
   }

   private void reset() {
      ViewController.tick(ViewController.Owner.AUTOTRAP);
      this.trapPlacementState.reset();
      this.rotationSmoother.reset();
      this.y = null;
      this.blockPos = null;
      this.x = this.lock = null;
      this.vec3d = null;
   }

   @Override
   protected void aim(float f, float f2) {
      if (this.isEnabled() && ViewController.isOwner(ViewController.Owner.AUTOTRAP)) {
         if (this.isBlatant()) {
            super.aim(f, f2);
         } else {
            float[] fs = this.rotationSmoother.smooth(mc.player.age, mc.player.getYaw(), mc.player.getPitch(), f, f2, this.turnSpeed.getValue());
            RotationArbiter.apply(RotationArbiter.Owner.PLACEMENT, fs[0], fs[1], 1.0);
         }

         if (RotationArbiter.isOwnedBy(RotationArbiter.Owner.PLACEMENT)) {
            ViewController.acquire(ViewController.Owner.AUTOTRAP);
         } else {
            ViewController.tick(ViewController.Owner.AUTOTRAP);
         }
      }
   }

   public AutoTrap() {
      super("AutoTrap", "Trap with smooth Legit or fast Blatant aim while looking freely", 6);
      this.mode.onChanged(arg -> {
         BlockPlacementController.cancel(this);
         this.reset();
         this.placementPreview.clearFades();
      });
      this.rotation.visibleWhen(() -> !this.isBlatant());
      this.rotation.onChanged(arg -> {
         BlockPlacementController.cancel(this);
         this.reset();
      });
      this.delayPerAction.visibleWhen(() -> !this.isBlatant());
      this.placementPreview2.visibleWhen(() -> !this.isBlatant());
      this.turnSpeed.visibleWhen(() -> !this.isBlatant() && this.rotation.is("Visible"));
      autoTrap = this;
      this.predictTicks.visibleWhen(this.trapPredict::getValue);
      this.predictSort.visibleWhen(this.trapPredict::getValue);
      this.onlyStanding.visibleWhen(() -> false);
   }

   public boolean isBlatant() {
      return this.mode.is("Blatant");
   }

   private boolean isVisibleAim() {
      return this.isBlatant() || this.rotation.is("Visible");
   }

   public boolean isTrapping() {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && this.isVisibleAim()
            && mc.player != null
            && this.x == mc.world
            && this.lock == mc.player
            && this.isValidOpponent(this.y)
            && (this.trapPlacementState.getBlockPos() != null || this.blockPos != null)
            && (!this.pauseUsingItem.getValue() || !mc.player.isUsingItem())
            && (!this.pauseMining.getValue() || !mc.options.attackKey.isPressed())
         : false;
   }

   public float headYaw(float f3) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && ViewController.getOwner() == ViewController.Owner.AUTOTRAP && RotationArbiter.isOwnedBy(RotationArbiter.Owner.PLACEMENT)
            )
          {
            mc.player.setHeadYaw(mc.player.getYaw());
            return mc.player.getYaw();
         } else {
            return f3;
         }
      } else {
         return f3;
      }
   }

   public boolean shouldPlace(int i, boolean flag, boolean flag2) {
      return this.isEnabled()
         ? this.isBlatant() || flag && this.trapPlacementState.shouldPlace(i, this.placementPreview2.getValue().intValue(), flag2)
         : false;
   }

   public List<Setting<?>> generalSettings() {
      return List.of(this.mode, this.blocks, this.range, this.trapMode);
   }

   public List<Setting<?>> aimSettings() {
      return List.of(
         this.targetRange,
         this.rotation,
         this.autoSwitch,
         this.pauseUsingItem,
         this.pauseMining,
         this.delayPerAction,
         this.placementPreview2,
         this.turnSpeed,
         this.trapPredict,
         this.predictTicks,
         this.predictSort,
         this.onlyStanding
      );
   }

   private boolean canPlaceAt2(BlockPos pos, Item item2) {
      return BlockPlacementController.findHitStrict(pos, item2, this.range.getValue(), this.isVisibleAim()) != null;
   }

   public static AutoTrap getAutoTrap() {
      return autoTrap;
   }

   public Item getItem() {
      String text = this.blocks.getValue();

      return switch (text) {
         case "Crying Obsidian" -> Items.CRYING_OBSIDIAN;
         case "Ender Chest" -> Items.ENDER_CHEST;
         case "Stone" -> Items.STONE;
         case "Oak Planks" -> Items.OAK_PLANKS;
         case "Held Block" -> mc.player != null && mc.player.getMainHandStack().getItem() instanceof BlockItem
            ? mc.player.getMainHandStack().getItem()
            : Items.AIR;
         default -> Items.OBSIDIAN;
      };
   }

   public List<BlockPos> trapSpots(PlayerEntity player2) {
      if (player2 == mc.player && this.onlyStanding.getValue() && player2.isOnGround()) {
         return List.of();
      } else {
         Vec3d vec = predictPosition(player2, this.trapPredict.getValue() ? this.predictTicks.getValue() : 0.0);
         ArrayList list = new ArrayList<>(filterByMode(surroundingSpots(player2, vec), this.trapMode.getValue()));
         list.sort(
            Comparator.<BlockPos>comparingInt(Vec3i::getY)
               .thenComparing(Comparator.<BlockPos>comparingDouble(arg2 -> Vec3d.ofCenter(arg2).squaredDistanceTo(mc.player.getEyePos())).reversed())
         );
         if (this.trapPredict.getValue() && this.predictSort.getValue()) {
            list.sort(Comparator.<BlockPos>comparingInt(Vec3i::getY).thenComparingDouble(arg3 -> Vec3d.ofCenter(arg3).squaredDistanceTo(vec)));
         }

         return list;
      }
   }

   public static List<BlockPos> filterByMode(List<BlockPos> list2, String text2) {
      LinkedHashSet linkedHashSet = new LinkedHashSet();
      if (!text2.equals("Head")) {
         for (BlockPos pos2 : list2) {
            linkedHashSet.add(pos2.down());
         }
      }

      for (BlockPos pos4 : list2) {
         for (Direction direction : Type.HORIZONTAL) {
            BlockPos pos3 = pos4.offset(direction);
            if (!list2.contains(pos3)) {
               linkedHashSet.add(pos3);
               if (!text2.equals("Legs")) {
                  linkedHashSet.add(pos3.up());
               }
            }
         }
      }

      if (!text2.equals("Legs")) {
         for (BlockPos pos5 : list2) {
            linkedHashSet.add(pos5.up(2));
         }
      }

      return List.copyOf(linkedHashSet);
   }

   public static List<BlockPos> trimToLowest(List<BlockPos> list3) {
      if (list3.isEmpty()) {
         return List.of();
      } else {
         int i2 = list3.stream().mapToInt(Vec3i::getY).max().orElse(0);
         LinkedHashSet linkedHashSet2 = new LinkedHashSet();

         for (BlockPos pos6 : list3) {
            if (pos6.getY() == i2) {
               for (Direction direction2 : Type.HORIZONTAL) {
                  BlockPos pos7 = pos6.offset(direction2);
                  if (!list3.contains(pos7) && list3.contains(pos7.down())) {
                     linkedHashSet2.add(pos7);
                  }
               }
            }
         }

         return List.copyOf(linkedHashSet2);
      }
   }

   public static List<BlockPos> sortByDistance(List<BlockPos> list4, Vec3d vec2) {
      return trimToLowest(list4)
         .stream()
         .sorted(Comparator.<BlockPos>comparingDouble(arg4 -> Vec3d.ofCenter(arg4).squaredDistanceTo(vec2)).reversed())
         .toList();
   }

   static Vec3d predictPosition(PlayerEntity player3, double d) {
      Vec3d vec3 = player3.getVelocity();
      if (vec3.horizontalLengthSquared() < 1.0E-8) {
         vec3 = new Vec3d(player3.getX() - player3.lastX, player3.getY() - player3.lastY, player3.getZ() - player3.lastZ);
      }

      return player3.getEntityPos().add(vec3.multiply(d));
   }

   static List<BlockPos> surroundingSpots(PlayerEntity player4, Vec3d vec4) {
      Box box = player4.getBoundingBox().offset(vec4.subtract(player4.getEntityPos()));
      int i3 = (int)Math.floor(vec4.y + 0.01);
      ArrayList list5 = new ArrayList(4);

      for (int i4 = (int)Math.floor(box.minX + 0.001); i4 <= (int)Math.floor(box.maxX - 0.001); i4++) {
         for (int i5 = (int)Math.floor(box.minZ + 0.001); i5 <= (int)Math.floor(box.maxZ - 0.001); i5++) {
            list5.add(new BlockPos(i4, i3, i5));
         }
      }

      return list5;
   }

   private boolean isTrapComplete(List<BlockPos> list6) {
      int i6 = list6.stream().mapToInt(Vec3i::getY).max().orElse(0);
      return !this.trapMode.is("Legs") && list6.stream().anyMatch(arg5 -> arg5.getY() == i6 && BlockPlacementController.isPlaceable2(arg5));
   }

   private boolean isTrapped(PlayerEntity player5, BlockPos pos8) {
      List list7 = this.trapSpots(player5);
      return list7.contains(pos8) || this.isTrapComplete(list7) && trimToLowest(list7).contains(pos8);
   }

   @Override
   public void onTick() {
      this.placementPreview.setTarget(null);
      BlockPlacementController.cancel(this);
      if (!this.isInputFree()) {
         this.trapPlacementState.reset();
         this.rotationSmoother.reset();
      } else if (this.isVisibleAim() && ViewController.getOwner() != ViewController.Owner.NONE && ViewController.getOwner() != ViewController.Owner.AUTOTRAP) {
         this.trapPlacementState.reset();
         this.rotationSmoother.reset();
         this.setState("Waiting for camera control");
      } else {
         if (this.x != mc.world || this.lock != mc.player || this.vec3d != null && this.vec3d.squaredDistanceTo(mc.player.getEntityPos()) > 64.0) {
            this.reset();
         }

         this.x = mc.world;
         this.lock = mc.player;
         this.vec3d = mc.player.getEntityPos();
         if (!this.isValidOpponent(this.y)) {
            this.y = this.getPlayerEntity();
            this.trapPlacementState.reset();
            this.rotationSmoother.reset();
         }

         if (this.y == null) {
            this.setState("Waiting for a target");
         } else {
            Item item3 = this.getItem();
            if (item3 != Items.AIR && BlockPlacementController.slotOf(item3, this.autoSwitch.getValue()) != -1) {
               if (this.blockPos != null) {
                  if (!BlockPlacementController.isPlaceable2(this.blockPos)) {
                     this.blockPos = null;
                  } else {
                     if (mc.player.age - this.intValue < 10) {
                        this.placementPreview.setTarget(this.blockPos);
                        this.setState("Waiting for world update");
                        return;
                     }

                     this.blockPos = null;
                     this.trapPlacementState.reset();
                     this.setState("Block update missing; previewing a retry");
                  }
               }

               List<BlockPos> list8 = this.trapSpots(this.y);
               ArrayList list9 = new ArrayList<>(list8);
               if (this.isTrapComplete(list8)) {
                  list9.addAll(sortByDistance(list8, mc.player.getEyePos()));
               }

               BlockPos pos9 = this.trapPlacementState.getBlockPos();
               if (pos9 == null || !list9.contains(pos9) || !this.canPlaceAt2(pos9, item3)) {
                  pos9 = null;

                  for (BlockPos pos10 : (Iterable<BlockPos>) (Iterable<?>) list9) {
                     if (this.canPlaceAt2(pos10, item3)) {
                        pos9 = pos10;
                        break;
                     }
                  }
               }

               if (pos9 != null) {
                  BlockPos pos11 = pos9;
                  PlayerEntity player6 = this.y;
                  this.trapPlacementState.setTarget(pos11, player6, item3, mc.player.age);
                  this.placementPreview.setTarget(pos11);
                  BlockHitResult blockHitResult = BlockPlacementController.findHitStrict(pos11, item3, this.range.getValue(), this.isVisibleAim());
                  if (blockHitResult == null) {
                     this.trapPlacementState.reset();
                  } else {
                     boolean flag3 = BlockPlacementController.placeWithReady(
                        this,
                        pos11,
                        item3,
                        this.range.getValue(),
                        this.isVisibleAim(),
                        this.autoSwitch.getValue(),
                        () -> this.isInputFree() && this.y == player6 && this.isValidOpponent(player6) && this.getItem() == item3 && this.isTrapped(player6, pos11),
                        () -> {
                           float[] fs2 = RotationArbiter.anglesBetween(mc.player.getEyePos(), blockHitResult.getPos());
                           int i8 = Math.abs(MathHelper.wrapDegrees(fs2[0] - mc.player.getYaw())) < 2.0F
                                 && Math.abs(fs2[1] - mc.player.getPitch()) < 2.0F
                              ? 1
                              : 0;
                           return (!this.isVisibleAim() || ViewController.getOwner() == ViewController.Owner.AUTOTRAP)
                              && this.shouldPlace(mc.player.age, this.isReady(), i8 != 0);
                        },
                        fs2 -> {
                           this.setPlacing(fs2);
                           if (fs2) {
                              this.blockPos = pos11;
                              this.intValue = mc.player.age;
                           } else {
                              this.trapPlacementState.reset();
                           }
                        }
                     );
                     if (flag3) {
                        this.setState("Preparing trap placement");
                     }
                  }
               } else {
                  this.trapPlacementState.reset();
                  this.rotationSmoother.reset();
                  boolean flag4 = list8.stream().noneMatch(BlockPlacementController::isPlaceable2);
                  int i7 = !this.trapMode.is("Legs")
                        && list8.stream()
                           .filter(BlockPlacementController::isPlaceable2)
                           .allMatch(arg6 -> arg6.getY() == list8.stream().mapToInt(Vec3i::getY).max().orElse(0))
                     ? 1
                     : 0;
                  this.setState(
                     flag4
                        ? "Trap enclosure filled"
                        : (
                           i7 != 0
                              ? "Roof needs a higher view; jump or move to expose a supported face"
                              : "Move closer or around the target to reach the remaining trap faces"
                        )
                  );
               }
            } else {
               this.trapPlacementState.reset();
               this.rotationSmoother.reset();
               this.setState("Trap blocks missing from hotbar");
            }
         }
      }
   }
}
