package com.larpclient.module;

import com.larpclient.AutoTunnel;
import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import com.larpclient.InteractionCoordinator;
import com.larpclient.LarpClient;
import com.larpclient.MovementKeys;
import com.larpclient.ViewController;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.EntityHitResult;

public final class WTap extends Module {
   private static WTap wTap;
   private final BooleanSetting playersOnly = this.addSetting(new BooleanSetting("Players Only", "Only release forward after attacking a player", true));
   private final BooleanSetting weaponsOnly = this.addSetting(new BooleanSetting("Weapons Only", "Require a held melee weapon", true));
   private final NumberSetting releaseDuration = this.addSetting(
      new NumberSetting("Release Duration", "Forward release in native input ticks", 1.0, 1.0, 3.0, 1.0)
   );
   private final MovementKeys.TapTracker tapTracker = new MovementKeys.TapTracker();
   private final MovementKeys.WorldGuard worldGuard = new MovementKeys.WorldGuard();
   private ClientPlayerEntity clientPlayerEntity;
   private Object lock;
   private String text = "Waiting for a sprint attack";

   public WTap() {
      super("W Tap", "Briefly release forward after a charged sprint attack", Category.COMBAT, -1);
      wTap = this;
   }

   public static void onAttackStart(PlayerEntity player2, Entity entity2) {
      if (wTap != null && wTap.isEnabled()) {
         WTap wTap2 = wTap;
         if (wTap2 != null && player2 == getMc().player) {
            wTap2.worldGuard.reset();
            if (wTap2.isRuntimeActive() && player2 == getMc().player && player2 instanceof ClientPlayerEntity player3) {
               int i = !InteractionCoordinator.isAttackingNow()
                     && mc.options.attackKey.isPressed()
                     && mc.crosshairTarget instanceof EntityHitResult entityHitResult
                     && entityHitResult.getEntity() == entity2
                  ? 1
                  : 0;
               boolean flag = wTap2.isValidTarget(entity2);
               boolean flag2 = MovementKeys.shouldReset(
                  i != 0,
                  wTap2.canAct(player3),
                  player3.isSprinting(),
                  mc.options.forwardKey.isPressed(),
                  mc.options.backKey.isPressed(),
                  mc.options.sneakKey.isPressed(),
                  player3.getAttackCooldownProgress(0.5F),
                  flag
               );
               wTap2.worldGuard.begin(player2, entity2, flag2);
               if (flag2) {
                  wTap2.clientPlayerEntity = player3;
                  wTap2.lock = mc.world;
               }
            }
         }
      }
   }

   public static void onHitConfirmed(PlayerEntity player4, Entity entity3) {
      if (wTap != null && wTap.isEnabled()) {
         WTap wTap3 = wTap;
         if (wTap3 != null) {
            wTap3.worldGuard.confirm(player4, entity3);
         }
      }
   }

   public static void onAttack(PlayerEntity player5, Entity entity4) {
      if (wTap != null && wTap.isEnabled()) {
         WTap wTap4 = wTap;
         if (wTap4 != null
            && player5 == getMc().player
            && wTap4.worldGuard.isConfirmed(player5, entity4)
            && wTap4.isRuntimeActive()
            && player5 == wTap4.clientPlayerEntity
            && wTap4.canAct(wTap4.clientPlayerEntity)) {
            wTap4.tapTracker.schedule(wTap4.releaseDuration.getValue().intValue());
            wTap4.text = "Forward release queued";
            ClientLog.debug("WTap", "Executed manual sprint attack; release queued for {} input ticks", wTap4.releaseDuration.getValue().intValue());
         }
      }
   }

   public static PlayerInput applyInput(ClientPlayerEntity player6, PlayerInput playerInput) {
      if (wTap != null && wTap.isEnabled()) {
         WTap wTap5 = wTap;
         if (wTap5 != null && wTap5.isRuntimeActive()) {
            if (wTap5.clientPlayerEntity != player6 || wTap5.lock != getMc().world || !wTap5.canAct(player6) || !playerInput.forward() || playerInput.backward() || playerInput.sneak()) {
               wTap5.reset("Input or movement context changed");
               return playerInput;
            } else if (!wTap5.tapTracker.consume(player6.age, true)) {
               wTap5.text = "Waiting for a sprint attack";
               return playerInput;
            } else {
               wTap5.text = "Releasing forward";
               player6.setSprinting(false);
               PlayerInput playerInput2 = MovementKeys.forwardOnly(playerInput);
               player6.input.movementVector = MovementKeys.movementOf(playerInput2);
               return playerInput2;
            }
         } else {
            return playerInput;
         }
      } else {
         return playerInput;
      }
   }

