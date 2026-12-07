package com.larpclient;

public final class GuiTheme {
   public static final int INT_VALUE = -1381654;
   public static final int INT_VALUE2 = -6250336;
   public static int intValue = -1381654;
   public static int intValue2 = -6250336;
   public static int intValue3 = -434562791;
   public static int intValue4 = -920509918;
   public static int intValue5 = -534173399;
   public static int intValue6 = -1381654;
   public static int intValue7 = -6250336;
   public static int intValue8 = -13882324;
   public static int intValue9 = -1341058799;
   public static int intValue10 = -8947849;
   public static int intValue11 = -921036262;
   public static int intValue12 = -98426334;
   public static int intValue13 = -15132391;
   public static final int INT_VALUE3 = -1381654;
   public static final int INT_VALUE4 = -7873104;
   public static final int INT_VALUE5 = -996986;
   public static final int INT_VALUE6 = -24915;
   public static int intValue14 = 2;
   public static int intValue15 = 3;
   public static int intValue16 = 3;
   public static int intValue17 = 5;
   public static int intValue18 = 7;
   public static int intValue19 = 5;
   public static int intValue20 = 5;
   public static int intValue21 = 0;
   public static int intValue22 = 0;
   public static final int INT_VALUE7 = 100;
   public static final int INT_VALUE8 = 160;
   public static final int INT_VALUE9 = 180;
   public static final int INT_VALUE10 = 150;
   public static final int INT_VALUE11 = 160;
   public static final int INT_VALUE12 = 160;
   public static final int INT_VALUE13 = 200;
   public static final int x = 280;
   public static final int INT_VALUE14 = 270;
   public static final int INT_VALUE15 = 4;
   public static final int z = 26;
   public static final int INT_VALUE16 = 38;
   public static int y = -533976020;
   public static int intValue23 = -233038818;
   public static int intValue24 = 1075978786;
   public static int intValue25 = -8947844;
   public static int intValue26 = 569043690;
   public static int intValue27 = 166390506;
   public static final int INT_VALUE17 = 8;
   public static final int INT_VALUE18 = 12;
   public static final int INT_VALUE19 = 8;
   public static final int INT_VALUE20 = 11;
   public static final int INT_VALUE21 = 22;
   public static final int INT_VALUE22 = 22;
   public static final int INT_VALUE23 = 20;
   public static final int INT_VALUE24 = 44;
   public static final int INT_VALUE25 = 44;
   private static boolean flag;
   private static boolean flag2;
   private static long longValue;
   private static double doubleValue = 1.0;
   private static GuiTheme.Look look = GuiTheme.Look.DEFAULT;

   public static GuiTheme.ThemeScope pushDefault(boolean flag3, double d) {
      return push(flag3, d, false);
   }

   public static int overlayColor() {
      return ColorMath.fade(intValue13, doubleValue);
   }

   public static boolean isLight() {
      return flag2;
   }

   public static int readableAccent(int i, int i2) {
      return ThemePalette.readableAccent(animatedAccent(i), i2 | 0xFF000000);
   }

   public static int animatedAccent(int i3) {
      return flag ? accentAt(0.5 + 0.5 * Math.sin(longValue / 800.0 + i3 * 0.008)) : intValue;
   }

   public static GuiTheme.Look getLook() {
      return look;
   }

   public static GuiTheme.ThemeScope push(boolean flag4, double d2, boolean flag5) {
      return pushWithLook(flag4, d2, flag5, GuiTheme.Look.DEFAULT);
   }

   public static GuiTheme.ThemeScope pushWithLook(boolean flag6, double d3, boolean flag7, GuiTheme.Look look2) {
      int[] is = snapshotColors();
      boolean flag8 = flag;
      boolean flag9 = flag2;
      long l = longValue;
      double d4 = doubleValue;
      GuiTheme.Look look3 = look;
      look = look2;
      flag = flag7;
      flag2 = true;
      longValue = System.currentTimeMillis();
      doubleValue = d3;
      if (flag6) {
         intValue3 = -592136;
         intValue4 = -1;
         intValue5 = -921100;
         intValue6 = -15263974;
         intValue7 = -10592664;
         intValue8 = -2302750;
         intValue9 = -1447443;
         intValue10 = -7697772;
         intValue11 = -1;
         intValue12 = -1;
         intValue13 = -1;
         y = -1052685;
         intValue23 = -1184272;
         intValue24 = -855307;
         intValue25 = -6710880;
         intValue26 = 385875968;
         intValue27 = 520093696;
         intValue21 = -1250065;
         intValue22 = 706485284;
      } else {
         int i4 = blend(-16119283, 0.09);
         int i5 = blend(-15263973, 0.11);
         int i6 = blend(-14079698, 0.2);
         intValue6 = -1184272;
         intValue7 = -6645085;
         intValue10 = -9934735;
         intValue3 = i5;
         intValue8 = i6;
         intValue4 = ColorMath.lerpColor(i5, ColorMath.lerpColor(i4, intValue6, 0.035), 0.62);
         intValue5 = ColorMath.lerpColor(i5, ColorMath.lerpColor(i4, intValue6, 0.06), 0.62);
         intValue9 = i4;
         intValue11 = ColorMath.lerpColor(i4, intValue6, 0.04);
         intValue12 = ColorMath.lerpColor(i5, intValue6, 0.025);
         intValue13 = i5;
         y = ColorMath.lerpColor(i5, intValue6, 0.05);
         intValue23 = i4;
         intValue24 = ColorMath.withAlpha(i5, 0.25);
         intValue25 = -6908257;
         intValue26 = ColorMath.withAlpha(ColorMath.lerpColor(i6, intValue6, 0.12), 0.75);
         intValue27 = ColorMath.withAlpha(i6, 0.6);
         intValue21 = ColorMath.withAlpha(i4, 0.45);
         intValue22 = -1946157056;
      }

      intValue21 = ColorMath.fade(intValue21, 0.5 + 0.3 * Math.clamp(d3, 0.0, 1.0));
      intValue3 = ColorMath.fade(intValue3, d3);
      intValue23 = ColorMath.fade(intValue23, d3);
      double d5 = Math.clamp(look2.rounding(), 0.0, 2.0);
      intValue14 = scaleSize(4, d5);
      intValue15 = scaleSize(6, d5);
      intValue16 = scaleSize(8, d5);
      intValue17 = scaleSize(7, d5);
      intValue18 = scaleSize(16, d5);
      intValue19 = scaleSize(10, d5);
      intValue20 = scaleSize(12, d5);
      return new GuiTheme.ThemeScope(is, flag8, flag9, l, d4, look3);
   }

