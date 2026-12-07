package com.larpclient;

import com.larpclient.module.Chams;
import com.larpclient.module.KillFX;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import org.lwjgl.system.MemoryStack;

public final class BloomQuality {
   public static BloomQuality.Level level = BloomQuality.Level.Medium;
   public static BloomQuality.Level level2 = BloomQuality.Level.Medium;
   private static final BloomFramebuffers BLOOM_FRAMEBUFFERS = new BloomFramebuffers();
   private static final BloomFramebuffers z = new BloomFramebuffers();
   private static final BloomFramebuffers BLOOM_FRAMEBUFFERS2 = new BloomFramebuffers();
   private static final BloomFramebuffers BLOOM_FRAMEBUFFERS3 = new BloomFramebuffers();
   private static boolean flag;
   private static boolean flag2;
   private static long longValue;
   private static long longValue2 = -1L;
   public static int intValue;
   private static BloomQuality.Level level3;
   private static BloomQuality.Level level4;
   public static float floatValue = 0.55F;
   public static float floatValue2 = 1.0F;
   private static GpuBuffer gpuBuffer;
   private static boolean flag3;
   private static final List<int[]> LIST = new ArrayList<>();
   private static float floatValue3 = 1.0F;
   private static int intValue2;
   private static int intValue3 = 2;

   public static int downsampleSteps(BloomQuality.Level level5) {
      if (level5 == BloomQuality.Level.Off) {
         return 0;
      } else {
         int i = level5.intValue2 * 2 + 1;
         if (level5.ordinal() >= BloomQuality.Level.Medium.ordinal()) {
            i += BloomQuality.Level.Medium.intValue2 * 2 + 1;
         }

         if (level5.ordinal() >= BloomQuality.Level.High.ordinal()) {
            i += level5.intValue2 * 2 + 1;
         }

         return i;
      }
   }

   static int blurPasses(BloomQuality.Level level6) {
      return level6 == BloomQuality.Level.Off ? 0 : (level6.ordinal() >= BloomQuality.Level.High.ordinal() ? 3 : (level6 == BloomQuality.Level.Medium ? 2 : 1));
   }

   static float validateFootprint(float f, int i2) {
      if (i2 >= 1 && Float.isFinite(f) && !(f < 0.0F)) {
         return f / i2;
      } else {
         throw new IllegalArgumentException("Invalid blur footprint");
      }
   }

   public static void reset() {
      flag3 = false;
      LIST.clear();
      setStrength(2);
   }

   public static void setStrength(int i3) {
      intValue3 = Math.clamp((long)i3, 0, 4);

      floatValue3 = switch (intValue3) {
         case 1 -> 0.6F;
         default -> 1.0F;
         case 3 -> 1.4F;
         case 4 -> 1.8F;
      };
      intValue2 = intValue3 >= 3 ? 1 : 0;
   }

   public static boolean isEnabled() {
      return level2 != BloomQuality.Level.Off && intValue3 > 0;
   }

   public static void requestRefresh() {
      if (intValue3 > 0) {
         flag3 = true;
      }
   }

   public static void addBlurRegion(int i4, int i5, int i6, int i7) {
      if (intValue3 > 0 && LIST.size() < 32) {
         LIST.add(new int[]{i4, i5, i6, i7});
      }
   }

   public static void renderHud() {
      RoundedShapePipeline.init();
      HudSdfAtlas.load();
      if (flag3) {
         renderBlurRegions();
      } else {
         for (int[] is : LIST) {
            blurRegion(is[0], is[1], is[2], is[3]);
         }
      }
   }

   public static void onQualityChanged() {
      longValue++;
      if (level3 != level) {
         BLOOM_FRAMEBUFFERS.close();
         BLOOM_FRAMEBUFFERS2.close();
         BLOOM_FRAMEBUFFERS3.close();
         ClientLog.info("Bloom", "Quality changed: {}", level);
         level3 = level;
      }

      if (level4 != level2) {
         if (level2 == BloomQuality.Level.Off) {
            z.close();
         }

         ClientLog.debug("Blur", "Quality: {}", level2);
         level4 = level2;
      }
   }

   private static void initPipelines() {
      if (!flag2) {
         for (RenderPipeline renderPipeline : new RenderPipeline[]{
            WorldLabelLayout.RENDER_PIPELINE2, WorldLabelLayout.RENDER_PIPELINE3, WorldLabelLayout.RENDER_PIPELINE4, WorldLabelLayout.RENDER_PIPELINE5
         }) {
            WorldLabelLayout.precompile(renderPipeline);
         }

         flag2 = true;
         ClientLog.info("Shader", "Post pipelines initialized");
      }
   }

   public static void runPostPassDefault(RenderPipeline renderPipeline2, Framebuffer framebuffer, Framebuffer framebuffer2) {
      runPostPass(renderPipeline2, framebuffer, framebuffer2, 1.0F);
   }

