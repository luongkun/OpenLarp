package com.larpclient;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;

public final class ThemePreviewWidget extends GuiWidget {
   private final BooleanSupplier booleanSupplier;
   private final Consumer<Boolean> consumer;

   public ThemePreviewWidget(BooleanSupplier condition, Consumer<Boolean> consumer2) {
      this.booleanSupplier = condition;
      this.consumer = consumer2;
      this.intValue3 = 52;
   }

   @Override
   public void render(DrawContext context, int i, int i2) {
      int i3 = Math.max(1, (this.intValue2 - 6) / 2);

      for (int i4 = 0; i4 < 2; i4++) {
         int i5 = i4 == 0 ? 1 : 0;
         int i6 = this.intValue + i4 * (i3 + 6);
         int i7 = i5 != 0 ? -131587 : -15724526;
         int i8 = i5 != 0 ? -1776409 : -14408664;
         GuiDrawing.fillRounded(context, i6, this.x, i3, 36, 6, i7);
         GuiDrawing.drawTrackColor(context, i6, this.x, i3, 36, 6, GuiTheme.intValue8);
         GuiDrawing.fillRounded(context, i6 + 5, this.x + 4, 8, 28, 2, i5 != 0 ? -723723 : -15132387);

         for (int i9 = 0; i9 < 3; i9++) {
            GuiDrawing.fillRounded(context, i6 + 16, this.x + 7 + i9 * 7, Math.max(1, i3 - 22), 4, 2, i8);
         }

         TextDrawing.drawRole(
            context,
            i5 != 0 ? "Light" : "Dark",
            i6 + 4,
            this.x + 40,
            i5 == (this.booleanSupplier.getAsBoolean() ? 1 : 0) ? GuiTheme.intValue6 : GuiTheme.intValue7,
            TextDrawing.Role.HELP
         );
      }

      if (this.y && this.flag3) {
         GuiDrawing.drawButton(context, this.intValue, this.x, this.intValue2, this.intValue3, 6);
      }
   }

   @Override
   public boolean click(double d, double d2, int i10) {
      if (i10 == 0 && this.contains(d, d2)) {
         this.consumer.accept(d < this.intValue + this.intValue2 / 2.0);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int i11) {
      if (i11 != 263 && i11 != 262 && i11 != 32 && i11 != 257) {
         return false;
      } else {
         this.consumer.accept(i11 == 263 || i11 != 262 && !this.booleanSupplier.getAsBoolean());
         return true;
      }
   }
}
