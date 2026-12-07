package com.larpclient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

public final class RoundedShapePipeline {
   private static boolean flag;
   private static boolean flag2;
   private static boolean z;
   private static boolean flag3;
   private static boolean flag4;
   private static boolean flag5;
   public static final int INT_VALUE = 2;
   private static final VertexFormat VERTEX_FORMAT = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("UV0", VertexFormatElement.UV0)
      .add("Color", VertexFormatElement.COLOR)
      .add("UV1", VertexFormatElement.UV1)
      .build();
   private static final VertexFormat VERTEX_FORMAT2 = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("Color", VertexFormatElement.COLOR)
      .add("UV0", VertexFormatElement.UV0)
      .add("UV2", VertexFormatElement.UV2)
      .add("UV1", VertexFormatElement.UV1)
      .build();
   private static final VertexFormat VERTEX_FORMAT3 = VertexFormat.builder()
      .add("Position", VertexFormatElement.POSITION)
      .add("UV0", VertexFormatElement.UV0)
      .add("Color", VertexFormatElement.COLOR)
      .add("UV1", VertexFormatElement.UV1)
      .add("UV2", VertexFormatElement.UV2)
      .build();
   private static boolean flag6;
   private static boolean flag7;
   private static boolean flag8;
   public static final float FLOAT_VALUE = 64.0F;
   private static boolean flag9;
   private static boolean flag10;
   private static boolean flag11;
   private static boolean flag12;
   private static boolean flag13;

   private RoundedShapePipeline() {
   }

   public static boolean isRoundedPipeline(RenderPipeline renderPipeline) {
      return renderPipeline == RoundedShapePipeline.State.RENDER_PIPELINE
         || renderPipeline == RoundedShapePipeline.State.RENDER_PIPELINE2
         || renderPipeline == RoundedShapePipeline.State.RENDER_PIPELINE3
         || renderPipeline == RoundedShapePipeline.State.RENDER_PIPELINE4
         || renderPipeline == RoundedShapePipeline.State.RENDER_PIPELINE5
         || renderPipeline == RoundedShapePipeline.State.RENDER_PIPELINE6;
   }

   public static RenderPipeline resolve(RenderPipeline renderPipeline2) {
      if (isRoundedPipeline(renderPipeline2) && renderPipeline2 != RoundedShapePipeline.State.RENDER_PIPELINE6) {
         flag9 = true;
         if (renderPipeline2 == RoundedShapePipeline.State.RENDER_PIPELINE5) {
            return flag12 ? RoundedShapePipeline.State.RENDER_PIPELINE11 : null;
         } else if (!flag10) {
            return null;
         } else {
            return renderPipeline2 == RoundedShapePipeline.State.RENDER_PIPELINE
               ? RoundedShapePipeline.State.RENDER_PIPELINE7
               : (
                  renderPipeline2 == RoundedShapePipeline.State.RENDER_PIPELINE2
                     ? RoundedShapePipeline.State.RENDER_PIPELINE8
                     : (
                        renderPipeline2 == RoundedShapePipeline.State.RENDER_PIPELINE3
                           ? RoundedShapePipeline.State.RENDER_PIPELINE9
                           : RoundedShapePipeline.State.RENDER_PIPELINE10
                     )
               );
         }
      } else {
         return null;
      }
   }

