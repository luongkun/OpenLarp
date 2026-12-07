package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.CombatState;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class ShieldBreaker extends Module {
   private static ShieldBreaker shieldBreaker;
   private final BooleanSetting swapBack = this.addSetting(
      new BooleanSetting("Swap Back", "Return to your previous hotbar slot on the tick after the hit", true)
   );
   private final HotbarSwapSession hotbarSwapSession = new HotbarSwapSession(this);
   private String text = "Ready";
   private PlayerEntity playerEntity;
   private int z;

   public ShieldBreaker() {
      super("Shield Breaker", "Axe hit swap: your hits on a raised shield go out with your best axe, then your slot returns", Category.COMBAT, -1);
      shieldBreaker = this;
   }

   @Override
   public String getDisplayName() {
      return "Axe Shield Breaker";
   }

   public static void onAttack(ClientPlayerEntity player2, Entity entity2) {
      if (shieldBreaker != null && shieldBreaker.isEnabled()) {
         ShieldBreaker shieldBreaker2 = shieldBreaker;
         if (shieldBreaker2 != null
            && shieldBreaker2.isRuntimeActive()
            && !InteractionCoordinator.isAttackingNow()
            && entity2 instanceof PlayerEntity player3
            && player2 == getMc().player
            && !shieldBreaker2.hotbarSwapSession.isActive()
            && CombatState.isShielding(player3, player2)
            && !CombatState.isRecentTarget(player3)) {
            Mace mace = Mace.getMace();
            if (mace != null && mace.interceptAttack(player2, player3)) {
               shieldBreaker2.text = "Stun Slam by Auto Mace";
            } else {
               int i = CombatState.shieldBreakSlot(player2);
               if (i < 0) {
                  shieldBreaker2.text = "No axe in hotbar";
               } else if (!shieldBreaker2.hotbarSwapSession.swapTo(player2, i)) {
                  shieldBreaker2.text = "Hotbar busy";
               } else {
                  CombatState.onHit(player3);
                  shieldBreaker2.playerEntity = player3;
                  shieldBreaker2.z = player3.age;
                  shieldBreaker2.text = "Shield break hit";
                  ClientLog.debug(
                     "ShieldBreaker",
                     "Hit {} through a raised shield with hotbar slot {}, shield used {} ticks, ping {} ticks",
                     player3.getId(),
                     i + 1,
                     player3.getItemUseTime(),
                     CombatState.latencyOf(player2)
                  );
               }
            }
         }
      }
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
      this.text = "Ready";
      this.playerEntity = null;
      ClientLog.info("ShieldBreaker", "Enabled; swap back {}", this.swapBack.getValue());
   }

   @Override
   public void onDisable() {
      if (this.hotbarSwapSession.isActive()) {
         this.hotbarSwapSession.restore(getMc(), this.swapBack.getValue());
      }

      this.playerEntity = null;
   }

   @Override
   public void onTick() {
      this.retry();
      if (this.hotbarSwapSession.isActive()) {
         this.hotbarSwapSession.tick(mc, this.swapBack.getValue());
         if (!this.hotbarSwapSession.isActive()) {
            this.text = "Ready";
         }
      }
   }

   private void retry() {
      PlayerEntity player4 = this.playerEntity;
      if (player4 != null) {
         int i2 = player4.age - this.z;
         if (player4.isRemoved() || player4.getEntityWorld() != mc.world) {
            this.playerEntity = null;
         } else if (!player4.isUsingItem()) {
            this.playerEntity = null;
            ClientLog.debug("ShieldBreaker", "Shield of {} went down {} ticks after the axe hit", player4.getId(), i2);
         } else if (!CombatState.isRecentTarget(player4)) {
            this.playerEntity = null;
            this.text = "Retrying";
            ClientLog.info("ShieldBreaker", "Shield of {} still up {} ticks after the axe hit; the next hit retries", player4.getId(), i2);
         }
      }
   }
}
