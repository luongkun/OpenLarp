package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryStack;

public final class RefractionPostEffect {
   private static final BloomFramebuffers BLOOM_FRAMEBUFFERS = new BloomFramebuffers(BloomFramebuffers.Format.RGBA16_FLOAT);
   private static final Set<String> STRING_SET = new HashSet<>();
   private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder()
      .withLocation(id("localized_refraction"))
      .withVertexShader(id("post/fullscreen"))
      .withFragmentShader(id("post/refraction"))
      .withSampler("Source")
      .withSampler("Mask")
      .withSampler("SceneDepth")
      .withUniform("Refraction", UniformType.UNIFORM_BUFFER)
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   private static GpuBuffer gpuBuffer;
   private static int intValue = -1;
   private static boolean flag;
   private static boolean flag2;
   private static int intValue2;

   public static void reset() {
      if (intValue != BloomQuality.intValue) {
         intValue = BloomQuality.intValue;
         STRING_SET.clear();
         flag2 = false;

         try {
            close();
         } catch (RuntimeException e) {
            flag2 = true;
            ClientLog.error("Refraction", "Generation cleanup failed; base materials retained until resource reload", e);
         }
      }

      flag = false;
      intValue2 = 0;
   }

   public static boolean apply(String text, Runnable task, double d) {
      if (!flag2 && intValue2 < 2 && RenderQuality.isMediumOrHigher() && !(d <= 0.0) && !STRING_SET.contains(text)) {
         GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
         GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
         long l = DebugProfiler.startTimer();

         boolean flag3;
         try {
            GpuTextureView gpuTextureView3 = SceneRenderResources.getGpuTextureView();
            GpuTextureView gpuTextureView4 = SceneRenderResources.sharedDepth();
            if (gpuTextureView3 == null || gpuTextureView4 == null) {
               return false;
            }

            if (gpuBuffer == null) {
               WorldLabelLayout.precompile(RENDER_PIPELINE);
               gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp refraction parameters", 136, 16L);
               ClientLog.info("Refraction", "Localized depth-aware pipeline ready; shared scene samples and mask");
            }

            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            BLOOM_FRAMEBUFFERS.resize(framebuffer.textureWidth, framebuffer.textureHeight, 1, BloomFramebuffers.Target.LOCAL_MASK);
            flag = true;
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.clearColorTexture(BLOOM_FRAMEBUFFERS.simpleFramebuffer.getColorAttachment(), 0);
            RenderSystem.outputColorTextureOverride = BLOOM_FRAMEBUFFERS.simpleFramebuffer.getColorAttachmentView();
            RenderSystem.outputDepthTextureOverride = gpuTextureView4;
            task.run();
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            MemoryStack memoryStack = MemoryStack.stackPush();

            try {
               ByteBuffer buffer = memoryStack.malloc(16);
               buffer.putFloat((float)Math.clamp(d, 0.0, 24.0) / framebuffer.textureWidth)
                  .putFloat((float)Math.clamp(d, 0.0, 24.0) / framebuffer.textureHeight)
                  .putFloat(0.0F)
                  .putFloat(0.0F)
                  .flip();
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

            try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Larp localized refraction " + text, framebuffer.getColorAttachmentView(), OptionalInt.empty())) {
               renderPass.setPipeline(RENDER_PIPELINE);
               renderPass.setUniform("Refraction", gpuBuffer.slice());
               GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
               renderPass.bindTexture("Source", gpuTextureView3, gpuSampler);
               renderPass.bindTexture("Mask", BLOOM_FRAMEBUFFERS.simpleFramebuffer.getColorAttachmentView(), gpuSampler);
               renderPass.bindTexture("SceneDepth", gpuTextureView4, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
               renderPass.draw(0, 3);
            }

            intValue2++;
            SceneRenderResources.markHudDrawn();
            DebugProfiler.addTime("Localized refraction composites", 1L);
            flag3 = true;
         } catch (RuntimeException e2) {
            STRING_SET.add(text);
            ClientLog.error("Refraction", "Owner=" + text + "; mask/composite failed, base material retained until resource reload", e2);
            return false;
         } finally {
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            DebugProfiler.addSample(text + " refraction CPU", l);
         }

         return flag3;
      } else {
         return false;
      }
   }

   public static void reportStats() {
      if (!flag) {
         close();
      }

      DebugProfiler.setCounter("Refraction mask bytes (estimate)", BLOOM_FRAMEBUFFERS.memoryBytes());
      DebugProfiler.setCounter("Refraction quarantined owners", STRING_SET.size());
   }

   public static void close() {
      try {
         BLOOM_FRAMEBUFFERS.close();
      } finally {
         GpuBuffer gpuBuffer2 = gpuBuffer;
         gpuBuffer = null;
         if (gpuBuffer2 != null) {
            gpuBuffer2.close();
         }
      }
   }

   private static Identifier id(String text2) {
      return Identifier.of("larp-client", text2);
   }

   private RefractionPostEffect() {
   }
}
