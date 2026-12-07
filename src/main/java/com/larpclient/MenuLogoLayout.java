package com.larpclient;

import com.larpclient.module.HUD;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.util.Identifier;

public final class MenuLogoLayout {
   public static final int INT_VALUE = 17;
   public static final int INT_VALUE2 = 172;
   public static final int INT_VALUE3 = 72;
   public static final int INT_VALUE4 = 42;
   public static final int INT_VALUE5 = 6;
   public static final int INT_VALUE6 = 30;
   private static final int INT_VALUE7 = 9;
   private static final int INT_VALUE8 = 12;
   private static final int INT_VALUE9 = 14;
   private static final int INT_VALUE10 = 16;
   private static final int INT_VALUE11 = 11;
   private static final double DOUBLE_VALUE = 22.0;
   private static final double DOUBLE_VALUE2 = 4.0;
   private static final double DOUBLE_VALUE3 = 6.0;

   private MenuLogoLayout() {
   }

   public static int contentX(int i) {
      return i + 12;
   }

   public static int panelColor() {
      return -267645934;
   }

   public static int accent() {
      return GuiTheme.intValue;
   }

   public static void drawBadge(DrawContext context, String text, int i2, int i3, int i4, boolean flag) {
      int i5 = contentX(i2);
      int i6 = i3 - i5;
      GuiTextureDrawing.fill(context, i6, i4, i5, 17, panelColor());
      drawPanelBackground(context, i6, i4, i5, 17, 0);
      GuiTextureDrawing.fillGradient(context, flag ? i3 - 2 : i6, i4, 2, 17, GuiTheme.intValue, ColorMath.lerpColor(GuiTheme.intValue, -1, 0.45));
      HudWidgets.drawText(context, text, i6 + (flag ? 5 : 7), i4 + 3, GuiTheme.intValue);
   }

   private static List<MenuLogoLayout.LabelKind> infoItems(String text2, String text3, String text4, String text5) {
      HUD hUD = HUD.getHUD();
      ArrayList list = new ArrayList();
      if (hUD == null || hUD.watermarkUser.getValue()) {
         list.add(new MenuLogoLayout.LabelKind(text2, MenuLogoLayout.InfoKind.USER));
      }

      if (hUD == null || hUD.watermarkIP.getValue()) {
         list.add(new MenuLogoLayout.LabelKind(text3, MenuLogoLayout.InfoKind.SERVER));
      }

      if (hUD == null || hUD.watermarkFps.getValue()) {
         list.add(new MenuLogoLayout.LabelKind(text4, MenuLogoLayout.InfoKind.FPS));
      }

      if (!text5.isEmpty() && (hUD == null || hUD.watermarkTime.getValue())) {
         list.add(new MenuLogoLayout.LabelKind(text5, MenuLogoLayout.InfoKind.TIME));
      }

      return list;
   }

   public static int widthFor(int... var0) {
      return var0.length == 0 ? 42 : 72 + Arrays.stream(var0).sum() + (var0.length - 1) * 14;
   }

   public static int barWidth(String text6, String text7, String text8, String text9) {
      return widthFor(infoItems(text6, text7, text8, text9).stream().mapToInt(MenuLogoLayout.LabelKind::width).toArray());
   }

   public static void drawWatermark(DrawContext context2, int i7, int i8, int i9, String text10, String text11, String text12, String text13) {
      HUD hUD2 = HUD.getHUD();
      int i10 = hUD2 != null && hUD2.watermarkLogoSide.is("Right") ? 1 : 0;
      double d = System.nanoTime() / 1.0E9;
      int i11 = i10 != 0 ? i7 + i9 - 42 : i7;
      GuiTextureDrawing.fillRounded(context2, i11, i8, 42.0F, 42.0F, 9.0F, panelColor());
      drawPanelBackground(context2, i11, i8, 42, 42, 9);
      if (!HudSdfAtlas.drawIcon(context2, "logo", i11 + 5, i8 + 5, 32.0, -1)) {
         GuiTextureDrawing.drawTexture(context2, Identifier.of("larp-client", "textures/gui/logo.png"), i11 + 5, i8 + 5, 32, 32, 64, 64);
      }

      List list2 = infoItems(text10, text11, text12, text13);
      if (!list2.isEmpty()) {
         int i12 = i10 != 0 ? i7 : i7 + 42 + 6;
         int i13 = i9 - 42 - 6;
         int i14 = i8 + 6;
         GuiTextureDrawing.fillRounded(context2, i12, i14, i13, 30.0F, 6.0F, panelColor());
         drawPanelBackground(context2, i12, i14, i13, 30, 6);
         int i15 = i12 + 12;
         int i16 = i14 + 8;

         for (MenuLogoLayout.LabelKind labelKind : (Iterable<MenuLogoLayout.LabelKind>) (Iterable<?>) list2) {
            int i17 = i15;
            switch (labelKind.kind()) {
               case USER:
                  if (MinecraftClient.getInstance().player != null) {
                     PlayerSkinDrawer.draw(context2, MinecraftClient.getInstance().player.getSkin(), i15, i14 + 7, 16);
                  }

                  i15 += 22;
                  break;
               case FPS:
                  drawDivider(context2, i15, i14 + 8, d);
                  i15 += 17;
            }

            if (labelKind.kind() == MenuLogoLayout.InfoKind.TIME) {
               drawLabelValue(context2, labelKind.label(), i15, i16, d);
            } else {
               HudWidgets.drawTextSized(context2, labelKind.label(), i15, i16, 13.0, -1);
            }

            i15 = i17 + labelKind.width() + 14;
         }
      }
   }

