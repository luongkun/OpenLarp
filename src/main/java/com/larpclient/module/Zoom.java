package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.KeybindNames;
import com.larpclient.LarpClient;
import com.larpclient.ZoomController;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.MinecraftClient;

public final class Zoom extends Module {
   private static Zoom zoom;
   public final KeybindSetting zoomKey = this.addSetting(new KeybindSetting("Zoom Key", "Key used while this module is enabled", 67));
   public final ModeSetting activation = this.addSetting(
      new ModeSetting("Activation", "Hold the zoom key or press it to toggle the zoom", "Hold", "Hold", "Toggle")
   );
   public final NumberSetting magnification = this.addSetting(
      new NumberSetting("Magnification", "Optical magnification before scroll adjustment", 4.0, 1.25, 16.0, 0.25)
   );
   public final BooleanSetting scrollZoom = this.addSetting(new BooleanSetting("Scroll Zoom", "Adjust magnification with the mouse wheel while zoomed", true));
   public final BooleanSetting rememberMagnification = this.addSetting(
      new BooleanSetting("Remember Magnification", "Keep the last wheel adjustment for the next zoom", false)
   );
   public final BooleanSetting reduceSensitivity = this.addSetting(
      new BooleanSetting("Reduce Sensitivity", "Scale mouse motion with optical magnification", true)
   );
   public final BooleanSetting smoothTransition = this.addSetting(
      new BooleanSetting("Smooth Transition", "Ease into and out of zoom without delaying input", true)
   );
   public final NumberSetting transitionTime = this.addSetting(
      new NumberSetting("Transition Time", "Seconds to reach approximately 99 percent of a new zoom", 0.15, 0.0, 0.5, 0.01)
   );
   private final ZoomController zoomController = new ZoomController();
   private Object lock;
   private Object lock2;
   private boolean flag;

   public Zoom() {
      super("Zoom", "Hold a key to zoom smoothly, with wheel adjustment and precise mouse control", Category.RENDER, -1);
      zoom = this;
      this.transitionTime.visibleWhen(this.smoothTransition::getValue);
      this.rememberMagnification.visibleWhen(this.scrollZoom::getValue);
      this.zoomKey.onChanged(arg -> this.release());
      this.activation.onChanged(arg -> this.release());
      this.magnification.onChanged(arg -> this.release());
   }

   public static Zoom getZoom() {
      return zoom;
   }

   public List<Setting<?>> smoothSettings() {
      return List.of(this.zoomKey, this.activation, this.scrollZoom, this.rememberMagnification);
   }

   public List<Setting<?>> controlSettings() {
      return List.of(this.magnification, this.reduceSensitivity, this.smoothTransition, this.transitionTime);
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.RENDER_ONLY);
   }

   @Override
   public void onEnable() {
      this.release();
      ClientLog.debug("Zoom", "Ready; activation={}, key={}", this.activation.getValue(), this.zoomKey.getValue());
   }

   @Override
   public void onDisable() {
      this.release();
   }

   @Override
   public void onTick() {
      this.tick();
   }

   private void release() {
      this.zoomController.setHeld(true);
      this.lock = this.lock2 = null;
      this.flag = false;
   }

   private boolean canZoom() {
      MinecraftClient client2 = getMc();
      return this.isRuntimeActive()
         && client2 != null
         && client2.player != null
         && client2.world != null
         && client2.player.isAlive()
         && !client2.player.isSleeping()
         && !client2.player.isUsingSpyglass()
         && client2.currentScreen == null
         && client2.getOverlay() == null
         && client2.isWindowFocused();
   }

   private void tick() {
      MinecraftClient client3 = getMc();
      if (!this.canZoom()) {
         this.release();
      } else {
         if (this.lock != client3.player || this.lock2 != client3.world) {
            this.zoomController.setHeld(true);
            this.lock = client3.player;
            this.lock2 = client3.world;
         }

         boolean flag2 = KeybindNames.isPressed(client3.getWindow().getHandle(), this.zoomKey.getValue());
         this.zoomController.tick(true, flag2, this.activation.is("Hold"), this.magnification.getValue(), this.rememberMagnification.getValue());
         if (this.flag != this.zoomController.isActive()) {
            this.flag = this.zoomController.isActive();
            ClientLog.debug("Zoom", "{}; magnification={}", this.flag ? "Engaged" : "Released", this.zoomController.getCurrent());
         }

         boolean flag3 = this.smoothTransition.getValue();
         LarpClient larpClient = LarpClient.getInstance();
         if (larpClient != null && larpClient.getProfileManager() != null) {
            flag3 &= larpClient.getProfileManager().getX().flag;
         }

         this.zoomController.animate(System.nanoTime(), this.transitionTime.getValue(), flag3);
      }
   }

   public static float adjustFov(float f, boolean flag4) {
      if (zoom != null && zoom.isEnabled()) {
         Zoom zoom2 = zoom;
         if (zoom2 != null && !flag4) {
            zoom2.tick();
            return ZoomController.zoomFov(f, zoom2.zoomController.getTarget());
         } else {
            return f;
         }
      } else {
         return f;
      }
   }

   public static double fovScale() {
      if (zoom != null && zoom.isEnabled()) {
         Zoom zoom3 = zoom;
         if (zoom3 == null) {
            return 1.0;
         } else {
            zoom3.tick();
            return zoom3.reduceSensitivity.getValue() ? zoom3.zoomController.getTarget() : 1.0;
         }
      } else {
         return 1.0;
      }
   }

   public static boolean onScroll(double d) {
      if (zoom != null && zoom.isEnabled()) {
         Zoom zoom4 = zoom;
         if (zoom4 == null) {
            return false;
         } else {
            zoom4.tick();
            return zoom4.scrollZoom.getValue() && zoom4.zoomController.isZoomed(d);
         }
      } else {
         return false;
      }
   }

   @Override
   public String getStatus() {
      if (!this.isRuntimeActive()) {
         return "Idle";
      } else {
         return this.zoomController.isActive() ? String.format(Locale.ROOT, "%.2fx", this.zoomController.getCurrent()) : "Waiting for zoom key";
      }
   }
}
