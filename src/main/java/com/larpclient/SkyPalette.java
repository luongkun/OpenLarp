package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class SkyPalette implements AutoCloseable {
   public static final int INT_VALUE = 160;
   private GpuBuffer gpuBuffer;
   private GpuBuffer gpuBuffer2;
   private GpuBuffer gpuBuffer3;

   public static RenderPipeline pipeline(String text, String... var1) {
      Builder builder2 = RenderPipeline.builder().withUniform("SkyPalette", UniformType.UNIFORM_BUFFER);

      for (String text2 : var1) {
         builder2.withSampler(text2);
      }

      Builder builder3 = builder2.withLocation(Identifier.of("larp-client", "sky/" + text))
         .withVertexShader(Identifier.of("larp-client", text.startsWith("larp/") ? "larp/fullscreen" : "sky/dome"))
         .withFragmentShader(Identifier.of("larp-client", text.startsWith("larp/") ? text : "sky/" + text))
         .withVertexFormat(VertexFormats.POSITION, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .withoutBlend();
      if (text.startsWith("larp/")) {
         builder3.withBlend(BlendFunction.TRANSLUCENT);
      }

      if (!text.startsWith("larp/")) {
         builder3.withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER).withUniform("Projection", UniformType.UNIFORM_BUFFER);
      }

      return builder3.build();
   }

   private void buildCube(boolean flag) {
      if (!flag && this.gpuBuffer == null) {
         ClientLog.info("Sky", "Sky renderer initialized: camera-centered cube, no depth writes");

         try (BufferAllocator bufferAllocator = BufferAllocator.fixedSized(36 * VertexFormats.POSITION.getVertexSize())) {
            BufferBuilder buffer = new BufferBuilder(bufferAllocator, DrawMode.TRIANGLES, VertexFormats.POSITION);
            float[][] fs = new float[][]{
               {-1.0F, -1.0F, -1.0F},
               {1.0F, -1.0F, -1.0F},
               {1.0F, 1.0F, -1.0F},
               {-1.0F, 1.0F, -1.0F},
               {-1.0F, -1.0F, 1.0F},
               {1.0F, -1.0F, 1.0F},
               {1.0F, 1.0F, 1.0F},
               {-1.0F, 1.0F, 1.0F}
            };
            int[][] is = new int[][]{{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {3, 2, 6, 7}, {4, 5, 1, 0}};
            int[] is2 = new int[]{0, 1, 2, 0, 2, 3};

            for (int[] is3 : is) {
               for (int i : is2) {
                  float[] fs2 = fs[is3[i]];
                  buffer.vertex(fs2[0], fs2[1], fs2[2]);
               }
            }

            try (BuiltBuffer builtBuffer = buffer.end()) {
               this.gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp sky cube", 32, builtBuffer.getBuffer());
            }
         }
      }

      if (this.gpuBuffer3 == null) {
         this.gpuBuffer3 = RenderSystem.getDevice().createBuffer(() -> "Larp sky uniforms", 136, 160L);
      }
   }

   public void render(SkyRenderContext skyRenderContext, SkyShaderEffect skyShaderEffect, ByteBuffer buffer2) {
      boolean flag2 = skyShaderEffect.getRenderPipeline().getFragmentShader().getPath().startsWith("larp/");
      this.buildCube(flag2);
      if (flag2 && this.gpuBuffer2 == null) {
         this.buildQuad();
      }

      CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
      commandEncoder.writeToBuffer(this.gpuBuffer3.slice(), buffer2);
      GpuBufferSlice gpuBufferSlice = flag2
         ? null
         : RenderSystem.getDynamicUniforms().write(RenderSystem.getModelViewMatrix(), new Vector4f(1.0F), new Vector3f(), new Matrix4f());

      try (RenderPass renderPass = commandEncoder.createRenderPass(
            () -> "Larp world sky",
            skyRenderContext.framebuffer.getColorAttachmentView(),
            OptionalInt.empty(),
            skyRenderContext.framebuffer.getDepthAttachmentView(),
            OptionalDouble.empty()
         )) {
         renderPass.setPipeline(skyShaderEffect.getRenderPipeline());
         if (!flag2) {
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
         }

         renderPass.setUniform("SkyPalette", this.gpuBuffer3.slice());
         skyShaderEffect.bindTextures(renderPass);
         renderPass.setVertexBuffer(0, flag2 ? this.gpuBuffer2 : this.gpuBuffer);
         renderPass.draw(0, flag2 ? 3 : 36);
      }
   }

   private void buildQuad() {
      try (BufferAllocator bufferAllocator2 = BufferAllocator.fixedSized(3 * VertexFormats.POSITION.getVertexSize())) {
         BufferBuilder buffer3 = new BufferBuilder(bufferAllocator2, DrawMode.TRIANGLES, VertexFormats.POSITION);
         buffer3.vertex(-1.0F, -1.0F, 0.0F);
         buffer3.vertex(3.0F, -1.0F, 0.0F);
         buffer3.vertex(-1.0F, 3.0F, 0.0F);

         try (BuiltBuffer builtBuffer2 = buffer3.end()) {
            this.gpuBuffer2 = RenderSystem.getDevice().createBuffer(() -> "Larp full-screen sky", 32, builtBuffer2.getBuffer());
         }
      }

      ClientLog.info("SkyShader", "Full-screen sky triangle initialized; one fragment per pixel, camera rays independent of native sky transforms");
   }

   @Override
   public void close() {
      if (this.gpuBuffer != null) {
         this.gpuBuffer.close();
         this.gpuBuffer = null;
      }

      if (this.gpuBuffer2 != null) {
         this.gpuBuffer2.close();
         this.gpuBuffer2 = null;
      }

      if (this.gpuBuffer3 != null) {
         this.gpuBuffer3.close();
         this.gpuBuffer3 = null;
      }
   }
}
