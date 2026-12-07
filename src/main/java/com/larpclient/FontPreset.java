package com.larpclient;

import com.larpclient.module.HUD;

public final class FontPreset {
   public static TextDrawing.Font font(String text) {
      return switch (text) {
         case "SF Pro" -> TextDrawing.Font.HUD_SF_PRO;
         case "Minecraft" -> TextDrawing.Font.MINECRAFT;
         default -> TextDrawing.Font.MEDIUM;
      };
   }

   public static TextDrawing.Font getFont() {
      HUD hUD = HUD.getHUD();
      return font(hUD == null ? "Inter" : hUD.hudFont.getValue());
   }

   public static double lineHeight() {
      return getFont() == TextDrawing.Font.MINECRAFT ? 9.0 : 11.0;
   }

   public static int width(String text2, double d) {
      return (int)Math.ceil(TextDrawing.measure(text2, getFont()) * d / lineHeight());
   }

   public static String ellipsize(String text3, double d2, double d3) {
      return TextDrawing.truncateFont(text3, Math.max(0, (int)Math.floor(d2 * lineHeight() / d3)), getFont());
   }

   public static double baseSize(String text4) {
      return switch (text4) {
         case "SF Pro" -> 5.25;
         case "Minecraft" -> 4.5;
         default -> 5.125;
      };
   }

   public static double scaleFor(double d4, double d5, double d6) {
      HUD hUD2 = HUD.getHUD();
      String text5 = hUD2 == null ? "Inter" : hUD2.hudFont.getValue();
      return d4 + d5 / 2.0 - baseSize(text5) * d6 / lineHeight();
   }

   private FontPreset() {
   }
}
