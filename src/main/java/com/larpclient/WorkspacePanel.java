package com.larpclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;

public abstract class WorkspacePanel extends GuiPanel implements AtmosphereScreen {
   protected final Screen screen;
   protected int intValue;
   protected int intValue2;
   protected int intValue3;
   protected int intValue4;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private boolean flag;
   private boolean flag2;
   private long longValue;
   private double doubleValue = 1.0;
   private double doubleValue2;
   private double doubleValue3 = 1.0;

   protected WorkspacePanel(String text, Screen screen2) {
      super(text);
      this.screen = screen2;
   }

   @Override
   public boolean dimAtmosphere() {
      return true;
   }

   protected MenuCardWidget card(String text2, Runnable task, int i, int i2, int i3) {
      MenuCardWidget menuCardWidget = new MenuCardWidget(text2, "", task);
      menuCardWidget.bounds(i, i2, i3);
      menuCardWidget.intValue3 = 24;
      this.guiWidgets.add(menuCardWidget);
      return menuCardWidget;
   }

   protected void setScroll(int i4, int i5) {
      this.intValue3 = Math.min(i4, this.width - 24);
      this.intValue4 = Math.min(i5, this.height - 24);
      this.intValue = (this.width - this.intValue3) / 2;
      this.intValue2 = (this.height - this.intValue4) / 2;
   }

   protected void beginScroll(DrawContext context) {
      if (!this.flag) {
         this.flag = true;
         this.animatedValue.snapTo(0.0);
      }

      double d = LarpClient.getInstance().getProfileManager().getX().flag ? this.animatedValue.value(1.0, 260) : 1.0;
      if (this.flag2) {
         d = this.doubleValue3 * (1.0 - AnimatedValue.Easing.CUBIC_IN.apply((System.nanoTime() - this.longValue) / 1.6E8));
      }

      this.doubleValue = d;
      this.doubleValue2 = LarpClient.getInstance().getProfileManager().getX().flag ? (1.0 - d) * 12.0 : 0.0;
      context.getMatrices().pushMatrix();
      context.getMatrices().translate(0.0F, (float)this.doubleValue2);
      GuiDrawing.drawSunken(context, this.intValue, this.intValue2, this.intValue3, this.intValue4);
      GuiDrawing.fillRounded(context, this.intValue, this.intValue2, this.intValue3, this.intValue4, 7, ColorMath.fade(-451076058, d));
   }

   protected void drawControls(DrawContext context2, int i6, int i7) {
      for (GuiWidget guiWidget : this.guiWidgets) {
         if (guiWidget.flag) {
            if (guiWidget instanceof MenuCardWidget menuCardWidget2) {
               menuCardWidget2.doubleValue2 = this.doubleValue;
            }

            if (this.flag2) {
               guiWidget.flag2 = false;
            }

            guiWidget.render(context2, i6, i7);
         }
      }
   }

   @Override
   public void close() {
      if (!this.flag2) {
         if (!LarpClient.getInstance().getProfileManager().getX().flag) {
            this.client.setScreen(this.screen);
         } else {
            this.flag2 = true;
            this.doubleValue3 = this.doubleValue;
            this.longValue = System.nanoTime();

            for (GuiWidget guiWidget2 : this.guiWidgets) {
               guiWidget2.flag2 = false;
            }
         }
      }
   }

   @Override
   public void tick() {
      if (this.flag2 && System.nanoTime() - this.longValue >= 160000000L) {
         this.client.setScreen(this.screen);
      }
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      return !this.flag || this.doubleValue <= 0.15 || this.flag2 || super.keyPressed(keyInput);
   }

   @Override
   public boolean charTyped(CharInput charInput) {
      return !this.flag || this.doubleValue <= 0.15 || this.flag2 || super.charTyped(charInput);
   }

   private Click shiftClick(Click click) {
      return new Click(click.x(), click.y() - this.doubleValue2, click.buttonInfo());
   }

   @Override
   public boolean mouseClicked(Click click2, boolean flag3) {
      return !this.flag || this.doubleValue <= 0.15 || this.flag2 || super.mouseClicked(this.shiftClick(click2), flag3);
   }

   @Override
   public boolean mouseDragged(Click click3, double d2, double d3) {
      return this.flag2 || super.mouseDragged(this.shiftClick(click3), d2, d3);
   }

   @Override
   public boolean mouseReleased(Click click4) {
      return super.mouseReleased(this.shiftClick(click4));
   }

   protected int toContentInt(int i8) {
      return (int)Math.round(i8 - this.doubleValue2);
   }

   protected double toContentY(double d4) {
      return d4 - this.doubleValue2;
   }

   protected void endScroll(DrawContext context3) {
      context3.getMatrices().popMatrix();
   }

   @Override
   public boolean mouseScrolled(double d5, double d6, double d7, double d8) {
      return this.flag2;
   }

   protected boolean isScrolling() {
      return this.flag2;
   }

   protected double getScroll() {
      return this.doubleValue;
   }
}
