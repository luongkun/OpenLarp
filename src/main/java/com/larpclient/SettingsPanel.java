package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;

abstract class SettingsPanel extends GuiPanel {
   protected ClickGuiScreen clickGuiScreen;
   protected ClickGuiLayout clickGuiLayout;
   protected final List<GuiWidget> guiWidgets2 = new ArrayList<>();
   protected final List<ActionButton> actionButtons = new ArrayList<>();
   protected int intValue;
   protected int intValue2;
   protected int intValue3;
   protected int intValue4;
   protected int intValue5;
   protected int intValue6;
   protected boolean flag;
   protected String text;
   protected String text2 = "";
   protected String text3 = "";
   private final List<ActionButton> actionButtons2 = new ArrayList<>();
   private final List<ActionButton> actionButtons3 = new ArrayList<>();
   private final ActionButton actionButton = new ActionButton("", this::dismissDialog);
   private List<String> strings = List.of();
   private List<String> strings2 = List.of();
   private int intValue7;
   private int intValue8;
   private int intValue9;
   private int x;
   private final AnimatedValue animatedValue = new AnimatedValue(1.0);
   private final AnimatedValue z = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue2 = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue3 = new AnimatedValue(0.0);
   private boolean flag2;
   private boolean flag3;
   private boolean flag4;
   private static final int INT_VALUE = 300;
   private static final int INT_VALUE2 = 14;
   private static final int INT_VALUE3 = 20;

   protected final void reveal() {
      this.animatedValue.snapTo(0.0);
      this.animatedValue.value(1.0, 200);
   }

   protected double revealAmount() {
      return this.animatedValue.value(1.0, 200);
   }

   SettingsPanel(String text4) {
      super(text4);
      this.text = text4;
      this.actionButton.flag6 = true;
      this.actionButton.text3 = "x";
      this.actionButton.intValue3 = 18;
      this.actionButton.flag = false;
   }

   final void attach(ClickGuiScreen clickGuiScreen2, ClickGuiLayout clickGuiLayout2) {
      this.clickGuiScreen = clickGuiScreen2;
      this.clickGuiLayout = clickGuiLayout2;
      this.init(clickGuiScreen2.width, clickGuiScreen2.height);
      this.reveal();
   }

   void resize(ClickGuiLayout clickGuiLayout3) {
      if (this.clickGuiLayout == null || this.clickGuiLayout.width() != clickGuiLayout3.width() || this.clickGuiLayout.height() != clickGuiLayout3.height()) {
         this.flag2 = false;
      }

      this.clickGuiLayout = clickGuiLayout3;
      this.layout();
   }

   protected abstract void build();

   @Override
   protected void init() {
      this.build();
   }

   protected void clear() {
      this.clearWidgets();
      this.guiWidgets2.clear();
      this.actionButtons.clear();
      this.actionButtons2.clear();
      this.actionButtons3.clear();
      this.text2 = this.text3 = "";
      this.addWidget2(this.actionButton);
   }

   protected void dismissDialog() {
   }

   protected ActionButton addSmallButton(String text5, Runnable task) {
      ActionButton actionButton2 = new ActionButton(text5, task);
      actionButton2.flag15 = true;
      actionButton2.intValue3 = 20;
      this.actionButtons2.add(actionButton2);
      this.addWidget2(actionButton2);
      return actionButton2;
   }

   protected ActionButton addButtonWithTooltip(String text6, String text7, Runnable task2) {
      ActionButton actionButton3 = this.addButton2(text6, task2);
      actionButton3.flag6 = true;
      actionButton3.flag7 = false;
      actionButton3.text2 = text7;
      actionButton3.intValue3 = 30;
      this.actionButtons3.add(actionButton3);
      return actionButton3;
   }

   protected void addSpacer() {
      this.addWidget2(new SettingsPanel.GuiWidgetImpl2());
   }

   private boolean isVisible(GuiWidget guiWidget3) {
      return guiWidget3 == this.actionButton || guiWidget3 instanceof ActionButton actionButton4 && this.actionButtons2.contains(actionButton4);
   }

