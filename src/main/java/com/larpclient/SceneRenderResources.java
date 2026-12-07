package com.larpclient;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.MinecraftClient;

public final class SceneRenderResources {
   private static final FrameScheduler FRAME_SCHEDULER = new FrameScheduler();
   private static GpuTexture gpuTexture;
   private static GpuTexture gpuTexture2;
   private static GpuTextureView gpuTextureView;
   private static GpuTextureView gpuTextureView2;
   private static GpuTexture gpuTexture3;
   private static GpuTexture gpuTexture4;
   private static GpuTexture gpuTexture5;
   private static GpuTextureView gpuTextureView3;
   private static boolean flag;
   private static boolean flag2;
   private static boolean y;
   private static boolean flag3;
   private static boolean flag4;
   private static boolean flag5;
   private static int intValue = -1;

   public static void reset() {
      if (intValue != BloomQuality.intValue) {
         intValue = BloomQuality.intValue;
         flag5 = false;
         flag3 = false;
         y = false;

         try {
            releaseAll();
         } catch (RuntimeException e) {
            flag5 = true;
            flag3 = true;
            y = true;
            ClientLog.error("Scene resources", "Generation cleanup failed; geometric materials retained until resource reload", e);
         }
      }

      FRAME_SCHEDULER.nextFrame();
      flag4 = false;
      flag2 = false;
      flag = false;
   }

   public static void captureTranslucentDepth() {
      if (!flag5) {
         try {
            GpuTexture gpuTexture6 = MinecraftClient.getInstance().getFramebuffer().getDepthAttachment();
            if (gpuTexture6 == null) {
               return;
            }

            if (!isCompatible(gpuTexture5, gpuTexture6)) {
               releaseSharedDepth();
               gpuTexture5 = createTexture("Larp depth before translucent terrain", gpuTexture6);
               gpuTextureView3 = RenderSystem.getDevice().createTextureView(gpuTexture5);
            }

            copy(gpuTexture6, gpuTexture5);
            flag4 = true;
            DebugProfiler.addTime("Scene depth copies", 1L);
         } catch (RuntimeException e3) {
            flag5 = true;

            try {
               releaseSharedDepth();
            } catch (RuntimeException e2) {
               e3.addSuppressed(e2);
            }

            ClientLog.error("Scene resources", "Depth before translucent terrain failed; local glow stays hidden behind glass until resource reload", e3);
         }
      }
   }

   public static GpuTextureView translucentDepth() {
      return flag4 ? gpuTextureView3 : null;
   }

   public static void markHudDrawn() {
      FRAME_SCHEDULER.bumpHud();
   }

   public static void markWorldDrawn() {
      FRAME_SCHEDULER.bumpWorld();
   }

   public static GpuTextureView getGpuTextureView() {
      flag = true;
      if (y) {
         return null;
      } else {
         try {
            GpuTexture gpuTexture7 = MinecraftClient.getInstance().getFramebuffer().getColorAttachment();
            if (gpuTexture7 == null) {
               return null;
            } else {
               if (!isCompatible(gpuTexture, gpuTexture7)) {
                  releaseTranslucentCopy();
                  gpuTexture = createTexture("Larp shared scene color", gpuTexture7);
                  gpuTextureView = RenderSystem.getDevice().createTextureView(gpuTexture);
                  FRAME_SCHEDULER.bumpHud();
               }

               if (gpuTexture7 != gpuTexture3) {
                  gpuTexture3 = gpuTexture7;
                  FRAME_SCHEDULER.bumpHud();
               }

               if (!FRAME_SCHEDULER.isHudCurrent()) {
                  copy(gpuTexture7, gpuTexture);
                  FRAME_SCHEDULER.markHudDrawn();
                  DebugProfiler.addTime("Scene color copies", 1L);
               }

               return gpuTextureView;
            }
         } catch (RuntimeException e5) {
            y = true;

            try {
               releaseTranslucentCopy();
            } catch (RuntimeException e4) {
               e5.addSuppressed(e4);
            }

            ClientLog.error("Scene resources", "Color capture failed; geometric materials retained until resource reload", e5);
            return null;
         }
      }
   }

