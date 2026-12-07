package com.larpclient;

import com.larpclient.module.WorldColor;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryStack;

public final class WorldColorPostEffect {
   private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder()
      .withLocation(id("world_color"))
      .withVertexShader(id("post/fullscreen"))
      .withFragmentShader(id("post/world_color"))
      .withSampler("Source")
      .withUniform("Grade", UniformType.UNIFORM_BUFFER)
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   private static final BloomFramebuffers BLOOM_FRAMEBUFFERS = new BloomFramebuffers();
   private static GpuBuffer gpuBuffer;
   private static double doubleValue = -100.0;
   private static int intValue;
   private static int intValue2 = -1;
   private static boolean flag;

   public static void pulse(int i) {
      doubleValue = RenderClock.getTime();
      intValue = i;
   }

   public static void render() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      WorldColor worldColor = WorldColor.getWorldColor();
      if (client2.world != null) {
         double d = Math.max(0.0, 1.0 - (RenderClock.getTime() - doubleValue) / 0.24);
         d *= d;
         int i2 = worldColor != null && worldColor.isRuntimeActive() ? 1 : 0;
         if (i2 != 0 || d != 0.0) {
            if (intValue2 != BloomQuality.intValue) {
               close();
               flag = false;
               intValue2 = BloomQuality.intValue;
            }

            if (!flag) {
               long l = DebugProfiler.startTimer();

               try {
                  if (gpuBuffer == null) {
                     WorldLabelLayout.precompile(RENDER_PIPELINE);
                     gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp WorldColor parameters", 136, 96L);
                     ClientLog.info("Shader", "WorldColor shader loaded");
                  }

                  Framebuffer framebuffer2 = client2.getFramebuffer();
                  BLOOM_FRAMEBUFFERS.resize(framebuffer2.textureWidth, framebuffer2.textureHeight, 1, BloomFramebuffers.Target.COLOR);
                  BloomQuality.runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE4, framebuffer2, BLOOM_FRAMEBUFFERS.simpleFramebuffer2);
                  CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                  MemoryStack memoryStack = MemoryStack.stackPush();

                  try {
                     ByteBuffer buffer = memoryStack.malloc(96);
                     buffer.putFloat(i2 != 0 ? worldColor.saturation.getValue().floatValue() : 1.0F)
                        .putFloat(i2 != 0 ? worldColor.contrast.getValue().floatValue() : 1.0F)
                        .putFloat(i2 != 0 ? worldColor.exposure.getValue().floatValue() : 0.0F)
                        .putFloat(i2 != 0 ? worldColor.gamma.getValue().floatValue() : 1.0F);
                     putVec4(buffer, i2 != 0 ? worldColor.tint.getValue() : -1, i2 != 0 ? worldColor.vignette.getValue().floatValue() : 0.0F);
                     putVec4(buffer, i2 != 0 ? worldColor.shadowTint.getValue() : -1, 0.0F);
                     putVec4(buffer, i2 != 0 ? worldColor.highlightTint.getValue() : -1, 0.0F);
                     putVec4(buffer, intValue, (float)d);
                     buffer.putFloat(1.0F / framebuffer2.textureWidth).putFloat(1.0F / framebuffer2.textureHeight).putFloat(0.0F).putFloat(0.0F);
                     buffer.flip();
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

                  try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Larp WorldColor grade + impact", framebuffer2.getColorAttachmentView(), OptionalInt.empty())) {
                     renderPass.setPipeline(RENDER_PIPELINE);
                     renderPass.setUniform("Grade", gpuBuffer.slice());
                     renderPass.bindTexture(
                        "Source", BLOOM_FRAMEBUFFERS.simpleFramebuffer2.getColorAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR)
                     );
                     renderPass.draw(0, 3);
                  }
               } catch (RuntimeException e) {
                  flag = true;
                  close();
                  ClientLog.error("WorldColor", "WorldPostRenderer stage=grade framebuffer=scene shader=post/world_color; disabled until reload", e);
               } finally {
                  DebugProfiler.addSample("WorldColor", l);
               }
            }
         }
      }
   }

   private static void putVec4(ByteBuffer buffer2, int i3, float f) {
      buffer2.putFloat((i3 >> 16 & 0xFF) / 255.0F).putFloat((i3 >> 8 & 0xFF) / 255.0F).putFloat((i3 & 0xFF) / 255.0F).putFloat(f);
   }

   public static void close() {
      BLOOM_FRAMEBUFFERS.close();
      if (gpuBuffer != null) {
         gpuBuffer.close();
         gpuBuffer = null;
      }
   }

   public static void reset() {
      doubleValue = -100.0;
      close();
   }

   private static Identifier id(String text) {
      return Identifier.of("larp-client", text);
   }
}
