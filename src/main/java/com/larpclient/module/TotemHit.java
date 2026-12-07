package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;

public final class TotemHit extends Module {
   private static TotemHit totemHit;
   private final NumberSetting switchDelay = this.addSetting(
      new NumberSetting("Switch Delay", "Milliseconds before returning to your totem after the sword hit", 30.0, 10.0, 100.0, 1.0)
   );
   private final HotbarSwapSession hotbarSwapSession = new HotbarSwapSession(this);
   private long longValue;
   private String text = "Ready";

   public TotemHit() {
      super("Totem Hit", "Hit with your sword while holding a totem, then switch back", Category.COMBAT, -1);
      totemHit = this;
   }

   public static int swordSlot(ClientPlayerEntity player2) {
      for (int i = 0; i < 9; i++) {
         if (player2.getInventory().getStack(i).isIn(ItemTags.SWORDS)) {
            return i;
         }
      }

      return -1;
   }

   public static boolean isElapsed(long l, long l2, double d) {
      return l2 - l >= (long)(d * 1000000.0);
   }

   public static void onAttack(ClientPlayerEntity player3, Entity entity2) {
      if (totemHit != null && totemHit.isEnabled()) {
         TotemHit totemHit2 = totemHit;
         if (totemHit2 != null && totemHit2.isRuntimeActive() && entity2 != null && !InteractionCoordinator.isAttackingNow()) {
            MinecraftClient client2 = getMc();
            if (player3 == client2.player && !totemHit2.hotbarSwapSession.isActive() && player3.getMainHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
               int i2 = swordSlot(player3);
               if (i2 < 0) {
                  totemHit2.text = "No sword in hotbar";
               } else if (!totemHit2.hotbarSwapSession.swapTo(player3, i2)) {
                  totemHit2.text = "Hotbar busy";
               } else {
                  totemHit2.longValue = System.nanoTime();
                  totemHit2.text = "Sword hit";
                  ClientLog.debug("TotemHit", "Hit {} with hotbar sword {}", entity2.getId(), i2 + 1);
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
      ClientLog.info("TotemHit", "Enabled; switch delay {} ms", this.switchDelay.getValue().intValue());
   }

   @Override
   public void onDisable() {
      if (this.hotbarSwapSession.isActive()) {
         this.hotbarSwapSession.restore(getMc(), true);
      }
   }

   @Override
   public void onTick() {
      if (this.hotbarSwapSession.isActive() && isElapsed(this.longValue, System.nanoTime(), this.switchDelay.getValue())) {
         this.hotbarSwapSession.restore(mc, true);
         this.text = "Ready";
      }
   }
}