   public static double rounding() {
      int i7 = intValue >>> 16 & 0xFF;
      int i8 = intValue >>> 8 & 0xFF;
      int i9 = intValue & 0xFF;
      int i10 = Math.max(i7, Math.max(i8, i9));
      int i11 = Math.min(i7, Math.min(i8, i9));
      return 0.4 + 0.6 * (i10 == 0 ? 0.0 : (double)(i10 - i11) / i10);
   }

   static int blend(int i12, double d6) {
      int i13 = intValue >>> 16 & 0xFF;
      int i14 = intValue >>> 8 & 0xFF;
      int i15 = intValue & 0xFF;
      double d7 = 0.2126 * i13 + 0.7152 * i14 + 0.0722 * i15;
      int[] is2 = new int[]{i12 >>> 16 & 0xFF, i12 >>> 8 & 0xFF, i12 & 0xFF};
      int[] is3 = new int[]{i13, i14, i15};
      int i16 = i12 & 0xFF000000;

      for (int i17 = 0; i17 < 3; i17++) {
         i16 |= Math.clamp(Math.round(is2[i17] + (is3[i17] - d7) * d6), 0, 255) << 16 - 8 * i17;
      }

      return i16;
   }

   private static int[] snapshotColors() {
      return new int[]{
         intValue3,
         intValue4,
         intValue5,
         intValue6,
         intValue7,
         intValue8,
         intValue9,
         intValue10,
         intValue11,
         intValue12,
         intValue13,
         y,
         intValue23,
         intValue24,
         intValue25,
         intValue26,
         intValue27,
         intValue21,
         intValue22,
         intValue14,
         intValue15,
         intValue16,
         intValue17,
         intValue18,
         intValue19,
         intValue20
      };
   }

   private static int scaleSize(int i18, double d8) {
      return (int)Math.round(i18 * d8);
   }

   public static double getOpacity() {
      return doubleValue;
   }

   public static int hoverColor(int i19, double d9) {
      return ColorMath.withAlpha(animatedAccent(i19), Math.clamp(d9, 0.0, 1.0) * 0.2);
   }

   public static int accentAt(double d10) {
      return ColorMath.lerpColor(intValue, intValue2, d10);
   }

   public record Look(String card, String enabled, String switches, String slider, double rounding, boolean accentGlow, boolean ripple, boolean hoverLift) {
      public static final GuiTheme.Look DEFAULT = new GuiTheme.Look("Filled", "Glow", "Pill", "Pill", 1.0, true, true, true);
   }

   public record ThemeScope(int[] previous, boolean animatedAccent, boolean style, long millis, double opacity, GuiTheme.Look look) implements AutoCloseable {
      @Override
      public void close() {
         GuiTheme.intValue3 = this.previous[0];
         GuiTheme.intValue4 = this.previous[1];
         GuiTheme.intValue5 = this.previous[2];
         GuiTheme.intValue6 = this.previous[3];
         GuiTheme.intValue7 = this.previous[4];
         GuiTheme.intValue8 = this.previous[5];
         GuiTheme.intValue9 = this.previous[6];
         GuiTheme.intValue10 = this.previous[7];
         GuiTheme.intValue11 = this.previous[8];
         GuiTheme.intValue12 = this.previous[9];
         GuiTheme.intValue13 = this.previous[10];
         GuiTheme.y = this.previous[11];
         GuiTheme.intValue23 = this.previous[12];
         GuiTheme.intValue24 = this.previous[13];
         GuiTheme.intValue25 = this.previous[14];
         GuiTheme.intValue26 = this.previous[15];
         GuiTheme.intValue27 = this.previous[16];
         GuiTheme.intValue21 = this.previous[17];
         GuiTheme.intValue22 = this.previous[18];
         GuiTheme.intValue14 = this.previous[19];
         GuiTheme.intValue15 = this.previous[20];
         GuiTheme.intValue16 = this.previous[21];
         GuiTheme.intValue17 = this.previous[22];
         GuiTheme.intValue18 = this.previous[23];
         GuiTheme.intValue19 = this.previous[24];
         GuiTheme.intValue20 = this.previous[25];
         GuiTheme.flag = this.animatedAccent;
         GuiTheme.flag2 = this.style;
         GuiTheme.longValue = this.millis;
         GuiTheme.doubleValue = this.opacity;
         GuiTheme.look = this.look;
      }
   }
}
