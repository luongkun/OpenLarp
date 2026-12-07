package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.ModuleManager;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;

public final class HudEditorScreen extends GuiPanel {
   private static final List<String> STRINGS = List.of(
      "Free", "Top left", "Top center", "Top right", "Center left", "Center", "Center right", "Bottom left", "Bottom center", "Bottom right"
   );
   private final Screen screen;
   private WorkspaceSaveStatus workspaceSaveStatus;
   private WorkspaceSaveStatus.Snapshot snapshot;
   private WorkspaceSaveStatus.Section section = WorkspaceSaveStatus.Section.NONE;
   private final List<HudEditorScreen.GuiWidgetImpl> guiWidgetImpls = new ArrayList<>();
   private final List<HudEditorScreen.GuiWidgetImpl> guiWidgetImpls2 = new ArrayList<>();
   private final List<GuiWidget> y = new ArrayList<>();
   private final Set<GuiWidget> guiWidgetSet = Collections.newSetFromMap(new IdentityHashMap<>());
   private final AnimatedValue animatedValue = new AnimatedValue(1.0);
   private final Map<Setting<?>, Object> objectBySetting = new IdentityHashMap<>();
   private TextInputWidget z;
   private HudEditorScreen.GuiWidgetImpl guiWidgetImpl;
   private HudEditorScreen.GuiWidgetImpl guiWidgetImpl2;
   private HudEditorScreen.GuiWidgetImpl guiWidgetImpl3;
   private HudEditorScreen.GuiWidgetImpl guiWidgetImpl4;
   private NumberSetting numberSetting;
   private NumberSetting numberSetting2;
   private NumberSetting numberSetting3;
   private ModeSetting modeSetting;
   private BooleanSetting booleanSetting;
   private BooleanSetting x;
   private boolean flag = true;
   private boolean flag2;
   private boolean flag3;
   private boolean flag4;
   private boolean flag5 = true;
   private boolean flag6;
   private boolean flag7;
   private boolean flag8 = true;
   private double doubleValue;
   private double doubleValue2;
   private int intValue;
   private int intValue2;
   private int intValue3 = -1;
   private int intValue4 = -1;
   private static boolean flag9;
   private String text = "";
   private Object lock;

   public HudEditorScreen(Screen screen2) {
      super("HUD Editor");
      this.screen = screen2;
   }

   public boolean isDirty() {
      return this.flag3;
   }

   private ProfileManager getProfileManager() {
      return LarpClient.getInstance().getProfileManager();
   }

   private boolean isHidden(HudRenderer.Widget widget2) {
      return this.getProfileManager().getX().contains(widget2.text);
   }

   @Override
   protected void init() {
      if (this.workspaceSaveStatus == null) {
         ModuleManager moduleManager = LarpClient.getInstance().getModuleManager();
         List list = Stream.of(moduleManager.getModule("HUD"), moduleManager.getModule("TargetHUD"), moduleManager.getModule("Staff List"), moduleManager.getModule("CustomCrosshair"))
            .filter(Objects::nonNull)
            .toList();
         this.workspaceSaveStatus = new WorkspaceSaveStatus(() -> this.getProfileManager().save(this.getProfileManager().getActive()), this::isHidden, list);
         this.lock = this.client.world;
         this.flag6 = flag9;
         ClientLog.info("HUD editor", "Opened canvas with floating dock, {}x{}; profile {}", this.width, this.height, this.getProfileManager().getActive());
      } else {
         this.workspaceSaveStatus.deselect();
      }

      HudRenderer.clearBounds();
      this.buildPanels();
   }

   private HudEditorScreen.GuiWidgetImpl panelButton(String text3, String text4, Runnable task, BooleanSupplier condition) {
      HudEditorScreen.GuiWidgetImpl guiWidgetImpl5 = new HudEditorScreen.GuiWidgetImpl(text3, text4, task, condition);
      this.guiWidgets.add(guiWidgetImpl5);
      return guiWidgetImpl5;
   }

   private void addSetting(Setting<?> setting, boolean flag10) {
      SettingWidget settingWidget = new SettingWidget(setting, true);
      this.y.add(settingWidget);
      this.guiWidgets.add(settingWidget);
      if (flag10) {
         this.guiWidgetSet.add(settingWidget);
      }
   }

   private void addButton(String text5, Runnable task2, boolean flag11, boolean flag12) {
      ActionButton actionButton = new ActionButton(text5, task2);
      actionButton.flag6 = true;
      actionButton.flag8 = flag12;
      actionButton.intValue3 = 28;
      this.y.add(actionButton);
      this.guiWidgets.add(actionButton);
      if (flag11) {
         this.guiWidgetSet.add(actionButton);
      }
   }

   private void addToggle(String text6, String text7, boolean flag13, Consumer<Boolean> consumer) {
      BooleanSetting booleanSetting2 = new BooleanSetting(text6, text7, flag13);
      booleanSetting2.onChanged(consumer);
      this.addSetting(booleanSetting2, false);
   }

