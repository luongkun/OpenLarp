package com.larpclient;

import com.larpclient.module.FakeSpawner;
import com.larpclient.module.HUD;
import com.larpclient.module.KeybindSetting;
import com.larpclient.module.Module;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

public final class ModuleSearchPanel extends GuiPanel {
   static final int INT_VALUE = 8;
   static final int INT_VALUE2 = 6;
   static final int INT_VALUE3 = 20;
   static final int y = 14;
   static final int INT_VALUE4 = 36;
   static final int INT_VALUE5 = 46;
   static final int INT_VALUE6 = 20;
   static final int INT_VALUE7 = 18;
   static final int INT_VALUE8 = 90;
   static final int INT_VALUE9 = 122;
   static final int INT_VALUE10 = 160;
   private static final int INT_VALUE11 = -401337324;
   private static final int z = -16119286;
   private final Screen screen;
   private final List<ModuleSearchPanel.State> states = new ArrayList<>();
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final Matrix3x2f matrix3x2f = new Matrix3x2f();
   private GuiScaleLayout guiScaleLayout;
   private TextInputWidget textInputWidget;
   private ModuleSearchPanel.GuiWidgetImpl2 guiWidgetImpl2;
   private ModuleSearchPanel.GuiWidgetImpl2 guiWidgetImpl22;
   private ModuleSearchPanel.GuiWidgetImpl3 guiWidgetImpl3;
   private String text = "";
   private String text2 = "";
   private int intValue;
   private int intValue2;
   private long longValue;
   private ModuleSearchPanel.State state;
   private int intValue3;
   private int intValue4;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;

   public static Screen open(Screen screen2) {
      return (Screen)(getPanelLayoutCodec().flag ? new ModuleSearchPanel(screen2) : new ClickGuiScreen(screen2));
   }

   public static boolean isGuiScreen(Screen screen3) {
      return screen3 instanceof ClickGuiScreen || screen3 instanceof ModuleSearchPanel;
   }

   private static PanelLayoutCodec getPanelLayoutCodec() {
      return LarpClient.getInstance().getProfileManager().getX().y;
   }

   public ModuleSearchPanel(Screen screen4) {
      super("Larp client");
      this.screen = screen4;
   }

   static int clampOffset(int i, int i2) {
      int i3 = Math.max(1, i2);
      return Math.clamp((long)((i - 16 - (i3 - 1) * 6) / i3), 90, 122);
   }

   static int[] snapPosition(int i4, int i5, int i6) {
      int i7 = Math.max(1, (i6 - 16 + 6) / (i5 + 6));
      return new int[]{8 + i4 % i7 * (i5 + 6), 36 + i4 / i7 * 160};
   }

   static int[] panelBounds(int i8, int i9, int i10, int i11, int i12) {
      return new int[]{Math.clamp((long)i8, 24 - i10, Math.max(24 - i10, i11 - 24)), Math.clamp((long)i9, 0, Math.max(0, i12 - 20))};
   }

   @Override
   protected void init() {
      this.guiScaleLayout = this.getGuiScaleLayout();
      this.matrix3x2f.set(this.guiScaleLayout.transform());
      this.flag = false;
      if (!this.flag2) {
         this.flag2 = true;
         this.animatedValue.snapTo(0.0);
         GuiSounds.play(GuiSounds.Sound.OPEN);
      }

      this.animatedValue.value(1.0, this.accentColor());
      if (this.states.isEmpty()) {
         this.buildPanels();
      }

      this.layoutPanels();
      String text5 = this.textInputWidget == null ? null : this.textInputWidget.text;
      this.textInputWidget = new TextInputWidget("Search modules...", arg -> {
         this.text = arg;

         for (ModuleSearchPanel.State state2 : this.states) {
            state2.openInterface();
            state2.intValue4 = 0;
         }
      }, 64);
      this.textInputWidget.text4 = "search";
      this.textInputWidget.text = text5 == null ? this.text : text5;
      this.guiWidgetImpl2 = new ModuleSearchPanel.GuiWidgetImpl2(() -> "Settings", this::openInterface, true);
      this.guiWidgetImpl22 = new ModuleSearchPanel.GuiWidgetImpl2(() -> "Reset layout", this::resetLayout, true);
      this.guiWidgetImpl3 = new ModuleSearchPanel.GuiWidgetImpl3(this::togglePanels);
      this.layoutSearch();
      ClientLog.debug(
         "GUI", "Legacy ClickGUI opened, {} panels, workspace {}x{}", this.states.size(), this.guiScaleLayout.width(), this.guiScaleLayout.height()
      );
   }

   private GuiScaleLayout getGuiScaleLayout() {
      return GuiScaleLayout.from(this.client.getWindow(), LarpClient.getInstance().getProfileManager().getX().doubleValue3);
   }

   private int accentColor() {
      return LarpClient.getInstance().getProfileManager().getX().intValue;
   }

   private void buildPanels() {
      this.states.clear();

      for (GuiCategory guiCategory2 : GuiCategory.values()) {
         if (guiCategory2 != GuiCategory.FAVORITES) {
            this.states.add(new ModuleSearchPanel.State(guiCategory2));
         }
      }

      this.states.add(new ModuleSearchPanel.State(GuiCategory.FAVORITES));
   }

