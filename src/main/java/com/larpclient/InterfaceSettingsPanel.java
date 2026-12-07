package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.ColorSetting;
import com.larpclient.module.KeybindSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import com.larpclient.update.UpdateRuntime;
import com.larpclient.update.UpdateService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;

final class InterfaceSettingsPanel extends SettingsPanel {
   private String text4 = "Interface";
   private boolean y;
   private boolean flag5;
   private final List<InterfaceSettingsPanel.PanelControls> panelControlss = new ArrayList<>();
   private final AnimatedValue animatedValue4 = new AnimatedValue(0.0);
   private HudRenderer.Widget widget;
   private final Map<ActionButton, HudRenderer.Widget> widgetByActionButton = new LinkedHashMap<>();
   private NumberSetting numberSetting;
   private NumberSetting numberSetting2;
   private NumberSetting numberSetting3;
   private BooleanSetting booleanSetting;
   private ModeSetting modeSetting;

   void setWidget(HudRenderer.Widget widget2) {
      this.widget = widget2;
   }

   InterfaceSettingsPanel() {
      super("Interface");
   }

   boolean isHudPage() {
      return this.text4.equals("HUD");
   }

   void setPage(String text11) {
      this.text4 = text11;
   }

   @Override
   protected void build() {
      this.clear();
      this.panelControlss.clear();
      this.widgetByActionButton.clear();
      this.numberSetting = this.numberSetting2 = this.numberSetting3 = null;
      this.booleanSetting = null;
      this.modeSetting = null;
      this.flag = this.y;
      this.text = this.text4.equals("Interface") ? "GUI Settings" : this.text4;

      for (String text12 : new String[]{"Interface", "HUD", "Account", "Updates"}) {
         this.addToggleButton(text12.equals("Interface") ? "GUI Settings" : text12, this.text4.equals(text12), () -> {
            if (!this.text4.equals(text12)) {
               this.text4 = text12;
               this.intValue = 0;
               this.reveal();
               ClientLog.info("GUI", "Settings switched to {}", text12);
               this.build();
            }
         });
      }

      if (this.y) {
         this.text2 = "Larp Client";
         this.addText("Ready");
         this.addSmallButton("Cancel", () -> {
            this.y = false;
            this.build();
         });
         this.addSmallButton("Continue", () -> {
            this.y = false;
            SessionManager.shutdown();
            this.clickGuiScreen.getClient().setScreen(new ActivationScreen(this.clickGuiScreen));
         }).flag7 = true;
      } else {
         String text13 = this.text4;
         switch (text13) {
            case "Interface":
               this.buildThemePage();
               break;
            case "HUD":
               this.buildHudPage();
               break;
            case "Account":
               this.addText("Minecraft: " + this.clickGuiScreen.getClient().getSession().getUsername());
               this.addText(SessionManager.statusText());
               this.addWidget2(new SectionHeaderWidget("Discord"));
               ProfileManager profileManager = LarpClient.getInstance().getProfileManager();
               BooleanSetting booleanSetting3 = new BooleanSetting("Discord activity", "Show Playing with larpclient.com on Discord", profileManager.getX().flag3);
               booleanSetting3.onChanged(arg -> {
                  if (!profileManager.setUpdateCheck(arg)) {
                     booleanSetting3.setValue(profileManager.getX().flag3);
                  }
               });
               this.addWidget2(new SettingWidget(booleanSetting3));
               this.addText("Requires the Discord desktop app and activity sharing enabled.");
               break;
            case "Updates":
               this.addWidget2(new SectionHeaderWidget("Client updates"));
               ClientPreferences clientPreferences = LarpClient.getInstance().getProfileManager().getX();
               BooleanSetting booleanSetting2 = new BooleanSetting("Automatic checks", "Check signed public release information after startup", clientPreferences.flag2);
               booleanSetting2.onChanged(arg -> {
                  if (!UpdateRuntime.automatic(arg)) {
                     booleanSetting2.setValue(clientPreferences.flag2);
                  }
               });
               this.addWidget2(new SettingWidget(booleanSetting2));
               this.addButton2("View updates / check now", () -> {
                  UpdateService updateService = UpdateRuntime.service();
                  if (updateService != null) {
                     updateService.check();
                  }

                  UpdateRuntime.open(this.clickGuiScreen);
               });
               this.addText("Press Update on a new release and it installs when you close Minecraft. No launcher setup is needed.");
               this.addText("On macOS, or when the client JAR is not directly in your mods folder, use the official downloads page.");
               break;
            default:
               throw new IllegalStateException("Unknown settings section");
         }
      }
   }

