package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.CombatState;
import com.larpclient.CriticalHitState;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

public final class AttackController {
   private final Module module;
   private final HotbarSwapSession hotbarSwapSession;
   private int intValue;
   private boolean x;
   private long longValue;
   private long longValue2;
   private long longValue3;
   private long longValue4;
   private boolean flag = true;

   public AttackController(Module module2) {
      this.module = module2;
      this.hotbarSwapSession = new HotbarSwapSession(module2);
   }

   public void tickSwap(MinecraftClient client2) {
      this.hotbarSwapSession.tick(client2, true);
   }

   public void restoreSlot(MinecraftClient client3) {
      if (this.hotbarSwapSession.isActive()) {
         this.hotbarSwapSession.restore(client3, true);
      }
   }

   public void clearSprintReset(ClientPlayerEntity player2) {
      this.longValue2 = 0L;
      Aura.flag = false;
   }

   public boolean isSprintResetDone(ClientPlayerEntity player3) {
      if (!Aura.flag) {
         return false;
      } else if (player3 != null && !player3.isOnGround()) {
         if (System.currentTimeMillis() <= this.longValue2) {
            return true;
         } else {
            this.clearSprintReset(player3);
            return false;
         }
      } else {
         this.clearSprintReset(player3);
         return false;
      }
   }

   public boolean isSprintReady() {
      return this.isSprintResetDone(MinecraftClient.getInstance().player);
   }

   public boolean attack(ClientPlayerEntity player4, AttackController.Decision decision) {
      LivingEntity living = decision.target();
      if (player4 != null && living != null && living.isAlive()) {
         this.prepare(player4, decision.crit(), decision.sprint());
         if (decision.pauseWhileEating() && PlayerRaycast.isBlocking()) {
            this.clearSprintReset(player4);
            return false;
         } else {
            Box box2 = decision.box() != null ? decision.box().expand(living.getTargetingMargin()) : living.getBoundingBox().expand(living.getTargetingMargin());
            if (PlayerRaycast.distanceToBox(player4, box2) > decision.range()) {
               this.clearSprintReset(player4);
               return false;
            } else {
               boolean flag2 = this.canCrit(player4, decision.crit(), decision.predictCrits(), decision.blatant());
               if (decision.sprint() != AttackController.SprintReset.NONE && flag2 && !this.isSprintResetDone(player4)) {
                  int i = !player4.isSprinting() && !isAttackHeld() ? 0 : 1;
                  this.resetSprint(player4);
                  if (i != 0 && decision.sprint() == AttackController.SprintReset.LEGIT) {
                     return false;
                  }
               }

               if (this.isReady(player4, decision.legacy(), decision.tpsSync(), decision.randomize(), decision.blatant()) && decision.entityHit()) {
                  int i2 = decision.ignoreWalls() && !decision.raycastWalls() ? 1 : 0;
                  if (!PlayerRaycast.canHit(player4, box2, decision.yaw(), decision.pitch(), decision.range(), i2 != 0)) {
                     if (!flag2 && !this.isSprintResetDone(player4)) {
                        this.clearSprintReset(player4);
                     }

                     return false;
                  } else if (decision.autoJump() && decision.crit() != AttackController.CritMode.NONE && isGrounded(player4)) {
                     player4.jump();
                     return false;
                  } else if (!shouldWaitForCrit(player4, decision.crit())) {
                     if (!flag2 && !this.isSprintResetDone(player4)) {
                        this.clearSprintReset(player4);
                     }

                     return false;
                  } else if (!CriticalHitState.isGroundStateSynced(player4.isSprinting())) {
                     if (!this.x) {
                        ClientLog.debug("Aura", "Attack deferred: waiting for vanilla sprint report; localSprint=" + player4.isSprinting());
                     }

                     this.x = true;
                     return false;
                  } else {
                     this.x = false;
                     boolean flag3 = InteractionCoordinator.attackOwned(this.module, living, () -> {
                        if (decision.beforeAttack() != null) {
                           decision.beforeAttack().run();
                        }

                        this.shieldBreak(player4, living, decision.shieldBreaker());
                     });
                     if (!flag3) {
                        return false;
                     } else {
                        this.longValue3 = 0L;
                        if (decision.legacy()) {
                           this.scheduleNext(decision.minCps(), decision.maxCps(), decision.tpsSync(), decision.blatant());
                        }

                        Aura.flag = false;
                        this.longValue2 = 0L;
                        return true;
                     }
                  }
               } else {
                  if (!flag2 && !this.isSprintResetDone(player4)) {
                     this.clearSprintReset(player4);
                  }

                  return false;
               }
            }
         }
      } else {
         this.clearSprintReset(player4);
         return false;
      }
   }

