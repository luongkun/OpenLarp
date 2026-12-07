package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.joml.Vector2f;

public final class GuiDrawing {
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "textures/gui/glass/fill.png");
   private static final Identifier IDENTIFIER2 = Identifier.of("larp-client", "textures/gui/glass/rim.png");
   private static final int[] INTS = new int[]{0, 48, 80};
   private static final int[] INTS2 = new int[]{48, 32, 48};
   static final double DOUBLE_VALUE = 6.0;

   private GuiDrawing() {
   }

   private static void drawNineSlice(DrawContext context, Identifier id, int i, int i2, int i3, int i4, int i5, int i6) {
      i6 = GuiScaleScope.apply(i6);
      if (i3 > 0 && i4 > 0 && i6 >>> 24 != 0) {
         int i7 = Math.min(i5, Math.min(i3, i4) / 2);

         for (int i8 = 0; i8 < 3; i8++) {
            int i9 = i8 == 0 ? i2 : (i8 == 1 ? i2 + i7 : i2 + i4 - i7);
            int i10 = i8 == 1 ? i4 - 2 * i7 : i7;
            if (i10 > 0) {
               for (int i11 = 0; i11 < 3; i11++) {
                  int i12 = i11 == 0 ? i : (i11 == 1 ? i + i7 : i + i3 - i7);
                  int i13 = i11 == 1 ? i3 - 2 * i7 : i7;
                  if (i13 > 0) {
                     context.drawTexture(
                        RenderPipelines.GUI_TEXTURED,
                        id,
                        i12,
                        i9,
                        INTS[i11],
                        INTS[i8],
                        i13,
                        i10,
                        INTS2[i11],
                        INTS2[i8],
                        128,
                        128,
                        id.equals(IDENTIFIER2) ? ColorMath.fade(i6, i8 == 0 ? 1.0 : (i8 == 1 ? 0.55 : 0.28)) : i6
                     );
                  }
               }
            }
         }
      }
   }

   public static void fillRounded(DrawContext context2, int i14, int i15, int i16, int i17, int i18, int i19) {
      RoundedShapePipeline.fillRounded(context2, i14, i15, i16, i17, i18, i19);
   }

   static void drawShadow(DrawContext context3, int i20, int i21, int i22, int i23, int i24, int i25) {
      drawNineSlice(context3, IDENTIFIER, i20, i21, i22, i23, i24, i25);
   }

   static void drawGlow(DrawContext context4, int i26, int i27, int i28, int i29, int i30, int i31) {
      drawNineSlice(context4, IDENTIFIER2, i26, i27, i28, i29, i30, i31);
   }

   public static void drawSurfaceAsym(DrawContext context5, int i32, int i33, int i34, int i35, int i36, int i37, int i38, double d) {
      fillRounded(context5, i32, i33, i34, i35, i36, ColorMath.lerpColor(i37, i38, 0.6));
      RoundedShapePipeline.drawRoundedOutline(
         context5, i32, i33, i34, i35, i36, ColorMath.fade(GuiTheme.intValue26, d), ColorMath.fade(GuiTheme.intValue27, d)
      );
   }

   public static void drawSurface(DrawContext context6, int i39, int i40, int i41, int i42, int i43, int i44, double d2) {
      drawSurfaceAsym(context6, i39, i40, i41, i42, i43, i44, i44, d2);
   }

   public static void drawBlurredCard(DrawContext context7, int i45, int i46, int i47, int i48) {
      drawBlur(context7, i45, i46, i47, i48);
      drawCard(context7, i45, i46, i47, i48);
   }

   public static void drawBlur(DrawContext context8, int i49, int i50, int i51, int i52) {
      int i53 = MinecraftClient.getInstance().world != null ? 1 : 0;
      int i54 = i53 != 0 && !GuiWarp.isActive() && BloomQuality.isEnabled() ? 1 : 0;
      if (i54 != 0) {
         Vector2f vector2f = context8.getMatrices().transformPosition(i49, i50, new Vector2f());
         float f = i51 * context8.getMatrices().m00();
         float f2 = i51 * context8.getMatrices().m01();
         float f3 = i52 * context8.getMatrices().m10();
         float f4 = i52 * context8.getMatrices().m11();
         BloomQuality.addBlurRegion(
            Math.round(vector2f.x + Math.min(0.0F, f) + Math.min(0.0F, f3)),
            Math.round(vector2f.y + Math.min(0.0F, f2) + Math.min(0.0F, f4)),
            Math.round(Math.abs(f) + Math.abs(f3)),
            Math.round(Math.abs(f2) + Math.abs(f4))
         );
      }

      drawSunken(context8, i49, i50, i51, i52);
      fillRounded(context8, i49, i50, i51, i52, GuiTheme.intValue18, i53 != 0 && i54 == 0 ? GuiTheme.overlayColor() : GuiTheme.intValue3);
      if (GuiTheme.isLight()) {
         RoundedShapePipeline.drawContour(
            context8,
            i49,
            i50,
            i51,
            i52 * 0.5F,
            GuiTheme.intValue18,
            ColorMath.withAlpha(GuiTheme.intValue, 0.07 * GuiTheme.rounding()),
            ColorMath.withAlpha(GuiTheme.intValue, 0.0)
         );
      }
   }

   public static void drawShimmer(DrawContext context9, int i55, int i56, int i57, int i58) {
      LarpClient larpClient = LarpClient.getInstance();
      int i59 = larpClient != null && !larpClient.getProfileManager().getX().flag ? 0 : 1;
      double d3 = i59 != 0 ? 0.5 + 0.5 * Math.sin(System.nanoTime() / 1.0E9 * 1.6) : 0.5;
      fillRoundedF(context9, i55, i56, i57, i58, GuiTheme.intValue18, 14.0F, ColorMath.withAlpha(GuiTheme.intValue, (0.12 + 0.05 * d3) * GuiTheme.rounding()));
   }

   public static void drawCard(DrawContext context10, int i60, int i61, int i62, int i63) {
      if (GuiTheme.isLight()) {
         RoundedShapePipeline.drawRoundedOutline(
            context10,
            i60,
            i61,
            i62,
            i63,
            GuiTheme.intValue18,
            ColorMath.lerpColor(GuiTheme.intValue26, ColorMath.withAlpha(GuiTheme.intValue, 0.5), 0.65 * GuiTheme.rounding()),
            GuiTheme.intValue27
         );
      } else {
         RoundedShapePipeline.drawRoundedOutline(context10, i60, i61, i62, i63, GuiTheme.intValue18, GuiTheme.intValue26, GuiTheme.intValue27);
      }
   }

   public static void drawDivider(DrawContext context11, int i64, int i65, int i66, int i67) {
      fillRounded(context11, i64, i65, i66, i67, GuiTheme.intValue20, GuiTheme.intValue21);
      RoundedShapePipeline.drawRoundedOutline(
         context11, i64, i65, i66, i67, GuiTheme.intValue20, ColorMath.fade(GuiTheme.intValue26, 0.8), ColorMath.fade(GuiTheme.intValue26, 0.8)
      );
   }

   public static void drawOutlined(DrawContext context12, int i68, int i69, int i70, int i71, int i72, int i73, double d4) {
      if (GuiTheme.isLight() && d4 > 0.0) {
         RoundedShapePipeline.drawRounded(
            context12,
            i68,
            i69,
            i70,
            i71,
            i72,
            10.0F + 6.0F * (float)d4,
            ColorMath.fade(GuiTheme.intValue22, 0.35 * d4),
            ColorMath.fade(GuiTheme.intValue22, 0.7 * d4)
         );
      }

      fillRounded(context12, i68, i69, i70, i71, i72, i73);
      RoundedShapePipeline.drawRoundedOutline(context12, i68, i69, i70, i71, i72, GuiTheme.intValue26, GuiTheme.intValue26);
   }

   public static void fillRoundedF(DrawContext context13, float f5, float f6, float f7, float f8, float f9, float f10, int i74) {
      if (GuiTheme.isLight() && BloomQuality.level != BloomQuality.Level.Off) {
         RoundedShapePipeline.drawRounded(context13, f5, f6, f7, f8, f9, f10, i74, i74);
      }
   }

   public static void drawAnimatedBorder(DrawContext context14, int i75, int i76, int i77, int i78, int i79, int i80) {
      if (GuiTheme.isLight()) {
         LarpClient larpClient2 = LarpClient.getInstance();
         double d5 = larpClient2 != null && !larpClient2.getProfileManager().getX().flag ? 0.0 : System.nanoTime() / 1.0E9 / 6.0;
         RoundedShapePipeline.drawRipple(context14, i75, i76, i77, i78, i79, BloomQuality.level == BloomQuality.Level.Off ? 0.0F : 6.0F, d5, i80);
      }
   }

   public static void drawPanelFaded(DrawContext context15, int i81, int i82, int i83, int i84, double d6) {
      drawPanel(context15, i81, i82, i83, i84, GuiTheme.isLight() ? Math.min(8, i84 / 2) : GuiTheme.intValue15, d6);
   }

   public static void drawPanel(DrawContext context16, int i85, int i86, int i87, int i88, int i89, double d7) {
      if (!GuiTheme.isLight()) {
         drawSurface(context16, i85, i86, i87, i88, i89, GuiTheme.intValue11, 0.5 + 0.6 * d7);
         if (d7 > 0.001) {
            RoundedShapePipeline.drawRoundedOutline(
               context16, i85, i86, i87, i88, i89, ColorMath.withAlpha(GuiTheme.intValue6, 0.45 * d7), ColorMath.withAlpha(GuiTheme.intValue6, 0.25 * d7)
            );
         }
      } else {
         int i90 = GuiTheme.readableAccent(i85, GuiTheme.intValue11);
         if (d7 > 0.001) {
            RoundedShapePipeline.drawRounded(
               context16, i85, i86, i87, i88, i89, 7.0F, ColorMath.withAlpha(i90, 0.24 * d7), ColorMath.withAlpha(i90, 0.24 * d7)
            );
         }

         fillRounded(context16, i85, i86, i87, i88, i89, ColorMath.lerpColor(GuiTheme.intValue11, GuiTheme.intValue5, 0.5 * d7));
         RoundedShapePipeline.drawRoundedOutline(
            context16,
            i85,
            i86,
            i87,
            i88,
            i89,
            ColorMath.lerpColor(GuiTheme.intValue26, ColorMath.withAlpha(i90, 0.9), d7),
            ColorMath.lerpColor(GuiTheme.intValue27, ColorMath.withAlpha(i90, 0.9), d7)
         );
      }
   }

   public static void drawInspector(DrawContext context17, int i91, int i92, int i93, int i94) {
      if (GuiTheme.isLight()) {
         drawOutlined(context17, i91, i92, i93, i94, GuiTheme.intValue19, ColorMath.lerpColor(GuiTheme.intValue4, GuiTheme.intValue21 | 0xFF000000, 0.35), 1.0);
      } else {
         fillRounded(context17, i91, i92, i93, i94, GuiTheme.intValue17, GuiTheme.intValue24);
         GuiTextureDrawing.drawCrispOutline(context17, i91, i92 + 4, Math.max(0, i94 - 8), true, GuiTheme.intValue26);
      }
   }

   public static void drawButton(DrawContext context18, int i95, int i96, int i97, int i98, int i99) {
      if (GuiTheme.isLight()) {
         RoundedShapePipeline.drawRoundedFill(
            context18, i95 - 1, i96 - 1, i97 + 2, i98 + 2, i99 + 1, ColorMath.withAlpha(GuiTheme.readableAccent(i95, GuiTheme.intValue4), 0.85)
         );
      } else {
         RoundedShapePipeline.drawRoundedOutline(
            context18, i95 - 1, i96 - 1, i97 + 2, i98 + 2, i99 + 1, ColorMath.fade(GuiTheme.intValue6, 0.55), ColorMath.fade(GuiTheme.intValue6, 0.3)
         );
      }
   }

   public static void drawSurfaceHover(DrawContext context19, int i100, int i101, int i102, int i103, double d8, boolean flag2) {
      drawSurface(
         context19, i100, i101, i102, i103, GuiTheme.intValue15, ColorMath.lerpColor(GuiTheme.intValue4, GuiTheme.intValue5, flag2 ? 1.0 : d8), 0.6 + d8 * 0.4
      );
   }

   public static void drawCheckbox(DrawContext context20, int i104, int i105, boolean flag3) {
      drawCheckboxAnimated(context20, i104, i105, flag3 ? 1.0 : 0.0);
   }

   public static void drawCheckboxAnimated(DrawContext context21, int i106, int i107, double d9) {
      drawToggle(context21, i106, i107, d9, GuiTheme.animatedAccent(i106), ThemePalette.controlInk(GuiTheme.intValue13) == -15132391);
   }

   public static void drawToggle(DrawContext context22, int i108, int i109, double d10, int i110, boolean flag4) {
      double d11 = Math.clamp(d10, 0.0, 1.0);
      int i111 = ThemePalette.readableAccent(i110, GuiTheme.intValue4 | 0xFF000000);
      int i112 = ThemePalette.controlInk(i111);
      if (GuiTheme.isLight()) {
         i112 = ThemePalette.contrast(-1, i111) >= 2.2 ? -1 : -15132388;
         int i115 = flag4 ? -2894888 : ColorMath.lerpColor(GuiTheme.intValue9 | 0xFF000000, GuiTheme.intValue6, 0.12);
         int i116 = flag4 ? -1 : -3552816;
         String text = GuiTheme.getLook().switches();
         switch (text) {
            case "Square":
               drawSwitch(context22, i108, i109, d11, i111, i115, ColorMath.lerpColor(i116, i112, d11), flag4);
               return;
            case "Minimal":
               drawPill(context22, i108, i109, d11, i111, i115, flag4);
               return;
            default:
               if (d11 > 0.01) {
                  fillRoundedF(context22, i108, i109, 24.0F, 13.0F, 6.5F, 5.0F, ColorMath.withAlpha(i111, 0.35 * d11));
               }

               RoundedShapePipeline.fillRounded(context22, i108, i109, 24.0F, 13.0F, 6.5F, ColorMath.lerpColor(i115, i111, d11));
               if (d11 > 0.01) {
                  RoundedShapePipeline.drawRotated(
                     context22, i108, i109, 24.0F, 13.0F, 6.5F, ColorMath.withAlpha(GuiTheme.intValue2, 0.0), ColorMath.withAlpha(GuiTheme.intValue2, 0.55 * d11)
                  );
               }

               if (d11 < 0.999) {
                  RoundedShapePipeline.drawRoundedOutline(
                     context22, i108, i109, 24.0F, 13.0F, 6.5F, ColorMath.fade(GuiTheme.intValue26, 1.0 - d11), ColorMath.fade(GuiTheme.intValue27, 1.0 - d11)
                  );
               }

               float f12 = (float)(3.15 * (1.0 - Math.abs(d11 * 2.0 - 1.0)));
               float f13 = 9.0F + f12;
               float f11 = i108 + 2 + (float)(11.0 * d11) - f12 * (float)d11;
               RoundedShapePipeline.drawRounded(context22, f11, i109 + 2, f13, 9.0F, 4.5F, 3.0F, 1207959552, 1509949440);
               RoundedShapePipeline.fillRounded(context22, f11, i109 + 2, f13, 9.0F, 4.5F, ColorMath.lerpColor(i116, i112, d11));
               if (flag4) {
                  RoundedShapePipeline.drawRoundedOutline(context22, f11, i109 + 2, f13, 9.0F, 4.5F, 469762048, 704643072);
               }
         }
      } else {
         int i113 = ColorMath.lerpColor(flag4 ? -9143678 : -12961217, i111, d11);
         drawSurface(context22, i108 + 1, i109 + 1, 22, 12, 6, i113, 0.35);
         int i114 = i108 + 3 + (int)Math.round(d11 * 10.0);
         fillRounded(context22, i114, i109 + 3, 8, 8, 4, 939524096);
         fillRounded(context22, i114, i109 + 3, 8, 8, 4, ColorMath.lerpColor(-1776408, i112, d11));
      }
   }

   private static void drawSwitch(DrawContext context23, int i117, int i118, double d12, int i119, int i120, int i121, boolean flag5) {
      if (d12 > 0.01) {
         fillRoundedF(context23, i117, i118, 24.0F, 13.0F, 2.5F, 5.0F, ColorMath.withAlpha(i119, 0.3 * d12));
      }

      RoundedShapePipeline.fillRounded(context23, i117, i118, 24.0F, 13.0F, 2.5F, ColorMath.lerpColor(i120, i119, d12));
      if (d12 < 0.999) {
         RoundedShapePipeline.drawRoundedOutline(
            context23, i117, i118, 24.0F, 13.0F, 2.5F, ColorMath.fade(GuiTheme.intValue26, 1.0 - d12), ColorMath.fade(GuiTheme.intValue27, 1.0 - d12)
         );
      }

      float f14 = i117 + 2 + (float)(11.0 * d12);
      RoundedShapePipeline.drawRounded(context23, f14, i118 + 2, 9.0F, 9.0F, 1.5F, 2.5F, 1073741824, 1342177280);
      RoundedShapePipeline.fillRounded(context23, f14, i118 + 2, 9.0F, 9.0F, 1.5F, i121);
      if (flag5) {
         RoundedShapePipeline.drawRoundedOutline(context23, f14, i118 + 2, 9.0F, 9.0F, 1.5F, 469762048, 704643072);
      }
   }

   private static void drawPill(DrawContext context24, int i122, int i123, double d13, int i124, int i125, boolean flag6) {
      RoundedShapePipeline.fillRounded(context24, i122 + 1, i123 + 4, 22.0F, 5.0F, 2.5F, ColorMath.lerpColor(i125, ColorMath.withAlpha(i124, 0.55), d13));
      float f15 = 5.5F;
      float f16 = i122 + 1 + f15 + (float)((22.0F - 2.0F * f15) * d13);
      RoundedShapePipeline.drawRounded(context24, f16 - f15, i123 + 1, 2.0F * f15, 2.0F * f15, f15, 2.5F, 1073741824, 1342177280);
      int i126 = ColorMath.lerpColor(flag6 ? -1 : -1776408, i124 | 0xFF000000, d13);
      RoundedShapePipeline.fillRounded(context24, f16 - f15, i123 + 1, 2.0F * f15, 2.0F * f15, f15, i126);
      float f17 = f15 * 0.42F;
      RoundedShapePipeline.fillRounded(
         context24,
         f16 - f17,
         i123 + 1 + f15 - f17,
         2.0F * f17,
         2.0F * f17,
         f17,
         ColorMath.lerpColor(ColorMath.withAlpha(GuiTheme.intValue13, 0.6), -1, d13)
      );
   }

   public static void drawAccentBar(DrawContext context25, int i127, int i128, int i129, int i130, int i131) {
      if (i130 > i129) {
         int i132 = Math.min(i129, Math.max(18, i129 * i129 / i130));
         int i133 = (int)((double)(i129 - i132) * i131 / (i130 - i129));
         fillRounded(context25, i127, i128 + i133, 2, i132, 1, GuiTheme.isLight() ? ColorMath.withAlpha(GuiTheme.intValue7, 0.4) : -2139654281);
      }
   }

   public static void drawSurfaceFaded(DrawContext context26, int i134, int i135, int i136, int i137, double d14) {
      drawSurface(context26, i134, i135, i136, i137, GuiTheme.intValue16, ColorMath.fade(GuiTheme.intValue3, d14), d14 * 0.7);
   }

   public static void drawTrack(DrawContext context27, int i138, int i139, int i140, int i141, int i142) {
      drawTrackColor(context27, i138, i139, i140, i141, GuiTheme.intValue17, i142);
   }

   public static void drawTrackColor(DrawContext context28, int i143, int i144, int i145, int i146, int i147, int i148) {
      RoundedShapePipeline.drawRoundedOutline(context28, i143, i144, i145, i146, i147, i148, ColorMath.fade(i148, 0.28));
   }

   public static void drawSunken(DrawContext context29, int i149, int i150, int i151, int i152) {
      drawSunkenColor(context29, i149, i150, i151, i152, GuiTheme.intValue18);
   }

   public static void drawSunkenColor(DrawContext context30, int i153, int i154, int i155, int i156, int i157) {
      if (GuiTheme.isLight()) {
         RoundedShapePipeline.drawRounded(context30, i153, i154, i155, i156, i157, 30.0F, ColorMath.fade(GuiTheme.intValue22, 0.25), GuiTheme.intValue22);
         RoundedShapePipeline.drawRounded(
            context30, i153, i154, i155, i156, i157, 6.0F, ColorMath.fade(GuiTheme.intValue22, 0.45), ColorMath.fade(GuiTheme.intValue22, 0.7)
         );
      } else {
         for (int i158 = 8; i158 >= 2; i158 -= 2) {
            fillRounded(context30, i153 - i158, i154 - i158 + 5, i155 + i158 * 2, i156 + i158 * 2, GuiTheme.intValue18 + i158, 150994944);
         }
      }
   }
}
