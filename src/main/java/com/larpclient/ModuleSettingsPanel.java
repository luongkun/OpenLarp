package com.larpclient;

import com.larpclient.module.AutoSell;
import com.larpclient.module.AutoTrap;
import com.larpclient.module.CustomCrosshair;
import com.larpclient.module.FakePay;
import com.larpclient.module.FakeSpawner;
import com.larpclient.module.HUD;
import com.larpclient.module.HitFX;
import com.larpclient.module.HitSounds;
import com.larpclient.module.KeybindSetting;
import com.larpclient.module.KillFX;
import com.larpclient.module.LARP;
import com.larpclient.module.Module;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import com.larpclient.module.SkinChanger;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;

final class ModuleSettingsPanel extends SettingsPanel {
   private Module module;
   private String text4 = "";
   private String text5 = "";
   private String y = "";
   private String text6 = "";
   private ActionButton actionButton2;
   private int intValue10;
   private int intValue11;
   private final Set<String> stringSet = new HashSet<>();
   private final Map<String, ActionButton> actionButtonByString = new HashMap<>();
   private final Map<GuiWidget, BooleanSupplier> booleanSupplierByGuiWidget = new IdentityHashMap<>();
   private String text7;
   private ModuleToggleWidget moduleToggleWidget;

   ModuleSettingsPanel() {
      super("Module");
   }

   void setModule(Module module2) {
      if (this.module instanceof HitSounds hitSounds) {
         hitSounds.stopIfPlaying();
      }

      this.module = module2;
      this.stringSet.clear();
      this.intValue = 0;
      if (module2 instanceof FakePay fakePay) {
         this.text5 = fakePay.balanceText();
      }

      this.y = "";
      this.text6 = "";
      this.build();
   }

   void setLayout(ClickGuiLayout clickGuiLayout2, int i, int i2) {
      this.intValue10 = i;
      this.intValue11 = i2;
      this.resize(clickGuiLayout2);
   }

   @Override
   protected double revealAmount() {
      return 1.0;
   }

   @Override
   protected boolean renderPopupInline() {
      return false;
   }

   @Override
   protected boolean horizontalInput(double d) {
      return d >= this.intValue10 && d < this.intValue11;
   }

   void rebuildKeepingScroll() {
      int i3 = this.intValue;
      this.build();
      this.layout();
      this.intValue = i3;
      this.layout();
   }