   private void layoutPanels() {
      ArrayList<ModuleSearchPanel.State> list = new ArrayList<>(this.states);
      list.sort(Comparator.comparingInt(arg2 -> arg2.intValue));
      int i13 = this.getGuiScaleLayout().width();
      int i14 = clampOffset(i13, list.size());

      for (int i15 = 0; i15 < list.size(); i15++) {
         ModuleSearchPanel.State state3 = list.get(i15);
         PanelLayoutCodec.Snapshot snapshot = getPanelLayoutCodec().panel(state3.guiCategory.name());
         int[] is = snapshot == null ? snapPosition(i15, i14, i13) : new int[]{snapshot.x(), snapshot.y()};
         state3.intValue2 = is[0];
         state3.intValue3 = is[1];
         state3.flag = snapshot == null || snapshot.open();
         state3.openInterface();
      }
   }

   private void resetLayout() {
      getPanelLayoutCodec().clear();
      this.layoutPanels();
      this.flag3 = true;
      this.saveProfile();
      GuiSounds.play(GuiSounds.Sound.CLICK);
      ClientLog.info("GUI", "Legacy ClickGUI panel layout reset to the default row");
   }

   private void togglePanels() {
      if (getPanelLayoutCodec().flag) {
         getPanelLayoutCodec().flag = false;
         this.longValue = System.nanoTime();
         this.flag3 = true;
         this.saveProfile();
         GuiSounds.play(GuiSounds.Sound.OFF);
         ClientLog.info("GUI", "Legacy ClickGUI disabled from the footer switch");
      }
   }

   private void openInterface() {
      this.closeInputs();
      this.client.setScreen(ClickGuiScreen.openSettingsPage(this, "Interface"));
   }

   private void openModule(Module module2) {
      this.closeInputs();
      GuiWorkspace.text = GuiCategory.categoryOf(module2).name();
      GuiWorkspace.y = new GuiWorkspace.Page("Modules", module2.getName(), "", 0, 0);
      this.client.setScreen(new ClickGuiScreen(this));
   }

   private void savePanel(ModuleSearchPanel.State state4) {
      try {
         getPanelLayoutCodec().setPanel(state4.guiCategory.name(), new PanelLayoutCodec.Snapshot(state4.intValue2, state4.intValue3, state4.flag));
      } catch (IllegalArgumentException e) {
         ClientLog.warn("GUI", "Legacy panel {} place not saved: {}", state4.guiCategory.name(), e.getMessage());
      }

      this.flag3 = true;
   }

   private void saveProfile() {
      if (this.flag3) {
         LarpClient.getInstance().getProfileManager().savePreferences();
         this.flag3 = false;
      }
   }

   @Override
   public void close() {
      if (!this.flag) {
         this.flag = true;
         this.closeInputs();
         GuiSounds.play(GuiSounds.Sound.CLOSE);
         this.client.setScreen(this.screen);
      }
   }

   @Override
   public void removed() {
      this.closeInputs();
      this.saveProfile();
      LarpClient.getInstance().getProfileManager().saveRecovery();
      ClientLog.debug("GUI", "Legacy ClickGUI closed; preference and profile saves queued");
   }

   @Override
   public void tick() {
      int i16 = this.longValue != 0L && System.nanoTime() - this.longValue < 100000000L ? 1 : 0;
      if (!this.flag && i16 == 0 && !getPanelLayoutCodec().flag) {
         this.flag = true;
         ClientLog.info("GUI", "Legacy ClickGUI turned off; opening the workspace ClickGUI");
         this.client.setScreen(new ClickGuiScreen(this.screen));
      } else {
         for (ModuleSearchPanel.State state5 : this.states) {
            for (ModuleSearchPanel.BindRow bindRow : state5.bindRows) {
               bindRow.layoutPanels();
            }
         }
      }
   }

   private void closeInputs() {
      if (this.guiWidget != null) {
         this.guiWidget.reset();
      }

      this.guiWidget = this.guiWidget2 = null;
   }

   private void layoutSearch() {
      GuiScaleLayout guiScaleLayout2 = this.getGuiScaleLayout();
      if (!guiScaleLayout2.equals(this.guiScaleLayout) && this.state == null && this.guiWidget2 == null) {
         this.guiScaleLayout = guiScaleLayout2;
      }

      int i17 = clampOffset(this.guiScaleLayout.width(), this.states.size());
      this.textInputWidget.bounds(this.guiScaleLayout.width() / 2 - 95, 8, 190);
      this.textInputWidget.intValue3 = 20;
      this.guiWidgetImpl2.bounds(this.textInputWidget.intValue + this.textInputWidget.intValue2 + 6, 8, 58);
      this.guiWidgetImpl2.intValue3 = 20;
      this.guiWidgetImpl22.bounds(this.guiWidgetImpl2.intValue + this.guiWidgetImpl2.intValue2 + 4, 8, 72);
      this.guiWidgetImpl22.intValue3 = 20;
      this.text2 = KeybindNames.nameOf(LarpClient.getInstance().guiKey());
      this.intValue2 = TextDrawing.widthOfFont(this.text2, TextDrawing.Font.SEMIBOLD) + TextDrawing.widthOfFont(" = menu", TextDrawing.Font.SEMIBOLD) + 22;
      int i18 = this.guiWidgetImpl3.listHeight();
      this.intValue = (this.guiScaleLayout.width() - this.intValue2 - 6 - i18) / 2;
      this.guiWidgetImpl3.bounds(this.intValue + this.intValue2 + 6, this.listHeight(), i18);
      this.guiWidgetImpl3.intValue3 = 18;
      this.guiWidgets.clear();
      this.guiWidgets.add(this.textInputWidget);
      this.guiWidgets.add(this.guiWidgetImpl2);
      this.guiWidgets.add(this.guiWidgetImpl22);
      this.guiWidgets.add(this.guiWidgetImpl3);

      for (ModuleSearchPanel.State state6 : this.states) {
         int[] is2 = panelBounds(state6.intValue2, state6.intValue3, state6.y, this.guiScaleLayout.width(), this.guiScaleLayout.height());
         if (state6 != this.state) {
            state6.intValue2 = is2[0];
            state6.intValue3 = is2[1];
         }

         state6.layoutRows(i17, this.guiScaleLayout.height());
         if (state6.hasRows()) {
            for (ModuleSearchPanel.BindRow bindRow2 : state6.bindRows) {
               if (bindRow2.flag) {
                  for (GuiWidget guiWidget3 : bindRow2.y) {
                     if (guiWidget3.flag) {
                        this.guiWidgets.add(guiWidget3);
                     }
                  }
               }
            }
         }
      }
   }

