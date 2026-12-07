package com.larpclient;

public record AtmosphereMenuLayout(int left, int top, int width, int height, int cardY, int cardWidth, int cardHeight, int statusY, int footerY) {
   public static AtmosphereMenuLayout calculate(int i, int i2) {
      int i3 = Math.min(560, i - 24);
      int i4 = Math.min(292, i2 - 24);
      int i5 = (i - i3) / 2;
      int i6 = (i2 - i4) / 2;
      int i7 = i6 + (i4 >= 220 ? 64 : 44);
      int i8 = i6 + i4 - 36;
      int i9 = i8 - 28;
      int i10 = (i3 - 48) / 3;
      return new AtmosphereMenuLayout(i5, i6, i3, i4, i7, i10, i9 - 12 - i7, i9, i8);
   }

   public MenuLayout.Rect card(int i11) {
      return new MenuLayout.Rect(this.left + 16 + i11 * (this.cardWidth + 8), this.cardY, this.cardWidth, this.cardHeight);
   }

   public MenuLayout.Rect motion() {
      return new MenuLayout.Rect(this.left + 16, this.footerY, Math.min(112, this.width - 160), 24);
   }

   public MenuLayout.Rect back() {
      return new MenuLayout.Rect(this.left + this.width - 140, this.footerY, 58, 24);
   }

   public MenuLayout.Rect apply() {
      return new MenuLayout.Rect(this.left + this.width - 74, this.footerY, 58, 24);
   }
}