   private void buildPanels() {
      this.clearWidgets();
      this.guiWidgetImpls.clear();
      this.guiWidgetImpls2.clear();
      this.y.clear();
      this.guiWidgetSet.clear();
      this.z = null;
      this.numberSetting = this.numberSetting2 = this.numberSetting3 = null;
      this.modeSetting = null;
      this.booleanSetting = this.x = null;
      this.guiWidgetImpls
         .add(
            this.panelButton(
               "Widgets",
               "panels-top-left",
               () -> this.openSection(WorkspaceSaveStatus.Section.WIDGETS),
               () -> this.section == WorkspaceSaveStatus.Section.WIDGETS
            )
         );
      this.guiWidgetImpl = this.panelButton("Undo (Ctrl+Z)", "rotate-ccw", () -> {
         this.rebuild();
         this.workspaceSaveStatus.redo();
      }, () -> false);
      this.guiWidgetImpl.flag4 = true;
      this.guiWidgetImpls.add(this.guiWidgetImpl);
      this.guiWidgetImpl2 = this.panelButton("Redo (Ctrl+Shift+Z)", "rotate-ccw", () -> {
         this.rebuild();
         this.workspaceSaveStatus.undo();
      }, () -> false);
      this.guiWidgetImpl2.flag4 = this.guiWidgetImpl2.flag5 = true;
      this.guiWidgetImpls.add(this.guiWidgetImpl2);
      HudEditorScreen.GuiWidgetImpl guiWidgetImpl6 = this.panelButton(
         "Editor options", "settings", () -> this.openSection(WorkspaceSaveStatus.Section.OPTIONS), () -> this.section == WorkspaceSaveStatus.Section.OPTIONS
      );
      guiWidgetImpl6.flag4 = true;
      this.guiWidgetImpls.add(guiWidgetImpl6);
      this.guiWidgetImpl3 = this.panelButton("Edit", "paintbrush", () -> {
         if (this.workspaceSaveStatus.getWidget() != null) {
            if (this.section != WorkspaceSaveStatus.Section.STYLE && this.section != WorkspaceSaveStatus.Section.POSITION) {
               this.jumpToWidget(this.workspaceSaveStatus.getWidget());
            } else {
               this.switchSection(WorkspaceSaveStatus.Section.NONE);
            }
         }
      }, () -> this.section == WorkspaceSaveStatus.Section.STYLE || this.section == WorkspaceSaveStatus.Section.POSITION);
      this.guiWidgetImpls.add(this.guiWidgetImpl3);
      HudEditorScreen.GuiWidgetImpl guiWidgetImpl7 = this.panelButton("Done", "", this::close, () -> false);
      guiWidgetImpl7.flag6 = true;
      this.guiWidgetImpls.add(guiWidgetImpl7);
      this.guiWidgetImpl4 = this.panelButton("Save failed. Retry", "rotate-ccw", () -> {
         this.workspaceSaveStatus.commit();
         this.refreshDirty();
      }, () -> false);
      if (this.section != WorkspaceSaveStatus.Section.NONE) {
         HudEditorScreen.GuiWidgetImpl guiWidgetImpl8 = this.panelButton("Close panel", "x", () -> this.switchSection(WorkspaceSaveStatus.Section.NONE), () -> false);
         guiWidgetImpl8.flag4 = true;
         this.guiWidgetImpls2.add(guiWidgetImpl8);
         if (this.section == WorkspaceSaveStatus.Section.WIDGETS) {
            this.z = new TextInputWidget("Search widgets", arg -> {
               this.text = arg;
               this.intValue = 0;
               this.visibleCount();
            }, 80);
            this.z.text = this.text;
            this.guiWidgets.add(this.z);

            for (HudRenderer.Widget widget3 : HudRenderer.WIDGETS) {
               HudEditorScreen.GuiWidgetImpl2 guiWidgetImpl22 = new HudEditorScreen.GuiWidgetImpl2(widget3);
               this.y.add(guiWidgetImpl22);
               this.guiWidgets.add(guiWidgetImpl22);
            }
         } else if (this.section == WorkspaceSaveStatus.Section.OPTIONS) {
            this.addToggle(
               "Snap to guides",
               "Align with screen edges and center",
               GuiWorkspace.snapshot.snapping(),
               arg -> this.workspaceSaveStatus.setOptions(arg, GuiWorkspace.snapshot.grid())
            );
            this.addToggle(
               "Show grid",
               "Show an eight-pixel placement grid",
               GuiWorkspace.snapshot.grid(),
               arg -> this.workspaceSaveStatus.setOptions(GuiWorkspace.snapshot.snapping(), arg)
            );
            BooleanSetting booleanSetting3 = new BooleanSetting("Preview hidden widgets", "Preview without enabling widgets", this.flag2);
            booleanSetting3.visibleWhen(() -> !this.flag3);
            booleanSetting3.onChanged(arg -> this.flag2 = arg);
            SettingWidget settingWidget2 = new SettingWidget(booleanSetting3);
            this.y.add(settingWidget2);
            this.guiWidgets.add(settingWidget2);
            this.addToggle("Use live content", "Show current gameplay content instead of samples", this.flag3, arg -> {
               this.workspaceSaveStatus.deselect();
               this.flag3 = arg;
               HudRenderer.clearBounds();
            });
            this.addButton("Reset layout", () -> {
               this.rebuild();
               this.workspaceSaveStatus.resetAll();
            }, false, true);
         } else if (this.workspaceSaveStatus.getWidget() != null) {
            this.guiWidgetImpls2
               .add(
                  this.panelButton(
                     "Appearance", "", () -> this.switchSection(WorkspaceSaveStatus.Section.STYLE), () -> this.section == WorkspaceSaveStatus.Section.STYLE
                  )
               );
            this.guiWidgetImpls2
               .add(
                  this.panelButton(
                     "Position", "", () -> this.switchSection(WorkspaceSaveStatus.Section.POSITION), () -> this.section == WorkspaceSaveStatus.Section.POSITION
                  )
               );
            HudRenderer.Widget widget4 = this.workspaceSaveStatus.getWidget();
            if (this.section == WorkspaceSaveStatus.Section.STYLE) {
               this.booleanSetting = new BooleanSetting("Show widget", "Keep this widget visible in gameplay", HudRenderer.isAvailable(widget4));
               this.booleanSetting.onChanged(arg2 -> {
                  if (!this.flag4) {
                     HudRenderer.setVisible(widget4, arg2);
                     this.workspaceSaveStatus.markDirty();
                  }
               });
               this.addSetting(this.booleanSetting, false);
               this.openWidgetSettings(widget4);

               for (Setting setting2 : HudRenderer.settingsFor(widget4)) {
                  this.addSetting(setting2, false);
               }
            } else {
               this.x = new BooleanSetting("Lock position", "Prevent moving and resizing this widget", this.isHidden(widget4));
               this.x.onChanged(arg2 -> {
                  if (!this.flag4) {
                     this.setWidgetVisible(widget4, arg2);
                  }
               });
               this.addSetting(this.x, false);
               this.numberSetting = new NumberSetting("X", "Horizontal position in GUI pixels", widget4.x(this.width), 0.0, this.width, 1.0);
               this.numberSetting2 = new NumberSetting("Y", "Vertical position in GUI pixels", widget4.y(this.height), 0.0, this.height, 1.0);
               this.numberSetting.onChanged(arg2 -> {
                  if (!this.flag4 && !this.isHidden(widget4)) {
                     widget4.setPosition(arg2.intValue(), widget4.y(this.height), this.width, this.height);
                  }
               });
               this.numberSetting2.onChanged(arg2 -> {
                  if (!this.flag4 && !this.isHidden(widget4)) {
                     widget4.setPosition(widget4.x(this.width), arg2.intValue(), this.width, this.height);
                  }
               });
               this.addSetting(this.numberSetting, true);
               this.addSetting(this.numberSetting2, true);
               this.openWidgetSettings(widget4);
               this.modeSetting = new ModeSetting("Align", "Align within the full game viewport", anchorLabel(widget4), STRINGS.toArray(String[]::new));
               this.modeSetting.onChanged(arg2 -> {
                  if (!this.flag4 && !this.isHidden(widget4) && !arg2.equals("Free")) {
                     int i = STRINGS.indexOf(arg2) - 1;
                     GuiWorkspace.HUD_POSITION_BY_STRING.put(widget4.text, new GuiWorkspace.HudPosition(i % 3 * 0.5, i / 3 * 0.5));
                  }
               });
               this.addSetting(this.modeSetting, true);
               this.addButton("Reset placement", () -> {
                  this.rebuild();
                  if (!this.isHidden(widget4)) {
                     this.workspaceSaveStatus.edit(widget4::clearBounds);
                  }
               }, true, false);
            }
         }
      }

      this.visibleCount();
   }