   private Vector2f toLocal(double d, double d2) {
      return new Matrix3x2f(this.matrix3x2f).invert().transformPosition((float)d, (float)d2, new Vector2f());
   }

   @Override
   public void renderBackground(DrawContext context, int i19, int i20, float f) {
      if (this.client.world == null) {
         super.renderBackground(context, i19, i20, f);
      }
   }

   @Override
   public void render(DrawContext context2, int i21, int i22, float f2) {
      long l = DebugProfiler.startTimer();
      this.layoutSearch();
      ClientPreferences clientPreferences = LarpClient.getInstance().getProfileManager().getX();
      double d3 = this.animatedValue.value(this.flag ? 0.0 : 1.0, clientPreferences.intValue);
      this.matrix3x2f
         .set(this.guiScaleLayout.transform())
         .mul(GuiTransitions.transform(clientPreferences.text3, d3, this.guiScaleLayout.width() / 2.0, this.guiScaleLayout.height() / 2.0));
      if (clientPreferences.text3.equals("Slide")) {
         this.matrix3x2f.translate(0.0F, (float)((1.0 - d3) * 8.0));
      }

      Vector2f vector2f = this.toLocal(i21, i22);
      i21 = Math.round(vector2f.x);
      i22 = Math.round(vector2f.y);
      context2.getMatrices().pushMatrix();
      context2.getMatrices().mul(this.matrix3x2f);

      try (GuiScaleScope guiScaleScope = GuiScaleScope.push(d3)) {
         int i23 = getPanelLayoutCodec().intValue;
         this.textInputWidget.render(context2, i21, i22);
         this.guiWidgetImpl2.render(context2, i21, i22);
         this.guiWidgetImpl22.render(context2, i21, i22);
         ModuleSearchPanel.State state7 = this.panelAt(i21, i22);
         this.guiWidgetImpl3.render(context2, state7 == null ? i21 : -1, i22);

         for (ModuleSearchPanel.State state8 : this.states) {
            if (state8.hasRows()) {
               state8.render(context2, state8 == state7 ? i21 : -1, i22, i23);
            }
         }

         if (this.guiWidget instanceof SettingWidget settingWidget && settingWidget.isHovered()) {
            settingWidget.render2(context2, i21, i22);
         }

         String text6 = state7 != null
            ? state7.tooltip(i21, i22)
            : (this.guiWidgetImpl3.contains(i21, i22) ? "Turn off to switch back to the workspace ClickGUI" : null);
         this.drawHint(context2, text6, i23);
      } finally {
         context2.getMatrices().popMatrix();
      }

      DebugProfiler.addSample("Legacy ClickGUI", l);
   }

   private int listHeight() {
      return this.guiScaleLayout.height() - 46 + 20;
   }

   private void drawHint(DrawContext context3, String text7, int i24) {
      String text8 = text7 != null && !text7.isBlank() ? text7 : "Left click toggles · Right click opens settings · Middle click stars · Drag a title to move it";
      text8 = TextDrawing.ellipsize(text8, this.guiScaleLayout.width() - 40);
      int i25 = TextDrawing.width(text8);
      int i26 = this.listHeight();
      TextDrawing.drawRegular(context3, text8, (this.guiScaleLayout.width() - i25) / 2, i26 - 13, GuiTheme.intValue7);
      TextDrawing.Font font = TextDrawing.Font.SEMIBOLD;
      int i27 = this.intValue;
      int i28 = this.intValue2;
      GuiTextureDrawing.fillRounded(context3, i27 - 1, i26 - 1, i28 + 2, 20.0F, 10.0F, i24 | 0xFF000000);
      GuiTextureDrawing.fillRounded(context3, i27, i26, i28, 18.0F, 9.0F, -268106488);
      TextDrawing.drawFont(context3, this.text2, i27 + 11, i26 + 5, ThemePalette.readableAccent(i24, -16448248), font);
      TextDrawing.drawFont(context3, " = menu", i27 + 11 + TextDrawing.widthOfFont(this.text2, font), i26 + 5, -1, font);
   }

   private ModuleSearchPanel.State panelAt(double d4, double d5) {
      for (int i29 = this.states.size() - 1; i29 >= 0; i29--) {
         if (this.states.get(i29).hasRows() && this.states.get(i29).isOverHeader(d4, d5)) {
            return this.states.get(i29);
         }
      }

      return null;
   }

   private void bringToFront(ModuleSearchPanel.State state9) {
      this.states.remove(state9);
      this.states.add(state9);
   }

