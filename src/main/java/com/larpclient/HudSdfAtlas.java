package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

public final class HudSdfAtlas {
   public static final Identifier IDENTIFIER = id("textures/gui/hud_sdf.png");
   public static final Identifier IDENTIFIER2 = id("textures/gui/hud_sdf.json");
   public static final float FLOAT_VALUE = 0.72727275F;
   private static final int INT_VALUE = 8704;
   private static boolean flag;
   private static boolean z;
   private static boolean flag2;
   private static HudSdfAtlas.AtlasInfo atlasInfo;

   private HudSdfAtlas() {
   }

   private static Identifier id(String text2) {
      return Identifier.of("larp-client", text2);
   }

   public static void load() {
      if (flag && !z && !flag2) {
         try {
            WorldLabelLayout.precompile(HudSdfAtlas.State.RENDER_PIPELINE);
            if (MinecraftClient.getInstance().getResourceManager().getResource(IDENTIFIER).isEmpty()) {
               throw new IllegalStateException("Missing " + IDENTIFIER);
            }

            try (InputStreamReader inputStreamReader = new InputStreamReader(MinecraftClient.getInstance().getResourceManager().open(IDENTIFIER2), StandardCharsets.UTF_8)) {
               atlasInfo = HudSdfAtlas.AtlasInfo.parse(JsonParser.parseReader(inputStreamReader).getAsJsonObject());
            }

            z = true;
            TextDrawing.invalidate();
            ClientLog.info("HUD", "Distance-field HUD text and icons ready; native Inter remains the fallback");
         } catch (Exception e) {
            flag2 = true;
            atlasInfo = null;
            ClientLog.error("HUD", "Distance-field HUD text unavailable; native Inter text and icon textures until resource reload", e);
         }
      }
   }

   public static void close() {
      boolean flag3 = z;
      flag2 = false;
      z = false;
      atlasInfo = null;
      if (flag3) {
         TextDrawing.invalidate();
      }
   }

   private static HudSdfAtlas.AtlasInfo getAtlasInfo() {
      flag = true;
      return z && FontPreset.getFont() == TextDrawing.Font.MEDIUM ? atlasInfo : null;
   }

   public static float width(String text3, double d) {
      HudSdfAtlas.AtlasInfo atlasInfo2 = getAtlasInfo();
      if (atlasInfo2 == null) {
         return FontPreset.width(text3, d);
      } else {
         float f = 0.0F;
         int i = -1;
         int i2 = 0;

         while (i2 < text3.length()) {
            int i3 = text3.codePointAt(i2);
            HudSdfAtlas.Glyph glyph2 = atlasInfo2.glyph(i3);
            if (glyph2 == null) {
               if (i < 0) {
                  i = i2;
               }
            } else {
               if (i >= 0) {
                  f += fallbackWidth(text3.substring(i, i2)) * (float)(d / 11.0);
                  i = -1;
               }

               f += glyph2.advance() * (float)d;
            }

            i2 += Character.charCount(i3);
         }

         if (i >= 0) {
            f += fallbackWidth(text3.substring(i)) * (float)(d / 11.0);
         }

         return f;
      }
   }

   private static float fallbackWidth(String text4) {
      return TextDrawing.measure(text4, TextDrawing.Font.MEDIUM);
   }

   public static String ellipsize(String text5, double d2, double d3) {
      if (width(text5, d3) <= d2) {
         return text5;
      } else {
         int i4 = text5.length();

         while (i4 > 0 && width(text5.substring(0, i4) + "…", d3) > d2) {
            i4 = text5.offsetByCodePoints(i4, -1);
         }

         return i4 == 0 ? "" : text5.substring(0, i4) + "…";
      }
   }

   public static void drawText(DrawContext context, String text6, double d4, double d5, double d6, int i5) {
      i5 = GuiScaleScope.apply(i5);
      if (i5 >>> 24 >= 4 && !text6.isEmpty()) {
         HudSdfAtlas.AtlasInfo atlasInfo3 = getAtlasInfo();
         if (atlasInfo3 == null) {
            drawFallback(context, text6, d4, d5, d6, i5);
         } else {
            float[] fs = new float[text6.length() * 16];
            final int color = i5;
            int i6 = layout(atlasInfo3, text6, (float)d4, (float)d5, (float)d6, fs, (arg2, arg) -> {
               drawFallback(context, arg2, arg, d5, d6, color);
               return fallbackWidth(arg2) * (float)(d6 / 11.0);
            });
            drawGlyphs(context, fs, i6, i5);
         }
      }
   }

