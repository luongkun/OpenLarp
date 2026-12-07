package com.larpclient;

import java.util.ArrayList;
import java.util.List;

public final class FlowLayout {
   public static final int INT_VALUE = 24;
   public static final int INT_VALUE2 = 6;

   public static FlowLayout.Rows layout(int i, List<Integer> list) {
      int i2 = Math.max(1, i);
      int i3 = 0;
      int i4 = 0;
      ArrayList list2 = new ArrayList();

      for (int i5 : list) {
         int i6 = Math.clamp((long)i5, 1, i2);
         if (i3 > 0 && i3 + i6 > i2) {
            i3 = 0;
            i4 += 30;
         }

         list2.add(new FlowLayout.Cell(i3, i4, i6));
         i3 += i6 + 6;
      }

      return new FlowLayout.Rows(List.copyOf(list2), list2.isEmpty() ? 0 : i4 + 24);
   }

   private FlowLayout() {
   }

   public record Cell(int x, int y, int width) {
   }

   public record Rows(List<FlowLayout.Cell> cells, int height) {
   }
}