   private void applyAndSave(Runnable task) {
      task.run();
      LarpClient.getInstance().getProfileManager().savePreferences();
   }

   private void addRow(String text14, String text15, GuiWidget... var3) {
      InfoRowWidget infoRowWidget = new InfoRowWidget(text14, text15);
      this.addWidget2(infoRowWidget);

      for (GuiWidget guiWidget : var3) {
         this.addWidget2(guiWidget);
      }

      this.panelControlss.add(new InterfaceSettingsPanel.PanelControls(infoRowWidget, List.of(var3)));
   }

   private void buildThemePage() {
      ClientPreferences clientPreferences2 = LarpClient.getInstance().getProfileManager().getX();
      this.addRow("Main color", "Choose the main GUI theme.", new ThemePreviewWidget(() -> clientPreferences2.flag6, arg4 -> this.applyAndSave(() -> clientPreferences2.flag6 = arg4)));
      ColorSetting colorSetting = new ColorSetting("Primary", "Primary theme color", GuiTheme.intValue);
      colorSetting.onChanged(arg2 -> GuiTheme.intValue = arg2);
      ColorSetting colorSetting2 = new ColorSetting("Secondary", "Secondary theme color", GuiTheme.intValue2);
      colorSetting2.onChanged(arg2 -> GuiTheme.intValue2 = arg2);
      ActionButton actionButton = new ActionButton("Reset palette", () -> {
         GuiTheme.intValue = -1381654;
         GuiTheme.intValue2 = -6250336;
         this.build();
      });
      actionButton.flag16 = true;
      BooleanSetting booleanSetting4 = new BooleanSetting("Animation gradient", "Animate the GUI accent between primary and secondary", clientPreferences2.flag7);
      booleanSetting4.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.flag7 = arg4));
      this.addRow("Accent color", "Accent colors of the GUI.", new AccentColorPicker(arg3 -> {
         GuiTheme.intValue = arg3;
         colorSetting.setValue(arg3);
      }), new SettingWidget(colorSetting), new SettingWidget(colorSetting2), new SettingWidget(booleanSetting4), actionButton);
      ModeSetting modeSetting2 = new ModeSetting("Open", "How the GUI appears", clientPreferences2.text3, GuiTransitions.STRINGS.toArray(String[]::new));
      modeSetting2.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.text3 = arg4));
      ModeSetting modeSetting3 = new ModeSetting(
         "Close",
         "How the GUI leaves. Reverse plays the opening backwards; the others break the window apart. Reduced motion always uses Reverse",
         clientPreferences2.text4,
         ClientPreferences.STRINGS.toArray(String[]::new)
      );
      modeSetting3.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.text4 = arg4));
      NumberSetting numberSetting4 = new NumberSetting(
         "Speed", "Opening and closing duration in milliseconds. Breaking effects take about twice as long", clientPreferences2.intValue, 100.0, 1000.0, 10.0
      );
      numberSetting4.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.intValue = arg4.intValue()));
      this.addRow("Animation", "GUI open/close animations.", new SettingWidget(modeSetting2), new SettingWidget(modeSetting3), new SettingWidget(numberSetting4));
      NumberSetting numberSetting5 = new NumberSetting("Opacity", "Window and navigation opacity", clientPreferences2.doubleValue2 * 100.0, 0.0, 100.0, 1.0);
      numberSetting5.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.doubleValue2 = arg4 / 100.0));
      this.addRow("Transparent", "Make your GUI transparent.", new SettingWidget(numberSetting5));
      ModeSetting modeSetting4 = new ModeSetting(
         "Style", "What the GUI draws behind its window. Dim darkens the world without light", clientPreferences2.text5, ClientPreferences.STRINGS2.toArray(String[]::new)
      );
      modeSetting4.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.text5 = arg4));
      NumberSetting numberSetting6 = new NumberSetting(
         "Dim", "How much the backdrop darkens the world, in percent. Not used with None", clientPreferences2.doubleValue4 * 100.0, 0.0, 90.0, 1.0
      );
      numberSetting6.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.doubleValue4 = arg4 / 100.0));
      NumberSetting numberSetting7 = new NumberSetting(
         "Blur",
         "Blur behind the glass while in a world: 0 is none, 2 the usual strength, 4 the heaviest. Needs Blur quality on in the Performance module",
         clientPreferences2.intValue2,
         0.0,
         4.0,
         1.0
      );
      numberSetting7.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.intValue2 = arg4.intValue()));
      ModeSetting modeSetting5 = new ModeSetting(
         "Blur area", "Blur only behind the window, or the whole world while the GUI is open", clientPreferences2.text6, ClientPreferences.STRINGS3.toArray(String[]::new)
      );
      modeSetting5.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.text6 = arg4));
      this.addRow("Backdrop", "Shown behind the GUI.", new SettingWidget(modeSetting4), new SettingWidget(numberSetting6), new SettingWidget(numberSetting7), new ModeCycleWidget(modeSetting5));
      ModeSetting modeSetting6 = new ModeSetting(
         "Cards", "Module cards: Filled, an Outline only, or Flat without a contour", clientPreferences2.text7, ClientPreferences.STRINGS4.toArray(String[]::new)
      );
      modeSetting6.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.text7 = arg4));
      ModeSetting modeSetting7 = new ModeSetting(
         "Enabled cards",
         "How an enabled module stands out: a Glow with an accent wash, only the Tint, an accent Text title, or None",
         clientPreferences2.text8,
         ClientPreferences.STRINGS5.toArray(String[]::new)
      );
      modeSetting7.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.text8 = arg4));
      ModeSetting modeSetting8 = new ModeSetting("Switches", "Pill, Square or Minimal switches", clientPreferences2.text9, ClientPreferences.STRINGS6.toArray(String[]::new));
      modeSetting8.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.text9 = arg4));
      ModeSetting modeSetting9 = new ModeSetting("Sliders", "Pill, Minimal or Classic sliders", clientPreferences2.text10, ClientPreferences.STRINGS7.toArray(String[]::new));
      modeSetting9.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.text10 = arg4));
      NumberSetting numberSetting8 = new NumberSetting(
         "Rounding", "Corner rounding of the window, cards and controls, in percent. 0 gives square corners", clientPreferences2.doubleValue5 * 100.0, 0.0, 200.0, 5.0
      );
      numberSetting8.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.doubleValue5 = arg4 / 100.0));
      BooleanSetting booleanSetting5 = new BooleanSetting("Accent glow", "A soft accent glow breathing around the window", clientPreferences2.flag8);
      booleanSetting5.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.flag8 = arg4));
      BooleanSetting booleanSetting6 = new BooleanSetting("Ripple", "A ripple spreads from the pointer when you click a module card", clientPreferences2.z);
      booleanSetting6.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.z = arg4));
      BooleanSetting booleanSetting7 = new BooleanSetting("Hover lift", "Module cards rise a little under the pointer", clientPreferences2.flag9);
      booleanSetting7.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.flag9 = arg4));
      this.addRow(
         "Style",
         "Look of cards, controls and effects.",
         new SettingWidget(modeSetting6),
         new SettingWidget(modeSetting7),
         new SettingWidget(modeSetting8),
         new SettingWidget(modeSetting9),
         new SettingWidget(numberSetting8),
         new SettingWidget(booleanSetting5),
         new SettingWidget(booleanSetting6),
         new SettingWidget(booleanSetting7)
      );
      NumberSetting numberSetting9 = new NumberSetting("Intensity", "Glow strength", BloomQuality.floatValue, 0.0, 2.0, 0.05);
      numberSetting9.onChanged(arg2 -> BloomQuality.floatValue = arg2.floatValue());
      NumberSetting numberSetting10 = new NumberSetting("Radius", "Halo spread", BloomQuality.floatValue2, 0.5, 3.0, 0.1);
      numberSetting10.onChanged(arg2 -> BloomQuality.floatValue2 = arg2.floatValue());
      this.addRow("Bloom", "Shared world glow.", new SettingWidget(numberSetting9), new SettingWidget(numberSetting10));
      LarpClient larpClient = LarpClient.getInstance();
      KeybindSetting keybindSetting = new KeybindSetting(
         "ClickUI keybind",
         "Open or close ClickUI with a key or a middle or side mouse button. Escape/Delete clears the binding; right click restores Right Shift.",
         344
      );
      keybindSetting.bind(larpClient.guiKey());
      keybindSetting.onChanged(larpClient::setGuiKey);
      NumberSetting numberSetting11 = new NumberSetting(
         "Scale", "ClickUI size in percent. Larger sizes are limited by the window size.", clientPreferences2.doubleValue3 * 100.0, 50.0, 200.0, 5.0
      );
      numberSetting11.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.doubleValue3 = arg4 / 100.0));
      ActionButton actionButton2 = new ActionButton("Reset scale", () -> numberSetting11.setClampedValue(100.0));
      actionButton2.flag16 = true;
      this.addRow("ClickUI", "Shortcut and size of the client interface.", new SettingWidget(keybindSetting), new SettingWidget(numberSetting11), actionButton2);
      BooleanSetting booleanSetting8 = new BooleanSetting("Custom main menu", "Use the client title screen and menu backgrounds instead of vanilla", clientPreferences2.flag5);
      booleanSetting8.onChanged(arg4 -> {
         this.applyAndSave(() -> clientPreferences2.flag5 = arg4);
         ClientLog.info("GUI", "Custom main menu {}", arg4 ? "enabled" : "disabled");
      });
      this.addRow("Main menu", "Client title screen outside worlds.", new SettingWidget(booleanSetting8));
      BooleanSetting booleanSetting9 = new BooleanSetting(
         "Legacy layout",
         "Floating category panels: left click toggles a module, right click drops down its settings. Applies the next time you open the GUI",
         clientPreferences2.y.flag
      );
      booleanSetting9.onChanged(arg4 -> {
         this.applyAndSave(() -> clientPreferences2.y.flag = arg4);
         ClientLog.info("GUI", "Legacy ClickGUI {}", arg4 ? "enabled" : "disabled");
      });
      ColorSetting colorSetting3 = new ColorSetting("Panel color", "Enabled module rows and the menu key outline in the legacy layout", clientPreferences2.y.intValue);
      colorSetting3.onChanged(arg4 -> this.applyAndSave(() -> clientPreferences2.y.intValue = arg4));
      ActionButton actionButton3 = new ActionButton("Reset panel layout", () -> this.applyAndSave(clientPreferences2.y::clear));
      actionButton3.flag16 = true;
      this.addRow("Legacy ClickGUI", "Classic panels with drop-down settings.", new SettingWidget(booleanSetting9), new SettingWidget(colorSetting3), actionButton3);
   }

   private static int blendChannel(int i, int i2) {
      if (i2 != 3) {
         return i % i2;
      } else {
         return switch (i) {
            case 0, 5, 8 -> 0;
            case 1, 4, 6, 9 -> 1;
            default -> 2;
         };
      }
   }

   private static int averageColor(int[] is2) {
      int i3 = 0;

      for (int i4 = 1; i4 < is2.length; i4++) {
         if (is2[i4] < is2[i3]) {
            i3 = i4;
         }
      }

      return i3;
   }

   @Override
   protected boolean layoutCustomContent() {
      if (!this.flag && this.text4.equals("Interface") && !this.panelControlss.isEmpty()) {
         int i5 = this.intValue4 - this.intValue2 - 16;
         int i6 = i5 >= 470 ? 3 : (i5 >= 320 ? 2 : 1);
         int[] is3 = new int[i6];
         int[] is4 = new int[i6];
         if (i6 == 3) {
            is4[0] = (i5 - 16) * 31 / 100;
            is4[1] = (i5 - 16) * 38 / 100;
            is4[2] = i5 - 16 - is4[0] - is4[1];
         } else {
            Arrays.fill(is4, Math.max(1, (i5 - 8 * (i6 - 1)) / i6));
         }

         this.intValue6 = 0;
         int[] is5 = new int[this.panelControlss.size()];

         for (int i7 = 0; i7 < this.panelControlss.size(); i7++) {
            InterfaceSettingsPanel.PanelControls panelControls = this.panelControlss.get(i7);
            int i8 = i6 == 3 ? blendChannel(i7, i6) : averageColor(is3);
            is5[i7] = i8;
            panelControls.panel.intValue3 = 40 + panelControls.controls.stream().mapToInt(arg5 -> arg5.intValue3 + 4).sum();
            is3[i8] += panelControls.panel.intValue3 + 8;
            this.intValue6 = Math.max(this.intValue6, is3[i8] - 8);
         }

         this.intValue = Math.clamp((long)this.intValue, 0, Math.max(0, this.intValue6 - (this.intValue5 - this.intValue3)));
         int i13 = (int)Math.round(this.animatedValue4.value(this.intValue, 150));
         Arrays.fill(is3, 0);

         for (int i14 = 0; i14 < this.panelControlss.size(); i14++) {
            InterfaceSettingsPanel.PanelControls panelControls2 = this.panelControlss.get(i14);
            int i9 = is5[i14];
            int i10 = this.intValue2 + 8;

            for (int i11 = 0; i11 < i9; i11++) {
               i10 += is4[i11] + 8;
            }

            int i15 = this.intValue3 + is3[i9] - i13;
            panelControls2.panel.bounds(i10, i15, is4[i9]);
            int i12 = i15 + 36;

            for (GuiWidget guiWidget2 : panelControls2.controls) {
               guiWidget2.bounds(i10 + 6, i12, Math.max(1, is4[i9] - 12));
               if (guiWidget2 instanceof SettingWidget settingWidget) {
                  settingWidget.layoutModes(this.clickGuiLayout.top() + 12, this.intValue5);
               }

               i12 += guiWidget2.intValue3 + 4;
            }

            is3[i9] += panelControls2.panel.intValue3 + 8;
         }

         return true;
      } else {
         return false;
      }
   }

   private void buildHudPage() {
      this.text = this.widget == null ? "HUD overlays" : "HUD / " + HudRenderer.label(this.widget.text);
      if (this.widget == null) {
         this.addButton2("Open HUD editor", () -> this.clickGuiScreen.openHudEditor());
         this.addText("Use Editor for placement and previews. Chat dragging remains available.");

         for (HudRenderer.Widget widget4 : HudRenderer.WIDGETS) {
            ActionButton actionButton4 = this.addButton2(HudRenderer.label(widget4.text), () -> {
               this.widget = widget4;
               this.intValue = 0;
               this.reveal();
               this.build();
            });
            actionButton4.text2 = HudRenderer.statusOf(widget4);
            actionButton4.flag10 = true;
            actionButton4.intValue3 = 34;
            actionButton4.booleanValue = HudRenderer.isAvailable(widget4);
            actionButton4.z = () -> {
               HudRenderer.setVisible(widget4, !HudRenderer.isAvailable(widget4));
               ClientLog.debug("HUD editor", "{} visibility={}", widget4.text, HudRenderer.isAvailable(widget4));
            };
            this.widgetByActionButton.put(actionButton4, widget4);
         }

         this.addWidget2(new SectionHeaderWidget("Placement guides"));
         BooleanSetting booleanSetting10 = new BooleanSetting("Snap", "Snap to viewport edges and center while dragging", GuiWorkspace.snapshot.snapping());
         booleanSetting10.onChanged(
            arg6 -> GuiWorkspace.snapshot = new GuiWorkspace.Snapshot(
               GuiWorkspace.snapshot.panel(), GuiWorkspace.snapshot.collapsed(), arg6, GuiWorkspace.snapshot.grid()
            )
         );
         this.addWidget2(new SettingWidget(booleanSetting10));
         BooleanSetting booleanSetting11 = new BooleanSetting("8px Grid", "Optional grid; Alt bypasses grid and snapping", GuiWorkspace.snapshot.grid());
         booleanSetting11.onChanged(
            arg6 -> GuiWorkspace.snapshot = new GuiWorkspace.Snapshot(
               GuiWorkspace.snapshot.panel(), GuiWorkspace.snapshot.collapsed(), GuiWorkspace.snapshot.snapping(), arg6
            )
         );
         this.addWidget2(new SettingWidget(booleanSetting11));
      } else {
         HudRenderer.Widget widget3 = this.widget;
         widget3.setSize(this.width, this.height);
         this.addButton2("All HUD overlays", () -> {
            this.widget = null;
            this.intValue = 0;
            this.reveal();
            this.build();
         });
         this.addText(HudRenderer.statusOf(widget3) + ". Visibility restores the required module and content toggle.");
         this.booleanSetting = new BooleanSetting("Visible", "Hide only this overlay; restoring enables its content", HudRenderer.isAvailable(widget3));
         this.booleanSetting.onChanged(arg7 -> {
            if (!this.flag5) {
               HudRenderer.setVisible(widget3, arg7);
            }
         });
         this.numberSetting = new NumberSetting("X", "Layout origin in GUI pixels", widget3.x(this.width), 0.0, this.width, 1.0);
         this.numberSetting2 = new NumberSetting("Y", "Layout origin in GUI pixels", widget3.y(this.height), 0.0, this.height, 1.0);
         this.numberSetting.onChanged(arg7 -> {
            if (!this.flag5) {
               widget3.setPosition(arg7.intValue(), widget3.y(this.height), this.width, this.height);
            }
         });
         this.numberSetting2.onChanged(arg7 -> {
            if (!this.flag5) {
               widget3.setPosition(widget3.x(this.width), arg7.intValue(), this.width, this.height);
            }
         });
         this.numberSetting3 = new NumberSetting("Scale", "Uniform content scale", widget3.scale(), 0.5, 2.5, 0.05);
         this.numberSetting3.onChanged(arg7 -> {
            if (!this.flag5) {
               widget3.setScale(arg7);
            }
         });
         this.modeSetting = new ModeSetting(
            "Alignment",
            "Normalized screen anchor",
            anchorLabel(widget3),
            "Free",
            "Top left",
            "Top center",
            "Top right",
            "Center left",
            "Center",
            "Center right",
            "Bottom left",
            "Bottom center",
            "Bottom right"
         );
         this.modeSetting.onChanged(arg7 -> {
            if (!this.flag5 && !arg7.equals("Free")) {
               int i16 = this.modeSetting.getModes().indexOf(arg7) - 1;
               GuiWorkspace.HUD_POSITION_BY_STRING.put(widget3.text, new GuiWorkspace.HudPosition(i16 % 3 * 0.5, i16 / 3 * 0.5));
            }
         });
         this.addWidget2(new SectionHeaderWidget("Placement"));

         for (Setting setting : List.of(this.booleanSetting, this.numberSetting, this.numberSetting2, this.numberSetting3, this.modeSetting)) {
            this.addWidget2(new SettingWidget(setting));
         }

         List list = HudRenderer.settingsFor(widget3);
         if (!list.isEmpty()) {
            this.addWidget2(new SectionHeaderWidget("Appearance"));
         }

         for (Setting setting2 : (Iterable<Setting>) (Iterable<?>) list) {
            this.addWidget2(new SettingWidget(setting2, true));
         }

         if (widget3.text.equals("crosshair")) {
            this.addButton2("Center crosshair", () -> {
               widget3.resetAll();
               this.build();
            });
         }

         this.addButton2("Reset placement", () -> {
            widget3.clearBounds();
            this.build();
         });
      }
   }

   private static String anchorLabel(HudRenderer.Widget widget5) {
      GuiWorkspace.HudPosition hudPosition = GuiWorkspace.HUD_POSITION_BY_STRING.get(widget5.text);
      if (hudPosition == null) {
         return widget5.text.equals("crosshair") ? "Center" : "Free";
      } else {
         int i17 = (int)Math.round(hudPosition.x() * 2.0);
         int i18 = (int)Math.round(hudPosition.y() * 2.0);
         return Math.abs(hudPosition.x() - i17 * 0.5) < 0.001 && Math.abs(hudPosition.y() - i18 * 0.5) < 0.001
            ? List.of("Top left", "Top center", "Top right", "Center left", "Center", "Center right", "Bottom left", "Bottom center", "Bottom right")
               .get(i18 * 3 + i17)
            : "Free";
      }
   }

   @Override
   protected void renderExtra(DrawContext context, int i19, int i20) {
      for (Entry entry : this.widgetByActionButton.entrySet()) {
         ((ActionButton)entry.getKey()).booleanValue = HudRenderer.isAvailable((HudRenderer.Widget)entry.getValue());
         ((ActionButton)entry.getKey()).text2 = HudRenderer.statusOf((HudRenderer.Widget)entry.getValue());
      }

      if (this.widget != null && this.numberSetting != null) {
         this.flag5 = true;

         try {
            this.numberSetting.setClampedValue((double)this.widget.x(this.width));
            this.numberSetting2.setClampedValue((double)this.widget.y(this.height));
            this.numberSetting3.setClampedValue(this.widget.scale());
            this.booleanSetting.setValue(HudRenderer.isAvailable(this.widget));
            this.modeSetting.setValue(anchorLabel(this.widget));
         } finally {
            this.flag5 = false;
         }
      }
   }

   @Override
   protected void layout() {
      super.layout();
      if (!this.flag) {
         this.intValue4 = this.text4.equals("Interface") ? this.clickGuiLayout.right() : Math.min(this.clickGuiLayout.right(), this.intValue2 + 440);
         this.relayout();
      }
   }

   @Override
   protected void dismissDialog() {
      if (this.y) {
         this.y = false;
         this.build();
      }
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      if (this.y && keyInput.key() == 256) {
         this.dismissDialog();
         return true;
      } else {
         return super.keyPressed(keyInput);
      }
   }

   private record PanelControls(InfoRowWidget panel, List<GuiWidget> controls) {
   }
}
