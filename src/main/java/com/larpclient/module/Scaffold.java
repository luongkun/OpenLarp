package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import com.larpclient.InteractionCoordinator;
import com.larpclient.PlacementPreview;
import com.larpclient.RotationArbiter;
import com.larpclient.RotationSmoother;
import com.larpclient.ScaffoldPositions;
import com.larpclient.ViewController;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

public final class Scaffold extends Module implements BlockPlacementController.Callback, PlacementPreview.Callback {
   private static Scaffold scaffold;
   private final BooleanSetting autoSwitch = this.addSetting(
      new BooleanSetting("Auto Switch", "Use suitable hotbar blocks and restore your selected slot", true)
   );
   private final BooleanSetting safeWalk = this.addSetting(
      new BooleanSetting("Safe Walk", "Use vanilla ledge protection while grounded; jumping and sneak remain manual", true)
   );
   private final BooleanSetting keepHeight = this.addSetting(
      new BooleanSetting("Keep Height", "Build at the height captured when enabled or when this setting changes", false)
   );
   private final ModeSetting rotation = this.addSetting(
      new ModeSetting("Rotation", "Turn the actual player while keeping mouse look free", "Instant", "Instant", "Smooth")
   );
   private final NumberSetting turnSpeed = this.addSetting(
      new NumberSetting("Turn Speed", "Maximum smooth aim speed in degrees per second", 360.0, 30.0, 360.0, 15.0)
   );
   private final NumberSetting lookAhead = this.addSetting(
      new NumberSetting("Look Ahead", "Extra footprint prediction in your movement direction, in blocks", 0.35, 0.0, 0.6, 0.05)
   );
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Placement reach capped by native block reach", 4.1, 1.0, 6.0, 0.1));
   private final NumberSetting delay = this.addSetting(
      new NumberSetting("Delay", "Extra ticks between placement attempts; zero allows one per tick", 0.0, 0.0, 10.0, 1.0)
   );
   private final BooleanSetting pauseUsingItem = this.addSetting(new BooleanSetting("Pause Using Item", "Pause while eating or using an item", true));
   private final BooleanSetting pauseMining = this.addSetting(new BooleanSetting("Pause Mining", "Pause while the attack key is held", true));
   private final PlacementPreview placementPreview = new PlacementPreview(this, var1 -> this.addSetting(var1));
   private final RotationSmoother rotationSmoother = new RotationSmoother();
   private Object lock;
   private Object lock2;
   private BlockPos blockPos;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private boolean flag;
   private String text = "Inactive";
   private String text2 = "";
   private long longValue;

   public Scaffold() {
      super("Scaffold", "Bridge beneath your feet with visible player aim and free mouse look", Category.MOVEMENT, -1);
      scaffold = this;
      this.turnSpeed.visibleWhen(() -> this.rotation.is("Smooth"));
      this.keepHeight.onChanged(arg -> {
         this.reset();
         if (this.isInGame()) {
            this.intValue = ScaffoldPositions.floorY(mc.player.getY());
         }
      });
      this.rotation.onChanged(arg -> this.reset());
      this.autoSwitch.onChanged(arg -> this.reset());
   }