   public static GpuTextureView sharedDepth() {
      flag2 = true;
      if (flag3) {
         return null;
      } else {
         try {
            GpuTexture gpuTexture8 = MinecraftClient.getInstance().getFramebuffer().getDepthAttachment();
            if (gpuTexture8 == null) {
               return null;
            } else {
               if (!isCompatible(gpuTexture2, gpuTexture8)) {
                  releaseDepthCopy();
                  gpuTexture2 = createTexture("Larp shared scene depth", gpuTexture8);
                  gpuTextureView2 = RenderSystem.getDevice().createTextureView(gpuTexture2);
                  FRAME_SCHEDULER.bumpWorld();
               }

               if (gpuTexture8 != gpuTexture4) {
                  gpuTexture4 = gpuTexture8;
                  FRAME_SCHEDULER.bumpWorld();
               }

               if (!FRAME_SCHEDULER.isWorldCurrent()) {
                  copy(gpuTexture8, gpuTexture2);
                  FRAME_SCHEDULER.markWorldDrawn();
                  DebugProfiler.addTime("Scene depth copies", 1L);
               }

               return gpuTextureView2;
            }
         } catch (RuntimeException e7) {
            flag3 = true;

            try {
               releaseDepthCopy();
            } catch (RuntimeException e6) {
               e7.addSuppressed(e6);
            }

            ClientLog.error("Scene resources", "Depth capture failed; hard-depth geometry retained until resource reload", e7);
            return null;
         }
      }
   }

   private static boolean isCompatible(GpuTexture gpuTexture9, GpuTexture gpuTexture10) {
      return gpuTexture9 != null && gpuTexture9.getWidth(0) == gpuTexture10.getWidth(0) && gpuTexture9.getHeight(0) == gpuTexture10.getHeight(0) && gpuTexture9.getFormat() == gpuTexture10.getFormat();
   }

   private static GpuTexture createTexture(String text, GpuTexture gpuTexture11) {
      GpuTexture gpuTexture12 = RenderSystem.getDevice()
         .createTexture(text, 5 | (gpuTexture11.getFormat().hasDepthAspect() ? 8 : 0), gpuTexture11.getFormat(), gpuTexture11.getWidth(0), gpuTexture11.getHeight(0), 1, 1);
      ClientLog.debug("Scene resources", "Allocated {} {}x{}, {} bytes before alignment", text, gpuTexture11.getWidth(0), gpuTexture11.getHeight(0), sizeOf(gpuTexture12));
      return gpuTexture12;
   }

   private static void copy(GpuTexture gpuTexture13, GpuTexture gpuTexture14) {
      if (gpuTexture13 == gpuTexture14) {
         throw new IllegalStateException("Scene capture aliases output");
      } else {
         RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(gpuTexture13, gpuTexture14, 0, 0, 0, 0, 0, gpuTexture13.getWidth(0), gpuTexture13.getHeight(0));
      }
   }

   private static long sizeOf(GpuTexture gpuTexture15) {
      return gpuTexture15 == null ? 0L : (long)gpuTexture15.getWidth(0) * gpuTexture15.getHeight(0) * gpuTexture15.getFormat().pixelSize();
   }

   public static long memoryBytes() {
      return sizeOf(gpuTexture) + sizeOf(gpuTexture2) + sizeOf(gpuTexture5);
   }

   public static void reportStats() {
      try {
         if (!flag) {
            releaseTranslucentCopy();
         }
      } finally {
         try {
            if (!flag2) {
               releaseDepthCopy();
            }
         } finally {
            if (!flag4) {
               releaseSharedDepth();
            }
         }
      }

      DebugProfiler.setCounter("Scene attachment bytes (estimate)", memoryBytes());
   }

   private static void releaseTranslucentCopy() {
      GpuTextureView gpuTextureView4 = gpuTextureView;
      GpuTexture gpuTexture16 = gpuTexture;
      gpuTextureView = null;
      gpuTexture = null;
      gpuTexture3 = null;

      try {
         if (gpuTextureView4 != null) {
            gpuTextureView4.close();
         }
      } finally {
         if (gpuTexture16 != null) {
            gpuTexture16.close();
         }
      }

      FRAME_SCHEDULER.bumpHud();
   }

   private static void releaseDepthCopy() {
      GpuTextureView gpuTextureView5 = gpuTextureView2;
      GpuTexture gpuTexture17 = gpuTexture2;
      gpuTextureView2 = null;
      gpuTexture2 = null;
      gpuTexture4 = null;

      try {
         if (gpuTextureView5 != null) {
            gpuTextureView5.close();
         }
      } finally {
         if (gpuTexture17 != null) {
            gpuTexture17.close();
         }
      }

      FRAME_SCHEDULER.bumpWorld();
   }

   private static void releaseSharedDepth() {
      GpuTextureView gpuTextureView6 = gpuTextureView3;
      GpuTexture gpuTexture18 = gpuTexture5;
      gpuTextureView3 = null;
      gpuTexture5 = null;
      flag4 = false;

      try {
         if (gpuTextureView6 != null) {
            gpuTextureView6.close();
         }
      } finally {
         if (gpuTexture18 != null) {
            gpuTexture18.close();
         }
      }
   }

   public static void releaseAll() {
      try {
         releaseTranslucentCopy();
      } finally {
         try {
            releaseDepthCopy();
         } finally {
            releaseSharedDepth();
            FRAME_SCHEDULER.invalidate();
         }
      }
   }

   private SceneRenderResources() {
   }
}
