package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import com.larpclient.ViewController;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;

public final class NoJumpDelay extends Module {
   private static NoJumpDelay noJumpDelay;
   private final NumberSetting jumpCooldown = this.addSetting(
      new NumberSetting("Jump Cooldown", "Ticks before a held jump can rearm after a grounded jump", 0.0, 0.0, 10.0, 1.0)
   );

   public NoJumpDelay() {
      super("No Jump Delay", "Remove the delay between grounded jumps", Category.MOVEMENT, -1);
      noJumpDelay = this;
   }

   public static int clampDelay(int i) {
      return Math.clamp((long)i, 0, 10);
   }

   public static int jumpDelay(LivingEntity living, int i2) {
      if (noJumpDelay != null && noJumpDelay.isEnabled()) {
         NoJumpDelay noJumpDelay2 = noJumpDelay;
         if (noJumpDelay2 != null && noJumpDelay2.isRuntimeActive()) {
            MinecraftClient client2 = getMc();
            if (living == client2.player
               && client2.player != null
               && InputUtil.canControl()
               && ViewController.getOwner() == ViewController.Owner.NONE
               && client2.currentScreen == null
               && client2.isWindowFocused()
               && !living.hasVehicle()
               && !living.isTouchingWater()
               && !living.isInLava()
               && !client2.player.getAbilities().flying
               && !client2.player.isGliding()) {
               AirStuck airStuck = AirStuck.getAirStuck();
               ElytraMotion elytraMotion = ElytraMotion.getElytraMotion();
               Fly fly = Fly.getFly();
               return (airStuck == null || !airStuck.isFrozen()) && (elytraMotion == null || !elytraMotion.isActive()) && (fly == null || !fly.isFlying())
                  ? clampDelay(noJumpDelay2.jumpCooldown.getValue().intValue())
                  : i2;
            } else {
               return i2;
            }
         } else {
            return i2;
         }
      } else {
         return i2;
      }
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onEnable() {
      ClientLog.debug("NoJumpDelay", "Native grounded jump cooldown: {} ticks", this.jumpCooldown.getValue().intValue());
   }

   @Override
   public String getStatus() {
      int i3 = this.jumpCooldown.getValue().intValue();
      return i3 == 0 ? "Ready immediately" : i3 + (i3 == 1 ? " tick cooldown" : " ticks cooldown");
   }
}