   @Override
   public boolean mouseClicked(Click click2, boolean flag5) {
      if (this.flag) {
         return true;
      } else {
         Vector2f vector2f2 = this.toLocal(click2.x(), click2.y());
         double d6 = vector2f2.x;
         double d7 = vector2f2.y;
         int i30 = click2.button();
         this.layoutSearch();
         if (this.guiWidget != null && this.guiWidget.keyReleased(i30)) {
            return true;
         } else if (i30 > 1 && LarpClient.getInstance().guiKey() == KeybindNames.fromMouseButton(i30)) {
            this.close();
            return true;
         } else if (this.guiWidget instanceof SettingWidget settingWidget2 && settingWidget2.contains2(d6, d7)) {
            if (settingWidget2.mouseClicked(d6, d7, i30)) {
               this.guiWidget2 = settingWidget2;
            }

            return true;
         } else {
            ModuleSearchPanel.State state10 = this.panelAt(d6, d7);
            if (state10 != null) {
               this.bringToFront(state10);
               return state10.mouseClicked(d6, d7, i30);
            } else {
               for (GuiWidget guiWidget4 : List.of(this.textInputWidget, this.guiWidgetImpl2, this.guiWidgetImpl22, this.guiWidgetImpl3)) {
                  if (guiWidget4.contains(d6, d7)) {
                     this.releaseWidget(guiWidget4);
                     guiWidget4.click(d6, d7, i30);
                     return true;
                  }
               }

               this.closeInputs();
               return false;
            }
         }
      }
   }

   private void releaseWidget(GuiWidget guiWidget5) {
      if (this.guiWidget != null && this.guiWidget != guiWidget5) {
         this.guiWidget.reset();
      }

      this.guiWidget = guiWidget5;
      guiWidget5.y = true;
      guiWidget5.flag3 = false;
   }

