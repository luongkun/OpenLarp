package com.larpclient;

import com.larpclient.module.MotionBlur;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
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
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

public final class MotionBlurEffect {
   static final float FLOAT_VALUE = 0.033333335F;
   static final float x = 0.1F;
   static final float FLOAT_VALUE2 = 0.03F;
   static final float FLOAT_VALUE3 = 60.0F;
   private static final RenderPipeline RENDER_PIPELINE = createPipeline("motion_blur", "motion_blur", true, true, false);
   private static final RenderPipeline RENDER_PIPELINE2 = createPipeline("motion_accumulate", "motion_accumulate", true, true, true);
   private static final RenderPipeline RENDER_PIPELINE3 = createPipeline("motion_present", "motion_present", false, false, false);
   private static final BloomFramebuffers BLOOM_FRAMEBUFFERS = new BloomFramebuffers();
   private static final BloomFramebuffers BLOOM_FRAMEBUFFERS2 = new BloomFramebuffers(BloomFramebuffers.Format.RGBA16_FLOAT);
   private static GpuBuffer gpuBuffer;
   private static int intValue = -1;
   private static int intValue2;
   private static int intValue3;
   private static int intValue4;
   private static boolean flag;
   private static boolean flag2;
   private static boolean flag3;
   private static long longValue;
   private static float floatValue;
   private static float floatValue2;
   private static float floatValue3;
   private static float floatValue4;

