package com.larpclient;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;

public final class SectionHeaderWidget extends GuiWidget {
   private final String text;
   private final BooleanSupplier booleanSupplier;
   private final boolean flag4;

   public SectionHeaderWidget(String text2) {
      this(text2, () -> true);
   }

   public SectionHeaderWidget(String text3, BooleanSupplier condition) {
      this(text3, condition, false);
   }

   public SectionHeaderWidget(String text4, BooleanSupplier condition2, boolean flag3) {
      this.text = text4;
      this.booleanSupplier = condition2;
      this.flag4 = flag3;
      this.intValue3 = flag3 ? 16 : 22;
      this.flag2 = false;
   }

   public boolean getAsBoolean() {
      return this.booleanSupplier.getAsBoolean();
   }

   @Override
   public void render(DrawContext context, int i, int i2) {
      if (this.flag) {
         if (this.flag4) {
            TextDrawing.drawRole(
               context,
               TextDrawing.ellipsizeRole(this.text, this.intValue2, TextDrawing.Role.SECTION),
               this.intValue,
               this.x + 3,
               GuiTheme.intValue6,
               TextDrawing.Role.SECTION
            );
         } else {
            TextDrawing.Role role = TextDrawing.Role.EYEBROW;
            String text5 = TextDrawing.ellipsizeRole(this.text.toUpperCase(Locale.ROOT), this.intValue2 - 8, role);
            int i3 = this.x + this.intValue3 - role.lineHeight() - 2;
            TextDrawing.drawRole(context, text5, this.intValue + 4, i3, GuiTheme.intValue10, role);
            if (GuiTheme.isLight()) {
               int i4 = this.intValue + 4 + TextDrawing.widthOfRole(text5, role) + 6;
               GuiTextureDrawing.drawCrispOutline(
                  context, i4, i3 + role.lineHeight() / 2, this.intValue + this.intValue2 - 4 - i4, false, GuiTheme.intValue26
               );
            }
         }
      }
   }
}
