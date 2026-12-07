package com.larpclient;

import com.larpclient.module.Module;
import com.larpclient.module.WorldMenu;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

public final class ClickGuiScreen extends GuiPanel {
   private final Screen screen;
   private final List<ActionButton> actionButtons = new ArrayList<>();
   private final List<ActionButton> actionButtons2 = new ArrayList<>();
   private final Map<ActionButton, Module> moduleByActionButton = new IdentityHashMap<>();
   private final Map<ActionButton, FavoriteModuleWidget> favoriteModuleWidgetByActionButton = new IdentityHashMap<>();
   private boolean flag;
   private boolean flag2;
   private long longValue;
   private final ModuleSettingsPanel moduleSettingsPanel = new ModuleSettingsPanel();
   private final InterfaceSettingsPanel interfaceSettingsPanel = new InterfaceSettingsPanel();
   private ProfileSettingsPanel profileSettingsPanel;
   private SettingsPanel settingsPanel;
   private ClickGuiLayout clickGuiLayout;
   private GuiScaleLayout guiScaleLayout;
   private GuiCategory guiCategory;
   private Module z;
   private String text = "Modules";
   private String text2 = "";
   private String text3 = "";
   private boolean flag3;
   private boolean flag4;
   private boolean flag5;
   private static ClickGuiScreen clickGuiScreen;
   private Object lock;
   private ColoredGeometryPipeline coloredGeometryPipeline;
   private int intValue;
   private int x;
   private double doubleValue;
   private double doubleValue2 = 1.0;
   private boolean flag6;
   private boolean flag7;
   private boolean flag8;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue2 = new AnimatedValue(1.0);
   private TextInputWidget textInputWidget;
   private ActionButton actionButton;
   private ActionButton actionButton2;
   private ActionButton actionButton3;
   private ActionButton actionButton4;
   private final AccountSkinPreview accountSkinPreview = new AccountSkinPreview();
   private static final DiscordAvatarRenderer DISCORD_AVATAR_RENDERER = new DiscordAvatarRenderer();
   private final AnimatedValue animatedValue3 = new AnimatedValue(0.0);
   private final AnimatedValue y = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue4 = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue5 = new AnimatedValue(0.0);
   private boolean flag9;
   private MenuPopupController menuPopupController;
   private final Matrix3x2f matrix3x2f = new Matrix3x2f();

   public ClickGuiScreen() {
      this(null);
   }

   public ClickGuiScreen(Screen screen2) {
      super("Larp client");
      this.screen = screen2;
      this.guiCategory = LarpClient.getInstance().getProfileManager().getX().flag11 ? GuiCategory.FAVORITES : GuiCategory.fromName(GuiWorkspace.text);
   }

   public void resetPopup() {
      this.menuPopupController = new MenuPopupController();
   }

   public static ClickGuiScreen openConfigs(Screen screen3, String text7, boolean flag12) {
      ClickGuiScreen clickGuiScreen2 = new ClickGuiScreen(screen3);
      clickGuiScreen2.flag6 = true;
      clickGuiScreen2.text = "Configs";
      clickGuiScreen2.profileSettingsPanel = new ProfileSettingsPanel(clickGuiScreen2);
      if (text7 != null) {
         clickGuiScreen2.profileSettingsPanel.profileImportPreview.text = text7;
      }

      clickGuiScreen2.profileSettingsPanel.flag6 = flag12;
      return clickGuiScreen2;
   }

   public static ClickGuiScreen open(Screen screen4) {
      ClickGuiScreen clickGuiScreen3 = openConfigs(screen4, null, false);
      clickGuiScreen3.flag3 = true;
      return clickGuiScreen3;
   }

   public static ClickGuiScreen openSettingsPage(Screen screen5, String text8) {
      ClickGuiScreen clickGuiScreen4 = new ClickGuiScreen(screen5);
      clickGuiScreen4.flag6 = true;
      clickGuiScreen4.text = "Settings";
      clickGuiScreen4.interfaceSettingsPanel.setPage(text8);
      return clickGuiScreen4;
   }

   public static ClickGuiScreen openSettings(Screen screen6, HudRenderer.Widget widget) {
      ClickGuiScreen clickGuiScreen5 = openSettingsPage(screen6, "HUD");
      clickGuiScreen5.interfaceSettingsPanel.setWidget(widget);
      return clickGuiScreen5;
   }

   MinecraftClient getClient() {
      return this.client;
   }

   boolean isShowing(ProfileSettingsPanel profileSettingsPanel2) {
      return this.settingsPanel == profileSettingsPanel2;
   }

   @Override
   public void close() {
      if (!this.flag7) {
         if (this.settingsPanel != null) {
            this.settingsPanel.suspend();
         }

         this.moduleSettingsPanel.releaseAll();
         GuiSounds.play(GuiSounds.Sound.CLOSE);
         this.flag7 = true;
         this.animatedValue3.value(0.0, this.accentColor());
         if (!WorldMenu.close(this)) {
            this.lock = this.client.world;
            clickGuiScreen = this;
            this.coloredGeometryPipeline = this.getColoredGeometryPipeline();
            if (this.screen instanceof ClientTitleScreen && !LarpClient.getInstance().getProfileManager().getX().flag5) {
               ClientLog.info("GUI", "Custom main menu disabled; returning to the vanilla title screen");
               this.client.setScreen(new TitleScreen());
            } else {
               this.client.setScreen(this.screen);
            }
         }
      }
   }

   private int accentColor() {
      return LarpClient.getInstance().getProfileManager().getX().intValue;
   }

   private ColoredGeometryPipeline getColoredGeometryPipeline() {
      ClientPreferences clientPreferences = LarpClient.getInstance().getProfileManager().getX();
      String text9 = clientPreferences.text4;
      if (!text9.equals("Reverse") && clientPreferences.flag) {
         ArrayList list = new ArrayList();
         float f = this.matrix3x2f.m00();
         Vector2f vector2f = this.matrix3x2f.transformPosition(this.clickGuiLayout.left(), this.clickGuiLayout.top(), new Vector2f());
         list.add(
            new ColoredGeometryPipeline.Window(
               vector2f.x, vector2f.y, this.clickGuiLayout.width() * f, this.clickGuiLayout.height() * f, GuiTheme.intValue18 * f
            )
         );
         if (this.z != null && this.settingsPanel == null && this.clickGuiLayout.detachedInspector() && this.inspectorOffset() > 0.5) {
            ClickGuiLayout clickGuiLayout2 = this.clickGuiLayout.moduleInspector(this.doubleValue);
            Vector2f vector2f2 = this.matrix3x2f.transformPosition(clickGuiLayout2.inspectorX(), clickGuiLayout2.top(), new Vector2f());
            list.add(
               new ColoredGeometryPipeline.Window(vector2f2.x, vector2f2.y, (clickGuiLayout2.right() - clickGuiLayout2.inspectorX()) * f, clickGuiLayout2.height() * f, GuiTheme.intValue18 * f)
            );
         }

         return ColoredGeometryPipeline.create(text9, list, this.accentColor());
      } else {
         return null;
      }
   }

   public static boolean isOpen() {
      return clickGuiScreen != null;
   }

