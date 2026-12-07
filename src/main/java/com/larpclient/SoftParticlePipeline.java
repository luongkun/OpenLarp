package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ScissorState;
import net.minecraft.client.gl.UniformType;
import org.lwjgl.system.MemoryStack;

public final class SoftParticlePipeline {
   private static GpuBuffer gpuBuffer;
   private static int intValue = -1;
   public static boolean flag = true;
   private static boolean flag2;
   private static boolean flag3;
   private static boolean flag4;

   public static void configure(Builder builder) {
      builder.withShaderDefine("SOFT_PARTICLE").withSampler("SceneDepth").withUniform("ParticleDepth", UniformType.UNIFORM_BUFFER);
   }

   public static boolean isEnabled() {
      return flag2;
   }

   public static void prepare(boolean flag5) {
      flag2 = false;

      try {
         if (intValue != BloomQuality.intValue) {
            close();
            flag4 = false;
            flag3 = false;
            intValue = BloomQuality.intValue;
         }

         if (!flag) {
            close();
            return;
         }

         if (!flag5) {
            close();
            return;
         }

         if (flag3) {
            return;
         }

         if (!flag4) {
            EffectGeometryRenderer.initSoftPipelines();
            flag4 = true;
         }

         if (SceneRenderResources.sharedDepth() == null) {
            return;
         }

         if (gpuBuffer == null) {
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp particle depth parameters", 136, 16L);
         }

         CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
         byte b = 0;
         MemoryStack memoryStack = MemoryStack.stackPush();

         try {
            ByteBuffer buffer = memoryStack.malloc(16);
            buffer.putFloat(b != 0 ? 1.0F : 2.0F).putFloat(b != 0 ? 0.0F : -1.0F).putFloat(0.16F).putFloat(0.0F).flip();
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

         flag2 = true;
         DebugProfiler.setCounter("Soft particle depth consumers", 1L);
      } catch (RuntimeException e2) {
         flag3 = true;

         try {
            close();
         } catch (RuntimeException e) {
            e2.addSuppressed(e);
         }

         ClientLog.error("Particles", "Soft depth unavailable; ordinary sprites retained until resource reload", e2);
      }
   }

   static boolean draw(ImmediateMaterialState immediateMaterialState, MeshUploadBuffer.UploadedMesh uploadedMesh) {
      if (!immediateMaterialState.pipeline().getShaderDefines().flags().contains("SOFT_PARTICLE")) {
         return false;
      } else if (!flag2) {
         EffectGeometryRenderer.softVariant(immediateMaterialState).drawFromBuffer(uploadedMesh);
         return true;
      } else {
         GpuTextureView gpuTextureView = SceneRenderResources.sharedDepth();
         if (gpuTextureView == null) {
            EffectGeometryRenderer.softVariant(immediateMaterialState).drawFromBuffer(uploadedMesh);
            return true;
         } else {
            Framebuffer framebuffer = immediateMaterialState.outputTarget().getFramebuffer();
            GpuTextureView gpuTextureView2 = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : framebuffer.getColorAttachmentView();
            GpuTextureView gpuTextureView3 = RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : framebuffer.getDepthAttachmentView();
            if (gpuTextureView == gpuTextureView3) {
               EffectGeometryRenderer.softVariant(immediateMaterialState).drawFromBuffer(uploadedMesh);
               return true;
            } else {
               try (RenderPass renderPass = RenderSystem.getDevice()
                     .createCommandEncoder()
                     .createRenderPass(() -> "Larp soft particles", gpuTextureView2, OptionalInt.empty(), gpuTextureView3, OptionalDouble.empty())) {
                  renderPass.setPipeline(immediateMaterialState.pipeline());
                  ScissorState scissorState2 = immediateMaterialState.scissorState();
                  if (scissorState2.isEnabled()) {
                     renderPass.enableScissor(scissorState2.getX(), scissorState2.getY(), scissorState2.getWidth(), scissorState2.getHeight());
                  }

                  RenderSystem.bindDefaultUniforms(renderPass);
                  renderPass.setUniform("DynamicTransforms", immediateMaterialState.dynamicTransforms());
                  renderPass.setUniform("ParticleDepth", gpuBuffer.slice());
                  renderPass.bindTexture("SceneDepth", gpuTextureView, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));

                  for (ImmediateMaterialState.Snapshot snapshot : immediateMaterialState.textures()) {
                     renderPass.bindTexture(snapshot.name(), snapshot.textureView(), snapshot.sampler());
                  }

                  renderPass.setVertexBuffer(0, uploadedMesh.vertexBuffer());
                  renderPass.setIndexBuffer(uploadedMesh.indexBuffer(), uploadedMesh.indexType());
                  renderPass.drawIndexed(uploadedMesh.baseVertex(), uploadedMesh.firstIndex(), uploadedMesh.indexCount(), 1);
               } catch (RuntimeException e4) {
                  flag3 = true;

                  try {
                     close();
                  } catch (RuntimeException e3) {
                     e4.addSuppressed(e3);
                  }

                  ClientLog.error("Particles", "Soft particle draw failed; ordinary sprites retained until resource reload", e4);
               }

               return true;
            }
         }
      }
   }

   public static void close() {
      flag2 = false;
      if (gpuBuffer != null) {
         AutoCloseable[] autoCloseables = new AutoCloseable[]{gpuBuffer};
         gpuBuffer = null;
         RuntimeException e5 = null;

         for (AutoCloseable autoCloseable : autoCloseables) {
            if (autoCloseable != null) {
               try {
                  autoCloseable.close();
               } catch (Exception e8) {
                  RuntimeException e6 = (RuntimeException)(e8 instanceof RuntimeException e7 ? e7 : new IllegalStateException(e8));
                  if (e5 == null) {
                     e5 = e6;
                  } else {
                     e5.addSuppressed(e6);
                  }
               }
            }
         }

         if (e5 != null) {
            throw e5;
         }
      }
   }

   private SoftParticlePipeline() {
   }
}
