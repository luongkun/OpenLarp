package com.larpclient;

public record ClickGuiLayout(
   int left, int top, int width, int height, int contentX, int right, int bodyTop, int bottom, int inspectorX, boolean columns, int inspectorWidth
) {
   public ClickGuiLayout(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, boolean flag) {
      this(i, i2, i3, i4, i5, i6, i7, i8, i9, flag, 0);
   }

   public boolean detachedInspector() {
      return this.inspectorWidth > 0;
   }

   public int navigationRight() {
      return this.contentX - 14;
   }

   public boolean containsNavigation(double d, double d2) {
      return d >= this.left && d < this.contentX - 8 && d2 >= this.top + 12 && d2 < this.bottom;
   }

   public int moduleCardRight(double d3) {
      return this.moduleListRight(d3) - 10;
   }

   public int moduleScrollbarX(double d4) {
      return this.moduleListRight(d4) - 3;
   }

   public int presetLeft() {
      return this.left + 8;
   }

   public int presetWidth() {
      return Math.min(108, (this.right - this.presetLeft() - 8) / 2);
   }

   public int larpPresetLeft() {
      return this.presetLeft() + this.presetWidth() + 8;
   }

   public int navigationTop() {
      return this.top + 56;
   }

   public int navigationGap() {
      return 22;
   }

   public int accountY() {
      return this.bottom - 36;
   }

   public int navigationBottom() {
      return this.accountY() - 8;
   }

   public int navigationPitch(int i10) {
      return 20;
   }

   public int navigationScrollLimit(int i11) {
      return Math.max(0, this.navigationPitch(i11) * i11 + this.navigationGap() - (this.navigationBottom() - this.navigationTop()));
   }

   public int themeSwitchY() {
      return this.bottom + 6;
   }

   public int themeSwitchHeight() {
      return 20;
   }

   public int profileLeft() {
      return this.larpPresetLeft() + this.presetWidth() + 12;
   }

   public int profileWidth() {
      return Math.max(1, this.right - this.profileLeft() - 4);
   }

   public int profileY() {
      return this.bottom + 12;
   }

   public int helpLeft() {
      return this.left + 12;
   }

   public int helpWidth() {
      return Math.max(1, this.width - 24);
   }

   public int helpY() {
      return this.bottom + 31;
   }

   public int sunkenX() {
      return this.contentX - 6;
   }

   public int sunkenY() {
      return this.top + 6;
   }

   public int sunkenWidth() {
      return this.right + 4 - this.sunkenX();
   }

   public int sunkenHeight() {
      return this.bottom + 2 - this.sunkenY();
   }

   public int moduleListLeft(double d5) {
      return this.contentX - (int)Math.round(12.0 * (1.0 - Math.clamp(d5, 0.0, 1.0)));
   }

   public int moduleListRight(double d6) {
      if (this.columns && !this.detachedInspector()) {
         int i12 = Math.min(72, (this.right - this.contentX) / 8);
         return this.inspectorX - 10 + (int)Math.round(i12 * (1.0 - Math.clamp(d6, 0.0, 1.0)));
      } else {
         return this.right;
      }
   }

   public ClickGuiLayout moduleInspector(double d7) {
      if (this.detachedInspector()) {
         return new ClickGuiLayout(
            this.inspectorX,
            this.top,
            this.inspectorWidth,
            this.height,
            this.inspectorX,
            this.inspectorX + this.inspectorWidth,
            this.top + 12,
            this.top + this.height - 10,
            this.inspectorX,
            true
         );
      } else if (!this.columns) {
         return new ClickGuiLayout(this.left, this.top, this.width, this.height, this.contentX, this.right, this.bodyTop, this.bottom, this.contentX, false);
      } else {
         int i13 = (int)Math.round(12.0 * (1.0 - Math.clamp(d7, 0.0, 1.0)));
         return new ClickGuiLayout(
            this.left,
            this.top,
            this.width,
            this.height,
            this.columns ? this.contentX : this.contentX + i13,
            this.right + i13,
            this.bodyTop,
            this.bottom,
            this.inspectorX + i13,
            this.columns
         );
      }
   }

   public int moduleInspectorClipLeft(double d8) {
      if (this.detachedInspector()) {
         return this.inspectorX;
      } else {
         return this.columns ? Math.max(this.moduleListRight(d8) + 10, this.moduleInspector(d8).inspectorX()) : this.contentX;
      }
   }

   public int moduleGridColumns() {
      return this.moduleCardRight(0.0) - this.contentX >= 340 ? 2 : 1;
   }

   public int moduleCardWidth() {
      return Math.max(1, (this.moduleCardRight(0.0) - this.contentX - (this.moduleGridColumns() - 1) * 6) / this.moduleGridColumns());
   }

   public int moduleCardX(int i14, double d9) {
      return this.moduleListLeft(d9) + i14 % this.moduleGridColumns() * (this.moduleCardWidth() + 6);
   }

   public int moduleContentHeight(int i15) {
      return (i15 + this.moduleGridColumns() - 1) / this.moduleGridColumns() * 38;
   }

   public boolean containsWorkspace(double d10, double d11) {
      return d10 >= this.contentX && d10 < this.right && d11 >= this.top + 12 && d11 < this.bottom;
   }

   public ClickGuiLayout offset(int i16, int i17) {
      return new ClickGuiLayout(
         this.left + i16,
         this.top + i17,
         this.width,
         this.height,
         this.contentX + i16,
         this.right + i16,
         this.bodyTop + i17,
         this.bottom + i17,
         this.inspectorX + i16,
         this.columns,
         this.inspectorWidth
      );
   }

   public static ClickGuiLayout calculateModules(int i18, int i19, double d12) {
      int i20 = Math.max(1, Math.max(Math.min(530, i18 - 16), Math.min(620, i18 - 268)));
      int i21 = Math.max(1, Math.min(408, i19 - 16));
      int i22 = i18 >= 766 ? Math.min(224, i18 - i20 - 28) : 0;
      int i23 = (i18 - i20 - i22 - 12) / 2;
      int i24 = i22 == 0 ? (i18 - i20) / 2 : i23 + (int)Math.round(8.0 * (1.0 - Math.clamp(d12 * 2.0, 0.0, 1.0)));
      int i25 = (i19 - i21) / 2;
      int i26 = Math.min(118, Math.max(106, i20 / 5));
      int i27 = i24 + i26 + 10;
      int i28 = i24 + i20 - 10;
      int i29 = i22 == 0 ? i27 : i23 + i20 + 12;
      return new ClickGuiLayout(i24, i25, i20, i21, i27, i28, i25 + 50, i25 + i21 - 44, i29, i22 > 0, i22);
   }

   public static ClickGuiLayout calculate(int i30, int i31) {
      ClickGuiLayout clickGuiLayout = calculateModules(i30, i31, 0.0);
      return new ClickGuiLayout(
         clickGuiLayout.left(), clickGuiLayout.top(), clickGuiLayout.width(), clickGuiLayout.height(), clickGuiLayout.contentX(), clickGuiLayout.right(), clickGuiLayout.bodyTop(), clickGuiLayout.bottom(), clickGuiLayout.contentX(), false
      );
   }
}
