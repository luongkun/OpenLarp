package com.larpclient.module;

import com.larpclient.InputUtil;
import com.larpclient.InteractionCoordinator;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;

public class Criticals extends Module {
   private final ModeSetting mode = this.addSetting(
      new ModeSetting("Mode", "Actual jump assistance; waits for falling eligibility", "Jump", "Jump", "MiniJump")
   );
   private static Criticals criticals;

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
   }

   public Criticals() {
      super("Criticals", "Help time jumps for critical hits", Category.COMBAT, -1);
      criticals = this;
   }

   @Override
   public Set<NetworkImpact> getCurrentNetworkImpacts() {
      return Set.of(this.mode.is("Jump") ? NetworkImpact.VANILLA_INPUT : NetworkImpact.SERVER_STATE_MODIFYING);
   }

   public static boolean isActive() {
      if (criticals == null || !criticals.isEnabled()) {
         return false;
      } else if (criticals != null && criticals.isRuntimeActive() && InteractionCoordinator.canAct() && InputUtil.isPlayerControllable()) {
         ClientPlayerEntity player2 = getMc().player;
         return !player2.isTouchingWater()
            && !player2.isInLava()
            && !player2.isClimbing()
            && !player2.hasVehicle()
            && !player2.isSprinting()
            && !player2.getAbilities().flying
            && !player2.isGliding()
            && !player2.hasBlindnessEffect()
            && !player2.isUsingItem();
      } else {
         return false;
      }
   }

   public static boolean isCritReady() {
      if (criticals == null || !criticals.isEnabled()) {
         return false;
      } else if (isActive() && !isAirborne()) {
         ClientPlayerEntity player3 = getMc().player;
         return !player3.isOnGround() && player3.getVelocity().y > 0.0 && player3.getAttackCooldownProgress(0.0F) >= 1.0F ? true : shouldJump();
      } else {
         return false;
      }
   }

   public static boolean shouldJump() {
      if (criticals == null || !criticals.isEnabled()) {
         return false;
      } else if (!isActive()) {
         return false;
      } else {
         ClientPlayerEntity player4 = getMc().player;
         if (player4.isOnGround() && !(player4.getVelocity().y > 0.0) && !(player4.getAttackCooldownProgress(0.0F) < 1.0F)) {
            if (criticals.mode.is("Jump")) {
               player4.jump();
            } else {
               player4.setVelocity(player4.getVelocity().x, 0.1, player4.getVelocity().z);
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public static boolean isAirborne() {
      if (criticals == null || !criticals.isEnabled()) {
         return false;
      } else if (!isActive()) {
         return false;
      } else {
         ClientPlayerEntity player5 = getMc().player;
         return !player5.isOnGround() && player5.fallDistance > 0.0 && player5.getVelocity().y < 0.0 && player5.getAttackCooldownProgress(0.0F) >= 1.0F;
      }
   }

   @Override
   public void onDisable() {
      InteractionCoordinator.reset();
   }
}
