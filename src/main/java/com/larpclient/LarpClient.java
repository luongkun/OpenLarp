package com.larpclient;

import com.larpclient.account.MicrosoftAccounts;
import com.larpclient.module.AimAssist;
import com.larpclient.module.AttackRaycast;
import com.larpclient.module.AutoPearlCatch;
import com.larpclient.module.BooleanSetting;
import com.larpclient.module.ClickPulse;
import com.larpclient.module.CustomCrosshair;
import com.larpclient.module.Freecam;
import com.larpclient.module.Freelook;
import com.larpclient.module.LungeSwap;
import com.larpclient.module.MaceFallIndicator;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.ModuleManager;
import com.larpclient.module.RodSwap;
import com.larpclient.module.Setting;
import com.larpclient.module.SwordModels;
import com.larpclient.module.WTap;
import com.larpclient.module.WindChargeHop;
import com.larpclient.module.WorldMenu;
import com.larpclient.update.UpdateRuntime;
import com.larpclient.update.UpdateScreen;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.KeyBinding.Category;
import net.minecraft.client.util.InputUtil.Key;
import net.minecraft.client.util.InputUtil.Type;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LarpClient implements ClientModInitializer {
   public static final String MOD_ID = "larp-client";
   public static final String VERSION = BuildMetadata.TEXT;
   public static final Logger LOGGER = LoggerFactory.getLogger("larp-client");
   public static boolean flag = false;
   private static LarpClient larpClient;
   private ModuleManager moduleManager;
   private ProfileManager profileManager;
   private DiscordRpcManager discordRpcManager;
   private HudRenderer hudRenderer;
   private KeyBinding keyBinding;
   private KeyBinding z;
   private final ShortcutTracker<Module> shortcutTracker = new ShortcutTracker<>(349);
   private final ShortcutTracker<SettingShortcuts.Snapshot> shortcutTracker2 = new ShortcutTracker<>(349);
   private boolean flag2 = false;
   private boolean flag3 = false;
   private volatile boolean flag4;
   public static final Category KEY_CATEGORY = Category.create(Identifier.of("larp-client", "main"));
   public static final Category EDITOR_KEY_CATEGORY = Category.create(Identifier.of("larp-client", "editing"));

   public void onInitializeClient() {
      larpClient = this;
      LOGGER.info("LarpClient v{} by Tobias - loading...", VERSION);
      SessionManager.start();
      this.moduleManager = new ModuleManager();
      this.moduleManager.init();
      this.profileManager = new ProfileManager();
      this.profileManager.init();
      MicrosoftAccounts.INSTANCE.start(MinecraftClient.getInstance());
      UpdateRuntime.start();
      this.discordRpcManager = new DiscordRpcManager(this.profileManager.getX().flag3);
      this.hudRenderer = new HudRenderer();
      this.hudRenderer.register();
      NotificationHud.getInstance().register();
      AttackRaycast.register();
      MaceFallIndicator.register();
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)arg -> {
         this.discordRpcManager.close();
         this.flag4 = true;
         this.onDisconnect();
         this.profileManager.shutdown();
         SessionManager.logout();
         MicrosoftAccounts.INSTANCE.stop();
         UpdateRuntime.stop();
      });
      WetReflectionEffect.detectRenderer();
      SharedRenderEffects.init();
      this.keyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.larp-client.open_gui", Type.KEYSYM, 344, KEY_CATEGORY));
      this.z = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.larp-client.open_editor", Type.KEYSYM, -1, EDITOR_KEY_CATEGORY));
      ClientLog.info("Input", "Module shortcuts use ClickGUI/profile keybinds only; legacy Minecraft module shortcuts are ignored");
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(arg, arg2) -> {
         if (!this.flag4) {
            arg2.execute(() -> {
               if (!this.flag4 && (arg2.getNetworkHandler() == null || arg2.getNetworkHandler() == arg)) {
                  this.onDisconnect();
               }
            });
         }
      });
      ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
      LOGGER.info("LarpClient v{} loaded! {} modules registered.", VERSION, this.moduleManager.getModules().size());
      LOGGER.info("Press RIGHT SHIFT to open the GUI.");
   }

   public void setDiscordEnabled(boolean flag5) {
      if (this.discordRpcManager != null) {
         this.discordRpcManager.setEnabled(flag5);
      }
   }

   private void onDisconnect() {
      this.shortcutTracker.clearPressed();
      this.shortcutTracker2.clearPressed();

      for (Module module2 : this.moduleManager.getModules()) {
         module2.suspendForDisconnect();
      }

      this.profileManager.saveCurrent();
   }

   public void onKey(int i) {
      KeystrokesHud.recordClick(i);
      CustomCrosshair.onClick(i);
      ClickPulse.onMouse(i);
      int i2 = KeybindNames.fromMouseButton(i);
      if (i2 != -1) {
         if (WorldMenu.isOpen()) {
            this.shortcutTracker.markReleased(i2);
            this.shortcutTracker2.markReleased(i2);
         } else {
            this.onMouseButton(i2);
         }
      }
   }

   public void onMouseButton(int i3) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (!this.flag4
         && SessionManager.isAuthorized()
         && client2.player != null
         && client2.currentScreen == null
         && client2.getOverlay() == null
         && client2.isWindowFocused()
         && !WorldMenu.isTyping()) {
         this.shortcutTracker.markPressed(i3);
         this.shortcutTracker2.markPressed(i3);
         LungeSwap.onKey(i3);
         RodSwap.onKey(i3);
         AutoPearlCatch.onKey(i3);
         WindChargeHop.onKey(i3);
         SwordModels swordModels = SwordModels.getY();
         if (swordModels != null) {
            swordModels.inspect(i3);
         }
      } else {
         this.shortcutTracker.markReleased(i3);
         this.shortcutTracker2.markReleased(i3);
      }
   }

   private void onTick(MinecraftClient client3) {
      SessionManager.init();
      Freecam.checkHeld();
      Freelook.checkHeld();

      for (Module module3 : this.moduleManager.getModules()) {
         module3.validateHeldBind();
      }

      this.moduleManager.enforceAuthorization();
      AimAssist.tickTarget();
      WTap.tick();
      HudRenderer.tick(client3);
      DisplayAliasManager.refresh();

      if (client3.currentScreen instanceof TitleScreen) {
         flag = true;
      }

      if (!this.flag3 && client3.currentScreen instanceof TitleScreen) {
         this.flag3 = true;
         if (!SessionManager.isAuthorized()) {
            LOGGER.info("Not authenticated - redirecting to AuthScreen");
            client3.setScreen(new ActivationScreen());
            return;
         }
      }

      if (this.flag3 && client3.currentScreen instanceof TitleScreen && !SessionManager.isAuthorized()) {
         client3.setScreen(new ActivationScreen());
      } else {
         this.shortcutTracker.clear();
         long l = client3.getWindow().getHandle();

         for (Module module4 : this.moduleManager.getModules()) {
            int i4 = module4.getKeyBind();
            if (KeybindNames.isBound(i4)) {
               this.shortcutTracker.recordValue(module4, i4, KeybindNames.isPressed(l, i4));
            }
         }

         List list2 = this.shortcutTracker.drain();
         this.shortcutTracker2.clear();

         for (SettingShortcuts.Snapshot snapshot : this.profileManager.getX().settingShortcuts.list(this.moduleManager.getModules())) {
            this.shortcutTracker2.recordValue(snapshot, snapshot.code(), KeybindNames.isPressed(l, snapshot.code()));
         }

         List list3 = this.shortcutTracker2.drain();
         int i5 = client3.currentScreen == null && client3.getOverlay() == null && client3.isWindowFocused() && !WorldMenu.isTyping() ? 1 : 0;
         boolean flag6 = this.keyBinding.wasPressed();
         byte b = 0;

         while (this.z.wasPressed()) {
            b = 1;
         }

         if (!SessionManager.isAuthorized()) {
            if (!SessionManager.isActivating() && !(client3.currentScreen instanceof ActivationScreen) && !(client3.currentScreen instanceof UpdateScreen)) {
               client3.setScreen(new ActivationScreen());
               ClientLog.warn("Auth", "Authorization unavailable; modules suspended and preferences retained");
            }
         } else if (client3.player != null) {
            if (b != 0 && i5 != 0 && !flag6 && client3.world != null) {
               client3.setScreen(new HudEditorScreen(null));
            } else {
               if (!this.flag2) {
                  this.flag2 = true;
                  client3.options.getFovEffectScale().setValue(0.0);
                  client3.options.getBobView().setValue(false);
                  LOGGER.info("Applied LARP defaults: dynamic FOV off, view bobbing off");
               }

               if (flag6) {
                  if (client3.currentScreen instanceof ClickGuiScreen clickGuiScreen) {
                     clickGuiScreen.close();
                  } else if (client3.currentScreen instanceof ModuleSearchPanel moduleSearchPanel) {
                     moduleSearchPanel.close();
                  } else if (!WorldMenu.closeWithKey()) {
                     client3.setScreen(ModuleSearchPanel.open(null));
                  }
               }

               if (i5 != 0 && !flag6 && client3.currentScreen == null) {
                  for (Module module5 : (Iterable<Module>) (Iterable<?>) list2) {
                     if (module5 instanceof Freecam freecam && freecam.isActivation()) {
                        if (!freecam.onKeyPress()) {
                           continue;
                        }
                     } else if (module5 instanceof Freelook freelook && freelook.isActivation()) {
                        if (!freelook.onKeyPress()) {
                           continue;
                        }
                     } else if (module5.holdsKeybind()) {
                        if (!module5.activateHeldBind()) {
                           continue;
                        }
                     } else {
                        module5.toggle();
                     }

                     NotificationHud.getInstance().showToggle(module5.getDisplayName(), module5.isEnabled());
                  }

                  for (SettingShortcuts.Snapshot snapshot2 : (Iterable<SettingShortcuts.Snapshot>) (Iterable<?>) list3) {
                     applyShortcut(snapshot2);
                  }
               }
            }
         }
      }
   }

   private static void applyShortcut(SettingShortcuts.Snapshot snapshot3) {
      Setting setting2 = snapshot3.setting();
      String text = snapshot3.module().getDisplayName() + " " + setting2.getDisplayName();
      if (!setting2.isVisible()) {
         ClientLog.debug("Input", "Setting shortcut {} skipped while the setting is hidden", text);
      } else {
         try {
            if (setting2 instanceof BooleanSetting booleanSetting) {
               booleanSetting.toggle();
               NotificationHud.getInstance().showToggle(text, booleanSetting.getValue());
            } else if (setting2 instanceof ModeSetting modeSetting) {
               modeSetting.next();
               NotificationHud.getInstance().push(modeSetting.getModeLabel(modeSetting.getValue()), text, NotificationHud.Severity.INFO, 2000L);
            }

            ClientLog.debug("Input", "Setting shortcut changed {} to {}", text, setting2.getValueAsString());
         } catch (RuntimeException e) {
            ClientLog.warn("Input", "Setting shortcut for {} was rejected: {}", text, e.toString());
         }
      }
   }

   public static LarpClient getInstance() {
      return larpClient;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public ProfileManager getProfileManager() {
      return this.profileManager;
   }

   public int guiKey() {
      if (this.keyBinding == null) {
         return 344;
      } else {
         Key key2 = KeyBindingHelper.getBoundKeyOf(this.keyBinding);

         return switch (key2.getCategory()) {
            case KEYSYM -> key2.getCode();
            case MOUSE -> KeybindNames.fromMouseButton(key2.getCode());
            default -> -1;
         };
      }
   }

   public void setGuiKey(int i6) {
      if (this.keyBinding != null && i6 >= -1 && i6 <= 348) {
         this.keyBinding
            .setBoundKey(KeybindNames.isMouseBinding(i6) ? Type.MOUSE.createFromCode(KeybindNames.toMouseButton(i6)) : Type.KEYSYM.createFromCode(i6));
         this.keyBinding.setPressed(false);
         KeyBinding.updateKeysByCode();

         while (this.keyBinding.wasPressed()) {
         }

         MinecraftClient.getInstance().options.write();
         ClientLog.info("Input", "ClickUI shortcut changed to {}", this.keyBinding.getBoundKeyLocalizedText().getString());
      }
   }
}
