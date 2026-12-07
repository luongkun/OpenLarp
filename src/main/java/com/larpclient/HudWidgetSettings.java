package com.larpclient;

import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

public final class HudWidgetSettings {
   private final List<GuiWidget> guiWidgets = new ArrayList<>();
   private final Runnable y;
   private final Runnable runnable;
   private HudLayoutMath.Rect x;
   private HudRenderer.Widget widget;
   private GuiWidget guiWidget;
   private boolean flag;
   private double doubleValue;
   private double doubleValue2;
   private int intValue;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);

   public HudWidgetSettings(Runnable task, Runnable task2) {
      this.y = task;
      this.runnable = task2;
   }

   public boolean isOpen() {
      return this.x != null;
   }

   public HudLayoutMath.Rect getX() {
      return this.x;
   }

   public void clear() {
      this.guiWidgets.clear();
      this.x = null;
      this.guiWidget = null;
      this.flag = false;
      this.intValue = 0;
   }

   public void close() {
      if (this.isOpen()) {
         for (GuiWidget guiWidget2 : this.guiWidgets) {
            guiWidget2.reset();
         }

         this.guiWidgets.clear();
         this.x = null;
         this.guiWidget = null;
         this.flag = false;
         this.intValue = 0;
         this.runnable.run();
      }
   }

   public void open(int i, int i2, int i3, int i4) {
      this.close();
      this.widget = null;

      for (HudRenderer.Widget widget2 : HudRenderer.WIDGETS) {
         ActionButton actionButton = new ActionButton(HudRenderer.label(widget2.text), () -> {
            int i5 = !HudRenderer.isAvailable(widget2) ? 1 : 0;
            HudRenderer.setVisible(widget2, i5 != 0);
            this.y.run();
            this.runnable.run();
            GuiSounds.play(i5 != 0 ? GuiSounds.Sound.INSTANCE : GuiSounds.Sound.OFF);
         });
         actionButton.sound = null;
         actionButton.intValue3 = 22;
         this.guiWidgets.add(actionButton);
      }

      this.layoutWidgets(i, i2, 220, i3, i4);
   }

   public void openFor(HudRenderer.Widget widget3, int i6, int i7, int i8, int i9) {
      this.close();
      this.widget = widget3;
      NumberSetting numberSetting = new NumberSetting("Widget Size", "Scale this HUD widget", widget3.scale(), 0.5, 2.5, 0.02);
      numberSetting.onChanged(arg -> {
         widget3.setScale(arg);
         this.y.run();
      });
      this.guiWidgets.add(new SettingWidget(numberSetting, true));

      for (Setting setting : HudRenderer.settingsFor(widget3)) {
         this.guiWidgets.add(new SettingWidget(setting, true));
      }

      ActionButton actionButton2 = new ActionButton("Hide widget", () -> {
         widget3.setHidden(true);
         this.y.run();
         this.close();
      });
      ActionButton actionButton3 = new ActionButton("Reset placement", () -> {
         widget3.clearBounds();
         this.y.run();
         this.runnable.run();
      });
      this.guiWidgets.add(actionButton2);
      this.guiWidgets.add(actionButton3);
      this.layoutWidgets(i6, i7, 252, i8, i9);
      GuiSounds.play(GuiSounds.Sound.SETTINGS_OPEN);
   }

   private void layoutWidgets(int i10, int i11, int i12, int i13, int i14) {
      int i15 = Math.min(i14 - 10, 46 + this.guiWidgets.stream().mapToInt(arg2 -> arg2.intValue3 + 2).sum());
      this.x = new HudLayoutMath.Rect(
         HudLayoutMath.clampOffset(i10, Math.min(i12, i13 - 10), i13),
         HudLayoutMath.clampOffset(i11, i15, i14),
         Math.max(1, Math.min(i12, i13 - 10)),
         Math.max(1, i15)
      );
      this.intValue = 0;
      this.animatedValue.snapTo(0.0);
      this.animatedValue.value(1.0, 300);
      this.layoutPanel();
   }

   private void layoutPanel() {
      int i16 = this.x.y() + 39 - this.intValue;

      for (GuiWidget guiWidget3 : this.guiWidgets) {
         guiWidget3.bounds(this.x.x() + 10, i16, Math.max(1, this.x.width() - 20));
         if (guiWidget3 instanceof ActionButton && this.widget == null) {
            guiWidget3.intValue3 = 22;
         }

         if (guiWidget3 instanceof SettingWidget settingWidget) {
            settingWidget.layoutModes(this.x.y() + 39, this.x.y() + this.x.height() - 7);
         }

         i16 += guiWidget3.intValue3 + 2;
      }
   }

   private boolean isInsideBody(double d, double d2) {
      return this.x.contains(d, d2, 0) && d2 >= this.x.y() + 39 && d2 < this.x.y() + this.x.height() - 7;
   }

   public boolean mouseDragged(double d3, double d4, int i17, int i18, int i19) {
      if (!this.isOpen()) {
         return false;
      } else {
         this.layoutPanel();
         if (!this.x.contains(d3, d4, 0)) {
            this.close();
            return false;
         } else if (d4 < this.x.y() + 34) {
            if (d3 >= this.x.x() + this.x.width() - 24) {
               GuiSounds.play(GuiSounds.Sound.SETTINGS_CLOSE);
               this.close();
            } else if (i17 == 0) {
               this.flag = true;
               this.doubleValue = d3 - this.x.x();
               this.doubleValue2 = d4 - this.x.y();
            }

            return true;
         } else {
            for (GuiWidget guiWidget4 : this.guiWidgets) {
               if (guiWidget4 instanceof SettingWidget settingWidget2 && settingWidget2.isHovered()) {
                  if (settingWidget2.contains2(d3, d4)) {
                     settingWidget2.mouseClicked(d3, d4, i17);
                     this.guiWidget = guiWidget4;
                     this.y.run();
                     return true;
                  }

                  settingWidget2.release2();
               }
            }

            if (!this.isInsideBody(d3, d4)) {
               return true;
            } else {
               for (int i20 = 0; i20 < this.guiWidgets.size(); i20++) {
                  GuiWidget guiWidget6 = this.guiWidgets.get(i20);
                  if (guiWidget6.x >= this.x.y() + 39 && guiWidget6.x + guiWidget6.intValue3 <= this.x.y() + this.x.height() - 7 && guiWidget6.contains(d3, d4)) {
                     if (this.widget == null && i17 == 1) {
                        this.openFor(HudRenderer.WIDGETS.get(i20), (int)d3, (int)d4, i18, i19);
                        return true;
                     }

                     for (GuiWidget guiWidget5 : this.guiWidgets) {
                        if (guiWidget5 != guiWidget6) {
                           guiWidget5.reset();
                        }
                     }

                     if (guiWidget6.click(d3, d4, i17)) {
                        this.guiWidget = guiWidget6;
                        this.y.run();
                     }

                     return true;
                  }
               }

               return true;
            }
         }
      }
   }

   public boolean mouseClicked(double d5, double d6, int i21, int i22) {
      if (!this.isOpen()) {
         return false;
      } else if (this.flag) {
         this.x = new HudLayoutMath.Rect(
            HudLayoutMath.clampOffset((int)Math.round(d5 - this.doubleValue), this.x.width(), i21),
            HudLayoutMath.clampOffset((int)Math.round(d6 - this.doubleValue2), this.x.height(), i22),
            this.x.width(),
            this.x.height()
         );
         this.layoutPanel();
         return true;
      } else if (this.guiWidget != null) {
         this.guiWidget.drag(d5, d6);
         this.y.run();
         return true;
      } else {
         return false;
      }
   }

   public boolean release() {
      int i23 = !this.flag && this.guiWidget == null ? 0 : 1;
      this.flag = false;
      if (this.guiWidget != null) {
         this.guiWidget.release();
         this.guiWidget = null;
         this.runnable.run();
      }

      return i23 != 0;
   }

   public boolean keyPressed(int i24) {
      for (GuiWidget guiWidget7 : this.guiWidgets) {
         if (guiWidget7 instanceof SettingWidget settingWidget3 && settingWidget3.isFocused()) {
            boolean flag2 = settingWidget3.key(i24);
            this.y.run();
            return flag2;
         }
      }

      return false;
   }

   public boolean charTyped(int i25) {
      for (GuiWidget guiWidget8 : this.guiWidgets) {
         if (guiWidget8 instanceof SettingWidget settingWidget4 && settingWidget4.isFocused()) {
            settingWidget4.character(i25);
            return true;
         }
      }

      return false;
   }

   public boolean mouseScrolled(double d7, double d8, double d9) {
      if (this.isOpen() && this.x.contains(d7, d8, 0)) {
         for (GuiWidget guiWidget9 : this.guiWidgets) {
            if (guiWidget9 instanceof SettingWidget settingWidget5 && settingWidget5.contains2(d7, d8)) {
               settingWidget5.scroll(d9);
               return true;
            }
         }

         int i26 = this.guiWidgets.stream().mapToInt(arg3 -> arg3.intValue3 + 2).sum();
         this.intValue = Math.clamp((long)(this.intValue - (int)Math.round(d9 * 22.0)), 0, Math.max(0, i26 - this.x.height() + 46));
         this.layoutPanel();
         return true;
      } else {
         return false;
      }
   }

   public void render(DrawContext context, int i27, int i28) {
      if (this.isOpen()) {
         this.layoutPanel();

         try (GuiScaleScope guiScaleScope = GuiScaleScope.push(this.animatedValue.current())) {
            GuiTextureDrawing.fillRounded(context, this.x.x() - 3, this.x.y() - 3, this.x.width() + 6, this.x.height() + 6, 13.0F, 1593835520);
            GuiTextureDrawing.fillRounded(context, this.x.x(), this.x.y(), this.x.width(), this.x.height(), 10.0F, -183957239);
            HudWidgets.drawTextSized(
               context, this.widget == null ? "HUD Elements" : HudRenderer.label(this.widget.text), this.x.x() + 12, this.x.y() + 11, 13.0, -1250068
            );
            GuiIcons.drawIcon(context, GuiIcons.icon("x"), this.x.x() + this.x.width() - 20, this.x.y() + 12, 12, -5592406);
            GuiTextureDrawing.fill(context, this.x.x() + 2, this.x.y() + 32, this.x.width() - 4, 1, 675036230);
            context.enableScissor(this.x.x(), this.x.y() + 39, this.x.x() + this.x.width(), this.x.y() + this.x.height() - 7);

            try {
               for (int i29 = 0; i29 < this.guiWidgets.size(); i29++) {
                  GuiWidget guiWidget10 = this.guiWidgets.get(i29);
                  if (guiWidget10.x + guiWidget10.intValue3 >= this.x.y() + 39 && guiWidget10.x < this.x.y() + this.x.height() - 7) {
                     if (this.widget == null && guiWidget10 instanceof ActionButton actionButton4) {
                        actionButton4.flag6 = true;
                        actionButton4.flag4 = HudRenderer.isAvailable(HudRenderer.WIDGETS.get(i29));
                        actionButton4.booleanValue = actionButton4.flag4;
                     }

                     guiWidget10.render(context, this.isInsideBody(i27, i28) ? i27 : -1, i28);
                  }
               }
            } finally {
               context.disableScissor();
            }

            for (GuiWidget guiWidget11 : this.guiWidgets) {
               if (guiWidget11 instanceof SettingWidget settingWidget6 && settingWidget6.isHovered()) {
                  settingWidget6.render2(context, i27, i28);
               }
            }
         }
      }
   }
}
