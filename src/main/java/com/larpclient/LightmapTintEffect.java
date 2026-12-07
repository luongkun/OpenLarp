package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.util.Identifier;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.lwjgl.system.MemoryStack;

public final class LightmapTintEffect {
   private static RenderPipeline renderPipeline;
   private static RenderPipeline renderPipeline2;
   private static GpuBuffer gpuBuffer;
   private static int intValue = -1;
   private static int intValue2 = -1;

   private LightmapTintEffect() {
   }

   public static RenderPipeline tintPipeline(RenderPipeline renderPipeline3, int i, float f) {
      if (!(f <= 0.0F) && (i & 16777215) != 16777215 && intValue2 != BloomQuality.intValue) {
         try {
            if (intValue != BloomQuality.intValue || renderPipeline == null) {
               close();
               RenderPipeline renderPipeline4 = WorldLabelLayout.copyBuilder(renderPipeline3)
                  .withLocation(Identifier.of("larp-client", "lightmap_tint"))
                  .withFragmentShader(Identifier.of("larp-client", "post/lightmap_tint"))
                  .withUniform("LarpLightTint", UniformType.UNIFORM_BUFFER)
                  .build();
               WorldLabelLayout.precompile(renderPipeline4);
               gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp complete lightmap tint", 136, 16L);
               renderPipeline = renderPipeline4;
               renderPipeline2 = renderPipeline3;
               intValue = BloomQuality.intValue;
               ClientLog.debug("WorldColor", "Native lightmap tint ready; sky, block, ambient and night vision");
            }

            Vector3fc vector3fc = tint(new Vector3f(1.0F), i, f);
            MemoryStack memoryStack = MemoryStack.stackPush();

            try {
               ByteBuffer buffer = memoryStack.malloc(16);
               buffer.putFloat(vector3fc.x()).putFloat(vector3fc.y()).putFloat(vector3fc.z()).putFloat(0.0F).flip();
               RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer.slice(), buffer);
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

            return renderPipeline;
         } catch (RuntimeException e) {
            fail("prepare", e);
            return renderPipeline3;
         }
      } else {
         return renderPipeline3;
      }
   }

   public static void bindUniforms(RenderPass renderPass, RenderPipeline renderPipeline5) {
      if (renderPipeline5 == renderPipeline && gpuBuffer != null) {
         try {
            renderPass.setUniform("LarpLightTint", gpuBuffer.slice());
         } catch (RuntimeException e2) {
            RenderPipeline renderPipeline6 = renderPipeline2;
            fail("uniform binding", e2);
            if (renderPipeline6 != null) {
               renderPass.setPipeline(renderPipeline6);
            }
         }
      }
   }

   private static void fail(String text, RuntimeException e3) {
      intValue2 = BloomQuality.intValue;

      try {
         close();
      } catch (RuntimeException e4) {
         e3.addSuppressed(e4);
      }

      ClientLog.error("WorldColor", "Lightmap stage=" + text + "; restored native lighting, retained settings; retry after resource reload", e3);
   }

   public static void close() {
      renderPipeline2 = null;
      renderPipeline = null;
      GpuBuffer gpuBuffer2 = gpuBuffer;
      gpuBuffer = null;
      if (gpuBuffer2 != null) {
         gpuBuffer2.close();
      }
   }

   public static Vector3fc tint(Vector3fc vector3fc2, int i2, float f2) {
      if (!(f2 <= 0.0F) && (i2 & 16777215) != 16777215) {
         float f3 = Math.clamp(f2, 0.0F, 1.0F);
         float f4 = 1.0F + ((i2 >>> 16 & 0xFF) / 255.0F - 1.0F) * f3;
         float f5 = 1.0F + ((i2 >>> 8 & 0xFF) / 255.0F - 1.0F) * f3;
         float f6 = 1.0F + ((i2 & 0xFF) / 255.0F - 1.0F) * f3;
         return scale(vector3fc2, f4, f5, f6);
      } else {
         return vector3fc2;
      }
   }

   private static Vector3fc scale(Vector3fc vector3fc3, float f7, float f8, float f9) {
      return new Vector3f(vector3fc3.x() * f7, vector3fc3.y() * f8, vector3fc3.z() * f9);
   }
}
