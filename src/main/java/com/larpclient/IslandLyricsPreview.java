package com.larpclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class IslandLyricsPreview {
   public static final int INT_VALUE = 300;
   public static final int INT_VALUE2 = 20;
   static final int INT_VALUE3 = 44;
   static final int INT_VALUE4 = 10;
   static final int INT_VALUE5 = 13;
   static final long LONG_VALUE = 380000000L;
   static final long LONG_VALUE2 = 520000000L;
   static final double DOUBLE_VALUE = 1.6;
   private static final int INT_VALUE6 = -1250068;
   private static final int INT_VALUE7 = -4671294;
   private static final int INT_VALUE8 = 805306368;
   private static final Identifier z = Identifier.of("larp-client", "textures/gui/logo.png");
   private static final IslandLyricsPreview.Snapshot SNAPSHOT = new IslandLyricsPreview.Snapshot(
      IslandLyricsPreview.Phase.LYRIC, "Island Lyrics preview line", "sample", true, 0.0
   );
   private final IslandLyricsPreview.State state = new IslandLyricsPreview.State(44.0F, 170.0F, 19.0F);
   private final IslandLyricsPreview.State state2 = new IslandLyricsPreview.State(14.0F, 170.0F, 19.0F);
   private final IslandLyricsPreview.State state3 = new IslandLyricsPreview.State(0.0F, 90.0F, 18.0F);
   private final IslandLyricsPreview.State state4 = new IslandLyricsPreview.State(0.0F, 120.0F, 20.0F);
   private IslandLyricsPreview.Snapshot snapshot = IslandLyricsPreview.Snapshot.IDLE;
   private IslandLyricsPreview.Snapshot snapshot2 = IslandLyricsPreview.Snapshot.IDLE;
   private long longValue;
   private long longValue2;
   private double doubleValue;

   static IslandLyricsPreview.Snapshot currentLine(LyricsController.Snapshot snapshot3, long l2) {
      MediaSessionMetadata mediaSessionMetadata = snapshot3 == null ? null : snapshot3.playback();
      if (mediaSessionMetadata != null && l2 - mediaSessionMetadata.observedAt() <= 4000000000L) {
         String text2 = mediaSessionMetadata.key();
         TimedLyricsParser timedLyricsParser = snapshot3.lyrics() == null ? null : snapshot3.lyrics().timed();
         double d = mediaSessionMetadata.positionAt(l2);
         if (timedLyricsParser != null && mediaSessionMetadata.playing()) {
            int i2 = timedLyricsParser.lineAt(d);
            String text3 = timedLyricsParser.textAt(i2, d);
            if (!text3.isBlank()) {
               double d2 = timedLyricsParser.getSecondsTexts().get(i2).seconds();
               double d3 = i2 + 1 < timedLyricsParser.getSecondsTexts().size() ? timedLyricsParser.getSecondsTexts().get(i2 + 1).seconds() : mediaSessionMetadata.duration();
               double d4 = Math.clamp((d - d2) / Math.clamp(d3 - d2, 0.2, 18.0), 0.0, 1.0);
               return new IslandLyricsPreview.Snapshot(IslandLyricsPreview.Phase.LYRIC, text3, "l" + text2 + "\u001f" + i2, true, d4);
            }
         }

         String text4 = mediaSessionMetadata.artist().isBlank() ? mediaSessionMetadata.title() : mediaSessionMetadata.title() + "  ·  " + mediaSessionMetadata.artist();
         return new IslandLyricsPreview.Snapshot(IslandLyricsPreview.Phase.SONG, text4, "s" + text2, mediaSessionMetadata.playing(), 0.0);
      } else {
         return IslandLyricsPreview.Snapshot.IDLE;
      }
   }

   public boolean hasContent(LyricsController.Snapshot snapshot4, long l3) {
      return currentLine(snapshot4, l3).kind != IslandLyricsPreview.Phase.IDLE || this.state4.floatValue >= 0.02F;
   }

   public void reset() {
      this.snapshot = this.snapshot2 = IslandLyricsPreview.Snapshot.IDLE;
      this.state.reset(44.0F);
      this.state2.reset(14.0F);
      this.state3.reset(0.0F);
      this.state4.reset(0.0F);
      this.longValue = this.longValue2 = 0L;
      this.doubleValue = 0.0;
   }

   public void render(DrawContext context, int i3, int i4, int i5, LyricsController.Snapshot snapshot5, long l4) {
      float f = this.longValue2 == 0L ? 0.0F : Math.min(0.05F, (float)(l4 - this.longValue2) / 1.0E9F);
      this.longValue2 = l4;
      IslandLyricsPreview.Snapshot snapshot6 = currentLine(snapshot5, l4);
      if (!snapshot6.key.equals(this.snapshot.key)) {
         this.snapshot2 = this.snapshot;
         this.snapshot = snapshot6;
         this.longValue = l4;
         if (snapshot6.kind == IslandLyricsPreview.Phase.LYRIC) {
            this.state3.reset(0.0F);
         }
      } else {
         this.snapshot = snapshot6;
      }

      if (this.snapshot.playing) {
         this.doubleValue = (this.doubleValue + f * 1.6 * Math.PI * 2.0) % (Math.PI * 2);
      }

      float f2 = this.snapshot.kind == IslandLyricsPreview.Phase.IDLE ? 44.0F : lineWidth(this.snapshot, i5);
      float f3 = this.state4.animate(this.snapshot.kind == IslandLyricsPreview.Phase.IDLE ? 0.0F : 1.0F, f);
      float f4 = this.state.animate(f2, f);
      float f5 = this.state2.animate(this.snapshot.kind == IslandLyricsPreview.Phase.IDLE ? 14.0F : 20.0F, f);
      if (!(f3 < 0.02F)) {
         float f6 = easeOut(Math.clamp((float)(l4 - this.longValue) / 3.8E8F, 0.0F, 1.0F));
         float f7 = 0.0F;
         if (this.snapshot.kind == IslandLyricsPreview.Phase.LYRIC) {
            float f8 = HudSdfAtlas.width(this.snapshot.text, 10.0) - (Math.round(f4) - 50);
            f7 = this.state3.animate(f8 <= 0.0F ? 0.0F : (float)Math.clamp(this.snapshot.progress * (f8 + 30.0F) - 15.0, 0.0, (double)f8), f);
         }

         float f9 = Math.clamp((float)(l4 - this.longValue) / 5.2E8F, 0.0F, 1.0F);
         this.drawIsland(context, i3, i4, i5, Math.max(12, Math.round(f4)), Math.max(8, Math.round(f5)), f3, f6, f9, f7, l4);
      }
   }

   public void renderIdle(DrawContext context2, int i6, int i7, int i8, long l5) {
      IslandLyricsPreview.Snapshot snapshot7 = this.snapshot;
      this.snapshot = SNAPSHOT;

      try {
         this.drawIsland(context2, i6, i7, i8, Math.round(lineWidth(SNAPSHOT, i8)), 20, 1.0F, 1.0F, 1.0F, 0.0F, l5);
      } finally {
         this.snapshot = snapshot7;
      }
   }

   private static float lineWidth(IslandLyricsPreview.Snapshot snapshot8, int i9) {
      return Math.clamp(HudSdfAtlas.width(snapshot8.text, 10.0) + 62.0F, 110.0F, (float)Math.max(110, i9));
   }

   private void drawIsland(DrawContext context3, int i10, int i11, int i12, int i13, int i14, float f10, float f11, float f12, float f13, long l6) {
      int i15 = i10 + (i12 - i13) / 2;
      int i16 = i11 + (20 - i14) / 2;
      int i17 = i14 / 2;

      try (GuiScaleScope guiScaleScope = GuiScaleScope.push(Math.clamp(f10, 0.0F, 1.0F))) {
         RoundedShapePipeline.drawRounded(context3, i15, i16, i13, i14, i17, 3.0F, 805306368, 805306368);
         RoundedShapePipeline.fillRounded(context3, i15, i16, i13, i14, i17, MenuLogoLayout.panelColor());
         context3.enableScissor(i15 + 2, i16, i15 + i13 - 2, i16 + i14);

         try {
            if (f11 < 1.0F && this.snapshot2.kind != IslandLyricsPreview.Phase.IDLE) {
               try (GuiScaleScope guiScaleScope2 = GuiScaleScope.push((1.0F - f11) * 0.5)) {
                  int i18 = Math.round(f11 * 3.0F);
                  this.drawContent(context3, this.snapshot2, i15 - i18, i16, i13, i14, l6, 0.0F, 1.0F);
                  this.drawContent(context3, this.snapshot2, i15 + i18, i16, i13, i14, l6, 0.0F, 1.0F);
               }
            }

            try (GuiScaleScope guiScaleScope3 = GuiScaleScope.push(f11)) {
               if (this.snapshot.kind == IslandLyricsPreview.Phase.IDLE) {
                  double d5 = 0.5 + 0.5 * Math.sin(l6 / 9.0E8);
                  drawLogo(context3, i15 + i13 / 2.0F, i16 + i14 / 2.0F, 2.2F, ColorMath.fade(GuiTheme.intValue, 0.55 + 0.35 * d5));
               } else {
                  this.drawContent(context3, this.snapshot, i15, i16, i13, i14, l6, f13, f12);
               }
            }
         } finally {
            context3.disableScissor();
         }
      }
   }

   private void drawContent(DrawContext context4, IslandLyricsPreview.Snapshot snapshot9, int i19, int i20, int i21, int i22, long l7, float f14, float f15) {
      float f16 = i20 + i22 / 2.0F;
      this.drawAlbumArt(context4, i19 + 12, f16);
      drawProgressBar(context4, i19 + i21 - 22, f16, snapshot9.playing, l7);
      int i23 = i19 + 23;
      int i24 = i21 - 50;
      double d6 = i20 + (i22 - 10) / 2.0;
      if (snapshot9.kind == IslandLyricsPreview.Phase.LYRIC) {
         context4.enableScissor(i23 - 1, i20, i23 + i24 + 1, i20 + i22);

         try {
            if (f15 < 1.0F) {
               drawLyricLine(context4, snapshot9.text, i23 - f14, d6, f15);
            } else {
               HudWidgets.drawTextSized(context4, snapshot9.text, i23 - f14, d6, 10.0, -1250068);
            }
         } finally {
            context4.disableScissor();
         }
      } else {
         HudWidgets.drawTextSized(context4, HudSdfAtlas.ellipsize(snapshot9.text, i24, 10.0), i23, d6, 10.0, -4671294);
      }
   }

   private static void drawLyricLine(DrawContext context5, String text5, double d7, double d8, float f17) {
      float f18 = Math.max(1.0F, HudSdfAtlas.width(text5, 10.0));
      float f19 = 0.0F;
      int i25 = 0;

      while (i25 < text5.length()) {
         int i26 = text5.codePointAt(i25);
         String text6 = new String(Character.toChars(i26));
         float f20 = HudSdfAtlas.width(text6, 10.0);
         float f21 = Math.clamp((f17 - (f19 + f20 / 2.0F) / f18 * 0.5F) / 0.5F, 0.0F, 1.0F);
         if (f21 > 0.0F && !Character.isWhitespace(i26)) {
            try (GuiScaleScope guiScaleScope4 = GuiScaleScope.push(f21)) {
               HudWidgets.drawTextSized(context5, text6, d7 + f19, d8 + 4.0F * (1.0F - easeOut(f21)), 10.0, -1250068);
            }
         }

         f19 += f20;
         i25 += Character.charCount(i26);
      }
   }

   private void drawAlbumArt(DrawContext context6, float f22, float f23) {
      context6.getMatrices().pushMatrix();

      try {
         context6.getMatrices().translate(f22, f23).rotate((float)this.doubleValue);
         if (!HudSdfAtlas.drawIcon(context6, "logo", -6.5, -6.5, 13.0, -1)) {
            GuiTextureDrawing.drawTexture(context6, z, -6, -6, 13, 13, 64, 64);
         }
      } finally {
         context6.getMatrices().popMatrix();
      }
   }

   private static void drawProgressBar(DrawContext context7, int i27, float f24, boolean flag, long l8) {
      double d9 = l8 / 1.0E9;

      for (int i28 = 0; i28 < 4; i28++) {
         float f25 = flag ? (float)(3.0 + 5.0 * Math.abs(Math.sin(d9 * (2.6 + i28 * 1.1) + i28 * 1.7))) : 2.5F;
         context7.getMatrices().pushMatrix();

         try {
            context7.getMatrices().translate(i27 + i28 * 3.5F, f24 - f25 / 2.0F);
            RoundedShapePipeline.fillRounded(context7, 0.0F, 0.0F, 2.0F, Math.max(2, Math.round(f25)), 1.0F, ColorMath.fade(GuiTheme.intValue, 0.95));
         } finally {
            context7.getMatrices().popMatrix();
         }
      }
   }

   private static void drawLogo(DrawContext context8, float f26, float f27, float f28, int i29) {
      context8.getMatrices().pushMatrix();

      try {
         context8.getMatrices().translate(f26, f27).scale(f28 / 8.0F, f28 / 8.0F);
         RoundedShapePipeline.fillRounded(context8, -8.0F, -8.0F, 16.0F, 16.0F, 8.0F, i29);
      } finally {
         context8.getMatrices().popMatrix();
      }
   }

   static float easeOut(float f29) {
      float f30 = 1.0F - f29;
      return 1.0F - f30 * f30 * f30;
   }

   static enum Phase {
      IDLE,
      SONG,
      LYRIC;
   }

   record Snapshot(IslandLyricsPreview.Phase kind, String text, String key, boolean playing, double progress) {
      static final IslandLyricsPreview.Snapshot IDLE = new IslandLyricsPreview.Snapshot(IslandLyricsPreview.Phase.IDLE, "", "i", false, 0.0);
   }

   static final class State {
      float floatValue;
      float floatValue2;
      final float floatValue3;
      final float floatValue4;

      State(float f31, float f32, float f33) {
         this.floatValue = f31;
         this.floatValue3 = f32;
         this.floatValue4 = f33;
      }

      float animate(float f34, float f35) {
         int i30 = Math.max(1, (int)Math.ceil(f35 / 0.008F));
         float f36 = f35 / i30;

         for (int i31 = 0; i31 < i30; i31++) {
            float f37 = this.floatValue3 * (f34 - this.floatValue) - this.floatValue4 * this.floatValue2;
            this.floatValue2 += f37 * f36;
            this.floatValue = this.floatValue + this.floatValue2 * f36;
         }

         return this.floatValue;
      }

      void reset(float f38) {
         this.floatValue = f38;
         this.floatValue2 = 0.0F;
      }
   }
}
