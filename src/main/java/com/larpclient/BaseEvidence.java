package com.larpclient;

import net.minecraft.util.math.Box;

public record BaseEvidence(int storage, int utilities, int crafted, int altered, int dedicated, int sampleY, String clue, Box bounds, int enderChests) {
   public static final BaseEvidence EMPTY = new BaseEvidence(0, 0, 0, 0, 0, 0, "");

   public BaseEvidence(int i, int i2, int i3, int i4, int i5, int i6, String text, Box box) {
      this(i, i2, i3, i4, i5, i6, text, box, 0);
   }

   public BaseEvidence(int i7, int i8, int i9, int i10, int i11, int i12, String text2) {
      this(i7, i8, i9, i10, i11, i12, text2, null);
   }

   public boolean qualifies(String text3, int i13, int i14) {
      return this.qualifies(text3, i13, i14, 1);
   }

   public boolean qualifies(String text4, int i15, int i16, int i17) {
      if (this.dedicated > this.enderChests || this.enderChests >= i17) {
         return true;
      } else if (text4.equals("Conservative")) {
         return false;
      } else {
         return this.storage >= i15 && this.utilities >= i16
            ? true
            : text4.equals("Broad") && this.storage >= Math.max(2, i15 / 2) && (this.utilities > 0 || this.crafted >= 16 || this.altered >= 4);
      }
   }

   public int weight() {
      return Math.min(this.dedicated, 8) * 32
         + Math.min(this.storage, 32) * 3
         + Math.min(this.utilities, 16) * 2
         + Math.min(this.crafted, 32) / 4
         + Math.min(this.altered, 8);
   }

   public String describe() {
      String text5 = this.storage + " storage, " + this.utilities + " utility";
      if (this.enderChests > 0) {
         text5 = text5 + ", " + this.enderChests + " ender chests";
      }

      if (this.crafted > 0) {
         text5 = text5 + ", " + this.crafted + " crafted";
      }

      if (this.altered > 0) {
         text5 = text5 + ", " + this.altered + " terrain clues";
      }

      return (this.dedicated > 0 ? this.clue + " · " : "Possible build · ") + text5 + " · Y:" + this.sampleY;
   }
}
