package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

public final class DropletSurfaceRenderer {
   private static final int INT_VALUE = 512;
   private static final int INT_VALUE2 = 8240;
   private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder()
      .withLocation(id("pipeline/temple/droplet_surface"))
      .withVertexShader(id("temple/droplet_surface"))
      .withFragmentShader(id("temple/droplet_surface"))
      .withUniform("LarpMaterial", UniformType.UNIFORM_BUFFER)
      .withUniform("DropletBatch", UniformType.UNIFORM_BUFFER)
      .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
      .withDepthWrite(true)
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .withCull(false)
      .build();
   private static final RenderPipeline RENDER_PIPELINE2 = RenderPipeline.builder()
      .withLocation(id("pipeline/temple/droplet_composite"))
      .withVertexShader(id("post/fullscreen"))
      .withFragmentShader(id("temple/droplet_composite"))
      .withUniform("LarpMaterial", UniformType.UNIFORM_BUFFER)
      .withSampler("SceneColor")
      .withSampler("SceneDepth")
      .withSampler("DropletMask")
      .withSampler("DropletDepth")
      .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
      .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
      .withDepthWrite(false)
      .withCull(false)
      .build();
   private static SimpleFramebuffer simpleFramebuffer;
   private static GpuBuffer gpuBuffer;

   public static void render() {
      if (VolumetricWaterEngine.getRevision() != 0 && WetReflectionEffect.isPassReady()) {
         WorldRenderState worldRenderState = WetReflectionEffect.getWorldRenderState();
         if (worldRenderState != null) {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            if (simpleFramebuffer == null || simpleFramebuffer.textureWidth != framebuffer.textureWidth || simpleFramebuffer.textureHeight != framebuffer.textureHeight) {
               close();
               simpleFramebuffer = new SimpleFramebuffer("Larp volumetric water surface", framebuffer.textureWidth, framebuffer.textureHeight, true);
            }

            if (gpuBuffer == null) {
               WorldLabelLayout.precompile(RENDER_PIPELINE);
               WorldLabelLayout.precompile(RENDER_PIPELINE2);
               gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp volumetric droplet batch", 136, 8240L);
               ClientLog.info("TerrainMaterials", "Volumetric surface ready; {} droplets maximum, {} per draw", 4096, 512);
            }

            WetReflectionEffect.captureScene();
            GpuDevice gpuDevice = RenderSystem.getDevice();
            CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();
            commandEncoder.clearColorAndDepthTextures(simpleFramebuffer.getColorAttachment(), 0, simpleFramebuffer.getDepthAttachment(), 1.0);
            commandEncoder.copyTextureToTexture(framebuffer.getDepthAttachment(), simpleFramebuffer.getDepthAttachment(), 0, 0, 0, 0, 0, framebuffer.textureWidth, framebuffer.textureHeight);
            CameraRenderState cameraRenderState2 = worldRenderState.cameraRenderState;
            Matrix4f matrix = new Matrix4f(RenderCamera.getView()).invert();
            Vector3f vec = matrix.transformDirection(new Vector3f(1.0F, 0.0F, 0.0F));
            Vector3f vec2 = matrix.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F));
            float f = RenderClock.getTickDelta();

            for (short s = 0; s < VolumetricWaterEngine.getRevision(); s = (short)(s + 512)) {
               int i = Math.min(512, VolumetricWaterEngine.getRevision() - s);
               MemoryStack memoryStack = MemoryStack.stackPush();

               try {
                  ByteBuffer buffer = memoryStack.calloc(8240);

                  for (int i2 = 0; i2 < i; i2++) {
                     int i3 = s + i2;
                     buffer.putFloat((float)(VolumetricWaterEngine.heightAt(i3, f) - cameraRenderState2.pos.x))
                        .putFloat((float)(VolumetricWaterEngine.velocityX(i3, f) - cameraRenderState2.pos.y))
                        .putFloat((float)(VolumetricWaterEngine.velocityZ(i3, f) - cameraRenderState2.pos.z))
                        .putFloat((float)VolumetricWaterEngine.cellSize());
                  }

                  buffer.position(8192);
                  buffer.putFloat(vec.x).putFloat(vec.y).putFloat(vec.z).putFloat(0.0F);
                  buffer.putFloat(vec2.x).putFloat(vec2.y).putFloat(vec2.z).putFloat(0.0F);
                  buffer.putFloat(framebuffer.textureWidth).putFloat(framebuffer.textureHeight).putFloat(0.0F).putFloat(0.0F);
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

               try (RenderPass renderPass2 = commandEncoder.createRenderPass(
                     () -> "Larp volumetric surface",
                     simpleFramebuffer.getColorAttachmentView(),
                     OptionalInt.empty(),
                     simpleFramebuffer.getDepthAttachmentView(),
                     OptionalDouble.empty()
                  )) {
                  renderPass2.setPipeline(RENDER_PIPELINE);
                  renderPass2.setUniform("LarpMaterial", WetReflectionEffect.getGpuBuffer().slice());
                  renderPass2.setUniform("DropletBatch", gpuBuffer.slice());
                  renderPass2.draw(0, 6 * i);
               }
            }

            try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Larp volumetric water composite", framebuffer.getColorAttachmentView(), OptionalInt.empty())) {
               renderPass.setPipeline(RENDER_PIPELINE2);
               renderPass.setUniform("LarpMaterial", WetReflectionEffect.getGpuBuffer().slice());
               GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
               GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
               renderPass.bindTexture("SceneColor", WetReflectionEffect.sceneColor(), gpuSampler);
               renderPass.bindTexture("SceneDepth", WetReflectionEffect.getGpuTextureView(), gpuSampler2);
               renderPass.bindTexture("DropletMask", simpleFramebuffer.getColorAttachmentView(), gpuSampler2);
               renderPass.bindTexture("DropletDepth", simpleFramebuffer.getDepthAttachmentView(), gpuSampler2);
               renderPass.draw(0, 3);
            }
         }
      }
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
   }

   private static Identifier id(String text) {
      return Identifier.of("larp-client", text);
   }

   private DropletSurfaceRenderer() {
   }
}