   private void shieldBreak(ClientPlayerEntity player5, LivingEntity living2, boolean flag4) {
      MinecraftClient client4 = MinecraftClient.getInstance();
      if (flag4
         && !this.hotbarSwapSession.isActive()
         && living2 instanceof PlayerEntity player6
         && CombatState.isShielding(player6, player5)
         && !CombatState.isRecentTarget(player6)) {
         int i3 = CombatState.shieldBreakSlot(player5);
         if (i3 >= 0 && this.hotbarSwapSession.swapTo(player5, i3)) {
            CombatState.onHit(player6);
            ClientLog.debug("Aura", "Shield Breaker: hit " + player6.getId() + " with hotbar slot " + (i3 + 1));
         }
      }

      Aura.applyMovementFix(player5, "attack-before");
      client4.interactionManager.attackEntity(player5, living2);
      Aura.applyMovementFix(player5, "attack-after");
      player5.swingHand(Hand.MAIN_HAND);
      this.flag = false;
      this.intValue++;
   }

   public void reset() {
      this.flag = true;
      this.longValue3 = 0L;
   }

   public boolean isReady(ClientPlayerEntity player7, boolean flag5, boolean flag6, boolean flag7, boolean flag8) {
      if (player7 == null) {
         return false;
      } else if (flag5) {
         return System.nanoTime() >= this.longValue;
      } else {
         boolean flag9 = PlayerRaycast.isUnderCobweb();
         int i4 = !PlayerRaycast.canCrit(player7) && (!flag9 || player7.isOnGround()) ? 0 : 1;
         float f = !flag8 && i4 == 0 ? jitter(flag6, flag7, flag8) : 0.9F;
         if (player7.getAttackCooldownProgress(0.5F) < f) {
            this.longValue3 = 0L;
            return false;
         } else if (!flag8 && !this.flag && i4 == 0) {
            if (this.longValue3 == 0L) {
               this.longValue3 = System.nanoTime();
               this.longValue4 = (long)((5.0 + Math.random() * 15.0) * 1000000.0);
            }

            return System.nanoTime() - this.longValue3 >= this.longValue4;
         } else {
            this.longValue3 = 0L;
            return true;
         }
      }
   }

   public float chargeProgress(ClientPlayerEntity player8, boolean flag10, boolean flag11, boolean flag12, boolean flag13) {
      if (flag10) {
         return Math.max(0.0F, (float)(this.longValue - System.nanoTime()) / 5.0E7F);
      } else if (player8 == null) {
         return Float.POSITIVE_INFINITY;
      } else {
         double d = player8.getAttributeValue(EntityAttributes.ATTACK_SPEED);
         if (d <= 0.0) {
            return Float.POSITIVE_INFINITY;
         } else {
            float f2 = (float)(20.0 / d);
            return Math.max(0.0F, (jitter(flag11, flag12, flag13) - player8.getAttackCooldownProgress(0.5F)) * f2);
         }
      }
   }

   private void resetSprint(ClientPlayerEntity player9) {
      this.longValue2 = System.currentTimeMillis() + 1200L;
      Aura.flag = true;
      stopSprinting(player9);
   }

   private void prepare(ClientPlayerEntity player10, AttackController.CritMode critMode, AttackController.SprintReset sprintReset) {
      if (sprintReset == AttackController.SprintReset.NONE || critMode == AttackController.CritMode.NONE || player10.getMainHandStack().isOf(Items.MACE)) {
         this.clearSprintReset(player10);
      } else if (this.isSprintResetDone(player10)) {
         stopSprinting(player10);
      }
   }

   private static void stopSprinting(ClientPlayerEntity player11) {
      if (player11 != null) {
         player11.setSprinting(false);
      }
   }

   private static boolean isAttackHeld() {
      MinecraftClient client5 = MinecraftClient.getInstance();
      return client5.options != null && client5.options.sprintKey.isPressed();
   }

   private static float tickScale() {
      return MathHelper.clamp(20.0F / TickRateMonitor.tps(), 1.0F, 3.0F);
   }

   private static float jitter(boolean flag14, boolean flag15, boolean flag16) {
      if (flag16) {
         return 1.0F;
      } else {
         float f3 = 1.0F;
         if (flag15) {
            f3 = 0.97F + (float)(Math.random() * 0.03F);
         }

         return Math.min(f3, 1.0F);
      }
   }