   @Override
   protected void build() {
      this.clear();
      this.actionButtonByString.clear();
      this.booleanSupplierByGuiWidget.clear();
      this.actionButton2 = null;
      this.moduleToggleWidget = null;
      if (this.module != null) {
         Module module3 = this.module;
         this.text7 = module3 instanceof SkySelector skySelector ? skySelector.getStyle().getValue() : null;
         this.text = module3.getDisplayName();
         this.moduleToggleWidget = new ModuleToggleWidget("", module3);
         this.guiWidgets.add(this.moduleToggleWidget);
         if (!module3.getDescription().isBlank()) {
            this.addText(module3.getDescription());
         }

         if (module3 instanceof AutoTrap autoTrap) {
            this.addDynamicText(autoTrap::getStatus);
         }

         if (module3 instanceof CustomCrosshair customCrosshair2) {
            this.addWidget2(new ModuleSettingsPanel.GuiWidgetImpl(customCrosshair2));
            ActionButton actionButton = this.addButton2("Clear drawing", customCrosshair2::clearDrawing);
            actionButton.flag16 = true;
            this.booleanSupplierByGuiWidget.put(actionButton, customCrosshair2::isStyle2);
         }

         if (module3 instanceof AutoSell autoSell) {
            this.addDynamicText(autoSell::summary);
            this.addButton2("Choose items to sell", () -> autoSell.openSelection(this.clickGuiScreen, false));
            this.addButton2("Choose excluded items", () -> autoSell.openSelection(this.clickGuiScreen, true));
            this.addButton2("Add held item to selection", () -> {
               try {
                  autoSell.toggleHeld(false);
                  this.text6 = "Held item added.";
               } catch (IllegalArgumentException e2) {
                  this.text6 = e2.getMessage();
               }
            });
            this.addDynamicText(() -> this.text6);
         }

         Iterator it = ControlSettings.sectionsFor(module3).iterator();

         while (true) {
            ControlSettings.Advanced advanced;
            do {
               if (!it.hasNext()) {
                  if (module3 instanceof HUD) {
                     this.addButton2("Open HUD editor", () -> this.clickGuiScreen.openHudEditor());
                  }

                  if (module3 instanceof SkinChanger skinChanger) {
                     this.addButton2("Apply skin", skinChanger::refresh);
                     this.addButton2("Refresh skins", () -> {
                        skinChanger.listSkins();
                        this.build();
                        this.layout();
                     });
                     this.addButton2("Open skins folder", skinChanger::openFolder);
                     this.addDynamicText(() -> "Add a 64x64 or 64x32 PNG to the skins folder, then refresh.");
                  }

                  if (module3 instanceof HitSounds hitSounds2) {
                     this.addButton2("Preview sound", hitSounds2::preview);
                  }

                  if (module3 instanceof LARP lARP) {
                     TextInputWidget textInputWidget2 = new TextInputWidget("Minecraft username", arg -> this.text4 = arg, 16);
                     textInputWidget2.text = this.text4;
                     this.addWidget2(textInputWidget2);
                     this.actionButton2 = new ActionButton("Start larping", () -> {
                        if (!this.text4.trim().matches("[A-Za-z0-9_]{1,16}")) {
                           AppearanceAssets.text = "Enter a Minecraft username";
                        } else {
                           lARP.setEnabled(true);
                           AppearanceAssets.copyFromPlayer(this.text4.trim());
                        }
                     });
                     this.addWidget2(this.actionButton2);
                  }

                  if (!(module3 instanceof SkySelector)) {
                     this.addWidget2(new SectionHeaderWidget("Keybind"));
                     KeybindSetting keybindSetting = new KeybindSetting(
                        module3 instanceof HUD ? "Toggle HUD" : "Keybind",
                        "Press a key, or a middle or side mouse button. Escape/Delete clears the binding",
                        module3.getKeyBind()
                     );
                     keybindSetting.onChanged(module3::setKeyBind);
                     this.addWidget2(new SettingWidget(keybindSetting));
                     if (module3.keybindMode() != null) {
                        this.addWidget2(new SettingWidget(module3.keybindMode()));
                     }
                  }

                  ActionButton actionButton4 = this.addButton2("Reset module settings", () -> {
                     for (Setting e2 : module3.getSettings()) {
                        e2.reset();
                     }

                     if (module3 instanceof FakeSpawner fakeSpawner) {
                        fakeSpawner.resetItems();
                     }

                     if (module3 instanceof FakePay fakePay3) {
                        this.text5 = fakePay3.balanceText();
                     }

                     this.y = "";
                     this.build();
                  });
                  actionButton4.flag16 = true;
                  return;
               }

               advanced = (ControlSettings.Advanced)it.next();

               final ControlSettings.Advanced current = advanced;
               if (!current.collapsed()) {
                  break;
               }

               String text2 = (this.stringSet.contains(current.title()) ? "Hide " : "Show ") + current.title().toLowerCase(Locale.ROOT);
               ActionButton actionButton3 = this.addButton2(text2, () -> {
                  boolean flag = this.actionButtonByString.get(current.title()).flag3;
                  if (!this.stringSet.remove(current.title())) {
                     this.stringSet.add(current.title());
                  }

                  this.build();
                  this.layout();
                  if (flag) {
                     this.focus(this.actionButtonByString.get(current.title()));
                  }
               });
               this.actionButtonByString.put(current.title(), actionButton3);
               this.booleanSupplierByGuiWidget.put(actionButton3, () -> current.settings().stream().anyMatch(Setting::isVisible));
            } while (!this.stringSet.contains(advanced.title()));

            final ControlSettings.Advanced shown = advanced;

            this.addWidget2(new SectionHeaderWidget(shown.title(), () -> shown.settings().stream().anyMatch(Setting::isVisible), advanced.chips()));

            for (Setting setting : advanced.settings()) {
               if (module3 instanceof FakePay fakePay2 && setting == fakePay2.getFakeBalance()) {
                  this.addWidget2(new SectionHeaderWidget("Fake balance"));
                  TextInputWidget textInputWidget = new TextInputWidget("Amount, e.g. 10T, 1B or 61.4", arg -> {
                     this.text5 = arg;
                     this.y = "";
                  }, 40);
                  textInputWidget.text = this.text5;
                  Runnable task = () -> {
                     String flag = fakePay2.setBalance(this.text5);
                     this.y = flag.isEmpty() ? "Balance submitted" : flag;
                  };
                  textInputWidget.onSubmit(task);
                  this.addWidget2(textInputWidget);
                  this.addButton2("Submit", task);
                  this.addDynamicText(() -> fakePay2.statusText() + (this.y.isEmpty() ? "" : "\n" + this.y));
               } else if (!(setting instanceof NumberSetting numberSetting && numberSetting.isRange())) {
                  if (advanced.chips()) {
                     this.addWidget2(SettingWidget.toggleChip(setting));
                  } else {
                     this.addWidget2(new SettingWidget(setting));
                  }

                  if (module3 instanceof HitFX hitFX && setting == hitFX.getPreset()) {
                     this.addDynamicText(hitFX::styleName);
                  }

                  if (module3 instanceof KillFX killFX && setting == killFX.getStyle2()) {
                     this.addDynamicText(killFX::styleName);
                  }
               }
            }
         }
      }
   }