   private void openWidgetSettings(HudRenderer.Widget widget5) {
      this.numberSetting3 = new NumberSetting("Size", "Uniform widget scale", widget5.scale(), 0.5, 2.5, 0.01);
      this.numberSetting3.onChanged(arg3 -> {
         if (!this.flag4 && !this.isHidden(widget5)) {
            widget5.setScale(arg3);
         }
      });
      this.addSetting(this.numberSetting3, true);
   }

   private void openSection(WorkspaceSaveStatus.Section section2) {
      this.switchSection(this.section == section2 ? WorkspaceSaveStatus.Section.NONE : section2);
   }

   private void switchSection(WorkspaceSaveStatus.Section section3) {
      this.rebuild();
      this.workspaceSaveStatus.deselect();
      this.flag7 = false;
      this.flag = true;
      if (this.section == WorkspaceSaveStatus.Section.NONE || section3 == WorkspaceSaveStatus.Section.WIDGETS || section3 == WorkspaceSaveStatus.Section.OPTIONS) {
         this.intValue3 = this.intValue4 = -1;
      }

      this.section = section3;
      this.intValue = 0;
      this.animatedValue.snapTo(this.flag8 ? 0.0 : 1.0);
      this.animatedValue.value(1.0, 160);
      this.buildPanels();
   }

   private void jumpToWidget(HudRenderer.Widget widget6) {
      this.rebuild();
      this.workspaceSaveStatus.select(widget6);
      this.focusWidget(widget6);
      HudLayoutMath.Rect rect = HudRenderer.unionBounds(HudRenderer.bounds(), widget6).orElse(widget6.bounds(this.width, this.height));
      this.intValue3 = rect.x() + rect.width() + 14;
      this.intValue4 = rect.y();
      if (this.intValue3 + 260 > this.width - 12) {
         this.intValue3 = Math.max(12, rect.x() - 274);
      }

      this.section = WorkspaceSaveStatus.Section.STYLE;
      this.flag = true;
      this.intValue = 0;
      this.animatedValue.snapTo(this.flag8 ? 0.0 : 1.0);
      this.animatedValue.value(1.0, 160);
      this.buildPanels();
   }

   private void selectWidget(HudRenderer.Widget widget7) {
      this.rebuild();
      this.workspaceSaveStatus.select(widget7);
      this.focusWidget(widget7);
      this.section = WorkspaceSaveStatus.Section.NONE;
      this.intValue = 0;
      this.buildPanels();
   }

   private void focusWidget(HudRenderer.Widget widget8) {
      if (this.flag3 && HudRenderer.unionBounds(HudRenderer.bounds(), widget8).isEmpty()) {
         this.flag3 = false;
      }
   }

   private void setWidgetVisible(HudRenderer.Widget widget9, boolean flag14) {
      this.workspaceSaveStatus.deselect();
      this.getProfileManager().getX().setHudVisible(widget9.text, flag14);
      this.refreshDirty();
   }

   private void refreshDirty() {
      this.flag6 = flag9 = !this.getProfileManager().savePreferencesNow();
   }

   private boolean matchesSearch(HudRenderer.Widget widget10) {
      return this.text.isBlank() || (HudRenderer.label(widget10.text) + " " + widget10.text).toLowerCase(Locale.ROOT).contains(this.text.toLowerCase(Locale.ROOT));
   }

   private boolean isListedWidget(GuiWidget guiWidget3) {
      return !(guiWidget3 instanceof HudEditorScreen.GuiWidgetImpl2 guiWidgetImpl23 && !this.matchesSearch(guiWidgetImpl23.widget));
   }

   private boolean isVisibleWidget(GuiWidget guiWidget4) {
      return !(guiWidget4 instanceof SettingWidget settingWidget3 && !settingWidget3.isShown());
   }

   private void visibleCount() {
      this.flag8 = this.getProfileManager().getX().flag;
      this.intValue2 = this.y.stream().filter(this::isListedWidget).filter(this::isVisibleWidget).mapToInt(arg4 -> arg4.intValue3 + 4).sum();
      this.snapshot = WorkspaceSaveStatus.Snapshot.calculate(
         this.width, this.height, this.section, this.intValue2, this.intValue3, this.intValue4, this.flag, this.workspaceSaveStatus.isSaving() || this.flag6
      );

      for (int i2 = 0; i2 < this.guiWidgetImpls.size(); i2++) {
         HudEditorScreen.GuiWidgetImpl guiWidgetImpl9 = this.guiWidgetImpls.get(i2);
         guiWidgetImpl9.flag = this.snapshot.dock() != null;
         if (guiWidgetImpl9.flag) {
            placeWidget(guiWidgetImpl9, this.snapshot.tools().get(i2));
         }
      }

      this.guiWidgetImpl.flag2 = this.workspaceSaveStatus.canRedo();
      this.guiWidgetImpl2.flag2 = this.workspaceSaveStatus.canUndo();
      this.guiWidgetImpl3.flag2 = this.workspaceSaveStatus.getWidget() != null;
      this.guiWidgetImpl4.flag = this.snapshot.retry() != null;
      if (this.guiWidgetImpl4.flag) {
         placeWidget(this.guiWidgetImpl4, this.snapshot.retry());
      }

      HudLayoutMath.Rect rect2 = this.snapshot.panel();
      HudLayoutMath.Rect rect3 = this.snapshot.body();

      for (HudEditorScreen.GuiWidgetImpl guiWidgetImpl10 : this.guiWidgetImpls2) {
         guiWidgetImpl10.flag = rect2 != null;
      }

      if (rect2 != null && !this.guiWidgetImpls2.isEmpty()) {
         this.guiWidgetImpls2.getFirst().bounds(rect2.x() + rect2.width() - 36, rect2.y() + 9, 26);
         this.guiWidgetImpls2.getFirst().intValue3 = 26;
         if (this.guiWidgetImpls2.size() == 3) {
            int i4 = (rect2.width() - 24) / 2;

            for (int i6 = 1; i6 < 3; i6++) {
               this.guiWidgetImpls2.get(i6).bounds(rect2.x() + 10 + (i6 - 1) * (i4 + 4), rect2.y() + 43, i4);
               this.guiWidgetImpls2.get(i6).intValue3 = 26;
            }
         }
      }

      if (this.z != null) {
         this.z.flag = rect2 != null;
         if (rect2 != null) {
            this.z.bounds(rect2.x() + 10, rect2.y() + 43, rect2.width() - 20);
            this.z.intValue3 = 25;
         }
      }

      int i5 = rect3 == null ? 0 : rect3.height();
      this.intValue = Math.clamp((long)this.intValue, 0, Math.max(0, this.intValue2 - i5));
      int i7 = rect3 == null ? 0 : rect3.y() - this.intValue;

      for (GuiWidget guiWidget5 : this.y) {
         int i3 = this.isListedWidget(guiWidget5) && this.isVisibleWidget(guiWidget5) ? 1 : 0;
         guiWidget5.flag = rect3 != null && i3 != 0 && i7 + guiWidget5.intValue3 > rect3.y() && i7 < rect3.y() + rect3.height();
         guiWidget5.flag2 = !this.guiWidgetSet.contains(guiWidget5) || this.workspaceSaveStatus.getWidget() == null || !this.isHidden(this.workspaceSaveStatus.getWidget());
         if (rect3 != null && i3 != 0) {
            guiWidget5.bounds(rect3.x(), i7, rect3.width());
            if (guiWidget5 instanceof SettingWidget settingWidget4) {
               settingWidget4.layoutModes(rect3.y(), rect3.y() + rect3.height());
            }

            i7 += guiWidget5.intValue3 + 4;
         }
      }

      if (this.guiWidget != null && (!this.guiWidget.flag || !this.guiWidget.flag2)) {
         this.guiWidget.reset();
         this.guiWidget = this.guiWidget2 = null;
         this.flushSettings();
      }
   }