   public static int layout(HudSdfAtlas.AtlasInfo atlasInfo4, String text7, float f2, float f3, float f4, float[] fs2, HudSdfAtlas.Callback callback) {
      int i7 = 0;
      int i8 = -1;
      float f5 = f2;
      float f6 = f3 + f4 * 0.72727275F;
      int i9 = 0;

      while (i9 < text7.length()) {
         int i10 = text7.codePointAt(i9);
         HudSdfAtlas.Glyph glyph3 = atlasInfo4.glyph(i10);
         if (glyph3 == null) {
            if (i8 < 0) {
               i8 = i9;
            }
         } else {
            if (i8 >= 0) {
               f5 += callback.advance(text7.substring(i8, i9), f5);
               i8 = -1;
            }

            if (glyph3.visible()) {
               i7 = putQuad(
                  fs2, i7, f5 + glyph3.left() * f4, f6 - glyph3.top() * f4, f5 + glyph3.right() * f4, f6 - glyph3.bottom() * f4, glyph3
               );
            }

            f5 += glyph3.advance() * f4;
         }

         i9 += Character.charCount(i10);
      }

      if (i8 >= 0) {
         callback.advance(text7.substring(i8), f5);
      }

      return i7;
   }

   private static void drawFallback(DrawContext context2, String text8, double d7, double d8, double d9, int i11) {
      float f7 = (float)(d9 / FontPreset.lineHeight());
      context2.getMatrices().pushMatrix();
      context2.getMatrices().translate((float)d7, (float)d8).scale(f7, f7);
      TextDrawing.draw(context2, text8, 0, 0, i11, FontPreset.getFont());
      context2.getMatrices().popMatrix();
   }

   public static boolean drawIcon(DrawContext context3, String text9, double d10, double d11, double d12, int i12) {
      HudSdfAtlas.AtlasInfo atlasInfo5 = getAtlasInfo();
      HudSdfAtlas.Glyph glyph4 = atlasInfo5 == null ? null : atlasInfo5.icons().get(text9);
      if (glyph4 == null) {
         return false;
      } else {
         i12 = GuiScaleScope.apply(i12);
         if (i12 >>> 24 < 4) {
            return true;
         } else {
            float[] fs3 = new float[16];
            drawGlyphs(context3, fs3, emitGlyph(glyph4, (float)d10, (float)d11, (float)d12, fs3), i12);
            return true;
         }
      }
   }

   public static int emitGlyph(HudSdfAtlas.Glyph glyph5, float f8, float f9, float f10, float[] fs4) {
      return putQuad(fs4, 0, f8 + glyph5.left() * f10, f9 + glyph5.top() * f10, f8 + glyph5.right() * f10, f9 + glyph5.bottom() * f10, glyph5);
   }

   private static int putQuad(float[] fs5, int i13, float f11, float f12, float f13, float f14, HudSdfAtlas.Glyph glyph6) {
      int i14 = i13 * 16;
      fs5[i14] = f11;
      fs5[i14 + 1] = f12;
      fs5[i14 + 2] = glyph6.u0();
      fs5[i14 + 3] = glyph6.v0();
      fs5[i14 + 4] = f11;
      fs5[i14 + 5] = f14;
      fs5[i14 + 6] = glyph6.u0();
      fs5[i14 + 7] = glyph6.v1();
      fs5[i14 + 8] = f13;
      fs5[i14 + 9] = f14;
      fs5[i14 + 10] = glyph6.u1();
      fs5[i14 + 11] = glyph6.v1();
      fs5[i14 + 12] = f13;
      fs5[i14 + 13] = f12;
      fs5[i14 + 14] = glyph6.u1();
      fs5[i14 + 15] = glyph6.v0();
      return i13 + 1;
   }

