package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.TexturedQuadGuiElementRenderState;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

public final class GuiAuroraRenderer {
   private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder()
      .withLocation(Identifier.of("larp-client", "gui_aurora"))
      .withVertexShader(Identifier.of("larp-client", "post/fullscreen"))
      .withFragmentShader(Identifier.of("larp-client", "gui/aurora"))
      .withUniform("AuroraParameters", UniformType.UNIFORM_BUFFER)
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   public static final int INT_VALUE = 112;
   private static final long LONG_VALUE = System.nanoTime();
   private static SimpleFramebuffer simpleFramebuffer;
   private static GpuBuffer gpuBuffer;
   private static int intValue = -1;
   private static boolean y;
   private static long longValue;

   private GuiAuroraRenderer() {
   }

   public static boolean render(
      DrawContext context, int i, int i2, double d, int i3, int i4, boolean flag, boolean flag2, GuiAuroraRenderer.Style style, double d2
   ) {
      if (i > 0 && i2 > 0 && !(d <= 0.0)) {
         if (intValue != BloomQuality.intValue) {
            close();
            intValue = BloomQuality.intValue;
            y = false;
         }

         if (y) {
            return false;
         } else {
            try {
               Window window = MinecraftClient.getInstance().getWindow();
               double d3 = Math.min(1.0, 640.0 / Math.max(1, window.getFramebufferWidth()));
               int i5 = Math.max(1, (int)Math.round(window.getFramebufferWidth() * d3));
               int i6 = Math.max(1, (int)Math.round(window.getFramebufferHeight() * d3));
               if (simpleFramebuffer == null || simpleFramebuffer.textureWidth != i5 || simpleFramebuffer.textureHeight != i6) {
                  close();
                  WorldLabelLayout.precompile(RENDER_PIPELINE);
                  simpleFramebuffer = new SimpleFramebuffer("Larp ClickGUI aurora", i5, i6, false);
                  gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp aurora parameters", 136, 112L);
                  ClientLog.debug("GUI", "Aurora backdrop target {}x{}", i5, i6);
               }

               long l = System.nanoTime();
               if (longValue == 0L || l - longValue >= 33000000L) {
                  float f = flag2 ? (float)((l - LONG_VALUE) / 1.0E9 % 20000.0) : 0.0F;
                  CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                  MemoryStack memoryStack = MemoryStack.stackPush();

                  try {
                     Std140Builder std140Builder = Std140Builder.onStack(memoryStack, 112);

                     for (Vector4f vector4f : cornerColorsStyled(i5, i6, f, i3, i4, flag, style, d2)) {
                        std140Builder.putVec4(vector4f);
                     }

                     commandEncoder.writeToBuffer(gpuBuffer.slice(), std140Builder.get());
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

                  try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Larp ClickGUI aurora", simpleFramebuffer.getColorAttachmentView(), OptionalInt.empty())) {
                     renderPass.setPipeline(RENDER_PIPELINE);
                     renderPass.setUniform("AuroraParameters", gpuBuffer.slice());
                     renderPass.draw(0, 3);
                  }

                  longValue = l;
               }

               context.state
                  .addSimpleElement(
                     new TexturedQuadGuiElementRenderState(
                        RenderPipelines.GUI_TEXTURED,
                        TextureSetup.of(simpleFramebuffer.getColorAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR)),
                        new Matrix3x2f(context.getMatrices()),
                        0,
                        0,
                        i,
                        i2,
                        0.0F,
                        1.0F,
                        1.0F,
                        0.0F,
                        ColorMath.withAlpha(-1, d),
                        context.scissorStack.peekLast()
                     )
                  );
               return true;
            } catch (RuntimeException e) {
               y = true;
               close();
               ClientLog.error("GUI", style + " backdrop unavailable; using the plain dim until resource reload", e);
               return false;
            }
         }
      } else {
         return true;
      }
   }

   public static Vector4f[] cornerColors(int i7, int i8, float f2, int i9, int i10, boolean flag3) {
      return cornerColorsStyled(i7, i8, f2, i9, i10, flag3, GuiAuroraRenderer.Style.AURORA, 0.55);
   }

   public static Vector4f[] cornerColorsStyled(int i11, int i12, float f3, int i13, int i14, boolean flag4, GuiAuroraRenderer.Style style2, double d4) {
      float f4 = (float)Math.clamp(d4, 0.0, 1.0) * (flag4 ? 0.73F : 1.0F);
      int i15 = ColorMath.lerpColor(i13, i14, 0.5);
      int i16 = ColorMath.lerpColor(i13, -1, 0.35);
      float f5 = (float)Math.clamp(Math.max(phaseOffset(i13), phaseOffset(i14)) / 0.5, 0.0, 1.0);
      float f6 = flag4 ? 0.12F + 0.14F * f5 : 0.14F + 0.18F * f5;
      return new Vector4f[]{
         new Vector4f(i11, i12, f3, 0.0F),
         color(i13, 0.95F),
         color(i14, 0.85F),
         color(i15, 0.7F),
         color(i16, 0.55F),
         flag4 ? new Vector4f(0.086F, 0.086F, 0.1F, f4) : new Vector4f(0.03F, 0.03F, 0.04F, f4),
         new Vector4f(f6, 0.6F, style2.ordinal(), 0.0F)
      };
   }

   static double phaseOffset(int i17) {
      int i18 = i17 >> 16 & 0xFF;
      int i19 = i17 >> 8 & 0xFF;
      int i20 = i17 & 0xFF;
      return (Math.max(i18, Math.max(i19, i20)) - Math.min(i18, Math.min(i19, i20))) / 255.0;
   }

   private static Vector4f color(int i21, float f7) {
      return new Vector4f((i21 >> 16 & 0xFF) / 255.0F, (i21 >> 8 & 0xFF) / 255.0F, (i21 & 0xFF) / 255.0F, f7);
   }

   public static void close() {
      if (simpleFramebuffer != null) {
         simpleFramebuffer.delete();
         simpleFramebuffer = null;
      }

      if (gpuBuffer != null) {
         gpuBuffer.close();
         gpuBuffer = null;
      }

      longValue = 0L;
   }

   public static enum Style {
      AURORA,
      NEBULA,
      WAVES;
   }
}
