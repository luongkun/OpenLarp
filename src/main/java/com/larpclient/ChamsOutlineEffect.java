package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryStack;

public final class ChamsOutlineEffect implements AutoCloseable {
   private static final int INT_VALUE = 0;
   private static final double DOUBLE_VALUE = 1.0;
   private static final RenderPipeline RENDER_PIPELINE = createPipeline("chams_edge", false);
   private static final RenderPipeline RENDER_PIPELINE2 = getRenderPipeline();
   private static final RenderPipeline RENDER_PIPELINE3 = createPipeline("chams_blur", false);
   private static final RenderPipeline RENDER_PIPELINE4 = createPipeline("chams_composite", true);
   private static final RenderPipeline RENDER_PIPELINE5 = RenderPipeline.builder()
      .withLocation(id("chams_hand_mask"))
      .withVertexShader(id("post/fullscreen"))
      .withFragmentShader(id("post/chams_hand_mask"))
      .withSampler("Before")
      .withSampler("After")
      .withSampler("HandDepth")
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   private final String text;
   private final BloomFramebuffers bloomFramebuffers = new BloomFramebuffers();
   private SimpleFramebuffer simpleFramebuffer;
   private GpuBuffer gpuBuffer;
   private EffectDrawBuffers effectDrawBuffers;
   private int intValue = -1;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private boolean flag4;
   private boolean flag5;
   private boolean flag6;

   public ChamsOutlineEffect(String text2) {
      this.text = text2;
   }

   private static RenderPipeline getRenderPipeline() {
      return RenderPipeline.builder()
         .withLocation(id("chams_entity_mask"))
         .withVertexShader(id("post/fullscreen"))
         .withFragmentShader(id("post/chams_entity_mask"))
         .withSampler("Source")
         .withSampler("ModelDepth")
         .withSampler("SceneDepth")
         .withUniform("ChamsParameters", UniformType.UNIFORM_BUFFER)
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withoutBlend()
         .withCull(false)
         .build();
   }

   private static RenderPipeline createPipeline(String text3, boolean flag7) {
      Builder builder2 = RenderPipeline.builder().withSampler("Source").withUniform("ChamsParameters", UniformType.UNIFORM_BUFFER);
      if (flag7) {
         builder2.withSampler("Glow");
      }

      if (flag7) {
         builder2.withBlend(BlendFunction.TRANSLUCENT);
      } else {
         builder2.withoutBlend();
      }

      return builder2.withLocation(id(text3))
         .withVertexShader(id("post/fullscreen"))
         .withFragmentShader(id("post/" + text3))
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build();
   }

   private boolean warnUnavailable() {
      int i = RenderSystem.outputColorTextureOverride == null && RenderSystem.outputDepthTextureOverride == null ? 1 : 0;
      if (i == 0 && !this.flag2) {
         this.flag2 = true;
         ClientLog.warn(this.text, "Gradient capture skipped while another renderer owns the output attachments");
      }

      return i != 0;
   }

   private boolean ensureResources() {
      if (this.intValue != BloomQuality.intValue) {
         this.close();
         this.intValue = BloomQuality.intValue;
         this.flag = false;
      }

      if (!this.flag && this.warnUnavailable()) {
         try {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (this.simpleFramebuffer != null
               && (this.simpleFramebuffer.textureWidth != framebuffer.textureWidth || this.simpleFramebuffer.textureHeight != framebuffer.textureHeight)) {
               this.close();
            }

            if (this.simpleFramebuffer == null) {
               WorldLabelLayout.precompile(RENDER_PIPELINE);
               WorldLabelLayout.precompile(RENDER_PIPELINE2);
               WorldLabelLayout.precompile(RENDER_PIPELINE3);
               WorldLabelLayout.precompile(RENDER_PIPELINE4);
               this.bloomFramebuffers.resize(framebuffer.textureWidth, framebuffer.textureHeight, 1, BloomFramebuffers.Target.MASK_AND_BLUR);
               this.simpleFramebuffer = new SimpleFramebuffer("Larp " + this.text + " gradient", framebuffer.textureWidth, framebuffer.textureHeight, false);
               this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp " + this.text + " gradient parameters", 136, 80L);
               ClientLog.info(this.text, "Gradient pass initialized {}x{}; four full-resolution targets", framebuffer.textureWidth, framebuffer.textureHeight);
            }

            return true;
         } catch (RuntimeException e) {
            this.fail("allocate/check", e);
            return false;
         }
      } else {
         return false;
      }
   }

