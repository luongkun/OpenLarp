package com.larpclient.module;

import com.larpclient.AutoTunnel;
import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

public final class AutoSprint extends Module {
   private static AutoSprint autoSprint;
   private String text = "Waiting for movement";

   public AutoSprint() {
      super("Auto Sprint", "Sprint automatically without holding the sprint key", Category.MOVEMENT, -1);
      autoSprint = this;
   }

   public static AutoSprint getAutoSprint() {
      return autoSprint;
   }

   public static PlayerInput sprint(PlayerInput playerInput) {
      return playerInput.sprint() ? playerInput : new PlayerInput(playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), playerInput.jump(), playerInput.sneak(), true);
   }

   public static PlayerInput applySprint(ClientPlayerEntity player2, PlayerInput playerInput2) {
      if (autoSprint != null && autoSprint.isEnabled()) {
         AutoSprint autoSprint2 = autoSprint;
         if (autoSprint2 != null && autoSprint2.isRuntimeActive() && player2 != null) {
            try {
               if (player2 != getMc().player || !InputUtil.canControl()) {
                  autoSprint2.text = "Movement unavailable";
                  return playerInput2;
               } else if (AutoTunnel.getVec2f() != null) {
                  autoSprint2.text = "Pause: AutoTunnel is steering";
                  return playerInput2;
               } else if (Aura.isRunning()) {
                  autoSprint2.text = "Pause: critical sprint release";
                  return playerInput2;
               } else {
                  autoSprint2.text = player2.isSprinting() ? "Sprinting" : "Waiting for movement";
                  return sprint(playerInput2);
               }
            } catch (RuntimeException e) {
               ClientLog.error("AutoSprint", "Input assistance failed; disabling and keeping native input", e);
               autoSprint2.disable();
               return playerInput2;
            }
         } else {
            return playerInput2;
         }
      } else {
         return playerInput2;
      }
   }

   @Override
   public void onEnable() {
      this.text = "Waiting for movement";
      ClientLog.debug("AutoSprint", "Enabled: holding sprint input, native sprint eligibility");
   }

   @Override
   public void onDisable() {
      this.text = "Waiting for movement";
      ClientLog.debug("AutoSprint", "Disabled: sprint follows the physical key again");
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }

   @Override
   public String getStatus() {
      return this.isRuntimeActive() ? this.text : "Inactive";
   }
}
