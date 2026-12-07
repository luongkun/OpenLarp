package com.larpclient;

import com.larpclient.module.Emotes;
import java.util.List;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public final class EmoteWheelScreen extends Screen {
   private static final int INT_VALUE = 38;
   private static final int INT_VALUE2 = 32;
   private static final int INT_VALUE3 = 5;
   private final Emotes emotes;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final AnimatedValue[] animatedValues = new AnimatedValue[]{
      new AnimatedValue(0.0), new AnimatedValue(0.0), new AnimatedValue(0.0), new AnimatedValue(0.0)
   };
   private int intValue = -1;
   private double doubleValue = Double.NaN;
   private float floatValue = 1.0F;
   private boolean flag;

   public EmoteWheelScreen(Emotes emotes2) {
      super(Text.literal("Emotes"));
      this.emotes = emotes2;
      this.animatedValue.value(1.0, 160);
   }

   public static int sliceAt(double d, double d2, double d3) {
      if (d * d + d2 * d2 < d3 * d3) {
         return -1;
      } else if (Math.abs(d) > Math.abs(d2)) {
         return d > 0.0 ? 1 : 3;
      } else {
         return d2 > 0.0 ? 2 : 0;
      }
   }

   private void updateHover(double d4, double d5) {
      double d6 = d4 - this.width / 2.0;
      double d7 = d5 - this.height / 2.0;
      this.intValue = sliceAt(d6, d7, 38.0F * this.floatValue);
      this.doubleValue = this.intValue < 0 ? Double.NaN : Math.atan2(d7, d6);
   }

   private void playSelected() {
      if (!this.flag) {
         this.flag = true;
         List list = this.emotes.slotEmotes();
         if (this.intValue >= 0 && !"Empty".equals(list.get(this.intValue))) {
            this.emotes.play(this.intValue);
         } else if (this.intValue < 0 && this.emotes.isPlaying()) {
            this.emotes.stop("stopped from the wheel");
         } else {
            ClientLog.debug("Emotes", "Wheel closed without an emote (slot {})", this.intValue < 0 ? "hub" : this.intValue + 1);
         }

         this.close();
      }
   }

   @Override
   public void tick() {
      int i = this.emotes.getWheelKey();
      boolean flag2 = KeybindNames.isPressed(this.client.getWindow().getHandle(), i);
      if (!this.emotes.isRuntimeActive() || this.client.player == null) {
         this.close();
      } else if (!flag2) {
         this.playSelected();
      }
   }

   @Override
   public boolean keyReleased(KeyInput keyInput) {
      if (keyInput.key() == this.emotes.getWheelKey()) {
         this.playSelected();
         return true;
      } else {
         return super.keyReleased(keyInput);
      }
   }

   @Override
   public void mouseMoved(double d8, double d9) {
      this.updateHover(d8, d9);
   }

   @Override
   public boolean mouseClicked(Click click, boolean flag3) {
      this.updateHover(click.x(), click.y());
      if (click.button() == 0) {
         this.playSelected();
      } else {
         this.close();
      }

      return true;
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Override
   public void renderBackground(DrawContext context, int i2, int i3, float f) {
      GuiTextureDrawing.fill(context, 0, 0, this.width, this.height, ColorMath.withAlpha(-16777216, 0.25 * this.animatedValue.current()));
   }

   @Override
   public void render(DrawContext context2, int i4, int i5, float f2) {
      super.render(context2, i4, i5, f2);
      List list2 = this.emotes.slotEmotes();
      double d10 = this.animatedValue.value(1.0, 160);
      int i6 = this.width / 2;
      int i7 = this.height / 2;
      float f3 = (float)Math.min(1.0, (Math.min(this.width, this.height) - 24) / 236.0);
      this.floatValue = (float)((0.9 + 0.1 * d10) * f3);
      this.updateHover(i4, i5);

      try (GuiScaleScope guiScaleScope = GuiScaleScope.push(d10)) {
         context2.getMatrices().pushMatrix();

         try {
            context2.getMatrices().translate(i6, i7);
            context2.getMatrices().scale(this.floatValue, this.floatValue);

            for (int i8 = 0; i8 < 4; i8++) {
               this.drawSlot(context2, i8, (String)list2.get(i8));
            }

            this.drawCenter(context2, list2);
         } finally {
            context2.getMatrices().popMatrix();
         }

         this.drawHint(context2, i6, i7 + Math.round(108.0F * this.floatValue));
      }
   }

   private void drawSlot(DrawContext context3, int i9, String text2) {
      boolean flag4 = "Empty".equals(text2);
      EmoteCatalog.Emote emote2 = EmoteCatalog.find(text2);
      double d11 = this.animatedValues[i9].value(i9 == this.intValue ? 1.0 : 0.0, 160);
      int i10 = flag4 ? ColorMath.withAlpha(GuiTheme.intValue13, 0.5) : ColorMath.withAlpha(GuiTheme.intValue13, 0.84);
      int i11 = ColorMath.lerpColor(
         i10, ColorMath.withAlpha(ColorMath.lerpColor(GuiTheme.intValue13, GuiTheme.intValue, 0.2), 0.94), flag4 ? d11 * 0.4 : d11
      );
      int i12 = ColorMath.lerpColor(ColorMath.withAlpha(-1381654, 0.09), flag4 ? ColorMath.withAlpha(-1381654, 0.3) : GuiTheme.intValue, d11);
      EmoteWheelRenderer.drawSlice(context3, i9, d11 * 5.0, i11, i12);
      double d12 = (i9 - 1) * Math.PI / 2.0;
      double d13 = 67.0 + d11 * 5.0;
      int i13 = (int)Math.round(Math.cos(d12) * d13);
      int i14 = (int)Math.round(Math.sin(d12) * d13);
      TextDrawing.Role role = TextDrawing.Role.BODY;
      if (!flag4 && emote2 != null) {
         int i17 = ColorMath.lerpColor(GuiTheme.intValue7, -1381654, 0.55 + 0.45 * d11);
         context3.drawTexture(RenderPipelines.GUI_TEXTURED, emote2.icon(), i13 - 19, i14 - 19 - 5, 0.0F, 0.0F, 38, 38, 96, 96, 96, 96, GuiScaleScope.apply(i17));
         int i16 = ColorMath.lerpColor(GuiTheme.intValue6, -1381654, d11);
         TextDrawing.drawRole(context3, text2, i13 - TextDrawing.widthOfRole(text2, role) / 2, i14 + 19 - 4, i16, role);
      } else {
         int i15 = ColorMath.lerpColor(GuiTheme.intValue10, GuiTheme.intValue7, d11);
         GuiTextureDrawing.fill(context3, i13 - 5, i14 - 9, 11, 1, i15);
         GuiTextureDrawing.fill(context3, i13, i14 - 14, 1, 11, i15);
         TextDrawing.drawRole(context3, "Empty", i13 - TextDrawing.widthOfRole("Empty", role) / 2, i14 + 4, i15, role);
      }
   }

   private void drawCenter(DrawContext context4, List<String> list3) {
      GuiTextureDrawing.fillRect(context4, 0, 0, 32, ColorMath.withAlpha(GuiTheme.intValue13, 0.9));
      GuiDrawing.drawTrackColor(context4, -32, -32, 65, 65, 32, ColorMath.withAlpha(-1381654, 0.12));
      int i18 = -1381654;
      String text3;
      String text4;
      if (this.intValue >= 0) {
         text3 = list3.get(this.intValue);
         boolean flag5 = "Empty".equals(text3);
         text4 = flag5 ? "No emote" : (this.emotes.isPlaying() && text3.equals(this.emotes.currentEmote()) ? "Playing" : "Release");
         if (flag5) {
            i18 = GuiTheme.intValue10;
         }
      } else {
         text3 = this.emotes.isPlaying() ? "Stop" : "Cancel";
         text4 = this.emotes.isPlaying() ? this.emotes.currentEmote() : "Emotes";
         i18 = GuiTheme.intValue7;
      }

      TextDrawing.Role role3 = TextDrawing.Role.MODULE;
      text3 = ellipsize(text3, role3, 54);
      TextDrawing.drawRole(context4, text3, -TextDrawing.widthOfRole(text3, role3) / 2, -8, i18, role3);
      TextDrawing.Role role2 = TextDrawing.Role.EYEBROW;
      text4 = ellipsize(text4, role2, 50);
      TextDrawing.drawRole(context4, text4, -TextDrawing.widthOfRole(text4, role2) / 2, 5, GuiTheme.intValue10, role2);
      if (!Double.isNaN(this.doubleValue)) {
         int i19 = (int)Math.round(Math.cos(this.doubleValue) * 35.0);
         int i20 = (int)Math.round(Math.sin(this.doubleValue) * 35.0);
         GuiTextureDrawing.fillRect(context4, i19, i20, 2, GuiTheme.intValue);
      }
   }

   private void drawHint(DrawContext context5, int i21, int i22) {
      String text5 = KeybindNames.nameOf(this.emotes.getWheelKey());
      String text6 = "Release " + text5 + " to play  ·  Esc to cancel";
      TextDrawing.Role role4 = TextDrawing.Role.HELP;
      TextDrawing.drawRole(context5, text6, i21 - TextDrawing.widthOfRole(text6, role4) / 2, i22, GuiTheme.intValue7, role4);
   }

   private static String ellipsize(String text7, TextDrawing.Role role5, int i23) {
      if (TextDrawing.widthOfRole(text7, role5) <= i23) {
         return text7;
      } else {
         String text8 = text7;

         while (text8.length() > 1 && TextDrawing.widthOfRole(text8 + "...", role5) > i23) {
            text8 = text8.substring(0, text8.length() - 1);
         }

         return text8.strip() + "...";
      }
   }
}