   protected void addWidget2(GuiWidget guiWidget4) {
      this.guiWidgets2.add(guiWidget4);
      this.guiWidgets.add(guiWidget4);
   }

   protected void addText(String text8) {
      this.addWidget2(new SettingsPanel.GuiWidgetImpl(text8));
   }

   protected void addDynamicText(Supplier<String> supplier) {
      this.addWidget2(new SettingsPanel.GuiWidgetImpl(supplier));
   }

   protected ActionButton addButton2(String text9, Runnable task3) {
      ActionButton actionButton5 = new ActionButton(text9, task3);
      actionButton5.flag7 = text9.equals("Load") || text9.startsWith("Save") || text9.equals("Fetch preview");
      actionButton5.flag8 = text9.startsWith("Delete");
      this.addWidget2(actionButton5);
      return actionButton5;
   }

   protected void addToggleButton(String text10, boolean flag5, Runnable task4) {
      ActionButton actionButton6 = new ActionButton(text10, task4);
      actionButton6.flag6 = true;
      actionButton6.flag9 = true;
      actionButton6.flag4 = flag5;
      this.actionButtons.add(actionButton6);
      this.guiWidgets.add(actionButton6);
   }

   protected int bodyTop() {
      return this.clickGuiLayout.bodyTop() + 28;
   }

   protected void layout() {
      int i = this.clickGuiLayout.contentX();
      int i2 = Math.max(1, (this.clickGuiLayout.right() - i) / Math.max(1, this.actionButtons.size()));

      for (ActionButton actionButton7 : this.actionButtons) {
         int i3 = Math.min(i2, Math.max(62, TextDrawing.width(actionButton7.text) + 20));
         actionButton7.bounds(i, this.clickGuiLayout.top() + 12, i3 - 4);
         actionButton7.intValue3 = 24;
         i += i3;
      }

      this.actionButton.flag = this.flag;
      if (this.flag) {
         this.layoutText();
      } else {
         this.intValue2 = this.clickGuiLayout.contentX();
         this.intValue4 = this.clickGuiLayout.right();
         this.intValue3 = this.bodyTop();
         this.intValue5 = this.clickGuiLayout.bottom();
         this.relayout();
      }
   }

   private void layoutText() {
      int i4 = this.clickGuiLayout.bodyTop() + 8;
      int i5 = Math.max(1, this.clickGuiLayout.bottom() - 8 - i4);
      int i6 = this.clickGuiLayout.right() - this.clickGuiLayout.contentX();
      this.intValue9 = Math.max(1, Math.min(300, i6 - 16));
      this.intValue7 = this.clickGuiLayout.contentX() + (i6 - this.intValue9) / 2;
      this.intValue2 = this.intValue7 + 14 - 8;
      this.intValue4 = this.intValue7 + this.intValue9 - 14 + 12;
      int i7 = Math.max(1, this.intValue9 - 28 - 22);
      this.strings = this.text2.isEmpty() ? List.of() : wrap(this.text2, i7, arg -> TextDrawing.widthOfRole(arg, TextDrawing.Role.TITLE));
      this.strings2 = this.text3.isEmpty() ? List.of() : wrap(this.text3, i7, arg -> TextDrawing.widthOfRole(arg, TextDrawing.Role.HELP));
      int i8 = 14
         + Math.max(
            14,
            this.strings.size() * (TextDrawing.Role.TITLE.lineHeight() + 3)
               + (this.strings2.isEmpty() ? 0 : 1 + this.strings2.size() * (TextDrawing.Role.HELP.lineHeight() + 3))
         )
         + 8;
      this.layoutWidgets();
      int i9 = Math.max(0, this.intValue6 - 4);
      int i10 = this.actionButtons2.isEmpty() ? 10 : 46;
      this.x = Math.min(i5, i8 + i9 + i10);
      this.intValue8 = i4 + (i5 - this.x) * 2 / 5 + (int)Math.round((1.0 - this.revealAmount()) * 6.0);
      this.intValue3 = this.intValue8 + i8;
      this.intValue5 = Math.max(this.intValue3, this.intValue8 + this.x - i10);
      this.layoutAt(0);
      this.actionButton.bounds(this.intValue7 + this.intValue9 - 14 - 18 + 4, this.intValue8 + 14 - 4, 18);
      int i11 = this.intValue8 + this.x - 14 - 20;
      List<Integer> list = this.actionButtons2.stream().map(arg -> Math.max(64, TextDrawing.widthOfRole(arg.text, TextDrawing.Role.HELP) + 24)).toList();
      int i12 = Math.max(0, this.actionButtons2.size() - 1) * 6;
      int i13 = list.stream().mapToInt(Integer::intValue).sum();
      double d = Math.min(1.0, (double)Math.max(1, this.intValue9 - 28 - i12) / Math.max(1, i13));
      int i14 = this.intValue7 + this.intValue9 - 14;

      for (int i15 = this.actionButtons2.size() - 1; i15 >= 0; i15--) {
         int i16 = Math.max(1, (int)(list.get(i15).intValue() * d));
         i14 -= i16;
         this.actionButtons2.get(i15).bounds(i14, i11, i16);
         i14 -= 6;
      }
   }

