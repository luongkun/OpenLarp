package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.texture.NativeImage.Format;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;
import org.lwjgl.CLongBuffer;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_Bitmap;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_GlyphSlot;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;

public final class ClickGuiTextRenderer {
   private static final int INT_VALUE = 65544;
   private static final int INT_VALUE2 = 512;
   private static final int INT_VALUE3 = 6;
   private static final int INT_VALUE4 = 4;
   private static long longValue;
   private static final List<ByteBuffer> BYTE_BUFFERS = new ArrayList<>();
   private static final Map<TextDrawing.Font, ClickGuiTextRenderer.Snapshot> SNAPSHOT_BY_FONT = new EnumMap<>(TextDrawing.Font.class);
   private static final Map<Long, ClickGuiTextRenderer.Snapshot2> SNAPSHOT2_BY_LONG = new HashMap<>();
   private static final Map<Long, Float> y = new HashMap<>();
   private static final Map<Long, Boolean> BOOLEAN_BY_LONG = new HashMap<>();
   private static final List<GpuTexture> GPU_TEXTURES = new ArrayList<>();
   private static final List<GpuTextureView> GPU_TEXTURE_VIEWS = new ArrayList<>();
   private static int intValue;
   private static int intValue2;
   private static int intValue3;
   private static final Map<Long, Integer> INTEGER_BY_LONG = new HashMap<>();
   private static int intValue4 = -1;
   private static boolean flag;
   private static boolean flag2;

   private ClickGuiTextRenderer() {
   }

