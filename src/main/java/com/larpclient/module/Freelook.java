package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import com.larpclient.KeybindNames;
import com.larpclient.SessionManager;
import com.larpclient.ViewController;
import java.util.Set;
import net.minecraft.client.MinecraftClient;

public class Freelook extends Module {
   private final NumberSetting distance = this.addSetting(new NumberSetting("Distance", "Camera distance", 4.0, 1.0, 10.0, 0.5));
   private final ModeSetting activation = this.addSetting(
      new ModeSetting("Activation", "Toggle the module key or keep it held to look around", "Toggle", "Toggle", "Hold")
   );
   private static Freelook freelook;
   private boolean flag;

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.CAMERA;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }

   public Freelook() {
      super("Freelook", "Look around without turning your player", Category.RENDER, -1);
      freelook = this;
      this.activation.onChanged(arg -> {
         if (this.isActivation() || this.flag) {
            this.setEnabled(false);
         }
      });
   }

   public boolean isActivation() {
      return this.activation.is("Hold");
   }

   private boolean isKeyHeld() {
      int i = this.getKeyBind();
      return KeybindNames.isBound(i) && KeybindNames.isPressed(getMc().getWindow().getHandle(), i);
   }

   public static boolean shouldEngage(boolean flag2, boolean flag3, boolean flag4, boolean flag5) {
      return flag2 && !flag3 && flag4 && flag5;
   }

   public boolean onKeyPress() {
      if (this.isEnabled()) {
         if (this.isActivation() && this.isKeyHeld()) {
            this.flag = true;
            this.enable();
            return this.isEnabled();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void enable() {
      if (!this.isActivation() || this.flag) {
         super.enable();
      }
   }

   @Override
   public void disable() {
      this.flag = false;
      super.disable();
   }

   @Override
   public void suspendForDisconnect() {
      if (this.isActivation()) {
         this.disable();
      } else {
         super.suspendForDisconnect();
      }
   }

   public static void checkHeld() {
      Freelook freelook2 = freelook;
      if (freelook2 != null && freelook2.isActivation() && freelook2.isEnabled()) {
         MinecraftClient client2 = getMc();
         int i2 = client2 != null && client2.player != null && client2.world != null && client2.player.isAlive() ? 1 : 0;
         int i3 = i2 != 0 && client2.currentScreen == null && client2.getOverlay() == null && client2.isWindowFocused() ? 0 : 1;
         if (!shouldEngage(i2 != 0, i3 != 0, SessionManager.isAuthorized(), i3 == 0 && freelook2.isKeyHeld())) {
            freelook2.setEnabled(false);
            ClientLog.debug("Freelook", "Hold ended by release, screen, focus or world change; camera returned");
         }
      }
   }

   @Override
   public void setKeyBind(int i4) {
      if (this.isActivation() && i4 != this.getKeyBind()) {
         this.setEnabled(false);
      }

      super.setKeyBind(i4);
   }

   @Override
   public void onEnable() {
      this.engage();
      ClientLog.debug("Freelook", "Camera passes through blocks at the selected orbit distance; activation={}", this.activation.getValue());
   }

   @Override
   public void onDisable() {
      this.flag = false;
      ViewController.tick(ViewController.Owner.FREELOOK);
   }

   @Override
   public void onTick() {
      checkHeld();
      if (this.isRuntimeActive()) {
         this.engage();
      }
   }

   private void engage() {
      if (!InputUtil.isModuleActive("Freecam")) {
         ViewController.acquire(ViewController.Owner.FREELOOK);
      }
   }

   public static boolean isActive() {
      return freelook != null && freelook.isEnabled() ? ViewController.getOwner() == ViewController.Owner.FREELOOK : false;
   }

   public static float getYaw() {
      return ViewController.getYawOffset();
   }

   public static float getPitch() {
      return ViewController.getY();
   }

   public static float distance() {
      return freelook == null ? 4.0F : freelook.distance.getValue().floatValue();
   }
}