   protected final void relayout() {
      if (!this.layoutCustomContent()) {
         this.layoutWidgets();
         this.layoutAt((int)Math.round((1.0 - this.revealAmount()) * 6.0));
      }
   }

   private void layoutWidgets() {
      this.intValue6 = 0;

      for (GuiWidget guiWidget5 : this.guiWidgets2) {
         if (!this.isVisible(guiWidget5)) {
            guiWidget5.flag = this.componentShown(guiWidget5);
            if (!guiWidget5.flag) {
               guiWidget5.reset();
            } else {
               guiWidget5.bounds(this.intValue2 + 8, 0, Math.max(1, this.intValue4 - this.intValue2 - 20));
               if (this.flag && guiWidget5 instanceof ActionButton actionButton8 && this.actionButtons3.contains(actionButton8)) {
                  guiWidget5.intValue -= 8;
                  guiWidget5.intValue2 += 16;
               }

               if (guiWidget5 instanceof SettingsPanel.GuiWidgetImpl guiWidgetImpl) {
                  if (this.flag) {
                     guiWidgetImpl.intValue -= 4;
                  }

                  guiWidgetImpl.layout();
               }
            }
         }
      }

      int i17 = 0;

      while (i17 < this.guiWidgets2.size()) {
         GuiWidget guiWidget6 = this.guiWidgets2.get(i17);
         if (!guiWidget6.flag || this.isVisible(guiWidget6)) {
            i17++;
         } else if (guiWidget6 instanceof SettingWidget settingWidget2 && settingWidget2.isEditing()) {
            ArrayList<SettingWidget> list2;
            for (list2 = new ArrayList<>(); i17 < this.guiWidgets2.size(); i17++) {
               if (!(this.guiWidgets2.get(i17) instanceof SettingWidget settingWidget) || !settingWidget.isEditing()) {
                  break;
               }

               if (settingWidget.flag) {
                  list2.add(settingWidget);
               }
            }

            FlowLayout.Rows rows = FlowLayout.layout(
               Math.max(1, this.intValue4 - this.intValue2 - 20), list2.stream().map(SettingWidget::preferredWidth).toList()
            );

            for (int i18 = 0; i18 < list2.size(); i18++) {
               FlowLayout.Cell cell = rows.cells().get(i18);
               list2.get(i18).bounds(this.intValue2 + 8 + cell.x(), this.intValue6 + cell.y(), cell.width());
            }

            this.intValue6 = this.intValue6 + rows.height() + 4;
         } else {
            guiWidget6.x = this.intValue6;
            this.intValue6 = this.intValue6 + guiWidget6.intValue3 + 4;
            i17++;
         }
      }
   }

