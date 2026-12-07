package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.CombatState;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import com.larpclient.ProjectileMath;
import com.larpclient.RayBoxMath;
import com.larpclient.RodAttemptState;
import com.larpclient.RotationArbiter;
import com.larpclient.mixin.ClientPlayerInteractionManagerAccessor;
import com.larpclient.mixin.MinecraftClientAccessor;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class RodSwap extends Module {
   private static RodSwap rodSwap;
   private final ModeSetting mode = this.addSetting(
      new ModeSetting(
         "Mode", "Cast Only returns after contact or a miss; Hook and Reel pulls a confirmed hooked player", "Cast Only", "Cast Only", "Hook and Reel"
      )
   );
   private final KeybindSetting x = this.addSetting(
      new KeybindSetting("Cast Bind", "Press once for a rod attempt at the player in your cast path; separate from the module toggle", -1)
   );
   private final BooleanSetting automatic = this.addSetting(
      new BooleanSetting("Automatic", "Cast once per encounter at an approaching player beyond sword reach", false)
   );
   private final BooleanSetting attackHeld = this.addSetting(new BooleanSetting("Attack Held", "Require holding attack for automatic casts", true));
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Maximum target distance; aim the rod yourself", 6.0, 3.0, 8.0, 0.25));
   private final NumberSetting cooldown = this.addSetting(
      new NumberSetting("Cooldown", "Minimum milliseconds between cast requests", 750.0, 250.0, 2000.0, 50.0)
   );
   private final NumberSetting timeout = this.addSetting(
      new NumberSetting("Timeout", "Maximum milliseconds before returning to the sword, including delayed server replies", 1000.0, 250.0, 2000.0, 50.0)
   );
   private final HotbarSwapSession hotbarSwapSession = new HotbarSwapSession(this);
   private final RodAttemptState rodAttemptState = new RodAttemptState();
   private final RodAttemptState.State state = new RodAttemptState.State();
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;
   private PlayerEntity playerEntity;
   private FishingBobberEntity fishingBobberEntity;
   private ItemStack itemStack = ItemStack.EMPTY;
   private int intValue = -1;
   private int intValue2 = -1;
   private long longValue;
   private String text = "Set a Cast Bind";

   public RodSwap() {
      super("Rod Swap", "Cast a hotbar rod at a player, then return to your sword", Category.COMBAT, -1);
      rodSwap = this;
      this.attackHeld.visibleWhen(this.automatic::getValue);
      this.mode.onChanged(arg -> this.cancel("Mode changed", true));
      this.x.onChanged(arg -> this.cancel("Bind changed", true));
      this.automatic.onChanged(arg -> {
         this.cancel("Automatic changed", true);
         this.state.clear();
      });
   }

   public List<Setting<?>> generalSettings() {
      return List.of(this.mode, this.x, this.automatic, this.attackHeld);
   }

   public List<Setting<?>> timingSettings() {
      return List.of(this.range, this.cooldown, this.timeout);
   }

   public static void onKey(int i) {
      if (rodSwap != null && rodSwap.isEnabled()) {
         RodSwap rodSwap2 = rodSwap;
         if (rodSwap2 != null && rodSwap2.isRuntimeActive() && i > 0 && i == rodSwap2.x.getValue() && rodSwap2.canAct() && !rodSwap2.rodAttemptState.isActive()) {
            rodSwap2.rodAttemptState.markThrown(System.nanoTime());
         }
      }
   }

   public static void onManualSlot() {
      if (rodSwap != null && rodSwap.isRuntimeActive()) {
         rodSwap.cancel("Manual slot selection", false);
         rodSwap.rodAttemptState.markHooked(System.nanoTime());
      }
   }

   public static boolean isActive() {
      return rodSwap != null && rodSwap.isEnabled()
         ? rodSwap != null && rodSwap.isRuntimeActive() && rodSwap.rodAttemptState.isActive() && rodSwap.hotbarSwapSession.isSwapped()
         : false;
   }

   public static void onSwordInput() {
      if (isActive()) {
         rodSwap.cancel("Sword input", true);
      }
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
      this.clientPlayerEntity = getMc().player;
      this.clientWorld = mc.world;
      this.rodAttemptState.reset();
      this.state.clear();
      this.longValue = System.nanoTime();
      this.text = "Ready";
      ClientLog.info("RodSwap", "Enabled; mode={}, automatic={}, manual aim, bounded hotbar return", this.mode.getValue(), this.automatic.getValue());
   }

   @Override
   public void onDisable() {
      this.cancel("Disabled or disconnected", true);
      this.state.clear();
      this.clientPlayerEntity = null;
      this.clientWorld = null;
   }

   private boolean canAct() {
      MinecraftClient client2 = getMc();
      return this.clientPlayerEntity != null
         && this.clientPlayerEntity == client2.player
         && this.clientWorld != null
         && this.clientWorld == client2.world
         && CombatState.canActNow(client2)
         && !this.clientPlayerEntity.isSpectator()
         && this.clientPlayerEntity.isAlive();
   }

   private boolean wasAttackPressed() {
      for (KeyBinding keyBinding : mc.options.hotbarKeys) {
         if (CombatState.wasClicked(keyBinding)) {
            return true;
         }
      }

      return false;
   }

   private boolean isHoldingRod() {
      return this.clientPlayerEntity != null
         && this.intValue >= 0
         && this.intValue < 9
         && this.clientPlayerEntity.getInventory().getStack(this.intValue).isIn(ItemTags.SWORDS)
         && ItemStack.areItemsAndComponentsEqual(this.itemStack, this.clientPlayerEntity.getInventory().getStack(this.intValue));
   }

   private boolean isUsableRod(int i2) {
      if (this.clientPlayerEntity != null && this.clientWorld != null && i2 >= 0 && i2 < 9) {
         ItemStack stack = this.clientPlayerEntity.getInventory().getStack(i2);
         return stack.isOf(Items.FISHING_ROD)
            && !stack.willBreakNextUse()
            && stack.isItemEnabled(this.clientWorld.getEnabledFeatures())
            && !this.clientPlayerEntity.getItemCooldownManager().isCoolingDown(stack);
      } else {
         return false;
      }
   }

   private int rodSlot() {
      for (int i3 = 0; i3 < 9; i3++) {
         if (this.isUsableRod(i3)) {
            return i3;
         }
      }

      return -1;
   }

   private boolean isEnemy(Entity entity2) {
      return entity2 instanceof PlayerEntity player2
         && CombatState.isValidTarget(this.clientPlayerEntity, player2)
         && !this.clientPlayerEntity.isTeammate(player2)
         && player2.canHit();
   }

   private static Vec3d velocityOf(Entity entity3) {
      return entity3.getEntityPos().subtract(entity3.lastX, entity3.lastY, entity3.lastZ);
   }

   private PlayerEntity getPlayerEntity() {
      ProjectileMath.State state2 = ProjectileMath.launch(
         this.clientPlayerEntity.getEyePos(), this.clientPlayerEntity.getYaw(), this.clientPlayerEntity.getPitch()
      );
      List list = this.clientWorld
         .getOtherEntities(
            this.clientPlayerEntity,
            this.clientPlayerEntity.getBoundingBox().expand(this.range.getValue() + 4.0),
            arg2 -> arg2.isAlive() && !arg2.isSpectator() && arg2.canBeHitByProjectile() && arg2 != this.clientPlayerEntity.getVehicle()
         );

      for (int i4 = 0; i4 < 20; i4++) {
         Vec3d vec = state2.position();
         Vec3d vec2 = state2.collisionEnd();
         BlockHitResult blockHitResult = this.clientWorld.raycast(new RaycastContext(vec, vec2, ShapeType.COLLIDER, FluidHandling.ANY, this.clientPlayerEntity));
         double d = blockHitResult.getType() == Type.MISS ? Double.POSITIVE_INFINITY : vec.squaredDistanceTo(blockHitResult.getPos());
         Entity entity4 = null;

         for (Entity entity5 : (Iterable<Entity>) (Iterable<?>) list) {
            Box box = entity5.getBoundingBox().offset(ProjectileMath.scaleTo(velocityOf(entity5), i4)).expand(ProjectileMath.chargeFactor(i4));
            double d2 = ProjectileMath.hitDistance(vec, vec2, box);
            if (d2 < d) {
               d = d2;
               entity4 = entity5;
            }
         }

         if (entity4 != null) {
            return this.isEnemy(entity4) && RayBoxMath.distanceTo(this.clientPlayerEntity.getEyePos(), entity4.getBoundingBox()) <= this.range.getValue()
               ? (PlayerEntity)entity4
               : null;
         }

         if (blockHitResult.getType() != Type.MISS) {
            return null;
         }

         state2 = state2.next();
      }

      return null;
   }

   private boolean isHookTimedOut(long l) {
      return this.isRuntimeActive()
         && this.canAct()
         && !this.rodAttemptState.isActive()
         && this.rodAttemptState.isHookExpired(l)
         && l - this.longValue >= 0L
         && this.clientPlayerEntity.getMainHandStack().isIn(ItemTags.SWORDS)
         && this.clientPlayerEntity.fishHook == null
         && !this.clientPlayerEntity.getOffHandStack().isOf(Items.FISHING_ROD)
         && !this.clientPlayerEntity.isTouchingWater()
         && CombatState.isBusy(mc, this.clientPlayerEntity)
         && !CombatState.isInWorld(this.clientPlayerEntity)
         && !CombatState.isAttackPressed(mc)
         && !CombatState.isUsePressed(mc)
         && !this.wasAttackPressed()
         && !RotationArbiter.isActive()
         && HotbarSwapSession.isAvailable(this)
         && !InteractionCoordinator.hasPending()
         && ((MinecraftClientAccessor)mc).larpUseDelay() <= 0;
   }

   private boolean isValidTarget(PlayerEntity player3) {
      return player3 != null
         && this.automatic.getValue()
         && (!this.attackHeld.getValue() || mc.options.attackKey.isPressed())
         && this.state.isExpired(player3.getId())
         && ProjectileMath.isInRange(
            RayBoxMath.distanceTo(this.clientPlayerEntity.getEyePos(), player3.getBoundingBox()),
            this.clientPlayerEntity.getEntityInteractionRange(),
            this.range.getValue()
         )
         && ProjectileMath.isMovingToward(
            player3.getEntityPos().subtract(this.clientPlayerEntity.getEntityPos()), velocityOf(player3).subtract(velocityOf(this.clientPlayerEntity))
         );
   }

   public void tick() {
      if (this.isEnabled() && this.isRuntimeActive()) {
         if (this.clientPlayerEntity != getMc().player || this.clientWorld != mc.world) {
            this.cancel("World changed", false);
            this.state.clear();
            this.clientPlayerEntity = mc.player;
            this.clientWorld = mc.world;
         }

         if (!this.canAct()) {
            this.cancel("Paused", true);
         } else if (this.wasAttackPressed()) {
            this.cancel("Manual slot selection", false);
            this.rodAttemptState.markHooked(System.nanoTime());
         } else if (this.rodAttemptState.isActive()) {
            if (!this.hotbarSwapSession.isSwapped()) {
               this.cancel("Slot ownership changed", false);
               this.rodAttemptState.markHooked(System.nanoTime());
            } else if (this.isHoldingRod()
               && this.isUsableRod(this.intValue2)
               && HotbarSwapSession.isAvailable(this)
               && CombatState.isBusy(mc, this.clientPlayerEntity)
               && !CombatState.isUsePressed(mc)
               && !CombatState.isAttackPressed(mc)
               && (!mc.options.attackKey.isPressed() || mc.crosshairTarget == null || mc.crosshairTarget.getType() != Type.BLOCK)
               && (
                  !this.isEnemy(this.playerEntity)
                     || !(
                        RayBoxMath.distanceTo(this.clientPlayerEntity.getEyePos(), this.playerEntity.getBoundingBox())
                           <= this.clientPlayerEntity.getEntityInteractionRange() + 0.15
                     )
               )) {
               if (!this.isEnemy(this.playerEntity)) {
                  this.cancel("Target unavailable", true);
               } else {
                  FishingBobberEntity fishingBobberEntity2 = this.clientPlayerEntity.fishHook;
                  if (fishingBobberEntity2 == null || fishingBobberEntity2.getPlayerOwner() == this.clientPlayerEntity && fishingBobberEntity2.getEntityWorld() == this.clientWorld && !fishingBobberEntity2.isRemoved()) {
                     if (this.fishingBobberEntity != null && fishingBobberEntity2 != null && fishingBobberEntity2 != this.fishingBobberEntity) {
                        this.cancel("Bobber replaced", true);
                     } else {
                        if (fishingBobberEntity2 != null && this.fishingBobberEntity == null) {
                           this.fishingBobberEntity = fishingBobberEntity2;
                           ClientLog.debug("RodSwap", "Owned bobber observed; entity={}", this.fishingBobberEntity.getId());
                        }

                        Entity entity6 = fishingBobberEntity2 == null ? null : fishingBobberEntity2.getHookedEntity();
                        int i5 = fishingBobberEntity2 != null
                              && fishingBobberEntity2.age > 2
                              && fishingBobberEntity2.getEntityPos().subtract(this.playerEntity.getBoundingBox().getCenter()).dotProduct(fishingBobberEntity2.getVelocity()) > 0.0
                              && fishingBobberEntity2.squaredDistanceTo(this.playerEntity) > 2.25
                           ? 1
                           : 0;
                        RodAttemptState.Action action2 = this.rodAttemptState
                           .decide(
                              System.nanoTime(),
                              fishingBobberEntity2 != null,
                              entity6 == this.playerEntity,
                              entity6 != null && entity6 != this.playerEntity,
                              fishingBobberEntity2 != null && fishingBobberEntity2.isOnGround(),
                              i5 != 0
                           );
                        if (action2 == RodAttemptState.Action.RESTORE) {
                           this.cancel(entity6 == this.playerEntity ? "Contact observed" : "Attempt ended or timed out", true);
                        } else if (action2 == RodAttemptState.Action.REEL) {
                           this.text = "Player hooked";
                        }
                     }
                  } else {
                     this.cancel("Bobber unavailable", true);
                  }
               }
            } else {
               this.cancel("Sword or hand action takes priority", true);
            }
         }
      }
   }

   @Override
   public void onTick() {
      if (!this.canAct()) {
         this.cancel("Paused", true);
      } else if (this.rodAttemptState.isActive()) {
         if (this.rodAttemptState.getPhase() == RodAttemptState.Phase.REEL) {
            InteractionCoordinator.submit(this, this::reel, this::canReel);
         }
      } else {
         long l2 = System.nanoTime();
         byte b = (byte)(this.rodAttemptState.isThrowPending(l2) ? 1 : 0);
         if (b != 0 || this.automatic.getValue() && (!this.attackHeld.getValue() || mc.options.attackKey.isPressed())) {
            if (!this.isHookTimedOut(l2)) {
               this.rodAttemptState.isThrowPending(l2);
               this.text = !this.clientPlayerEntity.getMainHandStack().isIn(ItemTags.SWORDS)
                  ? "Equip a sword"
                  : (
                     this.clientPlayerEntity.getOffHandStack().isOf(Items.FISHING_ROD)
                        ? "Move offhand rod to hotbar"
                        : (
                           this.clientPlayerEntity.fishHook != null
                              ? "Existing bobber"
                              : (l2 - this.longValue < 0L ? "Cast cooldown" : "Waiting for free hands")
                        )
                  );
            } else {
               PlayerEntity player4 = this.getPlayerEntity();
               this.state.select(player4 == null ? -1 : player4.getId());
               if (player4 == null) {
                  this.text = "Aim at a player in rod range";
               } else if (b == 0 && !this.isValidTarget(player4)) {
                  this.text = "Ready";
               } else {
                  int i6 = this.rodSlot();
                  if (i6 < 0) {
                     this.text = "No usable rod in hotbar";
                  } else {
                     InteractionCoordinator.submit(
                        this,
                        () -> this.cast(player4, i6),
                        () -> this.isHookTimedOut(System.nanoTime())
                           && this.isUsableRod(i6)
                           && this.isEnemy(player4)
                           && (b != 0 ? this.rodAttemptState.isThrowPending(System.nanoTime()) : this.isValidTarget(player4))
                           && this.getPlayerEntity() == player4
                     );
                  }
               }
            }
         } else {
            this.text = this.automatic.getValue() ? "Hold attack to auto cast" : "Ready";
         }
      }
   }

   private void cast(PlayerEntity player5, int i7) {
      this.intValue = this.clientPlayerEntity.getInventory().getSelectedSlot();
      this.itemStack = this.clientPlayerEntity.getMainHandStack().copy();
      this.intValue2 = i7;
      if (!this.hotbarSwapSession.swapTo(this.clientPlayerEntity, i7)) {
         this.cancel("Hotbar busy", false);
      } else {
         this.playerEntity = player5;
         this.fishingBobberEntity = null;
         this.rodAttemptState.begin(System.nanoTime(), this.timeout.getValue().longValue() * 1000000L, this.mode.is("Hook and Reel"));
         this.state.selectSlot(player5.getId());
         this.longValue = System.nanoTime() + this.cooldown.getValue().longValue() * 1000000L;
         boolean flag = mc.interactionManager.interactItem(this.clientPlayerEntity, Hand.MAIN_HAND).isAccepted();
         if (!flag) {
            this.cancel("Cast rejected locally", true);
         } else {
            this.clientPlayerEntity.swingHand(Hand.MAIN_HAND);
            ((MinecraftClientAccessor)mc).larpUseDelay(4);
            this.text = "Cast requested";
            ClientLog.debug(
               "RodSwap",
               "Cast requested; mode={}, rodSlot={}, swordSlot={}, target={}",
               this.mode.getValue(),
               i7 + 1,
               this.intValue + 1,
               this.playerEntity.getId()
            );
         }
      }
   }

   private boolean canReel() {
      return this.isRuntimeActive()
         && this.canAct()
         && this.rodAttemptState.getPhase() == RodAttemptState.Phase.REEL
         && this.hotbarSwapSession.isSwapped()
         && this.isHoldingRod()
         && this.isUsableRod(this.intValue2)
         && HotbarSwapSession.isAvailable(this)
         && CombatState.isBusy(mc, this.clientPlayerEntity)
         && !CombatState.isUsePressed(mc)
         && !CombatState.isAttackPressed(mc)
         && !CombatState.isInWorld(this.clientPlayerEntity)
         && ((MinecraftClientAccessor)mc).larpUseDelay() <= 0
         && this.fishingBobberEntity != null
         && this.clientPlayerEntity.fishHook == this.fishingBobberEntity
         && this.fishingBobberEntity.getHookedEntity() == this.playerEntity
         && this.isEnemy(this.playerEntity);
   }

   private void reel() {
      if (this.canReel()) {
         this.rodAttemptState.confirmHook();
         if (!mc.interactionManager.interactItem(this.clientPlayerEntity, Hand.MAIN_HAND).isAccepted()) {
            this.cancel("Reel rejected locally", true);
         } else {
            this.clientPlayerEntity.swingHand(Hand.MAIN_HAND);
            ((MinecraftClientAccessor)mc).larpUseDelay(4);
            this.text = "Reel requested";
            ClientLog.debug("RodSwap", "Reel requested for confirmed target {}; awaiting bobber removal", this.playerEntity.getId());
         }
      }
   }

   private void cancel(String text2, boolean flag2) {
      InteractionCoordinator.cancel(this);
      int i8 = !this.rodAttemptState.isActive() && !this.hotbarSwapSession.isActive() ? 0 : 1;
      RodAttemptState.Phase phase = this.rodAttemptState.getPhase();
      int i9 = this.clientPlayerEntity != null
            && this.clientPlayerEntity == getMc().player
            && this.clientWorld == mc.world
            && this.clientPlayerEntity.isAlive()
         ? 1
         : 0;
      int i10 = i9 != 0 ? this.clientPlayerEntity.getInventory().getSelectedSlot() : -1;
      this.hotbarSwapSession.restore(getMc(), flag2 && i9 != 0 && this.isHoldingRod());
      if (i9 != 0 && mc.interactionManager != null && i10 != this.clientPlayerEntity.getInventory().getSelectedSlot()) {
         ((ClientPlayerInteractionManagerAccessor)mc.interactionManager).larpSyncCarriedItem();
      }

      this.rodAttemptState.reset();
      this.playerEntity = null;
      this.fishingBobberEntity = null;
      this.itemStack = ItemStack.EMPTY;
      this.intValue = -1;
      this.intValue2 = -1;
      this.text = text2;
      if (i8 != 0) {
         ClientLog.debug(
            "RodSwap",
            "{} at {}; return requested={}, original slot restored={}",
            text2,
            phase,
            flag2,
            i9 != 0 && i10 != this.clientPlayerEntity.getInventory().getSelectedSlot()
         );
      }
   }
}