   private static void drawDivider(DrawContext context3, int i18, int i19, double d2) {
      double[] ds = new double[]{5.2, 7.1, 4.3};
      double[] ds2 = new double[]{0.0, 1.7, 3.1};

      for (int i20 = 0; i20 < 3; i20++) {
         int i21 = 4 + (int)Math.round(10.0 * (0.5 + 0.5 * Math.sin(d2 * ds[i20] + ds2[i20])));
         RoundedShapePipeline.fillRounded(context3, i18 + i20 * 4, i19 + 14 - i21, 3.0F, i21, 1.0F, GuiTheme.intValue);
      }
   }

   private static void drawLabelValue(DrawContext context4, String text14, int i22, int i23, double d3) {
      int i24 = text14.indexOf(58);
      if (i24 < 0) {
         HudWidgets.drawTextSized(context4, text14, i22, i23, 13.0, -1);
      } else {
         String text15 = text14.substring(0, i24 + 1);
         double d4 = 0.55 + 0.45 * Math.cos(d3 * Math.PI * 2.0);
         HudWidgets.drawTextSized(context4, text14.substring(0, i24), i22, i23, 13.0, -1);
         HudWidgets.drawTextSized(context4, ":", i22 + HudWidgets.textWidthAt(text14.substring(0, i24), 13.0), i23, 13.0, ColorMath.fade(-1, d4));
         HudWidgets.drawTextSized(context4, text14.substring(i24 + 1), i22 + HudWidgets.textWidthAt(text15, 13.0), i23, 13.0, -1);
      }
   }

   public static void drawPanelBackground(DrawContext context5, int i25, int i26, int i27, int i28, int i29) {
      drawLightSweep(context5, i25, i26, i27, i28, i29, 1.0);
   }

   public static void drawLightSweep(DrawContext context6, int i30, int i31, int i32, int i33, int i34, double d5) {
      HUD hUD3 = HUD.getHUD();
      if ((hUD3 == null || hUD3.isLightSweep()) && !(d5 <= 0.01)) {
         double d6 = System.nanoTime() / 1.0E9 % 6.0 / 4.0;
         float f = context6.getMatrices().m00();
         if (!(d6 >= 1.0) && !(f <= 0.0F)) {
            double d7 = -22.0 + d6 * (context6.getScaledWindowWidth() + 44.0);
            double d8 = (d7 - context6.getMatrices().m20()) / f;
            double d9 = 11.0 / f;
            int i35 = i30 + i34;
            int i36 = i30 + i32 - i34;
            if (!(d8 + d9 <= i35) && !(d8 - d9 >= i36)) {
               int i37 = (int)Math.round(d8 - d9);
               int i38 = Math.max(1, (int)Math.round(d9));
               int i39 = ColorMath.fade(251658239, d5);
               context6.enableScissor(i35, i31, i36, i31 + i33);

               try {
                  RoundedShapePipeline.drawRotated(context6, i37, i31, i38, i33, 0.0F, i39 & 16777215, i39);
                  RoundedShapePipeline.drawRotated(context6, i37 + i38, i31, i38, i33, 0.0F, i39, i39 & 16777215);
               } finally {
                  context6.disableScissor();
               }
            }
         }
      }
   }

   public static int coordsWidth(String text16) {
      return 12 + HudWidgets.textWidthAt("XYZ " + text16, 15.0);
   }

   public static void drawCoords(DrawContext context7, int i40, int i41, int i42, String text17) {
      GuiTextureDrawing.fillRounded(context7, i40, i41, i42, 27.0F, 6.0F, panelColor());
      drawPanelBackground(context7, i40, i41, i42, 27, 6);
      HudWidgets.drawTextSized(context7, "XYZ", i40 + 6, i41 + 6, 15.0, GuiTheme.intValue);
      HudWidgets.drawTextSized(context7, " " + text17, i40 + 6 + HudWidgets.textWidthAt("XYZ", 15.0), i41 + 6, 15.0, -1);
   }

   public static String formatSpeed(double d10) {
      return String.format(Locale.ROOT, "%.2f bps", d10);
   }