   private void layoutAt(int i19) {
      int i20 = this.intValue6 - (this.flag ? 4 : 0) - (this.intValue5 - this.intValue3);
      this.intValue = Math.clamp((long)this.intValue, 0, Math.max(0, i20));
      if (!this.flag2) {
         this.z.snapTo(this.intValue);
         this.flag2 = true;
      }

      int i21 = (int)Math.round(this.z.value(this.intValue, 150));
      int i22 = this.intValue3 - i21 + i19;

      for (GuiWidget guiWidget7 : this.guiWidgets2) {
         if (guiWidget7.flag && !this.isVisible(guiWidget7)) {
            guiWidget7.x += i22;
            if (guiWidget7 instanceof SettingWidget settingWidget3) {
               settingWidget3.layoutModes(this.clickGuiLayout.top() + 12, this.intValue5);
            }
         }
      }
   }

   protected boolean componentShown(GuiWidget guiWidget8) {
      return guiWidget8 instanceof SettingWidget settingWidget4 ? settingWidget4.isShown() : !(guiWidget8 instanceof SectionHeaderWidget sectionHeaderWidget && !sectionHeaderWidget.getAsBoolean());
   }

   protected boolean layoutCustomContent() {
      return false;
   }

   protected boolean isScrollable() {
      return true;
   }

   protected boolean hasPadding() {
      return true;
   }

   protected int titleX() {
      return this.clickGuiLayout.contentX() + 8;
   }

   protected int titleY() {
      return this.clickGuiLayout.bodyTop() + 8;
   }

   protected void renderExtra(DrawContext context, int i23, int i24) {
   }

   @Override
   public void render(DrawContext context2, int i25, int i26, float f) {
      if (!this.horizontalInput(i25)) {
         i25 = -1;
      }

      if (this.flag != this.flag4) {
         this.reveal();
         this.flag4 = this.flag;
      }

      this.layout();

      for (ActionButton actionButton9 : this.actionButtons) {
         if (actionButton9.flag4) {
            if (!this.flag3) {
               this.animatedValue2.snapTo(actionButton9.intValue);
               this.animatedValue3.snapTo(actionButton9.intValue2);
               this.flag3 = true;
            }

            int i27 = (int)Math.round(this.animatedValue2.value(actionButton9.intValue, 200));
            int i28 = (int)Math.round(this.animatedValue3.value(actionButton9.intValue2, 200));
            int i29 = GuiTheme.isLight() ? GuiTheme.readableAccent(i27, GuiTheme.intValue13) : ColorMath.withAlpha(GuiTheme.intValue6, 0.75);
            GuiDrawing.fillRoundedF(context2, i27 + 7, actionButton9.x + actionButton9.intValue3, Math.max(1, i28 - 14), 2.0F, 1.0F, 4.0F, ColorMath.withAlpha(i29, 0.45));
            GuiDrawing.fillRounded(context2, i27 + 7, actionButton9.x + actionButton9.intValue3, Math.max(1, i28 - 14), 2, 1, i29);
         }
      }

      for (ActionButton actionButton10 : this.actionButtons) {
         actionButton10.render(context2, this.flag ? -1 : i25, i26);
      }

      if (this.hasPadding()) {
         TextDrawing.drawRole(
            context2,
            TextDrawing.ellipsizeRole(this.text, Math.max(1, this.intValue4 - this.titleX() - 32), TextDrawing.Role.TITLE),
            this.titleX(),
            this.titleY(),
            GuiTheme.intValue6,
            TextDrawing.Role.TITLE
         );
      }

      this.renderExtra(context2, this.flag ? -1 : i25, i26);
      if (this.flag) {
         this.drawBackground(context2, i25, i26);
      }

      context2.enableScissor(this.intValue2, this.intValue3, this.intValue4, this.intValue5);

      try (GuiScaleScope guiScaleScope = GuiScaleScope.push(this.revealAmount())) {
         for (GuiWidget guiWidget9 : this.guiWidgets2) {
            if (this.isScrollable() && guiWidget9.flag && !this.isVisible(guiWidget9) && guiWidget9.x + guiWidget9.intValue3 > this.intValue3 && guiWidget9.x < this.intValue5) {
               guiWidget9.render(context2, i26 >= this.intValue3 && i26 < this.intValue5 ? i25 : -1, i26);
            }
         }
      } finally {
         context2.disableScissor();
      }

      int i30 = this.intValue5 - this.intValue3;
      if (this.isScrollable()) {
         GuiDrawing.drawAccentBar(
            context2, this.intValue4 - 3, this.intValue3, Math.max(1, i30), this.intValue6 - (this.flag ? 4 : 0), (int)Math.round(this.z.current())
         );
      }

      if (this.flag) {
         try (GuiScaleScope guiScaleScope2 = GuiScaleScope.push(this.revealAmount())) {
            if (this.intValue6 - 4 > i30) {
               int i31 = ColorMath.fade(GuiTheme.intValue26, 1.2);
               if (this.intValue > 0) {
                  GuiDrawing.fillRounded(context2, this.intValue7 + 14, this.intValue3 - 1, this.intValue9 - 28, 1, 0, i31);
               }

               GuiDrawing.fillRounded(context2, this.intValue7 + 14, this.intValue5, this.intValue9 - 28, 1, 0, i31);
            }

            this.actionButton.render(context2, i25, i26);

            for (ActionButton actionButton11 : this.actionButtons2) {
               actionButton11.render(context2, i25, i26);
            }
         }
      }

      if (this.renderPopupInline()) {
         this.renderOverlay(context2, i25, i26);
      }
   }