   private static void drawGlyphs(DrawContext context4, float[] fs6, int i15, int i16) {
      if (i15 != 0) {
         AbstractTexture abstractTexture = MinecraftClient.getInstance().getTextureManager().getTexture(IDENTIFIER);
         TextureSetup textureSetup2 = TextureSetup.of(abstractTexture.getGlTextureView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
         context4.state.addSimpleElement(new HudSdfAtlas.Snapshot(context4.getMatrices(), Arrays.copyOf(fs6, i15 * 16), i16, textureSetup2, context4.scissorStack.peekLast()));
      }
   }

   public record AtlasInfo(HudSdfAtlas.Glyph[] direct, Map<Integer, HudSdfAtlas.Glyph> extended, Map<String, HudSdfAtlas.Glyph> icons) {
      public HudSdfAtlas.Glyph glyph(int i17) {
         return i17 >= 0 && i17 < this.direct.length ? this.direct[i17] : this.extended.get(i17);
      }

      public static HudSdfAtlas.AtlasInfo parse(JsonObject json2) {
         JsonObject json3 = json2.getAsJsonObject("atlas");
         float f15 = json3.get("width").getAsFloat();
         float f16 = json3.get("height").getAsFloat();
         HudSdfAtlas.Glyph[] glyphs2 = new HudSdfAtlas.Glyph[8704];
         HashMap map = new HashMap();

         for (JsonElement json4 : json2.getAsJsonArray("glyphs")) {
            HudSdfAtlas.Glyph glyph7 = glyph(json4.getAsJsonObject(), f15, f16);
            int i18 = json4.getAsJsonObject().get("unicode").getAsInt();
            if (i18 < 8704) {
               glyphs2[i18] = glyph7;
            } else {
               map.put(i18, glyph7);
            }
         }

         HashMap map2 = new HashMap();

         for (JsonElement json5 : json2.getAsJsonArray("icons")) {
            map2.put(json5.getAsJsonObject().get("name").getAsString(), glyph(json5.getAsJsonObject(), f15, f16));
         }

         return new HudSdfAtlas.AtlasInfo(glyphs2, Map.copyOf(map), Map.copyOf(map2));
      }

      private static HudSdfAtlas.Glyph glyph(JsonObject json6, float f17, float f18) {
         float f19 = json6.has("advance") ? json6.get("advance").getAsFloat() : 0.0F;
         if (!json6.has("plane")) {
            return new HudSdfAtlas.Glyph(f19, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
         } else {
            JsonArray array = json6.getAsJsonArray("plane");
            JsonArray array2 = json6.getAsJsonArray("atlas");
            float f20 = array2.get(0).getAsFloat();
            float f21 = array2.get(1).getAsFloat();
            return new HudSdfAtlas.Glyph(
               f19,
               array.get(0).getAsFloat(),
               array.get(1).getAsFloat(),
               array.get(2).getAsFloat(),
               array.get(3).getAsFloat(),
               f20 / f17,
               f21 / f18,
               (f20 + array2.get(2).getAsFloat()) / f17,
               (f21 + array2.get(3).getAsFloat()) / f18
            );
         }
      }
   }

   public interface Callback {
      float advance(String var1, float var2);
   }

   public record Glyph(float advance, float left, float top, float right, float bottom, float u0, float v0, float u1, float v1) {
      boolean visible() {
         return this.u1 > this.u0;
      }
   }

   public record Snapshot(Matrix3x2fc pose, float[] vertices, int color, TextureSetup textureSetup, ScreenRect scissorArea, ScreenRect bounds)
      implements SimpleGuiElementRenderState {
      public Snapshot(Matrix3x2fc matrix3x2fc, float[] fs7, int i19, TextureSetup textureSetup3, ScreenRect screenRect) {
         this(new Matrix3x2f(matrix3x2fc), fs7, i19, textureSetup3, screenRect, bounds(matrix3x2fc, fs7, screenRect));
      }

      @Override
      public RenderPipeline pipeline() {
         return HudSdfAtlas.State.RENDER_PIPELINE;
      }

      @Override
      public void setupVertices(VertexConsumer consumer) {
         for (int i20 = 0; i20 < this.vertices.length; i20 += 4) {
            float f22 = this.vertices[i20];
            float f23 = this.vertices[i20 + 1];
            consumer.vertex(
                  this.pose.m00() * f22 + this.pose.m10() * f23 + this.pose.m20(), this.pose.m01() * f22 + this.pose.m11() * f23 + this.pose.m21(), 0.0F
               )
               .texture(this.vertices[i20 + 2], this.vertices[i20 + 3])
               .color(this.color);
         }
      }

      static ScreenRect bounds(Matrix3x2fc matrix3x2fc2, float[] fs8, ScreenRect screenRect2) {
         float f24 = Float.MAX_VALUE;
         float f25 = Float.MAX_VALUE;
         float f26 = -Float.MAX_VALUE;
         float f27 = -Float.MAX_VALUE;

         for (int i21 = 0; i21 < fs8.length; i21 += 4) {
            f24 = Math.min(f24, fs8[i21]);
            f26 = Math.max(f26, fs8[i21]);
            f25 = Math.min(f25, fs8[i21 + 1]);
            f27 = Math.max(f27, fs8[i21 + 1]);
         }

         int i23 = (int)Math.floor(f24);
         int i22 = (int)Math.floor(f25);
         ScreenRect screenRect3 = new ScreenRect(i23, i22, (int)Math.ceil(f26) - i23, (int)Math.ceil(f27) - i22).transformEachVertex(matrix3x2fc2);
         return screenRect2 == null ? screenRect3 : screenRect2.intersection(screenRect3);
      }
   }

   private static final class State {
      static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
         .withLocation(HudSdfAtlas.id("gui_sdf"))
         .withFragmentShader(HudSdfAtlas.id("gui/sdf"))
         .build();
   }
}
