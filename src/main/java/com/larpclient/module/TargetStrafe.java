package com.larpclient.module;

import com.larpclient.AutoTunnel;
import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import com.larpclient.ViewController;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public final class TargetStrafe extends Module {
   private static TargetStrafe targetStrafe;
   private final NumberSetting speed = this.addSetting(new NumberSetting("Speed", "Horizontal orbit speed in blocks per tick", 1.0, 0.1, 1.2, 0.1));
   private final NumberSetting radius = this.addSetting(
      new NumberSetting("Radius", "Distance from the target center, capped inside actual attack reach", 1.0, 1.0, 3.0, 0.1)
   );
   private final ModeSetting direction = this.addSetting(
      new ModeSetting("Direction", "Starting orbit direction; reverse when the path is blocked", "Clockwise", "Clockwise", "Counterclockwise")
   );
   private final BooleanSetting autoJump = this.addSetting(new BooleanSetting("Auto Jump", "Jump while orbiting when grounded with clear headroom", false));
   private final BooleanSetting avoidEdges = this.addSetting(
      new BooleanSetting("Avoid Edges", "Require ground below the orbit path; sneak pauses automatic movement", true)
   );
   private ClientPlayerEntity clientPlayerEntity;
   private ClientPlayerEntity clientPlayerEntity2;
   private ClientWorld clientWorld;
   private LivingEntity livingEntity;
   private long longValue;
   private boolean x;
   private int intValue = 1;
   private int intValue2;
   private long longValue2;
   private String text = "";
   private String text2 = "Waiting for Kill Aura";
   private PlayerInput playerInput;
   private PlayerInput playerInput2;
   private Vec2f vec2f;
   private Vec2f z;

   public TargetStrafe() {
      super("Target Strafe", "Automatically circle Kill Aura's target at an adjustable speed", Category.MOVEMENT, -1);
      targetStrafe = this;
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
      return this.isRuntimeActive() ? this.text2 : "Inactive";
   }

   @Override
   public void onEnable() {
      this.reset();
      this.intValue2 = 0;
      this.setStatus("Waiting for Kill Aura");
      ClientLog.debug(
         "TargetStrafe",
         "Enabled: speed={} blocks/tick, radius={}, auto jump={}, edge checks={}",
         this.speed.getValue(),
         this.radius.getValue(),
         this.autoJump.getValue(),
         this.avoidEdges.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.reset();
      this.intValue2 = 0;
      this.setStatus("Inactive");
   }

   private void reset() {
      this.markTick();
      this.clientPlayerEntity = null;
      this.clientWorld = null;
      this.livingEntity = null;
      this.x = false;
      this.text = "";
   }

   private void setStatus(String text3) {
      if (!this.text2.equals(text3)) {
         this.logStatus(text3);
      }

      this.text2 = text3;
   }

   private void logStatus(String text4) {
      long l = System.nanoTime();
      if (l - this.longValue2 >= 1000000000L) {
         ClientLog.debug("TargetStrafe", "{}", text4);
         this.longValue2 = l;
      }
   }

   @Override
   public void onTick() {
      this.markTick();
      this.x = false;
      if (this.intValue2 > 0) {
         this.intValue2--;
         this.reset();
         this.setStatus("Recovering after position correction");
      } else {
         LivingEntity living = this.getLivingEntity();
         if (living == null) {
            this.reset();
         } else {
            if (living != this.livingEntity || !this.direction.getValue().equals(this.text)) {
               this.intValue = this.direction.is("Clockwise") ? 1 : -1;
               this.text = this.direction.getValue();
               this.logStatus("Orbit target acquired: entity=" + living.getId());
            }

            this.clientPlayerEntity = mc.player;
            this.clientWorld = mc.world;
            this.longValue = mc.world.getTime();
            this.livingEntity = living;
         }
      }
   }

   private LivingEntity getLivingEntity() {
      if (this.isInGame() && InputUtil.canControl() && mc.isWindowFocused() && mc.currentScreen == null && !mc.isPaused()) {
         ClientPlayerEntity player2 = mc.player;
         Fly fly = Fly.getFly();
         AirStuck airStuck = AirStuck.getAirStuck();
         ElytraMotion elytraMotion = ElytraMotion.getElytraMotion();
         if ((fly == null || !fly.isFlying())
            && (airStuck == null || !airStuck.isFrozen())
            && (elytraMotion == null || !elytraMotion.isActive())
            && AutoTunnel.getVec2f() == null
            && ViewController.getOwner() != ViewController.Owner.AUTOTRAP
            && ViewController.getOwner() != ViewController.Owner.AUTOWEB
            && ViewController.getOwner() != ViewController.Owner.AUTOANCHOR) {
            if (player2.hasVehicle()
               || player2.isSpectator()
               || player2.getAbilities().flying
               || player2.isGliding()
               || player2.isTouchingWater()
               || player2.isInLava()
               || player2.isClimbing()
               || player2.isSleeping()
               || player2.hasBlindnessEffect()
               || player2.noClip
               || player2.isUsingItem()
               || player2.isInSneakingPose()
               || player2.isSneaking()
               || mc.options.sneakKey.isPressed()) {
               this.setStatus("Paused for player movement or item use");
               return null;
            } else if (player2.hurtTime > 0) {
               this.setStatus("Paused for knockback");
               return null;
            } else {
               Aura aura = Aura.getAura();
               LivingEntity living2 = aura == null ? null : aura.getLivingEntity();
               if (living2 == null) {
                  this.setStatus("Waiting for Kill Aura target");
                  return null;
               } else if (orbitRadius(player2.getEyePos(), living2.getBoundingBox(), this.radius.getValue(), aura.effectiveReach()) <= 0.0) {
                  this.setStatus("Target is outside vertical attack reach");
                  return null;
               } else {
                  return living2;
               }
            }
         } else {
            this.setStatus("Paused for another movement controller");
            return null;
         }
      } else {
         this.setStatus("Waiting for gameplay");
         return null;
      }
   }

   private boolean isEngaged(ClientPlayerEntity player3) {
      return this.isRuntimeActive()
         && this.intValue2 == 0
         && player3 != null
         && player3 == this.clientPlayerEntity
         && player3 == getMc().player
         && this.clientWorld == mc.world
         && this.longValue == mc.world.getTime()
         && this.livingEntity != null
         && this.getLivingEntity() == this.livingEntity;
   }

   public static boolean isActive() {
      if (targetStrafe != null && targetStrafe.isEnabled()) {
         TargetStrafe targetStrafe2 = targetStrafe;
         if (targetStrafe2 == null) {
            return false;
         } else {
            try {
               return targetStrafe2.isEngaged(getMc().player);
            } catch (RuntimeException e) {
               targetStrafe2.fail("movement ownership", e);
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static PlayerInput applyInput(ClientPlayerEntity player4, PlayerInput playerInput3) {
      if (targetStrafe != null && targetStrafe.isEnabled()) {
         TargetStrafe targetStrafe3 = targetStrafe;
         if (targetStrafe3 == null) {
            return playerInput3;
         } else {
            try {
               if (!targetStrafe3.isEngaged(player4)) {
                  return playerInput3;
               } else if (playerInput3.sneak()) {
                  targetStrafe3.reset();
                  targetStrafe3.setStatus("Paused for sneak input");
                  return playerInput3;
               } else {
                  Vec3d vec = targetStrafe3.orbitTarget();
                  Vec2f vec2f2 = inputDirection(vec, player4.getYaw());
                  int i = vec.lengthSquared() > 0.0
                        && targetStrafe3.autoJump.getValue()
                        && player4.isOnGround()
                        && player4.getVelocity().y <= 0.0
                        && !player4.getAbilities().allowFlying
                        && mc.world.isSpaceEmpty(player4, player4.getBoundingBox().stretch(0.0, 1.3, 0.0))
                     ? 1
                     : 0;
                  targetStrafe3.clientPlayerEntity2 = player4;
                  targetStrafe3.playerInput = playerInput3;
                  targetStrafe3.vec2f = player4.input.movementVector;
                  targetStrafe3.z = vec2f2;
                  player4.input.movementVector = vec2f2;
                  targetStrafe3.playerInput2 = new PlayerInput(
                     vec2f2.y > 0.1F, vec2f2.y < -0.1F, vec2f2.x > 0.1F, vec2f2.x < -0.1F, playerInput3.jump() || i != 0, playerInput3.sneak(), playerInput3.sprint()
                  );
                  return targetStrafe3.playerInput2;
               }
            } catch (RuntimeException e2) {
               targetStrafe3.fail("input", e2);
               return playerInput3;
            }
         }
      } else {
         return playerInput3;
      }
   }

   public static boolean isOrbiting() {
      if (targetStrafe != null && targetStrafe.isEnabled()) {
         TargetStrafe targetStrafe4 = targetStrafe;
         return targetStrafe4 != null
            && targetStrafe4.clientPlayerEntity2 != null
            && targetStrafe4.clientPlayerEntity2 == getMc().player
            && targetStrafe4.clientWorld == mc.world
            && targetStrafe4.longValue == mc.world.getTime()
            && targetStrafe4.clientPlayerEntity2.input.movementVector == targetStrafe4.z;
      } else {
         return false;
      }
   }

   private void markTick() {
      if (this.clientPlayerEntity2 != null
         && this.clientPlayerEntity2 == getMc().player
         && this.clientWorld == mc.world
         && this.longValue == mc.world.getTime()) {
         if (this.clientPlayerEntity2.input.playerInput == this.playerInput2) {
            this.clientPlayerEntity2.input.playerInput = this.playerInput;
         }

         if (this.clientPlayerEntity2.input.movementVector == this.z) {
            this.clientPlayerEntity2.input.movementVector = this.vec2f;
         }
      }

      this.clientPlayerEntity2 = null;
      this.playerInput = this.playerInput2 = null;
      this.vec2f = this.z = null;
   }

   public static Vec3d applyVelocity(ClientPlayerEntity player5, Vec3d vec2) {
      if (targetStrafe != null && targetStrafe.isEnabled()) {
         TargetStrafe targetStrafe5 = targetStrafe;
         if (targetStrafe5 != null && !targetStrafe5.x) {
            try {
               if (!targetStrafe5.isEngaged(player5)) {
                  targetStrafe5.markTick();
                  return vec2;
               } else {
                  targetStrafe5.x = true;
                  Vec3d vec3 = targetStrafe5.orbitTarget();
                  Vec3d vec4 = new Vec3d(vec3.x, vec2.y, vec3.z);
                  player5.setVelocity(vec4);
                  return vec4;
               }
            } catch (RuntimeException e3) {
               targetStrafe5.fail("movement", e3);
               return vec2;
            }
         } else {
            return vec2;
         }
      } else {
         return vec2;
      }
   }

   private void fail(String text5, RuntimeException e4) {
      ClientLog.error("TargetStrafe", "Failed during " + text5 + "; disabling and releasing orbit input", e4);
      this.disable();
   }

   public static void onCorrection(ClientPlayerEntity player6) {
      TargetStrafe targetStrafe6 = targetStrafe;
      if (targetStrafe6 != null && targetStrafe6.isRuntimeActive() && player6 == getMc().player) {
         targetStrafe6.reset();
         targetStrafe6.intValue2 = 20;
         targetStrafe6.setStatus("Recovering after position correction");
      }
   }

   private Vec3d orbitTarget() {
      ClientPlayerEntity player7 = mc.player;
      double d = orbitRadius(player7.getEyePos(), this.livingEntity.getBoundingBox(), this.radius.getValue(), Aura.getAura().effectiveReach());
      if (d <= 0.0) {
         return Vec3d.ZERO;
      } else {
         Vec3d vec5 = this.livingEntity.getBoundingBox().getCenter();
         Vec3d vec6 = orbitPoint(player7.getEntityPos(), vec5, d, this.speed.getValue(), this.intValue, player7.getYaw());
         if (this.isPathClear(vec6)) {
            this.setStatus("Orbiting");
            return vec6;
         } else {
            Vec3d vec7 = orbitPoint(player7.getEntityPos(), vec5, d, this.speed.getValue(), -this.intValue, player7.getYaw());
            if (this.isPathClear(vec7)) {
               this.intValue = -this.intValue;
               this.logStatus("Reversed orbit at blocked path or edge");
               this.setStatus("Orbiting");
               return vec7;
            } else {
               this.setStatus("Orbit blocked by terrain or edge");
               return Vec3d.ZERO;
            }
         }
      }
   }

   private boolean isPathClear(Vec3d vec8) {
      ClientPlayerEntity player8 = mc.player;
      Box box = player8.getBoundingBox().contract(0.001);
      if (!mc.world.isSpaceEmpty(player8, box.stretch(vec8.x, Math.max(0.0, player8.getVelocity().y), vec8.z))) {
         return false;
      } else {
         int i2 = Math.max(1, (int)Math.ceil(vec8.horizontalLength() / 0.25));
         double d2 = player8.isOnGround() ? 0.6 : 2.0;

         for (int i3 = 1; i3 <= i2; i3++) {
            double d3 = player8.getX() + vec8.x * i3 / i2;
            double d4 = player8.getZ() + vec8.z * i3 / i2;
            if (!mc.world.isChunkLoaded(BlockPos.ofFloored(d3, player8.getY(), d4))) {
               return false;
            }

            if (this.avoidEdges.getValue()
               && mc.world.isBlockSpaceEmpty(player8, new Box(d3 - 0.1, box.minY - d2, d4 - 0.1, d3 + 0.1, box.minY, d4 + 0.1))) {
               return false;
            }
         }

         return true;
      }
   }

   public static Vec3d orbitPoint(Vec3d vec9, Vec3d vec10, double d5, double d6, int i4, float f) {
      if (Double.isFinite(d5)
         && Double.isFinite(d6)
         && !(d5 <= 0.0)
         && !(d6 <= 0.0)
         && Double.isFinite(vec9.x)
         && Double.isFinite(vec9.z)
         && Double.isFinite(vec10.x)
         && Double.isFinite(vec10.z)
         && Float.isFinite(f)) {
         double d7 = vec9.x - vec10.x;
         double d8 = vec9.z - vec10.z;
         double d9 = d7 * d7 + d8 * d8 < 1.0E-8 ? Math.toRadians(f) : Math.atan2(d8, d7);
         d9 += (i4 >= 0 ? 1 : -1) * 2 * Math.asin(Math.min(1.0, d6 / (2.0 * d5)));
         Vec3d vec11 = new Vec3d(vec10.x + Math.cos(d9) * d5 - vec9.x, 0.0, vec10.z + Math.sin(d9) * d5 - vec9.z);
         double d10 = vec11.length();
         return d10 > d6 ? vec11.multiply(d6 / d10) : vec11;
      } else {
         return Vec3d.ZERO;
      }
   }

   public static double orbitRadius(Vec3d vec12, Box box2, double d11, double d12) {
      double d13 = Math.max(box2.minY - vec12.y, Math.max(0.0, vec12.y - box2.maxY));
      double d14 = Math.max(0.0, d12 - 0.25);
      double d15 = d14 * d14 - d13 * d13;
      return Double.isFinite(d15) && !(d15 <= 0.0)
         ? Math.max(0.0, Math.min(d11, Math.sqrt(d15) + Math.min(box2.getLengthX(), box2.getLengthZ()) / 2.0))
         : 0.0;
   }

   public static Vec2f inputDirection(Vec3d vec13, float f2) {
      if (vec13.horizontalLengthSquared() < 1.0E-8) {
         return Vec2f.ZERO;
      } else {
         Vec3d vec14 = vec13.normalize();
         double d16 = Math.toRadians(f2);
         double d17 = Math.cos(d16);
         double d18 = Math.sin(d16);
         return new Vec2f((float)(d17 * vec14.x + d18 * vec14.z), (float)(-d18 * vec14.x + d17 * vec14.z));
      }
   }
}
