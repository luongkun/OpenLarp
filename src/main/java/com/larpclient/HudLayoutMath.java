package com.larpclient;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public final class HudLayoutMath {
   public static HudLayoutMath.Rect clampRect(HudLayoutMath.Rect rect, int i, int i2) {
      return new HudLayoutMath.Rect(
         clampOffset(rect.x() + rect.width() - 4, 8, i), clampOffset(rect.y() + rect.height() - 4, 8, i2), Math.min(8, i), Math.min(8, i2)
      );
   }

   public static int clampOffset(int i3, int i4, int i5) {
      return Math.clamp((long)i3, 0, Math.max(0, i5 - i4));
   }

   public static HudLayoutMath.AxisSnap snapAxis(int i6, int i7, int i8, boolean flag, boolean flag2, int i9) {
      int i10 = Math.max(0, i8 - i7);
      int i11 = clampOffset(i6, i7, i8);
      if (flag) {
         int[] is = new int[]{0, i10 / 2, i10};
         int[] is2 = new int[]{0, i8 / 2, i8};

         for (int i12 = 0; i12 < is.length; i12++) {
            if (i9 == is2[i12] && Math.abs(i6 - is[i12]) <= 7) {
               return new HudLayoutMath.AxisSnap(is[i12], is2[i12]);
            }
         }

         int i16 = -1;
         int i13 = 5;

         for (int i14 = 0; i14 < is.length; i14++) {
            int i15 = Math.abs(i6 - is[i14]);
            if (i15 < i13) {
               i16 = i14;
               i13 = i15;
            }
         }

         if (i16 >= 0) {
            return new HudLayoutMath.AxisSnap(is[i16], is2[i16]);
         }
      }

      if (flag2) {
         i11 = clampOffset((int)Math.round(i11 / 8.0) * 8, i7, i8);
      }

      return new HudLayoutMath.AxisSnap(i11, -1);
   }

   public static HudLayoutMath.Rect avoidOverlap(HudLayoutMath.Rect rect2, int i17, int i18, int i19, int i20, List<HudLayoutMath.Rect> list) {
      int i21 = Math.min(i17, Math.max(1, i19 - 4));
      int i22 = clampOffset(rect2.x, i21, i19);
      HudLayoutMath.Rect[] rects = new HudLayoutMath.Rect[]{
         new HudLayoutMath.Rect(i22, rect2.y - i18 - 3, i21, i18),
         new HudLayoutMath.Rect(i22, rect2.y + rect2.height + 3, i21, i18),
         new HudLayoutMath.Rect(rect2.x + rect2.width + 3, clampOffset(rect2.y, i18, i20), i21, i18),
         new HudLayoutMath.Rect(rect2.x - i21 - 3, clampOffset(rect2.y, i18, i20), i21, i18)
      };

      for (HudLayoutMath.Rect rect3 : rects) {
         if (rect3.x >= 0
            && rect3.y >= 0
            && rect3.x + rect3.width <= i19
            && rect3.y + rect3.height <= i20
            && !rect3.intersects(rect2)
            && list.stream().noneMatch(rect3::intersects)) {
            return rect3;
         }
      }

      return null;
   }

   public static double scale(double d, double d2, int i23) {
      return d * i23 / Math.max(1.0, d2);
   }

   public static <T> T pick(List<T> list2, Predicate<T> filter, Function<T, HudLayoutMath.Rect> fn, double d3, double d4) {
      for (int i24 = list2.size() - 1; i24 >= 0; i24--) {
         Object obj = list2.get(i24);
         if (filter.test((T)obj) && fn.apply((T)obj).contains(d3, d4, 12)) {
            return (T)obj;
         }
      }

      return null;
   }

   public static boolean any(boolean flag3, boolean flag4, boolean flag5) {
      return flag3 || flag4 || flag5;
   }

   private HudLayoutMath() {
   }

   public record AxisSnap(int position, int guide) {
   }

   public record Drag(double x, double y) {
      public HudLayoutMath.Snap move(
         double d5, double d6, HudLayoutMath.Rect rect4, int i25, int i26, boolean flag6, boolean flag7, boolean flag8, int i27, int i28
      ) {
         HudLayoutMath.AxisSnap axisSnap = HudLayoutMath.snapAxis((int)Math.round(d5 - this.x), rect4.width, i25, flag6 && !flag8, flag7 && !flag8, i27);
         HudLayoutMath.AxisSnap axisSnap2 = HudLayoutMath.snapAxis((int)Math.round(d6 - this.y), rect4.height, i26, flag6 && !flag8, flag7 && !flag8, i28);
         return new HudLayoutMath.Snap(axisSnap.position, axisSnap2.position, axisSnap.guide, axisSnap2.guide);
      }
   }

   public record Rect(int x, int y, int width, int height) {
      public boolean intersects(HudLayoutMath.Rect rect5) {
         return this.x < rect5.x + rect5.width && this.x + this.width > rect5.x && this.y < rect5.y + rect5.height && this.y + this.height > rect5.y;
      }

      public boolean contains(double d7, double d8, int i29) {
         int i30 = Math.max(this.width, i29);
         int i31 = Math.max(this.height, i29);
         return d7 >= this.x - (i30 - this.width) / 2.0
            && d7 < this.x + this.width + (i30 - this.width) / 2.0
            && d8 >= this.y - (i31 - this.height) / 2.0
            && d8 < this.y + this.height + (i31 - this.height) / 2.0;
      }
   }

   public record ResizeDrag(HudLayoutMath.Rect bounds, double mouseX, double mouseY, double initialScale) {
      public double scale(double d9, double d10) {
         double d11 = Math.max(1, this.bounds.width());
         double d12 = Math.max(1, this.bounds.height());
         double d13 = 1.0 + ((d9 - this.mouseX) * d11 + (d10 - this.mouseY) * d12) / (d11 * d11 + d12 * d12);
         return Math.clamp(this.initialScale * d13, 0.5, 2.5);
      }
   }

   public record Snap(int x, int y, int guideX, int guideY) {
   }
}