   @Override
   protected boolean componentShown(GuiWidget guiWidget2) {
      BooleanSupplier condition = this.booleanSupplierByGuiWidget.get(guiWidget2);
      return super.componentShown(guiWidget2) && (condition == null || condition.getAsBoolean());
   }

   @Override
   protected int titleX() {
      return this.intValue2 + 12;
   }

   @Override
   protected int titleY() {
      return this.clickGuiLayout.bodyTop() + 6;
   }

   @Override
   protected int bodyTop() {
      return this.clickGuiLayout.bodyTop() + 44;
   }

   @Override
   protected void renderExtra(DrawContext context, int i4, int i5) {
      if (this.moduleToggleWidget != null) {
         this.moduleToggleWidget.render(context, i4, i5);
      }

      GuiTextureDrawing.drawCrispOutline(context, this.intValue2 + 12, this.intValue3 - 5, this.intValue4 - this.intValue2 - 24, false, GuiTheme.intValue26);
   }

   @Override
   protected void layout() {
      if (this.clickGuiLayout != null) {
         this.intValue2 = this.clickGuiLayout.columns() ? this.clickGuiLayout.inspectorX() : this.clickGuiLayout.contentX();
         this.intValue4 = this.clickGuiLayout.right();
         this.intValue3 = this.bodyTop();
         this.intValue5 = this.clickGuiLayout.bottom();
         if (this.moduleToggleWidget != null) {
            this.moduleToggleWidget.bounds(this.intValue2 + 8, this.clickGuiLayout.bodyTop() + 21, Math.max(1, this.intValue4 - this.intValue2 - 20));
            this.moduleToggleWidget.intValue3 = 16;
         }

         this.relayout();
      }
   }

   @Override
   void suspend() {
      if (this.module instanceof HitSounds hitSounds3) {
         hitSounds3.stopIfPlaying();
      }

      super.suspend();
   }

   @Override
   public void close() {
      if (this.module instanceof HitSounds hitSounds4) {
         hitSounds4.stopIfPlaying();
      }

      this.clickGuiScreen.closeSettings();
   }

