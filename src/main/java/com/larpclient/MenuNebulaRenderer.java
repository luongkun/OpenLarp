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
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Random;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.TexturedQuadGuiElementRenderState;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.util.Window;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

public final class MenuNebulaRenderer {
   private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder()
      .withLocation(Identifier.of("larp-client", "menu_nebula"))
      .withVertexShader(Identifier.of("larp-client", "post/fullscreen"))
      .withFragmentShader(Identifier.of("larp-client", "menu/nebula"))
      .withUniform("MenuParameters", UniformType.UNIFORM_BUFFER)
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   private static final long LONG_VALUE = System.nanoTime();
   private static final double[][] DOUBLES = new double[140][4];
   private static SimpleFramebuffer simpleFramebuffer;
   private static GpuBuffer gpuBuffer;
   private static int intValue = -1;
   private static boolean flag;
   private static long longValue;
   private static float floatValue;
   private static float floatValue2;
   private static final Map<MenuAtmosphere, Boolean> BOOLEAN_BY_MENU_ATMOSPHERE;
   private static int intValue2;
   private static MenuAtmosphere menuAtmosphere;
   private static MenuAtmosphere z;
   private static final AnimatedValue ANIMATED_VALUE;
   private static final NebulaDrift NEBULA_DRIFT;

   private MenuNebulaRenderer() {
   }

   public static void renderBackground(DrawContext context, int i, int i2, boolean flag2) {
      renderShader(context, i, i2, flag2 ? 0.8 : 1.0, true);
   }

   private static void renderShader(DrawContext context2, int i3, int i4, double d, boolean flag3) {
      if (i3 > 0 && i4 > 0) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         double d2 = flag3 ? (System.nanoTime() - LONG_VALUE) / 1.0E9 : 0.0;
         if (intValue != BloomQuality.intValue) {
            close();
            intValue = BloomQuality.intValue;
            flag = false;
         }

         byte b = 0;
         if (!flag) {
            try {
               Window window = client2.getWindow();
               int i5 = window.getFramebufferWidth();
               int i6 = window.getFramebufferHeight();
               double d3 = Math.min(1.0, 900.0 / Math.max(1, i5));
               int i7 = Math.max(1, (int)Math.round(i5 * d3));
               int i8 = Math.max(1, (int)Math.round(i6 * d3));
               if (simpleFramebuffer == null || simpleFramebuffer.textureWidth != i7 || simpleFramebuffer.textureHeight != i8) {
                  close();
                  WorldLabelLayout.precompile(RENDER_PIPELINE);
                  simpleFramebuffer = new SimpleFramebuffer("Larp website nebula", i7, i8, false);
                  gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp menu parameters", 136, 32L);
               }

               long l = System.nanoTime();
               if (longValue == 0L || l - longValue >= 33000000L) {
                  float f = flag3 ? (float)(client2.mouse.getX() / Math.max(1, window.getWidth()) - 0.5) : 0.0F;
                  float f2 = flag3 ? (float)(0.5 - client2.mouse.getY() / Math.max(1, window.getHeight())) : 0.0F;
                  if (flag3) {
                     floatValue = floatValue + (f - floatValue) * 0.025F;
                     floatValue2 = floatValue2 + (f2 - floatValue2) * 0.025F;
                  } else {
                     floatValue2 = 0.0F;
                     floatValue = 0.0F;
                  }

                  CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                  MemoryStack memoryStack = MemoryStack.stackPush();

                  try {
                     ByteBuffer buffer = Std140Builder.onStack(memoryStack, 32)
                        .putVec4(new Vector4f(i7, i8, (float)d2, 0.0F))
                        .putVec4(new Vector4f(floatValue, floatValue2, 0.0F, 0.0F))
                        .get();
                     commandEncoder.writeToBuffer(gpuBuffer.slice(), buffer);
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

                  try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Larp menu nebula", simpleFramebuffer.getColorAttachmentView(), OptionalInt.empty())) {
                     renderPass.setPipeline(RENDER_PIPELINE);
                     renderPass.setUniform("MenuParameters", gpuBuffer.slice());
                     renderPass.draw(0, 3);
                  }

                  longValue = l;
               }

               context2.state
                  .addSimpleElement(
                     new TexturedQuadGuiElementRenderState(
                        RenderPipelines.GUI_TEXTURED,
                        TextureSetup.of(simpleFramebuffer.getColorAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR)),
                        new Matrix3x2f(context2.getMatrices()),
                        0,
                        0,
                        i3,
                        i4,
                        0.0F,
                        1.0F,
                        1.0F,
                        0.0F,
                        ColorMath.withAlpha(-1, d),
                        null
                     )
                  );
               b = 1;
            } catch (RuntimeException e) {
               flag = true;
               close();
               ClientLog.error("Menu", "Nebula unavailable; using dark blue fallback until resource reload", e);
            }
         }