   public static Scaffold getScaffold() {
      return scaffold;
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
   public PlacementPreview placementHighlight() {
      return this.placementPreview;
   }

   @Override
   public String getStatus() {
      return this.text;
   }

   public List<Setting<?>> generalSettings() {
      return List.of(this.autoSwitch, this.safeWalk, this.keepHeight, this.rotation);
   }

   public List<Setting<?>> placementSettings() {
      return List.of(this.turnSpeed, this.lookAhead, this.range, this.delay, this.pauseUsingItem, this.pauseMining);
   }

   @Override
   public void onEnable() {
      getMc();
      this.reset();
      this.intValue2 = 0;
      this.lock = mc.world;
      this.lock2 = mc.player;
      this.intValue = ScaffoldPositions.floorY(mc.player.getY());
      this.text = "Ready";
      this.text2 = "";
      this.longValue = 0L;
      this.placementPreview.onToggle();
      ClientLog.info(
         this.getName(),
         "Enabled: real {} player aim, free camera, native placement, safe walk={}, keep height={}; selected slot is restored",
         this.rotation.getValue(),
         this.safeWalk.getValue(),
         this.keepHeight.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.reset();
      this.lock = this.lock2 = null;
      this.intValue2 = 0;
      this.text = "Inactive";
      ClientLog.debug(this.getName(), "Released placement, independent camera and ledge protection");
   }

   private void reset() {
      this.blockPos = null;
      this.flag = false;
      this.rotationSmoother.reset();
      this.placementPreview.clearFades();
      BlockPlacementController.cancel(this);
      ViewController.tick(ViewController.Owner.SCAFFOLD);
   }

   private boolean isReady() {
      if (this.isRuntimeActive()
         && mc != null
         && mc.player != null
         && mc.world != null
         && this.lock == mc.world
         && this.lock2 == mc.player
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && mc.currentScreen == null
         && mc.isWindowFocused()) {
         ClientPlayerEntity player2 = mc.player;
         return !player2.hasVehicle()
            && !player2.isGliding()
            && !player2.getAbilities().flying
            && !player2.noClip
            && !player2.isSleeping()
            && !player2.hasBlindnessEffect()
            && !player2.isClimbing()
            && !player2.isTouchingWater()
            && !player2.isInLava()
            && player2.fallDistance <= 3.0
            && (!this.pauseUsingItem.getValue() || !player2.isUsingItem())
            && (!this.pauseMining.getValue() || !mc.options.attackKey.isPressed());
      } else {
         return false;
      }
   }

   private boolean canPlace() {
      if (!this.isReady() || !InteractionCoordinator.canAct() || InteractionCoordinator.hasPending()) {
         return false;
      } else if (!ViewController.isOwner(ViewController.Owner.SCAFFOLD)) {
         return false;
      } else {
         Fly fly = Fly.getFly();
         AirStuck airStuck = AirStuck.getAirStuck();
         ElytraMotion elytraMotion = ElytraMotion.getElytraMotion();
         return (fly == null || !fly.isFlying()) && (airStuck == null || !airStuck.isFrozen()) && (elytraMotion == null || !elytraMotion.isActive()) && !TargetStrafe.isOrbiting();
      }
   }

   public boolean isActive() {
      return this.isEnabled()
         ? this.isReady() && (this.blockPos != null || this.flag && mc.player.age - this.intValue3 >= 0 && mc.player.age - this.intValue3 <= 3)
         : false;
   }

   @Override
   public void aimPlacement(float f, float f2) {
      if (this.isEnabled() && this.canPlace() && InteractionCoordinator.isTurnOf(this)) {
         float[] fs = this.rotation.is("Smooth")
            ? this.rotationSmoother.smooth(mc.player.age, mc.player.getYaw(), mc.player.getPitch(), f, f2, this.turnSpeed.getValue())
            : new float[]{f, f2};
         RotationArbiter.request(this, RotationArbiter.Owner.PLACEMENT, fs[0], fs[1], 1.0);
         if (!RotationArbiter.isOwnedBy(RotationArbiter.Owner.PLACEMENT)) {
            this.flag = false;
            ViewController.tick(ViewController.Owner.SCAFFOLD);
         } else {
            ViewController.acquire(ViewController.Owner.SCAFFOLD);
            this.flag = true;
            this.intValue3 = mc.player.age;
         }
      }
   }

   public float headYaw(float f3) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && ViewController.getOwner() == ViewController.Owner.SCAFFOLD) {
            mc.player.setHeadYaw(mc.player.getYaw());
            return mc.player.getYaw();
         } else {
            return f3;
         }
      } else {
         return f3;
      }
   }

   public static boolean shouldSafeWalk(PlayerEntity player3) {
      if (scaffold != null && scaffold.isEnabled()) {
         Scaffold scaffold2 = scaffold;
         return scaffold2 != null && player3 == getMc().player && scaffold2.safeWalk.getValue() && scaffold2.canPlace() && player3.isOnGround() && !mc.options.sneakKey.isPressed();
      } else {
         return false;
      }
   }

   public static boolean isScaffoldBlock(ItemStack stack, BlockView blockView, BlockPos pos) {
      if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem) {
         Block block2 = blockItem.getBlock();
         BlockState state = block2.getDefaultState();
         return !(block2 instanceof FallingBlock)
            && !(block2 instanceof TntBlock)
            && block2 != Blocks.MAGMA_BLOCK
            && block2 != Blocks.RESPAWN_ANCHOR
            && block2 != Blocks.CRAFTING_TABLE
            && block2 != Blocks.SMITHING_TABLE
            && block2 != Blocks.FLETCHING_TABLE
            && block2 != Blocks.NOTE_BLOCK
            && !state.hasBlockEntity()
            && state.isFullCube(blockView, pos);
      } else {
         return false;
      }
   }

   private List<Item> blockSlots() {
      LinkedHashSet linkedHashSet = new LinkedHashSet();
      PlayerInventory playerInventory = mc.player.getInventory();
      ItemStack stack2 = mc.player.getMainHandStack();
      ItemStack stack3 = mc.player.getOffHandStack();
      if (isScaffoldBlock(stack2, mc.world, mc.player.getBlockPos())) {
         linkedHashSet.add(stack2.getItem());
      }

      if (isScaffoldBlock(stack3, mc.world, mc.player.getBlockPos())) {
         linkedHashSet.add(stack3.getItem());
      }

      if (this.autoSwitch.getValue()) {
         ArrayList list = new ArrayList();

         for (int i = 0; i < 9; i++) {
            ItemStack stack4 = playerInventory.getStack(i);
            if (isScaffoldBlock(stack4, mc.world, mc.player.getBlockPos())) {
               list.add(stack4);
            }
         }

         list.sort(Comparator.comparingInt(ItemStack::getCount).reversed());
         list.forEach(arg2 -> linkedHashSet.add(((ItemStack)arg2).getItem()));
      }

      return List.copyOf(linkedHashSet);
   }

   private List<BlockPos> targets() {
      Vec3d vec = InputUtil.movementVector().multiply(this.lookAhead.getValue());
      Vec3d vec2 = mc.player.getVelocity().multiply(1.0, 0.0, 1.0);
      return ScaffoldPositions.candidates(
         mc.player.getEntityPos(),
         mc.player.getBoundingBox(),
         vec.add(vec2),
         this.keepHeight.getValue() ? this.intValue : ScaffoldPositions.floorY(mc.player.getY())
      );
   }

   private void setStatus(String text3) {
      this.text = text3;
      long l = System.nanoTime();
      if (!text3.equals(this.text2) && l - this.longValue >= 2000000000L) {
         this.text2 = text3;
         this.longValue = l;
         ClientLog.debug(this.getName(), "{}; will retry when the current placement conditions permit", text3);
      }
   }

   @Override
   public void onTick() {
      BlockPlacementController.cancel(this);
      this.blockPos = null;
      if (!this.canPlace()) {
         this.reset();
         this.setStatus("Paused: screen, movement, item use or another camera owns control");
      } else {
         if (!this.isActive()) {
            ViewController.tick(ViewController.Owner.SCAFFOLD);
         }

         if (mc.player.age < this.intValue2) {
            this.placementPreview.setTarget(null);
            this.text = "Placement delay";
         } else {
            List list2 = this.blockSlots();
            if (list2.isEmpty()) {
               this.reset();
               this.setStatus("No suitable blocks in held hands or hotbar");
            } else {
               for (BlockPos pos2 : this.targets()) {
                  if (BlockPlacementController.isPlaceable2(pos2)) {
                     for (Item item2 : (Iterable<Item>) (Iterable<?>) list2) {
                        if (BlockPlacementController.findHit(pos2, item2, this.range.getValue(), true, this.autoSwitch.getValue()) != null) {
                           this.blockPos = pos2;
                           boolean flag2 = BlockPlacementController.place(
                              this,
                              pos2,
                              item2,
                              this.range.getValue(),
                              true,
                              this.autoSwitch.getValue(),
                              () -> this.canPlace() && pos2.equals(this.blockPos) && this.targets().contains(pos2),
                              arg3 -> {
                                 this.intValue2 = mc.player.age + this.delay.getValue().intValue() + 1;
                                 this.text = arg3 ? "Bridging" : "Placement rejected; retrying";
                              }
                           );
                           if (flag2) {
                              this.placementPreview.setTarget(pos2);
                              this.text = "Aiming at bridge block";
                              return;
                           }

                           this.blockPos = null;
                        }
                     }
                  }
               }

               this.placementPreview.setTarget(null);
               this.setStatus("Waiting for a reachable support face beneath your path");
            }
         }
      }
   }
}
