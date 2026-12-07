package com.larpclient.module;

import com.larpclient.AnimatedValue;
import com.larpclient.ClientLog;
import com.larpclient.ViewController;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.option.Perspective;
import net.minecraft.screen.slot.Slot;

public final class GUIAnimation extends Module {
   private static GUIAnimation gUIAnimation;
   private final BooleanSetting playerList = this.bool("Player List", "Slide the player list in and out", true);
   private final BooleanSetting inventory = this.bool("Inventory", "Animate container entrances with aligned input", true);
   private final BooleanSetting cameraZoom = this.bool("Camera Zoom", "Smooth changes in camera field of view", false);
   private final BooleanSetting chunkUpdate = this.addSetting(
      new BooleanSetting("Chunk Update", "Keep vanilla chunk appearance; turn off to animate newly visible chunks", true) {
         @Override
         public String getDisplayName() {
            return "Native Chunks";
         }
      }
   );
   private final BooleanSetting perspectiveChange = this.bool("Perspective Change", "Ease camera distance when switching perspective", false);
   private final BooleanSetting chatMessages = this.bool("Chat Messages", "Ease received chat, typed chat and client search text into view", true);
   private final BooleanSetting items = this.bool("Items", "Animate hovered inventory items", true);
   private final ModeSetting chunkAnimation = this.addSetting(
      new ModeSetting("Chunk Animation", "Curve for chunk appearance", "Quart", "Quart", "Circ", "Sine", "Cubic")
   );
   private final NumberSetting speed = this.addSetting(
      new NumberSetting("Speed", "Inventory and chunk entrance duration in tenths of a second", 6.0, 2.0, 10.0, 1.0) {
         @Override
         public String getDisplayName() {
            return "Duration";
         }

         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, "%.1f s", this.getValue() / 10.0);
         }

         @Override
         public String getEditValueAsString() {
            return BigDecimal.valueOf(this.getValue() / 10.0).stripTrailingZeros().toPlainString();
         }

