package com.larpclient;

import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class TextDrawing {
   private static int intValue;
   private static final TextMeasureCache TEXT_MEASURE_CACHE = new TextMeasureCache();
   private static final Style[] STYLES = Arrays.stream(TextDrawing.Font.values())
      .map(
         var0 -> var0 == TextDrawing.Font.MINECRAFT
            ? Style.EMPTY
            : Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("larp-client", var0.name().toLowerCase(Locale.ROOT))))
      )
      .toArray(Style[]::new);
   private static final Style STYLE = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("larp-client", "world_semibold")));
   private static int intValue2;

   public static int getRevision() {
      return intValue;
   }

   public static void invalidate() {
      TEXT_MEASURE_CACHE.invalidate(null, -1);
      intValue++;
   }

   public static int widthOfRole(String text2, TextDrawing.Role role2) {
      return isReady() ? measure(text2, role2.font2) : (int)Math.ceil(widthOfFont(text2, role2.font) * role2.floatValue);
   }

   public static String ellipsizeRole(String text3, int i, TextDrawing.Role role3) {
      return isReady() ? truncateFont(text3, i, role3.font2) : ellipsizeFont(text3, Math.max(0, (int)Math.floor(i / role3.floatValue)), role3.font);
   }

   public static void drawRole(DrawContext context, String text4, int i2, int i3, int i4, TextDrawing.Role role4) {
      if (isReady()) {
         draw(context, text4, i2, i3, i4, role4.font2);
      } else if (role4.floatValue == 1.0F) {
         drawFont(context, text4, i2, i3, i4, role4.font);
      } else {
         context.getMatrices().pushMatrix();

         try {
            context.getMatrices().translate(i2, i3);
            context.getMatrices().scale(role4.floatValue, role4.floatValue);
            drawFont(context, text4, 0, 0, i4, role4.font);
         } finally {
            context.getMatrices().popMatrix();
         }
      }
   }

   public static Text styled(String text5) {
      return Text.literal(text5).setStyle(STYLE);
   }

   public static TextDrawing.Callback pushScope() {
      intValue2++;
      return () -> intValue2--;
   }

   private static boolean isReady() {
      if (intValue2 > 0) {
         return true;
      } else {
         MinecraftClient client2 = MinecraftClient.getInstance();
         return client2 != null && client2.inGameHud != null && client2.currentScreen instanceof ClickGuiScreen;
      }
   }

   private static TextDrawing.Font resolveFont(TextDrawing.Font font3) {
      if (!isReady()) {
         return font3;
      } else {
         return switch (font3) {
            case REGULAR -> TextDrawing.Font.CLICK_MEDIUM;
            case MEDIUM -> TextDrawing.Font.CLICK_SEMIBOLD;
            case SEMIBOLD -> TextDrawing.Font.CLICK_SEMIBOLD;
            default -> font3;
         };
      }
   }

   public static int width(String text6) {
      return widthOfFont(text6, TextDrawing.Font.REGULAR);
   }

   public static int widthOfFont(String text7, TextDrawing.Font font4) {
      return measure(text7, resolveFont(font4));
   }

   public static void drawRegular(DrawContext context2, String text8, int i5, int i6, int i7) {
      drawFont(context2, text8, i5, i6, i7, TextDrawing.Font.REGULAR);
   }

   public static void drawFont(DrawContext context3, String text9, int i8, int i9, int i10, TextDrawing.Font font5) {
      draw(context3, text9, i8, i9, i10, resolveFont(font5));
   }

   public static String ellipsize(String text10, int i11) {
      return ellipsizeFont(text10, i11, TextDrawing.Font.REGULAR);
   }

   public static String ellipsizeFont(String text11, int i12, TextDrawing.Font font6) {
      return truncateFont(text11, i12, resolveFont(font6));
   }

   public static Text styledFont(String text12, TextDrawing.Font font7) {
      return Text.literal(text12).setStyle(STYLES[font7.ordinal()]);
   }

   public static int regularWidth(String text13) {
      return measure(text13, TextDrawing.Font.REGULAR);
   }

   public static int measure(String text14, TextDrawing.Font font8) {
      TextRenderer textRenderer2 = MinecraftClient.getInstance().textRenderer;
      TEXT_MEASURE_CACHE.invalidate(textRenderer2, BloomQuality.intValue);
      return TEXT_MEASURE_CACHE.width(
         text14,
         font8.ordinal(),
         () -> ClickGuiTextRenderer.isSupported(font8, text14) ? ClickGuiTextRenderer.width(text14, font8) : textRenderer2.getWidth(styledFont(text14, font8))
      );
   }

   public static void drawText(DrawContext context4, String text15, int i13, int i14, int i15) {
      draw(context4, text15, i13, i14, i15, TextDrawing.Font.REGULAR);
   }

   public static void draw(DrawContext context5, String text16, int i16, int i17, int i18, TextDrawing.Font font9) {
      i18 = GuiScaleScope.apply(i18);
      if (i18 >>> 24 >= 4 && !ClickGuiTextRenderer.tryDrawText(context5, text16, i16, i17, i18, font9)) {
         context5.drawText(MinecraftClient.getInstance().textRenderer, styledFont(text16, font9), i16, i17, i18, false);
      }
   }

   public static void drawCentered(DrawContext context6, String text17, int i19, int i20, int i21) {
      drawText(context6, text17, i19 - regularWidth(text17) / 2, i20, i21);
   }

   public static String truncate(String text18, int i22) {
      return truncateFont(text18, i22, TextDrawing.Font.REGULAR);
   }

   public static String truncateFont(String text19, int i23, TextDrawing.Font font10) {
      TEXT_MEASURE_CACHE.invalidate(MinecraftClient.getInstance().textRenderer, BloomQuality.intValue);
      return TEXT_MEASURE_CACHE.truncate(text19, font10.ordinal(), i23, () -> {
         if (measure(text19, font10) <= i23) {
            return text19;
         } else {
            int i24 = text19.length();

            while (i24 > 0 && measure(text19.substring(0, i24) + "…", font10) > i23) {
               i24 = text19.offsetByCodePoints(i24, -1);
            }

            return i24 == 0 ? "" : text19.substring(0, i24) + "…";
         }
      });
   }

   static {
      ClientLog.info(
         "Font",
         "Inter UI/HUD and ClickUI faces registered at native pixel sizes per role; ClickUI text is rasterized at the on-screen pixel size, other text by Minecraft"
      );
   }

   public interface Callback extends AutoCloseable {
      @Override
      void close();
   }

   public static enum Font {
      REGULAR,
      MEDIUM,
      SEMIBOLD,
      CLOCK,
      HUD,
      HUD_SF_PRO,
      CLICK_REGULAR,
      CLICK_MEDIUM,
      CLICK_SEMIBOLD,
      CLICK_BRAND,
      CLICK_TITLE,
      CLICK_MODULE,
      CLICK_BODY,
      CLICK_NAVIGATION,
      CLICK_SECTION,
      CLICK_HELP,
      CLICK_EYEBROW,
      MINECRAFT;
   }

   public static enum Role {
      BRAND(TextDrawing.Font.SEMIBOLD, 1.2F, TextDrawing.Font.CLICK_BRAND),
      TITLE(TextDrawing.Font.SEMIBOLD, 1.15F, TextDrawing.Font.CLICK_TITLE),
      MODULE(TextDrawing.Font.MEDIUM, 1.0F, TextDrawing.Font.CLICK_MODULE),
      BODY(TextDrawing.Font.REGULAR, 1.0F, TextDrawing.Font.CLICK_BODY),
      NAVIGATION(TextDrawing.Font.MEDIUM, 0.9F, TextDrawing.Font.CLICK_NAVIGATION),
      SECTION(TextDrawing.Font.MEDIUM, 0.9F, TextDrawing.Font.CLICK_SECTION),
      HELP(TextDrawing.Font.REGULAR, 0.85F, TextDrawing.Font.CLICK_HELP),
      EYEBROW(TextDrawing.Font.SEMIBOLD, 0.8F, TextDrawing.Font.CLICK_EYEBROW);

      public final TextDrawing.Font font;
      public final float floatValue;
      final TextDrawing.Font font2;

      private Role(TextDrawing.Font font11, float f, TextDrawing.Font font12) {
         this.font = font11;
         this.floatValue = f;
         this.font2 = font12;
      }

      public int lineHeight() {
         return (int)Math.ceil(9.0F * this.floatValue);
      }
   }
}
