package com.larpclient;

import java.util.Arrays;

public final class CaretAnimator {
   private String text = "";
   private long[] longs = new long[0];
   private long longValue;

   public void update(String text2, long l, boolean flag) {
      this.longValue = l;
      if (!flag) {
         if (!text2.equals(this.text)) {
            this.longs = new long[text2.length()];
         }

         this.text = text2;
         Arrays.fill(this.longs, Long.MIN_VALUE);
      } else if (!text2.equals(this.text)) {
         int i = 0;

         while (i < this.text.length() && i < text2.length() && this.text.codePointAt(i) == text2.codePointAt(i)) {
            i += Character.charCount(text2.codePointAt(i));
         }

         int i2 = this.text.length();

         int i3;
         for (i3 = text2.length();
            i2 > i && i3 > i && this.text.codePointBefore(i2) == text2.codePointBefore(i3);
            i3 -= Character.charCount(text2.codePointBefore(i3))
         ) {
            i2 -= Character.charCount(this.text.codePointBefore(i2));
         }

         long[] ls = new long[text2.length()];
         System.arraycopy(this.longs, 0, ls, 0, i);
         Arrays.fill(ls, i, i3, l);
         System.arraycopy(this.longs, i2, ls, i3, this.text.length() - i2);
         this.text = text2;
         this.longs = ls;
      }
   }

   public double progressAt(int i4) {
      return i4 >= 0 && i4 < this.longs.length && this.longs[i4] != Long.MIN_VALUE
         ? AnimatedValue.Easing.CUBIC_OUT.apply((this.longValue - this.longs[i4]) / 1.8E8)
         : 1.0;
   }

   public double offsetAt(int i5) {
      return 3.0 * (1.0 - this.progressAt(i5));
   }

   public int animatedIndex(int i6, int i7) {
      int i8 = i6 >>> 24;
      if (i8 == 0) {
         i8 = 255;
      }

      return i6 & 16777215 | (int)Math.round(i8 * (0.4 + 0.6 * this.progressAt(i7))) << 24;
   }

   public boolean isAnimating() {
      for (int i9 = 0; i9 < this.longs.length; i9++) {
         if (this.progressAt(i9) < 1.0) {
            return true;
         }
      }

      return false;
   }

   public int length() {
      return this.longs.length;
   }

   public static final class Blink {
      private int intValue;

      public Blink(int i10) {
         this.intValue = i10;
      }

      public int next(int i11) {
         int i12 = this.intValue;
         this.intValue = this.intValue + Character.charCount(i11);
         return i12;
      }
   }
}
