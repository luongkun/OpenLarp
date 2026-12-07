package com.larpclient.update;

import com.larpclient.MenuLayout;
import com.larpclient.RootMenuLayout;

public final class UpdateLayout {
   private UpdateLayout() {
   }

   public static UpdateLayout.Notice notice(int i, int i2) {
      RootMenuLayout rootMenuLayout = RootMenuLayout.calculate(i, i2);
      int i3 = rootMenuLayout.navigation(0).x() - 24;
      if (i3 >= 180 && i2 >= 300) {
         int i5 = Math.min(208, i3);
         int i6 = i2 - 84;
         return new UpdateLayout.Notice(
            new MenuLayout.Rect(12, i6, i5, 72),
            new MenuLayout.Rect(20, i6 + 44, i5 - 80, 22),
            new MenuLayout.Rect(12 + i5 - 64, i6 + 44, 56, 22),
            false
         );
      } else {
         int i4 = Math.max(1, Math.min(144, (i - 40) / 2));
         MenuLayout.Rect rect = new MenuLayout.Rect(i - 12 - i4, 10, i4, 22);
         return new UpdateLayout.Notice(rect, rect, new MenuLayout.Rect(0, 0, 0, 0), true);
      }
   }

   public static UpdateLayout.Dialog dialog(int i7, int i8) {
      int i9 = Math.max(1, Math.min(440, i7 - 24));
      int i10 = Math.max(1, Math.min(358, i8 - 16));
      int i11 = (i7 - i9) / 2;
      int i12 = (i8 - i10) / 2;
      return new UpdateLayout.Dialog(i11, i12, i9, i10, i12 + 56, i12 + i10 - 92, i12 + i10 - 82);
   }

   public record Dialog(int x, int y, int width, int height, int textTop, int textBottom, int actionsY) {
      public int textHeight() {
         return Math.max(1, this.textBottom - this.textTop);
      }
   }

   public record Notice(MenuLayout.Rect surface, MenuLayout.Rect open, MenuLayout.Rect later, boolean compact) {
   }
}
