package com.larpclient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.util.Identifier;

public final class ColoredGeometryPipeline {
   private static final VertexFormat VERTEX_FORMAT = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("UV0", VertexFormatElement.UV0)
      .add("Color", VertexFormatElement.COLOR)
      .add("UV1", VertexFormatElement.UV1)
      .add("UV2", VertexFormatElement.UV2)
      .build();
   private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
      .withLocation(Identifier.of("larp-client", "gui_exit_snapshot"))
      .withVertexShader(Identifier.of("larp-client", "gui/snapshot"))
      .withFragmentShader(Identifier.of("larp-client", "gui/snapshot"))
      .withSampler("Sampler0")
      .withVertexFormat(VERTEX_FORMAT, DrawMode.QUADS)
      .build();
   static final double DOUBLE_VALUE = 2.0;
   static final double DOUBLE_VALUE2 = 1.6;
   private static SimpleFramebuffer simpleFramebuffer;
   private static boolean flag;
   private static int intValue = -1;
   private final String text;
   private final long longValue;
   private final double doubleValue;
   private final List<ColoredGeometryPipeline.Window> windows;
   private final List<ColoredGeometryPipeline.BreakStyle> breakStyles = new ArrayList<>();
   private boolean flag2;

   private ColoredGeometryPipeline(String text2, List<ColoredGeometryPipeline.Window> list, int i) {
      this.text = text2;
      this.windows = List.copyOf(list);
      this.longValue = System.nanoTime();
      this.doubleValue = i * (text2.equals("CRT") ? 1.6 : 2.0) * 1000000.0;
      Random random = new Random(this.longValue);

      for (int i2 = 0; i2 < list.size(); i2++) {
         this.initPieces(i2, list.get(i2), random);
      }
   }

   static ColoredGeometryPipeline create(String text3, List<ColoredGeometryPipeline.Window> list2, int i3) {
      if (!list2.isEmpty() && captureScreen()) {
         ClientLog.info("GUI", "{} close effect over {} window(s), {} ms", text3, list2.size(), Math.round(i3 * (text3.equals("CRT") ? 1.6 : 2.0)));
         return new ColoredGeometryPipeline(text3, list2, i3);
      } else {
         return null;
      }
   }

   private static boolean captureScreen() {
      if (intValue != BloomQuality.intValue) {
         releaseFramebuffer();
         intValue = BloomQuality.intValue;
         flag = false;
      }

      if (flag) {
         return false;
      } else {
         try {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (simpleFramebuffer == null || simpleFramebuffer.textureWidth != framebuffer.textureWidth || simpleFramebuffer.textureHeight != framebuffer.textureHeight) {
               releaseFramebuffer();
               WorldLabelLayout.precompile(RENDER_PIPELINE);
               simpleFramebuffer = new SimpleFramebuffer("Larp ClickGUI exit", framebuffer.textureWidth, framebuffer.textureHeight, false);
            }

            BloomQuality.blitFramebuffer(simpleFramebuffer);
            return true;
         } catch (RuntimeException e) {
            flag = true;
            releaseFramebuffer();
            ClientLog.error("GUI", "Close effect unavailable; ClickGUI plays its reverse motion until resource reload", e);
            return false;
         }
      }
   }

   double progress() {
      return Math.clamp((System.nanoTime() - this.longValue) / this.doubleValue, 0.0, 1.0);
   }

   boolean isFinished() {
      return this.progress() >= 1.0;
   }

   public static void releaseFramebuffer() {
      if (simpleFramebuffer != null) {
         simpleFramebuffer.delete();
         simpleFramebuffer = null;
      }
   }

