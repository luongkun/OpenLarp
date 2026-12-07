package com.larpclient;

import com.larpclient.module.EchoHand;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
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
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.system.MemoryStack;

public final class HandEffectRenderer {
   private static final RenderPipeline RENDER_PIPELINE = createPipeline("echo_hand", false);
   private static final RenderPipeline RENDER_PIPELINE2 = createPipeline("echo_hand", true);
   private static final RenderPipeline RENDER_PIPELINE3 = createPipeline("hand_flame", false);
   private static final RenderPipeline RENDER_PIPELINE4 = createPipeline("hand_flame", true);
   private static SimpleFramebuffer simpleFramebuffer;
   private static SimpleFramebuffer simpleFramebuffer2;
   private static SimpleFramebuffer simpleFramebuffer3;
   private static SimpleFramebuffer simpleFramebuffer4;
   private static GpuBuffer gpuBuffer;
   private static int intValue = -1;
   private static boolean flag;
   private static boolean flag2;
   private static Object lock;
   private static Object z;
   private static String text;
   private static double doubleValue;
   private static double doubleValue2;
   private static double doubleValue3;
   private static final HandEffectRenderer.State STATE = new HandEffectRenderer.State();

   private static RenderPipeline createPipeline(String text2, boolean flag3) {
      Builder builder2 = RenderPipeline.builder();

      for (int i = 0; i < 5; i++) {
         builder2.withSampler("Sampler" + i);
      }

      builder2.withUniform("EchoParameters", UniformType.UNIFORM_BUFFER);
      if (flag3) {
         builder2.withBlend(BlendFunction.LIGHTNING);
      }

      return builder2.withLocation(id("core/" + text2 + (flag3 ? "_composite" : "_history")))
         .withVertexShader(id("core/echo_hand"))
         .withFragmentShader(id("core/" + text2))
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build();
   }