   private void drawBackground(DrawContext context3, int i32, int i33) {
      double d2 = this.revealAmount();
      GuiDrawing.fillRounded(
         context3,
         this.clickGuiLayout.contentX(),
         this.clickGuiLayout.bodyTop(),
         this.clickGuiLayout.right() - this.clickGuiLayout.contentX(),
         this.clickGuiLayout.bottom() - this.clickGuiLayout.bodyTop(),
         GuiTheme.intValue17,
         ColorMath.fade(-1728053248, d2)
      );
      RoundedShapePipeline.drawRounded(
         context3,
         this.intValue7,
         this.intValue8 + 3,
         this.intValue9,
         this.x,
         GuiTheme.intValue17,
         16.0F,
         ColorMath.fade(805306368, d2),
         ColorMath.fade(1342177280, d2)
      );
      GuiDrawing.drawOutlined(context3, this.intValue7, this.intValue8, this.intValue9, this.x, GuiTheme.intValue17, ColorMath.fade(GuiTheme.intValue12, d2), 0.0);

      try (GuiScaleScope guiScaleScope3 = GuiScaleScope.push(d2)) {
         int i34 = this.intValue8 + 14;

         for (String text11 : this.strings) {
            TextDrawing.drawRole(context3, text11, this.intValue7 + 14, i34, GuiTheme.intValue6, TextDrawing.Role.TITLE);
            i34 += TextDrawing.Role.TITLE.lineHeight() + 3;
         }

         i34++;

         for (String text12 : this.strings2) {
            TextDrawing.drawRole(context3, text12, this.intValue7 + 14, i34, GuiTheme.intValue7, TextDrawing.Role.HELP);
            i34 += TextDrawing.Role.HELP.lineHeight() + 3;
         }
      }
   }

   private boolean isInside(double d3, double d4) {
      return this.flag
         && !GuiTextureDrawing.contains(d3, d4, this.intValue7, this.intValue8, this.intValue9, this.x)
         && d3 >= this.clickGuiLayout.contentX()
         && d3 < this.clickGuiLayout.right()
         && d4 >= this.clickGuiLayout.top()
         && d4 < this.clickGuiLayout.bottom();
   }

   protected boolean renderPopupInline() {
      return true;
   }

   final void renderOverlay(DrawContext context4, int i35, int i36) {
      SettingWidget settingWidget5 = this.getSettingWidget();
      if (settingWidget5 != null) {
         settingWidget5.render2(context4, this.horizontalInput(i35) ? i35 : -1, i36);
      }
   }