   private static void placeWidget(GuiWidget guiWidget6, HudLayoutMath.Rect rect4) {
      guiWidget6.bounds(rect4.x(), rect4.y(), rect4.width());
      guiWidget6.intValue3 = rect4.height();
   }

   @Override
   protected boolean accepts(GuiWidget guiWidget7, double d, double d2) {
      return this.y.contains(guiWidget7)
         ? guiWidget7.contains(d, d2)
            && this.snapshot.controlContains(new HudLayoutMath.Rect(guiWidget7.intValue, guiWidget7.x, guiWidget7.intValue2, guiWidget7.intValue3), d, d2)
         : guiWidget7.contains(d, d2);
   }

   @Override
   protected void focusChanged(GuiWidget guiWidget8) {
      if (this.y.contains(guiWidget8) && this.snapshot.body() != null) {
         HudLayoutMath.Rect rect5 = this.snapshot.body();
         if (guiWidget8.x < rect5.y()) {
            this.intValue = this.intValue - (rect5.y() - guiWidget8.x);
         }

         if (guiWidget8.x + guiWidget8.intValue3 > rect5.y() + rect5.height()) {
            this.intValue = this.intValue + (guiWidget8.x + guiWidget8.intValue3 - rect5.y() - rect5.height());
         }

         this.visibleCount();
      }
   }

   private static String anchorLabel(HudRenderer.Widget widget11) {
      GuiWorkspace.HudPosition hudPosition = GuiWorkspace.HUD_POSITION_BY_STRING.get(widget11.text);
      if (hudPosition == null) {
         return widget11.text.equals("crosshair") ? "Center" : "Free";
      } else {
         int i8 = (int)Math.round(hudPosition.x() * 2.0);
         int i9 = (int)Math.round(hudPosition.y() * 2.0);
         return i8 >= 0 && i8 <= 2 && i9 >= 0 && i9 <= 2 && Math.abs(hudPosition.x() - i8 * 0.5) < 0.001 && Math.abs(hudPosition.y() - i9 * 0.5) < 0.001
            ? STRINGS.get(i9 * 3 + i8 + 1)
            : "Free";
      }
   }

   private void resetScale() {
      HudRenderer.Widget widget12 = this.workspaceSaveStatus.getWidget();
      if (widget12 != null) {
         this.flag4 = true;

         try {
            if (this.numberSetting != null) {
               this.numberSetting.setClampedValue((double)widget12.x(this.width));
            }

            if (this.numberSetting2 != null) {
               this.numberSetting2.setClampedValue((double)widget12.y(this.height));
            }

            if (this.numberSetting3 != null) {
               this.numberSetting3.setClampedValue(widget12.scale());
            }

            if (this.modeSetting != null) {
               this.modeSetting.setValue(anchorLabel(widget12));
            }

            if (this.booleanSetting != null) {
               this.booleanSetting.setValue(HudRenderer.isAvailable(widget12));
            }

            if (this.x != null) {
               this.x.setValue(this.isHidden(widget12));
            }
         } finally {
            this.flag4 = false;
         }
      }
   }

   private void refreshSelection() {
      this.workspaceSaveStatus.begin();
      if (this.objectBySetting.isEmpty() && this.workspaceSaveStatus.getWidget() != null) {
         for (Setting setting3 : HudRenderer.settingsFor(this.workspaceSaveStatus.getWidget())) {
            this.objectBySetting.put(setting3, setting3.getValue());
         }
      }
   }

   private void flushSettings() {
      if (this.objectBySetting.entrySet().stream().anyMatch(arg5 -> !Objects.equals(arg5.getValue(), arg5.getKey().getValue()))) {
         this.workspaceSaveStatus.markDirty();
      }

      this.objectBySetting.clear();
      this.workspaceSaveStatus.checkpoint();
   }

   private void clearSettings() {
      this.guiWidget = this.guiWidget2 = null;
      this.guiWidgets.clear();
      this.objectBySetting.clear();
      HudRenderer.clearBounds();
      this.section = WorkspaceSaveStatus.Section.NONE;
      this.flag7 = false;
      this.intValue = 0;
   }

   private void rebuild() {
      if (this.workspaceSaveStatus.flush()) {
         this.clearSettings();
      } else {
         if (this.guiWidget != null) {
            this.guiWidget.reset();
         }

         this.guiWidget = this.guiWidget2 = null;
         this.flushSettings();
      }
   }

   private boolean isEditingText() {
      return this.guiWidget instanceof TextInputWidget || this.guiWidget instanceof SettingWidget settingWidget5 && settingWidget5.isFocused();
   }

