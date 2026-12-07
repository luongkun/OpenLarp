package com.larpclient;

import net.minecraft.client.gui.DrawContext;

public final class InfoRowWidget extends GuiWidget {
   private final String text;
   private final String z;

   public InfoRowWidget(String text2, String text3) {
      this.text = text2;
      this.z = text3;
      this.flag2 = false;
   }

   @Override
   public void render(DrawContext context, int i, int i2) {
      if (GuiTheme.isLight()) {
         GuiDrawing.drawOutlined(context, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue19, GuiTheme.intValue4, 0.6);
      } else {
         GuiDrawing.drawSurface(context, this.intValue, this.x, this.intValue2, this.intValue3, 6, GuiTheme.intValue4, 0.3);
      }

      TextDrawing.drawRole(
         context,
         TextDrawing.ellipsizeRole(this.text, this.intValue2 - 20, TextDrawing.Role.MODULE),
         this.intValue + 10,
         this.x + 8,
         GuiTheme.intValue6,
         TextDrawing.Role.MODULE
      );
      TextDrawing.drawRole(
         context,
         TextDrawing.ellipsizeRole(this.z, this.intValue2 - 20, TextDrawing.Role.HELP),
         this.intValue + 10,
         this.x + 21,
         GuiTheme.intValue7,
         TextDrawing.Role.HELP
      );
   }
}