   private SettingWidget getSettingWidget() {
      for (GuiWidget guiWidget10 : this.guiWidgets2) {
         if (guiWidget10 instanceof SettingWidget settingWidget6 && settingWidget6.isHovered()) {
            return settingWidget6;
         }
      }

      return null;
   }

   @Override
   protected boolean accepts(GuiWidget guiWidget11, double d5, double d6) {
      if (!this.horizontalInput(d5)) {
         return false;
      } else if (!super.accepts(guiWidget11, d5, d6)) {
         return false;
      } else if (this.flag && !this.guiWidgets2.contains(guiWidget11)) {
         return false;
      } else {
         return this.isVisible(guiWidget11)
            ? this.flag
            : !this.guiWidgets2.contains(guiWidget11)
               || this.isScrollable() && d6 >= this.intValue3 && d6 < this.intValue5 && d5 >= this.intValue2 && d5 < this.intValue4;
      }
   }

   @Override
   public boolean mouseClicked(Click click, boolean flag10) {
      this.layout();
      SettingWidget settingWidget7 = this.getSettingWidget();
      if (settingWidget7 == null) {
         if (click.button() == 0
            && this.isInside(click.x(), click.y())
            && this.horizontalInput(click.x())
            && this.guiWidgets2.stream().noneMatch(arg2 -> arg2 instanceof TextInputWidget)) {
            this.dismissDialog();
            return true;
         } else {
            return super.mouseClicked(click, flag10);
         }
      } else {
         if (this.horizontalInput(click.x()) && settingWidget7.contains2(click.x(), click.y())) {
            settingWidget7.mouseClicked(click.x(), click.y(), click.button());
            this.guiWidget2 = settingWidget7;
         } else {
            settingWidget7.release2();
         }

         return true;
      }
   }