   void render(DrawContext context) {
      if (simpleFramebuffer != null) {
         double d = this.progress();
         net.minecraft.client.util.Window window2 = MinecraftClient.getInstance().getWindow();
         float f = window2.getScaleFactor();
         float f2 = simpleFramebuffer.textureWidth;
         float f3 = simpleFramebuffer.textureHeight;
         TextureSetup textureSetup2 = TextureSetup.of(simpleFramebuffer.getColorAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
         ArrayList list3 = new ArrayList();
         float f4 = Float.MAX_VALUE;
         float f5 = Float.MAX_VALUE;
         float f6 = -Float.MAX_VALUE;
         float f7 = -Float.MAX_VALUE;

         for (ColoredGeometryPipeline.BreakStyle breakStyle : this.breakStyles) {
            float[] fs = breakStyle.atAsFloatArray(this, d);
            if (fs != null) {
               ColoredGeometryPipeline.Window window3 = this.windows.get(breakStyle.window);
               float f8 = window3.x + window3.width / 2.0F;
               float f9 = window3.y + window3.height / 2.0F;
               ColoredGeometryPipeline.Snapshot snapshot2 = new ColoredGeometryPipeline.Snapshot(new float[16], fs[8], window3);

               for (int i4 = 0; i4 < 4; i4++) {
                  snapshot2.data[i4 * 4] = fs[i4 * 2];
                  snapshot2.data[i4 * 4 + 1] = fs[i4 * 2 + 1];
                  snapshot2.data[i4 * 4 + 2] = breakStyle.xs[i4] - f8;
                  snapshot2.data[i4 * 4 + 3] = breakStyle.ys[i4] - f9;
                  f4 = Math.min(f4, fs[i4 * 2]);
                  f5 = Math.min(f5, fs[i4 * 2 + 1]);
                  f6 = Math.max(f6, fs[i4 * 2]);
                  f7 = Math.max(f7, fs[i4 * 2 + 1]);
               }

               list3.add(snapshot2);
            }
         }

         if (!this.flag2) {
            this.flag2 = true;
            ClientLog.debug(
               "GUI",
               "{} close effect drawing {} of {} pieces at {}",
               this.text,
               list3.size(),
               this.breakStyles.size(),
               String.format(Locale.ROOT, "%.2f", d)
            );
         }

         if (!list3.isEmpty()) {
            int i5 = (int)Math.floor(f4);
            int i6 = (int)Math.floor(f5);
            ScreenRect screenRect = new ScreenRect(i5, i6, (int)Math.ceil(f6) - i5 + 1, (int)Math.ceil(f7) - i6 + 1);
            context.state.addSimpleElement(new ColoredGeometryPipeline.Snapshot2(textureSetup2, List.copyOf(list3), f, f2, f3, screenRect));
         }

         if (this.text.equals("CRT")) {
            this.renderCrt(context, d);
         }
      }
   }

   private void renderCrt(DrawContext context2, double d2) {
      double d3 = Math.min(1.0, d2 / 0.55);
      double d4 = 0.9 * d3 * (1.0 - remap(0.85, 1.0, d2));
      if (!(d4 < 0.01)) {
         for (ColoredGeometryPipeline.Window window4 : this.windows) {
            float[] fs2 = crtScale(d2);
            float f10 = window4.x + window4.width / 2.0F;
            float f11 = window4.y + window4.height / 2.0F;
            float f12 = window4.width * fs2[0];
            float f13 = Math.max(1.0F, window4.height * fs2[1]);
            RoundedShapePipeline.fillRounded(
               context2,
               f10 - f12 / 2.0F,
               f11 - f13 / 2.0F,
               f12,
               f13,
               Math.min(window4.radius, Math.min(f12, f13) / 2.0F),
               ColorMath.withAlpha(-1, d4)
            );
         }
      }
   }

   private static float[] crtScale(double d5) {
      double d6 = Math.min(1.0, d5 / 0.55);
      float f14 = (float)(1.0 - AnimatedValue.Easing.CUBIC_IN.apply(d6) * 0.99);
      float f15 = d5 < 0.55 ? 1.0F : (float)Math.max(0.003, 1.0 - AnimatedValue.Easing.CUBIC_IN.apply((d5 - 0.55) / 0.45));
      return new float[]{f15, f14};
   }

   private static double remap(double d7, double d8, double d9) {
      double d10 = Math.clamp((d9 - d7) / (d8 - d7), 0.0, 1.0);
      return d10 * d10 * (3.0 - 2.0 * d10);
   }

   private void initPieces(int i7, ColoredGeometryPipeline.Window window5, Random random2) {
      String text4 = this.text;
      switch (text4) {
         case "Shatter":
            this.initShatter(i7, window5, random2);
            break;
         case "Slice":
            byte b = 7;

            for (int i12 = 0; i12 < b; i12++) {
               float f22 = window5.y + window5.height * i12 / b;
               float f23 = window5.y + window5.height * (i12 + 1) / b;
               this.breakStyles
                  .add(
                     new ColoredGeometryPipeline.BreakStyle(
                        i7,
                        new float[]{window5.x, window5.x, window5.x + window5.width, window5.x + window5.width},
                        new float[]{f22, f23, f23, f22},
                        i12 % 2 == 0 ? -1.0F : 1.0F,
                        i12 - (b - 1) / 2.0F,
                        0.0F,
                        0.06F * i12,
                        random2.nextFloat()
                     )
                  );
            }
            break;
         case "Crumble":
         case "Implode":
            float f16 = Math.max(18.0F, Math.min(window5.width, window5.height) / (this.text.equals("Crumble") ? 9 : 6));
            int i8 = Math.max(2, Math.round(window5.width / f16));
            int i9 = Math.max(2, Math.round(window5.height / f16));

            for (int i10 = 0; i10 < i9; i10++) {
               for (int i11 = 0; i11 < i8; i11++) {
                  float f17 = window5.x + window5.width * i11 / i8;
                  float f18 = window5.x + window5.width * (i11 + 1) / i8;
                  float f19 = window5.y + window5.height * i10 / i9;
                  float f20 = window5.y + window5.height * (i10 + 1) / i9;
                  float f21 = this.text.equals("Crumble") ? 0.42F * (1.0F - (i10 + 0.5F) / i9) + 0.12F * random2.nextFloat() : 0.22F * random2.nextFloat();
                  this.breakStyles
                     .add(
                        new ColoredGeometryPipeline.BreakStyle(
                           i7,
                           new float[]{f17, f17, f18, f18},
                           new float[]{f19, f20, f20, f19},
                           random2.nextFloat() - 0.5F,
                           random2.nextFloat() - 0.5F,
                           random2.nextFloat() * 2.0F - 1.0F,
                           f21,
                           random2.nextFloat()
                        )
                     );
               }
            }
            break;
         default:
            this.breakStyles
               .add(
                  new ColoredGeometryPipeline.BreakStyle(
                     i7,
                     new float[]{window5.x, window5.x, window5.x + window5.width, window5.x + window5.width},
                     new float[]{window5.y, window5.y + window5.height, window5.y + window5.height, window5.y},
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F,
                     0.0F
                  )
               );
      }
   }

   private void initShatter(int i13, ColoredGeometryPipeline.Window window6, Random random3) {
      int i14 = Math.clamp((long)Math.round(5.0F * window6.width / Math.max(1.0F, window6.height)), 3, 9);
      byte b2 = 5;
      float[][] fs3 = new float[b2 + 1][i14 + 1];
      float[][] fs4 = new float[b2 + 1][i14 + 1];
      float f24 = window6.width / i14;
      float f25 = window6.height / b2;

      for (int i15 = 0; i15 <= b2; i15++) {
         for (int i16 = 0; i16 <= i14; i16++) {
            int i17 = i15 > 0 && i15 < b2 && i16 > 0 && i16 < i14 ? 1 : 0;
            fs3[i15][i16] = window6.x + i16 * f24 + (i17 != 0 ? (random3.nextFloat() - 0.5F) * 0.64F * f24 : 0.0F);
            fs4[i15][i16] = window6.y + i15 * f25 + (i17 != 0 ? (random3.nextFloat() - 0.5F) * 0.64F * f25 : 0.0F);
         }
      }

      float f31 = window6.x + window6.width * (0.4F + 0.2F * random3.nextFloat());
      float f32 = window6.y + window6.height * (0.4F + 0.2F * random3.nextFloat());
      float f33 = (float)Math.hypot(window6.width, window6.height) / 2.0F;

      for (int i18 = 0; i18 < b2; i18++) {
         for (int i19 = 0; i19 < i14; i19++) {
            float[][] fs5 = new float[][]{
               {fs3[i18][i19], fs4[i18][i19]},
               {fs3[i18 + 1][i19], fs4[i18 + 1][i19]},
               {fs3[i18 + 1][i19 + 1], fs4[i18 + 1][i19 + 1]},
               {fs3[i18][i19 + 1], fs4[i18][i19 + 1]}
            };
            int[][] is = random3.nextBoolean() ? new int[][]{{0, 1, 2}, {0, 2, 3}} : new int[][]{{0, 1, 3}, {1, 2, 3}};

            for (int[] is2 : is) {
               float[] fs6 = new float[]{fs5[is2[0]][0], fs5[is2[1]][0], fs5[is2[2]][0], fs5[is2[2]][0]};
               float[] fs7 = new float[]{fs5[is2[0]][1], fs5[is2[1]][1], fs5[is2[2]][1], fs5[is2[2]][1]};
               float f26 = (fs6[0] + fs6[1] + fs6[2]) / 3.0F;
               float f27 = (fs7[0] + fs7[1] + fs7[2]) / 3.0F;
               float f28 = f26 - f31;
               float f29 = f27 - f32;
               float f30 = (float)Math.hypot(f28, f29);
               if (f30 < 0.001F) {
                  f28 = random3.nextFloat() - 0.5F;
                  f29 = -0.5F;
                  f30 = (float)Math.hypot(f28, f29);
               }

               this.breakStyles
                  .add(
                     new ColoredGeometryPipeline.BreakStyle(
                        i13,
                        fs6,
                        fs7,
                        f28 / f30,
                        f29 / f30,
                        random3.nextFloat() * 2.0F - 1.0F,
                        0.18F * Math.min(1.0F, f30 / f33),
                        random3.nextFloat()
                     )
                  );
            }
         }
      }
   }

   private record BreakStyle(int window, float[] xs, float[] ys, float dirX, float dirY, float spin, float delay, float speed) {
      float[] atAsFloatArray(ColoredGeometryPipeline coloredGeometryPipeline, double d11) {
         double d12 = Math.clamp((d11 - this.delay) / Math.max(0.001, (double)(1.0F - this.delay)), 0.0, 1.0);
         ColoredGeometryPipeline.Window window7 = coloredGeometryPipeline.windows.get(this.window);
         float f34 = 0.0F;
         float f35 = 0.0F;
         int i20 = this.xs[2] == this.xs[3] && this.ys[2] == this.ys[3] ? 3 : 4;

         for (int i21 = 0; i21 < i20; i21++) {
            f34 += this.xs[i21] / i20;
            f35 += this.ys[i21] / i20;
         }

         float f46 = 0.0F;
         float f36 = 0.0F;
         float f37 = 0.0F;
         float f38 = 1.0F;
         double d13 = 1.0;
         float f39 = Math.max(window7.width, window7.height);
         String text5 = coloredGeometryPipeline.text;
         switch (text5) {
            case "Shatter":
               float f48 = (float)(AnimatedValue.Easing.CUBIC_OUT.apply(d12) * (0.35 + 0.45 * this.speed) * f39 * 0.9);
               f46 = this.dirX * f48;
               f36 = this.dirY * f48 + (float)(d12 * d12 * window7.height * 0.9);
               f37 = (float)(this.spin * 2.4 * d12);
               f38 = (float)(1.0 - 0.25 * d12);
               d13 = 1.0 - ColoredGeometryPipeline.remap(0.55, 1.0, d12);
               break;
            case "Crumble":
               double d15 = d12 * d12;
               f46 = (float)(this.dirX * 1.2 * (this.xs[3] - this.xs[0]) * d12);
               f36 = (float)(d15 * (window7.height * 0.9 + 60.0));
               f37 = (float)(this.spin * 1.4 * d12);
               d13 = 1.0 - ColoredGeometryPipeline.remap(0.6, 1.0, d12);
               break;
            case "Slice":
               f46 = (float)(this.dirX * AnimatedValue.Easing.CUBIC_IN.apply(d12) * window7.width * 0.75);
               f36 = (float)(this.dirY * 4.0F * d12);
               d13 = 1.0 - ColoredGeometryPipeline.remap(0.35, 1.0, d12);
               break;
            case "Implode":
               double d14 = AnimatedValue.Easing.CUBIC_IN.apply(d12);
               float f49 = window7.x + window7.width / 2.0F;
               float f51 = window7.y + window7.height / 2.0F;
               double d16 = d14 * 1.6;
               float f42 = (float)((f34 - f49) * (1.0 - d14));
               float f43 = (float)((f35 - f51) * (1.0 - d14));
               float f44 = (float)(f42 * Math.cos(d16) - f43 * Math.sin(d16));
               float f45 = (float)(f42 * Math.sin(d16) + f43 * Math.cos(d16));
               f46 = f49 + f44 - f34;
               f36 = f51 + f45 - f35;
               f37 = (float)(d16 + this.spin * 0.6 * d14);
               f38 = (float)(1.0 - d14);
               d13 = 1.0 - ColoredGeometryPipeline.remap(0.5, 1.0, d12);
               break;
            default:
               float[] fs8 = ColoredGeometryPipeline.crtScale(d11);
               float f40 = window7.x + window7.width / 2.0F;
               float f41 = window7.y + window7.height / 2.0F;
               float[] fs9 = new float[9];

               for (int i22 = 0; i22 < 4; i22++) {
                  fs9[i22 * 2] = f40 + (this.xs[i22] - f40) * fs8[0];
                  fs9[i22 * 2 + 1] = f41 + (this.ys[i22] - f41) * fs8[1];
               }

               fs9[8] = (float)(1.0 - ColoredGeometryPipeline.remap(0.85, 1.0, d11));
               return fs9[8] <= 0.002F ? null : fs9;
         }

         if (!(d13 <= 0.002) && !(f38 <= 0.002F)) {
            float cos = (float)Math.cos(f37);
            float f47 = (float)Math.sin(f37);
            float[] fs10 = new float[9];

            for (int i23 = 0; i23 < 4; i23++) {
               float f50 = (this.xs[i23] - f34) * f38;
               float f52 = (this.ys[i23] - f35) * f38;
               fs10[i23 * 2] = f34 + f46 + f50 * cos - f52 * f47;
               fs10[i23 * 2 + 1] = f35 + f36 + f50 * f47 + f52 * cos;
            }

            fs10[8] = (float)d13;
            return fs10;
         } else {
            return null;
         }
      }
   }

   private record Snapshot(float[] data, float alpha, ColoredGeometryPipeline.Window window) {
   }

   private record Snapshot2(
      TextureSetup textureSetup, List<ColoredGeometryPipeline.Snapshot> quads, float guiScale, float textureWidth, float textureHeight, ScreenRect bounds
   ) implements SimpleGuiElementRenderState {
      @Override
      public RenderPipeline pipeline() {
         return ColoredGeometryPipeline.RENDER_PIPELINE;
      }

      @Override
      public ScreenRect scissorArea() {
         return null;
      }

      @Override
      public void setupVertices(VertexConsumer consumer) {
         for (ColoredGeometryPipeline.Snapshot snapshot3 : this.quads) {
            ColoredGeometryPipeline.Window window8 = snapshot3.window;
            float f53 = window8.x() + window8.width() / 2.0F;
            float f54 = window8.y() + window8.height() / 2.0F;
            int i24 = Math.clamp((long)Math.round(snapshot3.alpha * 255.0F), 0, 255) << 24 | 16777215;

            for (int i25 = 0; i25 < 4; i25++) {
               float f55 = snapshot3.data[i25 * 4 + 2];
               float f56 = snapshot3.data[i25 * 4 + 3];
               float f57 = (f53 + f55) * this.guiScale / this.textureWidth;
               float f58 = 1.0F - (f54 + f56) * this.guiScale / this.textureHeight;
               consumer.vertex(snapshot3.data[i25 * 4], snapshot3.data[i25 * 4 + 1], window8.radius())
                  .texture(f57, f58)
                  .color(i24)
                  .overlay(fixed(f55), fixed(f56))
                  .light(fixed(window8.width() / 2.0F), fixed(window8.height() / 2.0F));
            }
         }
      }

      private static int fixed(float f59) {
         return Math.clamp((long)Math.round(f59 * 16.0F), -32768, 32767);
      }
   }

   record Window(float x, float y, float width, float height, float radius) {
   }
}
