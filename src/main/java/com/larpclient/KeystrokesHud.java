package com.larpclient;

import com.larpclient.module.HUD;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;

public final class KeystrokesHud {
   public static final int INT_VALUE = 21;
   public static final int INT_VALUE2 = 4;
   public static final int INT_VALUE3 = 13;
   public static final int INT_VALUE4 = 4;
   public static final int INT_VALUE5 = 10;
   public static final int INT_VALUE6 = 7;
   public static final double x = 34.0;
   public static final double DOUBLE_VALUE = 12.0;
   private static final Map<String, Float> FLOAT_BY_STRING = new HashMap<>();
   private static final KeystrokesHud.State STATE = new KeystrokesHud.State();
   private static final KeystrokesHud.State STATE2 = new KeystrokesHud.State();
   private static Object lock;
   private static long longValue;

   private KeystrokesHud() {
   }

   public static boolean isEnabled() {
      HUD hUD = HUD.getHUD();
      return hUD != null && hUD.isWidgetEnabled("keystrokes");
   }

   public static void recordClick(int i) {
      if (isEnabled() && MinecraftClient.getInstance().currentScreen == null && i <= 1 && i >= 0) {
         (i == 0 ? STATE : STATE2).recordValue(System.nanoTime());
      }
   }

   public static int cps(boolean flag) {
      return (flag ? STATE : STATE2).cps(System.nanoTime());
   }

   public static int height(HUD hUD2) {
      return padding(hUD2) * 2 + 63 + 8;
   }

   public static int width(HUD hUD3) {
      int i2 = padding(hUD3) * 2 + 42 + 4;
      if (hUD3.keystrokesMouse.getValue()) {
         i2 += 25;
      }

      if (hUD3.keystrokesSpace.getValue()) {
         i2 += 17;
      }

      return i2;
   }

   private static int padding(HUD hUD4) {
      return hUD4.keystrokesPadding.getValue().intValue();
   }

   public static float animatePress(float f, boolean flag2, double d) {
      double d2 = 1.0 - Math.exp(-(flag2 ? 34.0 : 12.0) * Math.clamp(d, 0.0, 0.1));
      return (float)(f + ((flag2 ? 1 : 0) - f) * d2);
   }

   public static void render(DrawContext context, HUD hUD5, int i3, int i4, boolean flag3) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      long l = System.nanoTime();
      double d3 = longValue == 0L ? 0.016666666666666666 : (l - longValue) / 1.0E9;
      longValue = l;
      if (lock != client2.world) {
         FLOAT_BY_STRING.clear();
         STATE.clear();
         STATE2.clear();
         lock = client2.world;
      }

      int i5 = height(hUD5);
      int i6 = width(hUD5);
      GuiTextureDrawing.fillRounded(context, i3, i4, i5, i6, 8.0F, ColorMath.withAlpha(-16119284, hUD5.keystrokesBGAlpha.getValue() / 255.0));
      MenuLogoLayout.drawPanelBackground(context, i3, i4, i5, i6, 8);
      GameOptions gameOptions = client2.options;
      boolean flag4 = hUD5.keystrokesArrows.getValue();
      int i7 = i3 + padding(hUD5);
      int i8 = i4 + padding(hUD5);
      byte b = 25;
      drawKey(context, flag4 ? "↑" : "W", null, isPressed(gameOptions.forwardKey, flag3), i7 + b, i8, 21, 21, d3);
      i8 += b;
      drawKey(context, flag4 ? "←" : "A", null, isPressed(gameOptions.leftKey, flag3), i7, i8, 21, 21, d3);
      drawKey(context, flag4 ? "↓" : "S", null, isPressed(gameOptions.backKey, flag3), i7 + b, i8, 21, 21, d3);
      drawKey(context, flag4 ? "→" : "D", null, isPressed(gameOptions.rightKey, flag3), i7 + b * 2, i8, 21, 21, d3);
      i8 += b;
      byte b2 = 71;
      if (hUD5.keystrokesMouse.getValue()) {
         int i9 = (b2 - 4) / 2;
         boolean flag5 = hUD5.keystrokesCps.getValue();
         drawKey(context, "LMB", flag5 ? cps(true) + " CPS" : null, isPressed(gameOptions.attackKey, flag3), i7, i8, i9, 21, d3);
         drawKey(context, "RMB", flag5 ? cps(false) + " CPS" : null, isPressed(gameOptions.useKey, flag3), i7 + b2 - i9, i8, i9, 21, d3);
         i8 += b;
      }

