package com.larpclient;

public final class MenuBrandLayout {
   public static final String TEXT = "Larp Client";
   public static final int z = 512;
   public static final int INT_VALUE = 96;
   public static final int INT_VALUE2 = 256;
   public static final int INT_VALUE3 = ("Larp Client".length() + 1) * 96;
   public static final int INT_VALUE4 = INT_VALUE3 + 256;

   private MenuBrandLayout() {
   }

   public static MenuBrandLayout.Layout layout(int i, int i2) {
      int i3 = Math.max(12, Math.min(Math.min(104, i2 / 5), i / 3));
      int i4 = Math.max(1, Math.min(256, i - 32));
      int i5 = Math.max(1, i4 * 96 / 512);
      int i6 = Math.max(8, i3 / 6);
      int i7 = (i2 - i3 - i6 - i5) / 2;
      int i8 = Math.min(Math.min(i, i2), i3 * 2);
      MenuLayout.Rect rect = new MenuLayout.Rect((i - i3) / 2, i7, i3, i3);
      return new MenuBrandLayout.Layout(
         rect,
         new MenuLayout.Rect((i - i4) / 2, i7 + i3 + i6, i4, i5),
         new MenuLayout.Rect((i - i8) / 2, i7 + (i3 - i8) / 2, i8, i8)
      );
   }

   public record Layout(MenuLayout.Rect logo, MenuLayout.Rect title, MenuLayout.Rect glow) {
   }
}