   public static void drawSpeedGraph(DrawContext context8, int i43, int i44, FrameTimeGraph frameTimeGraph, boolean flag2) {
      HUD hUD4 = HUD.getHUD();
      int i45 = hUD4 == null ? panelColor() : hUD4.speedHeader.getValue();
      int i46 = hUD4 == null ? -1374744817 : hUD4.speedBackground.getValue();
      int i47 = hUD4 == null ? GuiTheme.intValue : hUD4.speedLine.getValue();
      context8.enableScissor(i43, i44 + 32, i43 + 172, i44 + 72);
      GuiTextureDrawing.fillRounded(context8, i43, i44, 172.0F, 72.0F, 12.0F, i46);
      context8.disableScissor();
      context8.enableScissor(i43, i44, i43 + 172, i44 + 32);
      GuiTextureDrawing.fillRounded(context8, i43, i44, 172.0F, 72.0F, 12.0F, i45);
      context8.disableScissor();
      drawPanelBackground(context8, i43, i44, 172, 72, 12);
      RoundedShapePipeline.fillRounded(context8, i43 + 2, i44 + 32, 168.0F, 1.0F, 0.5F, 184549375);
      HudWidgets.drawTextSized(context8, "Speed", i43 + 12, FontPreset.scaleFor(i44, 32.0, 13.0), 13.0, barX(i45));
      HudWidgets.drawIcon(context8, "gauge", i43 + 172 - 26, i44 + 9, 14, GuiTheme.intValue);
      HudWidgets.drawTextSized(context8, formatSpeed(flag2 ? 4.3 : frameTimeGraph.latest()), i43 + 12, i44 + 38, 12.8, barX(i46));
      GuiTextureDrawing.fill(context8, i43 + 10, i44 + 50, 152, 1, ColorMath.fade(i47, 0.15));
      GuiTextureDrawing.fill(context8, i43 + 86, i44 + 36, 1, 28, ColorMath.fade(i47, 0.15));
      int i48 = flag2 ? 40 : Math.min(40, frameTimeGraph.getCount());
      float f2 = i43 + 10;
      float f3 = graphY(i44, graphValue(frameTimeGraph, flag2, 0, i48));

      for (int i49 = 0; i49 + 1 < i48; i49++) {
         double d11 = graphValue(frameTimeGraph, flag2, Math.max(0, i49 - 1), i48);
         double d12 = graphValue(frameTimeGraph, flag2, i49, i48);
         double d13 = graphValue(frameTimeGraph, flag2, i49 + 1, i48);
         double d14 = graphValue(frameTimeGraph, flag2, Math.min(i48 - 1, i49 + 2), i48);

         for (int i50 = 1; i50 <= 4; i50++) {
            double d15 = i50 / 4.0;
            float f4 = i43 + 10 + (float)((i49 + d15) * 152.0 / (i48 - 1));
            float f5 = graphY(i44, LogoWave.wave(d11, d12, d13, d14, d15));
            context8.getMatrices().pushMatrix();
            context8.getMatrices().translate(f2, f3).rotate((float)Math.atan2(f5 - f3, f4 - f2));
            RoundedShapePipeline.fillRounded(context8, 0.0F, 0.0F, (int)Math.ceil(Math.hypot(f4 - f2, f5 - f3)), 1.0F, 0.5F, i47);
            context8.getMatrices().popMatrix();
            f2 = f4;
            f3 = f5;
         }
      }

      if (i48 < 2) {
         GuiTextureDrawing.fill(context8, i43 + 10, i44 + 62, 152, 1, i47);
      }
   }

   private static double graphValue(FrameTimeGraph frameTimeGraph2, boolean flag3, int i51, int i52) {
      return flag3 ? (Math.sin(i51 * 0.18) + 1.0) * 2.2 : (i52 == 0 ? 0.0 : frameTimeGraph2.sampleAt(frameTimeGraph2.getCount() - i52 + i51));
   }

   public static float graphY(int i53, double d16) {
      return i53 + 62 - (float)(Math.clamp(d16, 0.0, 10.0) / 10.0 * 24.0);
   }

   public static int barX(int i54) {
      double d17 = (i54 >> 16 & 0xFF) * 0.2126 + (i54 >> 8 & 0xFF) * 0.7152 + (i54 & 0xFF) * 0.0722;
      return d17 > 150.0 ? -15197408 : -986637;
   }

   private static enum InfoKind {
      USER,
      SERVER,
      FPS,
      TIME;
   }

   private record LabelKind(String label, MenuLogoLayout.InfoKind kind) {
      int width() {
         int i55 = HudWidgets.textWidthAt(this.label, 13.0);

         return switch (this.kind) {
            case USER -> 22 + i55;
            case FPS -> 17 + i55;
            default -> i55;
         };
      }
   }
}
