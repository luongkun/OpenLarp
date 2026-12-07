package com.larpclient;

import com.larpclient.module.GUIAnimation;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public final class TextInputWidget extends GuiWidget {
   public String text = "";
   private final String text2;
   private final int intValue4;
   private boolean flag4;
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);
   private final CaretAnimator caretAnimator = new CaretAnimator();
   private final Consumer<String> consumer;
   private Runnable runnable;
   private Function<String, List<String>> function;
   private List<String> strings = List.of();
   private String text3;
   private int intValue5;
   private boolean flag5;
   private boolean flag6;
   public String text4 = "";
   public int intValue6 = -1;

   public TextInputWidget getTextInputWidget() {
      this.flag6 = true;
      return this;
   }

   public String displayText() {
      return this.flag6 ? "*".repeat(this.text.codePointCount(0, this.text.length())) : this.text;
   }

   public TextInputWidget withSuggestions(Function<String, List<String>> fn) {
      this.function = fn;
      this.text3 = null;
      return this;
   }

   public String suggestion() {
      if (!this.flag6 && this.function != null && !this.text.isBlank()) {
         if (!this.text.equals(this.text3)) {
            this.text3 = this.text;
            this.intValue5 = 0;
            this.flag5 = false;
            this.strings = this.function
               .apply(this.text)
               .stream()
               .filter(arg -> arg.length() <= this.intValue4)
               .filter(arg -> !arg.equalsIgnoreCase(this.text))
               .limit(6L)
               .toList();
         }

         return !this.flag5 && !this.strings.isEmpty() ? this.strings.get(this.intValue5) : "";
      } else {
         return "";
      }
   }

   public boolean acceptSuggestion() {
      if (!this.y) {
         return false;
      } else {
         String text5 = this.suggestion();
         if (text5.isEmpty()) {
            return false;
         } else {
            this.text = text5;
            this.flag4 = false;
            this.commit();
            this.flag5 = true;
            this.text3 = this.text;
            return true;
         }
      }
   }

   private void commit() {
      this.text3 = null;
      this.flag5 = false;
      this.consumer.accept(this.text);
   }

   private boolean cycleSuggestion(int i) {
      if (i == 262) {
         return this.acceptSuggestion();
      } else if ((i == 264 || i == 265 || i == 256) && !this.suggestion().isEmpty()) {
         if (i == 256) {
            this.flag5 = true;
         } else {
            this.intValue5 = Math.floorMod(this.intValue5 + (i == 265 ? -1 : 1), this.strings.size());
         }

         return true;
      } else {
         return false;
      }
   }

   public void markDirty() {
      this.flag4 = true;
   }

   public TextInputWidget onSubmit(Runnable task) {
      this.runnable = task;
      return this;
   }

   public TextInputWidget(String text6, Consumer<String> consumer2) {
      this(text6, consumer2, 64);
   }

   public TextInputWidget(String text7, Consumer<String> consumer3, int i2) {
      this.intValue4 = i2;
      this.text2 = text7;
      this.consumer = consumer3;
   }

   @Override
   public void render(DrawContext context, int i3, int i4) {
      double d = this.animatedValue.value(this.y ? 1.0 : 0.0, 180);
      if (this.intValue6 < 0) {
         GuiDrawing.drawPanelFaded(context, this.intValue, this.x, this.intValue2, this.intValue3, d);
      } else {
         GuiDrawing.drawPanel(context, this.intValue, this.x, this.intValue2, this.intValue3, this.intValue6, d);
      }

      GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
      String text8 = this.displayText();
      this.caretAnimator.update(text8, System.nanoTime(), !this.flag6 && this.y && gUIAnimation != null && gUIAnimation.animatesChat());
      int i5 = this.x + (this.intValue3 - 9) / 2;
      int i6 = this.text4.isEmpty() ? 6 : 26;
      if (!this.text4.isEmpty()) {
         GuiIcons.drawIcon(
            context,
            GuiIcons.icon(this.text4),
            this.intValue + 9,
            this.x + (this.intValue3 - 12) / 2,
            12,
            ColorMath.lerpColor(GuiTheme.intValue10, GuiTheme.intValue6, d * 0.6)
         );
      }

      context.enableScissor(this.intValue + i6, this.x + 2, this.intValue + this.intValue2 - 6, this.x + this.intValue3 - 2);

      try {
         if (this.text.isEmpty()) {
            TextDrawing.drawRegular(context, TextDrawing.ellipsize(this.text2, this.intValue2 - i6 - 6), this.intValue + i6, i5, GuiTheme.intValue10);
         } else {
            int i7 = TextDrawing.width(text8);
            int i8 = this.intValue + i6 - Math.max(0, i7 + (this.y ? TextDrawing.width("_") : 0) - (this.intValue2 - i6 - 6));
            if (!this.caretAnimator.isAnimating()) {
               TextDrawing.drawRegular(context, text8, i8, i5, GuiTheme.intValue6);
            } else {
               int i9 = 0;

               while (i9 < text8.length()) {
                  int i10 = text8.codePointAt(i9);
                  String text9 = new String(Character.toChars(i10));
                  int i11 = i8 + TextDrawing.width(text8.substring(0, i9));
                  if (i11 + TextDrawing.width(text9) >= this.intValue + i6 && i11 < this.intValue + this.intValue2 - 6) {
                     context.getMatrices().pushMatrix();
                     context.getMatrices().translate(0.0F, (float)this.caretAnimator.offsetAt(i9));

                     try {
                        TextDrawing.drawRegular(context, text9, i11, i5, this.caretAnimator.animatedIndex(GuiTheme.intValue6, i9));
                     } finally {
                        context.getMatrices().popMatrix();
                     }
                  }

                  i9 += Character.charCount(i10);
               }
            }

            if (this.y) {
               String text10 = this.suggestion();
               if (!text10.isEmpty()) {
                  if (text10.regionMatches(true, 0, this.text, 0, this.text.length())) {
                     TextDrawing.drawRegular(context, text10.substring(this.text.length()), i8 + i7, i5, ColorMath.fade(GuiTheme.intValue7, 0.65));
                  } else {
                     String text11 = "Tab: " + text10;
                     int i12 = TextDrawing.widthOfRole(text11, TextDrawing.Role.HELP);
                     if (i7 + i12 + 18 <= this.intValue2) {
                        TextDrawing.drawRole(context, text11, this.intValue + this.intValue2 - i12 - 6, i5, GuiTheme.intValue7, TextDrawing.Role.HELP);
                     }
                  }
               }

               GuiTextureDrawing.fill(context, i8 + i7, i5, 1, 9, GuiTheme.intValue6);
            }
         }
      } finally {
         context.disableScissor();
      }
   }

   @Override
   public boolean click(double d2, double d3, int i13) {
      this.flag4 = false;
      this.y = i13 == 0 && this.contains(d2, d3);
      return this.y;
   }

   @Override
   public boolean character(int i14) {
      if (this.y && !Character.isISOControl(i14)) {
         if (this.flag4) {
            this.text = "";
            this.flag4 = false;
         }

         if (this.text.length() + Character.charCount(i14) > this.intValue4) {
            return false;
         } else {
            this.text = this.text + new String(Character.toChars(i14));
            this.commit();
            GuiSounds.play(GuiSounds.Sound.TYPING);
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean key(int i15) {
      if (!this.y) {
         return false;
      } else if (this.cycleSuggestion(i15)) {
         return true;
      } else if ((i15 == 257 || i15 == 335) && this.runnable != null) {
         this.runnable.run();
         return true;
      } else {
         MinecraftClient client2 = MinecraftClient.getInstance();
         long l = client2.getWindow().getHandle();
         int i16 = GLFW.glfwGetKey(l, 341) != 1 && GLFW.glfwGetKey(l, 345) != 1 ? 0 : 1;
         if (i16 != 0 && i15 == 86) {
            this.setText(client2.keyboard.getClipboard());
         } else if (i16 != 0 && i15 == 65) {
            this.flag4 = true;
         } else if (i15 == 259 && !this.text.isEmpty()) {
            GuiSounds.play(GuiSounds.Sound.TYPING);
            if (this.flag4) {
               this.text = "";
               this.flag4 = false;
               this.commit();
               return true;
            }

            this.text = this.text.substring(0, this.text.offsetByCodePoints(this.text.length(), -1));
            this.commit();
         } else if (i15 == 256) {
            this.y = false;
         }

         return true;
      }
   }

   public void setText(String text12) {
      if (this.y && text12 != null) {
         String text13 = text12.replaceAll("[\\p{Cntrl}]", " ");
         if (this.flag4) {
            this.text = "";
            this.flag4 = false;
         }

         int i17 = Math.min(text13.length(), Math.max(0, this.intValue4 - this.text.length()));
         if (i17 > 0 && i17 < text13.length() && Character.isHighSurrogate(text13.charAt(i17 - 1)) && Character.isLowSurrogate(text13.charAt(i17))) {
            i17--;
         }

         this.text = this.text + text13.substring(0, i17);
         this.commit();
         GuiSounds.play(GuiSounds.Sound.TYPING);
      }
   }
}
