package com.larpclient;

public record RootMenuLayout(int width, int height, int rowHeight, int menuWidth, int menuY, int logoSize, int wordmarkWidth) {
   public static final int WORDMARK_WIDTH = 57;

   public static RootMenuLayout calculate(int i, int i2) {
      return calculate(i, i2, 57);
   }

   public static RootMenuLayout calculate(int i3, int i4, int i5) {
      int i6 = i4 < 220 ? 20 : (i4 < 300 ? 22 : 28);
      int i7 = i4 < 220 ? 16 : (i4 < 300 ? 22 : (i4 < 360 ? 30 : 38));
      int i8 = utilityHeight(i4);
      int i9 = gap(i4);
      int i10 = groupGap(i4);
      int i11 = i7 + brandGap(i4);
      int i12 = i11 + i6 * 2 + i9 + i10 + i8 * 2 + i9 + quitGap(i4) + quitHeight(i4);
      int i13 = Math.max(34, (i4 - i12) / 2 - 4);
      return new RootMenuLayout(i3, i4, i6, Math.min(208, i3 - 40), i13 + i11, i7, Math.max(1, i5));
   }

   private static int gap(int i14) {
      return i14 < 220 ? 2 : 4;
   }

   private static int groupGap(int i15) {
      return i15 < 220 ? 5 : (i15 < 300 ? 8 : 12);
   }

   private static int utilityHeight(int i16) {
      return i16 < 220 ? 20 : (i16 < 300 ? 22 : 28);
   }

   private static int quitGap(int i17) {
      return i17 < 220 ? 4 : (i17 < 300 ? 8 : 12);
   }

   private static int quitHeight(int i18) {
      return i18 < 220 ? 14 : 18;
   }

   private static int brandGap(int i19) {
      return i19 < 220 ? 8 : (i19 < 300 ? 12 : 24);
   }

   public float brandScale() {
      return this.height < 220 ? 1.0F : (this.height < 300 ? 1.25F : 1.75F);
   }

   public int lockupGap() {
      return Math.round(this.logoSize * 0.26F);
   }

   public MenuLayout.Rect navigation(int i20) {
      int i21 = (this.width - this.menuWidth) / 2;
      int i22 = this.menuY + this.rowHeight * 2 + gap(this.height) + groupGap(this.height);

      return switch (i20) {
         case 0, 1 -> new MenuLayout.Rect(i21, this.menuY + i20 * (this.rowHeight + gap(this.height)), this.menuWidth, this.rowHeight);
         case 2, 3 -> new MenuLayout.Rect(i21, i22 + (i20 - 2) * (utilityHeight(this.height) + gap(this.height)), this.menuWidth, utilityHeight(this.height));
         case 4 -> new MenuLayout.Rect(
            this.width / 2 - 50, i22 + utilityHeight(this.height) * 2 + gap(this.height) + quitGap(this.height), 100, quitHeight(this.height)
         );
         default -> throw new IllegalArgumentException("Unknown root menu action");
      };
   }

   public MenuLayout.Rect logo() {
      int i23 = (int)Math.ceil(this.wordmarkWidth * this.brandScale());
      return new MenuLayout.Rect(
         (this.width - this.logoSize - this.lockupGap() - i23) / 2, this.menuY - brandGap(this.height) - this.logoSize, this.logoSize, this.logoSize
      );
   }

   public MenuLayout.Rect title() {
      MenuLayout.Rect rect = this.logo();
      int i24 = (int)Math.ceil(this.wordmarkWidth * this.brandScale());
      int i25 = (int)Math.ceil(9.0F * this.brandScale());
      return new MenuLayout.Rect(rect.x() + this.logoSize + this.lockupGap(), rect.y() + (this.logoSize - i25) / 2, i24, i25);
   }

   public MenuLayout.Rect account() {
      return new MenuLayout.Rect(12, 10, Math.min(140, (this.width - 32) / 2), 22);
   }
}
