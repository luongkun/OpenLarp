package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClientLog;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import com.larpclient.RotationArbiter;
import com.larpclient.ViewController;
import com.larpclient.mixin.ClientPlayerInteractionManagerAccessor;
import com.larpclient.mixin.MinecraftClientAccessor;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.attribute.EnvironmentAttributes;

public final class AutoMLG extends Module {
   public static final float FLOAT_VALUE = 89.5F;
   public static final double DOUBLE_VALUE = -0.6;
   public static final int INT_VALUE = 3;
   public static final int INT_VALUE2 = 40;
   private final NumberSetting fallDistance = this.addSetting(
      new NumberSetting("Fall Distance", "Blocks fallen before the water bucket is readied", 8.0, 3.0, 40.0, 1.0)
   );
   private final BooleanSetting pickUp = this.addSetting(new BooleanSetting("Pick Up", "Pick the water back up after landing", true));
   private final HotbarSwapSession hotbarSwapSession = new HotbarSwapSession(this);
   private AutoMLG.Stage stage = AutoMLG.Stage.IDLE;
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;
   private float floatValue;
   private int intValue;
   private String text = "Ready";

   public AutoMLG() {
      super("Auto MLG", "Place water below you before a long fall lands", Category.MOVEMENT, -1);
   }

   public static boolean shouldPlace(boolean flag, boolean flag2, double d, double d2, double d3) {
      return !flag && !flag2 && d >= d3 && d2 < -0.6;
   }

   public static boolean isLanded(boolean flag3, boolean flag4, int i) {
      return (flag3 || flag4) && i >= 3;
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.INTENT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      return this.isEnabled() ? this.text : "";
   }

   @Override
   public void onEnable() {
      this.reset();
      this.clientPlayerEntity = mc.player;
      this.clientWorld = mc.world;
      this.text = "Ready";
      ClientLog.info("AutoMLG", "Enabled; fall distance {} blocks, pick up={}", this.fallDistance.getValue().intValue(), this.pickUp.getValue());
   }

   @Override
   public void onDisable() {
      InteractionCoordinator.cancel(this);
      if (this.stage != AutoMLG.Stage.IDLE && this.clientPlayerEntity != null && this.clientPlayerEntity == getMc().player) {
         this.hotbarSwapSession.restore(mc, true);
         this.clientPlayerEntity.setPitch(this.floatValue);
      }

      this.reset();
      this.clientPlayerEntity = null;
      this.clientWorld = null;
   }

   private void reset() {
      InteractionCoordinator.cancel(this);
      this.stage = AutoMLG.Stage.IDLE;
      this.intValue = 0;
   }

   private boolean canAct() {
      ViewController.Owner owner = ViewController.getOwner();
      return !InteractionCoordinator.canAct() || mc.currentScreen != null || owner != ViewController.Owner.NONE;
   }

   @Override
   public void onTick() {
      if (this.clientPlayerEntity != mc.player || this.clientWorld != mc.world) {
         this.hotbarSwapSession.restore(getMc(), false);
         this.reset();
         this.clientPlayerEntity = mc.player;
         this.clientWorld = mc.world;
      }

      if (this.canAct()) {
         if (this.stage != AutoMLG.Stage.IDLE) {
            this.text = "Paused";
         }
      } else {
         switch (this.stage) {
            case IDLE:
               this.checkFall();
               break;
            case ARMED:
               this.tickFalling();
               break;
            case PICKUP:
               this.tickPickup();
               break;
            case RESTORE:
               this.restore();
         }
      }
   }

   private void checkFall() {
      PlayerAbilities playerAbilities = this.clientPlayerEntity.getAbilities();
      if (!playerAbilities.flying
         && !playerAbilities.invulnerable
         && !this.clientPlayerEntity.isGliding()
         && !this.clientPlayerEntity.hasVehicle()
         && shouldPlace(
            this.clientPlayerEntity.isOnGround(),
            this.clientPlayerEntity.isTouchingWater(),
            this.clientPlayerEntity.fallDistance,
            this.clientPlayerEntity.getVelocity().y,
            this.fallDistance.getValue()
         )) {
         if (BlockPlacementController.slotOf(Items.WATER_BUCKET, true) == -1) {
            this.text = "No water bucket in hotbar or hands";
         } else if (this.clientWorld
            .getEnvironmentAttributes()
            .getAttributeValue(EnvironmentAttributes.WATER_EVAPORATES_GAMEPLAY, this.clientPlayerEntity.getBlockPos())) {
            this.text = "Water evaporates here";
         } else {
            this.floatValue = this.clientPlayerEntity.getPitch();
            this.intValue = 0;
            this.stage = AutoMLG.Stage.ARMED;
            this.text = "Falling";
            this.swapTo(Items.WATER_BUCKET);
            ClientLog.debug(
               "AutoMLG",
               "Armed after {} blocks at {} blocks per tick",
               String.format(Locale.ROOT, "%.1f", this.clientPlayerEntity.fallDistance),
               String.format(Locale.ROOT, "%.2f", this.clientPlayerEntity.getVelocity().y)
            );
            this.tickFalling();
         }
      }
   }