   private static void runPostPass(RenderPipeline renderPipeline3, Framebuffer framebuffer3, Framebuffer framebuffer4, float f2) {
      int i8 = renderPipeline3 != WorldLabelLayout.RENDER_PIPELINE4 ? 1 : 0;
      if (i8 != 0) {
         if (gpuBuffer == null) {
            gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp post parameters", 136, 16L);
         }

         MemoryStack memoryStack = MemoryStack.stackPush();

         try {
            ByteBuffer buffer = memoryStack.malloc(16);
            int i9 = Math.max(1, blurPasses(level));
            buffer.putFloat(floatValue / i9)
               .putFloat(f2)
               .putFloat(validateFootprint(f2, framebuffer4.textureWidth))
               .putFloat(validateFootprint(f2, framebuffer4.textureHeight))
               .flip();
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
      }

      try (RenderPass renderPass = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Larp post " + renderPipeline3.getLocation(), framebuffer4.getColorAttachmentView(), OptionalInt.empty())) {
         renderPass.setPipeline(renderPipeline3);
         if (i8 != 0) {
            renderPass.setUniform("PostParameters", gpuBuffer.slice());
         }

         renderPass.bindTexture("Source", framebuffer3.getColorAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
         renderPass.draw(0, 3);
         DebugProfiler.addTime("Post fullscreen draws", 1L);
      }
   }

   public static void blitFramebuffer(Framebuffer framebuffer5) {
      initPipelines();
      runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE4, MinecraftClient.getInstance().getFramebuffer(), framebuffer5);
   }

   private static void renderBloomDefault(Framebuffer framebuffer6, BloomFramebuffers bloomFramebuffers, BloomQuality.Level level7) {
      renderBloomScaled(framebuffer6, bloomFramebuffers, level7, 1.0F);
   }

   private static void renderBloomScaled(Framebuffer framebuffer7, BloomFramebuffers bloomFramebuffers2, BloomQuality.Level level8, float f3) {
      renderBloom(framebuffer7, bloomFramebuffers2, level8, f3, 0);
   }

   private static void renderBloom(Framebuffer framebuffer8, BloomFramebuffers bloomFramebuffers3, BloomQuality.Level level9, float f4, int i10) {
      runPostPass(WorldLabelLayout.RENDER_PIPELINE2, framebuffer8, bloomFramebuffers3.simpleFramebuffer2, f4);
      runPostPass(WorldLabelLayout.RENDER_PIPELINE3, bloomFramebuffers3.simpleFramebuffer2, bloomFramebuffers3.y, f4);

      for (int i11 = 1; i11 < level9.intValue2 + i10; i11++) {
         runPostPass(WorldLabelLayout.RENDER_PIPELINE2, bloomFramebuffers3.y, bloomFramebuffers3.simpleFramebuffer2, f4);
         runPostPass(WorldLabelLayout.RENDER_PIPELINE3, bloomFramebuffers3.simpleFramebuffer2, bloomFramebuffers3.y, f4);
      }
   }

   public static Framebuffer getFramebuffer() {
      if (!flag && level != BloomQuality.Level.Off) {
         try {
            initPipelines();
            Framebuffer framebuffer9 = MinecraftClient.getInstance().getFramebuffer();
            BLOOM_FRAMEBUFFERS.ensureSize(framebuffer9.textureWidth, framebuffer9.textureHeight, level.intValue, true);
            BLOOM_FRAMEBUFFERS.simpleFramebuffer.copyDepthFrom(framebuffer9);
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(BLOOM_FRAMEBUFFERS.simpleFramebuffer.getColorAttachment(), 0);
            return BLOOM_FRAMEBUFFERS.simpleFramebuffer;
         } catch (RuntimeException e) {
            disableOnError("Bloom", e);
            return null;
         }
      } else {
         return null;
      }
   }

   public static void renderWorldBloom() {
      if (!flag && level != BloomQuality.Level.Off && BLOOM_FRAMEBUFFERS.simpleFramebuffer != null) {
         long l = DebugProfiler.startTimer();

         try {
            renderBloomScaled(BLOOM_FRAMEBUFFERS.simpleFramebuffer, BLOOM_FRAMEBUFFERS, level, floatValue2);
            Framebuffer framebuffer10 = MinecraftClient.getInstance().getFramebuffer();
            runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE5, BLOOM_FRAMEBUFFERS.y, framebuffer10);
            if (level.ordinal() >= BloomQuality.Level.Medium.ordinal()) {
               BLOOM_FRAMEBUFFERS2.ensureSize(framebuffer10.textureWidth, framebuffer10.textureHeight, Math.max(4, level.intValue * 2), false);
               renderBloomScaled(BLOOM_FRAMEBUFFERS.y, BLOOM_FRAMEBUFFERS2, BloomQuality.Level.Medium, floatValue2);
               runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE5, BLOOM_FRAMEBUFFERS2.y, framebuffer10);
            }

            if (level.ordinal() >= BloomQuality.Level.High.ordinal()) {
               BLOOM_FRAMEBUFFERS3.ensureSize(framebuffer10.textureWidth, framebuffer10.textureHeight, Math.max(8, level.intValue * 4), false);
               renderBloomScaled(BLOOM_FRAMEBUFFERS2.y, BLOOM_FRAMEBUFFERS3, level, floatValue2);
               runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE5, BLOOM_FRAMEBUFFERS3.y, framebuffer10);
            }
         } catch (RuntimeException e2) {
            disableOnError("Bloom", e2);
         } finally {
            DebugProfiler.addSample("Bloom", l);
         }
      }
   }

   private static boolean ensurePipelines() {
      if (flag || level2 == BloomQuality.Level.Off) {
         return false;
      } else if (longValue2 == longValue) {
         return true;
      } else {
         long l2 = DebugProfiler.startTimer();

         boolean flag4;
         try {
            initPipelines();
            Framebuffer framebuffer11 = MinecraftClient.getInstance().getFramebuffer();
            z.ensureSize(framebuffer11.textureWidth, framebuffer11.textureHeight, level2.intValue, false);
            renderBloom(framebuffer11, z, level2, floatValue3, intValue2);
            longValue2 = longValue;
            return true;
         } catch (RuntimeException e3) {
            disableOnError("Blur", e3);
            flag4 = false;
         } finally {
            DebugProfiler.addSample("Blur", l2);
         }

         return flag4;
      }
   }

   private static void renderBlurRegions() {
      if (ensurePipelines()) {
         try {
            runPostPassDefault(WorldLabelLayout.RENDER_PIPELINE4, z.y, MinecraftClient.getInstance().getFramebuffer());
         } catch (RuntimeException e4) {
            disableOnError("Blur", e4);
         }
      }
   }

   private static void blurRegion(int i12, int i13, int i14, int i15) {
      if (ensurePipelines()) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         Framebuffer framebuffer12 = client2.getFramebuffer();
         int i16 = client2.getWindow().getScaleFactor();

         try (RenderPass renderPass2 = RenderSystem.getDevice()
               .createCommandEncoder()
               .createRenderPass(() -> "Larp HUD blur region", framebuffer12.getColorAttachmentView(), OptionalInt.empty())) {
            renderPass2.setPipeline(WorldLabelLayout.RENDER_PIPELINE4);
            renderPass2.bindTexture("Source", z.y.getColorAttachmentView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            renderPass2.enableScissor(
               Math.max(0, i12 * i16),
               Math.max(0, framebuffer12.textureHeight - (i13 + i15) * i16),
               Math.max(0, Math.min(i14 * i16, framebuffer12.textureWidth - i12 * i16)),
               Math.max(0, Math.min(i15 * i16, framebuffer12.textureHeight - i13 * i16))
            );
            renderPass2.draw(0, 3);
            DebugProfiler.addTime("Post fullscreen draws", 1L);
         } catch (RuntimeException e5) {
            disableOnError("Blur", e5);
         }
      }
   }

   private static void disableOnError(String text, RuntimeException e6) {
      flag = true;
      ClientLog.error(text, "Post-processing disabled for this session; see shader/compiler diagnostics", e6);
      close();
   }

   public static void close() {
      BLOOM_FRAMEBUFFERS.close();
      BLOOM_FRAMEBUFFERS2.close();
      BLOOM_FRAMEBUFFERS3.close();
      z.close();
      WorldColorPostEffect.close();
      MotionBlurEffect.close();
      EntityHaloEffect.close();
      HandChamsRenderer.close();
      Chams chams = Chams.getChams();
      if (chams != null) {
         chams.close();
      }

      CosmeticSubmissionHandler.clearCache();
      if (gpuBuffer != null) {
         gpuBuffer.close();
         gpuBuffer = null;
      }

      flag2 = false;
      longValue2 = -1L;
   }

   public static void cleanup() {
      intValue++;
      RenderPerformanceStats.clearAll();
      SharedRenderEffects.runEffect("Scene resource cleanup", SceneRenderResources::releaseAll);
      SharedRenderEffects.runEffect("Refraction cleanup", RefractionPostEffect::close);
      RoundedShapePipeline.close();
      HudSdfAtlas.close();
      SoftParticlePipeline.close();
      SharedRenderEffects.GHOST_TRAIL.clear();
      KillFX killFX = KillFX.getX();
      if (killFX != null) {
         killFX.reset();
      }

      close();
      flag = false;
      ClientLog.info("Shader", "Resources reloaded; post pipelines will be checked on next use");
   }

   public static enum Level {
      Off(0, 0),
      Low(4, 1),
      Medium(2, 1),
      High(2, 2),
      Ultra(1, 2);

      final int intValue;
      final int intValue2;

      private Level(int i17, int i18) {
         this.intValue = i17;
         this.intValue2 = i18;
      }
   }
}
