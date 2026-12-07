package com.larpclient;

import net.minecraft.client.gui.DrawContext;

public abstract class GuiWidget {
   public int intValue;
   public int x;
   public int intValue2;
   public int intValue3 = 24;
   public boolean flag = true;
   public boolean flag2 = true;
   public boolean y;
   public boolean flag3;

   public void bounds(int i, int i2, int i3) {
      this.intValue = i;
      this.x = i2;
      this.intValue2 = i3;
   }

   public boolean contains(double d, double d2) {
      return this.flag && this.flag2 && GuiTextureDrawing.contains(d, d2, this.intValue, this.x, this.intValue2, this.intValue3);
   }

   public abstract void render(DrawContext var1, int var2, int var3);

   public boolean click(double d3, double d4, int i4) {
      return false;
   }

   public void drag(double d5, double d6) {
   }

   public void release() {
   }

   public boolean key(int i5) {
      return false;
   }

   public boolean character(int i6) {
      return false;
   }

   public boolean keyReleased(int i7) {
      return false;
   }

   public void reset() {
      this.y = false;
      this.flag3 = false;
      this.release();
   }
}
