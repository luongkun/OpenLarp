package com.larpclient;

import com.larpclient.module.SelfVisuals;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryStack;

public final class EntityHaloEffect {
   private static final BloomFramebuffers BLOOM_FRAMEBUFFERS = new BloomFramebuffers();
   private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder()
      .withLocation(id("entity_halo"))
      .withVertexShader(id("post/fullscreen"))
      .withFragmentShader(id("post/entity_halo"))
      .withSampler("Source")
      .withSampler("Mask")
      .withUniform("Halo", UniformType.UNIFORM_BUFFER)
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withBlend(BlendFunction.TRANSLUCENT)
      .withCull(false)
      .build();
   private static EffectDrawBuffers effectDrawBuffers;
   private static GpuBuffer gpuBuffer;
   private static int intValue = -1;
   private static boolean z;

   public static void render(MatrixStack matrices, EntityRenderState entityRenderState) {
      SelfVisuals selfVisuals = SelfVisuals.getSelfVisuals();
      int i = selfVisuals != null && selfVisuals.isActive() && selfVisuals.hasOutline() && selfVisuals.outline.getValue() && entityRenderState != null ? 1 : 0;
      if (i != 0) {
         if (intValue != BloomQuality.intValue) {
            close();
            z = false;
            intValue = BloomQuality.intValue;
         }

         if (!z) {
            GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
            GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;

            try {
               if (effectDrawBuffers == null) {
                  effectDrawBuffers = new EffectDrawBuffers();
               }

               if (gpuBuffer == null) {
                  WorldLabelLayout.precompile(RENDER_PIPELINE);
                  gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp entity halo parameters", 136, 32L);
                  ClientLog.info("SelfVisuals", "Outline pass initialized; full-resolution silhouette edges");
               }

               MinecraftClient client2 = MinecraftClient.getInstance();
               Framebuffer framebuffer2 = client2.getFramebuffer();
               BLOOM_FRAMEBUFFERS.resize(
                  framebuffer2.textureWidth,
                  framebuffer2.textureHeight,
                  2,
                  selfVisuals.outlineBloom.getValue() ? BloomFramebuffers.Target.MASK_AND_BLUR : BloomFramebuffers.Target.MASK
               );
               if (i != 0) {
                  long l = DebugProfiler.startTimer();
                  prepareTargets();
                  CosmeticSubmissionHandler.render(entityRenderState, matrices, effectDrawBuffers, CosmeticSubmissionHandler.Material.MASK, -1, 1.0, true);
                  effectDrawBuffers.flush();
                  copyDepth(gpuTextureView, gpuTextureView2);
                  DebugProfiler.addSample("SelfVisuals outline mask", l);
                  l = DebugProfiler.startTimer();
                  compositeHalo(
                     selfVisuals.outlineColor.getValue(),
                     selfVisuals.outlineThickness.getValue().floatValue(),
                     selfVisuals.outlineOpacity.getValue().floatValue(),
                     selfVisuals.outlineBloom.getValue() ? 0.2F : 0.0F
                  );
                  DebugProfiler.addSample("SelfVisuals outline composite", l);
               }
            } catch (RuntimeException e) {
               z = true;
               ClientLog.error(
                  "SelfVisuals", "EntityMaskRenderer stage=mask/composite framebuffer=entity mask shader=post/entity_halo; disabled until reload", e
               );
               close();
            } finally {
               copyDepth(gpuTextureView, gpuTextureView2);
               if (effectDrawBuffers != null) {
                  effectDrawBuffers.close2();
               }
            }
         }
      }
   }

   private static void copyDepth(GpuTextureView gpuTextureView3, GpuTextureView gpuTextureView4) {
      RenderSystem.outputColorTextureOverride = gpuTextureView3;
      RenderSystem.outputDepthTextureOverride = gpuTextureView4;
   }

   private static void prepareTargets() {
      CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
      commandEncoder.clearColorTexture(BLOOM_FRAMEBUFFERS.simpleFramebuffer.getColorAttachment(), 0);
      BLOOM_FRAMEBUFFERS.simpleFramebuffer.copyDepthFrom(MinecraftClient.getInstance().getFramebuffer());
      RenderSystem.outputColorTextureOverride = BLOOM_FRAMEBUFFERS.simpleFramebuffer.getColorAttachmentView();
      RenderSystem.outputDepthTextureOverride = BLOOM_FRAMEBUFFERS.simpleFramebuffer.getDepthAttachmentView();
   }

   private static void compositeHalo(int i2, float f, float f2, float f3) {
      if (f3 > 0.0F) {
         BloomQuality.runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE2, BLOOM_FRAMEBUFFERS.simpleFramebuffer, BLOOM_FRAMEBUFFERS.simpleFramebuffer2);
         BloomQuality.runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE3, BLOOM_FRAMEBUFFERS.simpleFramebuffer2, BLOOM_FRAMEBUFFERS.y);
      }

      Framebuffer framebuffer3 = MinecraftClient.getInstance().getFramebuffer();
      CommandEncoder commandEncoder2 = RenderSystem.getDevice().createCommandEncoder();
      MemoryStack memoryStack = MemoryStack.stackPush();

      try {
         ByteBuffer buffer = memoryStack.malloc(32);
         buffer.putFloat((i2 >> 16 & 0xFF) / 255.0F).putFloat((i2 >> 8 & 0xFF) / 255.0F).putFloat((i2 & 0xFF) / 255.0F).putFloat(f2);
         buffer.putFloat(f).putFloat(f3).putFloat(1.0F / framebuffer3.textureWidth).putFloat(1.0F / framebuffer3.textureHeight);
         buffer.flip();
         commandEncoder2.writeToBuffer(gpuBuffer.slice(), buffer);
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

      try (RenderPass renderPass = commandEncoder2.createRenderPass(() -> "Larp entity outline and halo", framebuffer3.getColorAttachmentView(), OptionalInt.empty())) {
         renderPass.setPipeline(RENDER_PIPELINE);
         renderPass.setUniform("Halo", gpuBuffer.slice());
         GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
         renderPass.bindTexture("Source", (f3 > 0.0F ? BLOOM_FRAMEBUFFERS.y : BLOOM_FRAMEBUFFERS.simpleFramebuffer).getColorAttachmentView(), gpuSampler);
         renderPass.bindTexture("Mask", BLOOM_FRAMEBUFFERS.simpleFramebuffer.getColorAttachmentView(), gpuSampler);
         renderPass.draw(0, 3);
      }
   }

   public static void close() {
      BLOOM_FRAMEBUFFERS.close();
      if (gpuBuffer != null) {
         gpuBuffer.close();
         gpuBuffer = null;
      }

      if (effectDrawBuffers != null) {
         effectDrawBuffers.close();
         effectDrawBuffers = null;
      }
   }

   private static Identifier id(String text) {
      return Identifier.of("larp-client", text);
   }
}
