package com.larpclient.module;

import com.larpclient.AuthorizationChangedException;
import com.larpclient.AuthorizationState;
import com.larpclient.ClientLog;
import com.larpclient.KeybindNames;
import com.larpclient.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public abstract class Module {
   private final String name;
   private final String description;
   private final Category category;
   private int keyBind;
   private boolean enabled;
   private boolean pendingEnable;
   private boolean heldByBind;
   private ModeSetting keybindMode;
   private final List<Setting<?>> settings = new ArrayList<>();
   protected static MinecraftClient mc = null;

   protected static MinecraftClient getMc() {
      if (mc == null) {
         mc = MinecraftClient.getInstance();
      }

      return mc;
   }

   public Module(String text, String text2, Category category2, int i) {
      this.name = text;
      this.description = text2;
      this.category = category2;
      this.keyBind = i;
      this.enabled = false;
   }

   public void toggle() {
      if (this.enabled) {
         this.disable();
      } else {
         this.enable();
      }
   }

   public void enable() {
      if (!this.enabled) {
         this.enabled = true;
         this.pendingEnable = true;
         this.activatePending();
         if (this.enabled) {
            ClientLog.info("Module", "Enabled {}", this.name);
         }
      }
   }

   public void activatePending() {
      if (this.enabled && this.pendingEnable) {
         boolean flag = this.isOperational();
         int i2 = flag && this.isInGame() ? 1 : 0;
         int i3 = i2 != 0 && (getMc().player.isAlive() || this.canActivateWhileDead()) ? 1 : 0;
         int i4 = (this.enabled ? 1 : 0) | (this.pendingEnable ? 2 : 0) | (flag ? 4 : 0) | (i2 != 0 ? 8 : 0) | (i3 != 0 ? 16 : 0);
         if (i4 == 31) {
            this.invokeActivation();
         }
      }
   }

   private void invokeActivation() {
      this.pendingEnable = false;

      try {
         this.onEnable();
      } catch (AuthorizationChangedException authorizationChangedException) {
         this.pendingEnable = true;
         ClientLog.debug("Auth", "Deferred {} activation until authorization renews", this.name);
      } catch (RuntimeException e2) {
         this.enabled = false;

         try {
            this.onDisable();
         } catch (RuntimeException e) {
            e2.addSuppressed(e);
         }

         ClientLog.error("Module", "Enable failed: " + this.name, e2);
      }
   }

   public void disable() {
      this.heldByBind = false;
      if (this.enabled) {
         this.enabled = false;

         try {
            if (!this.pendingEnable) {
               this.onDisable();
            }
         } catch (RuntimeException e3) {
            ClientLog.error("Module", "Disable failed: " + this.name, e3);
         }

         this.pendingEnable = false;
         ClientLog.info("Module", "Disabled {}", this.name);
      }
   }

   public void suspendForDisconnect() {
      if (this.heldByBind) {
         this.disable();
      } else if (this.enabled && !this.pendingEnable) {
         try {
            this.onDisable();
         } catch (RuntimeException e4) {
            ClientLog.error("Module", "Disconnect cleanup failed: " + this.name, e4);
         }

         this.pendingEnable = true;
      }
   }

   protected boolean canActivateWhileDead() {
      return false;
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void onTick() {
   }

   public boolean allowsScreenInteractions() {
      return false;
   }

   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.SIMULATION;
   }

   protected <T extends Setting<?>> T addSetting(T t) {
      this.settings.add(t);
      return t;
   }

   public List<Setting<?>> getSettings() {
      return this.settings;
   }

   public boolean hasSettings() {
      return !this.settings.isEmpty();
   }

   protected ClientPlayerEntity getPlayer() {
      MinecraftClient client2 = getMc();
      return client2 != null ? client2.player : null;
   }

   protected boolean isInGame() {
      MinecraftClient client3 = getMc();
      return client3 != null && client3.player != null && client3.world != null;
   }

   public String getName() {
      return this.name;
   }

   public String getDisplayName() {
      return this.name;
   }

   public List<String> getSearchAliases() {
      return List.of();
   }

   public String getDescription() {
      return this.description;
   }

   public Category getCategory() {
      return this.category;
   }

   public int getKeyBind() {
      return this.keyBind;
   }

   public void setKeyBind(int i5) {
      if (i5 != this.keyBind) {
         this.endHeldBind("Keybind changed");
      }

      this.keyBind = i5;
   }

   public final void offerHoldKeybind() {
      if (this.keybindMode() == null) {
         this.keybindMode = this.addSetting(
            new ModeSetting(
               "Keybind Mode", "Toggle switches the module with each press; Hold keeps it on only while the key is held", "Toggle", "Toggle", "Hold"
            )
         );
         this.keybindMode.onChanged(arg -> this.endHeldBind("Keybind Mode changed"));
      }
   }

   public ModeSetting keybindMode() {
      return this.keybindMode;
   }

   public boolean holdsKeybind() {
      return this.keybindMode != null && this.keybindMode.is("Hold");
   }

   public boolean activateHeldBind() {
      MinecraftClient client4 = getMc();
      if (this.holdsKeybind() && client4 != null && client4.getWindow() != null && KeybindNames.isPressed(client4.getWindow().getHandle(), this.keyBind)) {
         boolean flag2 = this.enabled;
         this.heldByBind = true;
         if (flag2) {
            ClientLog.debug("Input", "{} shortcut now holds the enabled module", this.name);
            return false;
         } else {
            this.enable();
            if (!this.enabled) {
               this.heldByBind = false;
            }

            return this.enabled;
         }
      } else {
         return false;
      }
   }

   public void validateHeldBind() {
      if (this.heldByBind) {
         if (!this.enabled) {
            this.heldByBind = false;
         } else {
            MinecraftClient client5 = getMc();
            String text3 = null;
            if (!this.holdsKeybind()) {
               text3 = "Keybind Mode changed";
            } else if (client5.player == null || client5.world == null || !client5.player.isAlive()) {
               text3 = "no live player";
            } else if (client5.currentScreen != null || client5.getOverlay() != null) {
               text3 = "screen opened";
            } else if (!client5.isWindowFocused()) {
               text3 = "window lost focus";
            } else if (!SessionManager.isAuthorized()) {
               text3 = "authorization unavailable";
            } else if (!KeybindNames.isPressed(client5.getWindow().getHandle(), this.keyBind)) {
               text3 = "key released";
            }

            if (text3 != null) {
               this.endHeldBind(text3);
            }
         }
      }
   }

   private void endHeldBind(String text4) {
      if (this.heldByBind) {
         ClientLog.debug("Input", "{} hold ended: {}", this.name, text4);
         this.disable();
      }
   }

   public boolean isEnabledPreference() {
      return this.enabled && !this.heldByBind;
   }

   public boolean isRuntimeActive() {
      return this.isEnabled() ? this.isOperational() && !this.pendingEnable : false;
   }

   public boolean isOperational() {
      return this.enabled && AuthorizationState.isAuthorized() && true;
   }

   public String getStatus() {
      return "";
   }

   public Set<NetworkImpact> getCurrentNetworkImpacts() {
      return this.getNetworkImpacts();
   }

   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of();
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean flag3) {
      if (flag3) {
         this.enable();
      } else {
         this.disable();
      }
   }

   public static enum TickPhase {
      CAMERA,
      INTENT,
      SIMULATION,
      CONSTRAINT;
   }
}
