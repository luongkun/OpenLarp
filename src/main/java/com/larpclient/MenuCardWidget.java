package com.larpclient;

import java.util.function.Consumer;
import net.minecraft.client.gui.DrawContext;

public final class MenuCardWidget extends GuiWidget {
   public final String text;
   public final String text2;
   private final Runnable runnable;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue2 = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue3 = new AnimatedValue(0.0);
   private final AnimatedValue animatedValue4 = new AnimatedValue(0.0);
   private MenuPopupAnimation.PopupFrame popupFrame = new MenuPopupAnimation.PopupFrame(1.0, 0.0);
   public boolean z;
   public double doubleValue;
   public Consumer<DrawContext> consumer;
   public boolean flag4;
   public boolean flag5;
   public double doubleValue2 = 1.0;
   private long longValue;

   public MenuCardWidget(String text3, String text4, Runnable task) {
      this.text = text3;
      this.text2 = text4;
      this.runnable = task;
   }

   @Override
   public void render(DrawContext context, int i, int i2) {
      if (this.flag) {
         boolean flag6 = LarpClient.getInstance().getProfileManager().getX().flag;
         double d = flag6
            ? this.animatedValue.value(this.contains(i, i2) || this.y && this.flag3 ? 1.0 : 0.0, 140)
            : (this.contains(i, i2) || this.y && this.flag3 ? 1.0 : 0.0);
         double d2 = flag6 ? this.animatedValue2.value(System.nanoTime() < this.longValue ? 1.0 : 0.0, 90) : 0.0;
         double d3 = flag6 ? this.animatedValue3.value(this.flag4 ? 1.0 : 0.0, 220) : (this.flag4 ? 1.0 : 0.0);
         this.popupFrame = MenuPopupAnimation.frame(d, d2, this.doubleValue, flag6, this.z);
         int i3 = this.flag5 ? -24915 : GuiTheme.intValue6;
         context.getMatrices().pushMatrix();

         try {
            context.getMatrices().translate(this.intValue + this.intValue2 / 2.0F, (float)(this.x + this.intValue3 / 2.0 + this.popupFrame.offsetY()));
            context.getMatrices().scale((float)this.popupFrame.scale(), (float)this.popupFrame.scale());
            context.getMatrices().translate(-this.intValue - this.intValue2 / 2.0F, -this.x - this.intValue3 / 2.0F);
            GuiDrawing.fillRounded(
               context,
               this.intValue,
               this.x,
               this.intValue2,
               this.intValue3,
               5,
               ColorMath.fade(
                  ColorMath.lerpColor(
                     -987684056, ColorMath.withAlpha(this.flag5 ? -24915 : GuiTheme.intValue, 0.45), Math.max(d3 * 0.55, d * 0.6 + d2 * 0.2)
                  ),
                  this.doubleValue2
               )
            );
            if (this.y && this.flag3) {
               GuiDrawing.drawTrack(context, this.intValue, this.x, this.intValue2, this.intValue3, ColorMath.fade(GuiTheme.intValue, this.doubleValue2));
            }

            if (this.consumer != null) {
               this.consumer.accept(context);
            } else if (!this.text2.isEmpty()) {
               GuiIcons.drawIcon(
                  context,
                  GuiIcons.icon(this.text2),
                  this.intValue + (this.intValue2 - 14) / 2,
                  this.x + (this.intValue3 - 14) / 2,
                  14,
                  ColorMath.fade(this.flag2 ? i3 : GuiTheme.intValue10, this.doubleValue2)
               );
            } else {
               TextDrawing.drawCentered(
                  context,
                  TextDrawing.truncate(this.text, this.intValue2 - 12),
                  this.intValue + this.intValue2 / 2,
                  this.x + (this.intValue3 - 9) / 2,
                  ColorMath.fade(this.flag2 ? i3 : GuiTheme.intValue10, this.doubleValue2)
               );
            }
         } finally {
            context.getMatrices().popMatrix();
         }
      }
   }

   @Override
   public boolean contains(double d4, double d5) {
      return super.contains(this.popupFrame.localX(d4, this.intValue + this.intValue2 / 2.0), this.popupFrame.localY(d5, this.x + this.intValue3 / 2.0));
   }

   public void render(DrawContext context2, int i4, int i5, int i6, int i7) {
      if (this.flag) {
         boolean flag7 = LarpClient.getInstance().getProfileManager().getX().flag;
         int i8 = this.contains(i4, i5) || this.y && this.flag3 ? 1 : 0;
         double d6 = flag7 ? this.animatedValue4.value(i8 != 0 ? 1.0 : 0.0, i8 != 0 ? 160 : 100) : (i8 != 0 ? 1.0 : 0.0);
         if (!(d6 < 0.01)) {
            String text5 = TextDrawing.truncate(this.text, i6 - 20);
            int i9 = TextDrawing.regularWidth(text5) + 14;
            int i10 = Math.clamp((long)(this.intValue + this.intValue2 / 2 - i9 / 2), 4, Math.max(4, i6 - i9 - 4));
            int i11 = Math.clamp((long)(this.x - 23 + (int)Math.round(this.popupFrame.offsetY() + (1.0 - d6) * 4.0)), 4, Math.max(4, i7 - 24));
            GuiDrawing.fillRounded(context2, i10, i11, i9, 19, 4, ColorMath.fade(-283567328, d6));
            TextDrawing.drawText(context2, text5, i10 + 7, i11 + 5, ColorMath.fade(GuiTheme.intValue6, d6));
         }
      }
   }

   @Override
   public boolean click(double d7, double d8, int i12) {
      if (this.contains(d7, d8) && i12 == 0) {
         this.longValue = System.nanoTime() + 90000000L;
         this.runnable.run();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int i13) {
      if (!this.flag || !this.flag2 || !this.y || i13 != 257 && i13 != 32) {
         return false;
      } else {
         this.longValue = System.nanoTime() + 90000000L;
         this.runnable.run();
         return true;
      }
   }
}