   public static void init() {
      if (flag && !flag2 && !z) {
         try {
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE);
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE2);
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE3);
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE4);
            flag2 = true;
            ClientLog.info("UI", "Smooth GUI/HUD fills, one-pixel rims, focus rings and soft glows ready; native batching and clipping retained");
         } catch (RuntimeException e5) {
            z = true;
            ClientLog.error("UI", "Rounded shape pipeline unavailable; smooth texture fallback until resource reload", e5);
         }
      }

      if (flag3 && flag2 && !flag4 && !flag5) {
         try {
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE5);
            flag4 = true;
            ClientLog.info("UI", "Selected-card contour light ready");
         } catch (RuntimeException e4) {
            flag5 = true;
            ClientLog.error("UI", "Contour light pipeline unavailable; the selected card keeps its accent contour until resource reload", e4);
         }
      }

      if (flag6 && flag2 && !flag7 && !flag8) {
         try {
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE6);
            flag7 = true;
            ClientLog.info("UI", "Rounded click ripples ready");
         } catch (RuntimeException e3) {
            flag8 = true;
            ClientLog.error("UI", "Ripple pipeline unavailable; module cards show no click ripple until resource reload", e3);
         }
      }

      if (flag9 && flag2 && !flag10 && !flag11) {
         try {
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE7);
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE8);
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE9);
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE10);
            flag10 = true;
            ClientLog.info("UI", "World Menu rounded shapes ready: split and clipped exactly on the panel");
         } catch (RuntimeException e2) {
            flag11 = true;
            ClientLog.error("UI", "World Menu shape pipeline unavailable; panel shapes keep their four corners until resource reload", e2);
         }
      }

      if (flag9 && flag10 && flag4 && !flag12 && !flag13) {
         try {
            WorldLabelLayout.precompile(RoundedShapePipeline.State.RENDER_PIPELINE11);
            flag12 = true;
         } catch (RuntimeException e) {
            flag13 = true;
            ClientLog.error("UI", "World Menu contour light pipeline unavailable; it keeps its four corners until resource reload", e);
         }
      }
   }

   public static void close() {
      flag8 = false;
      flag7 = false;
      flag5 = false;
      flag4 = false;
      z = false;
      flag2 = false;
      flag13 = false;
      flag12 = false;
      flag11 = false;
      flag10 = false;
   }

   public static void fillRounded(DrawContext context, float f, float f2, float f3, float f4, float f5, int i) {
      if (!(f3 <= 0.0F) && !(f4 <= 0.0F)) {
         float f6 = Math.clamp(f5, 0.0F, Math.min(f3, f4) * 0.5F);
         if (f6 == 0.0F && f == (int)f && f2 == (int)f2 && f3 == (int)f3 && f4 == (int)f4) {
            GuiTextureDrawing.fill(context, (int)f, (int)f2, (int)f3, (int)f4, i);
         } else {
            flag = true;
            if (!flag2) {
               GuiDrawing.drawShadow(context, Math.round(f), Math.round(f2), Math.round(f3), Math.round(f4), Math.max(1, Math.round(f6)), i);
            } else {
               int i2 = GuiScaleScope.apply(i);
               if (i2 >>> 24 != 0) {
                  context.state
                     .addSimpleElement(
                        new RoundedShapePipeline.Snapshot2(
                           context.getMatrices(), f, f2, f3, f4, cornerRadius(f6, f3, f4), i2, context.scissorStack.peekLast()
                        )
                     );
               }
            }
         }
      }
   }

   private static float cornerRadius(float f7, float f8, float f9) {
      return Math.min(Math.max(f7, Math.max(0.5F, Math.max(f8, f9) / 1000.0F)), Math.min(f8, f9) * 0.5F);
   }

   public static void drawContour(DrawContext context2, float f10, float f11, float f12, float f13, float f14, int i3, int i4) {
      if (!(f12 <= 0.0F) && !(f13 <= 0.0F)) {
         if (i3 == i4) {
            fillRounded(context2, f10, f11, f12, f13, f14, i3);
         } else {
            float f15 = Math.clamp(f14, 0.0F, Math.min(f12, f13) * 0.5F);
            if (f15 == 0.0F && f10 == (int)f10 && f11 == (int)f11 && f12 == (int)f12 && f13 == (int)f13) {
               GuiTextureDrawing.fillGradient(context2, (int)f10, (int)f11, (int)f12, (int)f13, i3, i4);
            } else {
               f15 = cornerRadius(f15, f12, f13);
               flag = true;
               if (!flag2) {
                  GuiDrawing.drawShadow(
                     context2,
                     Math.round(f10),
                     Math.round(f11),
                     Math.round(f12),
                     Math.round(f13),
                     Math.max(1, Math.round(f15)),
                     ColorMath.lerpColor(i3, i4, 0.5)
                  );
               } else {
                  i3 = GuiScaleScope.apply(i3);
                  i4 = GuiScaleScope.apply(i4);
                  if (i3 >>> 24 != 0 || i4 >>> 24 != 0) {
                     context2.state
                        .addSimpleElement(
                           new RoundedShapePipeline.Snapshot2(context2.getMatrices(), f10, f11, f12, f13, f15, i3, i4, context2.scissorStack.peekLast())
                        );
                  }
               }
            }
         }
      }
   }

   public static void drawRotated(DrawContext context3, float f16, float f17, float f18, float f19, float f20, int i5, int i6) {
      if (!(f18 <= 0.0F) && !(f19 <= 0.0F)) {
         context3.getMatrices().pushMatrix();

         try {
            context3.getMatrices().translate(f16, f17 + f19).rotate((float) (-Math.PI / 2));
            drawContour(context3, 0.0F, 0.0F, f19, f18, f20, i5, i6);
         } finally {
            context3.getMatrices().popMatrix();
         }
      }
   }

   public static void drawRoundedOutline(DrawContext context4, float f21, float f22, float f23, float f24, float f25, int i7, int i8) {
      if (!(f23 <= 0.0F) && !(f24 <= 0.0F)) {
         float f26 = Math.clamp(f25, 0.5F, Math.max(0.5F, Math.min(f23, f24) * 0.5F));
         flag = true;
         if (!flag2) {
            GuiDrawing.drawGlow(context4, Math.round(f21), Math.round(f22), Math.round(f23), Math.round(f24), Math.max(1, Math.round(f26)), i7);
         } else {
            i7 = GuiScaleScope.apply(i7);
            i8 = GuiScaleScope.apply(i8);
            if (i7 >>> 24 != 0 || i8 >>> 24 != 0) {
               context4.state
                  .addSimpleElement(
                     new RoundedShapePipeline.Snapshot2(context4.getMatrices(), f21, f22, f23, f24, f26, i7, i8, true, context4.scissorStack.peekLast())
                  );
            }
         }
      }
   }

   public static void drawRoundedFill(DrawContext context5, float f27, float f28, float f29, float f30, float f31, int i9) {
      if (!(f29 <= 0.0F) && !(f30 <= 0.0F)) {
         float f32 = Math.clamp(f31, 0.5F, Math.max(0.5F, Math.min(f29, f30) * 0.5F));
         flag = true;
         if (!flag2) {
            GuiDrawing.drawGlow(context5, Math.round(f27), Math.round(f28), Math.round(f29), Math.round(f30), Math.max(1, Math.round(f32)), i9);
         } else {
            i9 = GuiScaleScope.apply(i9);
            if (i9 >>> 24 != 0) {
               context5.state
                  .addSimpleElement(
                     new RoundedShapePipeline.Snapshot2(
                        new Matrix3x2f(context5.getMatrices()),
                        f27,
                        f28,
                        f29,
                        f30,
                        f32,
                        i9,
                        i9,
                        true,
                        true,
                        context5.scissorStack.peekLast(),
                        RoundedShapePipeline.Snapshot2.bounds(context5.getMatrices(), f27, f28, f29, f30, context5.scissorStack.peekLast())
                     )
                  );
            }
         }
      }
   }

   public static void drawRounded(DrawContext context6, float f33, float f34, float f35, float f36, float f37, float f38, int i10, int i11) {
      if (!(f35 <= 0.0F) && !(f36 <= 0.0F) && !(f38 <= 0.0F)) {
         float f39 = Math.clamp(f37, 0.5F, Math.max(0.5F, Math.min(f35, f36) * 0.5F));
         flag = true;
         if (flag2) {
            i10 = GuiScaleScope.apply(i10);
            i11 = GuiScaleScope.apply(i11);
            if (i10 >>> 24 != 0 || i11 >>> 24 != 0) {
               float f40 = f38 + 1.0F;
               context6.state
                  .addSimpleElement(
                     new RoundedShapePipeline.Snapshot2(
                        new Matrix3x2f(context6.getMatrices()),
                        f33,
                        f34,
                        f35,
                        f36,
                        f39,
                        i10,
                        i11,
                        false,
                        false,
                        f40,
                        context6.scissorStack.peekLast(),
                        RoundedShapePipeline.Snapshot2.bounds(context6.getMatrices(), f33, f34, f35, f36, f40, context6.scissorStack.peekLast())
                     )
                  );
            }
         }
      }
   }

   public static void drawRipple(DrawContext context7, float f41, float f42, float f43, float f44, float f45, float f46, double d, int i12) {
      if (!(f43 <= 0.0F) && !(f44 <= 0.0F)) {
         float f47 = Math.clamp(f45, 0.5F, Math.max(0.5F, Math.min(f43, f44) * 0.5F));
         flag = true;
         flag3 = true;
         if (flag4) {
            i12 = GuiScaleScope.apply(i12);
            if (i12 >>> 24 != 0) {
               float f48 = Math.max(0.0F, f46) + 1.0F;
               context7.state
                  .addSimpleElement(
                     new RoundedShapePipeline.Snapshot2(
                        new Matrix3x2f(context7.getMatrices()),
                        f41,
                        f42,
                        f43,
                        f44,
                        f47,
                        i12,
                        i12,
                        false,
                        false,
                        f48,
                        (float)(d - Math.floor(d)),
                        context7.scissorStack.peekLast(),
                        RoundedShapePipeline.Snapshot2.bounds(context7.getMatrices(), f41, f42, f43, f44, f48, context7.scissorStack.peekLast())
                     )
                  );
            }
         }
      }
   }

   public static void drawRoundedRect(
      DrawContext context8, float f49, float f50, float f51, float f52, float f53, float f54, float f55, float f56, int i13
   ) {
      if (!(f51 <= 0.0F) && !(f52 <= 0.0F) && !(f56 <= 0.0F)) {
         float f57 = cornerRadius(Math.clamp(f53, 0.0F, Math.min(f51, f52) * 0.5F), f51, f52);
         flag = true;
         flag6 = true;
         if (flag7) {
            i13 = GuiScaleScope.apply(i13);
            if (i13 >>> 24 != 0) {
               context8.state
                  .addSimpleElement(
                     new RoundedShapePipeline.Snapshot(
                        new Matrix3x2f(context8.getMatrices()),
                        f49,
                        f50,
                        f51,
                        f52,
                        f57,
                        (f54 - f49 - f51 / 2.0F) / f57,
                        (f55 - f50 - f52 / 2.0F) / f57,
                        f56 / f57,
                        i13,
                        context8.scissorStack.peekLast(),
                        RoundedShapePipeline.Snapshot2.bounds(context8.getMatrices(), f49, f50, f51, f52, context8.scissorStack.peekLast())
                     )
                  );
            }
         }
      }
   }

   public record Snapshot(
      Matrix3x2fc pose,
      float x,
      float y,
      float width,
      float height,
      float radius,
      float circleX,
      float circleY,
      float circle,
      int color,
      ScreenRect scissorArea,
      ScreenRect bounds
   ) implements SimpleGuiElementRenderState {
      @Override
      public RenderPipeline pipeline() {
         return RoundedShapePipeline.State.RENDER_PIPELINE6;
      }

      @Override
      public TextureSetup textureSetup() {
         return TextureSetup.empty();
      }

      @Override
      public void setupVertices(VertexConsumer consumer) {
         float f58 = 1.0F;
         float f59 = (this.width * 0.5F + f58) / this.radius;
         float f60 = (this.height * 0.5F + f58) / this.radius;
         this.vertex(consumer, this.x - f58, this.y - f58, -f59, -f60);
         this.vertex(consumer, this.x - f58, this.y + this.height + f58, -f59, f60);
         this.vertex(consumer, this.x + this.width + f58, this.y + this.height + f58, f59, f60);
         this.vertex(consumer, this.x + this.width + f58, this.y - f58, f59, -f60);
      }

      private void vertex(VertexConsumer consumer2, float f61, float f62, float f63, float f64) {
         consumer2.vertex(
               this.pose.m00() * f61 + this.pose.m10() * f62 + this.pose.m20(),
               this.pose.m01() * f61 + this.pose.m11() * f62 + this.pose.m21(),
               1.0F / this.radius
            )
            .texture(f63, f64)
            .color(this.color)
            .overlay(fixed(this.circleX), fixed(this.circleY))
            .light(fixed(this.circle), 0);
      }

      private static int fixed(float f65) {
         return Math.clamp((long)Math.round(f65 * 64.0F), -32768, 32767);
      }
   }

   public record Snapshot2(
      Matrix3x2fc pose,
      float x,
      float y,
      float width,
      float height,
      float radius,
      int color,
      int bottomColor,
      boolean rim,
      boolean ring,
      float padding,
      float sweep,
      ScreenRect scissorArea,
      ScreenRect bounds
   ) implements SimpleGuiElementRenderState {
      public Snapshot2(
         Matrix3x2fc matrix3x2fc,
         float f66,
         float f67,
         float f68,
         float f69,
         float f70,
         int i14,
         int i15,
         boolean flag14,
         boolean flag15,
         float f71,
         ScreenRect screenRect,
         ScreenRect screenRect2
      ) {
         this(matrix3x2fc, f66, f67, f68, f69, f70, i14, i15, flag14, flag15, f71, -1.0F, screenRect, screenRect2);
      }

      public Snapshot2(
         Matrix3x2fc matrix3x2fc2,
         float f72,
         float f73,
         float f74,
         float f75,
         float f76,
         int i16,
         int i17,
         boolean flag16,
         boolean flag17,
         ScreenRect screenRect3,
         ScreenRect screenRect4
      ) {
         this(matrix3x2fc2, f72, f73, f74, f75, f76, i16, i17, flag16, flag17, 1.0F, screenRect3, screenRect4);
      }

      public Snapshot2(Matrix3x2fc matrix3x2fc3, float f77, float f78, float f79, float f80, float f81, int i18, ScreenRect screenRect5) {
         this(matrix3x2fc3, f77, f78, f79, f80, f81, i18, i18, screenRect5);
      }

      public Snapshot2(Matrix3x2fc matrix3x2fc4, float f82, float f83, float f84, float f85, float f86, int i19, int i20, ScreenRect screenRect6) {
         this(matrix3x2fc4, f82, f83, f84, f85, f86, i19, i20, false, screenRect6);
      }

      public Snapshot2(Matrix3x2fc matrix3x2fc5, float f87, float f88, float f89, float f90, float f91, int i21, int i22, boolean flag18, ScreenRect screenRect7) {
         this(new Matrix3x2f(matrix3x2fc5), f87, f88, f89, f90, f91, i21, i22, flag18, false, screenRect7, bounds(matrix3x2fc5, f87, f88, f89, f90, screenRect7));
      }

      static ScreenRect bounds(Matrix3x2fc matrix3x2fc6, float f92, float f93, float f94, float f95, ScreenRect screenRect8) {
         return bounds(matrix3x2fc6, f92, f93, f94, f95, 1.0F, screenRect8);
      }

      static ScreenRect bounds(Matrix3x2fc matrix3x2fc7, float f96, float f97, float f98, float f99, float f100, ScreenRect screenRect9) {
         int i23 = (int)Math.floor(f96 - f100);
         int i24 = (int)Math.floor(f97 - f100);
         int i25 = (int)Math.ceil(f96 + f98 + f100);
         int i26 = (int)Math.ceil(f97 + f99 + f100);
         ScreenRect screenRect10 = new ScreenRect(i23, i24, i25 - i23, i26 - i24).transformEachVertex(matrix3x2fc7);
         return screenRect9 == null ? screenRect10 : screenRect9.intersection(screenRect10);
      }

      public boolean glow() {
         return this.padding > 1.0F;
      }

      public boolean contourLight() {
         return this.sweep >= 0.0F;
      }

      @Override
      public RenderPipeline pipeline() {
         return this.contourLight()
            ? RoundedShapePipeline.State.RENDER_PIPELINE5
            : (
               this.glow()
                  ? RoundedShapePipeline.State.RENDER_PIPELINE4
                  : (
                     this.ring
                        ? RoundedShapePipeline.State.RENDER_PIPELINE3
                        : (this.rim ? RoundedShapePipeline.State.RENDER_PIPELINE2 : RoundedShapePipeline.State.RENDER_PIPELINE)
                  )
            );
      }

      @Override
      public TextureSetup textureSetup() {
         return TextureSetup.empty();
      }

      @Override
      public void setupVertices(VertexConsumer consumer3) {
         float f101 = this.padding;
         float f102 = (this.width * 0.5F + f101) / this.radius;
         float f103 = (this.height * 0.5F + f101) / this.radius;
         this.vertex(consumer3, this.x - f101, this.y - f101, -f102, -f103, this.color);
         this.vertex(consumer3, this.x - f101, this.y + this.height + f101, -f102, f103, this.bottomColor);
         this.vertex(consumer3, this.x + this.width + f101, this.y + this.height + f101, f102, f103, this.bottomColor);
         this.vertex(consumer3, this.x + this.width + f101, this.y - f101, f102, -f103, this.color);
      }

      private void vertex(VertexConsumer consumer4, float f104, float f105, float f106, float f107, int i27) {
         VertexConsumer consumer5 = consumer4.vertex(
               this.pose.m00() * f104 + this.pose.m10() * f105 + this.pose.m20(),
               this.pose.m01() * f104 + this.pose.m11() * f105 + this.pose.m21(),
               this.padding / this.radius
            )
            .texture(f106, f107)
            .color(i27);
         if (this.contourLight()) {
            consumer5.light(Math.round(this.sweep * 32768.0F) & 32767, this.glow() ? 1 : 0);
         }
      }
   }

   private static final class State {
      static final RenderPipeline RENDER_PIPELINE = roundedPipeline(0, false);
      static final RenderPipeline RENDER_PIPELINE2 = roundedPipeline(1, false);
      static final RenderPipeline RENDER_PIPELINE3 = roundedPipeline(2, false);
      static final RenderPipeline RENDER_PIPELINE4 = roundedPipeline(-1, false);
      static final RenderPipeline RENDER_PIPELINE5 = sweepPipeline(false);
      static final RenderPipeline RENDER_PIPELINE6 = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
         .withLocation(Identifier.of("larp-client", "gui_rounded_ripple"))
         .withVertexShader(Identifier.of("larp-client", "gui/rounded"))
         .withFragmentShader(Identifier.of("larp-client", "gui/rounded"))
         .withVertexFormat(RoundedShapePipeline.VERTEX_FORMAT3, DrawMode.QUADS)
         .withShaderDefine("LARP_UI_RIPPLE")
         .build();
      static final RenderPipeline RENDER_PIPELINE7 = roundedPipeline(0, true);
      static final RenderPipeline RENDER_PIPELINE8 = roundedPipeline(1, true);
      static final RenderPipeline RENDER_PIPELINE9 = roundedPipeline(2, true);
      static final RenderPipeline RENDER_PIPELINE10 = roundedPipeline(-1, true);
      static final RenderPipeline RENDER_PIPELINE11 = sweepPipeline(true);

      private static RenderPipeline sweepPipeline(boolean flag19) {
         Builder builder2 = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
            .withLocation(Identifier.of("larp-client", flag19 ? "gui_rounded_sweep_sized" : "gui_rounded_sweep"))
            .withVertexShader(Identifier.of("larp-client", "gui/rounded"))
            .withFragmentShader(Identifier.of("larp-client", "gui/rounded"))
            .withVertexFormat(flag19 ? RoundedShapePipeline.VERTEX_FORMAT2 : VertexFormats.POSITION_COLOR_TEXTURE_LIGHT, DrawMode.QUADS)
            .withShaderDefine("LARP_UI_SWEEP");
         if (flag19) {
            builder2.withShaderDefine("LARP_UI_SIZED");
         }

         return builder2.build();
      }

      private static RenderPipeline roundedPipeline(int i28, boolean flag20) {
         String text = i28 < 0 ? "gui_rounded_glow" : (i28 == 0 ? "gui_rounded" : (i28 == 1 ? "gui_rounded_rim" : "gui_rounded_ring"));
         Builder builder3 = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
            .withLocation(Identifier.of("larp-client", flag20 ? text + "_sized" : text))
            .withVertexShader(Identifier.of("larp-client", "gui/rounded"))
            .withFragmentShader(Identifier.of("larp-client", "gui/rounded"))
            .withVertexFormat(flag20 ? RoundedShapePipeline.VERTEX_FORMAT : VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS);
         if (i28 < 0) {
            builder3.withShaderDefine("LARP_UI_GLOW");
         }

         if (i28 > 0) {
            builder3.withShaderDefine("LARP_UI_RIM");
         }

         if (i28 > 1) {
            builder3.withShaderDefine("LARP_UI_RIM_WIDTH", i28);
         }

         if (flag20) {
            builder3.withShaderDefine("LARP_UI_SIZED");
         }

         return builder3.build();
      }
   }
}