   @Override
   public boolean mouseClicked(Click click2, boolean flag15) {
      if (this.client.player != null && this.client.world != null) {
         if (this.workspaceSaveStatus.flush()) {
            this.clearSettings();
            this.buildPanels();
         }

         if (this.workspaceSaveStatus.getHudEditorController().isDragging()) {
            return true;
         } else {
            this.visibleCount();

            for (GuiWidget guiWidget9 : this.guiWidgets) {
               if (guiWidget9 instanceof SettingWidget settingWidget6 && settingWidget6.isHovered()) {
                  if (settingWidget6.contains2(click2.x(), click2.y())) {
                     this.refreshSelection();
                     settingWidget6.mouseClicked(click2.x(), click2.y(), click2.button());
                     this.guiWidget2 = settingWidget6;
                     return true;
                  }

                  settingWidget6.release2();
               }
            }

            GuiWidget guiWidget10 = this.guiWidgets.stream().filter(arg7 -> this.accepts(arg7, click2.x(), click2.y())).findFirst().orElse(null);
            if (guiWidget10 != this.guiWidget) {
               this.rebuild();
            }

            if (guiWidget10 != null) {
               this.refreshSelection();
               this.guiWidget = guiWidget10;
               guiWidget10.y = true;
               guiWidget10.flag3 = false;
               if (guiWidget10.click(click2.x(), click2.y(), click2.button())) {
                  if (this.guiWidgets.contains(guiWidget10)) {
                     this.guiWidget2 = guiWidget10;
                  } else {
                     this.guiWidget = this.guiWidget2 = null;
                  }
               }

               if (!(this.guiWidget2 instanceof SettingWidget) && !this.isEditingText()) {
                  this.flushSettings();
               }

               return true;
            } else if (this.snapshot.panelContains(click2.x(), click2.y())) {
               if (click2.button() == 0 && click2.y() < this.snapshot.panel().y() + 39) {
                  this.flag7 = true;
                  this.doubleValue = click2.x() - this.snapshot.panel().x();
                  this.doubleValue2 = click2.y() - this.snapshot.panel().y();
               }

               return true;
            } else if (this.snapshot.dock() != null && this.snapshot.dock().contains(click2.x(), click2.y(), 0)) {
               return true;
            } else {
               if (this.section != WorkspaceSaveStatus.Section.NONE) {
                  this.switchSection(WorkspaceSaveStatus.Section.NONE);
               }

               if (this.snapshot.canvasContains(click2.x(), click2.y())) {
                  HudRenderer.ElementBounds elementBounds = HudLayoutMath.pick(HudRenderer.bounds(), arg6 -> true, HudRenderer.ElementBounds::bounds, click2.x(), click2.y());
                  if (click2.button() == 1) {
                     if (elementBounds == null) {
                        this.switchSection(WorkspaceSaveStatus.Section.WIDGETS);
                     } else {
                        this.jumpToWidget(elementBounds.element());
                     }
                  } else if (click2.button() == 0) {
                     this.refreshSelection();
                     this.workspaceSaveStatus
                        .getHudEditorController()
                        .mouseClicked(click2.x(), click2.y(), 0, this.width, this.height, HudRenderer.bounds(), false);
                  }
               }

               if (!this.workspaceSaveStatus.getHudEditorController().isDragging()) {
                  this.flushSettings();
               }

               return true;
            }
         }
      } else {
         return true;
      }
   }

   @Override
   public boolean mouseDragged(Click click3, double d3, double d4) {
      if (this.workspaceSaveStatus.flush()) {
         this.clearSettings();
         this.buildPanels();
         return true;
      } else if (!this.client.isWindowFocused()) {
         this.commit();
         return true;
      } else if (this.flag7 && this.snapshot.panel() != null) {
         this.intValue3 = Math.max(0, (int)Math.round(click3.x() - this.doubleValue));
         this.intValue4 = Math.max(0, (int)Math.round(click3.y() - this.doubleValue2));
         this.visibleCount();
         return true;
      } else {
         return this.workspaceSaveStatus.getHudEditorController().isDragging()
            ? this.workspaceSaveStatus
               .getHudEditorController()
               .dragTo(click3.x(), click3.y(), click3.button(), this.width, this.height, this.client.isAltPressed(), this.client.isShiftPressed())
            : super.mouseDragged(click3, d3, d4);
      }
   }

   @Override
   public boolean mouseReleased(Click click4) {
      if (this.workspaceSaveStatus.flush()) {
         this.clearSettings();
         this.buildPanels();
         return true;
      } else {
         this.flag7 = false;
         this.workspaceSaveStatus.getHudEditorController().keyPressed(click4.button());
         super.mouseReleased(click4);
         if (!this.isEditingText()) {
            this.flushSettings();
         }

         return true;
      }
   }

   @Override
   public boolean mouseScrolled(double d5, double d6, double d7, double d8) {
      if (this.workspaceSaveStatus.flush()) {
         this.clearSettings();
         this.buildPanels();
         return true;
      } else {
         for (GuiWidget guiWidget11 : this.guiWidgets) {
            if (guiWidget11 instanceof SettingWidget settingWidget7 && settingWidget7.contains2(d5, d6)) {
               settingWidget7.scroll(d8);
               return true;
            }
         }

         if (this.snapshot.panelContains(d5, d6)) {
            this.rebuild();
            this.intValue = this.intValue - (int)Math.round(d8 * 28.0);
            this.visibleCount();
         }

         return true;
      }
   }

   @Override
   public boolean charTyped(CharInput charInput) {
      if (this.workspaceSaveStatus.flush()) {
         this.clearSettings();
         this.buildPanels();
         return true;
      } else {
         return super.charTyped(charInput);
      }
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      if (this.workspaceSaveStatus.flush()) {
         this.clearSettings();
         this.buildPanels();
      }

      int i10 = keyInput.key();
      int i11 = (keyInput.modifiers() & 2) != 0 ? 1 : 0;
      int i12 = (keyInput.modifiers() & 1) != 0 ? 1 : 0;
      if (this.isEditingText()) {
         if (i10 == 258) {
            this.rebuild();
            return super.keyPressed(keyInput);
         } else {
            this.refreshSelection();
            boolean flag17 = super.keyPressed(keyInput);
            if (!this.isEditingText()) {
               this.flushSettings();
            }

            return flag17;
         }
      } else if (i10 == 256) {
         for (GuiWidget guiWidget12 : this.y) {
            if (guiWidget12 instanceof SettingWidget settingWidget8 && settingWidget8.isHovered()) {
               settingWidget8.release2();
               return true;
            }
         }

         if (this.section != WorkspaceSaveStatus.Section.NONE) {
            this.switchSection(WorkspaceSaveStatus.Section.NONE);
         } else {
            this.close();
         }

         return true;
      } else if (i10 == 290) {
         this.rebuild();
         this.workspaceSaveStatus.deselect();
         this.section = WorkspaceSaveStatus.Section.NONE;
         this.flag7 = false;
         this.flag = !this.flag;
         this.buildPanels();
         return true;
      } else if (i11 == 0 || i10 != 90 && i10 != 89) {
         if (i10 == 87 && i11 == 0) {
            this.openSection(WorkspaceSaveStatus.Section.WIDGETS);
            return true;
         } else {
            HudRenderer.Widget widget13 = this.workspaceSaveStatus.getWidget();
            if (i10 == 69 && i11 == 0 && widget13 != null) {
               this.jumpToWidget(widget13);
               return true;
            } else if (this.guiWidget == null && widget13 != null && !this.isHidden(widget13) && i10 >= 262 && i10 <= 265) {
               int i13 = i12 != 0 ? 10 : 1;
               this.workspaceSaveStatus
                  .moveWidget(i10 == 262 ? i13 : (i10 == 263 ? -i13 : 0), i10 == 264 ? i13 : (i10 == 265 ? -i13 : 0), this.width, this.height);
               return true;
            } else if (this.guiWidget == null && (i10 == 261 || i10 == 259) && widget13 != null) {
               this.rebuild();
               this.workspaceSaveStatus.edit(() -> widget13.setHidden(true));
               return true;
            } else {
               this.refreshSelection();
               boolean flag16 = super.keyPressed(keyInput);
               if (!this.isEditingText()) {
                  this.flushSettings();
               }

               return flag16;
            }
         }
      } else {
         this.rebuild();
         if (i10 != 89 && i12 == 0) {
            this.workspaceSaveStatus.redo();
         } else {
            this.workspaceSaveStatus.undo();
         }

         return true;
      }
   }

