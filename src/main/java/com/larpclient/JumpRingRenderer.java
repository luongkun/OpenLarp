package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.ScissorState;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.system.MemoryStack;

public final class JumpRingRenderer {
   private static final RenderLayer[][] RENDER_LAYERS = new RenderLayer[7][2];
   private static GpuBuffer x;
   private static int intValue = -1;
   private static int intValue2;
   private static float floatValue;

   public static void setTint(int i) {
      intValue2 = i;
      floatValue = (float)(System.nanoTime() / 1.0E9 % 3600.0);
   }

   public static RenderLayer renderLayer(int i2, boolean flag) {
      if (intValue != BloomQuality.intValue) {
         close();
         intValue = BloomQuality.intValue;

         for (RenderLayer[] renderLayers : RENDER_LAYERS) {
            Arrays.fill(renderLayers, null);
         }
      }

      int i3 = flag ? 1 : 0;
      if (RENDER_LAYERS[i2][i3] == null) {
         Identifier id = Identifier.of("larp-client", "jump/jumpring");
         Builder builder2 = RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
            .withLocation(Identifier.of("larp-client", "jump_" + i2 + "_" + i3))
            .withVertexShader(id)
            .withFragmentShader(id)
            .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, DrawMode.QUADS)
            .withShaderDefine("CLARITY_JUMP")
            .withShaderDefine("JUMP_STYLE", i2)
            .withUniform("JumpParameters", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
            .withCull(false);
         if (flag) {
            builder2.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false);
         } else {
            builder2.withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withDepthWrite(false);
         }

         RenderPipeline renderPipeline = builder2.build();
         WorldLabelLayout.precompile(renderPipeline);
         RENDER_LAYERS[i2][i3] = RenderLayer.of("larp_jump_" + i2 + "_" + i3, RenderSetup.builder(renderPipeline).translucent().build());
      }

      return RENDER_LAYERS[i2][i3];
   }

   public static boolean drawRings(ImmediateMaterialState immediateMaterialState, MeshUploadBuffer.UploadedMesh uploadedMesh) {
      if (!immediateMaterialState.pipeline().getShaderDefines().flags().contains("CLARITY_JUMP")) {
         return false;
      } else {
         CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
         if (x == null) {
            x = RenderSystem.getDevice().createBuffer(() -> "Larp jump parameters", 136, 16L);
         }

         MemoryStack memoryStack = MemoryStack.stackPush();

         try {
            ByteBuffer buffer = memoryStack.malloc(16);
            buffer.putFloat((intValue2 >> 16 & 0xFF) / 255.0F)
               .putFloat((intValue2 >> 8 & 0xFF) / 255.0F)
               .putFloat((intValue2 & 0xFF) / 255.0F)
               .putFloat(floatValue)
               .flip();
            commandEncoder.writeToBuffer(x.slice(), buffer);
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

         Framebuffer framebuffer = immediateMaterialState.outputTarget().getFramebuffer();
         GpuTextureView gpuTextureView2 = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : framebuffer.getColorAttachmentView();
         GpuTextureView gpuTextureView = RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : framebuffer.getDepthAttachmentView();

         try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Larp jump circles", gpuTextureView2, OptionalInt.empty(), gpuTextureView, OptionalDouble.empty())) {
            renderPass.setPipeline(immediateMaterialState.pipeline());
            ScissorState scissorState2 = immediateMaterialState.scissorState();
            if (scissorState2.isEnabled()) {
               renderPass.enableScissor(scissorState2.getX(), scissorState2.getY(), scissorState2.getWidth(), scissorState2.getHeight());
            }

            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("DynamicTransforms", immediateMaterialState.dynamicTransforms());
            renderPass.setUniform("JumpParameters", x.slice());
            renderPass.setVertexBuffer(0, uploadedMesh.vertexBuffer());
            renderPass.setIndexBuffer(uploadedMesh.indexBuffer(), uploadedMesh.indexType());
            renderPass.drawIndexed(uploadedMesh.baseVertex(), uploadedMesh.firstIndex(), uploadedMesh.indexCount(), 1);
         }

         return true;
      }
   }

   public static void close() {
      if (x != null) {
         x.close();
         x = null;
      }
   }

   private JumpRingRenderer() {
   }
}
