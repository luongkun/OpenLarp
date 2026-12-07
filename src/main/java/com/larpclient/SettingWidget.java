package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.ColorSetting;
import com.larpclient.module.FakeSpawner;
import com.larpclient.module.KeybindSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import com.larpclient.module.TextSetting;
import java.awt.Color;
import java.math.BigDecimal;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public final class SettingWidget extends GuiWidget {
   private final Setting<?> setting;
   private final boolean flag4;
   private boolean flag5;
   private boolean z;
   private boolean flag6;
   private boolean flag7;
   private boolean flag8;
   private boolean flag9;
   private boolean flag10;
   private Module module;
   private boolean flag11;
   private String text = "";
   private long longValue;
   private long longValue2;
   private String text2;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue2 = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue3;
   private final AnimatedValue animatedValue4;
   private final AnimatedValue animatedValue5;
   private int intValue4 = 1;
   private int intValue5 = -1;
   private int intValue6;
   private int intValue7;
   private int intValue8;
   private int intValue9;
   private int intValue10;
   private int intValue11;
   private int intValue12;
   private int intValue13;
   private final TextInputWidget textInputWidget;
   private final TextInputWidget textInputWidget2;
   private boolean flag12;
   private List<String> strings = List.of();
   private int intValue14;

   public SettingWidget(Setting<?> setting2) {
      this(setting2, false);
   }

   public SettingWidget(Setting<?> setting3, boolean flag2) {
      this.flag4 = flag2;
      this.setting = setting3;
      this.textInputWidget = setting3 instanceof ModeSetting modeSetting && modeSetting.isSearchable()
         ? new TextInputWidget("Search options...", arg2 -> this.refreshModes(), 96)
         : null;
      this.textInputWidget2 = setting3 instanceof TextSetting textSetting ? new TextInputWidget(textSetting.getText(), arg -> {}, 128).onSubmit(this::commitText) : null;
      if (setting3 instanceof ModeSetting modeSetting2) {
         this.strings = modeSetting2.getVisibleModes();
      }

      this.animatedValue3 = new AnimatedValue(setting3 instanceof BooleanSetting booleanSetting && booleanSetting.getValue() ? 1 : 0);
      this.animatedValue4 = new AnimatedValue(setting3 instanceof NumberSetting numberSetting ? numberSetting.getNormalizedValue() : 0.0);
      this.animatedValue5 = new AnimatedValue(this.getNumberSetting() != null ? this.getNumberSetting().getNormalizedValue() : 0.0);
      this.intValue3 = this.isRange() ? 38 : 26;
   }

   public boolean isShown() {
      return this.flag4 || this.setting.isVisible();
   }

   public static SettingWidget toggleChip(Setting<?> setting4) {
      if (!(setting4 instanceof BooleanSetting)) {
         throw new IllegalArgumentException("Toggle chips require boolean settings");
      } else {
         SettingWidget settingWidget = new SettingWidget(setting4);
         settingWidget.flag5 = true;
         settingWidget.intValue3 = 24;
         return settingWidget;
      }
   }

   public boolean isEditing() {
      return this.flag5;
   }

   public int preferredWidth() {
      String text3 = this.bindLabel();
      return TextDrawing.width(this.setting.getDisplayName()) + 20 + (text3 == null ? 0 : helpWidth(text3) + 4);
   }

   public String tooltip() {
      if (this.getModule() == null) {
         return this.setting.getDescription();
      } else {
         int i = this.shortcut();
         String text4 = this.setting instanceof BooleanSetting ? "toggle" : "cycle";
         String text5 = i == -1
            ? "Middle click to bind a key or mouse button that " + text4 + "s this."
            : "Shortcut: " + KeybindNames.nameOf(i) + ". Middle click to change, then Escape/Delete to clear.";
         return this.setting.getDescription() + " " + text5;
      }
   }

   private Module getModule() {
      if (!this.flag11) {
         this.flag11 = true;
         LarpClient larpClient = LarpClient.getInstance();
         if (larpClient != null && larpClient.getModuleManager() != null && SettingShortcuts.isBindable(this.setting)) {
            this.module = SettingShortcuts.ownerOf(larpClient.getModuleManager().getModules(), this.setting);
         }
      }

      return this.module;
   }

   private int shortcut() {
      Module module2 = this.getModule();
      return module2 == null ? -1 : LarpClient.getInstance().getProfileManager().getX().settingShortcuts.bindingOf(module2, this.setting);
   }

   private void bindShortcut(int i2) {
      Module module3 = this.getModule();
      if (module3 != null && LarpClient.getInstance().getProfileManager().bindShortcut(module3, this.setting, i2)) {
         GuiSounds.play(GuiSounds.Sound.CLICK);
      }
   }

   private String bindLabel() {
      if (this.flag8) {
         return "Press key…";
      } else {
         int i3 = this.shortcut();
         return i3 == -1 ? null : KeybindNames.nameOf(i3);
      }
   }

   private static int helpWidth(String text6) {
      return TextDrawing.widthOfRole(text6, TextDrawing.Role.HELP) + 8;
   }

   private void drawLabel(DrawContext context, int i4, int i5, int i6, int i7, int i8) {
      String text7 = this.bindLabel();
      if (text7 == null) {
         TextDrawing.drawRegular(context, TextDrawing.ellipsize(this.setting.getDisplayName(), i4), i5, i6, i7);
      } else {
         int i9 = Math.min(helpWidth(text7), Math.max(1, i4 / 2));
         String text8 = TextDrawing.ellipsize(this.setting.getDisplayName(), Math.max(1, i4 - i9 - 4));
         TextDrawing.drawRegular(context, text8, i5, i6, i7);
         int i10 = i5 + TextDrawing.width(text8) + 4;
         GuiDrawing.fillRounded(context, i10, i6 - 2, i9, 13, 3, ColorMath.withAlpha(i7, 0.08));
         TextDrawing.drawRole(
            context,
            TextDrawing.ellipsizeRole(text7, i9 - 8, TextDrawing.Role.HELP),
            i10 + 4,
            i6,
            this.flag8 ? i8 : ColorMath.withAlpha(i7, 0.7),
            TextDrawing.Role.HELP
         );
      }
   }

   public boolean isHovered() {
      return this.z && this.flag;
   }

   public void release2() {
      this.z = false;
      this.flag6 = false;
      this.animatedValue2.snapTo(0.0);
      if (this.textInputWidget != null) {
         this.textInputWidget.reset();
      }
   }

   private int inputHeight() {
      return this.textInputWidget == null ? 0 : Math.min(24, this.intValue10);
   }

   private int maxScroll() {
      return Math.max(0, (this.intValue10 - this.inputHeight()) / 20);
   }

   private void refreshModes() {
      this.strings = ((ModeSetting)this.setting).searchTerms(this.textInputWidget.text);
      this.intValue11 = this.intValue14 = 0;
      this.layoutModes(this.intValue12, this.intValue13);
   }

   private int maxSliderWidth() {
      return Math.min(148, this.intValue2 / 2 - 4);
   }

   private int sliderX() {
      return this.intValue + this.intValue2 - this.maxSliderWidth() - 4;
   }

   private boolean isRange() {
      return this.setting instanceof NumberSetting numberSetting2 && (numberSetting2.hasSuffix() || numberSetting2.getY() != null);
   }

   private int trackX() {
      return this.isRange() ? this.intValue + 6 : this.sliderX();
   }

   private int labelX() {
      return this.isRange() ? this.x + 29 : this.x + 11;
   }

   private int sliderWidth() {
      return Math.max(1, this.isRange() ? this.intValue2 - 12 : this.maxSliderWidth() - this.valueWidth() - 14);
   }

   private NumberSetting getNumberSetting() {
      return this.setting instanceof NumberSetting numberSetting3 ? numberSetting3.getY() : null;
   }

   private int valueWidth() {
      if (!this.isRange()) {
         return 44;
      } else if (MinecraftClient.getInstance() == null) {
         return 44;
      } else {
         if (this.intValue5 < 0) {
            this.intValue5 = Math.clamp((long)(TextDrawing.width(((NumberSetting)this.setting).rangeLabel()) + 10), 44, 96);
         }

         return this.intValue5;
      }
   }

   private int valueX() {
      return this.intValue + this.intValue2 - 4 - this.valueWidth();
   }

   private String valueText() {
      if (this.setting instanceof NumberSetting numberSetting4) {
         NumberSetting numberSetting5 = numberSetting4.getY();
         long l = Double.doubleToLongBits(numberSetting4.getValue());
         long l2 = numberSetting5 == null ? 0L : Double.doubleToLongBits(numberSetting5.getValue());
         if (this.text2 == null || this.longValue != l || this.longValue2 != l2) {
            this.text2 = !numberSetting4.hasSuffix() && numberSetting5 == null ? BigDecimal.valueOf(numberSetting4.getValue()).stripTrailingZeros().toPlainString() : numberSetting4.valueLabel();
            this.longValue = l;
            this.longValue2 = l2;
         }

         return this.text2;
      } else if (this.setting instanceof KeybindSetting keybindSetting) {
         return KeybindNames.nameOf(keybindSetting.getValue());
      } else {
         return this.setting instanceof ModeSetting modeSetting3 ? modeSetting3.getModeLabel(modeSetting3.getValue()) : this.setting.getValueAsString();
      }
   }

   public void layoutModes(int i11, int i12) {
      if (this.textInputWidget == null && this.setting instanceof ModeSetting modeSetting4) {
         this.strings = modeSetting4.getVisibleModes();
      }

      this.intValue12 = i11;
      this.intValue13 = i12;
      this.intValue7 = this.setting instanceof ModeSetting ? this.sliderX() : this.intValue;
      this.intValue9 = this.setting instanceof ModeSetting ? this.maxSliderWidth() : this.intValue2;
      int i13 = this.setting instanceof ModeSetting ? (this.textInputWidget == null ? 0 : 24) + Math.max(1, Math.min(8, this.strings.size())) * 20 : 80;
      this.intValue10 = Math.min(i13, Math.max(0, i12 - i11));
      int i14 = (int)Math.round((1.0 - this.animatedValue2.value(this.z ? 1.0 : 0.0, 160)) * 4.0);
      this.intValue8 = Math.clamp((long)(this.x + this.intValue3 + i14), i11, Math.max(i11, i12 - this.intValue10));
      if (this.setting instanceof ModeSetting) {
         this.intValue11 = Math.clamp((long)this.intValue11, 0, Math.max(0, this.strings.size() - Math.max(1, this.maxScroll())));
      }

      if (this.textInputWidget != null) {
         this.textInputWidget.intValue = this.intValue7 + 3;
         this.textInputWidget.x = this.intValue8 + 2;
         this.textInputWidget.intValue2 = Math.max(1, this.intValue9 - 6);
         this.textInputWidget.intValue3 = Math.max(0, this.inputHeight() - 4);
      }
   }

   public boolean contains2(double d, double d2) {
      return this.isHovered() && GuiTextureDrawing.contains(d, d2, this.intValue7, this.intValue8, this.intValue9, this.intValue10);
   }

   @Override
   public void render(DrawContext context2, int i15, int i16) {
      if (this.flag) {
         boolean flag13 = this.contains(i15, i16);
         double d3 = this.animatedValue.value(!flag13 && !this.y ? 0.0 : 1.0, 150);
         int i17 = ThemePalette.readableAccent(GuiTheme.animatedAccent(this.intValue), GuiTheme.intValue13);
         if (this.flag5 && this.setting instanceof BooleanSetting booleanSetting2) {
            double d6 = this.animatedValue3.value(booleanSetting2.getValue() ? 1.0 : 0.0, 150);
            int i22 = ThemePalette.readableAccent(GuiTheme.animatedAccent(this.intValue), GuiTheme.intValue4 | 0xFF000000);
            int i24 = ColorMath.lerpColor(GuiTheme.intValue11 | 0xFF000000, GuiTheme.intValue5 | 0xFF000000, d3);
            int i25 = ColorMath.lerpColor(i24, i22, d6);
            int i27 = GuiTheme.isLight() ? this.intValue3 / 2 : 7;
            if (d6 > 0.01) {
               GuiDrawing.fillRoundedF(context2, this.intValue, this.x, this.intValue2, this.intValue3, i27, 5.0F, ColorMath.withAlpha(i22, 0.22 * d6));
            }

            GuiDrawing.fillRounded(context2, this.intValue, this.x, this.intValue2, this.intValue3, i27, i25);
            GuiDrawing.drawTrackColor(context2, this.intValue, this.x, this.intValue2, this.intValue3, i27, ColorMath.lerpColor(GuiTheme.intValue8, i22, d6));
            if (this.y && this.flag3) {
               GuiDrawing.drawButton(context2, this.intValue, this.x, this.intValue2, this.intValue3, i27);
            }

            this.drawLabel(context2, this.intValue2 - 16, this.intValue + 8, this.x + (this.intValue3 - 9) / 2, ThemePalette.controlInk(i25), i17);
         } else {
            if (d3 > 0.001 && GuiTheme.isLight()) {
               GuiDrawing.fillRounded(
                  context2, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue15 + 1, ColorMath.withAlpha(GuiTheme.intValue6, 0.028 * d3)
               );
            }

            this.drawLabel(
               context2,
               this.setting instanceof BooleanSetting
                  ? this.intValue2 - 42
                  : (this.isRange() ? this.intValue2 - this.valueWidth() - 16 : this.intValue2 / 2 - 12),
               this.intValue + 4,
               this.x + 7,
               GuiTheme.intValue6,
               i17
            );
            int i18 = this.y && this.flag3 ? 1 : 0;
            if (this.setting instanceof BooleanSetting booleanSetting3) {
               if (i18 != 0) {
                  GuiDrawing.drawButton(context2, this.intValue + this.intValue2 - 28, this.x + 6, 24, 13, 6);
               }

               GuiDrawing.drawCheckboxAnimated(
                  context2, this.intValue + this.intValue2 - 28, this.x + 6, this.animatedValue3.value(booleanSetting3.getValue() ? 1.0 : 0.0, 180)
               );
            } else if (this.setting instanceof NumberSetting numberSetting6) {
               GuiDrawing.drawPanelFaded(context2, this.valueX(), this.x + 3, this.valueWidth(), 20, !this.flag9 && i18 == 0 ? d3 * 0.3 : 1.0);
               String text9 = TextDrawing.ellipsize(this.flag9 ? this.text + "_" : this.valueText(), this.valueWidth() - 10);
               TextDrawing.drawRegular(
                  context2,
                  text9,
                  this.valueX() + this.valueWidth() - 6 - TextDrawing.width(text9),
                  this.x + 7,
                  this.flag9 ? GuiTheme.intValue6 : ColorMath.lerpColor(GuiTheme.intValue7, GuiTheme.intValue6, d3)
               );
               if (this.flag6) {
                  this.animatedValue4.snapTo(numberSetting6.getNormalizedValue());
               }

               double d4 = this.animatedValue4.value(numberSetting6.getNormalizedValue(), 160);
               NumberSetting numberSetting7 = this.getNumberSetting();
               if (GuiTheme.isLight()) {
                  double d7 = -1.0;
                  if (numberSetting7 != null) {
                     if (this.flag6) {
                        this.animatedValue5.snapTo(numberSetting7.getNormalizedValue());
                     }

                     d7 = this.animatedValue5.value(numberSetting7.getNormalizedValue(), 160);
                  }

                  this.drawSliderStyled(context2, d4, d7, Math.max(d3, this.flag6 ? 1.0 : 0.0), i17);
                  return;
               }

               GuiDrawing.fillRounded(context2, this.trackX(), this.labelX() + 1, this.sliderWidth(), 2, 1, GuiTheme.intValue8);
               if (numberSetting7 == null) {
                  GuiDrawing.fillRounded(context2, this.trackX(), this.labelX() + 1, (int)(this.sliderWidth() * d4), 2, 1, i17);
                  drawFocus(context2, this.trackX() + (int)(this.sliderWidth() * d4), this.labelX() + 2, d3);
               } else {
                  if (this.flag6) {
                     this.animatedValue5.snapTo(numberSetting7.getNormalizedValue());
                  }

                  double d5 = this.animatedValue5.value(numberSetting7.getNormalizedValue(), 160);
                  int i19 = (int)(this.sliderWidth() * d4);
                  int i20 = (int)(this.sliderWidth() * d5);
                  GuiDrawing.fillRounded(context2, this.trackX() + i19, this.labelX() + 1, Math.max(0, i20 - i19), 2, 1, i17);
                  drawFocus(context2, this.trackX() + i19, this.labelX() + 2, d3);
                  drawFocus(context2, this.trackX() + i20, this.labelX() + 2, d3);
               }
            } else {
               int i21 = this.sliderX();
               int i23 = this.maxSliderWidth();
               GuiDrawing.drawPanelFaded(context2, i21, this.x + 2, i23, 20, !this.z && !this.flag7 && i18 == 0 ? d3 * 0.3 : 1.0);
               if (this.setting instanceof TextSetting) {
                  this.textInputWidget2.bounds(i21, this.x + 2, i23);
                  this.textInputWidget2.intValue3 = 20;
                  if (!this.flag12) {
                     this.textInputWidget2.text = this.valueText();
                  }

                  this.textInputWidget2.render(context2, i15, i16);
               } else if (this.setting instanceof ColorSetting colorSetting) {
                  TextDrawing.drawRegular(
                     context2, TextDrawing.ellipsize(String.format("#%08X", colorSetting.getValue()), i23 - 28), i21 + 6, this.x + 6, GuiTheme.intValue7
                  );
                  GuiDrawing.fillRounded(context2, this.intValue + this.intValue2 - 23, this.x + 6, 14, 12, 3, colorSetting.getValue());
                  RoundedShapePipeline.drawRoundedOutline(
                     context2,
                     this.intValue + this.intValue2 - 23,
                     this.x + 6,
                     14.0F,
                     12.0F,
                     3.0F,
                     ColorMath.fade(GuiTheme.intValue26, 2.0),
                     ColorMath.fade(GuiTheme.intValue27, 2.5)
                  );
               } else {
                  int i26 = this.setting instanceof ModeSetting modeSetting5 ? drawModeIcon(context2, modeSetting5, modeSetting5.getValue(), i21 + 6, this.x + 4) : 0;
                  int i28 = this.setting instanceof KeybindSetting keybindSetting2 && keybindSetting2.getValue() < 0 ? 1 : 0;
                  TextDrawing.drawRegular(
                     context2,
                     TextDrawing.ellipsize(this.flag7 ? "Press key…" : this.valueText(), i23 - 22 - i26),
                     i21 + 6 + i26,
                     this.x + 6,
                     this.flag7 ? i17 : (i28 != 0 ? GuiTheme.intValue7 : GuiTheme.intValue6)
                  );
                  if (this.setting instanceof ModeSetting) {
                     GuiIcons.drawIcon(
                        context2, this.z ? GuiIcons.IDENTIFIER4 : GuiIcons.IDENTIFIER3, this.intValue + this.intValue2 - 20, this.x + 5, 14, GuiTheme.intValue7
                     );
                  }
               }
            }
         }
      }
   }

   private void drawSliderStyled(DrawContext context3, double d8, double d9, double d10, int i29) {
      String text10 = GuiTheme.getLook().slider();
      switch (text10) {
         case "Minimal":
         case "Classic":
            this.drawSlider(context3, d8, d9, d10, i29, GuiTheme.getLook().slider().equals("Classic"));
            return;
         default:
            float f11 = this.labelX() + 2;
            float f12 = this.sliderWidth();
            float f = this.trackX();
            float f2 = 6.0F + (float)d10;
            float f3 = f2 / 2.0F;
            float f4 = f11 - f3;
            int i30 = d9 >= 0.0 ? 1 : 0;
            RoundedShapePipeline.fillRounded(context3, f, f4, f12, f2, f3, ColorMath.withAlpha(GuiTheme.intValue6, 0.1));
            RoundedShapePipeline.drawRoundedOutline(
               context3, f, f4, f12, f2, f3, ColorMath.withAlpha(GuiTheme.intValue8, 0.5), ColorMath.withAlpha(GuiTheme.intValue8, 0.5)
            );
            float f5 = i30 != 0 ? (float)(f12 * Math.min(d8, d9)) : 0.0F;
            float f6 = (float)(f12 * (i30 != 0 ? Math.max(d8, d9) : d8));
            float f7 = f + Math.max(0.0F, Math.min(f5 - f3, f12 - f2));
            float f8 = f + Math.min(f12, Math.max(f6 + f3, f5 + f2));
            float f9 = Math.max(f2, f8 - f7);
            int i31 = ColorMath.lerpColor(i29, GuiTheme.intValue2 | 0xFF000000, 0.6);
            if (d10 > 0.01) {
               GuiDrawing.fillRoundedF(context3, f7, f4, f9, f2, f3, 5.0F, ColorMath.withAlpha(i29, 0.35 * d10));
            }

            RoundedShapePipeline.drawRotated(context3, f7, f4, f9, f2, f3, i31, i29);
            RoundedShapePipeline.drawContour(context3, f7, f4, f9, f2 / 2.0F, f3, 956301311, 16777215);
            float f10 = f2 - 2.5F;
            if (i30 != 0) {
               drawKnob(context3, f7 + f3, f11, f10, this.flag6 && this.intValue4 == 1 ? 1.0 : 0.0, i29);
               drawKnob(context3, f7 + f9 - f3, f11, f10, this.flag6 && this.intValue4 == 2 ? 1.0 : 0.0, i29);
            } else {
               drawKnob(context3, f7 + f9 - f3, f11, f10, this.flag6 ? 1.0 : 0.0, i29);
            }
      }
   }

   private void drawSlider(DrawContext context4, double d11, double d12, double d13, int i32, boolean flag14) {
      float f13 = this.labelX() + 2;
      float f14 = this.sliderWidth();
      float f15 = this.trackX();
      float f16 = flag14 ? 4.0F : 2.5F + (float)d13;
      float f17 = f13 - f16 / 2.0F;
      int i33 = d12 >= 0.0 ? 1 : 0;
      RoundedShapePipeline.fillRounded(context4, f15, f17, f14, f16, f16 / 2.0F, ColorMath.withAlpha(GuiTheme.intValue6, flag14 ? 0.14 : 0.16));
      float f18 = i33 != 0 ? (float)(f14 * Math.min(d11, d12)) : 0.0F;
      float f19 = (float)(f14 * (i33 != 0 ? Math.max(d11, d12) : d11));
      float f20 = Math.max(f16, f19 - f18);
      if (flag14) {
         if (d13 > 0.01) {
            GuiDrawing.fillRoundedF(context4, f15 + f18, f17, f20, f16, f16 / 2.0F, 5.0F, ColorMath.withAlpha(i32, 0.4 * d13));
         }

         RoundedShapePipeline.drawRotated(
            context4, f15 + f18, f17, f20, f16, f16 / 2.0F, ColorMath.lerpColor(i32, GuiTheme.intValue2 | 0xFF000000, 0.6), i32
         );
      } else {
         RoundedShapePipeline.fillRounded(context4, f15 + f18, f17, f20, f16, f16 / 2.0F, i32);
      }

      float f21 = (flag14 ? 7 : 6) + 2.0F * (float)d13;
      if (i33 != 0) {
         drawSwitch(context4, f15 + f18, f13, f21, i32, flag14);
      }

      drawSwitch(context4, f15 + f19, f13, f21, i32, flag14);
   }

   private static void drawSwitch(DrawContext context5, float f22, float f23, float f24, int i34, boolean flag15) {
      float f25 = f22 - f24 / 2.0F;
      float f26 = f23 - f24 / 2.0F;
      RoundedShapePipeline.drawRounded(context5, f25, f26, f24, f24, f24 / 2.0F, 1.5F, 1073741824, 1342177280);
      RoundedShapePipeline.fillRounded(context5, f25, f26, f24, f24, f24 / 2.0F, flag15 ? -1 : GuiTheme.intValue13 | 0xFF000000);
      RoundedShapePipeline.drawRoundedFill(context5, f25, f26, f24, f24, f24 / 2.0F, i34);
   }

   private static void drawKnob(DrawContext context6, float f27, float f28, float f29, double d14, int i35) {
      float f30 = f27 - f29 / 2.0F;
      float f31 = f28 - f29 / 2.0F;
      RoundedShapePipeline.drawRounded(context6, f30, f31, f29, f29, f29 / 2.0F, 1.5F, 1174405120, 1375731712);
      if (d14 > 0.01) {
         GuiDrawing.fillRoundedF(context6, f30, f31, f29, f29, f29 / 2.0F, 5.0F, ColorMath.withAlpha(i35, 0.45 * d14));
      }

      RoundedShapePipeline.fillRounded(context6, f30, f31, f29, f29, f29 / 2.0F, -1);
   }

   private static void drawFocus(DrawContext context7, int i36, int i37, double d15) {
      int i38 = 8 + (int)Math.round(d15);
      RoundedShapePipeline.fillRounded(context7, i36 - i38 / 2 - 1, i37 - i38 / 2 - 1, i38 + 2, i38 + 2, i38 / 2.0F + 1.0F, 855638016);
      RoundedShapePipeline.fillRounded(context7, i36 - i38 / 2, i37 - i38 / 2, i38, i38, i38 / 2.0F, -723722);
   }

   public void render2(DrawContext context8, int i39, int i40) {
      if (this.isHovered()) {
         try (GuiScaleScope guiScaleScope = GuiScaleScope.push(this.animatedValue2.value(1.0, 160))) {
            boolean flag16 = GuiTheme.isLight();
            if (flag16) {
               GuiDrawing.drawOutlined(context8, this.intValue7, this.intValue8, this.intValue9, this.intValue10, GuiTheme.intValue16, GuiTheme.intValue12, 1.0);
            } else {
               GuiDrawing.drawSunken(context8, this.intValue7, this.intValue8, this.intValue9, this.intValue10);
               GuiDrawing.drawSurface(context8, this.intValue7, this.intValue8, this.intValue9, this.intValue10, GuiTheme.intValue15, GuiTheme.intValue12, 1.0);
            }

            context8.enableScissor(this.intValue7, this.intValue8, this.intValue7 + this.intValue9, this.intValue8 + this.intValue10);

            try {
               if (this.setting instanceof ModeSetting modeSetting6) {
                  if (this.textInputWidget != null) {
                     this.textInputWidget.render(context8, i39, i40);
                  }

                  int i47 = this.intValue8 + this.inputHeight();
                  int i48 = Math.min(this.strings.size() - this.intValue11, this.maxScroll());
                  if (this.strings.isEmpty() && this.maxScroll() > 0) {
                     TextDrawing.drawRegular(context8, "No matching blocks", this.intValue7 + 8, i47 + 6, GuiTheme.intValue7);
                  }

                  for (int i49 = 0; i49 < i48; i49++) {
                     String text11 = this.strings.get(i49 + this.intValue11);
                     int i50 = i47 + i49 * 20;
                     boolean flag17 = GuiTextureDrawing.contains(i39, i40, this.intValue7, i50, this.intValue9, 20);
                     boolean flag18 = modeSetting6.is(text11);
                     int i51 = flag17 || this.textInputWidget != null && this.intValue14 == i49 + this.intValue11 ? 1 : 0;
                     if (flag16 && flag18) {
                        GuiDrawing.fillRounded(
                           context8,
                           this.intValue7 + 2,
                           i50 + 1,
                           this.intValue9 - 4,
                           18,
                           GuiTheme.intValue15,
                           GuiTheme.hoverColor(this.intValue7, i51 != 0 ? 1.3 : 1.0)
                        );
                     } else if (i51 != 0 || flag18) {
                        GuiDrawing.fillRounded(
                           context8,
                           this.intValue7 + 2,
                           i50 + 1,
                           this.intValue9 - 4,
                           18,
                           GuiTheme.intValue15,
                           flag16 ? ColorMath.withAlpha(GuiTheme.intValue6, 0.08) : GuiTheme.intValue5
                        );
                     }

                     int i46 = drawModeIcon(context8, modeSetting6, text11, this.intValue7 + 8, i50 + 2);
                     TextDrawing.drawRegular(
                        context8,
                        TextDrawing.ellipsize(modeSetting6.getModeLabel(text11), this.intValue9 - 16 - i46),
                        this.intValue7 + 8 + i46,
                        i50 + 6,
                        !flag18 && !flag17 ? ColorMath.lerpColor(GuiTheme.intValue7, GuiTheme.intValue6, 0.5) : GuiTheme.intValue6
                     );
                  }

                  GuiDrawing.drawAccentBar(
                     context8, this.intValue7 + this.intValue9 - 3, i47, this.maxScroll() * 20, this.strings.size() * 20, this.intValue11 * 20
                  );
               } else if (this.setting instanceof ColorSetting colorSetting2) {
                  float[] fs = Color.RGBtoHSB(colorSetting2.getValue() >> 16 & 0xFF, colorSetting2.getValue() >> 8 & 0xFF, colorSetting2.getValue() & 0xFF, null);
                  String[] texts = new String[]{"H", "S", "V", "A"};
                  int i41 = Math.max(1, this.intValue9 - 28);

                  for (int i42 = 0; i42 < 4; i42++) {
                     int i43 = this.intValue8 + 6 + i42 * 18;
                     TextDrawing.drawRegular(context8, texts[i42], this.intValue7 + 5, i43, GuiTheme.intValue7);

                     for (int i44 = 0; i44 < i41; i44 += 3) {
                        float f32 = (float)i44 / i41;

                        int i45 = switch (i42) {
                           case 0 -> ColorMath.HSBtoRGB(f32, 1.0F, 1.0F);
                           case 1 -> ColorMath.HSBtoRGB(fs[0], f32, fs[2]);
                           case 2 -> ColorMath.HSBtoRGB(fs[0], fs[1], f32);
                           default -> ColorMath.lerpColor(GuiTheme.intValue3, colorSetting2.getValue() | 0xFF000000, f32);
                        };
                        GuiTextureDrawing.fill(context8, this.intValue7 + 20 + i44, i43, Math.min(3, i41 - i44), 10, i45);
                     }

                     float f33 = i42 < 3 ? fs[i42] : (colorSetting2.getValue() >>> 24) / 255.0F;
                     GuiTextureDrawing.fillAt(context8, this.intValue7 + 19 + (int)(f33 * i41), i43 - 1, 3, 12, GuiTheme.intValue6);
                  }
               }
            } finally {
               context8.disableScissor();
            }

            if (!flag16) {
               RoundedShapePipeline.drawRoundedOutline(
                  context8,
                  this.intValue7,
                  this.intValue8,
                  this.intValue9,
                  this.intValue10,
                  GuiTheme.intValue15,
                  ColorMath.fade(GuiTheme.intValue26, 1.5),
                  ColorMath.fade(GuiTheme.intValue27, 1.5)
               );
            }
         }
      }
   }

   private static int drawModeIcon(DrawContext context9, ModeSetting modeSetting7, String text12, int i52, int i53) {
      int i54 = modeSetting7.drawModeIcon(context9, text12, i52, i53);
      if (i54 > 0) {
         return i54;
      } else {
         ItemStack stack = modeSetting7.getModeIcon(text12);
         if (stack.isEmpty()) {
            return 0;
         } else {
            context9.drawItem(stack, i52, i53);
            return 18;
         }
      }
   }

   public boolean mouseClicked(double d16, double d17, int i55) {
      if (!this.contains2(d16, d17)) {
         return false;
      } else if (i55 != 0) {
         return true;
      } else {
         if (this.setting instanceof ModeSetting modeSetting8) {
            if (this.textInputWidget != null && d17 < this.intValue8 + this.inputHeight()) {
               this.textInputWidget.click(d16, d17, i55);
               return true;
            }

            int i56 = (int)(d17 - this.intValue8 - this.inputHeight()) / 20;
            if (i56 < 0 || i56 >= this.maxScroll() || i56 + this.intValue11 >= this.strings.size()) {
               return true;
            }

            this.selectMode(modeSetting8, this.strings.get(i56 + this.intValue11));
            this.release2();
            GuiSounds.play(GuiSounds.Sound.CLICK);
         } else if (this.setting instanceof ColorSetting) {
            this.intValue6 = Math.clamp((long)((int)(d17 - this.intValue8 - 6.0) / 18), 0, 3);
            this.flag6 = true;
            this.drag(d16, d17);
         }

         return true;
      }
   }

   private void selectMode(ModeSetting modeSetting9, String text13) {
      try {
         modeSetting9.setValue(text13);
      } catch (IllegalArgumentException e) {
         FakeSpawner fakeSpawner = FakeSpawner.getFakeSpawner();
         if (fakeSpawner == null || !fakeSpawner.itemSettings().contains(modeSetting9)) {
            throw e;
         }

         ChatMessages.show(Text.literal(e.getMessage()), true);
      }
   }

   public void scroll(double d18) {
      if (this.setting instanceof ModeSetting) {
         this.intValue11 -= (int)d18;
         this.layoutModes(this.intValue12, this.intValue13);
      }
   }

   @Override
   public boolean click(double d19, double d20, int i57) {
      if (!this.contains(d19, d20)) {
         return false;
      } else {
         this.y = true;
         if (i57 == 2 && this.getModule() != null && !this.flag8) {
            this.flag9 = false;
            this.flag12 = false;
            this.flag7 = false;
            this.release2();
            if (this.textInputWidget2 != null) {
               this.textInputWidget2.reset();
            }

            this.flag8 = true;
            GuiSounds.play(GuiSounds.Sound.CLICK);
            return true;
         } else if (i57 == 1) {
            this.flag9 = false;
            this.flag12 = false;
            this.flag7 = false;
            this.flag8 = false;
            if (this.textInputWidget2 != null) {
               this.textInputWidget2.reset();
            }

            if (this.setting instanceof ModeSetting modeSetting11) {
               this.selectMode(modeSetting11, modeSetting11.getDefaultValue());
            } else {
               this.setting.reset();
            }

            if (this.getNumberSetting() != null) {
               this.getNumberSetting().reset();
            }

            GuiSounds.play(GuiSounds.Sound.CLICK);
            return true;
         } else if (i57 != 0) {
            return false;
         } else if (this.flag8) {
            this.flag8 = false;
            return true;
         } else {
            if (this.setting instanceof BooleanSetting booleanSetting4) {
               booleanSetting4.toggle();
               GuiSounds.play(booleanSetting4.getValue() ? GuiSounds.Sound.INSTANCE : GuiSounds.Sound.OFF);
            } else if (this.setting instanceof NumberSetting numberSetting8) {
               if (this.getNumberSetting() != null) {
                  if (d20 >= this.x + 22) {
                     double d21 = this.valueAt(d19);
                     this.intValue4 = Math.abs(d21 - numberSetting8.getValue()) > Math.abs(d21 - this.getNumberSetting().getValue()) ? 2 : 1;
                     this.flag6 = true;
                     this.drag(d19, d20);
                  }
               } else if (this.isRange() ? !(d20 < this.x + 24) || !(d19 >= this.valueX() - 4) : !(d19 >= this.valueX() - 4)) {
                  if (this.isRange() ? d20 >= this.x + 22 : d19 >= this.sliderX() - 4) {
                     this.commitEdit();
                     this.flag6 = true;
                     this.drag(d19, d20);
                  }
               } else {
                  this.text = numberSetting8.getEditValueAsString();
                  this.flag9 = true;
                  this.flag10 = true;
               }
            } else if (this.setting instanceof ModeSetting modeSetting10) {
               this.z = !this.z;
               GuiSounds.play(this.z ? GuiSounds.Sound.SETTINGS_OPEN : GuiSounds.Sound.SETTINGS_CLOSE);
               if (this.textInputWidget != null) {
                  this.textInputWidget.text = "";
                  this.textInputWidget.y = this.z;
               }

               this.strings = modeSetting10.getVisibleModes();
               this.intValue14 = Math.max(0, this.strings.indexOf(modeSetting10.getValue()));
               this.intValue11 = Math.max(0, this.intValue14 - 2);
               this.layoutModes(this.intValue12, this.intValue13);
            } else if (this.setting instanceof ColorSetting) {
               this.z = !this.z;
               GuiSounds.play(this.z ? GuiSounds.Sound.SETTINGS_OPEN : GuiSounds.Sound.SETTINGS_CLOSE);
            } else if (this.setting instanceof TextSetting) {
               this.textInputWidget2.bounds(this.sliderX(), this.x + 2, this.maxSliderWidth());
               this.textInputWidget2.intValue3 = 20;
               this.textInputWidget2.text = this.valueText();
               this.flag12 = true;
               this.textInputWidget2.click(this.sliderX() + 2, this.x + 4, 0);
               this.textInputWidget2.markDirty();
            } else if (this.setting instanceof KeybindSetting) {
               this.flag7 = true;
               GuiSounds.play(GuiSounds.Sound.CLICK);
            }

            return true;
         }
      }
   }

   @Override
   public void drag(double d22, double d23) {
      if (this.flag6) {
         if (this.getNumberSetting() != null) {
            if (this.dragSlider(this.valueAt(d22))) {
               GuiSounds.play(GuiSounds.Sound.SLIDER);
            }
         } else if (this.setting instanceof NumberSetting numberSetting9) {
            double d24 = numberSetting9.getValue();
            numberSetting9.setNormalizedValue((d22 - this.trackX()) / this.sliderWidth());
            if (d24 != numberSetting9.getValue()) {
               GuiSounds.play(GuiSounds.Sound.SLIDER);
            }
         }

         if (this.setting instanceof ColorSetting colorSetting3) {
            double d25 = Math.clamp((d22 - this.intValue7 - 20.0) / Math.max(1, this.intValue9 - 28), 0.0, 1.0);
            int i58 = colorSetting3.getValue();
            float[] fs2 = Color.RGBtoHSB(i58 >> 16 & 0xFF, i58 >> 8 & 0xFF, i58 & 0xFF, null);
            if (this.intValue6 < 3) {
               fs2[this.intValue6] = (float)d25;
            }

            int i59 = this.intValue6 == 3 ? (int)(d25 * 255.0) : i58 >>> 24;
            colorSetting3.setValue(ColorMath.HSBtoRGB(fs2[0], fs2[1], fs2[2]) & 16777215 | i59 << 24);
            if (i58 != colorSetting3.getValue()) {
               GuiSounds.play(GuiSounds.Sound.SLIDER);
            }
         }
      }
   }

   private double valueAt(double d26) {
      NumberSetting numberSetting10 = (NumberSetting)this.setting;
      return numberSetting10.getMin() + Math.clamp((d26 - this.trackX()) / this.sliderWidth(), 0.0, 1.0) * (numberSetting10.getMax() - numberSetting10.getMin());
   }

   private boolean dragSlider(double d27) {
      NumberSetting numberSetting11 = (NumberSetting)this.setting;
      NumberSetting numberSetting12 = this.getNumberSetting();
      double d28 = numberSetting11.getValue();
      double d29 = numberSetting12.getValue();
      if (this.intValue4 == 1) {
         numberSetting11.setClampedValue(Math.min(d27, numberSetting12.getValue()));
      } else {
         numberSetting12.setClampedValue(Math.max(d27, numberSetting11.getValue()));
      }

      return d28 != numberSetting11.getValue() || d29 != numberSetting12.getValue();
   }

   private void commitEdit() {
      if (this.flag9) {
         try {
            ((NumberSetting)this.setting).setFromEditString(this.text);
         } catch (IllegalArgumentException e2) {
         }

         this.flag9 = false;
      }
   }

   private void commitText() {
      if (this.flag12 && this.setting instanceof TextSetting textSetting2) {
         try {
            textSetting2.setText(this.textInputWidget2.text);
         } catch (IllegalArgumentException e3) {
         }

         this.flag12 = false;
         this.textInputWidget2.reset();
      }
   }

   @Override
   public void release() {
      this.flag6 = false;
   }

   public void blur() {
      super.reset();
      this.flag7 = false;
      this.flag8 = false;
      this.release2();
      this.commitEdit();
      this.commitText();
   }

   public boolean isFocused() {
      return this.y && (this.flag9 || this.flag12 || this.flag7 || this.flag8 || this.z && this.textInputWidget != null);
   }

   public boolean captureMouse(int i60) {
      if (this.y && KeybindNames.isExtraMouseButton(i60)) {
         int i61 = KeybindNames.fromMouseButton(i60);
         if (this.flag7 && this.setting instanceof KeybindSetting keybindSetting3) {
            keybindSetting3.bind(i61);
            this.flag7 = false;
            GuiSounds.play(GuiSounds.Sound.CLICK);
            return true;
         } else if (this.flag8) {
            this.flag8 = false;
            this.bindShortcut(i61);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean character(int i62) {
      if (this.y && this.flag12) {
         return this.textInputWidget2.character(i62);
      } else if (this.y && this.z && this.textInputWidget != null) {
         return this.textInputWidget.character(i62);
      } else if (this.y && this.flag9 && "0123456789.-+eE".indexOf(i62) >= 0) {
         if (this.flag10) {
            this.text = "";
            this.flag10 = false;
         }

         if (this.text.length() < 24) {
            this.text = this.text + (char)i62;
            GuiSounds.play(GuiSounds.Sound.TYPING);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int i63) {
      if (!this.y) {
         return false;
      } else if (this.flag12) {
         if (i63 == 256) {
            this.flag12 = false;
            this.textInputWidget2.reset();
            return true;
         } else if (i63 != 257 && i63 != 335) {
            return this.textInputWidget2.key(i63);
         } else {
            this.commitText();
            return true;
         }
      } else if (this.flag7 && this.setting instanceof KeybindSetting keybindSetting4) {
         keybindSetting4.bind(i63 != 256 && i63 != 261 ? i63 : -1);
         this.flag7 = false;
         return true;
      } else if (this.flag8) {
         this.flag8 = false;
         this.bindShortcut(i63 != 256 && i63 != 261 ? i63 : -1);
         return true;
      } else if (this.flag9) {
         if (i63 == 256) {
            this.flag9 = false;
         } else if (i63 == 257) {
            this.commitEdit();
         } else if (i63 == 259) {
            this.text = !this.flag10 && !this.text.isEmpty() ? this.text.substring(0, this.text.length() - 1) : "";
            this.flag10 = false;
         }

         return true;
      } else if (this.z && i63 == 256) {
         this.release2();
         return true;
      } else if (this.z && this.textInputWidget != null && this.setting instanceof ModeSetting modeSetting13) {
         if (i63 == 264 || i63 == 265) {
            this.intValue14 = Math.clamp((long)(this.intValue14 + (i63 == 264 ? 1 : -1)), 0, Math.max(0, this.strings.size() - 1));
            if (this.intValue14 < this.intValue11) {
               this.intValue11 = this.intValue14;
            } else if (this.intValue14 >= this.intValue11 + Math.max(1, this.maxScroll())) {
               this.intValue11 = this.intValue14 - Math.max(1, this.maxScroll()) + 1;
            }

            this.layoutModes(this.intValue12, this.intValue13);
            return true;
         } else if (i63 != 257 && i63 != 335) {
            return this.textInputWidget.key(i63);
         } else {
            if (!this.strings.isEmpty()) {
               this.selectMode(modeSetting13, this.strings.get(this.intValue14));
               this.release2();
               GuiSounds.play(GuiSounds.Sound.CLICK);
            }

            return true;
         }
      } else if (this.setting instanceof ModeSetting modeSetting12 && this.z && (i63 == 264 || i63 == 265)) {
         List list = modeSetting12.getVisibleModes();
         int i64 = Math.clamp((long)(list.indexOf(modeSetting12.getValue()) + (i63 == 264 ? 1 : -1)), 0, list.size() - 1);
         this.selectMode(modeSetting12, (String)list.get(i64));
         this.intValue11 = Math.max(0, i64 - 2);
         this.layoutModes(this.intValue12, this.intValue13);
         return true;
      } else if (this.setting instanceof NumberSetting numberSetting13 && this.getNumberSetting() != null && (i63 == 262 || i63 == 263)) {
         double d31 = this.intValue4 == 1 ? numberSetting13.getValue() : this.getNumberSetting().getValue();
         if (this.dragSlider(d31 + (i63 == 262 ? 1 : -1) * numberSetting13.getStep())) {
            GuiSounds.play(GuiSounds.Sound.SLIDER);
         }

         return true;
      } else if (!(this.setting instanceof NumberSetting numberSetting14 && (i63 == 262 || i63 == 263))) {
         return i63 != 257 && i63 != 32 ? false : this.click(this.flag5 ? this.intValue + this.intValue2 / 2.0 : this.intValue + 2, this.x + 2, 0);
      } else {
         double d30 = numberSetting14.getValue();
         numberSetting14.setClampedValue(d30 + (i63 == 262 ? 1 : -1) * numberSetting14.getStep());
         if (d30 != numberSetting14.getValue()) {
            GuiSounds.play(GuiSounds.Sound.SLIDER);
         }

         return true;
      }
   }
}