         if (b == 0) {
            GuiTextureDrawing.fillGradient(context2, 0, 0, i3, i4, ColorMath.withAlpha(-16116958, d), ColorMath.withAlpha(-16118252, d));
         }

         double d4 = Math.max(1, client2.getWindow().getScaleFactor());
         int i9 = Math.min(140, Math.max(1, (int)Math.round(i3 * i4 * d4 * d4 / 10000.0)));

         for (int i10 = 0; i10 < i9; i10++) {
            double[] ds = DOUBLES[i10];
            double d5 = (0.2 + (1.0 + Math.sin(d2 * 0.6 + ds[3])) * 0.18) * 0.26;
            int i11 = Math.max(1, (int)Math.round(ds[2] * 2.0 / d4));
            GuiTextureDrawing.fill(context2, (int)(ds[0] * i3), (int)(ds[1] * i4), i11, i11, ColorMath.withAlpha(-4201985, d5 * d));
         }
      }
   }

   public static double getOffsetX() {
      return NEBULA_DRIFT.getOffsetX();
   }

   public static double getOffsetY() {
      return NEBULA_DRIFT.getOffsetY();
   }

   public static void render(DrawContext context3, int i12, int i13, MenuAtmosphere menuAtmosphere2, boolean flag4, boolean flag5) {
      if (!(MinecraftClient.getInstance().currentScreen instanceof MenuAtmospherePanel)) {
         MenuLogoAssets.render(context3, i12, i13);
         if (flag4) {
            GuiTextureDrawing.fill(context3, 0, 0, i12, i13, -2012607472);
         }
      } else {
         MinecraftClient client3 = MinecraftClient.getInstance();
         Window window2 = client3.getWindow();
         NEBULA_DRIFT.tick(
            client3.mouse.getX() / Math.max(1, window2.getWidth()) * 2.0 - 1.0,
            client3.mouse.getY() / Math.max(1, window2.getHeight()) * 2.0 - 1.0,
            System.nanoTime(),
            flag5
         );
         if (menuAtmosphere != menuAtmosphere2) {
            z = menuAtmosphere;
            menuAtmosphere = menuAtmosphere2;
            ANIMATED_VALUE.snapTo(z != null && flag5 ? 0.0 : 1.0);
         }

         double d6 = flag5 ? ANIMATED_VALUE.value(1.0, 260) : 1.0;
         if (d6 < 0.999 && z != null) {
            drawAtmosphere(context3, z, 0, 0, i12, i13, 1.0, flag5);
         }

         drawAtmosphere(context3, menuAtmosphere2, 0, 0, i12, i13, d6, flag5);
         if (d6 >= 0.999) {
            z = null;
         }

         if (flag4) {
            GuiTextureDrawing.fill(context3, 0, 0, i12, i13, -2012607472);
         }
      }
   }

   public static void drawAtmosphere(DrawContext context4, MenuAtmosphere menuAtmosphere3, int i14, int i15, int i16, int i17, double d7, boolean flag6) {
      if (i16 > 0 && i17 > 0 && !(d7 <= 0.0)) {
         if (menuAtmosphere3 == MenuAtmosphere.NEBULA) {
            context4.getMatrices().pushMatrix();

            try {
               context4.getMatrices().translate(i14, i15);
               if (flag6) {
                  context4.getMatrices()
                     .translate((float)(i16 * 0.0225 * (NEBULA_DRIFT.getOffsetX() - 1.0)), (float)(i17 * 0.0225 * (NEBULA_DRIFT.getOffsetY() - 1.0)));
                  context4.getMatrices().scale(1.045F, 1.045F);
               }

               renderShader(context4, i16, i17, d7, LarpClient.getInstance().getProfileManager().getX().flag);
            } finally {
               context4.getMatrices().popMatrix();
            }
         } else {
            if (intValue2 != BloomQuality.intValue) {
               intValue2 = BloomQuality.intValue;
               BOOLEAN_BY_MENU_ATMOSPHERE.clear();
            }

            Identifier id = Identifier.of("larp-client", "textures/menu/" + menuAtmosphere3.x + ".png");
            boolean flag7 = BOOLEAN_BY_MENU_ATMOSPHERE.computeIfAbsent(menuAtmosphere3, arg -> {
               try {
                  Resource resource2 = MinecraftClient.getInstance().getResourceManager().getResource(id).orElseThrow();

                  try (
                     InputStream inputStream = resource2.getInputStream();
                     NativeImage nativeImage = NativeImage.read(inputStream);
                  ) {
                     if (nativeImage.getWidth() != 1672 || nativeImage.getHeight() != 941) {
                        throw new IOException("Wallpaper dimensions changed");
                     }
                  }

                  return true;
               } catch (RuntimeException | IOException e2) {
                  ClientLog.warn("Menu", "Missing/invalid {} artwork; using nebula fallback: {}", menuAtmosphere3.text, e2.toString());
                  return false;
               }
            });
            if (!flag7) {
               drawAtmosphere(context4, MenuAtmosphere.NEBULA, i14, i15, i16, i17, d7, flag6);
               return;
            } else {
               try {
                  ArtworkDimensions artworkDimensions = ArtworkDimensions.cover(
                     i16, i17, flag6 ? 1.045 : 1.0, flag6 ? NEBULA_DRIFT.getOffsetX() : 0.0, flag6 ? NEBULA_DRIFT.getOffsetY() : 0.0
                  );
                  context4.drawTexture(
                     RenderPipelines.GUI_TEXTURED,
                     id,
                     i14,
                     i15,
                     artworkDimensions.u(),
                     artworkDimensions.v(),
                     i16,
                     i17,
                     artworkDimensions.width(),
                     artworkDimensions.height(),
                     1672,
                     941,
                     ColorMath.withAlpha(-1, d7)
                  );
               } catch (RuntimeException e3) {
                  BOOLEAN_BY_MENU_ATMOSPHERE.put(menuAtmosphere3, false);
                  ClientLog.error("Menu", "Wallpaper unavailable; using nebula fallback until reload", e3);
                  drawAtmosphere(context4, MenuAtmosphere.NEBULA, i14, i15, i16, i17, d7, flag6);
               }

               return;
            }
         }
      }
   }

   public static void close() {
      MenuLogoAssets.reset();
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

   static {
      Random random = new Random(10842L);

      for (double[] ds2 : DOUBLES) {
         ds2[0] = random.nextDouble();
         ds2[1] = random.nextDouble();
         ds2[2] = 0.3 + random.nextDouble() * 0.8;
         ds2[3] = random.nextDouble() * Math.PI * 2.0;
      }

      BOOLEAN_BY_MENU_ATMOSPHERE = new EnumMap<>(MenuAtmosphere.class);
      intValue2 = -1;
      ANIMATED_VALUE = new AnimatedValue(1.0);
      NEBULA_DRIFT = new NebulaDrift();
   }
}