   @Override
   public void tick() {
      if (this.module instanceof SkySelector skySelector2 && !Objects.equals(this.text7, skySelector2.getStyle().getValue())) {
         int i6 = this.guiWidget != null && this.guiWidget.flag3 ? 1 : 0;
         this.rebuildKeepingScroll();
         if (i6 != 0) {
            this.guiWidgets2.stream().filter(arg2 -> arg2 instanceof SettingWidget).findFirst().ifPresent(this::focus);
         }
      }

      if (this.actionButton2 != null) {
         this.actionButton2.flag2 = !AppearanceAssets.isBusy();
         this.actionButton2.text = this.actionButton2.flag2 ? "Start larping" : "Starting...";
      }
   }

   private static final class GuiWidgetImpl extends GuiWidget {
      private static final int INT_VALUE = 88;
      private static final int INT_VALUE2 = 6;
      private static final int INT_VALUE3 = 14;
      private static final int INT_VALUE4 = 15;
      private static final int INT_VALUE5 = -14999514;
      private static final int INT_VALUE6 = -14275533;
      private static final int INT_VALUE7 = -13880517;
      private static final int INT_VALUE8 = -12958899;
      private final CustomCrosshair customCrosshair;
      private boolean flag4;
      private boolean flag5;
      private int intValue4;
      private int intValue5;

      GuiWidgetImpl(CustomCrosshair customCrosshair3) {
         this.customCrosshair = customCrosshair3;
         this.intValue3 = 88;
      }

      @Override
      public void bounds(int i7, int i8, int i9) {
         super.bounds(i7, i8, i9);
         this.intValue3 = this.customCrosshair.isStyle2() ? 12 + 15 * this.cellSize() + 14 : 88;
         if (!this.customCrosshair.isStyle2()) {
            this.release();
         }
      }

      private int previewSize() {
         return Math.clamp((long)(this.intValue2 / 3), 56, 96);
      }

      private int gridSize() {
         return this.intValue2 - this.previewSize() - 4;
      }

      private int cellSize() {
         return Math.clamp((long)((this.gridSize() - 12) / 15), 3, 10);
      }

      private int gridY() {
         return this.intValue + (this.gridSize() - 15 * this.cellSize()) / 2;
      }

      private int gridX() {
         return this.x + 6;
      }

      private int cellY(double d2) {
         return (int)Math.floor((d2 - this.gridY()) / this.cellSize());
      }

      private int cellX(double d3) {
         return (int)Math.floor((d3 - this.gridX()) / this.cellSize());
      }

      private static boolean isInGrid(int i10, int i11) {
         return i10 >= 0 && i11 >= 0 && i10 < 15 && i11 < 15;
      }

      @Override
      public void render(DrawContext context2, int i12, int i13) {
         if (!this.customCrosshair.isStyle2()) {
            int i26 = this.intValue2 / 2;
            this.render(context2, this.intValue, this.x, i26 - 4, this.intValue3, true);
            this.render(context2, this.intValue + i26, this.x, i26 - 4, this.intValue3, false);
         } else {
            int i14 = this.gridSize();
            int i15 = this.cellSize();
            int i16 = this.gridY();
            int i17 = this.gridX();
            int i18 = i15 >= 5 ? 1 : 0;
            GuiDrawing.fillRounded(context2, this.intValue, this.x, i14, this.intValue3, 5, -14999514);
            CrosshairDrawingCodec crosshairDrawingCodec = this.customCrosshair.getCrosshairDrawingCodec();
            int i19 = this.customCrosshair.opaqueColor();
            byte b = 7;

            for (int i20 = 0; i20 < 15; i20++) {
               for (int i21 = 0; i21 < 15; i21++) {
                  int i22 = i16 + i21 * i15;
                  int i23 = i17 + i20 * i15;
                  if (crosshairDrawingCodec.isFilled(i21, i20)) {
                     GuiTextureDrawing.fill(context2, i22, i23, i15, i15, i19);
                  } else {
                     GuiTextureDrawing.fill(
                        context2,
                        i22,
                        i23,
                        i15 - i18,
                        i15 - i18,
                        i21 == b && i20 == b ? -12958899 : (i21 != b && i20 != b ? -14275533 : -13880517)
                     );
                  }
               }
            }

            int i27 = this.cellY(i12);
            int i28 = this.cellX(i13);
            if (i12 >= 0 && isInGrid(i27, i28)) {
               GuiTextureDrawing.fillAt(context2, i16 + i27 * i15 - 1, i17 + i28 * i15 - 1, i15 + 1, i15 + 1, -1056964609);
            }

            String text3 = TextDrawing.ellipsizeRole("Left click draws, right click erases", Math.max(1, i14 - 12), TextDrawing.Role.HELP);
            TextDrawing.drawRole(context2, text3, this.intValue + 6, i17 + 15 * i15 + 4, -6643287, TextDrawing.Role.HELP);
            int i29 = this.intValue + i14 + 4;
            int i24 = this.previewSize() - 4;
            int i25 = (this.intValue3 - 4) / 2;
            this.render(context2, i29, this.x, i24, i25, true);
            this.render(context2, i29, this.x + i25 + 4, i24, this.intValue3 - i25 - 4, false);
         }
      }