   static boolean isSupported(TextDrawing.Font font2, String text2) {
      if (font2.name().startsWith("CLICK_") && MinecraftClient.getInstance() != null) {
         if (ensureInitialized() && !text2.isEmpty() && text2.indexOf(167) < 0) {
            ClickGuiTextRenderer.Snapshot snapshot = SNAPSHOT_BY_FONT.get(font2);
            if (snapshot == null) {
               return false;
            } else {
               int i = 0;

               while (i < text2.length()) {
                  int i2 = text2.codePointAt(i);
                  i += Character.charCount(i2);
                  if (glyphIndex(snapshot, i2) == 0) {
                     return false;
                  }
               }

               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   static int width(String text3, TextDrawing.Font font3) {
      ClickGuiTextRenderer.Snapshot snapshot2 = SNAPSHOT_BY_FONT.get(font3);
      float f = 0.0F;
      int i3 = 0;

      while (i3 < text3.length()) {
         int i4 = text3.codePointAt(i3);
         i3 += Character.charCount(i4);
         f += advance(snapshot2, i4);
      }

      return (int)Math.ceil(f);
   }

   static boolean tryDrawText(DrawContext context, String text4, int i5, int i6, int i7, TextDrawing.Font font4) {
      if (!isSupported(font4, text4)) {
         return false;
      } else {
         try {
            return drawText(context, text4, i5, i6, i7, SNAPSHOT_BY_FONT.get(font4));
         } catch (RuntimeException e) {
            fail("Exact-size ClickGUI text failed; native text until resource reload", e);
            return false;
         }
      }
   }

   private static boolean drawText(DrawContext context2, String text5, int i8, int i9, int i10, ClickGuiTextRenderer.Snapshot snapshot3) {
      if (flag2) {
         clearCache();
      }

      Matrix3x2fStack matrix3x2fStack = context2.getMatrices();
      float f2 = MinecraftClient.getInstance().getWindow().getScaleFactor();
      int i11 = matrix3x2fStack.m01() == 0.0F && matrix3x2fStack.m10() == 0.0F && matrix3x2fStack.m00() > 0.0F && Math.abs(matrix3x2fStack.m00() - matrix3x2fStack.m11()) < 1.0E-4F && !GuiWarp.isActive() ? 1 : 0;
      float f3 = i11 != 0 ? matrix3x2fStack.m00() : (float)Math.sqrt(Math.abs(matrix3x2fStack.m00() * matrix3x2fStack.m11() - matrix3x2fStack.m01() * matrix3x2fStack.m10()));
      float f4 = f3 * f2;
      int i12 = Math.max(64, i11 != 0 ? Math.round(snapshot3.size * f4 * 4.0F) * 16 : Math.round(snapshot3.size * f4) * 64);
      float f5 = i12 / 64.0F / snapshot3.size;
      HashMap<Integer, ArrayList<float[]>> map = new HashMap<>();
      if (i11 != 0) {
         float f6 = (matrix3x2fStack.m00() * (i8 + snapshot3.shiftX) + matrix3x2fStack.m20()) * f2;
         float f7 = Math.round((matrix3x2fStack.m11() * (i9 + 7 + snapshot3.shiftY) + matrix3x2fStack.m21()) * f2);
         int i13 = 0;

         while (i13 < text5.length()) {
            int i14 = text5.codePointAt(i13);
            i13 += Character.charCount(i14);
            float f8 = (float)Math.floor(f6);
            int i15 = Math.min(3, (int)((f6 - f8) * 4.0F));
            ClickGuiTextRenderer.Snapshot2 snapshot22 = renderGlyph(snapshot3, i12, i14, i15);
            if (snapshot22 == null) {
               return false;
            }

            if (!snapshot22.empty()) {
               float f9 = (f8 + snapshot22.left) / f2;
               float f10 = (f7 - snapshot22.top) / f2;
               float f11 = f9 + snapshot22.width / f2;
               float f12 = f10 + snapshot22.height / f2;
               map.computeIfAbsent(snapshot22.page, arg -> new ArrayList<>()).add(glyphQuad(snapshot22, f9, f10, f9, f12, f11, f12, f11, f10));
            }

            f6 += advance(snapshot3, i14) * f5;
         }
      } else {
         float f13 = i8 + snapshot3.shiftX;
         float f14 = i9 + 7 + snapshot3.shiftY;
         int i16 = 0;

         while (i16 < text5.length()) {
            int i17 = text5.codePointAt(i16);
            i16 += Character.charCount(i17);
            ClickGuiTextRenderer.Snapshot2 snapshot23 = renderGlyph(snapshot3, i12, i17, 0);
            if (snapshot23 == null) {
               return false;
            }

            if (!snapshot23.empty()) {
               float f17 = f13 + snapshot23.left / f5;
               float f19 = f14 - snapshot23.top / f5;
               float f21 = f17 + snapshot23.width / f5;
               float f22 = f19 + snapshot23.height / f5;
               map.computeIfAbsent(snapshot23.page, arg -> new ArrayList<>())
                  .add(
                     glyphQuad(
                        snapshot23,
                        transformX(matrix3x2fStack, f17, f19),
                        transformY(matrix3x2fStack, f17, f19),
                        transformX(matrix3x2fStack, f17, f22),
                        transformY(matrix3x2fStack, f17, f22),
                        transformX(matrix3x2fStack, f21, f22),
                        transformY(matrix3x2fStack, f21, f22),
                        transformX(matrix3x2fStack, f21, f19),
                        transformY(matrix3x2fStack, f21, f19)
                     )
                  );
            }

            f13 += advance(snapshot3, i17);
         }
      }

      GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(i11 != 0 ? FilterMode.NEAREST : FilterMode.LINEAR);

      for (Entry entry : map.entrySet()) {
         float f15 = Float.MAX_VALUE;
         float f16 = Float.MAX_VALUE;
         float f18 = -Float.MAX_VALUE;
         float f20 = -Float.MAX_VALUE;

         for (float[] fs : (Iterable<float[]>) (Iterable<?>) (List)entry.getValue()) {
            for (int i20 = 0; i20 < 4; i20++) {
               f15 = Math.min(f15, fs[i20 * 2]);
               f18 = Math.max(f18, fs[i20 * 2]);
               f16 = Math.min(f16, fs[i20 * 2 + 1]);
               f20 = Math.max(f20, fs[i20 * 2 + 1]);
            }
         }

         int i18 = (int)Math.floor(f15);
         int i19 = (int)Math.floor(f16);
         ScreenRect screenRect = new ScreenRect(i18, i19, (int)Math.ceil(f18) - i18 + 1, (int)Math.ceil(f20) - i19 + 1);
         ScreenRect screenRect2 = context2.scissorStack.peekLast();
         context2.state
            .addSimpleElement(
               new ClickGuiTextRenderer.Snapshot3(
                  TextureSetup.of(GPU_TEXTURE_VIEWS.get((Integer)entry.getKey()), gpuSampler),
                  List.copyOf((Collection<? extends float[]>)entry.getValue()),
                  i10,
                  screenRect2,
                  screenRect2 == null ? screenRect : screenRect2.intersection(screenRect)
               )
            );
      }

      return true;
   }

   private static float transformX(Matrix3x2fc matrix3x2fc, float f23, float f24) {
      return matrix3x2fc.m00() * f23 + matrix3x2fc.m10() * f24 + matrix3x2fc.m20();
   }

   private static float transformY(Matrix3x2fc matrix3x2fc2, float f25, float f26) {
      return matrix3x2fc2.m01() * f25 + matrix3x2fc2.m11() * f26 + matrix3x2fc2.m21();
   }

   private static float[] glyphQuad(
      ClickGuiTextRenderer.Snapshot2 snapshot24, float f27, float f28, float f29, float f30, float f31, float f32, float f33, float f34
   ) {
      return new float[]{
         f27, f28, f29, f30, f31, f32, f33, f34, snapshot24.u / 512.0F, snapshot24.v / 512.0F, (snapshot24.u + snapshot24.width) / 512.0F, (snapshot24.v + snapshot24.height) / 512.0F
      };
   }

   private static int glyphIndex(ClickGuiTextRenderer.Snapshot snapshot4, int i21) {
      long l = (long)snapshot4.index << 32 | i21;
      Boolean booleanValue = BOOLEAN_BY_LONG.get(l);
      if (booleanValue != null) {
         return booleanValue ? 1 : 0;
      } else {
         int i22 = FreeType.FT_Get_Char_Index(snapshot4.face, i21) != 0 ? 1 : 0;
         BOOLEAN_BY_LONG.put(l, i22 != 0);
         return i22 != 0 ? 1 : 0;
      }
   }

   private static float advance(ClickGuiTextRenderer.Snapshot snapshot5, int i23) {
      long l2 = (long)snapshot5.index << 32 | i23;
      Float floatValue = y.get(l2);
      if (floatValue != null) {
         return floatValue;
      } else {
         MemoryStack memoryStack = MemoryStack.stackPush();

         float f35;
         try {
            CLongBuffer cLongBuffer = memoryStack.mallocCLong(1);
            int i24 = FreeType.FT_Get_Char_Index(snapshot5.face, i23);
            checkError(FreeType.FT_Get_Advance(snapshot5.face, i24, 1, cLongBuffer), "advance");
            f35 = (float)cLongBuffer.get(0) * snapshot5.size / snapshot5.unitsPerEm;
         } catch (Throwable t2) {
            if (memoryStack != null) {
               try {
                  memoryStack.close();
               } catch (Throwable t) {
                  t2.addSuppressed(t);
               }
            }

            throw t2;
         }

         if (memoryStack != null) {
            memoryStack.close();
         }

         y.put(l2, f35);
         return f35;
      }
   }

   private static ClickGuiTextRenderer.Snapshot2 renderGlyph(ClickGuiTextRenderer.Snapshot snapshot6, int i25, int i26, int i27) {
      long l3 = (long)snapshot6.index << 60 | (long)(i25 & 1048575) << 32 | (long)i27 << 24 | i26;
      ClickGuiTextRenderer.Snapshot2 snapshot25 = SNAPSHOT2_BY_LONG.get(l3);
      if (snapshot25 != null) {
         return snapshot25;
      } else {
         Integer integer = INTEGER_BY_LONG.get(snapshot6.face.address());
         if (integer == null || integer != i25) {
            checkError(FreeType.FT_Set_Char_Size(snapshot6.face, 0L, i25, 72, 72), "size");
            INTEGER_BY_LONG.put(snapshot6.face.address(), i25);
         }

         MemoryStack memoryStack2 = MemoryStack.stackPush();

         Object obj;
         label96: {
            ClickGuiTextRenderer.Snapshot2 snapshot26;
            try {
               FT_Vector fT_Vector = FT_Vector.malloc(memoryStack2).x(i27 * 64 / 4).y(0L);
               FreeType.FT_Set_Transform(snapshot6.face, null, fT_Vector);
               checkError(FreeType.FT_Load_Glyph(snapshot6.face, FreeType.FT_Get_Char_Index(snapshot6.face, i26), 65544), "load");
               FT_GlyphSlot fT_GlyphSlot = snapshot6.face.glyph();
               checkError(FreeType.FT_Render_Glyph(fT_GlyphSlot, 1), "render");
               FT_Bitmap fT_Bitmap = fT_GlyphSlot.bitmap();
               int i28 = fT_Bitmap.width();
               int i29 = fT_Bitmap.rows();
               if (i28 != 0 && i29 != 0) {
                  int[] is = allocateGlyph(i28 + 2, i29 + 2);
                  if (is == null) {
                     flag2 = true;
                     obj = null;
                     break label96;
                  }

                  int i30 = fT_Bitmap.pitch();
                  ByteBuffer buffer2 = fT_Bitmap.buffer(Math.abs(i30) * i29);

                  try (NativeImage nativeImage = new NativeImage(Format.RGBA, i28 + 2, i29 + 2, true)) {
                     for (int i31 = 0; i31 < i29; i31++) {
                        for (int i32 = 0; i32 < i28; i32++) {
                           int i33 = buffer2.get(i31 * i30 + i32) & 255;
                           nativeImage.setColorArgb(i32 + 1, i31 + 1, i33 << 24 | 16777215);
                        }
                     }

                     RenderSystem.getDevice()
                        .createCommandEncoder()
                        .writeToTexture(GPU_TEXTURES.get(is[0]), nativeImage, 0, 0, is[1], is[2], nativeImage.getWidth(), nativeImage.getHeight(), 0, 0);
                  }

                  snapshot26 = new ClickGuiTextRenderer.Snapshot2(is[0], is[1] + 1, is[2] + 1, i28, i29, fT_GlyphSlot.bitmap_left(), fT_GlyphSlot.bitmap_top());
               } else {
                  snapshot26 = new ClickGuiTextRenderer.Snapshot2(0, 0, 0, 0, 0, 0, 0);
               }
            } catch (Throwable t4) {
               if (memoryStack2 != null) {
                  try {
                     memoryStack2.close();
                  } catch (Throwable t3) {
                     t4.addSuppressed(t3);
                  }
               }

               throw t4;
            }

            if (memoryStack2 != null) {
               memoryStack2.close();
            }

            SNAPSHOT2_BY_LONG.put(l3, snapshot26);
            return snapshot26;
         }

         if (memoryStack2 != null) {
            memoryStack2.close();
         }

         return (ClickGuiTextRenderer.Snapshot2)obj;
      }
   }

   private static int[] allocateGlyph(int i34, int i35) {
      if (GPU_TEXTURES.isEmpty()) {
         allocatePage();
      }

      if (intValue3 + i34 > 512) {
         intValue = intValue + intValue2;
         intValue3 = 0;
         intValue2 = 0;
      }

      if (intValue + i35 > 512) {
         if (GPU_TEXTURES.size() >= 6) {
            return null;
         }

         allocatePage();
      }

      int[] is2 = new int[]{GPU_TEXTURES.size() - 1, intValue3, intValue};
      intValue3 += i34;
      intValue2 = Math.max(intValue2, i35);
      return is2;
   }

   private static void allocatePage() {
      GpuDevice gpuDevice = RenderSystem.getDevice();
      GpuTexture gpuTexture = gpuDevice.createTexture(() -> "Larp ClickGUI text " + GPU_TEXTURES.size(), 5, TextureFormat.RGBA8, 512, 512, 1, 1);
      GPU_TEXTURES.add(gpuTexture);
      GPU_TEXTURE_VIEWS.add(gpuDevice.createTextureView(gpuTexture));
      intValue2 = 0;
      intValue = 0;
      intValue3 = 0;
      ClientLog.debug("Font", "Exact-size ClickGUI text page {} opened", GPU_TEXTURES.size());
   }

   private static void clearCache() {
      flag2 = false;
      SNAPSHOT2_BY_LONG.clear();

      for (GpuTextureView gpuTextureView : GPU_TEXTURE_VIEWS) {
         gpuTextureView.close();
      }

      for (GpuTexture gpuTexture2 : GPU_TEXTURES) {
         gpuTexture2.close();
      }

      GPU_TEXTURE_VIEWS.clear();
      GPU_TEXTURES.clear();
      intValue2 = 0;
      intValue = 0;
      intValue3 = 0;
      ClientLog.debug("Font", "Exact-size ClickGUI text pages full; glyphs will be rasterized again");
   }

   private static boolean ensureInitialized() {
      if (intValue4 != BloomQuality.intValue) {
         close();
         intValue4 = BloomQuality.intValue;
         flag = false;

         try {
            init();
         } catch (IOException | RuntimeException e2) {
            fail("Exact-size ClickGUI text unavailable; native text until resource reload", e2);
         }
      }

      return !flag && !SNAPSHOT_BY_FONT.isEmpty();
   }

   private static void init() throws IOException {
      ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
      MemoryStack memoryStack3 = MemoryStack.stackPush();

      try {
         PointerBuffer pointerBuffer = memoryStack3.mallocPointer(1);
         checkError(FreeType.FT_Init_FreeType(pointerBuffer), "init");
         longValue = pointerBuffer.get(0);
      } catch (Throwable t9) {
         if (memoryStack3 != null) {
            try {
               memoryStack3.close();
            } catch (Throwable t10) {
               t9.addSuppressed(t10);
            }
         }

         throw t9;
      }

      if (memoryStack3 != null) {
         memoryStack3.close();
      }

      HashMap map2 = new HashMap();

      for (TextDrawing.Font font5 : TextDrawing.Font.values()) {
         if (font5.name().startsWith("CLICK_")) {
            String text6 = font5.name().toLowerCase(Locale.ROOT);
            Resource resource2 = resourceManager.getResourceOrThrow(Identifier.of("larp-client", "font/" + text6 + ".json"));
            InputStreamReader inputStreamReader = new InputStreamReader(resource2.getInputStream(), StandardCharsets.UTF_8);

            JsonObject json2;
            try {
               json2 = JsonParser.parseReader(inputStreamReader).getAsJsonObject().getAsJsonArray("providers").get(0).getAsJsonObject();
            } catch (Throwable t7) {
               try {
                  inputStreamReader.close();
               } catch (Throwable t6) {
                  t7.addSuppressed(t6);
               }

               throw t7;
            }

            inputStreamReader.close();
            Identifier id = Identifier.of(json2.get("file").getAsString());
            FT_Face fT_Face = (FT_Face)map2.get(id.toString());
            if (fT_Face == null) {
               byte[] bs;
               try (InputStream inputStream = resourceManager.getResourceOrThrow(id.withPrefixedPath("font/")).getInputStream()) {
                  bs = inputStream.readAllBytes();
               }

               ByteBuffer buffer3 = MemoryUtil.memAlloc(bs.length).put(bs).flip();
               BYTE_BUFFERS.add(buffer3);
               MemoryStack memoryStack4 = MemoryStack.stackPush();

               try {
                  PointerBuffer pointerBuffer2 = memoryStack4.mallocPointer(1);
                  checkError(FreeType.FT_New_Memory_Face(longValue, buffer3, 0L, pointerBuffer2), "face " + id);
                  fT_Face = FT_Face.create(pointerBuffer2.get(0));
               } catch (Throwable t8) {
                  if (memoryStack4 != null) {
                     try {
                        memoryStack4.close();
                     } catch (Throwable t5) {
                        t8.addSuppressed(t5);
                     }
                  }

                  throw t8;
               }

               if (memoryStack4 != null) {
                  memoryStack4.close();
               }

               map2.put(id.toString(), fT_Face);
            }

            JsonArray array = json2.getAsJsonArray("shift");
            int i36 = SNAPSHOT_BY_FONT.size();
            SNAPSHOT_BY_FONT.put(
               font5,
               new ClickGuiTextRenderer.Snapshot(
                  i36,
                  fT_Face,
                  json2.get("size").getAsFloat(),
                  array == null ? 0.0F : array.get(0).getAsFloat(),
                  array == null ? 0.0F : array.get(1).getAsFloat(),
                  fT_Face.units_per_EM()
               )
            );
         }
      }

      ClientLog.info(
         "Font",
         "Exact-size ClickGUI text ready: {} faces from {} files, rasterized by FreeType at the on-screen pixel size",
         SNAPSHOT_BY_FONT.size(),
         map2.size()
      );
   }

   private static void checkError(int i37, String text7) {
      if (i37 != 0) {
         throw new IllegalStateException("FreeType " + text7 + " failed with error " + i37);
      }
   }

   private static void fail(String text8, Exception e3) {
      flag = true;
      ClientLog.error("Font", text8, e3);
      close();
   }

   public static void close() {
      for (GpuTextureView gpuTextureView2 : GPU_TEXTURE_VIEWS) {
         gpuTextureView2.close();
      }

      for (GpuTexture gpuTexture3 : GPU_TEXTURES) {
         gpuTexture3.close();
      }

      GPU_TEXTURE_VIEWS.clear();
      GPU_TEXTURES.clear();
      SNAPSHOT2_BY_LONG.clear();
      y.clear();
      BOOLEAN_BY_LONG.clear();
      INTEGER_BY_LONG.clear();
      intValue2 = 0;
      intValue = 0;
      intValue3 = 0;
      HashSet set = new HashSet();

      for (ClickGuiTextRenderer.Snapshot snapshot7 : SNAPSHOT_BY_FONT.values()) {
         if (set.add(snapshot7.face.address())) {
            FreeType.FT_Done_Face(snapshot7.face);
         }
      }

      SNAPSHOT_BY_FONT.clear();
      if (longValue != 0L) {
         FreeType.FT_Done_FreeType(longValue);
         longValue = 0L;
      }

      for (ByteBuffer buffer4 : BYTE_BUFFERS) {
         MemoryUtil.memFree(buffer4);
      }

      BYTE_BUFFERS.clear();
   }

   private record Snapshot(int index, FT_Face face, float size, float shiftX, float shiftY, int unitsPerEm) {
   }

   private record Snapshot2(int page, int u, int v, int width, int height, int left, int top) {
      boolean empty() {
         return this.width == 0 || this.height == 0;
      }
   }

   private record Snapshot3(TextureSetup textureSetup, List<float[]> quads, int color, ScreenRect scissorArea, ScreenRect bounds)
      implements SimpleGuiElementRenderState {
      @Override
      public RenderPipeline pipeline() {
         return RenderPipelines.GUI_TEXTURED;
      }

      @Override
      public void setupVertices(VertexConsumer consumer) {
         for (float[] fs2 : this.quads) {
            consumer.vertex(fs2[0], fs2[1], 0.0F).texture(fs2[8], fs2[9]).color(this.color);
            consumer.vertex(fs2[2], fs2[3], 0.0F).texture(fs2[8], fs2[11]).color(this.color);
            consumer.vertex(fs2[4], fs2[5], 0.0F).texture(fs2[10], fs2[11]).color(this.color);
            consumer.vertex(fs2[6], fs2[7], 0.0F).texture(fs2[10], fs2[9]).color(this.color);
         }
      }
   }
}
