package com.larpclient.module;

import com.larpclient.InputUtil;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
   private static Speed speed;
   private final NumberSetting speed2 = this.addSetting(new NumberSetting("Speed", "Speed multiplier", 1.5, 1.0, 10.0, 0.1));
   private final ModeSetting y = this.addSetting(new ModeSetting("Mode", "Speed method", "Vanilla", "Vanilla", "BHop", "Strafe", "LowHop", "Entity Collision"));
   private final BooleanSetting autoJump = this.addSetting(new BooleanSetting("Auto Jump", "Jump automatically", true));
   private final BooleanSetting onlyOnGround = this.addSetting(new BooleanSetting("Only On Ground", "Only boost when grounded", false));
   private final BooleanSetting damageBoost = this.addSetting(new BooleanSetting("Damage Boost", "Speed after taking damage", false));
   private final NumberSetting strafe = this.addSetting(new NumberSetting("Strafe", "Air strafe strength", 0.8, 0.1, 2.0, 0.1));
   private final BooleanSetting smoothAccel = this.addSetting(new BooleanSetting("Smooth Accel", "Gradual speed increase", true));
   private final NumberSetting collisionBoost = this.addSetting(
      new NumberSetting("Collision Boost", "Entity Collision only: horizontal boost per nearby entity", 0.02, 0.01, 0.06, 0.01)
   );
   private final NumberSetting collisionLimit = this.addSetting(
      new NumberSetting("Collision Limit", "Entity Collision only: maximum entities contributing to the boost", 1.0, 1.0, 3.0, 1.0)
   );
   private double doubleValue;
   private String text = "";
   private boolean flag;
   private int intValue;
   private boolean flag2;
   private String text2 = "";
   private int intValue2;
   private int x;

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   public Speed() {
      super("Speed", "Move faster", Category.MOVEMENT, -1);
      speed = this;
      this.collisionBoost.visibleWhen(() -> this.y.is("Entity Collision"));
      this.collisionLimit.visibleWhen(() -> this.y.is("Entity Collision"));
      this.speed2.visibleWhen(() -> !this.y.is("Entity Collision"));
      this.autoJump.visibleWhen(() -> this.y.is("BHop") || this.y.is("Strafe") || this.y.is("LowHop"));
      this.onlyOnGround.visibleWhen(() -> !this.y.is("Entity Collision"));
      this.damageBoost.visibleWhen(() -> !this.y.is("Entity Collision"));
      this.strafe.visibleWhen(() -> this.y.is("Strafe"));
      this.smoothAccel.visibleWhen(() -> !this.y.is("Entity Collision"));
   }

   @Override
   public void onEnable() {
      this.onDisable();
      this.text2 = this.y.getValue();
   }

   @Override
   public void onDisable() {
      this.reset();
      this.text2 = "";
      this.intValue2 = 0;
      this.x = 0;
   }

   private void reset() {
      this.doubleValue = 0.0;
      this.text = "";
      this.intValue = 0;
      this.flag2 = false;
      this.flag = false;
   }

   public static void onCorrection(ClientPlayerEntity player2) {
      if (speed != null && speed.isRuntimeActive() && player2 == getMc().player) {
         speed.intValue2 = 20;
         speed.x = 0;
      }
   }

   @Override
   public void onTick() {
      this.x = 0;
      int i = this.intValue2 > 0 ? 1 : 0;
      if (i != 0) {
         this.intValue2--;
      }

      if (this.isInGame()) {
         if (!this.text2.equals(this.y.getValue())) {
            this.reset();
            this.text2 = this.y.getValue();
         }

         if (InputUtil.canControl()
            && !TargetStrafe.isActive()
            && mc.currentScreen == null
            && !mc.player.isTouchingWater()
            && !mc.player.isInLava()
            && !mc.player.isClimbing()) {
            Vec3d vec = InputUtil.movementVector();
            boolean flag3 = mc.player.isOnGround();
            if (this.y.is("Entity Collision")) {
               if (i == 0) {
                  this.boost(vec);
               }
            } else if (vec.lengthSquared() != 0.0 && (!this.onlyOnGround.getValue() || flag3)) {
               if (!this.text.equals(this.y.getValue())) {
                  this.doubleValue = 0.0;
                  this.text = this.y.getValue();
               }

               int i2 = mc.player.hurtTime > 0 ? 1 : 0;
               if (this.damageBoost.getValue() && i2 != 0 && !this.flag2) {
                  this.intValue = 10;
               }

               int i3;
               label123: {
                  this.flag2 = i2 != 0;
                  if (this.damageBoost.getValue()) {
                     i3 = this.intValue--;
                     if (i3 > 0) {
                        i3 = 1;
                        break label123;
                     }
                  }

                  i3 = 0;
               }

               this.flag = i3 != 0;
               if (this.intValue < 0) {
                  this.intValue = 0;
               }

               if (!this.y.is("Vanilla") || flag3) {
                  String text3 = this.y.getValue();

                  double d = switch (text3) {
                     case "BHop" -> 0.26;
                     case "Strafe" -> 0.28;
                     case "LowHop" -> 0.22;
                     default -> 0.13;
                  };
                  double d3 = d * this.speed2.getValue() * (this.flag ? 1.15 : 1.0);
                  this.doubleValue = this.smoothAccel.getValue() ? this.doubleValue + (d3 - this.doubleValue) * 0.3 : d3;
                  Vec3d vec2 = mc.player.getVelocity();
                  Vec3d vec3 = vec.multiply(this.doubleValue);
                  Vec3d vec4 = new Vec3d(vec2.x, 0.0, vec2.z);
                  double d2 = (this.y.is("Strafe") && !flag3 ? 0.04 * this.strafe.getValue() : 0.08) * boostedSpeed(this.speed2.getValue());
                  vec4 = InputUtil.limitDistance(vec4, vec3, d2);
                  mc.player.setVelocity(vec4.x, vec2.y, vec4.z);
                  if (flag3 && this.autoJump.getValue() && !this.y.is("Vanilla") && vec2.y <= 0.0) {
                     if (this.y.is("LowHop")) {
                        mc.player.setVelocity(vec4.x, 0.32, vec4.z);
                     } else {
                        mc.player.jump();
                     }
                  }
               }
            } else {
               this.doubleValue = 0.0;
            }
         } else {
            this.reset();
         }
      }
   }

   public static double boostedSpeed(double d4) {
      return Math.max(1.0, d4 - 4.0);
   }

   private void boost(Vec3d vec5) {
      ClientPlayerEntity player3 = mc.player;
      if (vec5.lengthSquared() != 0.0
         && !player3.hasVehicle()
         && !player3.isSpectator()
         && !player3.getAbilities().flying
         && !player3.isGliding()
         && !player3.isInSneakingPose()
         && player3.hurtTime <= 0) {
         Box box = player3.getBoundingBox().expand(0.19);

         for (Entity entity2 : mc.world
            .getOtherEntities(
               player3,
               box,
               arg -> arg instanceof LivingEntity
                  && !(arg instanceof ArmorStandEntity)
                  && arg.isAlive()
                  && !arg.isSpectator()
                  && !arg.hasVehicle()
                  && arg.isPushable()
            )) {
            if (EntityPredicates.canBePushedBy(entity2).test(player3) && ++this.x >= this.collisionLimit.getValue().intValue()) {
               break;
            }
         }

         if (this.x != 0) {
            double d5 = Math.min(0.08, this.collisionBoost.getValue() * this.x);
            Vec3d vec6 = player3.getVelocity();
            player3.setVelocity(vec6.x + vec5.x * d5, vec6.y, vec6.z + vec5.z * d5);
         }
      }
   }

   @Override
   public String getStatus() {
      if (!this.y.is("Entity Collision")) {
         return "";
      } else if (!this.isRuntimeActive()) {
         return "Inactive";
      } else if (this.intValue2 > 0) {
         return "Collision boost recovering";
      } else {
         return this.x == 0 ? "Waiting for collision" : "Collision boost active";
      }
   }
}
