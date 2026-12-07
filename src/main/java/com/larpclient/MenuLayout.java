package com.larpclient;

public record MenuLayout(int width, int height, int dockX, int dockY, int cell, int columns, int cardY, int cardWidth, int clockY, float clockScale) {
   public static MenuLayout calculate(int i, int i2) {
      int i3 = i < 280 ? 26 : 30;
      int i4 = Math.min(7, Math.max(1, (i - 24) / i3));
      int i5 = (7 + i4 - 1) / i4;
      int i6 = i2 - 22 - i5 * i3;
      int i7 = Math.min(170, Math.max(76, (i - 32) / 2));
      int i8 = i >= i4 * i3 + 2 * i7 + 48 ? 1 : 0;
      int i9 = i8 != 0 ? i6 : i6 - 42;
      int i10 = Math.max(24, Math.min((int)(i2 * 0.35), i9 - 80));
      float f = (float)Math.clamp(Math.min(i / 110.0, i2 / 68.0), 1.7, 4.0);
      return new MenuLayout(i, i2, (i - i4 * i3) / 2, i6, i3, i4, i9, i7, i10, f);
   }

   public MenuLayout.Rect dock(int i11) {
      return new MenuLayout.Rect(this.dockX + i11 % this.columns * this.cell, this.dockY + i11 / this.columns * this.cell, this.cell, this.cell);
   }

   public MenuLayout.Rect backgroundCard() {
      return new MenuLayout.Rect(12, this.cardY, this.cardWidth, 34);
   }

   public MenuLayout.Rect identityCard() {
      return new MenuLayout.Rect(this.width - 12 - this.cardWidth, this.cardY, this.cardWidth, 34);
   }

   public record Rect(int x, int y, int width, int height) {
      public boolean intersects(MenuLayout.Rect rect) {
         return this.x < rect.x + rect.width && this.x + this.width > rect.x && this.y < rect.y + rect.height && this.y + this.height > rect.y;
      }
   }
}
