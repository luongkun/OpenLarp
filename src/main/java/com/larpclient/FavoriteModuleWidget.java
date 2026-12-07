package com.larpclient;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;

public final class FavoriteModuleWidget extends GuiWidget {
   private final BooleanSupplier booleanSupplier;
   private final Runnable runnable;
   private final AnimatedValue animatedValue;
   private final AnimatedValue animatedValue2 = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue3 = new AnimatedValue(0.0);
   private long longValue;
   private ActionButton actionButton;

   public FavoriteModuleWidget(BooleanSupplier condition, Runnable task) {
      this.booleanSupplier = condition;
      this.runnable = task;
      this.animatedValue = new AnimatedValue(condition.getAsBoolean() ? 1.0 : 0.0);
   }

   public void attachTo(ActionButton actionButton2) {
      this.actionButton = actionButton2;
      this.bounds(actionButton2.intValue + actionButton2.intValue2 - 62, actionButton2.x + (actionButton2.intValue3 - 22) / 2, 22);
      this.intValue3 = 22;
      this.flag = actionButton2.flag;
      this.flag2 = actionButton2.flag2;
   }

   public String tooltip() {
      return this.booleanSupplier.getAsBoolean() ? "Remove from favorites" : "Add to favorites";
   }

   @Override
   public void render(DrawContext context, int i, int i2) {
      if (this.flag) {
         double d = this.animatedValue.value(this.booleanSupplier.getAsBoolean() ? 1.0 : 0.0, 160);
         double d2 = this.animatedValue2.value(this.contains(i, i2) || this.y && this.flag3 ? 1.0 : 0.0, 160);
         double d3 = this.animatedValue3.value(System.nanoTime() < this.longValue ? 1.0 : 0.0, 100);
         ThemePalette themePalette = this.actionButton == null ? ThemePalette.atAsMi(0.0, 0.0, GuiTheme.intValue) : this.actionButton.getThemePalette();
         float f = this.actionButton == null ? 0.0F : this.actionButton.getPressAmount();
         context.getMatrices().pushMatrix();

         try {
            context.getMatrices().translate(0.0F, -f);
            if (d2 > 0.001 || d3 > 0.001) {
               GuiDrawing.fillRounded(
                  context,
                  this.intValue,
                  this.x,
                  this.intValue2,
                  this.intValue3,
                  GuiTheme.intValue15,
                  ColorMath.withAlpha(themePalette.title(), d2 * 0.07 + d3 * 0.07)
               );
            }

            int i3 = this.intValue + (this.intValue2 - 11) / 2;
            int i4 = this.x + (this.intValue3 - 11) / 2;
            int i5 = ColorMath.lerpColor(themePalette.subtitle(), themePalette.title(), d2 * 0.5);
            GuiIcons.drawIcon(context, GuiIcons.icon("star"), i3, i4, 11, i5);
            if (d > 0.001 && ThemePalette.contrast(GuiTheme.intValue, themePalette.background()) < 3.0) {
               GuiIcons.drawIcon(context, GuiIcons.icon("star"), i3 - 1, i4 - 1, 13, i5);
            }

            if (d > 0.001) {
               GuiIcons.drawIcon(context, GuiIcons.icon("star-filled"), i3, i4, 11, ColorMath.fade(GuiTheme.intValue | 0xFF000000, d));
            }

            if (this.y && this.flag3) {
               GuiDrawing.drawButton(context, this.intValue, this.x, this.intValue2, this.intValue3, 4);
            }
         } finally {
            context.getMatrices().popMatrix();
         }
      }
   }

   public void render2(DrawContext context2, int i6, int i7) {
      String text = TextDrawing.ellipsize(this.tooltip(), i6 - 22);
      int i8 = TextDrawing.width(text) + 14;
      int i9 = Math.clamp((long)(this.intValue + this.intValue2 / 2 - i8 / 2), 4, Math.max(4, i6 - i8 - 4));
      int i10 = Math.clamp((long)(this.x - 23), 4, Math.max(4, i7 - 23));
      GuiDrawing.fillRounded(context2, i9, i10, i8, 19, 4, GuiTheme.intValue13);
      TextDrawing.drawRegular(context2, text, i9 + 7, i10 + 5, GuiTheme.intValue6);
   }

   private void toggle() {
      this.longValue = System.nanoTime() + 110000000L;
      this.runnable.run();
      GuiSounds.play(GuiSounds.Sound.CLICK);
   }

   @Override
   public boolean click(double d4, double d5, int i11) {
      if (this.contains(d4, d5) && i11 == 0) {
         this.toggle();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int i12) {
      if (!this.flag || !this.flag2 || !this.y || i12 != 257 && i12 != 32) {
         return false;
      } else {
         this.toggle();
         return true;
      }
   }
}
