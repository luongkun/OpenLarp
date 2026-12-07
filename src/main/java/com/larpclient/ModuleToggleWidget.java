package com.larpclient;

import com.larpclient.module.Module;
import net.minecraft.client.gui.DrawContext;

final class ModuleToggleWidget extends GuiWidget {
   private final String text;
   private final Module module;
   private final AnimatedValue animatedValue;

   ModuleToggleWidget(String text2, Module module2) {
      this.text = text2;
      this.module = module2;
      this.intValue3 = 26;
      this.animatedValue = new AnimatedValue(module2.isEnabled() ? 1.0 : 0.0);
   }

   @Override
   public void render(DrawContext context, int i, int i2) {
      String text3 = this.text.isEmpty() ? (this.module.isEnabled() ? "Enabled" : "Disabled") : this.text;
      double d = this.animatedValue.value(this.module.isEnabled() ? 1.0 : 0.0, 180);
      int i3 = ColorMath.lerpColor(GuiTheme.intValue10, ThemePalette.readableAccent(GuiTheme.animatedAccent(this.intValue), GuiTheme.intValue13), d);
      TextDrawing.Role role = TextDrawing.Role.HELP;
      TextDrawing.drawRole(
         context, TextDrawing.ellipsizeRole(text3, this.intValue2 - 38, role), this.intValue + 4, this.x + (this.intValue3 - role.lineHeight()) / 2, i3, role
      );
      GuiDrawing.drawCheckboxAnimated(context, this.intValue + this.intValue2 - 28, this.x + (this.intValue3 - 13) / 2, d);
      if (this.y && this.flag3) {
         GuiDrawing.drawButton(context, this.intValue + this.intValue2 - 28, this.x + (this.intValue3 - 13) / 2, 24, 13, 6);
      }
   }

   @Override
   public boolean click(double d2, double d3, int i4) {
      if (i4 == 0 && this.contains(d2, d3)) {
         this.toggle();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int i5) {
      if (!this.flag || !this.flag2 || !this.y || i5 != 257 && i5 != 32) {
         return false;
      } else {
         this.toggle();
         return true;
      }
   }

   private void toggle() {
      this.module.toggle();
      GuiSounds.play(this.module.isEnabled() ? GuiSounds.Sound.INSTANCE : GuiSounds.Sound.OFF);
   }
}
