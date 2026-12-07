package com.larpclient;

import com.larpclient.module.ModeSetting;
import net.minecraft.client.gui.DrawContext;

public final class ModeCycleWidget extends GuiWidget {
   private final ModeSetting modeSetting;

   public ModeCycleWidget(ModeSetting modeSetting2) {
      this.modeSetting = modeSetting2;
      this.intValue3 = 20;
   }

   @Override
   public void render(DrawContext context, int i, int i2) {
      int i3 = Math.max(1, this.intValue2 / this.modeSetting.getModes().size());

      for (int i4 = 0; i4 < this.modeSetting.getModes().size(); i4++) {
         String text = this.modeSetting.getModes().get(i4);
         boolean flag = this.modeSetting.is(text);
         int i5 = this.intValue + i4 * i3;
         int i6 = Math.max(1, i3 - 3);
         int i7 = flag ? ThemePalette.readableAccent(GuiTheme.animatedAccent(i5), GuiTheme.intValue4 | 0xFF000000) : GuiTheme.intValue11 | 0xFF000000;
         int i8 = GuiTheme.isLight() ? 7 : 5;
         if (flag) {
            GuiDrawing.fillRoundedF(context, i5, this.x, i6, this.intValue3, i8, 5.0F, ColorMath.withAlpha(i7, 0.22));
         }

         GuiDrawing.fillRounded(context, i5, this.x, i6, this.intValue3, i8, i7);
         GuiDrawing.drawTrackColor(context, i5, this.x, i6, this.intValue3, i8, flag ? i7 : GuiTheme.intValue8);
         TextDrawing.drawRole(
            context, TextDrawing.ellipsizeRole(text, i3 - 9, TextDrawing.Role.HELP), i5 + 4, this.x + 6, ThemePalette.controlInk(i7), TextDrawing.Role.HELP
         );
      }

      if (this.y && this.flag3) {
         GuiDrawing.drawButton(context, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.isLight() ? 7 : 5);
      }
   }

   @Override
   public boolean click(double d, double d2, int i9) {
      if (i9 == 0 && this.contains(d, d2)) {
         int i10 = Math.max(1, this.intValue2 / this.modeSetting.getModes().size());
         this.modeSetting
            .setValue(this.modeSetting.getModes().get(Math.clamp((long)((int)(d - this.intValue) / i10), 0, this.modeSetting.getModes().size() - 1)));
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
         int i12 = this.modeSetting.getModes().indexOf(this.modeSetting.getValue());
         this.modeSetting.setValue(this.modeSetting.getModes().get(Math.floorMod(i12 + (i11 == 263 ? -1 : 1), this.modeSetting.getModes().size())));
         return true;
      }
   }
}