   private void commit() {
      this.flag7 = false;
      this.rebuild();
      this.workspaceSaveStatus.deselect();
   }

   @Override
   public void tick() {
      if (this.workspaceSaveStatus.flush()) {
         this.clearSettings();
         this.buildPanels();
      }

      if (this.client.world == this.lock && this.client.player != null) {
         boolean flag18 = this.client.isWindowFocused();
         if (!flag18 && this.flag5) {
            this.commit();
         }

         this.flag5 = flag18;
      } else {
         this.close();
      }
   }

   @Override
   public void resize(int i14, int i15) {
      if (this.workspaceSaveStatus != null) {
         this.commit();
      }

      super.resize(i14, i15);
   }

   @Override
   public void close() {
      if (this.workspaceSaveStatus != null) {
         this.rebuild();
         this.workspaceSaveStatus.cancel();
      }

      if (this.flag6) {
         this.refreshDirty();
      }

      if (this.workspaceSaveStatus != null && this.workspaceSaveStatus.isSaving() || this.flag6) {
         NotificationHud.getInstance().push("HUD save failed", "Edits remain in memory. Reopen the editor to retry.", NotificationHud.Severity.WARNING, 6000L);
      }

      this.client.setScreen(this.client.world == this.lock ? this.screen : null);
   }

   @Override
   public void removed() {
      if (this.workspaceSaveStatus != null) {
         this.rebuild();
         this.workspaceSaveStatus.cancel();
      }

      ClientLog.debug("HUD editor", "Released canvas input");
   }

   @Override
   public void renderBackground(DrawContext context, int i16, int i17, float f) {
   }

   @Override
   public void render(DrawContext context2, int i18, int i19, float f2) {
      if (this.workspaceSaveStatus != null && this.client.player != null && this.client.world != null) {
         if (this.workspaceSaveStatus.flush()) {
            this.clearSettings();
            this.buildPanels();
         }

         this.visibleCount();
         if (GuiWorkspace.snapshot.grid() && !this.flag3) {
            for (int i20 = 0; i20 < this.width; i20 += 8) {
               GuiTextureDrawing.fill(context2, i20, 0, 1, this.height, i20 % 40 == 0 ? 318767103 : 117440511);
            }

            for (int i26 = 0; i26 < this.height; i26 += 8) {
               GuiTextureDrawing.fill(context2, 0, i26, this.width, 1, i26 % 40 == 0 ? 318767103 : 117440511);
            }
         }

         HudRenderer.renderPreview(context2, this.workspaceSaveStatus.getWidget(), this.flag2, this.flag3);
         this.drawCanvas(context2, i18, i19);
         this.resetScale();
         ClientPreferences clientPreferences = this.getProfileManager().getX();

         try (GuiTheme.ThemeScope themeScope = GuiTheme.pushWithLook(clientPreferences.flag6, clientPreferences.doubleValue2, clientPreferences.flag7, clientPreferences.getLook())) {
            context2.createNewRootLayer();
            if (this.snapshot.dock() != null) {
               drawSelection(context2, this.snapshot.dock());

               for (HudEditorScreen.GuiWidgetImpl guiWidgetImpl11 : this.guiWidgetImpls) {
                  guiWidgetImpl11.render(context2, i18, i19);
               }

               if (this.guiWidgetImpl4.flag) {
                  this.guiWidgetImpl4.render(context2, i18, i19);
               }

               if (this.snapshot.panel() == null && !this.workspaceSaveStatus.getHudEditorController().isDragging() && !this.guiWidgetImpl4.flag) {
                  String text8 = this.workspaceSaveStatus.getWidget() == null ? "HUD editor" : HudRenderer.label(this.workspaceSaveStatus.getWidget().text);
                  String text9 = this.workspaceSaveStatus.getWidget() == null
                     ? "Drag to move  /  Right-click to edit"
                     : "Right-click to edit  /  Arrows to nudge";
                  int i21 = TextDrawing.widthOfRole(text8, TextDrawing.Role.MODULE);
                  int i22 = TextDrawing.widthOfRole(text9, TextDrawing.Role.HELP);
                  int i23 = Math.min(this.width - 24, i21 + i22 + 28);
                  int i24 = (this.width - i23) / 2;
                  int i25 = this.snapshot.dock().y() - 28;
                  GuiDrawing.fillRounded(context2, i24, i25, i23, 21, 8, GuiTheme.overlayColor());
                  TextDrawing.drawRole(context2, text8, i24 + 9, i25 + 6, GuiTheme.intValue6, TextDrawing.Role.MODULE);
                  if (i21 + i22 + 28 <= i23) {
                     TextDrawing.drawRole(context2, text9, i24 + i21 + 19, i25 + 7, GuiTheme.intValue7, TextDrawing.Role.HELP);
                  }
               }
            }

            this.drawPanel(context2, i18, i19);

            for (GuiWidget guiWidget13 : this.y) {
               if (guiWidget13 instanceof SettingWidget settingWidget10 && settingWidget10.isHovered() && guiWidget13.flag) {
                  settingWidget10.render2(context2, i18, i19);
               }
            }

            if (this.guiWidgets.stream().noneMatch(arg8 -> arg8 instanceof SettingWidget settingWidget9 && settingWidget9.isHovered())) {
               for (HudEditorScreen.GuiWidgetImpl guiWidgetImpl12 : this.guiWidgetImpls) {
                  if (guiWidgetImpl12.flag && (guiWidgetImpl12.contains(i18, i19) || guiWidgetImpl12.y && guiWidgetImpl12.flag3)) {
                     guiWidgetImpl12.render(context2);
                  }
               }
            }
         }
      }
   }

   private static void drawSelection(DrawContext context3, HudLayoutMath.Rect rect6) {
      GuiDrawing.drawSunkenColor(context3, rect6.x(), rect6.y(), rect6.width(), rect6.height(), 10);
      GuiDrawing.drawSurface(context3, rect6.x(), rect6.y(), rect6.width(), rect6.height(), 10, GuiTheme.overlayColor(), 0.75);
   }