      private void render(DrawContext context3, int i30, int i31, int i32, int i33, boolean flag6) {
         double d4 = Math.min((i32 - 8) / 2.0, i33 / 2.0 - 15.0);
         double d5 = Math.min(1.0, Math.max(1.0, d4) / CustomCrosshair.size());
         GuiDrawing.fillRounded(context3, i30, i31, i32, i33, 5, flag6 ? -14999514 : -2762790);
         TextDrawing.drawRegular(context3, flag6 ? "Dark" : "Light", i30 + 7, i31 + 6, flag6 ? -4472376 : -12433328);
         context3.getMatrices().pushMatrix();

         try {
            context3.getMatrices().translate(i30 + i32 / 2.0F, i31 + i33 / 2.0F + 7.0F);
            context3.getMatrices().scale((float)d5, (float)d5);
            CustomCrosshair.renderPreview(context3, 0, 0);
         } finally {
            context3.getMatrices().popMatrix();
         }
      }

      @Override
      public boolean click(double d6, double d7, int i34) {
         if (this.customCrosshair.isStyle2() && i34 <= 1) {
            int i35 = this.cellY(d6);
            int i36 = this.cellX(d7);
            if (!isInGrid(i35, i36)) {
               return false;
            } else {
               this.flag5 = i34 == 0 && !this.customCrosshair.getCrosshairDrawingCodec().isFilled(i35, i36);
               this.flag4 = true;
               this.intValue4 = i35;
               this.intValue5 = i36;
               this.customCrosshair.toggleCell(i35, i36, this.flag5);
               return true;
            }
         } else {
            return false;
         }
      }

      @Override
      public void drag(double d8, double d9) {
         if (this.flag4 && this.customCrosshair.isStyle2()) {
            int i37 = this.cellY(d8);
            int i38 = this.cellX(d9);
            int i39 = i37 - this.intValue4;
            int i40 = i38 - this.intValue5;
            int i41 = Math.max(Math.abs(i39), Math.abs(i40));

            for (int i42 = 1; i42 <= i41; i42++) {
               int i43 = this.intValue4 + (int)Math.round((double)i39 * i42 / i41);
               int i44 = this.intValue5 + (int)Math.round((double)i40 * i42 / i41);
               if (isInGrid(i43, i44)) {
                  this.customCrosshair.toggleCell(i43, i44, this.flag5);
               }
            }

            this.intValue4 = i37;
            this.intValue5 = i38;
         }
      }

      @Override
      public void release() {
         if (this.flag4) {
            this.flag4 = false;
            ClientLog.info("Crosshair", "Drawing edited: {} cells filled", this.customCrosshair.getCrosshairDrawingCodec().cardinality());
         }
      }
   }
}
