package com.larpclient;

import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;

public final class AnimatedButton extends ButtonWidget {
   private final AnimatedButton.Variant variant;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private TitleIntroAnimation.Transform transform = TitleIntroAnimation.Transform.REST;
   private double doubleValue;
   public Consumer<DrawContext> consumer;

   public AnimatedButton(net.minecraft.text.Text text2, AnimatedButton.Variant variant2, Runnable task, MenuLayout.Rect rect) {
      super(rect.x(), rect.y(), rect.width(), rect.height(), text2, arg -> task.run(), DEFAULT_NARRATION_SUPPLIER);
      this.variant = variant2;
   }

   public static int backgroundColor(AnimatedButton.Variant variant3, double d) {
      int i = switch (variant3) {
         case PRIMARY -> -2171170;
         case SECONDARY -> -5592406;
         case QUIET -> -6513508;
         case SESSION -> -3618616;
      };
      return ColorMath.lerpColor(i, -657931, d);
   }

   public static int textColor(double d2, boolean flag2) {
      return flag2 ? -657931 : ColorMath.withAlpha(-3092272, d2 * 0.65);
   }

   public static void drawScaledText(DrawContext context, float f, int i2, float f2, int i3) {
      if (!(f2 <= 0.0F) && i3 >>> 24 != 0) {
         context.getMatrices().pushMatrix();

         try {
            context.getMatrices().translate(f, i2);
            context.getMatrices().scale(f2 / 2.0F, 1.0F);
            context.fill(-1, 0, 1, 1, i3);
         } finally {
            context.getMatrices().popMatrix();
         }
      }
   }

   public void setTransform(TitleIntroAnimation.Transform transform2) {
      this.transform = transform2;
   }

   public double alpha() {
      return this.transform.alpha();
   }

   public double getHoverProgress() {
      return this.doubleValue;
   }

   @Override
   protected void drawIcon(DrawContext context2, int i4, int i5, float f3) {
      if (!(this.transform.alpha() <= 0.0)) {
         context2.getMatrices().pushMatrix();

         try {
            float f4 = this.getX() + this.getWidth() / 2.0F;
            float f5 = this.getY() + this.getHeight() / 2.0F;
            context2.getMatrices().translate((float)(f4 + this.transform.x()), (float)(f5 + this.transform.y()));
            context2.getMatrices().rotate((float)this.transform.rotation());
            context2.getMatrices().scale((float)this.transform.scaleX(), (float)this.transform.scaleY());
            context2.getMatrices().translate(-f4, -f5);
            this.drawFocusRing(context2);
         } finally {
            context2.getMatrices().popMatrix();
         }
      }
   }

   private void drawFocusRing(DrawContext context3) {
      boolean flag3 = LarpClient.getInstance().getProfileManager().getX().flag;
      boolean flag4 = MinecraftClient.getInstance().getNavigationType().isKeyboard();
      int i6 = this.active && this.isFocused() && flag4 ? 1 : 0;
      double d3 = this.active && this.isHovered() && !flag4 ? 1.0 : 0.0;
      double d4 = flag3 ? this.animatedValue.value(d3, 140) : d3;
      if (i6 != 0) {
         d4 = 1.0;
      }

      this.doubleValue = d4;
      if (this.consumer != null) {
         this.consumer.accept(context3);
      } else {
         int i7 = this.getX();
         int i8 = this.getY();
         int i9 = this.getWidth();
         int i10 = this.getHeight();
         String text3 = TextDrawing.truncateFont(this.getMessage().getString(), i9 - 40, TextDrawing.Font.MEDIUM);
         int i11 = TextDrawing.measure(text3, TextDrawing.Font.MEDIUM);
         int i12 = i8 + (i10 - 9) / 2;
         TextDrawing.draw(
            context3,
            text3,
            i7 + (i9 - i11) / 2,
            i12,
            ColorMath.fade(backgroundColor(this.variant, d4), this.transform.alpha()),
            TextDrawing.Font.MEDIUM
         );
         if (d4 > 0.0) {
            drawScaledText(
               context3,
               i7 + i9 / 2.0F,
               Math.min(i12 + 13, i8 + i10 - 1),
               (float)(i11 * d4),
               ColorMath.fade(textColor(d4, i6 != 0), this.transform.alpha())
            );
         }
      }
   }

   public static enum Variant {
      PRIMARY,
      SECONDARY,
      QUIET,
      SESSION;
   }
}