   public void renderEntities(List<ChamsOutlineEffect.StateColor> list, MatrixStack matrices, GradientOutlineSettings.Snapshot snapshot, boolean flag8) {
      if (list.isEmpty()) {
         this.close();
      } else if (this.ensureResources()) {
         GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
         GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;

         try {
            this.flag5 = true;
            this.flag6 = flag8;
            if (SceneRenderResources.sharedDepth() == null) {
               throw new IllegalStateException("scene-depth capture unavailable");
            }

            if (this.effectDrawBuffers == null) {
               this.effectDrawBuffers = new EffectDrawBuffers();
            }

            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder.clearColorTexture(this.bloomFramebuffers.simpleFramebuffer.getColorAttachment(), 0);
            commandEncoder.clearDepthTexture(this.bloomFramebuffers.simpleFramebuffer.getDepthAttachment(), 1.0);
            RenderSystem.outputColorTextureOverride = this.bloomFramebuffers.simpleFramebuffer.getColorAttachmentView();
            RenderSystem.outputDepthTextureOverride = this.bloomFramebuffers.simpleFramebuffer.getDepthAttachmentView();

            try {
               for (ChamsOutlineEffect.StateColor stateColor : list) {
                  CosmeticSubmissionHandler.renderWithBloom(
                     stateColor.state, matrices, this.effectDrawBuffers, CosmeticSubmissionHandler.Material.CHAMS_SURFACE, stateColor.color, 1.0, false, false
                  );
               }

               this.effectDrawBuffers.flush();
            } finally {
               RenderSystem.outputColorTextureOverride = gpuTextureView;
               RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            }

            this.compositeHand(snapshot);
         } catch (RuntimeException e2) {
            this.fail("entity mask/composite", e2);
         } finally {
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
            if (this.effectDrawBuffers != null) {
               this.effectDrawBuffers.close2();
            }

            this.flag5 = false;
         }
      }
   }