   private void scheduleNext(float f4, float f5, boolean flag17, boolean flag18) {
      float f6 = Math.max(1.0F, Math.min(f4, f5));
      float f7 = Math.max(f6, Math.max(f4, f5));
      float f8 = flag18 ? f7 : f6 + (float)(Math.random() * (f7 - f6));
      long l = (long)(1.0E9F / f8);
      if (flag17) {
         l = Math.max(50000000L, (long)((float)l * tickScale()));
      }

      this.longValue = System.nanoTime() + l;
   }

   private static boolean shouldWaitForCrit(ClientPlayerEntity player12, AttackController.CritMode critMode2) {
      if (!player12.getMainHandStack().isOf(Items.MACE) && critMode2 != AttackController.CritMode.NONE && PlayerRaycast.isMovementRestricted(player12)) {
         boolean flag19 = PlayerRaycast.canCrit(player12);
         if (critMode2 == AttackController.CritMode.ALWAYS) {
            return flag19;
         } else if (flag19) {
            return true;
         } else if (!player12.isOnGround()) {
            return false;
         } else {
            MinecraftClient client6 = MinecraftClient.getInstance();
            return client6.options == null || !client6.options.jumpKey.isPressed();
         }
      } else {
         return true;
      }
   }

   private boolean canCrit(ClientPlayerEntity player13, AttackController.CritMode critMode3, boolean flag20, boolean flag21) {
      if (critMode3 == AttackController.CritMode.NONE || player13.getMainHandStack().isOf(Items.MACE)) {
         return false;
      } else if (isMovementRestricted(player13)) {
         return false;
      } else if (Aura.flag && !player13.isOnGround()) {
         return true;
      } else if (!player13.isOnGround() && player13.fallDistance > 0.0) {
         return true;
      } else if (!flag20) {
         return !player13.isOnGround() && player13.getVelocity().y < 0.0;
      } else {
         int i5 = airTicks(player13);
         return i5 >= 0 && i5 <= (flag21 ? 1 : 2);
      }
   }

   private static int airTicks(ClientPlayerEntity player14) {
      if (PlayerRaycast.canCrit(player14)) {
         return 0;
      } else {
         double d2 = player14.getVelocity().y;
         if (player14.isOnGround()) {
            MinecraftClient client7 = MinecraftClient.getInstance();
            if (client7.options == null || !client7.options.jumpKey.isPressed()) {
               return -1;
            }

            d2 = 0.42;
         }

         double d3 = player14.fallDistance;

         for (int i6 = 1; i6 <= 8; i6++) {
            d2 = (d2 - 0.08) * 0.98;
            if (d2 < 0.0) {
               d3 += -d2;
               if (d3 > 0.0) {
                  return i6;
               }
            }
         }

         return -1;
      }
   }

   private static boolean isMovementRestricted(ClientPlayerEntity player15) {
      return player15.isClimbing()
         || player15.isTouchingWater()
         || player15.isInLava()
         || player15.hasVehicle()
         || player15.getAbilities().flying
         || player15.isGliding()
         || player15.hasStatusEffect(StatusEffects.BLINDNESS)
         || player15.hasStatusEffect(StatusEffects.LEVITATION)
         || player15.hasStatusEffect(StatusEffects.SLOW_FALLING);
   }

   private static boolean isGrounded(ClientPlayerEntity player16) {
      return player16.isOnGround() && !player16.isClimbing() && !player16.isTouchingWater() && !player16.isInLava() && !player16.hasVehicle() && !player16.getAbilities().flying;
   }

   public int getHitCount() {
      return this.intValue;
   }

   public void tick() {
      this.intValue = 0;
      this.flag = true;
      this.longValue = 0L;
      this.x = false;
      this.longValue2 = 0L;
      Aura.flag = false;
   }

   public static enum CritMode {
      NONE,
      ADAPTIVE,
      ALWAYS;
   }

   public record Decision(
      LivingEntity target,
      Box box,
      float yaw,
      float pitch,
      double range,
      boolean ignoreWalls,
      AttackController.CritMode crit,
      AttackController.SprintReset sprint,
      boolean shieldBreaker,
      boolean pauseWhileEating,
      boolean raycastWalls,
      boolean entityHit,
      boolean autoJump,
      boolean predictCrits,
      Runnable beforeAttack,
      boolean legacy,
      boolean tpsSync,
      boolean randomize,
      boolean blatant,
      float minCps,
      float maxCps
   ) {
   }

   public static enum SprintReset {
      LEGIT,
      KEEP,
      NONE;
   }
}
