package com.larpclient;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class ActionButton extends GuiWidget {
   public String text;
   public boolean flag4;
   public boolean flag5;
   public boolean flag6;
   public boolean flag7;
   public boolean flag8;
   public boolean flag9;
   public Boolean booleanValue;
   public Runnable z;
   public GuiSounds.Sound sound = GuiSounds.Sound.CLICK;
   public String text2 = "";
   public String text3 = "";
   public String text4 = "";
   public boolean flag10;
   public boolean flag11;
   public boolean flag12;
   public boolean flag13;
   public boolean flag14;
   public boolean flag15;
   public boolean flag16;
   public double doubleValue = 1.0;
   public double doubleValue2 = 1.0;
   public boolean flag17;
   private final Runnable runnable;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue2 = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue3 = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue4 = new AnimatedValue(0.0);
   private boolean flag18;
   private ThemePalette themePalette = ThemePalette.atAsMi(0.0, 0.0, GuiTheme.animatedAccent(this.intValue));
   private long longValue;
   private long longValue2;
   private float floatValue;
   private float floatValue2;
   private float floatValue3;

   public ThemePalette getThemePalette() {
      return this.themePalette;
   }

   public float getPressAmount() {
      return this.floatValue3;
   }

   public double animatedProgress(int i, int i2) {
      return this.animatedValue.value(this.contains(i, i2) || this.y && this.flag3 ? 1.0 : 0.0, 160);
   }

   public ActionButton(String text5, Runnable task) {
      this.text = text5;
      this.runnable = task;
   }

   public static int preferredWidth(int i3) {
      return (i3 < 144 ? 18 : 34) + 14;
   }

   public int labelWidth() {
      return Math.max(1, this.intValue2 - (this.flag11 ? 82 : 54));
   }

   public int iconX() {
      return this.x + (this.intValue3 - 13) / 2;
   }

   @Override
   public void render(DrawContext context, int i4, int i5) {
      if (this.flag) {
         double d = this.animatedProgress(i4, i5);
         double d2 = this.animatedValue2.value(this.flag4 && !this.flag9 ? 1.0 : 0.0, 180);
         double d3 = this.animatedValue4.value(System.nanoTime() < this.longValue ? 1.0 : 0.0, 100);
         if (this.flag15) {
            int i12 = this.flag7
               ? (this.flag8 ? -24915 : ThemePalette.readableAccent(GuiTheme.animatedAccent(this.intValue), GuiTheme.intValue13))
               : GuiTheme.intValue11;
            if (!this.flag2) {
               d = 0.0;
            }

            int i13 = GuiTheme.intValue15;
            if (this.flag7 && GuiTheme.isLight()) {
               GuiDrawing.fillRoundedF(context, this.intValue, this.x, this.intValue2, this.intValue3, i13, 5.0F, ColorMath.withAlpha(i12, 0.18 + 0.14 * d));
            }

            if (!this.flag7 && GuiTheme.isLight()) {
               if (d > 0.001) {
                  GuiDrawing.fillRounded(
                     context, this.intValue, this.x, this.intValue2, this.intValue3, i13, ColorMath.withAlpha(GuiTheme.intValue6, d * 0.045)
                  );
               }

               RoundedShapePipeline.drawRoundedOutline(
                  context,
                  this.intValue,
                  this.x,
                  this.intValue2,
                  this.intValue3,
                  i13,
                  ColorMath.fade(GuiTheme.intValue26, 1.3 + d * 0.7),
                  ColorMath.fade(GuiTheme.intValue27, 1.6 + d * 0.9)
               );
            } else {
               GuiDrawing.fillRounded(
                  context, this.intValue, this.x, this.intValue2, this.intValue3, i13, ColorMath.lerpColor(i12, GuiTheme.intValue5, d * 0.15)
               );
            }

            int i17 = !this.flag2
               ? GuiTheme.intValue10
               : (this.flag7 ? ThemePalette.controlInk(i12) : (this.flag8 ? -24915 : ColorMath.lerpColor(GuiTheme.intValue7, GuiTheme.intValue6, d)));
            if (!this.text3.isEmpty()) {
               GuiIcons.drawIcon(context, GuiIcons.icon(this.text3), this.intValue + (this.intValue2 - 10) / 2, this.x + (this.intValue3 - 10) / 2, 10, i17);
            } else {
               String text7 = TextDrawing.ellipsizeRole(this.text, this.intValue2 - 8, TextDrawing.Role.HELP);
               int i19 = GuiTheme.isLight()
                  ? this.intValue + (this.intValue2 - TextDrawing.widthOfRole(text7, TextDrawing.Role.HELP)) / 2
                  : this.intValue + 4;
               TextDrawing.drawRole(context, text7, i19, this.x + (this.intValue3 - TextDrawing.Role.HELP.lineHeight()) / 2, i17, TextDrawing.Role.HELP);
            }

            if (this.y && this.flag3) {
               GuiDrawing.drawButton(context, this.intValue, this.x, this.intValue2, this.intValue3, i13);
            }
         } else if (this.flag14) {
            int i11 = GuiTheme.isLight() ? GuiTheme.intValue19 : 6;
            if (GuiTheme.isLight()) {
               GuiDrawing.drawOutlined(
                  context,
                  this.intValue,
                  this.x,
                  this.intValue2,
                  this.intValue3,
                  i11,
                  ColorMath.lerpColor(GuiTheme.intValue4, GuiTheme.intValue5, d),
                  0.4 + 0.6 * d
               );
            } else {
               GuiDrawing.fillRounded(
                  context, this.intValue, this.x, this.intValue2, this.intValue3, i11, ColorMath.lerpColor(GuiTheme.intValue13, GuiTheme.intValue5, d * 0.35)
               );
            }

            int i6 = preferredWidth(this.intValue2);
            int i16 = i6 - 14;
            GuiDrawing.fillRounded(context, this.intValue + 7, this.x + 7, i16, i16, 6, GuiTheme.intValue12);
            context.drawTexture(
               RenderPipelines.GUI_TEXTURED,
               Identifier.of("minecraft", "textures/misc/unknown_server.png"),
               this.intValue + 7,
               this.x + 7,
               0.0F,
               0.0F,
               i16,
               i16,
               64,
               64,
               64,
               64,
               GuiScaleScope.apply(-1)
            );
            TextDrawing.drawRole(
               context,
               TextDrawing.ellipsizeRole(this.text, this.intValue2 - i6 - 7, TextDrawing.Role.MODULE),
               this.intValue + i6,
               this.x + 6,
               GuiTheme.intValue6,
               TextDrawing.Role.MODULE
            );
            TextDrawing.drawRole(
               context,
               TextDrawing.ellipsizeRole(this.text2, this.intValue2 - i6 - 7, TextDrawing.Role.HELP),
               this.intValue + i6,
               this.x + 19,
               GuiTheme.intValue7,
               TextDrawing.Role.HELP
            );
            if (this.y && this.flag3) {
               GuiDrawing.drawButton(context, this.intValue, this.x, this.intValue2, this.intValue3, i11);
            }
         } else if (this.flag12) {
            this.drawLabel(context, d, d3);
         } else if (this.flag13) {
            this.drawIcon(context, d, d2, d3);
         } else {
            if (!this.flag18 && this.booleanValue != null) {
               this.animatedValue3.snapTo(this.booleanValue ? 1.0 : 0.0);
               this.flag18 = true;
            }

            double d4 = this.animatedValue3.value(Boolean.TRUE.equals(this.booleanValue) ? 1.0 : 0.0, 180);
            context.getMatrices().pushMatrix();

            try {
               if (this.flag10 && GuiTheme.isLight()) {
                  this.themePalette = ThemePalette.atAsMi(d4, d, GuiTheme.animatedAccent(this.intValue));
                  GuiTheme.Look look = GuiTheme.getLook();
                  int i18 = this.themePalette.accent();
                  boolean flag19 = look.enabled().equals("Glow");
                  int i20 = !flag19 && !look.enabled().equals("Tint") ? 0 : 1;
                  int i9 = GuiTheme.intValue19;
                  this.floatValue3 = look.hoverLift() ? (float)d : 0.0F;
                  if (this.floatValue3 > 0.01F && !look.card().equals("Flat")) {
                     RoundedShapePipeline.drawRounded(
                        context,
                        this.intValue,
                        this.x + 1.5F,
                        this.intValue2,
                        this.intValue3,
                        i9,
                        8.0F,
                        ColorMath.fade(GuiTheme.intValue22, 0.4 * this.floatValue3),
                        ColorMath.fade(GuiTheme.intValue22, 0.6 * this.floatValue3)
                     );
                  }

                  context.getMatrices().translate(0.0F, -this.floatValue3);
                  if (flag19 && d4 > 0.01) {
                     GuiDrawing.fillRoundedF(context, this.intValue, this.x, this.intValue2, this.intValue3, i9, 9.0F, ColorMath.withAlpha(i18, 0.14 * d4));
                  }

                  String text8 = look.card();
                  switch (text8) {
                     case "Outline":
                        if (d > 0.001) {
                           GuiDrawing.fillRounded(
                              context, this.intValue, this.x, this.intValue2, this.intValue3, i9, ColorMath.withAlpha(GuiTheme.intValue6, 0.035 * d)
                           );
                        }
                        break;
                     case "Flat":
                        GuiDrawing.fillRounded(
                           context, this.intValue, this.x, this.intValue2, this.intValue3, i9, ColorMath.fade(this.themePalette.background(), 0.75)
                        );
                        break;
                     default:
                        GuiDrawing.fillRounded(context, this.intValue, this.x, this.intValue2, this.intValue3, i9, this.themePalette.background());
                  }

                  if (i20 != 0 && d4 > 0.01) {
                     RoundedShapePipeline.drawRotated(
                        context,
                        this.intValue,
                        this.x,
                        this.intValue2 * 0.7F,
                        this.intValue3,
                        i9,
                        ColorMath.withAlpha(i18, (flag19 ? 0.15 : 0.22) * d4),
                        ColorMath.withAlpha(i18, 0.0)
                     );
                  }

                  if (!look.card().equals("Flat")) {
                     double d6 = (look.card().equals("Outline") ? 0.85 : 0.55) + 0.25 * d;
                     int i10 = ColorMath.lerpColor(
                        ColorMath.withAlpha(GuiTheme.intValue8, d6), ColorMath.withAlpha(i18, 0.55), i20 != 0 ? 0.8 * d4 : 0.0
                     );
                     RoundedShapePipeline.drawRoundedOutline(context, this.intValue, this.x, this.intValue2, this.intValue3, i9, i10, i10);
                  }

                  double d7 = (System.nanoTime() - this.longValue2) / 6.5E8;
                  if (look.ripple() && d7 < 1.0) {
                     float f = 10.0F + (float)AnimatedValue.Easing.CUBIC_OUT.apply(d7) * this.intValue2 * 0.9F;
                     RoundedShapePipeline.drawRoundedRect(
                        context,
                        this.intValue,
                        this.x,
                        this.intValue2,
                        this.intValue3,
                        i9,
                        this.floatValue,
                        this.floatValue2,
                        f,
                        ColorMath.withAlpha(i18, 0.22 * (1.0 - d7))
                     );
                  }

                  if (d2 > 0.001) {
                     GuiDrawing.fillRounded(
                        context, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue19, ColorMath.withAlpha(GuiTheme.intValue6, 0.045 * d2)
                     );
                     RoundedShapePipeline.drawRoundedOutline(
                        context,
                        this.intValue,
                        this.x,
                        this.intValue2,
                        this.intValue3,
                        GuiTheme.intValue19,
                        ColorMath.withAlpha(this.themePalette.accent(), 0.28 * d2),
                        ColorMath.withAlpha(this.themePalette.accent(), 0.18 * d2)
                     );
                     GuiDrawing.drawAnimatedBorder(
                        context, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue19, ColorMath.withAlpha(this.themePalette.accent(), d2)
                     );
                  }

                  int i21 = ColorMath.lerpColor(
                     ColorMath.lerpColor(this.themePalette.subtitle(), this.themePalette.title(), 0.75 + 0.25 * d), this.themePalette.title(), d4
                  );
                  if (look.enabled().equals("Text")) {
                     i21 = ColorMath.lerpColor(i21, i18, d4);
                  }

                  TextDrawing.drawRole(
                     context,
                     TextDrawing.ellipsizeRole(this.text, this.labelWidth(), TextDrawing.Role.MODULE),
                     this.intValue + 12,
                     this.x + this.intValue3 / 2 - 12,
                     i21,
                     TextDrawing.Role.MODULE
                  );
                  TextDrawing.drawRole(
                     context,
                     TextDrawing.ellipsizeRole(this.text2, this.labelWidth(), TextDrawing.Role.BODY),
                     this.intValue + 12,
                     this.x + this.intValue3 / 2 + 2,
                     this.themePalette.subtitle(),
                     TextDrawing.Role.BODY
                  );
                  GuiDrawing.drawToggle(context, this.intValue + this.intValue2 - 32, this.iconX(), d4, this.themePalette.accent(), this.themePalette.light());
               } else if (this.flag10) {
                  this.themePalette = ThemePalette.atAsMi(d4, d, GuiTheme.animatedAccent(this.intValue));
                  GuiDrawing.drawSurface(
                     context,
                     this.intValue,
                     this.x,
                     this.intValue2,
                     this.intValue3,
                     GuiTheme.intValue19,
                     ColorMath.lerpColor(this.themePalette.background(), GuiTheme.y, d2),
                     0.9 + d * 0.6
                  );
                  if (d2 > 0.001) {
                     RoundedShapePipeline.drawRoundedOutline(
                        context,
                        this.intValue,
                        this.x,
                        this.intValue2,
                        this.intValue3,
                        GuiTheme.intValue19,
                        ColorMath.withAlpha(GuiTheme.intValue6, 0.34 * d2),
                        ColorMath.withAlpha(GuiTheme.intValue6, 0.26 * d2)
                     );
                  }

                  TextDrawing.drawRole(
                     context,
                     TextDrawing.ellipsizeRole(this.text, this.labelWidth(), TextDrawing.Role.MODULE),
                     this.intValue + 12,
                     this.x + this.intValue3 / 2 - 12,
                     this.themePalette.title(),
                     TextDrawing.Role.MODULE
                  );
                  TextDrawing.drawRole(
                     context,
                     TextDrawing.ellipsizeRole(this.text2, this.labelWidth(), TextDrawing.Role.BODY),
                     this.intValue + 12,
                     this.x + this.intValue3 / 2 + 2,
                     this.themePalette.subtitle(),
                     TextDrawing.Role.BODY
                  );
                  if (this.flag5) {
                     GuiIcons.drawIcon(
                        context, GuiIcons.icon("star"), this.intValue + this.intValue2 - 27, this.x + (this.intValue3 - 11) / 2, 11, this.themePalette.accent()
                     );
                  } else {
                     GuiDrawing.drawToggle(
                        context, this.intValue + this.intValue2 - 32, this.iconX(), d4, this.themePalette.accent(), this.themePalette.light()
                     );
                  }
               } else if (this.flag16) {
                  if (d > 0.001) {
                     GuiDrawing.fillRounded(
                        context, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue15, ColorMath.withAlpha(GuiTheme.intValue6, d * 0.045)
                     );
                  }

                  RoundedShapePipeline.drawRoundedOutline(
                     context,
                     this.intValue,
                     this.x,
                     this.intValue2,
                     this.intValue3,
                     GuiTheme.intValue15,
                     ColorMath.fade(GuiTheme.intValue26, 1.3 + d * 0.7),
                     ColorMath.fade(GuiTheme.intValue27, 1.6 + d * 0.9)
                  );
                  String text6 = TextDrawing.ellipsize(this.text, Math.max(1, this.intValue2 - 12));
                  TextDrawing.drawRegular(
                     context,
                     text6,
                     this.intValue + (this.intValue2 - TextDrawing.width(text6)) / 2,
                     this.x + (this.intValue3 - 9) / 2,
                     this.flag2 ? ColorMath.lerpColor(GuiTheme.intValue7, GuiTheme.intValue6, d) : GuiTheme.intValue10
                  );
               } else {
                  if (this.flag6) {
                     double d5 = Math.max(d2, d * 0.6);
                     if (d5 > 0.001) {
                        GuiDrawing.fillRounded(
                           context,
                           this.intValue,
                           this.x,
                           this.intValue2,
                           this.intValue3,
                           GuiTheme.intValue15,
                           ColorMath.withAlpha(GuiTheme.intValue6, 0.065 * d5)
                        );
                     }
                  } else {
                     GuiDrawing.drawSurface(
                        context,
                        this.intValue,
                        this.x,
                        this.intValue2,
                        this.intValue3,
                        GuiTheme.intValue16,
                        ColorMath.lerpColor(GuiTheme.intValue4, GuiTheme.intValue5, Math.max(d2 * 0.65, d)),
                        0.9 + d * 0.6
                     );
                  }

                  int i14 = this.text3.isEmpty() ? 8 : 27;
                  int i7 = Math.min(13, Math.max(1, this.intValue3 - 2));
                  if (!this.text3.isEmpty()) {
                     GuiIcons.drawIcon(
                        context,
                        GuiIcons.icon(this.text3),
                        this.intValue + (this.text.isEmpty() ? (this.intValue2 - i7) / 2 : 8),
                        this.x + (this.intValue3 - i7) / 2,
                        i7,
                        this.flag4 ? GuiTheme.intValue6 : ColorMath.lerpColor(GuiTheme.intValue7, GuiTheme.intValue6, d)
                     );
                  }

                  int i8 = this.intValue2 - i14 - (this.booleanValue == null ? 8 : 34);
                  if (i8 > 4 && this.doubleValue2 > 0.001) {
                     if (this.flag17) {
                        context.enableScissor(this.intValue + i14, this.x, this.intValue + this.intValue2 - 8, this.x + this.intValue3);
                     }

                     try (GuiScaleScope guiScaleScope = GuiScaleScope.push(this.doubleValue2)) {
                        TextDrawing.drawRegular(
                           context,
                           this.flag17 ? this.text : TextDrawing.ellipsize(this.text, i8),
                           this.intValue + i14,
                           this.x + (this.text2.isEmpty() ? (this.intValue3 - 9) / 2 : 4),
                           this.flag2
                              ? (
                                 this.flag8
                                    ? -24915
                                    : (
                                       this.flag7
                                          ? GuiTheme.animatedAccent(this.intValue)
                                          : (this.flag9 && !this.flag4 ? ColorMath.lerpColor(GuiTheme.intValue7, GuiTheme.intValue6, d) : GuiTheme.intValue6)
                                    )
                              )
                              : GuiTheme.intValue7
                        );
                     } finally {
                        if (this.flag17) {
                           context.disableScissor();
                        }
                     }
                  }

                  if (!this.text2.isEmpty()) {
                     TextDrawing.drawRegular(context, TextDrawing.ellipsize(this.text2, this.intValue2 - 42), this.intValue + 8, this.x + 16, GuiTheme.intValue7);
                  }

                  if (this.booleanValue != null) {
                     GuiDrawing.drawCheckboxAnimated(context, this.intValue + this.intValue2 - 32, this.x + (this.intValue3 - 12) / 2, d4);
                  }
               }

               int i15 = this.flag10 ? GuiTheme.intValue19 : GuiTheme.intValue15;
               if (d3 > 0.001) {
                  GuiDrawing.fillRounded(
                     context, this.intValue, this.x, this.intValue2, this.intValue3, i15, ColorMath.withAlpha(GuiTheme.intValue6, d3 * 0.07)
                  );
               }

               if (this.y && this.flag3) {
                  GuiDrawing.drawButton(context, this.intValue, this.x, this.intValue2, this.intValue3, i15);
               }
            } finally {
               context.getMatrices().popMatrix();
            }
         }
      }
   }

   private void drawIcon(DrawContext context2, double d8, double d9, double d10) {
      double d11 = Math.max(d8, d10) * (1.0 - d9);
      if (d11 > 0.001) {
         GuiTextureDrawing.fillRounded(
            context2, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue17, ColorMath.withAlpha(GuiTheme.intValue6, 0.05 * d11)
         );
      }

      int i22 = ColorMath.lerpColor(GuiTheme.intValue7, GuiTheme.intValue6, 0.45);
      int i23 = ColorMath.lerpColor(ColorMath.lerpColor(i22, GuiTheme.intValue6, d8 * 0.85), GuiTheme.intValue6, d9);
      int i24 = Math.min(12, this.intValue3 - 2);
      int i25 = GuiTheme.readableAccent(this.intValue, GuiTheme.intValue13);
      if (ThemePalette.controlInk(GuiTheme.intValue13) == -1) {
         i25 = ColorMath.lerpColor(i25, -1, 0.12);
      }

      if (!this.text3.isEmpty()) {
         GuiIcons.drawIcon(
            context2,
            GuiIcons.icon(this.text3),
            this.intValue + 8,
            this.x + (this.intValue3 - i24) / 2,
            i24,
            ColorMath.lerpColor(ColorMath.lerpColor(GuiTheme.intValue7, GuiTheme.intValue6, d8 * 0.7), i25, d9)
         );
      }

      if (this.doubleValue2 > 0.001) {
         byte b = 27;
         context2.enableScissor(this.intValue + b, this.x, this.intValue + this.intValue2 - 4, this.x + this.intValue3);

         try (GuiScaleScope guiScaleScope2 = GuiScaleScope.push(this.doubleValue2)) {
            TextDrawing.Role role = TextDrawing.Role.NAVIGATION;
            TextDrawing.drawRole(
               context2,
               TextDrawing.ellipsizeRole(this.text, Math.max(1, this.intValue2 - b - 4), role),
               this.intValue + b,
               this.x + (this.intValue3 - role.lineHeight()) / 2,
               i23,
               role
            );
         } finally {
            context2.disableScissor();
         }
      }

      if (this.y && this.flag3) {
         GuiDrawing.drawButton(context2, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue17);
      }
   }

   private void drawLabel(DrawContext context3, double d12, double d13) {
      context3.getMatrices().pushMatrix();

      try {
         context3.getMatrices().translate(this.intValue + this.intValue2 / 2.0F, this.x + this.intValue3 / 2.0F);
         float f2 = (float)(1.0 + 0.018 * d12 - 0.025 * d13);
         context3.getMatrices().scale(f2, f2);
         context3.getMatrices().translate(-this.intValue - this.intValue2 / 2.0F, -this.x - this.intValue3 / 2.0F);
         GuiDrawing.fillRounded(
            context3,
            this.intValue,
            this.x,
            this.intValue2,
            this.intValue3,
            2,
            ColorMath.fade(ColorMath.lerpColor(-2144326101, -1337177788, d12), this.doubleValue)
         );
         int i26 = ColorMath.fade(this.flag2 ? -1711656 : -6711922, this.doubleValue);
         int i27 = this.text3.isEmpty() ? 7 : 22;
         if (!this.text3.isEmpty()) {
            GuiIcons.drawIcon(context3, GuiIcons.icon(this.text3), this.intValue + 6, this.x + (this.intValue3 - 10) / 2, 10, i26);
         }

         TextDrawing.drawRegular(
            context3,
            TextDrawing.ellipsize(this.text, this.intValue2 - i27 - 6),
            this.intValue + i27 + (int)Math.round(d12 * 2.0),
            this.x + (this.intValue3 - 9) / 2,
            i26
         );
         if (this.y && this.flag3) {
            GuiDrawing.drawTrack(context3, this.intValue, this.x, this.intValue2, this.intValue3, ColorMath.fade(-1711656, this.doubleValue));
         }
      } finally {
         context3.getMatrices().popMatrix();
      }
   }

   @Override
   public boolean click(double d14, double d15, int i28) {
      if (this.flag2 && i28 == 0 && this.contains(d14, d15)) {
         this.longValue = System.nanoTime() + 110000000L;
         if (this.flag10) {
            this.longValue2 = System.nanoTime();
            this.floatValue = (float)d14;
            this.floatValue2 = (float)d15;
         }

         GuiSounds.play(this.sound);
         if (this.z != null && d14 >= this.intValue + this.intValue2 - 38) {
            this.z.run();
         } else {
            this.runnable.run();
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int i29) {
      if (this.flag && this.y && this.flag2 && (i29 == 257 || i29 == 32)) {
         this.longValue = System.nanoTime() + 110000000L;
         GuiSounds.play(this.sound);
         if (this.flag10 && i29 == 32 && this.z != null) {
            this.z.run();
         } else {
            this.runnable.run();
         }

         return true;
      } else {
         return false;
      }
   }
}