   private void drawPanel(DrawContext context4, int i27, int i28) {
      HudLayoutMath.Rect rect7 = this.snapshot.panel();
      HudLayoutMath.Rect rect8 = this.snapshot.body();
      if (rect7 != null) {
         if (!this.flag8) {
            this.animatedValue.snapTo(1.0);
         }

         try (GuiScaleScope guiScaleScope = GuiScaleScope.push(this.animatedValue.current())) {
            drawSelection(context4, rect7);
            String text10 = this.section == WorkspaceSaveStatus.Section.WIDGETS
               ? "Widgets"
               : (this.section == WorkspaceSaveStatus.Section.OPTIONS ? "Editor options" : HudRenderer.label(this.workspaceSaveStatus.getWidget().text));
            if (this.section == WorkspaceSaveStatus.Section.STYLE || this.section == WorkspaceSaveStatus.Section.POSITION) {
               GuiIcons.drawIcon(
                  context4, GuiIcons.icon(GuiIcons.hudIcon(this.workspaceSaveStatus.getWidget().text)), rect7.x() + 13, rect7.y() + 15, 13, GuiTheme.intValue7
               );
            }

            int i29 = rect7.x() + (this.section != WorkspaceSaveStatus.Section.STYLE && this.section != WorkspaceSaveStatus.Section.POSITION ? 14 : 34);
            TextDrawing.drawRole(
               context4, TextDrawing.ellipsize(text10, rect7.x() + rect7.width() - i29 - 42), i29, rect7.y() + 16, GuiTheme.intValue6, TextDrawing.Role.MODULE
            );

            for (HudEditorScreen.GuiWidgetImpl guiWidgetImpl13 : this.guiWidgetImpls2) {
               guiWidgetImpl13.render(context4, i27, i28);
            }

            if (this.z != null) {
               this.z.render(context4, i27, i28);
            }

            context4.enableScissor(rect8.x(), rect8.y(), rect8.x() + rect8.width(), rect8.y() + rect8.height());

            try {
               for (GuiWidget guiWidget14 : this.y) {
                  if (guiWidget14.flag) {
                     guiWidget14.render(context4, rect8.contains(i27, i28, 0) ? i27 : -100, i28);
                  }
               }

               if (this.section == WorkspaceSaveStatus.Section.WIDGETS && this.y.stream().noneMatch(this::isListedWidget)) {
                  TextDrawing.drawRole(context4, "No matching widgets", rect8.x() + 6, rect8.y() + 10, GuiTheme.intValue7, TextDrawing.Role.BODY);
               }
            } finally {
               context4.disableScissor();
            }

            GuiDrawing.drawAccentBar(context4, rect7.x() + rect7.width() - 5, rect8.y(), rect8.height(), this.intValue2, this.intValue);
         }
      }
   }

   private void drawCanvas(DrawContext context5, int i30, int i31) {
      List<HudRenderer.ElementBounds> list2 = HudRenderer.bounds();
      HudRenderer.ElementBounds elementBounds2 = this.snapshot.canvasContains(i30, i31)
         ? HudLayoutMath.pick(list2, arg9 -> true, HudRenderer.ElementBounds::bounds, i30, i31)
         : null;
      if (elementBounds2 != null && elementBounds2.element() != this.workspaceSaveStatus.getWidget()) {
         drawOutline(context5, elementBounds2.bounds(), -2137614688);
      }

      HudRenderer.Widget widget14 = this.workspaceSaveStatus.getWidget();
      HudRenderer.unionBounds(list2, widget14).ifPresent(arg10 -> {
         drawOutline(context5, arg10, ColorMath.withAlpha(GuiTheme.intValue, 0.85));
         if (!this.isHidden(widget14)) {
            HudLayoutMath.Rect rect9 = HudLayoutMath.clampRect(arg10, this.width, this.height);
            GuiDrawing.fillRounded(context5, rect9.x() - 1, rect9.y() - 1, rect9.width() + 2, rect9.height() + 2, 3, -1072096999);
            GuiDrawing.fillRounded(context5, rect9.x() + 1, rect9.y() + 1, rect9.width() - 2, rect9.height() - 2, 2, GuiTheme.intValue);
         }

         if (this.workspaceSaveStatus.getHudEditorController().isDragging()) {
            String text11 = widget14.x(this.width) + ", " + widget14.y(this.height);
            int i34 = TextDrawing.widthOfRole(text11, TextDrawing.Role.HELP) + 12;
            int i35 = HudLayoutMath.clampOffset(arg10.x(), i34, this.width);
            int i36 = Math.max(2, arg10.y() - 20);
            GuiDrawing.fillRounded(context5, i35, i36, i34, 16, 5, -552003303);
            TextDrawing.drawRole(context5, text11, i35 + 6, i36 + 4, -1381654, TextDrawing.Role.HELP);
         }
      });
      if (this.workspaceSaveStatus.getHudEditorController().isDragging()) {
         int i32 = this.workspaceSaveStatus.getHudEditorController().getY();
         int i33 = this.workspaceSaveStatus.getHudEditorController().getSnapThreshold();
         if (i32 >= 0) {
            GuiTextureDrawing.fill(context5, Math.min(this.width - 1, i32), 0, 1, this.height, ColorMath.withAlpha(GuiTheme.intValue, 0.45));
         }

         if (i33 >= 0) {
            GuiTextureDrawing.fill(context5, 0, Math.min(this.height - 1, i33), this.width, 1, ColorMath.withAlpha(GuiTheme.intValue, 0.45));
         }
      }
   }

   private static void drawOutline(DrawContext context6, HudLayoutMath.Rect rect10, int i37) {
      GuiTextureDrawing.fillAt(context6, rect10.x() - 1, rect10.y() - 1, rect10.width() + 2, rect10.height() + 2, i37);
   }

   private final class GuiWidgetImpl extends GuiWidget {
      final String text;
      final String text2;
      final Runnable runnable;
      final BooleanSupplier booleanSupplier;
      final AnimatedValue animatedValue = new AnimatedValue(0.0);
      boolean flag4;
      boolean flag5;
      boolean flag6;

      GuiWidgetImpl(String text12, String text13, Runnable task3, BooleanSupplier condition2) {
         this.text = text12;
         this.text2 = text13;
         this.runnable = task3;
         this.booleanSupplier = condition2;
      }

