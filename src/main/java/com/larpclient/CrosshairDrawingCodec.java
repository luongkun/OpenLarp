package com.larpclient;

import java.util.BitSet;

public final class CrosshairDrawingCodec {
   public static final int INT_VALUE = 15;
   public static final int INT_VALUE2 = 7;
   private static final int INT_VALUE3 = 225;
   private static final int INT_VALUE4 = 57;
   public static final CrosshairDrawingCodec INSTANCE = new CrosshairDrawingCodec(new BitSet(225));
   public static final CrosshairDrawingCodec INSTANCE2;
   private final BitSet bitSet;

   private CrosshairDrawingCodec(BitSet bitSet2) {
      this.bitSet = bitSet2;
   }

   private static int cellIndex(int i, int i2) {
      if (i >= 0 && i2 >= 0 && i < 15 && i2 < 15) {
         return i2 * 15 + i;
      } else {
         throw new IndexOutOfBoundsException("Cell outside the drawing");
      }
   }

   public boolean isFilled(int i3, int i4) {
      return this.bitSet.get(cellIndex(i3, i4));
   }

   public boolean isEmpty() {
      return this.bitSet.isEmpty();
   }

   public int cardinality() {
      return this.bitSet.cardinality();
   }

   public CrosshairDrawingCodec withCell(int i5, int i6, boolean flag) {
      int i7 = cellIndex(i5, i6);
      if (this.bitSet.get(i7) == flag) {
         return this;
      } else {
         BitSet bitSet3 = (BitSet)this.bitSet.clone();
         bitSet3.set(i7, flag);
         return new CrosshairDrawingCodec(bitSet3);
      }
   }

   public String encode() {
      StringBuilder builder = new StringBuilder(57);

      for (int i8 = 0; i8 < 57; i8++) {
         int i9 = 0;

         for (int i10 = 0; i10 < 4; i10++) {
            if (this.bitSet.get(i8 * 4 + i10)) {
               i9 |= 8 >> i10;
            }
         }

         builder.append(Character.forDigit(i9, 16));
      }

      return builder.toString();
   }

   public static CrosshairDrawingCodec parse(String text) {
      if (text != null && text.length() == 57) {
         BitSet bitSet4 = new BitSet(225);

         for (int i11 = 0; i11 < 57; i11++) {
            int i12 = Character.digit(text.charAt(i11), 16);
            if (i12 < 0) {
               throw new IllegalArgumentException("Expected hex digits");
            }

            for (int i13 = 0; i13 < 4; i13++) {
               if ((i12 & 8 >> i13) != 0) {
                  if (i11 * 4 + i13 >= 225) {
                     throw new IllegalArgumentException("Cell outside the drawing");
                  }

                  bitSet4.set(i11 * 4 + i13);
               }
            }
         }

         return new CrosshairDrawingCodec(bitSet4);
      } else {
         throw new IllegalArgumentException("Expected 57 hex digits");
      }
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof CrosshairDrawingCodec crosshairDrawingCodec && this.bitSet.equals(crosshairDrawingCodec.bitSet);
   }

   @Override
   public int hashCode() {
      return this.bitSet.hashCode();
   }

   static {
      BitSet bitSet5 = new BitSet(225);
      bitSet5.set(cellIndex(7, 7));

      for (int i14 = 2; i14 <= 4; i14++) {
         bitSet5.set(cellIndex(7 - i14, 7));
         bitSet5.set(cellIndex(7 + i14, 7));
         bitSet5.set(cellIndex(7, 7 - i14));
         bitSet5.set(cellIndex(7, 7 + i14));
      }

      INSTANCE2 = new CrosshairDrawingCodec(bitSet5);
   }
}
