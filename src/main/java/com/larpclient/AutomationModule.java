package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.Category;
import com.larpclient.module.Module;
import com.larpclient.module.NetworkImpact;
import com.larpclient.module.NumberSetting;
import java.util.Set;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

abstract class AutomationModule extends Module {
   private String state = "Waiting";

   AutomationModule(String text, String text2) {
      super(text, text2, Category.PLAYER, -1);
   }

   final BooleanSetting bool(String text3, String text4, boolean flag) {
      return this.addSetting(new BooleanSetting(text3, text4, flag));
   }

   final NumberSetting number(String text5, String text6, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text5, text6, d, d2, d3, d4));
   }

   final boolean canAct() {
      if (!this.isEnabled()) {
         return false;
      } else {
         getMc();
         return this.isRuntimeActive()
            && InteractionCoordinator.mayAct(this)
            && mc.getOverlay() == null
            && mc.player.networkHandler.isLoaded()
            && (this.allowsScreenInteractions() || mc.isWindowFocused())
            && !mc.player.isUsingItem()
            && (!mc.isWindowFocused() || mc.currentScreen != null || !mc.options.attackKey.isPressed());
      }
   }

   void aimAt(Vec3d vec, float f) {
      if (this.isEnabled()) {
         float[] fs = RotationArbiter.anglesBetween(mc.player.getEyePos(), vec);
         double d5 = Math.max(Math.abs(MathHelper.wrapDegrees(fs[0] - mc.player.getYaw())), Math.abs(fs[1] - mc.player.getPitch()));
         RotationArbiter.request(this, RotationArbiter.Owner.PLACEMENT, fs[0], fs[1], d5 <= f ? 1.0 : f / d5);
      }
   }

   final void setState(String text7) {
      if (!text7.equals(this.state)) {
         this.state = text7;
         ClientLog.debug(this.getName(), "State: {}", text7);
      }
   }

   @Override
   public String getStatus() {
      return this.state;
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.INTENT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onEnable() {
      getMc();
      this.setState("Waiting");
      ClientLog.info(
         this.getName(),
         this.allowsScreenInteractions()
            ? "World automation enabled; mining continues in screens and while unfocused; manual movement, mining, item use and freecam yield control"
            : "World automation enabled; manual mining, item use, screens and focus loss pause actions"
      );
   }

   @Override
   public void onDisable() {
      InteractionCoordinator.cancel(this);
      MiningProgress.stop(this);
      this.setState("Waiting");
   }
}
