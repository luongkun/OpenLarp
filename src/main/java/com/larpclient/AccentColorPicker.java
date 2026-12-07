package com.larpclient;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.DrawContext;

public final class AccentColorPicker extends GuiWidget {
   private static final int[] INTS = new int[]{-15198181, -1096636, -429290, -1395960, -14498466, -16337196, -12877066, -5745161, -1292135};
   private final IntConsumer intConsumer;
   private int intValue4;

   public AccentColorPicker(IntConsumer intConsumer2) {
      this.intConsumer = intConsumer2;
      this.intValue3 = 18;
   }

   @Override
   public void render(DrawContext context, int i, int i2) {
      int i3 = Math.max(1, this.intValue2 / INTS.length);
      int i4 = Math.min(12, i3 - 1);

      for (int i5 = 0; i5 < INTS.length; i5++) {
         int i6 = this.intValue + i5 * i3;
         GuiDrawing.fillRounded(context, i6, this.x + 2, i4, i4, 4, INTS[i5]);
         RoundedShapePipeline.drawRoundedOutline(
            context, i6, this.x + 2, i4, i4, 4.0F, ColorMath.fade(GuiTheme.intValue26, 1.6), ColorMath.fade(GuiTheme.intValue27, 2.0)
         );
         if (GuiTheme.intValue == INTS[i5]) {
            RoundedShapePipeline.drawRoundedFill(context, i6 - 2, this.x, i4 + 4, i4 + 4, 6.0F, ColorMath.withAlpha(GuiTheme.intValue6, 0.8));
         }

         if (this.y && this.flag3 && this.intValue4 == i5) {
            GuiDrawing.drawButton(context, i6 - 2, this.x, i4 + 4, i4 + 4, 6);
         }
      }
   }

   @Override
   public boolean click(double d, double d2, int i7) {
      if (i7 == 0 && this.contains(d, d2)) {
         this.intValue4 = Math.clamp((long)((int)(d - this.intValue) / Math.max(1, this.intValue2 / INTS.length)), 0, INTS.length - 1);
         this.intConsumer.accept(INTS[this.intValue4]);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int i8) {
      if (i8 != 263 && i8 != 262 && i8 != 32 && i8 != 257) {
         return false;
      } else {
         this.intValue4 = Math.floorMod(this.intValue4 + (i8 == 263 ? -1 : (i8 == 262 ? 1 : 0)), INTS.length);
         this.intConsumer.accept(INTS[this.intValue4]);
         return true;
      }
   }
}