      @Override
      public void render(DrawContext context7, int i38, int i39) {
         if (this.flag) {
            boolean flag19 = this.booleanSupplier.getAsBoolean();
            int i40 = this.contains(i38, i39) || this.y && this.flag3 ? 1 : 0;
            if (!HudEditorScreen.this.flag8) {
               this.animatedValue.snapTo(i40 != 0 ? 1.0 : 0.0);
            }

            double d9 = this.animatedValue.value(i40 != 0 ? 1.0 : 0.0, 160);
            int i41 = this.flag6 ? GuiTheme.intValue13 : (this.flag2 ? GuiTheme.intValue6 : GuiTheme.intValue10);
            if (this.flag6 || flag19 || d9 > 0.001) {
               GuiDrawing.fillRounded(
                  context7,
                  this.intValue,
                  this.x,
                  this.intValue2,
                  this.intValue3,
                  7,
                  this.flag6
                     ? ColorMath.lerpColor(GuiTheme.intValue6, GuiTheme.intValue7, d9 * 0.12)
                     : ColorMath.lerpColor(GuiTheme.intValue13, GuiTheme.y, flag19 ? 1.0 : d9)
               );
            }

            byte b = 13;
            int i42 = this.flag4 ? 0 : TextDrawing.width(this.text);
            int i43 = i42 + (this.text2.isEmpty() ? 0 : b + (i42 == 0 ? 0 : 6));
            int i44 = this.intValue + Math.max(5, (this.intValue2 - i43) / 2);
            if (!this.text2.isEmpty()) {
               context7.getMatrices().pushMatrix();

               try {
                  if (this.flag5) {
                     context7.getMatrices().translate(i44 * 2 + b, 0.0F);
                     context7.getMatrices().scale(-1.0F, 1.0F);
                  }

                  GuiIcons.drawIcon(
                     context7,
                     GuiIcons.icon(this.text2),
                     this.flag4 ? this.intValue + (this.intValue2 - b) / 2 : i44,
                     this.x + (this.intValue3 - b) / 2,
                     b,
                     i41
                  );
               } finally {
                  context7.getMatrices().popMatrix();
               }
            }

            if (!this.flag4) {
               TextDrawing.drawRegular(
                  context7,
                  TextDrawing.ellipsize(this.text, this.intValue2 - (this.text2.isEmpty() ? 12 : 27)),
                  i44 + (this.text2.isEmpty() ? 0 : b + 6),
                  this.x + (this.intValue3 - 9) / 2,
                  i41
               );
            }

            if (this.y && this.flag3) {
               GuiDrawing.drawButton(context7, this.intValue, this.x, this.intValue2, this.intValue3, 7);
            }
         }
      }

      void render(DrawContext context8) {
         if (this.flag4) {
            int i45 = TextDrawing.widthOfRole(this.text, TextDrawing.Role.HELP) + 16;
            int i46 = HudLayoutMath.clampOffset(this.intValue + (this.intValue2 - i45) / 2, i45, HudEditorScreen.this.width);
            int i47 = Math.max(0, this.x - 27);
            GuiDrawing.fillRounded(context8, i46, i47, i45, 20, 6, GuiTheme.intValue12);
            TextDrawing.drawRole(context8, this.text, i46 + 8, i47 + 6, GuiTheme.intValue6, TextDrawing.Role.HELP);
         }
      }

      @Override
      public boolean click(double d10, double d11, int i48) {
         if (i48 == 0 && this.contains(d10, d11)) {
            GuiSounds.play(GuiSounds.Sound.CLICK);
            this.runnable.run();
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean key(int i49) {
         if (!this.flag2 || i49 != 257 && i49 != 32) {
            return false;
         } else {
            GuiSounds.play(GuiSounds.Sound.CLICK);
            this.runnable.run();
            return true;
         }
      }
   }

   private final class GuiWidgetImpl2 extends GuiWidget {
      final HudRenderer.Widget widget;
      private final AnimatedValue animatedValue = new AnimatedValue(0.0);
      private final AnimatedValue animatedValue2 = new AnimatedValue(0.0);

      GuiWidgetImpl2(HudRenderer.Widget widget15) {
         this.widget = widget15;
         this.intValue3 = 36;
         this.animatedValue2.snapTo(HudRenderer.isAvailable(widget15) ? 1.0 : 0.0);
      }

      @Override
      public void render(DrawContext context9, int i50, int i51) {
         boolean flag20 = HudRenderer.isAvailable(this.widget);
         int i52 = HudEditorScreen.this.workspaceSaveStatus.getWidget() == this.widget ? 1 : 0;
         if (!HudEditorScreen.this.flag8) {
            this.animatedValue.snapTo(this.contains(i50, i51) ? 1.0 : 0.0);
            this.animatedValue2.snapTo(flag20 ? 1.0 : 0.0);
         }

         double d12 = this.animatedValue.value(!this.contains(i50, i51) && !this.y ? 0.0 : 1.0, 160);
         if (i52 != 0 || d12 > 0.001) {
            GuiDrawing.fillRounded(
               context9,
               this.intValue,
               this.x,
               this.intValue2,
               this.intValue3,
               7,
               ColorMath.lerpColor(GuiTheme.intValue13, GuiTheme.y, i52 != 0 ? 0.8 : d12 * 0.65)
            );
         }

         GuiDrawing.fillRounded(context9, this.intValue + 4, this.x + 6, 24, 24, 6, GuiTheme.intValue11);
         GuiIcons.drawIcon(
            context9, GuiIcons.icon(GuiIcons.hudIcon(this.widget.text)), this.intValue + 10, this.x + 12, 12, flag20 ? GuiTheme.intValue6 : GuiTheme.intValue7
         );
         TextDrawing.drawRole(
            context9,
            TextDrawing.ellipsize(HudRenderer.label(this.widget.text), this.intValue2 - 74),
            this.intValue + 36,
            this.x + 7,
            GuiTheme.intValue6,
            TextDrawing.Role.MODULE
         );
         TextDrawing.drawRole(context9, flag20 ? "Visible" : "Hidden", this.intValue + 36, this.x + 21, GuiTheme.intValue7, TextDrawing.Role.HELP);
         GuiDrawing.drawCheckboxAnimated(context9, this.intValue + this.intValue2 - 30, this.x + 12, this.animatedValue2.value(flag20 ? 1.0 : 0.0, 180));
         if (this.y && this.flag3) {
            GuiDrawing.drawButton(context9, this.intValue, this.x, this.intValue2, this.intValue3, 7);
         }
      }

      private void refreshSelection() {
         HudEditorScreen.this.workspaceSaveStatus.edit(() -> {
            HudRenderer.setVisible(this.widget, !HudRenderer.isAvailable(this.widget));
            HudEditorScreen.this.workspaceSaveStatus.markDirty();
         });
         GuiSounds.play(HudRenderer.isAvailable(this.widget) ? GuiSounds.Sound.INSTANCE : GuiSounds.Sound.OFF);
      }

      @Override
      public boolean click(double d13, double d14, int i53) {
         if (i53 == 1) {
            HudEditorScreen.this.jumpToWidget(this.widget);
            return true;
         } else if (i53 != 0) {
            return false;
         } else {
            if (d13 >= this.intValue + this.intValue2 - 38) {
               this.refreshSelection();
            } else {
               HudEditorScreen.this.selectWidget(this.widget);
            }

            return true;
         }
      }

      @Override
      public boolean key(int i54) {
         if (i54 == 32) {
            this.refreshSelection();
            return true;
         } else if (i54 == 257) {
            HudEditorScreen.this.selectWidget(this.widget);
            return true;
         } else {
            return false;
         }
      }
   }
}
