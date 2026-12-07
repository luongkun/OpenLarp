package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public abstract class GuiPanel extends Screen {
   protected final List<GuiWidget> guiWidgets = new ArrayList<>();
   protected GuiWidget guiWidget;
   protected GuiWidget guiWidget2;

   protected GuiPanel(String text2) {
      super(Text.literal(text2));
   }

   protected void clearWidgets() {
      for (GuiWidget guiWidget3 : this.guiWidgets) {
         guiWidget3.reset();
      }

      this.guiWidgets.clear();
      this.guiWidget = this.guiWidget2 = null;
   }

   protected boolean accepts(GuiWidget guiWidget4, double d, double d2) {
      return guiWidget4.contains(d, d2);
   }

   @Override
   public boolean mouseClicked(Click click2, boolean flag4) {
      if (this.guiWidget != null && this.guiWidget.keyReleased(click2.button())) {
         return true;
      } else {
         for (GuiWidget guiWidget5 : this.guiWidgets) {
            if (this.accepts(guiWidget5, click2.x(), click2.y())) {
               if (this.guiWidget != null && this.guiWidget != guiWidget5) {
                  this.guiWidget.reset();
               }

               this.guiWidget = guiWidget5;
               guiWidget5.y = true;
               guiWidget5.flag3 = false;
               if (guiWidget5.click(click2.x(), click2.y(), click2.button())) {
                  this.guiWidget2 = guiWidget5;
                  return true;
               }
            }
         }

         if (this.guiWidget != null) {
            this.guiWidget.reset();
         }

         this.guiWidget = null;
         return false;
      }
   }

   @Override
   public boolean mouseDragged(Click click3, double d3, double d4) {
      if (this.guiWidget2 != null) {
         this.guiWidget2.drag(click3.x(), click3.y());
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseReleased(Click click4) {
      if (this.guiWidget2 != null) {
         this.guiWidget2.release();
      }

      this.guiWidget2 = null;
      return true;
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      if (keyInput.key() != 258) {
         return this.guiWidget != null && this.guiWidget.key(keyInput.key()) ? true : super.keyPressed(keyInput);
      } else {
         int i = (keyInput.modifiers() & 1) != 0 ? -1 : 1;
         int i2 = this.guiWidget == null ? (i > 0 ? -1 : 0) : this.guiWidgets.indexOf(this.guiWidget);
         if (this.guiWidget != null) {
            this.guiWidget.reset();
         }

         for (int i3 = 0; i3 < this.guiWidgets.size(); i3++) {
            i2 = Math.floorMod(i2 + i, this.guiWidgets.size());
            GuiWidget guiWidget6 = this.guiWidgets.get(i2);
            if (guiWidget6.flag2 && guiWidget6.flag) {
               this.guiWidget = guiWidget6;
               guiWidget6.y = true;
               guiWidget6.flag3 = true;
               this.focusChanged(guiWidget6);
               break;
            }
         }

         return true;
      }
   }

   protected void focusChanged(GuiWidget guiWidget7) {
   }

   @Override
   public boolean charTyped(CharInput charInput) {
      return this.guiWidget != null && this.guiWidget.character(charInput.codepoint());
   }

   @Override
   public boolean shouldPause() {
      return false;
   }
}