   private void tickFalling() {
      if (!this.clientPlayerEntity.isOnGround() && !this.clientPlayerEntity.isTouchingWater() && !(this.clientPlayerEntity.fallDistance <= 0.0)) {
         this.lookDown();
         this.text = "Falling";
         if (this.aimPoint(this.clientPlayerEntity.getYaw(), 89.5F) != null) {
            InteractionCoordinator.submit(this, this::placeWater, this::isReadyToPlace);
         }
      } else {
         this.stage = AutoMLG.Stage.RESTORE;
         this.restore();
      }
   }

   private void tickPickup() {
      this.lookDown();
      this.intValue++;
      if (this.intValue > 40) {
         this.text = "Pick up timed out";
         this.stage = AutoMLG.Stage.RESTORE;
      } else if (isLanded(this.clientPlayerEntity.isOnGround(), this.clientPlayerEntity.isTouchingWater(), this.intValue)) {
         InteractionCoordinator.submit(this, this::pickUp, () -> this.stage == AutoMLG.Stage.PICKUP && this.hasItem(Items.BUCKET));
      }
   }

   private void restore() {
      int i2 = this.clientPlayerEntity.getInventory().getSelectedSlot();
      this.hotbarSwapSession.restore(mc, true);
      if (mc.interactionManager != null && i2 != this.clientPlayerEntity.getInventory().getSelectedSlot()) {
         ((ClientPlayerInteractionManagerAccessor)mc.interactionManager).larpSyncCarriedItem();
      }

      RotationArbiter.request(this, RotationArbiter.Owner.AUTOMLG, this.clientPlayerEntity.getYaw(), this.floatValue, 1.0);
      this.reset();
      this.text = "Ready";
   }

   private void lookDown() {
      RotationArbiter.request(this, RotationArbiter.Owner.AUTOMLG, this.clientPlayerEntity.getYaw(), 89.5F, 1.0);
   }

   private Vec3d aimPoint(float f, float f2) {
      Vec3d vec = this.clientPlayerEntity.getEyePos();
      Vec3d vec2 = vec.add(Vec3d.fromPolar(f2, f).multiply(this.clientPlayerEntity.getBlockInteractionRange()));
      BlockHitResult blockHitResult = this.clientWorld.raycast(new RaycastContext(vec, vec2, ShapeType.OUTLINE, FluidHandling.NONE, this.clientPlayerEntity));
      return blockHitResult.getType() == Type.BLOCK ? blockHitResult.getPos() : null;
   }

   private boolean isReadyToPlace() {
      return this.stage == AutoMLG.Stage.ARMED
         && !this.clientPlayerEntity.isOnGround()
         && !this.clientPlayerEntity.isTouchingWater()
         && Math.abs(this.clientPlayerEntity.getPitch() - 89.5F) < 0.5F
         && !this.clientPlayerEntity.isUsingItem()
         && this.hasItem(Items.WATER_BUCKET)
         && this.aimPoint(this.clientPlayerEntity.getYaw(), this.clientPlayerEntity.getPitch()) != null;
   }

   private boolean hasItem(Item item2) {
      int i3 = BlockPlacementController.slotOf(item2, true);
      return i3 == -2 || i3 >= 0 && (i3 == this.clientPlayerEntity.getInventory().getSelectedSlot() || HotbarSwapSession.isAvailable(this));
   }

   private Hand swapTo(Item item3) {
      int i4 = BlockPlacementController.slotOf(item3, true);
      if (i4 == -2) {
         return Hand.OFF_HAND;
      } else if (i4 < 0) {
         return null;
      } else {
         return i4 != this.clientPlayerEntity.getInventory().getSelectedSlot() && !this.hotbarSwapSession.swapTo(this.clientPlayerEntity, i4)
            ? null
            : Hand.MAIN_HAND;
      }
   }

   private boolean useItem(Item item4) {
      Hand hand = this.swapTo(item4);
      if (hand == null) {
         return false;
      } else {
         boolean flag5 = mc.interactionManager.interactItem(this.clientPlayerEntity, hand).isAccepted();
         if (flag5) {
            this.clientPlayerEntity.swingHand(hand);
            ((MinecraftClientAccessor)mc).larpUseDelay(4);
         }

         return flag5;
      }
   }

   private void placeWater() {
      if (this.isReadyToPlace()) {
         if (!this.useItem(Items.WATER_BUCKET)) {
            this.text = "Water placement rejected";
         } else {
            this.stage = this.pickUp.getValue() ? AutoMLG.Stage.PICKUP : AutoMLG.Stage.RESTORE;
            this.intValue = 0;
            this.text = "Water placed";
            ClientLog.debug("AutoMLG", "Water placed after {} blocks", String.format(Locale.ROOT, "%.1f", this.clientPlayerEntity.fallDistance));
         }
      }
   }

   private void pickUp() {
      boolean flag6 = this.useItem(Items.BUCKET);
      this.text = flag6 ? "Water picked up" : "Pick up rejected";
      this.stage = AutoMLG.Stage.RESTORE;
      ClientLog.debug("AutoMLG", "Pick up {}", flag6 ? "requested" : "rejected locally");
   }

   public static enum Stage {
      IDLE,
      ARMED,
      PICKUP,
      RESTORE;
   }
}