   public static void renderCloseEffect(DrawContext context, float f2) {
      ClickGuiScreen clickGuiScreen6 = clickGuiScreen;
      if (clickGuiScreen6 != null) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         ColoredGeometryPipeline coloredGeometryPipeline2 = clickGuiScreen6.coloredGeometryPipeline;
         if (client2.currentScreen == clickGuiScreen6.screen
            && client2.world == clickGuiScreen6.lock
            && client2.getOverlay() == null
            && clickGuiScreen6.width == context.getScaledWindowWidth()
            && clickGuiScreen6.height == context.getScaledWindowHeight()
            && clickGuiScreen6.guiScaleLayout.equals(layoutFor(client2))
            && (coloredGeometryPipeline2 == null ? !(clickGuiScreen6.animatedValue3.current() <= 0.0) : !coloredGeometryPipeline2.isFinished())) {
            try {
               context.createNewRootLayer();
               if (coloredGeometryPipeline2 != null) {
                  ClientPreferences clientPreferences2 = LarpClient.getInstance().getProfileManager().getX();

                  try (GuiTheme.ThemeScope themeScope = GuiTheme.push(clientPreferences2.flag6, clientPreferences2.doubleValue2, clientPreferences2.flag7)) {
                     drawBackground(context, context.getScaledWindowWidth(), context.getScaledWindowHeight(), 1.0 - coloredGeometryPipeline2.progress(), clientPreferences2);
                  }

                  coloredGeometryPipeline2.render(context);
               } else {
                  clickGuiScreen6.render(context, -10000, -10000, f2);
               }
            } catch (RuntimeException e) {
               cleanupEffects();
               ClientLog.error("GUI", "Window exit rendering failed; input remains released", e);
            }
         } else {
            if (coloredGeometryPipeline2 != null) {
               ClientLog.debug("GUI", "Close effect {}", coloredGeometryPipeline2.isFinished() ? "finished" : "stopped by a screen, world or window size change");
            }

            cleanupEffects();
         }
      }
   }

   private static void cleanupEffects() {
      if (clickGuiScreen != null && clickGuiScreen.coloredGeometryPipeline != null) {
         clickGuiScreen.coloredGeometryPipeline = null;
         ColoredGeometryPipeline.releaseFramebuffer();
      }

      clickGuiScreen = null;
   }

   private static GuiScaleLayout layoutFor(MinecraftClient client3) {
      return GuiScaleLayout.paired(client3.getWindow(), LarpClient.getInstance().getProfileManager().getX().doubleValue3);
   }

   @Override
   protected void init() {
      this.guiScaleLayout = layoutFor(this.client);
      this.matrix3x2f.set(this.guiScaleLayout.transform());
      cleanupEffects();
      if (!this.flag6) {
         GuiWorkspace.Page page2 = GuiWorkspace.y;
         this.text = page2.page();
         this.text2 = page2.query();
         this.intValue = page2.moduleScroll();
         this.z = LarpClient.getInstance().getModuleManager().getModule(page2.module());
         this.z = SkySelector.resolve(this.z, LarpClient.getInstance().getModuleManager().getModules(), LarpClient.getInstance().getProfileManager().getX());
         if (this.z == null && !page2.module().isEmpty()) {
            ClientLog.info("GUI", "Restored unavailable module {} with no selection", page2.module());
         }

         if (this.z != null && this.text2.isBlank() && this.guiCategory != GuiCategory.FAVORITES) {
            this.guiCategory = GuiCategory.categoryOf(this.z);
         }

         this.flag6 = true;
      }

      this.clickGuiLayout = this.text.equals("Modules")
         ? ClickGuiLayout.calculateModules(this.guiScaleLayout.width(), this.guiScaleLayout.height(), this.z == null ? 0.0 : 1.0)
         : ClickGuiLayout.calculate(this.guiScaleLayout.width(), this.guiScaleLayout.height());
      this.flag7 = false;
      this.animatedValue3.snapTo(this.menuPopupController == null ? 0.0 : 1.0);
      this.animatedValue3.value(1.0, this.accentColor());
      if (!this.flag4) {
         this.flag4 = true;
         GuiSounds.play(GuiSounds.Sound.OPEN);
      }

      this.flag8 = false;
      this.y.snapTo(this.z == null ? 0.0 : 1.0);
      this.animatedValue.snapTo(this.intValue);
      this.buildNavigation();
      this.animatedValue.snapTo(this.intValue);
      if (this.z != null) {
         int i = this.moduleSettingsPanel.clickGuiLayout == null ? GuiWorkspace.y.settingScroll() : this.moduleSettingsPanel.intValue;
         this.moduleSettingsPanel.attach(this, this.clickGuiLayout);
         this.moduleSettingsPanel.setModule(this.z);
         this.moduleSettingsPanel.intValue = i;
         this.y.snapTo(1.0);
      }

      this.openConfigsPanel();
      ClientLog.debug(
         "GUI",
         "ClickGUI opened, native {}x{} at GUI scale {}, workspace {}x{} / factor {} / {}",
         this.width,
         this.height,
         this.client.getWindow().getScaleFactor(),
         this.guiScaleLayout.width(),
         this.guiScaleLayout.height(),
         this.guiScaleLayout.scale(),
         this.text
      );
   }

   private void openConfigsPanel() {
      String text10 = this.text;

      this.settingsPanel = (SettingsPanel)(switch (text10) {
         case "Configs" -> {
            if (this.profileSettingsPanel == null) {
               this.profileSettingsPanel = new ProfileSettingsPanel(this);
            }

            yield this.profileSettingsPanel;
         }
         case "Settings" -> this.interfaceSettingsPanel;
         default -> null;
      });
      if (this.settingsPanel != null) {
         this.settingsPanel.attach(this, this.clickGuiLayout);
      }

      if (this.flag3 && this.settingsPanel == this.profileSettingsPanel) {
         this.flag3 = false;
         this.profileSettingsPanel.switchTab("Discover");
      }
   }

   private void navigate(String text11) {
      if (!this.text.equals(text11)) {
         GuiSounds.play(GuiSounds.Sound.CATEGORY);
      }

      if (this.flag8) {
         this.z = null;
         this.flag8 = false;
         this.y.snapTo(0.0);
      }

      if (this.settingsPanel != null) {
         this.settingsPanel.suspend();
      }

      this.moduleSettingsPanel.suspend();
      this.text = text11;
      this.buildNavigation();
      this.openConfigsPanel();
      if (this.settingsPanel == null && this.z != null) {
         this.moduleSettingsPanel.attach(this, this.clickGuiLayout);
         this.moduleSettingsPanel.setModule(this.z);
      }

      this.refreshTitle();
      ClientLog.debug("GUI", "Destination switched to {}", text11);
   }

   void openHudSettings() {
      this.interfaceSettingsPanel.setPage("HUD");
      this.interfaceSettingsPanel.setWidget(null);
      this.interfaceSettingsPanel.intValue = 0;
      this.navigate("Settings");
   }

   void openHudEditor() {
      if (this.client.player != null && this.client.world != null) {
         this.refreshTitle();
         this.client.setScreen(new HudEditorScreen(this));
      } else {
         this.text3 = "Join a world to edit the HUD.";
      }
   }

   void closeSettings() {
      if (this.z != null && !this.flag8) {
         GuiSounds.play(GuiSounds.Sound.SETTINGS_CLOSE);
         this.flag8 = true;
         this.moduleSettingsPanel.releaseAll();
         this.y.value(0.0, 270);
      }
   }

   private void suspendPanels() {
      if (this.flag8 && this.y.current() == 0.0) {
         this.z = null;
         this.flag8 = false;
         this.moduleSettingsPanel.suspend();
      }
   }

   private void selectCategory(GuiCategory guiCategory2) {
      boolean flag14 = guiCategory2.select(this.guiCategory, () -> {
         if (this.text.equals("Modules")) {
            GuiSounds.play(GuiSounds.Sound.CATEGORY);
         }

         this.animatedValue2.animateTo(220);
         ClientPreferences clientPreferences3 = LarpClient.getInstance().getProfileManager().getX();
         if (clientPreferences3.flag11 != (guiCategory2 == GuiCategory.FAVORITES)) {
            clientPreferences3.flag11 = guiCategory2 == GuiCategory.FAVORITES;
            this.flag2 = true;
            this.saveProfile();
         }

         this.guiCategory = guiCategory2;
         this.intValue = 0;
         this.animatedValue.snapTo(0.0);
         this.z = null;
         this.flag8 = false;
         this.text2 = "";
         this.navigate("Modules");
      });
      if (!flag14 && !this.text.equals("Modules")) {
         this.navigate("Modules");
      }
   }

   private void buildNavigation() {
      this.clearWidgets();
      this.actionButtons.clear();
      this.actionButtons2.clear();
      this.moduleByActionButton.clear();
      this.favoriteModuleWidgetByActionButton.clear();

      for (GuiCategory guiCategory3 : GuiCategory.values()) {
         ActionButton actionButton5 = new ActionButton(guiCategory3.text, () -> this.selectCategory(guiCategory3));
         actionButton5.sound = null;
         actionButton5.text3 = guiCategory3.text2;
         actionButton5.flag6 = true;
         actionButton5.flag13 = true;
         this.actionButtons.add(actionButton5);
         this.guiWidgets.add(actionButton5);
      }

      for (String text12 : new String[]{"Editor", "Configs", "Settings"}) {
         ActionButton actionButton6 = new ActionButton(text12, () -> {
            if (text12.equals("Editor")) {
               this.openHudEditor();
            } else {
               this.navigate(text12);
            }
         });
         actionButton6.sound = null;
         actionButton6.text3 = text12.equals("Editor") ? "panels-top-left" : (text12.equals("Configs") ? "folder" : "settings");
         actionButton6.flag6 = true;
         actionButton6.flag13 = true;
         this.actionButtons.add(actionButton6);
         this.guiWidgets.add(actionButton6);
      }

      this.actionButton4 = new ActionButton("Account", () -> {
         this.interfaceSettingsPanel.setPage("Account");
         this.navigate("Settings");
      });
      this.guiWidgets.add(this.actionButton4);
      this.actionButton2 = new ActionButton("Israel mode", this::applyIsraelMode);
      this.actionButton2.flag6 = true;
      this.guiWidgets.add(this.actionButton2);
      this.actionButton3 = new ActionButton("Larp Preset", this::applyProfile);
      this.actionButton3.flag6 = true;
      this.guiWidgets.add(this.actionButton3);
      this.textInputWidget = new TextInputWidget("Search modules...", arg2 -> {
         this.text2 = arg2;
         this.intValue = 0;
         this.animatedValue.snapTo(0.0);
         this.rebuildModuleGrid();
      }, 256);
      this.textInputWidget
         .withSuggestions(
            arg -> SkyShaderSettings.rank(
               SkySelector.wrap(LarpClient.getInstance().getModuleManager().getModules(), LarpClient.getInstance().getProfileManager().getX()), arg
            )
         );
      this.textInputWidget.text = this.text2;
      this.textInputWidget.text4 = "search";
      this.guiWidgets.add(this.textInputWidget);
      this.actionButton = new ActionButton("", this::closeSettings);
      this.actionButton.text3 = "x";
      this.actionButton.flag6 = true;
      this.guiWidgets.add(this.actionButton);
      this.actionButton.sound = null;
      this.rebuildModuleGrid();
   }

   private void rebuildModuleGrid() {
      this.flag = false;
      int i2 = -1;
      int i3 = this.guiWidget != null && this.guiWidget.flag3 ? 1 : 0;
      byte b = 0;
      Module module2 = null;

      for (int i4 = 0; i4 < this.actionButtons2.size(); i4++) {
         if (this.guiWidget == this.actionButtons2.get(i4) || this.guiWidget == this.favoriteModuleWidgetByActionButton.get(this.actionButtons2.get(i4))) {
            i2 = i4;
            module2 = this.moduleByActionButton.get(this.actionButtons2.get(i4));
            b = (byte)(this.guiWidget == this.favoriteModuleWidgetByActionButton.get(this.actionButtons2.get(i4)) ? 1 : 0);
         }
      }

      if (this.actionButtons2.contains(this.guiWidget) || this.favoriteModuleWidgetByActionButton.containsValue(this.guiWidget)) {
         this.guiWidget.reset();
         this.guiWidget = null;
      }

      this.guiWidgets.removeAll(this.actionButtons2);
      this.guiWidgets.removeAll(this.favoriteModuleWidgetByActionButton.values());
      this.actionButtons2.clear();
      this.moduleByActionButton.clear();
      this.favoriteModuleWidgetByActionButton.clear();
      ClientPreferences clientPreferences4 = LarpClient.getInstance().getProfileManager().getX();

      for (Module module3 : this.guiCategory.filter(LarpClient.getInstance().getModuleManager().getModules(), this.text2, clientPreferences4)) {
         ActionButton actionButton7 = new ActionButton(module3.getDisplayName(), () -> {
            int i5 = this.z == null ? 1 : 0;
            int i6 = this.z != module3 ? 1 : 0;
            if (i6 != 0) {
               GuiSounds.play(GuiSounds.Sound.SETTINGS_OPEN);
            }

            this.flag8 = false;
            this.z = module3;
            if (i5 != 0) {
               this.moduleSettingsPanel.attach(this, this.clickGuiLayout.moduleInspector(this.doubleValue));
            }

            if (i6 != 0) {
               this.moduleSettingsPanel.setModule(module3);
            }

            this.y.value(1.0, 270);
            this.applyLayout();
         });
         actionButton7.sound = null;
         actionButton7.flag10 = actionButton7.flag11 = true;
         actionButton7.z = () -> {
            module3.toggle();
            GuiSounds.play(module3.isEnabled() ? GuiSounds.Sound.INSTANCE : GuiSounds.Sound.OFF);
         };
         actionButton7.booleanValue = module3.isEnabled();
         this.actionButtons2.add(actionButton7);
         this.moduleByActionButton.put(actionButton7, module3);
         FavoriteModuleWidget favoriteModuleWidget = new FavoriteModuleWidget(() -> clientPreferences4.isSkyModule(module3.getName()), () -> {
            clientPreferences4.setSkyFavorite(module3.getName(), !clientPreferences4.isSkyModule(module3.getName()));
            this.flag2 = true;
            this.saveProfile();
            this.flag = true;
            this.longValue = System.nanoTime() + 160000000L;
         });
         this.favoriteModuleWidgetByActionButton.put(actionButton7, favoriteModuleWidget);
         this.guiWidgets.add(favoriteModuleWidget);
         this.guiWidgets.add(actionButton7);
      }

      this.applyLayout();
      if (i2 >= 0 && i3 != 0 && !this.actionButtons2.isEmpty()) {
         ActionButton actionButton8 = this.actionButtons2.get(Math.min(i2, this.actionButtons2.size() - 1));

         for (ActionButton actionButton9 : this.actionButtons2) {
            if (this.moduleByActionButton.get(actionButton9) == module2) {
               actionButton8 = actionButton9;
               break;
            }
         }

         this.guiWidget = (GuiWidget)(b != 0 ? this.favoriteModuleWidgetByActionButton.get(actionButton8) : actionButton8);
         this.guiWidget.y = this.guiWidget.flag3 = true;
         this.focusChanged(this.guiWidget);
      } else if (i2 >= 0 && i3 != 0) {
         this.guiWidget = this.textInputWidget;
         this.guiWidget.y = this.guiWidget.flag3 = true;
      }
   }

   private boolean saveProfile() {
      LarpClient.getInstance().getProfileManager().savePreferences();
      this.flag2 = false;
      return true;
   }

   private void applyIsraelMode() {
      LarpClient larpClient = LarpClient.getInstance();
      ProfileManager profileManager = larpClient.getProfileManager();
      AppearanceRestoreJournal appearanceRestoreJournal2 = profileManager.getX().appearanceRestoreJournal;
      boolean flag15 = profileManager.applyPreset(!appearanceRestoreJournal2.isActive(), larpClient.getModuleManager().getModules());
      if (!flag15) {
         this.text3 = "Israel mode could not be changed. Click to retry; see the client log.";
         ClientLog.warn("GUI", "Israel mode toggle failed; local restore state retained for recovery");
      } else if (this.text3.startsWith("Israel mode")) {
         this.text3 = "";
      }

      if (this.z != null && this.settingsPanel == null) {
         this.moduleSettingsPanel.rebuildKeepingScroll();
      }
   }

   private void applyProfile() {
      LarpClient larpClient2 = LarpClient.getInstance();
      ProfileManager profileManager2 = larpClient2.getProfileManager();
      if (!profileManager2.applyIsraelMode(!profileManager2.getX().activeProfileJournal.isActive(), larpClient2.getModuleManager().getModules())) {
         this.text3 = "Larp Preset could not be changed. Click to retry; see the client log.";
         ClientLog.warn("GUI", "Larp Preset toggle failed; local restore state retained for recovery");
      } else if (this.text3.startsWith("Larp Preset")) {
         this.text3 = "";
      }

      if (this.z != null && this.settingsPanel == null) {
         this.moduleSettingsPanel.rebuildKeepingScroll();
      }
   }

   private Vector2f toLocal(double d, double d2) {
      return new Matrix3x2f(this.matrix3x2f).invert().transformPosition((float)d, (float)d2, new Vector2f());
   }

   private Click transformClick(Click click2) {
      Vector2f vector2f3 = this.toLocal(click2.x(), click2.y());
      return new Click(vector2f3.x, vector2f3.y, click2.buttonInfo());
   }

   private SettingsPanel getSettingsPanel() {
      return (SettingsPanel)(this.settingsPanel != null ? this.settingsPanel : (this.z != null ? this.moduleSettingsPanel : null));
   }

   private boolean isColumns() {
      return this.settingsPanel == null && this.z != null && !this.flag8 && !this.clickGuiLayout.columns();
   }

   private int moduleListRight() {
      return this.clickGuiLayout.moduleListRight(this.doubleValue);
   }

   private double inspectorOffset() {
      return this.clickGuiLayout.detachedInspector() ? Math.clamp(this.doubleValue * 2.0 - 1.0, 0.0, 1.0) : this.doubleValue;
   }

   private int bodyTop() {
      return this.clickGuiLayout.detachedInspector() ? this.clickGuiLayout.top() : this.clickGuiLayout.bodyTop();
   }

   private int bodyBottom() {
      return this.clickGuiLayout.detachedInspector() ? this.clickGuiLayout.top() + this.clickGuiLayout.height() : this.clickGuiLayout.bottom();
   }

   private void applyLayout() {
      ClientPreferences clientPreferences5 = LarpClient.getInstance().getProfileManager().getX();
      if (!this.flag5) {
         GuiScaleLayout guiScaleLayout2 = layoutFor(this.client);
         if (!guiScaleLayout2.equals(this.guiScaleLayout)) {
            this.guiScaleLayout = guiScaleLayout2;
            ClientLog.debug(
               "GUI",
               "ClickGUI size {}%: workspace {}x{} / factor {}",
               Math.round(clientPreferences5.doubleValue3 * 100.0),
               this.guiScaleLayout.width(),
               this.guiScaleLayout.height(),
               this.guiScaleLayout.scale()
            );
         }
      }

      double d3 = this.animatedValue3.value(this.flag7 ? 0.0 : 1.0, clientPreferences5.intValue);
      this.doubleValue = this.y.value(this.text.equals("Modules") && this.z != null && !this.flag8 ? 1.0 : 0.0, 270);
      this.clickGuiLayout = (this.text.equals("Modules")
            ? ClickGuiLayout.calculateModules(this.guiScaleLayout.width(), this.guiScaleLayout.height(), this.doubleValue)
            : ClickGuiLayout.calculate(this.guiScaleLayout.width(), this.guiScaleLayout.height()))
         .offset(0, clientPreferences5.text3.equals("Slide") ? (int)Math.round((1.0 - d3) * 8.0) : 0);
      int i7 = this.clickGuiLayout.navigationPitch(this.actionButtons.size());
      this.x = Math.clamp((long)this.x, 0, this.clickGuiLayout.navigationScrollLimit(this.actionButtons.size()));
      int i8 = this.clickGuiLayout.navigationTop() - this.x;

      for (int i9 = 0; i9 < this.actionButtons.size(); i9++) {
         if (i9 == GuiCategory.values().length) {
            i8 += this.clickGuiLayout.navigationGap();
         }

         ActionButton actionButton10 = this.actionButtons.get(i9);
         actionButton10.bounds(this.clickGuiLayout.left() + 4, i8, this.clickGuiLayout.navigationRight() - this.clickGuiLayout.left() - 4);
         actionButton10.doubleValue2 = 1.0;
         actionButton10.intValue3 = i7 - 1;
         i8 += i7;
         actionButton10.flag4 = this.text.equals("Modules") ? actionButton10.text.equals(this.guiCategory.text) : actionButton10.text.equals(this.text);
      }

      this.actionButton4
         .bounds(this.clickGuiLayout.left() + 4, this.clickGuiLayout.accountY(), this.clickGuiLayout.navigationRight() - this.clickGuiLayout.left() - 4);
      this.actionButton4.intValue3 = 30;
      this.actionButton2.bounds(this.clickGuiLayout.presetLeft(), this.clickGuiLayout.themeSwitchY(), this.clickGuiLayout.presetWidth());
      this.actionButton2.intValue3 = this.clickGuiLayout.themeSwitchHeight();
      this.actionButton2.booleanValue = LarpClient.getInstance().getProfileManager().getX().appearanceRestoreJournal.isActive();
      this.actionButton3.bounds(this.clickGuiLayout.larpPresetLeft(), this.clickGuiLayout.themeSwitchY(), this.clickGuiLayout.presetWidth());
      this.actionButton3.intValue3 = this.clickGuiLayout.themeSwitchHeight();
      this.actionButton3.booleanValue = LarpClient.getInstance().getProfileManager().getX().activeProfileJournal.isActive();
      this.textInputWidget.flag = this.text.equals("Modules");
      this.textInputWidget.bounds(this.clickGuiLayout.contentX(), this.clickGuiLayout.top() + 12, this.clickGuiLayout.right() - this.clickGuiLayout.contentX());
      this.textInputWidget.intValue3 = 26;
      this.doubleValue2 = this.animatedValue2.current();
      int i10 = Math.max(1, this.clickGuiLayout.bottom() - this.clickGuiLayout.bodyTop());
      this.intValue = Math.clamp((long)this.intValue, 0, Math.max(0, this.clickGuiLayout.moduleContentHeight(this.actionButtons2.size()) - i10));
      i8 = this.clickGuiLayout.bodyTop() - (int)Math.round(this.animatedValue.value(this.intValue, 150));

      for (int i11 = 0; i11 < this.actionButtons2.size(); i11++) {
         ActionButton actionButton11 = this.actionButtons2.get(i11);
         actionButton11.flag = this.text.equals("Modules") && !this.isColumns();
         actionButton11.bounds(
            this.clickGuiLayout.moduleCardX(i11, this.doubleValue2),
            i8 + i11 / this.clickGuiLayout.moduleGridColumns() * 38,
            this.clickGuiLayout.moduleCardWidth()
         );
         actionButton11.intValue3 = 34;
         this.favoriteModuleWidgetByActionButton.get(actionButton11).attachTo(actionButton11);
      }

      this.actionButton.flag = this.text.equals("Modules") && this.z != null;
      ClickGuiLayout clickGuiLayout3 = this.clickGuiLayout.moduleInspector(this.doubleValue);
      this.actionButton.bounds(clickGuiLayout3.right() - 30, clickGuiLayout3.bodyTop() + 1, 22);
      this.actionButton.intValue3 = 22;
      if (this.settingsPanel != null) {
         this.settingsPanel.resize(this.clickGuiLayout);
      } else if (this.z != null) {
         ClickGuiLayout clickGuiLayout4 = this.clickGuiLayout.moduleInspector(this.doubleValue);
         this.moduleSettingsPanel.setLayout(clickGuiLayout4, this.clickGuiLayout.moduleInspectorClipLeft(this.doubleValue), clickGuiLayout4.right());
      }
   }

   @Override
   public void render(DrawContext context2, int i12, int i13, float f3) {
      long l = DebugProfiler.startTimer();
      this.suspendPanels();
      this.applyLayout();
      double d4 = this.animatedValue3.current();
      ClientPreferences clientPreferences6 = LarpClient.getInstance().getProfileManager().getX();
      boolean flag16 = WorldMenu.isWorldMenu(this);
      BloomQuality.setStrength(clientPreferences6.intValue2);
      if (!flag16 && this.client.world != null && clientPreferences6.text6.equals("Everywhere")) {
         BloomQuality.requestRefresh();
      }

      if (!flag16) {
         drawBackground(context2, this.width, this.height, d4, clientPreferences6);
      }

      this.matrix3x2f
         .set(this.guiScaleLayout.transform())
         .mul(
            GuiTransitions.transform(
               clientPreferences6.text3, d4, this.clickGuiLayout.left() + this.clickGuiLayout.width() / 2.0, this.clickGuiLayout.top() + this.clickGuiLayout.height() / 2.0
            )
         );
      if (this.menuPopupController != null) {
         MenuPopupAnimation.PopupFrame popupFrame = this.flag7
            ? this.menuPopupController.getPopupFrame()
            : this.menuPopupController
               .frame(System.nanoTime(), this.client.getOverlay() == null && this.client.isWindowFocused(), MenuPopupHost.isPanoramaEnabled());
         this.matrix3x2f
            .set(this.guiScaleLayout.transform())
            .mul(popupFrame.matrix(this.guiScaleLayout.width() / 2.0, this.guiScaleLayout.height() / 2.0))
            .mul(
               GuiTransitions.transform(
                  clientPreferences6.text3,
                  d4,
                  this.clickGuiLayout.left() + this.clickGuiLayout.width() / 2.0,
                  this.clickGuiLayout.top() + this.clickGuiLayout.height() / 2.0
               )
            );
      }

      Vector2f vector2f4 = this.toLocal(i12, i13);
      i12 = Math.round(vector2f4.x);
      i13 = Math.round(vector2f4.y);
      context2.getMatrices().pushMatrix();
      context2.getMatrices().mul(this.matrix3x2f);

      try (
         GuiTheme.ThemeScope themeScope2 = GuiTheme.pushWithLook(clientPreferences6.flag6, flag16 ? 1.0 : clientPreferences6.doubleValue2, clientPreferences6.flag7, clientPreferences6.getLook());
         TextDrawing.Callback callback = TextDrawing.pushScope();
         GuiScaleScope guiScaleScope = GuiScaleScope.push(GuiTransitions.progress(clientPreferences6.text3, d4));
      ) {
         if (!flag16 && GuiTheme.getLook().accentGlow()) {
            GuiDrawing.drawShimmer(context2, this.clickGuiLayout.left(), this.clickGuiLayout.top(), this.clickGuiLayout.width(), this.clickGuiLayout.height());
         }

         GuiDrawing.drawBlur(context2, this.clickGuiLayout.left(), this.clickGuiLayout.top(), this.clickGuiLayout.width(), this.clickGuiLayout.height());
         GuiDrawing.drawDivider(
            context2, this.clickGuiLayout.sunkenX(), this.clickGuiLayout.sunkenY(), this.clickGuiLayout.sunkenWidth(), this.clickGuiLayout.sunkenHeight()
         );
         this.drawHeader(context2, this.getSettingsPanel() != null && this.getSettingsPanel().isEditing() ? -1 : i12, i13);
         GuiDrawing.drawCard(context2, this.clickGuiLayout.left(), this.clickGuiLayout.top(), this.clickGuiLayout.width(), this.clickGuiLayout.height());
         this.actionButton2.render(context2, this.getSettingsPanel() != null && this.getSettingsPanel().isEditing() ? -1 : i12, i13);
         this.actionButton3.render(context2, this.getSettingsPanel() != null && this.getSettingsPanel().isEditing() ? -1 : i12, i13);
         if (this.settingsPanel != null) {
            this.settingsPanel.render(context2, i12, i13, f3);
         } else {
            this.textInputWidget.render(context2, i12, i13);
            context2.enableScissor(this.clickGuiLayout.contentX(), this.clickGuiLayout.bodyTop(), this.moduleListRight(), this.clickGuiLayout.bottom());

            try (GuiScaleScope guiScaleScope2 = GuiScaleScope.push(0.35 + 0.65 * this.doubleValue2)) {
               for (ActionButton actionButton12 : this.actionButtons2) {
                  Module module4 = this.moduleByActionButton.get(actionButton12);
                  actionButton12.flag4 = module4 == this.z;
                  actionButton12.booleanValue = module4.isEnabled();
                  actionButton12.text2 = this.text2.isBlank() ? module4.getDescription() : GuiCategory.categoryOf(module4).text + " · " + module4.getDescription();
                  if (actionButton12.x + actionButton12.intValue3 > this.clickGuiLayout.bodyTop() && actionButton12.x < this.clickGuiLayout.bottom()) {
                     int i14 = i13 >= this.clickGuiLayout.bodyTop()
                           && i13 < this.clickGuiLayout.bottom()
                           && i12 >= this.clickGuiLayout.contentX()
                           && i12 < this.moduleListRight()
                        ? i12
                        : -1;
                     actionButton12.render(context2, i14, i13);
                     this.favoriteModuleWidgetByActionButton.get(actionButton12).render(context2, i14, i13);
                  }
               }

               if (this.actionButtons2.isEmpty() && !this.isColumns()) {
                  String text13 = this.guiCategory == GuiCategory.FAVORITES && this.text2.isBlank() ? "Star a module to add it here." : "No matches";
                  TextDrawing.drawRegular(
                     context2,
                     TextDrawing.ellipsize(text13, this.moduleListRight() - this.clickGuiLayout.contentX() - 16),
                     this.clickGuiLayout.moduleListLeft(this.doubleValue2) + 8,
                     this.clickGuiLayout.bodyTop() + 12,
                     GuiTheme.intValue7
                  );
               }
            } finally {
               context2.disableScissor();
            }

            if (!this.isColumns()) {
               GuiDrawing.drawAccentBar(
                  context2,
                  this.clickGuiLayout.moduleScrollbarX(this.doubleValue),
                  this.clickGuiLayout.bodyTop(),
                  Math.max(1, this.clickGuiLayout.bottom() - this.clickGuiLayout.bodyTop()),
                  this.clickGuiLayout.moduleContentHeight(this.actionButtons2.size()),
                  (int)Math.round(this.animatedValue.current())
               );
            }

            if (this.z != null) {
               ClickGuiLayout clickGuiLayout5 = this.clickGuiLayout.moduleInspector(this.doubleValue);
               int i15 = this.clickGuiLayout.columns() ? clickGuiLayout5.inspectorX() : clickGuiLayout5.contentX();
               double d6 = this.inspectorOffset();
               if (this.clickGuiLayout.detachedInspector()) {
                  try (GuiScaleScope guiScaleScope3 = GuiScaleScope.push(d6)) {
                     GuiDrawing.drawBlurredCard(context2, i15, clickGuiLayout5.top(), clickGuiLayout5.right() - i15, clickGuiLayout5.height());
                  }
               }

               context2.enableScissor(this.clickGuiLayout.moduleInspectorClipLeft(this.doubleValue), this.bodyTop(), clickGuiLayout5.right(), this.bodyBottom());

               try (GuiScaleScope guiScaleScope4 = GuiScaleScope.push(d6)) {
                  if (!this.clickGuiLayout.detachedInspector()) {
                     GuiDrawing.drawInspector(
                        context2, i15, this.clickGuiLayout.bodyTop(), clickGuiLayout5.right() - i15, this.clickGuiLayout.bottom() - this.clickGuiLayout.bodyTop()
                     );
                  }

                  this.moduleSettingsPanel.render(context2, i12, i13, f3);
                  this.actionButton.render(context2, i12, i13);
               } finally {
                  context2.disableScissor();
               }

               context2.enableScissor(this.clickGuiLayout.moduleInspectorClipLeft(this.doubleValue), clickGuiLayout5.top() + 12, clickGuiLayout5.right(), this.bodyBottom());

               try (GuiScaleScope guiScaleScope5 = GuiScaleScope.push(d6)) {
                  this.moduleSettingsPanel.renderOverlay(context2, i12, i13);
               } finally {
                  context2.disableScissor();
               }
            }

            for (ActionButton actionButton13 : this.actionButtons2) {
               FavoriteModuleWidget favoriteModuleWidget2 = this.favoriteModuleWidgetByActionButton.get(actionButton13);
               boolean flag17 = this.accepts(favoriteModuleWidget2, i12, i13);
               if ((this.getSettingsPanel() == null || !this.getSettingsPanel().isEditing())
                  && favoriteModuleWidget2.flag
                  && (flag17 || favoriteModuleWidget2.y && favoriteModuleWidget2.flag3)
                  && favoriteModuleWidget2.x >= this.clickGuiLayout.bodyTop()
                  && favoriteModuleWidget2.x + favoriteModuleWidget2.intValue3 <= this.clickGuiLayout.bottom()) {
                  favoriteModuleWidget2.render2(context2, this.guiScaleLayout.width(), this.guiScaleLayout.height());
                  break;
               }
            }
         }

         SettingsPanel settingsPanel2 = this.getSettingsPanel();
         String text14 = titleFor(settingsPanel2, settingsPanel2 == null ? "" : settingsPanel2.tooltipAt(i12, i13));
         String text15 = LarpClient.getInstance().getProfileManager().lastSaveError();
         if (!text15.isBlank()) {
            text14 = text15;
         }

         if (!this.text3.isBlank()) {
            text14 = this.text3;
         }

         if (text14.isBlank() && (this.actionButton2.contains(i12, i13) || this.actionButton2.y && this.actionButton2.flag3)) {
            text14 = "Temporary cosmetic preset. Off restores your previous choices.";
         }

         if (text14.isBlank() && (this.actionButton3.contains(i12, i13) || this.actionButton3.y && this.actionButton3.flag3)) {
            text14 = "Purple cosmetic preset. Off restores your previous choices; your theme stays saved.";
         }

         if (text14.isBlank()) {
            text14 = "Enter opens settings · Space toggles · Tab navigates · Right click resets a setting";
         }

         int i16 = this.clickGuiLayout.profileLeft();
         String text16 = "Profile: " + LarpClient.getInstance().getProfileManager().getActive();
         TextDrawing.drawRole(
            context2,
            TextDrawing.ellipsizeRole(text16, this.clickGuiLayout.profileWidth(), TextDrawing.Role.HELP),
            i16,
            this.clickGuiLayout.profileY(),
            GuiTheme.intValue7,
            TextDrawing.Role.HELP
         );
         TextDrawing.drawRole(
            context2,
            TextDrawing.ellipsizeRole(text14, this.clickGuiLayout.helpWidth(), TextDrawing.Role.HELP),
            this.clickGuiLayout.helpLeft(),
            this.clickGuiLayout.helpY(),
            this.text3.isBlank() ? GuiTheme.intValue7 : -24915,
            TextDrawing.Role.HELP
         );
         double d5 = GuiTransitions.alpha(clientPreferences6.text3, d4);
         if (d5 > 0.01) {
            RoundedShapePipeline.fillRounded(
               context2,
               this.clickGuiLayout.left(),
               this.clickGuiLayout.top(),
               this.clickGuiLayout.width(),
               this.clickGuiLayout.height(),
               GuiTheme.intValue18,
               ColorMath.withAlpha(-1, d5)
            );
         }

         if (flag16) {
            WorldMenu.renderFrame(context2, this, this.clickGuiLayout, i12, i13);
         }
      } finally {
         context2.getMatrices().popMatrix();
      }

      HudRenderer.drawBuildWatermark(context2);
      DebugProfiler.addSample("ClickGUI", l);
   }

   public double[] bounds() {
      float f4 = this.guiScaleLayout.scale();
      return new double[]{
         this.clickGuiLayout.left() * f4,
         this.clickGuiLayout.top() * f4,
         (this.clickGuiLayout.left() + this.clickGuiLayout.width()) * f4,
         (this.clickGuiLayout.top() + this.clickGuiLayout.height()) * f4
      };
   }

   public Screen getScreen() {
      return this.screen;
   }

   public boolean isClosed() {
      return this.flag7 && this.animatedValue3.current() <= 0.0;
   }

   public boolean isInside(double d7, double d8) {
      Vector2f vector2f5 = this.toLocal(d7, d8);
      if (vector2f5.x >= this.clickGuiLayout.left()
         && vector2f5.x < this.clickGuiLayout.left() + this.clickGuiLayout.width()
         && vector2f5.y >= this.clickGuiLayout.top()
         && vector2f5.y < this.clickGuiLayout.top() + this.clickGuiLayout.height()) {
         return true;
      } else {
         if (this.z != null && this.clickGuiLayout.detachedInspector() && this.inspectorOffset() > 0.2) {
            ClickGuiLayout clickGuiLayout6 = this.clickGuiLayout.moduleInspector(this.doubleValue);
            if (vector2f5.x >= clickGuiLayout6.inspectorX() && vector2f5.x < clickGuiLayout6.right() && vector2f5.y >= clickGuiLayout6.top() && vector2f5.y < clickGuiLayout6.top() + clickGuiLayout6.height()) {
               return true;
            }
         }

         return WorldMenu.isInsidePanel(this.clickGuiLayout, vector2f5.x, vector2f5.y);
      }
   }

   public boolean isEditingModule() {
      SettingsPanel settingsPanel3 = this.getSettingsPanel();
      return isModuleWidget(this.guiWidget) || settingsPanel3 != null && isModuleWidget(settingsPanel3.getB());
   }

   private static boolean isModuleWidget(GuiWidget guiWidget3) {
      return guiWidget3 instanceof TextInputWidget textInputWidget2 && textInputWidget2.y || guiWidget3 instanceof SettingWidget settingWidget && settingWidget.isFocused();
   }

   public void focusSettings() {
      SettingsPanel settingsPanel4 = this.getSettingsPanel();
      GuiWidget guiWidget4 = settingsPanel4 == null ? null : settingsPanel4.getB();
      if (guiWidget4 != null) {
         guiWidget4.key(256);
      }

      if (this.guiWidget != null && this.guiWidget != guiWidget4) {
         this.guiWidget.key(256);
      }

      this.refreshSettings();
   }

   public void refreshSettings() {
      SettingsPanel settingsPanel5 = this.getSettingsPanel();
      if (settingsPanel5 != null) {
         settingsPanel5.releaseAll();
      }

      if (this.guiWidget != null) {
         this.guiWidget.reset();
      }

      this.guiWidget = this.guiWidget2 = null;
   }

   private static void drawBackground(DrawContext context3, int i17, int i18, double d9, ClientPreferences clientPreferences7) {
      int i19 = ColorMath.withAlpha(-16777216, clientPreferences7.doubleValue4);
      String text17 = clientPreferences7.text5;
      switch (text17) {
         case "None":
            break;
         case "Gradient":
            int i21 = ColorMath.fade(i19, d9);
            int i20 = ColorMath.fade(ColorMath.lerpColor(i19, ColorMath.withAlpha(GuiTheme.intValue, 0.5), 0.35), d9);
            GuiTextureDrawing.fillGradient(context3, 0, 0, i17, i18, i21, i20);
            break;
         case "Aurora":
         case "Nebula":
         case "Waves":
            GuiAuroraRenderer.Style style = GuiAuroraRenderer.Style.valueOf(clientPreferences7.text5.toUpperCase(Locale.ROOT));
            if (!GuiAuroraRenderer.render(context3, i17, i18, d9, GuiTheme.intValue, GuiTheme.intValue2, clientPreferences7.flag6, clientPreferences7.flag, style, clientPreferences7.doubleValue4)) {
               GuiTextureDrawing.fill(context3, 0, 0, i17, i18, ColorMath.fade(i19, d9));
            }
            break;
         default:
            GuiTextureDrawing.fill(context3, 0, 0, i17, i18, ColorMath.fade(i19, d9));
      }
   }

   static String titleFor(SettingsPanel settingsPanel6, String text18) {
      return settingsPanel6 instanceof ProfileSettingsPanel profileSettingsPanel3 && !profileSettingsPanel3.text4.isBlank() ? profileSettingsPanel3.text4 : text18;
   }

   private void drawHeader(DrawContext context4, int i22, int i23) {
      int i24 = this.clickGuiLayout.contentX() - this.clickGuiLayout.left() - 10;
      context4.enableScissor(this.clickGuiLayout.left(), this.clickGuiLayout.top(), this.clickGuiLayout.contentX() - 10, this.clickGuiLayout.navigationTop());

      try {
         context4.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            MenuLogoAssets.getIdentifier(),
            this.clickGuiLayout.left() + 7,
            this.clickGuiLayout.top() + 10,
            0.0F,
            0.0F,
            22,
            22,
            64,
            64,
            64,
            64,
            GuiScaleScope.apply(-1)
         );

         try (GuiScaleScope guiScaleScope6 = GuiScaleScope.push(1.0)) {
            int i25 = this.clickGuiLayout.left() + 35;
            int i26 = i24 - 39;
            TextDrawing.drawRole(
               context4,
               TextDrawing.ellipsizeRole("Larp Client", i26, TextDrawing.Role.BRAND),
               i25,
               this.clickGuiLayout.top() + 10,
               GuiTheme.intValue6,
               TextDrawing.Role.BRAND
            );
            String text19 = "Version ";
            int i27 = i25 + TextDrawing.widthOfRole(text19, TextDrawing.Role.HELP);
            TextDrawing.drawRole(context4, text19, i25, this.clickGuiLayout.top() + 24, GuiTheme.intValue10, TextDrawing.Role.HELP);
            TextDrawing.drawRole(
               context4,
               TextDrawing.ellipsizeRole(LarpClient.VERSION, Math.max(1, i25 + i26 - i27), TextDrawing.Role.HELP),
               i27,
               this.clickGuiLayout.top() + 24,
               GuiTheme.readableAccent(i27, GuiTheme.intValue13),
               TextDrawing.Role.HELP
            );
            drawLabel(context4, "FEATURES", this.clickGuiLayout.left() + 12, this.clickGuiLayout.navigationTop() - 12, this.clickGuiLayout.navigationRight());
         }
      } finally {
         context4.disableScissor();
      }

      context4.enableScissor(
         this.clickGuiLayout.left(), this.clickGuiLayout.navigationTop(), this.clickGuiLayout.contentX() - 10, this.clickGuiLayout.navigationBottom()
      );

      try {
         try (GuiScaleScope guiScaleScope7 = GuiScaleScope.push(1.0)) {
            drawLabel(
               context4,
               "OTHERS",
               this.clickGuiLayout.left() + 12,
               this.actionButtons.get(GuiCategory.values().length).x - 12,
               this.clickGuiLayout.navigationRight()
            );
         }

         this.drawNavigation(context4);

         for (ActionButton actionButton14 : this.actionButtons) {
            actionButton14.render(context4, i23 >= this.clickGuiLayout.navigationTop() && i23 < this.clickGuiLayout.navigationBottom() ? i22 : -1, i23);
         }
      } finally {
         context4.disableScissor();
      }

      if (this.clickGuiLayout.navigationScrollLimit(this.actionButtons.size()) > 0) {
         GuiDrawing.drawAccentBar(
            context4,
            this.clickGuiLayout.contentX() - 12,
            this.clickGuiLayout.navigationTop(),
            this.clickGuiLayout.navigationBottom() - this.clickGuiLayout.navigationTop(),
            this.actionButtons.size() * this.clickGuiLayout.navigationPitch(this.actionButtons.size()) + this.clickGuiLayout.navigationGap(),
            this.x
         );
      }

      context4.enableScissor(
         this.clickGuiLayout.left(),
         this.clickGuiLayout.accountY(),
         this.clickGuiLayout.contentX() - 10,
         this.clickGuiLayout.accountY() + this.actionButton4.intValue3
      );

      try {
         double d10 = this.actionButton4.animatedProgress(i22, i23);
         if (d10 > 0.001) {
            GuiTextureDrawing.fillRounded(
               context4,
               this.actionButton4.intValue,
               this.actionButton4.x,
               this.actionButton4.intValue2,
               this.actionButton4.intValue3,
               GuiTheme.intValue17,
               ColorMath.withAlpha(GuiTheme.intValue6, d10 * 0.045)
            );
         }

         DiscordPresenceStatus discordPresenceStatus = DiscordPresenceStatus.current();
         if (!DISCORD_AVATAR_RENDERER.render(context4, this.clickGuiLayout.left() + 8, this.actionButton4.x + 5, 20)) {
            this.accountSkinPreview.render(context4, this.clickGuiLayout.left() + 8, this.actionButton4.x + 5, 20);
         }

         GuiTextureDrawing.fillRect(context4, this.clickGuiLayout.left() + 25, this.actionButton4.x + 24, 4, GuiTheme.intValue13);
         GuiTextureDrawing.fillRect(context4, this.clickGuiLayout.left() + 25, this.actionButton4.x + 24, 3, discordPresenceStatus.state().getColor());

         try (GuiScaleScope guiScaleScope8 = GuiScaleScope.push(1.0)) {
            int i28 = Math.max(1, i24 - 40);
            String text20 = discordPresenceStatus.account() != null ? discordPresenceStatus.account().name() : this.client.getSession().getUsername();
            TextDrawing.drawFont(
               context4,
               TextDrawing.ellipsizeFont(text20, i28, TextDrawing.Font.MEDIUM),
               this.clickGuiLayout.left() + 34,
               this.actionButton4.x + 6,
               GuiTheme.intValue6,
               TextDrawing.Font.MEDIUM
            );
            TextDrawing.drawRole(
               context4,
               TextDrawing.ellipsizeRole(discordPresenceStatus.state().getLabel(), i28, TextDrawing.Role.HELP),
               this.clickGuiLayout.left() + 34,
               this.actionButton4.x + 18,
               GuiTheme.intValue7,
               TextDrawing.Role.HELP
            );
         }

         if (this.actionButton4.y && this.actionButton4.flag3) {
            GuiDrawing.drawButton(
               context4, this.actionButton4.intValue, this.actionButton4.x, this.actionButton4.intValue2, this.actionButton4.intValue3, GuiTheme.intValue17
            );
         }
      } finally {
         context4.disableScissor();
      }
   }

   private static void drawLabel(DrawContext context5, String text21, int i29, int i30, int i31) {
      TextDrawing.drawRole(context5, text21, i29, i30, ColorMath.withAlpha(GuiTheme.intValue7, 0.8), TextDrawing.Role.EYEBROW);
   }

   private void drawNavigation(DrawContext context6) {
      ActionButton actionButton15 = null;

      for (ActionButton actionButton16 : this.actionButtons) {
         if (actionButton16.flag4) {
            actionButton15 = actionButton16;
            break;
         }
      }

      double d11 = this.animatedValue5.value(actionButton15 != null ? 1.0 : 0.0, 180);
      if (actionButton15 != null) {
         int i32 = actionButton15.x - this.clickGuiLayout.navigationTop() + this.x;
         if (!this.flag9) {
            this.animatedValue4.snapTo(i32);
            this.flag9 = true;
         }

         this.animatedValue4.value(i32, 200);
      }

      if (this.flag9 && !(d11 < 0.01)) {
         ActionButton actionButton17 = this.actionButtons.getFirst();
         float f5 = this.clickGuiLayout.navigationTop() - this.x + (float)this.animatedValue4.current();
         int i33 = GuiTheme.readableAccent(actionButton17.intValue, GuiTheme.intValue13);
         int i34 = GuiTheme.intValue17;
         GuiDrawing.fillRoundedF(context6, actionButton17.intValue, f5, actionButton17.intValue2, actionButton17.intValue3, i34, 9.0F, ColorMath.withAlpha(i33, 0.22 * d11));
         RoundedShapePipeline.drawRotated(
            context6,
            actionButton17.intValue,
            f5,
            actionButton17.intValue2,
            actionButton17.intValue3,
            i34,
            ColorMath.withAlpha(i33, 0.26 * d11),
            ColorMath.withAlpha(GuiTheme.intValue2, 0.08 * d11)
         );
         RoundedShapePipeline.drawRoundedOutline(
            context6, actionButton17.intValue, f5, actionButton17.intValue2, actionButton17.intValue3, i34, ColorMath.withAlpha(i33, 0.35 * d11), ColorMath.withAlpha(i33, 0.35 * d11)
         );
      }
   }

   @Override
   protected boolean accepts(GuiWidget guiWidget5, double d12, double d13) {
      if (!super.accepts(guiWidget5, d12, d13)) {
         return false;
      } else if (this.actionButtons.contains(guiWidget5)) {
         return d13 >= this.clickGuiLayout.navigationTop() && d13 < this.clickGuiLayout.navigationBottom();
      } else {
         return !this.actionButtons2.contains(guiWidget5) && !this.favoriteModuleWidgetByActionButton.containsValue(guiWidget5)
            ? true
            : !this.isColumns()
               && d13 >= this.clickGuiLayout.bodyTop()
               && d13 < this.clickGuiLayout.bottom()
               && d12 >= this.clickGuiLayout.contentX()
               && d12 < this.moduleListRight();
      }
   }

   @Override
   public boolean mouseClicked(Click click3, boolean flag18) {
      if (this.flag7) {
         return true;
      } else {
         this.flag5 = true;
         click3 = this.transformClick(click3);
         this.applyLayout();
         SettingsPanel settingsPanel7 = this.getSettingsPanel();
         GuiWidget guiWidget6 = settingsPanel7 == null ? null : settingsPanel7.getB();
         if (guiWidget6 != null && guiWidget6.keyReleased(click3.button())) {
            return true;
         } else if (click3.button() > 1 && LarpClient.getInstance().guiKey() == KeybindNames.fromMouseButton(click3.button())) {
            this.close();
            return true;
         } else if (settingsPanel7 != null && settingsPanel7.isEditing()) {
            return settingsPanel7.mouseClicked(click3, flag18);
         } else if (WorldMenu.mouseClickedStatic(this, click3.x(), click3.y(), click3.button(), this.clickGuiLayout)) {
            if (settingsPanel7 != null) {
               settingsPanel7.releaseAll();
            }

            return true;
         } else {
            for (ActionButton actionButton18 : this.actionButtons) {
               if (this.accepts(actionButton18, click3.x(), click3.y())) {
                  if (actionButton18.flag4 && this.text.equals("Modules")) {
                     return actionButton18.click(click3.x(), click3.y(), click3.button());
                  }

                  return super.mouseClicked(click3, flag18);
               }
            }

            if (this.inspectorOffset() > 0.2
               && this.actionButton.contains(click3.x(), click3.y())
               && click3.x() < this.clickGuiLayout.moduleInspector(this.doubleValue).right()) {
               return super.mouseClicked(click3, flag18);
            } else {
               int i35 = this.settingsPanel != null
                  ? (this.clickGuiLayout.containsWorkspace(click3.x(), click3.y()) ? 1 : 0)
                  : (
                     this.inspectorOffset() > 0.2
                           && (!this.flag8 || this.clickGuiLayout.columns())
                           && click3.x() >= this.clickGuiLayout.moduleInspectorClipLeft(this.doubleValue)
                           && click3.x() < this.clickGuiLayout.moduleInspector(this.doubleValue).right()
                           && click3.y() >= this.bodyTop()
                           && click3.y() < this.bodyBottom()
                        ? 1
                        : 0
                  );
               if (settingsPanel7 != null && i35 != 0) {
                  if (this.guiWidget != null) {
                     this.guiWidget.reset();
                  }

                  this.guiWidget = this.guiWidget2 = null;
                  return this.flag8 && this.settingsPanel == null ? true : settingsPanel7.mouseClicked(click3, flag18);
               } else {
                  if (settingsPanel7 != null) {
                     settingsPanel7.releaseAll();
                  }

                  return super.mouseClicked(click3, flag18);
               }
            }
         }
      }
   }

   @Override
   public boolean mouseScrolled(double d14, double d15, double d16, double d17) {
      if (this.flag7) {
         return true;
      } else {
         Vector2f vector2f6 = this.toLocal(d14, d15);
         d14 = vector2f6.x;
         d15 = vector2f6.y;
         this.applyLayout();
         SettingsPanel settingsPanel8 = this.getSettingsPanel();
         if ((settingsPanel8 == null || !settingsPanel8.isEditing())
            && this.clickGuiLayout.containsNavigation(d14, d15)
            && d15 >= this.clickGuiLayout.navigationTop()
            && d15 < this.clickGuiLayout.navigationBottom()) {
            this.x -= (int)(d17 * 28.0);
            this.applyLayout();
            return true;
         } else if (settingsPanel8 != null
            && !this.flag8
            && (!this.clickGuiLayout.detachedInspector() || this.inspectorOffset() > 0.2)
            && settingsPanel8.mouseScrolled(d14, d15, d16, d17)) {
            return true;
         } else if (this.text.equals("Modules")
            && !this.isColumns()
            && d14 >= this.clickGuiLayout.contentX()
            && d14 < this.moduleListRight()
            && d15 >= this.clickGuiLayout.bodyTop()
            && d15 < this.clickGuiLayout.bottom()) {
            this.intValue -= (int)(d17 * 27.0);
            this.applyLayout();
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   protected void focusChanged(GuiWidget guiWidget7) {
      if (this.actionButtons.contains(guiWidget7)) {
         if (guiWidget7.x < this.clickGuiLayout.navigationTop()) {
            this.x = this.x - (this.clickGuiLayout.navigationTop() - guiWidget7.x);
         } else if (guiWidget7.x + guiWidget7.intValue3 > this.clickGuiLayout.navigationBottom()) {
            this.x = this.x + (guiWidget7.x + guiWidget7.intValue3 - this.clickGuiLayout.navigationBottom());
         }

         this.applyLayout();
      }

      if (this.actionButtons2.contains(guiWidget7) || this.favoriteModuleWidgetByActionButton.containsValue(guiWidget7)) {
         for (Entry entry : this.favoriteModuleWidgetByActionButton.entrySet()) {
            if (entry.getValue() == guiWidget7) {
               guiWidget7 = (GuiWidget)entry.getKey();
               break;
            }
         }

         if (guiWidget7.x < this.clickGuiLayout.bodyTop()) {
            this.intValue = this.intValue - (this.clickGuiLayout.bodyTop() - guiWidget7.x);
         } else if (guiWidget7.x + guiWidget7.intValue3 > this.clickGuiLayout.bottom()) {
            this.intValue = this.intValue + (guiWidget7.x + guiWidget7.intValue3 - this.clickGuiLayout.bottom());
         }

         this.animatedValue.snapTo(this.intValue);
         this.applyLayout();
      }
   }

   static boolean handleKey(int i36, GuiWidget guiWidget8, GuiWidget guiWidget9, Runnable task) {
      if (i36 != 256) {
         return false;
      } else {
         if (guiWidget8 != null) {
            guiWidget8.key(i36);
         }

         if (guiWidget9 != null && guiWidget9 != guiWidget8) {
            guiWidget9.key(i36);
         }

         task.run();
         return true;
      }
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      if (this.flag7) {
         return true;
      } else {
         SettingsPanel settingsPanel9 = this.getSettingsPanel();
         if (handleKey(keyInput.key(), settingsPanel9 == null ? null : settingsPanel9.getB(), this.guiWidget, this::close)) {
            return true;
         } else if (this.textInputWidget != null
            && this.text.equals("Modules")
            && this.guiWidget == this.textInputWidget
            && (settingsPanel9 == null || !settingsPanel9.isEditing())
            && keyInput.key() == 258
            && (keyInput.modifiers() & 1) == 0
            && this.textInputWidget.acceptSuggestion()) {
            return true;
         } else if (keyInput.key() != 258 || settingsPanel9 != null && settingsPanel9.isEditing()) {
            return settingsPanel9 != null && (settingsPanel9.getB() != null || settingsPanel9.isEditing()) ? settingsPanel9.keyPressed(keyInput) : super.keyPressed(keyInput);
         } else {
            ArrayList list2 = new ArrayList();
            this.guiWidgets.stream().filter(arg3 -> arg3.flag && arg3.flag2).forEach(list2::add);
            if (settingsPanel9 != null && !this.flag8 && (!this.clickGuiLayout.detachedInspector() || this.inspectorOffset() > 0.2)) {
               list2.addAll(settingsPanel9.visibleWidgets());
            }

            GuiWidget guiWidget10 = settingsPanel9 != null && settingsPanel9.getB() != null ? settingsPanel9.getB() : this.guiWidget;
            int i37 = (keyInput.modifiers() & 1) != 0 ? -1 : 1;
            int i38 = guiWidget10 == null ? (i37 > 0 ? -1 : 0) : list2.indexOf(guiWidget10);
            if (this.guiWidget != null) {
               this.guiWidget.reset();
            }

            this.guiWidget = null;
            if (settingsPanel9 != null) {
               settingsPanel9.releaseAll();
            }

            if (!list2.isEmpty()) {
               GuiWidget guiWidget11 = (GuiWidget)list2.get(Math.floorMod(i38 + i37, list2.size()));
               if (this.guiWidgets.contains(guiWidget11)) {
                  this.guiWidget = guiWidget11;
                  guiWidget11.y = guiWidget11.flag3 = true;
                  this.focusChanged(guiWidget11);
               } else {
                  settingsPanel9.focus(guiWidget11);
               }
            }

            return true;
         }
      }
   }

   @Override
   public boolean charTyped(CharInput charInput) {
      if (this.flag7) {
         return true;
      } else {
         SettingsPanel settingsPanel10 = this.getSettingsPanel();
         return settingsPanel10 != null && settingsPanel10.getB() != null ? settingsPanel10.charTyped(charInput) : super.charTyped(charInput);
      }
   }

   @Override
   public boolean mouseDragged(Click click4, double d18, double d19) {
      if (!this.flag7 && !this.flag8) {
         Vector2f vector2f7 = this.toLocal(click4.x(), click4.y());
         Vector2f vector2f8 = this.toLocal(click4.x() - d18, click4.y() - d19);
         click4 = this.transformClick(click4);
         d18 = vector2f7.x - vector2f8.x;
         d19 = vector2f7.y - vector2f8.y;
         SettingsPanel settingsPanel11 = this.getSettingsPanel();
         return settingsPanel11 != null && settingsPanel11.mouseDragged(click4, d18, d19) || super.mouseDragged(click4, d18, d19);
      } else {
         return true;
      }
   }

   @Override
   public boolean mouseReleased(Click click5) {
      this.flag5 = false;
      click5 = this.transformClick(click5);
      if (this.getSettingsPanel() != null) {
         this.getSettingsPanel().mouseReleased(click5);
      }

      return super.mouseReleased(click5);
   }

   @Override
   public void tick() {
      this.suspendPanels();
      if (this.flag && System.nanoTime() >= this.longValue) {
         this.flag = false;
         this.rebuildModuleGrid();
      }

      if (!this.flag7 && this.getSettingsPanel() != null) {
         this.getSettingsPanel().tick();
      }
   }

   void refreshTitle() {
      if (this.guiCategory != GuiCategory.FAVORITES) {
         GuiWorkspace.text = this.guiCategory.name();
      }

      GuiWorkspace.y = new GuiWorkspace.Page(this.text, this.z == null ? "" : this.z.getName(), this.text2, this.intValue, this.moduleSettingsPanel.intValue);
   }

   @Override
   public void removed() {
      if (this.menuPopupController != null && !this.flag7) {
         this.menuPopupController.close();
      }

      if (this.settingsPanel != null) {
         this.settingsPanel.suspend();
      }

      this.moduleSettingsPanel.suspend();
      this.refreshTitle();
      ProfileManager profileManager3 = LarpClient.getInstance().getProfileManager();
      if (this.flag2) {
         this.saveProfile();
      }

      profileManager3.saveRecovery();
      ClientLog.debug("GUI", "ClickGUI closed; atomic preference save queued without blocking input");
   }
}