   @Override
   public boolean mouseDragged(Click click3, double d8, double d9) {
      if (this.flag) {
         return true;
      } else {
         Vector2f vector2f3 = this.toLocal(click3.x(), click3.y());
         if (this.state != null) {
            int[] is3 = panelBounds(
               Math.round(vector2f3.x) - this.intValue3,
               Math.round(vector2f3.y) - this.intValue4,
               this.state.y,
               this.guiScaleLayout.width(),
               this.guiScaleLayout.height()
            );
            this.state.intValue2 = is3[0];
            this.state.intValue3 = is3[1];
            return true;
         } else if (this.guiWidget2 != null) {
            this.guiWidget2.drag(vector2f3.x, vector2f3.y);
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean mouseReleased(Click click4) {
      if (this.state != null) {
         this.savePanel(this.state);
         this.saveProfile();
         ClientLog.debug("GUI", "Legacy panel {} moved to {}, {}", this.state.guiCategory.text, this.state.intValue2, this.state.intValue3);
         this.state = null;
      }

      if (this.guiWidget2 != null) {
         this.guiWidget2.release();
      }

      this.guiWidget2 = null;
      return true;
   }

   @Override
   public boolean mouseScrolled(double d10, double d11, double d12, double d13) {
      if (this.flag) {
         return true;
      } else {
         Vector2f vector2f4 = this.toLocal(d10, d11);
         if (this.guiWidget instanceof SettingWidget settingWidget3 && settingWidget3.contains2(vector2f4.x, vector2f4.y)) {
            settingWidget3.scroll(d13);
            return true;
         } else {
            ModuleSearchPanel.State state11 = this.panelAt(vector2f4.x, vector2f4.y);
            if (state11 == null) {
               return false;
            } else {
               state11.intValue4 = state11.intValue4 - (int)Math.round(d13 * 20.0);
               this.layoutSearch();
               return true;
            }
         }
      }
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      if (this.flag) {
         return true;
      } else {
         return ClickGuiScreen.handleKey(keyInput.key(), this.guiWidget, null, this::close) ? true : super.keyPressed(keyInput);
      }
   }

   @Override
   public boolean charTyped(CharInput charInput) {
      if (this.flag) {
         return true;
      } else if (super.charTyped(charInput)) {
         return true;
      } else if ((this.guiWidget == null || this.guiWidget == this.textInputWidget) && Character.isLetterOrDigit(charInput.codepoint())) {
         this.releaseWidget(this.textInputWidget);
         return this.textInputWidget.character(charInput.codepoint());
      } else {
         return false;
      }
   }

   @Override
   protected void focusChanged(GuiWidget guiWidget6) {
      for (ModuleSearchPanel.State state12 : this.states) {
         for (ModuleSearchPanel.BindRow bindRow3 : state12.bindRows) {
            if (bindRow3.flag && bindRow3.y.contains(guiWidget6)) {
               if (guiWidget6.x < state12.height()) {
                  state12.intValue4 = state12.intValue4 - (state12.height() - guiWidget6.x);
               } else if (guiWidget6.x + guiWidget6.intValue3 > state12.intValue5) {
                  state12.intValue4 = state12.intValue4 + (guiWidget6.x + guiWidget6.intValue3 - state12.intValue5);
               }

               this.layoutSearch();
               return;
            }
         }
      }
   }

   private final class BindRow {
      final Module module;
      final List<GuiWidget> y = new ArrayList<>();
      final Map<GuiWidget, BooleanSupplier> booleanSupplierByGuiWidget = new IdentityHashMap<>();
      final Set<String> stringSet = new HashSet<>();
      boolean flag;
      int intValue;
      String text;

      BindRow(Module module3) {
         this.module = module3;
      }

      boolean isVisible(GuiWidget guiWidget7) {
         BooleanSupplier condition = this.booleanSupplierByGuiWidget.get(guiWidget7);
         return condition == null || condition.getAsBoolean();
      }

      int listHeight() {
         int i31 = 5;

         for (GuiWidget guiWidget8 : this.y) {
            if (guiWidget8.flag) {
               i31 += guiWidget8.intValue3 + 2;
            }
         }

         return i31;
      }

      void toggleModule(int i32) {
         switch (i32) {
            case 0:
               this.module.toggle();
               GuiSounds.play(this.module.isEnabled() ? GuiSounds.Sound.INSTANCE : GuiSounds.Sound.OFF);
               break;
            case 1:
               this.flag = !this.flag;
               if (this.flag) {
                  this.layoutSearch();
               } else if (this.y.contains(ModuleSearchPanel.this.guiWidget)) {
                  ModuleSearchPanel.this.closeInputs();
               }

               GuiSounds.play(this.flag ? GuiSounds.Sound.SETTINGS_OPEN : GuiSounds.Sound.SETTINGS_CLOSE);
               break;
            case 2:
               ClientPreferences clientPreferences2 = LarpClient.getInstance().getProfileManager().getX();
               clientPreferences2.setSkyFavorite(this.module.getName(), !clientPreferences2.isSkyModule(this.module.getName()));
               LarpClient.getInstance().getProfileManager().savePreferences();

               for (ModuleSearchPanel.State state13 : ModuleSearchPanel.this.states) {
                  state13.openInterface();
               }

               GuiSounds.play(GuiSounds.Sound.CLICK);
         }
      }

      void layoutPanels() {
         if (this.flag && this.module instanceof SkySelector skySelector && !Objects.equals(this.text, skySelector.getStyle().getValue())) {
            this.layoutSearch();
         }
      }

      void layoutSearch() {
         if (this.y.contains(ModuleSearchPanel.this.guiWidget)) {
            ModuleSearchPanel.this.closeInputs();
         }

         this.y.clear();
         this.booleanSupplierByGuiWidget.clear();
         this.text = this.module instanceof SkySelector skySelector2 ? skySelector2.getStyle().getValue() : null;
         List list2 = ControlSettings.sectionsFor(this.module);
         Iterator it2 = list2.iterator();

         while (true) {
            ControlSettings.Advanced advanced;
            BooleanSupplier condition2;
            do {
               if (!it2.hasNext()) {
                  if (!(this.module instanceof SkySelector)) {
                     KeybindSetting keybindSetting = new KeybindSetting(
                        this.module instanceof HUD ? "Toggle HUD" : "Bind",
                        "Press a key, or a middle or side mouse button. Escape/Delete clears the binding",
                        this.module.getKeyBind()
                     );
                     keybindSetting.onChanged(this.module::setKeyBind);
                     this.addWidget(new SettingWidget(keybindSetting), null);
                     if (this.module.keybindMode() != null) {
                        this.addWidget(new SettingWidget(this.module.keybindMode()), null);
                     }
                  }

                  this.addWidget(new ModuleSearchPanel.GuiWidgetImpl2(() -> "Reset settings", () -> {
                     for (Setting setting : this.module.getSettings()) {
                        setting.reset();
                     }

                     if (this.module instanceof FakeSpawner fakeSpawner) {
                        fakeSpawner.resetItems();
                     }

                     this.layoutSearch();
                     GuiSounds.play(GuiSounds.Sound.CLICK);
                  }, false), null);
                  this.addWidget(
                     new ModuleSearchPanel.GuiWidgetImpl2(() -> "Open full editor", () -> ModuleSearchPanel.this.openModule(this.module), false), null
                  );
                  return;
               }

               advanced = (ControlSettings.Advanced)it2.next();
               final ControlSettings.Advanced advancedFinal2 = advanced;
               condition2 = () -> advancedFinal2.settings().stream().anyMatch(Setting::isVisible);
               if (!advancedFinal2.collapsed()) {
                  break;
               }

               String text9 = advanced.title().toLowerCase(Locale.ROOT);
               final ControlSettings.Advanced advancedFinal = advanced;
               ModuleSearchPanel.GuiWidgetImpl2 guiWidgetImpl23 = new ModuleSearchPanel.GuiWidgetImpl2(
                  () -> (this.stringSet.contains(advancedFinal.title()) ? "Hide " : "Show ") + text9, () -> {
                     if (!this.stringSet.remove(advancedFinal.title())) {
                        this.stringSet.add(advancedFinal.title());
                     }

                     this.layoutSearch();
                  }, false
               );
               this.addWidget(guiWidgetImpl23, condition2);
            } while (!this.stringSet.contains(advanced.title()));

            if (list2.size() > 1) {
               this.addWidget(new ModuleSearchPanel.GuiWidgetImpl(advanced.title()), condition2);
            }

            for (Setting setting2 : advanced.settings()) {
               if (!(setting2 instanceof NumberSetting numberSetting && numberSetting.isRange())) {
                  SettingWidget settingWidget4 = new SettingWidget(setting2);
                  this.addWidget(settingWidget4, settingWidget4::isShown);
               }
            }
         }
      }

      private void addWidget(GuiWidget guiWidget9, BooleanSupplier condition3) {
         this.y.add(guiWidget9);
         if (condition3 != null) {
            this.booleanSupplierByGuiWidget.put(guiWidget9, condition3);
         }
      }
   }

   private static final class GuiWidgetImpl extends GuiWidget {
      private final String text;

      GuiWidgetImpl(String text10) {
         this.text = text10;
         this.intValue3 = 12;
      }

      @Override
      public boolean contains(double d14, double d15) {
         return false;
      }

      @Override
      public void render(DrawContext context4, int i33, int i34) {
         if (this.flag) {
            TextDrawing.drawRole(
               context4,
               TextDrawing.ellipsizeRole(this.text.toUpperCase(Locale.ROOT), this.intValue2 - 4, TextDrawing.Role.EYEBROW),
               this.intValue + 2,
               this.x + 2,
               GuiTheme.intValue10,
               TextDrawing.Role.EYEBROW
            );
         }
      }
   }

   private static final class GuiWidgetImpl2 extends GuiWidget {
      private final Supplier<String> stringSupplier;
      private final Runnable runnable;
      private final boolean flag4;

      GuiWidgetImpl2(Supplier<String> supplier, Runnable task, boolean flag6) {
         this.stringSupplier = supplier;
         this.runnable = task;
         this.flag4 = flag6;
         this.intValue3 = 14;
      }

      @Override
      public void render(DrawContext context5, int i35, int i36) {
         if (this.flag) {
            boolean flag7 = this.contains(i35, i36);
            int i37 = this.y && this.flag3 ? 1 : 0;
            if (this.flag4) {
               GuiTextureDrawing.fill(context5, this.intValue - 1, this.x - 1, this.intValue2 + 2, this.intValue3 + 2, -16119286);
               GuiTextureDrawing.fill(context5, this.intValue, this.x, this.intValue2, this.intValue3, flag7 ? -266330076 : -401337324);
            } else if (flag7) {
               GuiTextureDrawing.fill(context5, this.intValue, this.x, this.intValue2, this.intValue3, 419430399);
            }

            if (i37 != 0) {
               GuiTextureDrawing.fillAt(context5, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue6);
            }

            String text11 = TextDrawing.ellipsize(this.stringSupplier.get(), this.intValue2 - 8);
            TextDrawing.drawRegular(
               context5,
               text11,
               this.intValue + (this.intValue2 - TextDrawing.width(text11)) / 2,
               this.x + (this.intValue3 - 8) / 2,
               !flag7 && !this.flag4 ? GuiTheme.intValue7 : -1
            );
         }
      }

      @Override
      public boolean click(double d16, double d17, int i38) {
         if (i38 == 0 && this.contains(d16, d17)) {
            GuiSounds.play(GuiSounds.Sound.CLICK);
            this.runnable.run();
            return false;
         } else {
            return false;
         }
      }

      @Override
      public boolean key(int i39) {
         if (i39 != 257 && i39 != 335 && i39 != 32) {
            return false;
         } else {
            this.runnable.run();
            return true;
         }
      }
   }

   private static final class GuiWidgetImpl3 extends GuiWidget {
      private static final String TEXT = "Legacy";
      private static final int INT_VALUE = 18;
      private static final int INT_VALUE2 = 10;
      private final Runnable runnable;
      private final AnimatedValue animatedValue = new AnimatedValue(1.0);

      GuiWidgetImpl3(Runnable task2) {
         this.runnable = task2;
         this.intValue3 = 18;
      }

      int listHeight() {
         return 11 + TextDrawing.widthOfFont("Legacy", TextDrawing.Font.SEMIBOLD) + 6 + 18 + 8;
      }

      @Override
      public void render(DrawContext context6, int i40, int i41) {
         boolean flag8 = this.contains(i40, i41);
         double d18 = this.animatedValue.value(ModuleSearchPanel.getPanelLayoutCodec().flag ? 1.0 : 0.0, 100);
         GuiTextureDrawing.fillRounded(
            context6, this.intValue - 1, this.x - 1, this.intValue2 + 2, this.intValue3 + 2, this.intValue3 / 2 + 1, flag8 ? -12961216 : -14803422
         );
         GuiTextureDrawing.fillRounded(context6, this.intValue, this.x, this.intValue2, this.intValue3, this.intValue3 / 2, -268106488);
         if (this.y && this.flag3) {
            GuiTextureDrawing.fillAt(context6, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue6);
         }

         TextDrawing.drawFont(context6, "Legacy", this.intValue + 11, this.x + 5, flag8 ? -1 : GuiTheme.intValue7, TextDrawing.Font.SEMIBOLD);
         int i42 = this.intValue + this.intValue2 - 8 - 18;
         int i43 = this.x + (this.intValue3 - 10) / 2;
         int i44 = ModuleSearchPanel.getPanelLayoutCodec().intValue | 0xFF000000;
         GuiTextureDrawing.fillRounded(context6, i42, i43, 18.0F, 10.0F, 5.0F, ColorMath.lerpColor(-13420994, i44, d18));
         int i45 = i42 + 5 + (int)Math.round(8.0 * d18);
         GuiTextureDrawing.fillRect(context6, i45, i43 + 5, 3, -1);
      }

      @Override
      public boolean click(double d19, double d20, int i46) {
         if (i46 == 0 && this.contains(d19, d20)) {
            this.runnable.run();
         }

         return false;
      }

      @Override
      public boolean key(int i47) {
         if (i47 != 257 && i47 != 335 && i47 != 32) {
            return false;
         } else {
            this.runnable.run();
            return true;
         }
      }
   }

   private final class State {
      final GuiCategory guiCategory;
      final Map<Module, ModuleSearchPanel.BindRow> bindRowByModule = new IdentityHashMap<>();
      final List<ModuleSearchPanel.BindRow> bindRows = new ArrayList<>();
      final AnimatedValue z = new AnimatedValue(-1.0);
      final AnimatedValue animatedValue = new AnimatedValue(0.0);
      final AnimatedValue animatedValue2 = new AnimatedValue(0.0);
      final int intValue;
      int intValue2;
      int intValue3;
      int y = 90;
      int intValue4;
      int intValue5;
      int intValue6;
      boolean flag = true;

      State(GuiCategory guiCategory3) {
         this.guiCategory = guiCategory3;
         this.intValue = ModuleSearchPanel.this.states.size();
      }

      void openInterface() {
         this.bindRows.clear();
         List list3 = LarpClient.getInstance().getModuleManager().getModules();
         ClientPreferences clientPreferences3 = LarpClient.getInstance().getProfileManager().getX();

         for (Module module4 : (Iterable<Module>) (Iterable<?>) this.guiCategory.filter(list3, "", clientPreferences3)) {
            if (ModuleSearchPanel.this.text.isBlank() || SkyShaderSettings.matchScore(module4, ModuleSearchPanel.this.text) != Integer.MAX_VALUE) {
               this.bindRows.add(this.bindRowByModule.computeIfAbsent(module4, arg3 -> ModuleSearchPanel.this.new BindRow(arg3)));
            }
         }
      }

      boolean hasRows() {
         return !this.bindRows.isEmpty();
      }

      int height() {
         return this.intValue3 + 20;
      }

      boolean isOverHeader(double d21, double d22) {
         return GuiTextureDrawing.contains(d21, d22, this.intValue2, this.intValue3, this.y, 20 + (this.flag ? this.intValue5 - this.height() : 0));
      }

      void layoutRows(int i48, int i49) {
         boolean flag9 = this.bindRows.stream().anyMatch(arg4 -> arg4.flag);
         int i50 = flag9 ? Math.max(i48, 160) : i48;
         if (this.z.current() < 0.0) {
            this.z.snapTo(i50);
         }

         this.y = (int)Math.round(this.z.value(i50, 200));
         this.intValue6 = 0;

         for (ModuleSearchPanel.BindRow bindRow4 : this.bindRows) {
            for (GuiWidget guiWidget10 : bindRow4.y) {
               guiWidget10.flag = this.flag && bindRow4.flag && bindRow4.isVisible(guiWidget10);
            }

            this.intValue6 = this.intValue6 + 14 + (bindRow4.flag ? bindRow4.listHeight() : 0);
         }

         int i51 = Math.max(14, i49 - 46 - this.height());
         this.intValue5 = this.height() + (this.flag ? Math.min(this.intValue6, i51) : 0);
         this.intValue4 = Math.clamp((long)this.intValue4, 0, Math.max(0, this.intValue6 - (this.intValue5 - this.height())));
         int i52 = this.height() - this.intValue4;

         for (ModuleSearchPanel.BindRow bindRow5 : this.bindRows) {
            bindRow5.intValue = i52;
            i52 += 14;
            if (bindRow5.flag) {
               i52 += 2;

               for (GuiWidget guiWidget11 : bindRow5.y) {
                  if (guiWidget11.flag) {
                     guiWidget11.bounds(this.intValue2 + 4, i52, this.y - 8);
                     if (guiWidget11 instanceof SettingWidget settingWidget5) {
                        settingWidget5.layoutModes(6, ModuleSearchPanel.this.guiScaleLayout.height() - 40);
                     }

                     i52 += guiWidget11.intValue3 + 2;
                  }
               }

               i52 += 3;
            }
         }
      }

      void render(DrawContext context7, int i53, int i54, int i55) {
         int i56 = 20 + this.intValue5 - this.height();
         GuiTextureDrawing.fill(context7, this.intValue2 - 1, this.intValue3 - 1, this.y + 2, i56 + 2, -16119286);
         GuiTextureDrawing.fill(context7, this.intValue2, this.intValue3, this.y, i56, -401337324);
         String text12 = TextDrawing.ellipsizeFont(this.guiCategory.text, (int)((this.y - 10) / 1.2F), TextDrawing.Font.MEDIUM);
         context7.getMatrices().pushMatrix();

         try {
            context7.getMatrices().translate(this.intValue2 + this.y / 2.0F, this.intValue3 + 5);
            context7.getMatrices().scale(1.2F, 1.2F);
            TextDrawing.drawFont(context7, text12, -TextDrawing.widthOfFont(text12, TextDrawing.Font.MEDIUM) / 2, 0, -1, TextDrawing.Font.MEDIUM);
         } finally {
            context7.getMatrices().popMatrix();
         }

         if (this.flag) {
            int i57 = i54 >= this.height() && i54 < this.intValue5 ? 1 : 0;
            ModuleSearchPanel.BindRow bindRow6 = null;
            if (i57 != 0) {
               for (ModuleSearchPanel.BindRow bindRow7 : this.bindRows) {
                  if (GuiTextureDrawing.contains(i53, i54, this.intValue2, bindRow7.intValue, this.y, 14)) {
                     bindRow6 = bindRow7;
                     break;
                  }
               }
            }

            int i61 = this.height() - this.intValue4;
            if (bindRow6 != null) {
               if (this.animatedValue2.current() < 0.05) {
                  this.animatedValue.snapTo(bindRow6.intValue - i61);
               }

               this.animatedValue.value(bindRow6.intValue - i61, 160);
            }

            double d23 = this.animatedValue2.value(bindRow6 == null ? 0.0 : 1.0, 160);
            context7.enableScissor(this.intValue2, this.height(), this.intValue2 + this.y, this.intValue5);

            try {
               ClientPreferences clientPreferences4 = LarpClient.getInstance().getProfileManager().getX();

               for (ModuleSearchPanel.BindRow bindRow8 : this.bindRows) {
                  int i58 = bindRow8.intValue + 14 + (bindRow8.flag ? bindRow8.listHeight() : 0);
                  if (i58 >= this.height() && bindRow8.intValue <= this.intValue5 && bindRow8.module.isEnabled()) {
                     GuiTextureDrawing.fill(context7, this.intValue2, bindRow8.intValue, this.y, 14, i55 | 0xFF000000);
                  }
               }

               if (d23 > 0.01) {
                  GuiTextureDrawing.fill(
                     context7, this.intValue2, i61 + (int)Math.round(this.animatedValue.current()), this.y, 14, ColorMath.fade(419430399, d23)
                  );
               }

               for (ModuleSearchPanel.BindRow bindRow9 : this.bindRows) {
                  int i64 = bindRow9.intValue + 14 + (bindRow9.flag ? bindRow9.listHeight() : 0);
                  if (i64 >= this.height() && bindRow9.intValue <= this.intValue5) {
                     boolean flag10 = bindRow9.module.isEnabled();
                     int i59 = flag10 ? ThemePalette.controlInk(i55 | 0xFF000000) : -1;
                     String text13 = TextDrawing.ellipsize(bindRow9.module.getDisplayName(), this.y - 14);
                     TextDrawing.drawRegular(context7, text13, this.intValue2 + (this.y - TextDrawing.width(text13)) / 2, bindRow9.intValue + 3, i59);
                     if (clientPreferences4.isSkyModule(bindRow9.module.getName()) && this.guiCategory != GuiCategory.FAVORITES) {
                        GuiTextureDrawing.fill(context7, this.intValue2 + 3, bindRow9.intValue + 5, 3, 3, flag10 ? i59 : ColorMath.withAlpha(i55, 0.9));
                     }

                     if (bindRow9.flag) {
                        int i60 = bindRow9.listHeight();
                        GuiTextureDrawing.fill(context7, this.intValue2, bindRow9.intValue + 14, this.y, i60, 1342177280);
                        GuiTextureDrawing.fill(context7, this.intValue2, bindRow9.intValue + 14, 1, i60, i55 | 0xFF000000);

                        for (GuiWidget guiWidget12 : bindRow9.y) {
                           if (guiWidget12.flag) {
                              guiWidget12.render(context7, i57 != 0 ? i53 : -1, i54);
                           }
                        }
                     }
                  }
               }
            } finally {
               context7.disableScissor();
            }

            int i66 = this.intValue5 - this.height();
            if (this.intValue6 > i66 && i66 > 0) {
               int i62 = Math.max(12, i66 * i66 / this.intValue6);
               int i63 = i66 - i62;
               int i65 = this.height() + (int)Math.round(i63 * ((double)this.intValue4 / (this.intValue6 - i66)));
               GuiTextureDrawing.fill(context7, this.intValue2 + this.y - 2, i65, 2, i62, ColorMath.withAlpha(i55, 0.8));
            }
         }
      }

      String tooltip(int i67, int i68) {
         if (i68 < this.height()) {
            return "Drag to move · Right click folds " + this.guiCategory.text;
         } else {
            for (ModuleSearchPanel.BindRow bindRow10 : this.bindRows) {
               if (GuiTextureDrawing.contains(i67, i68, this.intValue2, bindRow10.intValue, this.y, 14)) {
                  String text14 = bindRow10.module.getDescription();
                  return text14.isBlank() ? bindRow10.module.getDisplayName() : text14;
               }

               if (bindRow10.flag) {
                  for (GuiWidget guiWidget13 : bindRow10.y) {
                     if (guiWidget13.flag && guiWidget13.contains(i67, i68)) {
                        return guiWidget13 instanceof SettingWidget settingWidget6 ? settingWidget6.tooltip() : "";
                     }
                  }
               }
            }

            return "";
         }
      }

      boolean mouseClicked(double d24, double d25, int i69) {
         if (d25 < this.height()) {
            if (i69 == 0) {
               ModuleSearchPanel.this.closeInputs();
               ModuleSearchPanel.this.state = this;
               ModuleSearchPanel.this.intValue3 = (int)Math.round(d24) - this.intValue2;
               ModuleSearchPanel.this.intValue4 = (int)Math.round(d25) - this.intValue3;
            } else if (i69 == 1) {
               this.flag = !this.flag;
               ModuleSearchPanel.this.savePanel(this);
               ModuleSearchPanel.this.saveProfile();
               GuiSounds.play(this.flag ? GuiSounds.Sound.SETTINGS_OPEN : GuiSounds.Sound.SETTINGS_CLOSE);
            }

            return true;
         } else if (this.flag && !(d25 >= this.intValue5)) {
            for (ModuleSearchPanel.BindRow bindRow11 : this.bindRows) {
               if (GuiTextureDrawing.contains(d24, d25, this.intValue2, bindRow11.intValue, this.y, 14)) {
                  bindRow11.toggleModule(i69);
                  return true;
               }

               if (bindRow11.flag) {
                  for (GuiWidget guiWidget14 : bindRow11.y) {
                     if (guiWidget14.flag && guiWidget14.contains(d24, d25)) {
                        ModuleSearchPanel.this.releaseWidget(guiWidget14);
                        if (guiWidget14.click(d24, d25, i69)) {
                           ModuleSearchPanel.this.guiWidget2 = guiWidget14;
                        }

                        return true;
                     }
                  }
               }
            }

            ModuleSearchPanel.this.closeInputs();
            return true;
         } else {
            return true;
         }
      }
   }
}