   public static boolean isActive() {
      if (wTap != null && wTap.isEnabled()) {
         WTap wTap6 = wTap;
         MinecraftClient client2 = getMc();
         if (wTap6 == null || !wTap6.isRuntimeActive() || client2.player == null) {
            return false;
         } else if (wTap6.clientPlayerEntity == client2.player && wTap6.lock == client2.world && wTap6.canAct(client2.player)) {
            return wTap6.tapTracker.isTick(client2.player.age);
         } else {
            wTap6.reset("Sprint ownership changed");
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean canAct(ClientPlayerEntity player7) {
      if (player7 != null
         && player7 == getMc().player
         && InputUtil.canControl()
         && InteractionCoordinator.canInteractNow()
         && mc.isWindowFocused()
         && ViewController.getOwner() == ViewController.Owner.NONE
         && !player7.isUsingItem()
         && !player7.isTouchingWater()
         && !player7.isInLava()
         && !player7.isClimbing()
         && !player7.hasVehicle()
         && !player7.getAbilities().flying
         && !player7.isGliding()
         && !player7.isSleeping()
         && !player7.hasBlindnessEffect()
         && !player7.noClip
         && !player7.isInSneakingPose()
         && !player7.isSneaking()
         && AutoTunnel.getVec2f() == null) {
         AirStuck airStuck = AirStuck.getAirStuck();
         ElytraMotion elytraMotion = ElytraMotion.getElytraMotion();
         Fly fly = Fly.getFly();
         return (airStuck == null || !airStuck.isFrozen()) && (elytraMotion == null || !elytraMotion.isActive()) && (fly == null || !fly.isFlying()) && !Aura.isRunning();
      } else {
         return false;
      }
   }

   private boolean isValidTarget(Entity entity5) {
      if (!(
         entity5 instanceof LivingEntity living
            && entity5 != mc.player
            && living.isAlive()
            && !entity5.isRemoved()
            && !entity5.isSpectator()
            && entity5.getEntityWorld() == mc.world
            && !entity5.isInvisible()
            && !mc.player.isTeammate(entity5)
            && (!this.playersOnly.getValue() || entity5 instanceof PlayerEntity)
            && mc.player.canSee(entity5)
            && !(InteractionCoordinator.distanceTo(entity5) > mc.player.getEntityInteractionRange() + 1.0E-7)
      )) {
         return false;
      } else if (this.weaponsOnly.getValue() && !isHoldingWeapon(mc.player)) {
         return false;
      } else {
         LarpClient larpClient = LarpClient.getInstance();
         MCFriend mCFriend = larpClient != null && larpClient.getModuleManager() != null ? larpClient.getModuleManager().get(MCFriend.class) : null;
         return !(entity5 instanceof PlayerEntity) || mCFriend == null || !mCFriend.contains(entity5.getName().getString());
      }
   }

   public static boolean isHoldingWeapon(PlayerEntity player8) {
      ItemStack stack = player8.getMainHandStack();
      return !stack.isEmpty() && (stack.isIn(ItemTags.SWORDS) || stack.isIn(ItemTags.AXES) || stack.isIn(ItemTags.MELEE_WEAPON_ENCHANTABLE));
   }

   private void reset(String text2) {
      if (this.tapTracker.isActive()) {
         ClientLog.debug("WTap", "Release cancelled: {}; native input resumes", text2);
      }

      this.tapTracker.reset();
      this.worldGuard.reset();
      this.text = "Waiting for a sprint attack";
   }

   public static void onCorrection(ClientPlayerEntity player9) {
      WTap wTap7 = wTap;
      if (wTap7 != null && wTap7.clientPlayerEntity == player9) {
         wTap7.reset("Position correction");
      }
   }

   @Override
   public void onEnable() {
      this.reset("Activated");
   }

   @Override
   public void onDisable() {
      this.reset("Disabled or disconnected");
      this.clientPlayerEntity = null;
      this.lock = null;
   }

   public static void tick() {
      WTap wTap8 = wTap;
      if (wTap8 != null) {
         if (!wTap8.isRuntimeActive()) {
            wTap8.reset("Runtime unavailable");
         } else if (wTap8.clientPlayerEntity != null && (wTap8.clientPlayerEntity != getMc().player || wTap8.lock != mc.world || !wTap8.canAct(mc.player))) {
            wTap8.reset("Context unavailable");
         }
      }
   }

   @Override
   public void onTick() {
      tick();
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }

   @Override
   public String getStatus() {
      return this.text;
   }
}