   @Override
   public boolean mouseScrolled(double d7, double d8, double d9, double d10) {
      SettingWidget settingWidget8 = this.getSettingWidget();
      if (settingWidget8 != null) {
         if (this.horizontalInput(d7) && settingWidget8.contains2(d7, d8)) {
            settingWidget8.scroll(d10);
         }

         return true;
      } else if (this.horizontalInput(d7)
         && this.isScrollable()
         && !(d7 < this.intValue2)
         && !(d7 >= this.intValue4)
         && !(d8 < this.intValue3)
         && !(d8 >= this.intValue5)) {
         this.intValue -= (int)(d10 * 27.0);
         this.layout();
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void focusChanged(GuiWidget guiWidget12) {
      if (this.guiWidgets2.contains(guiWidget12)) {
         if (guiWidget12.x < this.intValue3) {
            this.intValue = this.intValue - (this.intValue3 - guiWidget12.x);
         } else if (guiWidget12.x + guiWidget12.intValue3 > this.intValue5) {
            this.intValue = this.intValue + (guiWidget12.x + guiWidget12.intValue3 - this.intValue5);
         }

         this.z.snapTo(this.intValue);
         this.layout();
      }
   }

   protected void setFocused(GuiWidget guiWidget13) {
      this.guiWidget = guiWidget13;
      guiWidget13.y = guiWidget13.flag3 = true;
   }

   protected boolean horizontalInput(double d11) {
      return true;
   }

   List<GuiWidget> visibleWidgets() {
      return this.guiWidgets
         .stream()
         .filter(
            arg3 -> arg3.flag && arg3.flag2 && (!this.guiWidgets2.contains(arg3) || this.isScrollable()) && (!this.flag || this.guiWidgets2.contains(arg3))
         )
         .toList();
   }

   GuiWidget getB() {
      return this.guiWidget;
   }

   void releaseAll() {
      if (this.guiWidget != null) {
         this.guiWidget.reset();
      }

      this.guiWidget = this.guiWidget2 = null;
   }

   void focus(GuiWidget guiWidget14) {
      this.setFocused(guiWidget14);
      this.focusChanged(guiWidget14);
   }

   void suspend() {
      this.clearWidgets();
   }

   String tooltipAt(int i37, int i38) {
      if (this.flag) {
         return "";
      } else if (this.guiWidget instanceof SettingWidget settingWidget9 && this.guiWidget.flag3) {
         return settingWidget9.tooltip();
      } else if (this.horizontalInput(i37) && i38 >= this.intValue3 && i38 < this.intValue5) {
         for (GuiWidget guiWidget15 : this.guiWidgets2) {
            if (guiWidget15 instanceof SettingWidget settingWidget10 && settingWidget10.contains(i37, i38)) {
               return settingWidget10.tooltip();
            }
         }

         return "";
      } else {
         return "";
      }
   }

   boolean isEditing() {
      return this.flag || this.getSettingWidget() != null;
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      SettingWidget settingWidget11 = this.getSettingWidget();
      if (keyInput.key() == 256 && settingWidget11 != null) {
         settingWidget11.release2();
         return true;
      } else if (keyInput.key() == 258) {
         List list3 = this.visibleWidgets();
         int i39 = (keyInput.modifiers() & 1) != 0 ? -1 : 1;
         int i40 = this.guiWidget == null ? (i39 > 0 ? -1 : 0) : list3.indexOf(this.guiWidget);
         this.releaseAll();
         if (!list3.isEmpty()) {
            this.focus((GuiWidget)list3.get(Math.floorMod(i40 + i39, list3.size())));
         }

         return true;
      } else {
         return super.keyPressed(keyInput);
      }
   }

   @Override
   public void close() {
      this.clickGuiScreen.close();
   }

   static List<String> wrap(String text13, int i41, ToIntFunction<String> toIntFunction) {
      ArrayList list4 = new ArrayList();

      for (String text14 : text13.split("\n", -1)) {
         String text15 = text14;

         while (!text15.isEmpty() && toIntFunction.applyAsInt(text15) > i41) {
            int i42 = text15.length();

            while (i42 > Character.charCount(text15.codePointAt(0)) && toIntFunction.applyAsInt(text15.substring(0, i42)) > i41) {
               i42 = text15.offsetByCodePoints(i42, -1);
            }

            int i43 = text15.lastIndexOf(32, i42 - 1);
            if (i43 > 0) {
               i42 = i43 + 1;
            }

            list4.add(text15.substring(0, i42));
            text15 = text15.substring(i42);
         }

         list4.add(text15);
      }

      return list4;
   }

   private static final class GuiWidgetImpl extends GuiWidget {
      private final Supplier<String> stringSupplier;
      private List<String> strings = List.of();
      private int intValue4 = -1;
      private String text;

      GuiWidgetImpl(String text16) {
         this(() -> text16);
      }

      GuiWidgetImpl(Supplier<String> supplier2) {
         this.stringSupplier = supplier2;
         this.flag2 = false;
      }

      void layout() {
         String text17 = this.stringSupplier.get();
         if (this.intValue4 != this.intValue2 || !text17.equals(this.text)) {
            this.intValue4 = this.intValue2;
            this.text = text17;
            this.strings = SettingsPanel.wrap(text17, this.intValue2 - 8, TextDrawing::width);
            this.intValue3 = Math.max(22, this.strings.size() * 12 + 6);
         }
      }

      @Override
      public void render(DrawContext context5, int i44, int i45) {
         for (int i46 = 0; i46 < this.strings.size(); i46++) {
            TextDrawing.drawRegular(context5, this.strings.get(i46), this.intValue + 4, this.x + 4 + i46 * 12, GuiTheme.intValue7);
         }
      }
   }

   private static final class GuiWidgetImpl2 extends GuiWidget {
      GuiWidgetImpl2() {
         this.flag2 = false;
         this.intValue3 = 5;
      }

      @Override
      public void render(DrawContext context6, int i47, int i48) {
         GuiDrawing.fillRounded(context6, this.intValue, this.x + 2, Math.max(1, this.intValue2), 1, 0, ColorMath.fade(GuiTheme.intValue26, 1.2));
      }
   }
}