      if (hUD5.keystrokesSpace.getValue()) {
         float f2 = pressAmount("Space", isPressed(gameOptions.jumpKey, flag3), d3);
         drawKeyBackground(context, i7, i8, b2, 13, f2);
         int i10 = Math.round(b2 * 0.3F);
         GuiTextureDrawing.fillRounded(context, i7 + (b2 - i10) / 2, i8 + 6 - 1, i10, 2.0F, 1.0F, ColorMath.lerpColor(-7697772, -1, f2));
      }
   }

   private static boolean isPressed(KeyBinding keyBinding, boolean flag6) {
      return !flag6 && keyBinding.isPressed();
   }

   private static float pressAmount(String text, boolean flag7, double d4) {
      float f3 = animatePress(FLOAT_BY_STRING.getOrDefault(text, 0.0F), flag7, d4);
      FLOAT_BY_STRING.put(text, f3);
      return f3;
   }

   private static void drawKeyBackground(DrawContext context2, int i11, int i12, int i13, int i14, float f4) {
      GuiTextureDrawing.fillRounded(context2, i11, i12, i13, i14, 4.0F, ColorMath.withAlpha(-1, 0.055 * (1.0F - f4)));
      if (!(f4 <= 0.01F)) {
         RoundedShapePipeline.drawRounded(
            context2, i11, i12, i13, i14, 4.0F, 6.0F * f4, ColorMath.fade(GuiTheme.intValue, 0.45 * f4), ColorMath.fade(GuiTheme.intValue, 0.45 * f4)
         );
         GuiTextureDrawing.fillRounded(context2, i11, i12, i13, i14, 4.0F, ColorMath.fade(GuiTheme.intValue, 0.9 * f4));
      }
   }

   private static void drawKey(DrawContext context3, String text2, String text3, boolean flag8, int i15, int i16, int i17, int i18, double d5) {
      float f5 = pressAmount(text2, flag8, d5);
      drawKeyBackground(context3, i15, i16, i17, i18, f5);
      int i19 = ColorMath.lerpColor(GuiTheme.intValue7, -1, f5);
      double d6 = i15 + i17 / 2.0;
      if (text3 == null) {
         HudWidgets.drawTextSized(context3, text2, d6 - HudWidgets.textWidthAt(text2, 10.0) / 2.0, i16 + (i18 - 10) / 2.0, 10.0, i19);
      } else {
         double d7 = i16 + (i18 - 10 - 7) / 2.0;
         HudWidgets.drawTextSized(context3, text2, d6 - HudWidgets.textWidthAt(text2, 10.0) / 2.0, d7, 10.0, i19);
         HudWidgets.drawTextSized(context3, text3, d6 - HudWidgets.textWidthAt(text3, 7.0) / 2.0, d7 + 10.0, 7.0, ColorMath.lerpColor(-7697772, -1, f5));
      }
   }

   public static final class State {
      public static final long LONG_VALUE = 1000000000L;
      private final ArrayDeque<Long> longs = new ArrayDeque<>();

      public void recordValue(long l2) {
         this.longs.addLast(l2);
         this.prune(l2);
      }

      public int cps(long l3) {
         this.prune(l3);
         return this.longs.size();
      }

      public void clear() {
         this.longs.clear();
      }

      private void prune(long l4) {
         while (!this.longs.isEmpty() && l4 - this.longs.peekFirst() > 1000000000L) {
            this.longs.removeFirst();
         }
      }
   }
}