         @Override
         public void setFromEditString(String text2) {
            super.setFromEditString(Double.toString(Double.parseDouble(text2.strip().replace("s", "")) * 10.0));
         }
      }
   );
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue2 = new AnimatedValue(0.0);
   private final Map<Slot, GUIAnimation.ScaleTime> scaleTimeBySlot = new WeakHashMap<>();
   private Object lock;
   private float floatValue = Float.NaN;
   private long longValue;

   public GUIAnimation() {
      super("GUI Animation", "Animate menus, chat, camera changes and chunks", Category.RENDER, -1);
      gUIAnimation = this;
      this.chunkAnimation.visibleWhen(() -> !this.chunkUpdate.getValue());
      this.speed.visibleWhen(() -> !this.chunkUpdate.getValue() || this.inventory.getValue());
   }

   private BooleanSetting bool(String text3, String text4, boolean flag) {
      return this.addSetting(new BooleanSetting(text3, text4, flag));
   }

   public static GUIAnimation getGUIAnimation() {
      return gUIAnimation;
   }

   public List<Setting<?>> screenSettings() {
      return List.of(this.playerList, this.inventory, this.chatMessages, this.items);
   }

   public List<Setting<?>> getCameraZoom() {
      return List.of(this.cameraZoom, this.perspectiveChange);
   }

   public List<Setting<?>> chunkSettings() {
      return List.of(this.chunkUpdate, this.chunkAnimation, this.speed);
   }

   public boolean animatesInventory() {
      return this.isEnabled() ? this.isRuntimeActive() && this.inventory.getValue() : false;
   }

   public boolean animatesItems() {
      return this.isEnabled() ? this.isRuntimeActive() && this.items.getValue() : false;
   }

   public boolean animatesChat() {
      return this.isEnabled() ? this.isRuntimeActive() && this.chatMessages.getValue() : false;
   }

   public boolean hidesChunkUpdates() {
      return this.isEnabled() ? this.isRuntimeActive() && !this.chunkUpdate.getValue() : false;
   }

   public boolean isSmoothCameraActive() {
      if (!this.isEnabled()) {
         return false;
      } else {
         SmoothCamera smoothCamera = SmoothCamera.getSmoothCamera();
         return this.isRuntimeActive()
            && this.perspectiveChange.getValue()
            && ViewController.getOwner() == ViewController.Owner.NONE
            && (smoothCamera == null || !smoothCamera.isRuntimeActive());
      }
   }

   public float playerListProgress() {
      if (this.isRuntimeActive() && this.playerList.getValue()) {
         boolean flag2 = getMc().options.playerListKey.isPressed();
         return (float)Math.clamp(this.animatedValue.value(flag2 ? 1.0 : 0.0, flag2 ? 240 : 190), 0.0, 1.0);
      } else {
         return getMc().options.playerListKey.isPressed() ? 1.0F : 0.0F;
      }
   }

   public boolean animatesPlayerList() {
      return this.isEnabled() ? this.isRuntimeActive() && this.playerList.getValue() : false;
   }

   public long durationMs() {
      return Math.round(this.speed.getValue() * 100.0);
   }

   public float openProgress(long l) {
      if (this.isEnabled()) {
         if (!this.animatesInventory()) {
            return 1.0F;
         } else {
            double d = Math.clamp((System.nanoTime() - l) / (this.durationMs() * 1000000.0), 0.0, 1.0);
            return (float)(0.86 + 0.14 * AnimatedValue.Easing.BACK_OUT.apply(d));
         }
      } else {
         return 1.0F;
      }
   }

   public double approach(double d2, double d3, float f) {
      return d3 + (d2 - d3) / Math.max(0.01F, f);
   }

   public float slotScale(Slot slot2, boolean flag3) {
      if (this.isEnabled()) {
         long l2 = System.nanoTime();
         GUIAnimation.ScaleTime scaleTime = this.scaleTimeBySlot.get(slot2);
         float f2 = scaleTime == null ? 1.0F : scaleTime.scale;
         double d4 = scaleTime == null ? 0.0 : Math.clamp((l2 - scaleTime.time) * 1.0E-9, 0.0, 0.1);
         float f3 = (float)(f2 + ((flag3 ? 1.12 : 1.0) - f2) * (1.0 - Math.exp(-(flag3 ? 6.5 : 5.0) * d4)));
         this.scaleTimeBySlot.put(slot2, new GUIAnimation.ScaleTime(f3, l2));
         return f3;
      } else {
         return 1.0F;
      }
   }

   public double easing(double d5) {
      d5 = Math.clamp(d5, 0.0, 1.0);
      String text5 = this.chunkAnimation.getValue();

      return switch (text5) {
         case "Circ" -> Math.sqrt(1.0 - (d5 - 1.0) * (d5 - 1.0));
         case "Sine" -> Math.sin(d5 * Math.PI / 2.0);
         case "Cubic" -> 1.0 - Math.pow(1.0 - d5, 3.0);
         default -> 1.0 - Math.pow(1.0 - d5, 4.0);
      };
   }

   public float cameraTransition(boolean flag4) {
      Perspective perspective2 = getMc().options.getPerspective();
      if (!this.isSmoothCameraActive()) {
         this.lock = perspective2;
         this.animatedValue2.snapTo(flag4 ? 1.0 : 0.0);
         return flag4 ? 1.0F : 0.0F;
      } else {
         if (this.lock == null) {
            this.animatedValue2.snapTo(flag4 ? 1.0 : 0.0);
         } else if (this.lock != perspective2 && flag4 && this.lock != Perspective.FIRST_PERSON) {
            this.animatedValue2.snapTo(0.0);
         }

         this.lock = perspective2;
         return (float)this.animatedValue2.value(flag4 ? 1.0 : 0.0, 320);
      }
   }

   public float smoothFov(float f4) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && this.cameraZoom.getValue() && ViewController.getOwner() == ViewController.Owner.NONE) {
            long l3 = System.nanoTime();
            if (Float.isNaN(this.floatValue)) {
               this.floatValue = f4;
            } else {
               this.floatValue = this.floatValue
                  + (f4 - this.floatValue) * (float)(1.0 - Math.exp(-12.0 * Math.clamp((l3 - this.longValue) * 1.0E-9, 0.0, 0.1)));
            }

            this.longValue = l3;
            return this.floatValue;
         } else {
            this.floatValue = Float.NaN;
            return f4;
         }
      } else {
         return f4;
      }
   }

   @Override
   public void onEnable() {
      ClientLog.debug("GUI", "GUI Animation active: chat and typed input={}, native editing remains immediate", this.chatMessages.getValue());
   }

   @Override
   public void onDisable() {
      ClientLog.debug("GUI", "GUI Animation inactive; text motion settles on the next extraction");
      this.animatedValue.snapTo(0.0);
      this.animatedValue2.snapTo(0.0);
      this.scaleTimeBySlot.clear();
      this.lock = null;
      this.floatValue = Float.NaN;
      this.longValue = 0L;
   }

   private record ScaleTime(float scale, long time) {
   }
}