   public static void render() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      MotionBlur motionBlur = MotionBlur.getMotionBlur();
      if (client2.world != null && motionBlur != null && motionBlur.isRuntimeActive()) {
         if (intValue != BloomQuality.intValue) {
            close();
            flag = false;
            intValue = BloomQuality.intValue;
         }

         if (!flag) {
            Camera camera = client2.gameRenderer.getCamera();
            long l = System.nanoTime();
            float f = flag3 ? (float)(l - longValue) / 1.0E9F : 0.0F;
            float f2 = camera.getYaw();
            float f3 = camera.getPitch();
            int i = System.identityHashCode(client2.world) * 31 + System.identityHashCode(camera.getFocusedEntity());
            float f4 = MathHelper.wrapDegrees(f2 - floatValue);
            float f5 = f3 - floatValue2;
            if (flag3 && i == intValue4 && !(f <= 0.0F) && !(f > 0.25F) && !(Math.abs(f4) > 60.0F) && !(Math.abs(f5) > 60.0F)) {
               floatValue3 = smooth(floatValue3, f4 / f, f);
               floatValue4 = smooth(floatValue4, f5 / f, f);
            } else {
               floatValue4 = 0.0F;
               floatValue3 = 0.0F;
               flag2 = false;
            }

            flag3 = true;
            intValue4 = i;
            longValue = l;
            floatValue = f2;
            floatValue2 = f3;
            float f6 = motionBlur.strength.getValue().floatValue();
            boolean flag4 = motionBlur.mode.getValue().equals("Classic");
            float f7 = f6 * 0.033333335F;
            if (flag4) {
               BLOOM_FRAMEBUFFERS.close();
               flag2 = flag2 & BLOOM_FRAMEBUFFERS2.simpleFramebuffer2 != null;
            } else {
               BLOOM_FRAMEBUFFERS2.close();
               flag2 = false;
               if (Math.max(Math.abs(floatValue3), Math.abs(floatValue4)) * f7 < 0.02F) {
                  return;
               }
            }

            long l2 = DebugProfiler.startTimer();
            String text = "resources";

            try {
               if (gpuBuffer == null) {
                  for (RenderPipeline renderPipeline : new RenderPipeline[]{RENDER_PIPELINE, RENDER_PIPELINE2, RENDER_PIPELINE3}) {
                     WorldLabelLayout.precompile(renderPipeline);
                  }

                  gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp MotionBlur parameters", 136, 96L);
                  ClientLog.info("MotionBlur", "Motion blur shaders loaded");
               }

               Framebuffer framebuffer2 = client2.getFramebuffer();
               CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
               float f8 = (float)Math.tan(Math.toRadians(RenderCamera.getZ()) / 2.0);
               MemoryStack memoryStack = MemoryStack.stackPush();

               try {
                  ByteBuffer buffer = memoryStack.malloc(96);
                  deltaRotation(f2, f3, f2 - floatValue3 * f7, f3 - floatValue4 * f7).get(buffer);
                  buffer.position(64);
                  buffer.putFloat(f8 * framebuffer2.textureWidth / Math.max(1, framebuffer2.textureHeight))
                     .putFloat(f8)
                     .putFloat(motionBlur.maxLength.getValue().floatValue() / 100.0F)
                     .putFloat(sampleCount(motionBlur.quality.getValue()));
                  buffer.putFloat(1.0F / framebuffer2.textureWidth)
                     .putFloat(1.0F / framebuffer2.textureHeight)
                     .putFloat(flag2 ? decay(f, f6) : 0.0F)
                     .putFloat(flag2 ? 0.0F : 1.0F);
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

               GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
               GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
               if (flag4) {
                  text = "accumulate";
                  if (framebuffer2.textureWidth != intValue2 || framebuffer2.textureHeight != intValue3) {
                     flag2 = false;
                  }

                  BLOOM_FRAMEBUFFERS2.resize(framebuffer2.textureWidth, framebuffer2.textureHeight, 1, BloomFramebuffers.Target.BLUR);
                  intValue2 = framebuffer2.textureWidth;
                  intValue3 = framebuffer2.textureHeight;

                  try (RenderPass renderPass = commandEncoder.createRenderPass(
                        () -> "Larp MotionBlur accumulate", BLOOM_FRAMEBUFFERS2.y.getColorAttachmentView(), OptionalInt.empty()
                     )) {
                     renderPass.setPipeline(RENDER_PIPELINE2);
                     renderPass.setUniform("MotionBlur", gpuBuffer.slice());
                     renderPass.bindTexture("Source", framebuffer2.getColorAttachmentView(), gpuSampler2);
                     renderPass.bindTexture("History", BLOOM_FRAMEBUFFERS2.simpleFramebuffer2.getColorAttachmentView(), gpuSampler2);
                     renderPass.bindTexture("Depth", framebuffer2.getDepthAttachmentView(), gpuSampler2);
                     renderPass.draw(0, 3);
                  }

                  SimpleFramebuffer simpleFramebuffer = BLOOM_FRAMEBUFFERS2.y;
                  BLOOM_FRAMEBUFFERS2.y = BLOOM_FRAMEBUFFERS2.simpleFramebuffer2;
                  BLOOM_FRAMEBUFFERS2.simpleFramebuffer2 = simpleFramebuffer;
                  flag2 = true;
                  text = "present";

                  try (RenderPass renderPass2 = commandEncoder.createRenderPass(() -> "Larp MotionBlur present", framebuffer2.getColorAttachmentView(), OptionalInt.empty())) {
                     renderPass2.setPipeline(RENDER_PIPELINE3);
                     renderPass2.bindTexture("History", simpleFramebuffer.getColorAttachmentView(), gpuSampler2);
                     renderPass2.bindTexture("Depth", framebuffer2.getDepthAttachmentView(), gpuSampler2);
                     renderPass2.draw(0, 3);
                  }
               } else {
                  text = "streak";
                  BLOOM_FRAMEBUFFERS.resize(framebuffer2.textureWidth, framebuffer2.textureHeight, 1, BloomFramebuffers.Target.COLOR);
                  BloomQuality.runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE4, framebuffer2, BLOOM_FRAMEBUFFERS.simpleFramebuffer2);

                  try (RenderPass renderPass3 = commandEncoder.createRenderPass(() -> "Larp MotionBlur streaks", framebuffer2.getColorAttachmentView(), OptionalInt.empty())) {
                     renderPass3.setPipeline(RENDER_PIPELINE);
                     renderPass3.setUniform("MotionBlur", gpuBuffer.slice());
                     renderPass3.bindTexture("Source", BLOOM_FRAMEBUFFERS.simpleFramebuffer2.getColorAttachmentView(), gpuSampler);
                     renderPass3.bindTexture("Depth", framebuffer2.getDepthAttachmentView(), gpuSampler2);
                     renderPass3.draw(0, 3);
                  }
               }
            } catch (RuntimeException e2) {
               flag = true;

               try {
                  close();
               } catch (RuntimeException e) {
                  e2.addSuppressed(e);
               }

               ClientLog.error(
                  "MotionBlur",
                  "MotionBlurRenderer stage=" + text + " mode=" + motionBlur.mode.getValue() + " framebuffer=scene; disabled until resource reload",
                  e2
               );
            } finally {
               DebugProfiler.addSample("MotionBlur", l2);
            }
         }
      } else {
         reset();
      }
   }

   static float smooth(float f9, float f10, float f11) {
      return f9 + (f10 - f9) * (1.0F - (float)Math.exp(-f11 / 0.03F));
   }

   static float decay(float f12, float f13) {
      return (float)Math.exp(-f12 / (f13 * 0.1F));
   }

   static int sampleCount(String text2) {
      return switch (text2) {
         case "Low" -> 8;
         case "High" -> 20;
         default -> 12;
      };
   }

   static Matrix4f deltaRotation(float f14, float f15, float f16, float f17) {
      return rotation(f16, f17).mul(rotation(f14, f15).transpose());
   }

   private static Matrix4f rotation(float f18, float f19) {
      return new Matrix4f().rotateX((float)Math.toRadians(f19)).rotateY((float)Math.toRadians(f18) + (float) Math.PI);
   }

   private static void reset() {
      flag2 = false;
      flag3 = false;
      floatValue4 = 0.0F;
      floatValue3 = 0.0F;
   }

   public static void close() {
      reset();

      try {
         BLOOM_FRAMEBUFFERS.close();
         BLOOM_FRAMEBUFFERS2.close();
      } finally {
         if (gpuBuffer != null) {
            gpuBuffer.close();
            gpuBuffer = null;
         }
      }
   }

   private static RenderPipeline createPipeline(String text3, String text4, boolean flag5, boolean flag6, boolean flag7) {
      Builder builder2 = RenderPipeline.builder()
         .withLocation(id(text3))
         .withVertexShader(id("post/fullscreen"))
         .withFragmentShader(id("post/" + text4))
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false);
      if (flag5) {
         builder2.withSampler("Source");
      }

      if (!text4.equals("motion_blur")) {
         builder2.withSampler("History");
      }

      builder2.withSampler("Depth");
      if (flag6) {
         builder2.withUniform("MotionBlur", UniformType.UNIFORM_BUFFER);
      }

      return builder2.build();
   }

   private static Identifier id(String text5) {
      return Identifier.of("larp-client", text5);
   }

   private MotionBlurEffect() {
   }
}
