package com.larpclient;

public record ProfileGridLayout(int columns, int cardWidth, int height) {
   public static final int CARD_HEIGHT = 48;
   public static final int GAP = 8;

   public static ProfileGridLayout calculate(int i, int i2) {
      int i3 = Math.clamp((long)((i + 8) / 200), 1, 3);
      int i4 = Math.max(1, (i - 8 * (i3 - 1)) / i3);
      int i5 = (i2 + i3 - 1) / i3;
      return new ProfileGridLayout(i3, i4, Math.max(0, i5 * 56 - 8));
   }

   public int columnX(int i6) {
      return i6 % this.columns * (this.cardWidth + 8);
   }

   public int rowY(int i7) {
      return i7 / this.columns * 56;
   }
}
