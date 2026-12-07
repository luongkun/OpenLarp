package com.larpclient.module;

import com.larpclient.AutoTunnel;
import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class GrimSpeed extends Module {
   private static GrimSpeed grimSpeed;
   private final NumberSetting collisionBoost = this.addSetting(
      new NumberSetting("Collision Boost", "Horizontal impulse per colliding entity, up to 0.08 total", 0.02, 0.01, 0.06, 0.01) {
         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, "%.2f", this.getValue());
         }
      }
   );
   private final NumberSetting collisionLimit = this.addSetting(new NumberSetting("Collision Limit", "Maximum contributing entities", 1.0, 1.0, 3.0, 1.0));
   private final BooleanSetting sprintJump = this.addSetting(
      new BooleanSetting("Sprint Jump", "Sprint and jump normally while moving forward, including in open space", true)
   );
   private int intValue;
   private String text = "Waiting for collision";
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;
   private int z = -1;
   private Box box;
   private boolean x;

   public GrimSpeed() {
      super("Grim Speed", "Native sprint jumps with an experimental entity collision boost", Category.MOVEMENT, -1);
      grimSpeed = this;
   }

   public static double collisionBoost(double d2, int i) {
      return !Double.isFinite(d2) ? 0.0 : Math.min(0.08, Math.max(0.0, d2) * Math.max(0, i));
   }

   public static Box searchBox(Box box2, Box box3) {
      return box2.union(box3).expand(0.19);
   }

   public static Vec3d movementDirection(float f, float f2, float f3) {
      if (Float.isFinite(f) && Float.isFinite(f2) && Float.isFinite(f3)) {
         double d3 = Math.toRadians(f3);
         return new Vec3d(Math.cos(d3) * f - Math.sin(d3) * f2, 0.0, Math.cos(d3) * f2 + Math.sin(d3) * f).normalize();
      } else {
         return Vec3d.ZERO;
      }
   }

   public static boolean isPushable(Entity entity2) {
      return (entity2 instanceof LivingEntity || entity2 instanceof AbstractBoatEntity || entity2 instanceof AbstractMinecartEntity)
         && !(entity2 instanceof ArmorStandEntity)
         && !(entity2 instanceof BatEntity)
         && !(entity2 instanceof ParrotEntity)
         && !entity2.noClip
         && entity2.isAlive()
         && !entity2.isSpectator()
         && !entity2.hasVehicle()
         && entity2.isPushable();
   }

   public static void onCorrection(ClientPlayerEntity player2) {
      if (grimSpeed != null && grimSpeed.isRuntimeActive() && player2 == getMc().player) {
         if (grimSpeed.intValue == 0) {
            ClientLog.debug("GrimSpeed", "Position correction: suspending sprint assistance and collision boost for 20 ticks");
         }

         grimSpeed.intValue = 20;
         grimSpeed.reset();
         grimSpeed.text = "Recovering after correction";
      }
   }

   @Override
   public void onEnable() {
      this.onDisable();
      ClientLog.debug(
         "GrimSpeed",
         "Enabled: sprint jump={}, collision boost={}, limit={}, total collision cap=0.08",
         this.sprintJump.getValue(),
         this.collisionBoost.getValue(),
         this.collisionLimit.getValue().intValue()
      );
   }

   @Override
   public void onDisable() {
      this.intValue = 0;
      this.x = false;
      this.reset();
      this.text = "Waiting for collision";
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      return this.isRuntimeActive() ? this.text : "Inactive";
   }

   @Override
   public void onTick() {
      this.x = false;
      this.reset();
      if (this.intValue > 0) {
         if (--this.intValue == 0) {
            ClientLog.debug("GrimSpeed", "Correction recovery complete; checking contact next tick");
         }

         this.text = "Recovering after correction";
      } else if (this.canBoost()) {
         this.text = "Waiting for collision";
         this.clientPlayerEntity = mc.player;
         this.clientWorld = mc.world;
         this.z = this.clientPlayerEntity.age;
         this.box = this.clientPlayerEntity.getBoundingBox();
      }
   }

   private void reset() {
      this.clientPlayerEntity = null;
      this.clientWorld = null;
      this.z = -1;
      this.box = null;
   }

   private boolean canBoost() {
      if (!this.isInGame() || !InputUtil.canControl()) {
         this.text = "Movement unavailable";
         return false;
      } else if (TargetStrafe.isActive()) {
         this.text = "Pause: Target Strafe is orbiting";
         return false;
      } else if (InputUtil.isModuleActive("Speed")) {
         this.text = "Pause: Speed is enabled";
         return false;
      } else {
         Fly fly = Fly.getFly();
         if (fly != null && fly.isFlying()) {
            this.text = "Pause: Fly is enabled";
            return false;
         } else {
            AirStuck airStuck = AirStuck.getAirStuck();
            if (airStuck != null && airStuck.isFrozen()) {
               this.text = "Pause: AirStuck is enabled";
               return false;
            } else {
               ElytraMotion elytraMotion = ElytraMotion.getElytraMotion();
               if (elytraMotion != null && elytraMotion.isActive()) {
                  this.text = "Pause: ElytraMotion is holding";
                  return false;
               } else {
                  ClientPlayerEntity player3 = mc.player;
                  if (mc.currentScreen != null
                     || player3.isTouchingWater()
                     || player3.isInLava()
                     || player3.isClimbing()
                     || player3.hasVehicle()
                     || player3.isSpectator()
                     || player3.getAbilities().flying
                     || player3.isGliding()
                     || player3.isInSneakingPose()
                     || player3.isSneaking()
                     || player3.isSleeping()
                     || player3.hasBlindnessEffect()
                     || player3.noClip
                     || player3.hurtTime > 0) {
                     this.text = "Waiting for normal movement";
                     return false;
                  } else if (player3.isUsingItem()) {
                     this.text = "Pause: using item";
                     return false;
                  } else {
                     return true;
                  }
               }
            }
         }
      }
   }

   public static PlayerInput applyInput(ClientPlayerEntity player4, PlayerInput playerInput) {
      if (grimSpeed != null && grimSpeed.isEnabled()) {
         GrimSpeed grimSpeed2 = grimSpeed;
         if (player4 != null
            && grimSpeed2 != null
            && grimSpeed2.isRuntimeActive()
            && grimSpeed2.sprintJump.getValue()
            && grimSpeed2.clientPlayerEntity == player4
            && player4 == getMc().player
            && grimSpeed2.clientWorld == mc.world
            && grimSpeed2.z == player4.age) {
            try {
               if (!grimSpeed2.canBoost()
                  || !playerInput.forward()
                  || playerInput.backward()
                  || playerInput.sneak()
                  || player4.getHungerManager().getFoodLevel() <= 6
                  || AutoTunnel.getVec2f() != null) {
                  return playerInput;
               } else if (Aura.isRunning()) {
                  return playerInput;
               } else {
                  int i2 = player4.isSprinting()
                        && player4.isOnGround()
                        && !player4.horizontalCollision
                        && !player4.getAbilities().allowFlying
                        && player4.getVelocity().y <= 0.0
                        && mc.world.isSpaceEmpty(player4, player4.getBoundingBox().stretch(0.0, 1.3, 0.0))
                     ? 1
                     : 0;
                  grimSpeed2.x = true;
                  return new PlayerInput(playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), playerInput.jump() || i2 != 0, playerInput.sneak(), true);
               }
            } catch (RuntimeException e) {
               ClientLog.error("GrimSpeed", "Input assistance failed; disabling and keeping native input", e);
               grimSpeed2.disable();
               return playerInput;
            }
         } else {
            return playerInput;
         }
      } else {
         return playerInput;
      }
   }

   public static void tickSafely(ClientPlayerEntity player5) {
      if (grimSpeed != null && grimSpeed.isEnabled()) {
         GrimSpeed grimSpeed3 = grimSpeed;
         if (player5 != null && grimSpeed3 != null && grimSpeed3.isRuntimeActive() && grimSpeed3.clientPlayerEntity == player5) {
            try {
               grimSpeed3.tick(player5);
            } catch (RuntimeException e2) {
               ClientLog.error("GrimSpeed", "Collision phase failed; disabling and clearing pending boost", e2);
               grimSpeed3.disable();
            }
         }
      }
   }

   private void tick(ClientPlayerEntity player6) {
      Box box4 = this.box;
      int i3 = player6 == mc.player && this.clientWorld == mc.world && this.z == player6.age ? 1 : 0;
      this.reset();
      if (i3 == 0 || box4 == null) {
         this.text = "Movement unavailable";
      } else if (this.canBoost()) {
         Vec3d vec = movementDirection(player6.sidewaysSpeed, player6.forwardSpeed, player6.getYaw());
         if (vec.lengthSquared() == 0.0) {
            this.text = "Waiting for movement input";
         } else {
            int i4 = 0;

            for (Entity entity3 : mc.world.getOtherEntities(player6, searchBox(box4, player6.getBoundingBox()), GrimSpeed::isPushable)) {
               if (EntityPredicates.canBePushedBy(entity3).test(player6)) {
                  if (++i4 >= this.collisionLimit.getValue().intValue()) {
                     break;
                  }
               }
            }

            if (i4 == 0) {
               this.text = this.x ? "Sprint assist" : "Waiting for collision";
            } else {
               Vec3d vec2 = player6.getVelocity();
               double d4 = collisionBoost(this.collisionBoost.getValue(), i4);
               player6.setVelocity(vec2.x + vec.x * d4, vec2.y, vec2.z + vec.z * d4);
               this.text = String.format(Locale.ROOT, "Boosting: %d %s (+%.2f)", i4, i4 == 1 ? "entity" : "entities", d4);
            }
         }
      }
   }
}