   public static boolean isActive() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      EchoHand echoHand = EchoHand.getEchoHand();
      return echoHand != null
         && echoHand.isRuntimeActive()
         && client2.world != null
         && client2.player != null
         && client2.options.getPerspective().isFirstPerson()
         && !client2.options.hudHidden
         && !client2.player.isSleeping()
         && !client2.player.isSpectator()
         && (echoHand.isFlame() || echoHand.echoTrail.getValue())
         && (!echoHand.isFlame() || !echoHand.onlyItems.getValue() || !client2.player.getMainHandStack().isEmpty() || !client2.player.getOffHandStack().isEmpty());
   }

   public static void cleanup() {
      if (!isActive()) {
         close();
      } else if (lock != null && (lock != MinecraftClient.getInstance().world || z != MinecraftClient.getInstance().player)) {
         close();
      }
   }

   public static boolean capture() {
      if (intValue != BloomQuality.intValue) {
         close();
         intValue = BloomQuality.intValue;
         flag = false;
      }

      if (!isActive()) {
         close();
         return false;
      } else if (flag) {
         return false;
      } else {
         try {
            MinecraftClient client3 = MinecraftClient.getInstance();
            EchoHand echoHand2 = EchoHand.getEchoHand();
            Framebuffer framebuffer = client3.getFramebuffer();
            if (RenderSystem.outputColorTextureOverride == null && RenderSystem.outputDepthTextureOverride == null) {
               int i2 = simpleFramebuffer != null
                     && simpleFramebuffer.textureWidth == framebuffer.textureWidth
                     && simpleFramebuffer.textureHeight == framebuffer.textureHeight
                     && lock == client3.world
                     && z == client3.player
                     && echoHand2.mode.getValue().equals(text)
                     && !(decay(client3.player.getX(), client3.player.getY(), client3.player.getZ(), doubleValue, doubleValue2, doubleValue3) > 256.0)
                  ? 0
                  : 1;
               if (i2 != 0) {
                  close();
                  allocate(framebuffer.textureWidth, framebuffer.textureHeight);
                  lock = client3.world;
                  z = client3.player;
                  text = echoHand2.mode.getValue();
               }

               doubleValue = client3.player.getX();
               doubleValue2 = client3.player.getY();
               doubleValue3 = client3.player.getZ();
               if (!client3.isPaused()) {
                  STATE.track(client3.player.getYaw(), client3.player.getPitch(), echoHand2.isFlame() ? 1.0F : echoHand2.lag.getValue().floatValue());
               }

               BloomQuality.runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE4, framebuffer, simpleFramebuffer);
               simpleFramebuffer.copyDepthFrom(framebuffer);
               flag2 = true;
               return true;
            } else {
               close();
               return false;
            }
         } catch (RuntimeException e) {
            fail("capture", e);
            return false;
         }
      }
   }

   public static void composite() {
      if (flag2) {
         flag2 = false;

         try {
            EchoHand echoHand3 = EchoHand.getEchoHand();
            Framebuffer framebuffer2 = MinecraftClient.getInstance().getFramebuffer();
            BloomQuality.runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE4, framebuffer2, simpleFramebuffer2);
            simpleFramebuffer2.copyDepthFrom(framebuffer2);
            if (!MinecraftClient.getInstance().isPaused()) {
               runPass(echoHand3.isFlame() ? RENDER_PIPELINE3 : RENDER_PIPELINE, simpleFramebuffer4, echoHand3, 0.0F);
               SimpleFramebuffer simpleFramebuffer5 = simpleFramebuffer3;
               simpleFramebuffer3 = simpleFramebuffer4;
               simpleFramebuffer4 = simpleFramebuffer5;
            }

            runPass(echoHand3.isFlame() ? RENDER_PIPELINE4 : RENDER_PIPELINE2, framebuffer2, echoHand3, 1.0F);
         } catch (RuntimeException e2) {
            fail("history/composite", e2);
         }
      }
   }

   public static void reload() {
      flag2 = false;
      close();
   }

   private static void allocate(int i3, int i4) {
      try {
         WorldLabelLayout.precompile(RENDER_PIPELINE);
         WorldLabelLayout.precompile(RENDER_PIPELINE2);
         WorldLabelLayout.precompile(RENDER_PIPELINE3);
         WorldLabelLayout.precompile(RENDER_PIPELINE4);
         simpleFramebuffer = new SimpleFramebuffer("Larp EchoHand before", i3, i4, true);
         simpleFramebuffer2 = new SimpleFramebuffer("Larp EchoHand after", i3, i4, true);
         simpleFramebuffer3 = new SimpleFramebuffer("Larp EchoHand history", i3, i4, false);
         simpleFramebuffer4 = new SimpleFramebuffer("Larp EchoHand next", i3, i4, false);
         gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp EchoHand material", 136, 96L);
         CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
         commandEncoder.clearColorTexture(simpleFramebuffer3.getColorAttachment(), 0);
         commandEncoder.clearColorTexture(simpleFramebuffer4.getColorAttachment(), 0);
         ClientLog.info("EchoHand", "History initialized {}x{}; four targets, both hands/items", i3, i4);
      } catch (RuntimeException e3) {
         close();
         throw e3;
      }
   }

   private static void runPass(RenderPipeline renderPipeline, Framebuffer framebuffer3, EchoHand echoHand4, float f) {
      CommandEncoder commandEncoder2 = RenderSystem.getDevice().createCommandEncoder();
      MemoryStack memoryStack = MemoryStack.stackPush();

      try {
         ByteBuffer buffer = memoryStack.malloc(96);
         buffer.putFloat(simpleFramebuffer.textureWidth)
            .putFloat(simpleFramebuffer.textureHeight)
            .putFloat((echoHand4.isFlame() ? echoHand4.flameStrength : echoHand4.strength).getValue().floatValue())
            .putFloat(echoHand4.radius.getValue().floatValue());
         buffer.putFloat(echoHand4.trail.getValue().floatValue()).putFloat(echoHand4.lag.getValue().floatValue()).putFloat(f).putFloat((float)RenderClock.getTime());
         buffer.putFloat(STATE.z).putFloat(STATE.floatValue).putFloat(echoHand4.outsideOnly.getValue() ? 1.0F : 0.0F).putFloat(0.0F);
         int i5 = echoHand4.color();
         buffer.putFloat((i5 >> 16 & 0xFF) / 255.0F).putFloat((i5 >> 8 & 0xFF) / 255.0F).putFloat((i5 & 0xFF) / 255.0F).putFloat((i5 >>> 24) / 255.0F);
         buffer.putFloat(echoHand4.riseSpeed.getValue().floatValue())
            .putFloat(echoHand4.wobble.getValue().floatValue())
            .putFloat(echoHand4.length.getValue().floatValue())
            .putFloat(echoHand4.flameBrightness.getValue().floatValue());
         buffer.putFloat(echoHand4.width.getValue().floatValue())
            .putFloat(echoHand4.y.getValue().floatValue())
            .putFloat(echoHand4.turbulence.getValue().floatValue())
            .putFloat(0.0F)
            .flip();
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

      try (RenderPass renderPass = commandEncoder2.createRenderPass(() -> "Larp EchoHand history/composite", framebuffer3.getColorAttachmentView(), OptionalInt.empty())) {
         renderPass.setPipeline(renderPipeline);
         renderPass.setUniform("EchoParameters", gpuBuffer.slice());
         GpuSampler gpuSampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
         renderPass.bindTexture("Sampler0", simpleFramebuffer2.getColorAttachmentView(), gpuSampler);
         renderPass.bindTexture("Sampler1", simpleFramebuffer.getColorAttachmentView(), gpuSampler);
         renderPass.bindTexture("Sampler2", simpleFramebuffer3.getColorAttachmentView(), gpuSampler);
         GpuSampler gpuSampler2 = RenderSystem.getSamplerCache().get(FilterMode.NEAREST);
         renderPass.bindTexture("Sampler3", simpleFramebuffer2.getDepthAttachmentView(), gpuSampler2);
         renderPass.bindTexture("Sampler4", simpleFramebuffer.getDepthAttachmentView(), gpuSampler2);
         renderPass.draw(0, 3);
      }
   }

   private static void fail(String text3, RuntimeException e4) {
      flag = true;
      close();
      ClientLog.error("EchoHand", "stage=" + text3 + "; history disabled until resource reload", e4);
   }

   public static void close() {
      SimpleFramebuffer[] simpleFramebuffers = new SimpleFramebuffer[]{simpleFramebuffer, simpleFramebuffer2, simpleFramebuffer3, simpleFramebuffer4};
      simpleFramebuffer4 = null;
      simpleFramebuffer3 = null;
      simpleFramebuffer2 = null;
      simpleFramebuffer = null;
      GpuBuffer gpuBuffer2 = gpuBuffer;
      gpuBuffer = null;
      flag2 = false;
      z = null;
      lock = null;
      text = null;
      STATE.close();
      RuntimeException e5 = null;

      for (SimpleFramebuffer simpleFramebuffer6 : simpleFramebuffers) {
         if (simpleFramebuffer6 != null) {
            try {
               simpleFramebuffer6.delete();
            } catch (RuntimeException e7) {
               if (e5 == null) {
                  e5 = e7;
               } else {
                  e5.addSuppressed(e7);
               }
            }
         }
      }

      if (gpuBuffer2 != null) {
         try {
            gpuBuffer2.close();
         } catch (RuntimeException e6) {
            if (e5 == null) {
               e5 = e6;
            } else {
               e5.addSuppressed(e6);
            }
         }
      }

      if (e5 != null) {
         ClientLog.error("EchoHand", "stage=cleanup; attachments released", e5);
      }
   }

   public static double decay(double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = d - d4;
      double d8 = d2 - d5;
      double d9 = d3 - d6;
      return d7 * d7 + d8 * d8 + d9 * d9;
   }

   private static Identifier id(String text4) {
      return Identifier.of("larp-client", text4);
   }

   public static final class State {
      public float z;
      public float floatValue;
      private float floatValue2;
      private float floatValue3;
      private float floatValue4;
      private float floatValue5;
      private boolean flag;

      public void track(float f2, float f3, float f4) {
         if (!this.flag) {
            this.floatValue2 = f2;
            this.floatValue3 = f3;
            this.flag = true;
         } else {
            float f5 = MathHelper.wrapDegrees(f2 - this.floatValue2);
            float f6 = f3 - this.floatValue3;
            this.floatValue2 = f2;
            this.floatValue3 = f3;
            float f7 = MathHelper.clamp(f5 * 0.002F * f4, -0.065F, 0.065F);
            float f8 = MathHelper.clamp(-f6 * 0.002F * f4, -0.065F, 0.065F);
            this.floatValue4 = (this.floatValue4 + (f7 - this.z) * 0.18F) * 0.74F;
            this.floatValue5 = (this.floatValue5 + (f8 - this.floatValue) * 0.18F) * 0.74F;
            this.z = MathHelper.clamp((this.z + this.floatValue4) * 0.92F, -0.075F, 0.075F);
            this.floatValue = MathHelper.clamp((this.floatValue + this.floatValue5) * 0.92F, -0.075F, 0.075F);
         }
      }

      public void close() {
         this.flag = false;
         this.z = this.floatValue = this.floatValue2 = this.floatValue3 = this.floatValue4 = this.floatValue5 = 0.0F;
      }
   }
}