   public boolean prepareHand() {
      this.flag3 = false;
      if (!this.ensureResources()) {
         return false;
      } else {
         try {
            if (!this.flag4) {
               WorldLabelLayout.precompile(RENDER_PIPELINE5);
               this.flag4 = true;
            }

            BloomQuality.runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE4, MinecraftClient.getInstance().getFramebuffer(), this.simpleFramebuffer);
            this.flag3 = true;
            return true;
         } catch (RuntimeException e3) {
            this.fail("hand scene capture", e3);
            return false;
         }
      }
   }

   public void renderHand(GradientOutlineSettings.Snapshot snapshot2) {
      Framebuffer framebuffer2 = this.getFramebuffer();
      if (framebuffer2 != null) {
         try {
            this.compositeHand(snapshot2);
         } catch (RuntimeException e4) {
            this.fail("hand mask/composite", e4);
         }
      }
   }

   public void composite(List<ChamsOutlineEffect.Snapshot> list2) {
      Framebuffer framebuffer3 = this.getFramebuffer();
      if (framebuffer3 != null) {
         long l = DebugProfiler.startTimer();

         try {
            for (ChamsOutlineEffect.Snapshot snapshot3 : list2) {
               this.runPass(RENDER_PIPELINE, this.bloomFramebuffers.simpleFramebuffer, this.simpleFramebuffer, snapshot3.frame(), 0.0F, 0.0F, snapshot3);
               this.runPass(RENDER_PIPELINE4, this.simpleFramebuffer, framebuffer3, snapshot3.frame(), 0.0F, 0.0F, snapshot3);
            }

            SceneRenderResources.markHudDrawn();
         } catch (RuntimeException e5) {
            this.fail("hand region composite", e5);
         } finally {
            DebugProfiler.addSample(this.text + " gradient post", l);
         }
      }
   }

   private Framebuffer getFramebuffer() {
      if (!this.flag3) {
         return null;
      } else {
         this.flag3 = false;
         if (!this.warnUnavailable()) {
            this.close();
            return null;
         } else {
            try {
               Framebuffer framebuffer4 = MinecraftClient.getInstance().getFramebuffer();
               if (framebuffer4.textureWidth == this.simpleFramebuffer.textureWidth && framebuffer4.textureHeight == this.simpleFramebuffer.textureHeight) {
                  CommandEncoder commandEncoder2 = RenderSystem.getDevice().createCommandEncoder();

                  try (RenderPass renderPass = commandEncoder2.createRenderPass(
                        () -> "Larp " + this.text + " silhouette", this.bloomFramebuffers.simpleFramebuffer.getColorAttachmentView(), OptionalInt.empty()
                     )) {
                     renderPass.setPipeline(RENDER_PIPELINE5);
                     GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
                     renderPass.bindTexture("Before", this.simpleFramebuffer.getColorAttachmentView(), gpuSampler);
                     renderPass.bindTexture("After", framebuffer4.getColorAttachmentView(), gpuSampler);
                     renderPass.bindTexture("HandDepth", framebuffer4.getDepthAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
                     renderPass.draw(0, 3);
                  }

                  return framebuffer4;
               } else {
                  this.close();
                  return null;
               }
            } catch (RuntimeException e6) {
               this.fail("hand mask", e6);
               return null;
            }
         }
      }
   }

   private void compositeHand(GradientOutlineSettings.Snapshot snapshot4) {
      long l2 = DebugProfiler.startTimer();

      try {
         if (this.flag5) {
            this.runPassDefault(RENDER_PIPELINE2, this.bloomFramebuffers.simpleFramebuffer, this.bloomFramebuffers.simpleFramebuffer2, snapshot4, 0.0F, 0.0F);
         }

         this.runPassDefault(
            RENDER_PIPELINE,
            this.flag5 ? this.bloomFramebuffers.simpleFramebuffer2 : this.bloomFramebuffers.simpleFramebuffer,
            this.simpleFramebuffer,
            snapshot4,
            0.0F,
            0.0F
         );
         if (snapshot4.glowing()) {
            this.runPassDefault(RENDER_PIPELINE3, this.simpleFramebuffer, this.bloomFramebuffers.simpleFramebuffer2, snapshot4, 1.0F, 0.0F);
            this.runPassDefault(RENDER_PIPELINE3, this.bloomFramebuffers.simpleFramebuffer2, this.bloomFramebuffers.y, snapshot4, 0.0F, 1.0F);
         }

         this.runPassDefault(RENDER_PIPELINE4, this.simpleFramebuffer, MinecraftClient.getInstance().getFramebuffer(), snapshot4, 0.0F, 0.0F);
         SceneRenderResources.markHudDrawn();
      } finally {
         DebugProfiler.addSample(this.text + " gradient post", l2);
      }
   }

   private void runPassDefault(RenderPipeline renderPipeline, Framebuffer framebuffer5, Framebuffer framebuffer6, GradientOutlineSettings.Snapshot snapshot5, float f, float f2) {
      this.runPass(renderPipeline, framebuffer5, framebuffer6, snapshot5, f, f2, null);
   }

   private void runPass(
      RenderPipeline renderPipeline2, Framebuffer framebuffer7, Framebuffer framebuffer8, GradientOutlineSettings.Snapshot snapshot6, float f3, float f4, ChamsOutlineEffect.Snapshot snapshot7
   ) {
      CommandEncoder commandEncoder3 = RenderSystem.getDevice().createCommandEncoder();
      MemoryStack memoryStack = MemoryStack.stackPush();

      try {
         ByteBuffer buffer = memoryStack.malloc(80);
         buffer.putFloat(snapshot6.lineWidth()).putFloat(snapshot6.scale()).putFloat(snapshot6.fill()).putFloat(snapshot6.outline());
         buffer.putFloat(snapshot6.entityColor() ? 1.0F : 0.0F).putFloat(snapshot6.phase()).putFloat(snapshot6.radius()).putFloat(snapshot6.glowing() ? snapshot6.intensity() : 0.0F);
         putColor(buffer, snapshot6.color1());
         putColor(buffer, snapshot6.color2());
         buffer.putFloat(f3).putFloat(f4).putFloat(this.flag6 ? 1.0F : 0.0F).putFloat(0.0F).flip();
         commandEncoder3.writeToBuffer(this.gpuBuffer.slice(), buffer);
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

      try (RenderPass renderPass2 = commandEncoder3.createRenderPass(() -> "Larp " + this.text + " " + renderPipeline2.getLocation(), framebuffer8.getColorAttachmentView(), OptionalInt.empty())) {
         renderPass2.setPipeline(renderPipeline2);
         if (snapshot7 != null) {
            int i5 = Math.clamp((long)snapshot7.x(), 0, framebuffer8.textureWidth);
            int i2 = Math.clamp((long)snapshot7.y(), 0, framebuffer8.textureHeight);
            int i3 = Math.clamp((long)(snapshot7.x() + snapshot7.width()), i5, framebuffer8.textureWidth);
            int i4 = Math.clamp((long)(snapshot7.y() + snapshot7.height()), i2, framebuffer8.textureHeight);
            renderPass2.enableScissor(i5, framebuffer8.textureHeight - i4, i3 - i5, i4 - i2);
         }

         renderPass2.setUniform("ChamsParameters", this.gpuBuffer.slice());
         GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
         renderPass2.bindTexture("Source", framebuffer7.getColorAttachmentView(), gpuSampler2);
         if (renderPipeline2 == RENDER_PIPELINE2) {
            GpuSampler gpuSampler3 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
            renderPass2.bindTexture("Source", framebuffer7.getColorAttachmentView(), gpuSampler3);
            renderPass2.bindTexture("ModelDepth", this.bloomFramebuffers.simpleFramebuffer.getDepthAttachmentView(), gpuSampler3);
            renderPass2.bindTexture("SceneDepth", SceneRenderResources.sharedDepth(), gpuSampler3);
         }

         if (renderPipeline2 == RENDER_PIPELINE4) {
            renderPass2.bindTexture("Glow", (snapshot6.glowing() ? this.bloomFramebuffers.y : this.simpleFramebuffer).getColorAttachmentView(), gpuSampler2);
         }

         renderPass2.draw(0, 3);
         DebugProfiler.addTime(this.text + " fullscreen draws", 1L);
      }
   }

   private static void putColor(ByteBuffer buffer2, int i6) {
      buffer2.putFloat((i6 >> 16 & 0xFF) / 255.0F).putFloat((i6 >> 8 & 0xFF) / 255.0F).putFloat((i6 & 0xFF) / 255.0F).putFloat((i6 >>> 24) / 255.0F);
   }

   private void fail(String text4, RuntimeException e7) {
      this.flag = true;
      this.close();
      ClientLog.error(this.text, "stage=" + text4 + "; gradient pass disabled until resource reload; ordinary models retained", e7);
   }

   @Override
   public void close() {
      this.flag3 = false;
      this.flag4 = false;
      SimpleFramebuffer simpleFramebuffer3 = this.simpleFramebuffer;
      this.simpleFramebuffer = null;
      GpuBuffer gpuBuffer2 = this.gpuBuffer;
      this.gpuBuffer = null;
      EffectDrawBuffers effectDrawBuffers2 = this.effectDrawBuffers;
      this.effectDrawBuffers = null;
      RuntimeException e8 = null;

      for (Runnable task : new Runnable[]{this.bloomFramebuffers::close, () -> {
         if (simpleFramebuffer3 != null) {
            simpleFramebuffer3.delete();
         }
      }, () -> {
         if (gpuBuffer2 != null) {
            gpuBuffer2.close();
         }
      }, () -> {
         if (effectDrawBuffers2 != null) {
            effectDrawBuffers2.close();
         }
      }}) {
         try {
            task.run();
         } catch (RuntimeException e9) {
            if (e8 == null) {
               e8 = e9;
            } else {
               e8.addSuppressed(e9);
            }
         }
      }

      if (e8 != null) {
         ClientLog.error(this.text, "stage=cleanup; all gradient resource releases attempted", e8);
      }
   }

   private static Identifier id(String text5) {
      return Identifier.of("larp-client", text5);
   }

   public record Snapshot(int x, int y, int width, int height, GradientOutlineSettings.Snapshot frame) {
   }

   public record StateColor(EntityRenderState state, int color) {
   }
}
