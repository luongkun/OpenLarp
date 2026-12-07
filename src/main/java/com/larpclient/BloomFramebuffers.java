package com.larpclient;

import com.mojang.blaze3d.textures.GpuTexture;
import java.util.Objects;
import net.minecraft.client.gl.SimpleFramebuffer;

public final class BloomFramebuffers implements AutoCloseable {
   public SimpleFramebuffer simpleFramebuffer;
   public SimpleFramebuffer simpleFramebuffer2;
   public SimpleFramebuffer y;
   private final BloomFramebuffers.Callback callback;
   private final BloomFramebuffers.Format format;
   private BloomFramebuffers.Layout layout;

   private static SimpleFramebuffer createFramebuffer(String text, int i, int i2, boolean flag4, BloomFramebuffers.Format format2) {
      return (SimpleFramebuffer)(format2 == BloomFramebuffers.Format.RGBA16_FLOAT
         ? new FloatMaskFramebuffer(text, i, i2, flag4)
         : new SimpleFramebuffer(text, i, i2, flag4));
   }

   public BloomFramebuffers() {
      this(BloomFramebuffers::createFramebuffer);
   }

   public BloomFramebuffers(BloomFramebuffers.Format format3) {
      this(BloomFramebuffers::createFramebuffer, format3);
   }

   BloomFramebuffers(BloomFramebuffers.Callback callback2) {
      this(callback2, BloomFramebuffers.Format.RGBA8);
   }

   private BloomFramebuffers(BloomFramebuffers.Callback callback3, BloomFramebuffers.Format format4) {
      this.callback = Objects.requireNonNull(callback3);
      this.format = Objects.requireNonNull(format4);
   }

   public void ensureSize(int i3, int i4, int i5, boolean flag5) {
      this.resize(i3, i4, i5, flag5 ? BloomFramebuffers.Target.MASK_AND_BLUR : BloomFramebuffers.Target.BLUR);
   }

   public void resize(int i6, int i7, int i8, BloomFramebuffers.Target target) {
      BloomFramebuffers.Layout layout2 = new BloomFramebuffers.Layout(i6, i7, i8, target);
      if (!layout2.equals(this.layout)) {
         this.close();

         try {
            if (target.flag) {
               this.simpleFramebuffer = this.callback.createFramebuffer("Larp glow mask", i6, i7, target != BloomFramebuffers.Target.LOCAL_MASK, this.format);
            }

            if (target.flag2) {
               this.simpleFramebuffer2 = this.callback.createFramebuffer("Larp blur ping", layout2.scaledWidth(), layout2.scaledHeight(), false, this.format);
            }

            if (target.flag3) {
               this.y = this.callback.createFramebuffer("Larp blur pong", layout2.scaledWidth(), layout2.scaledHeight(), false, this.format);
            }

            this.layout = layout2;
         } catch (RuntimeException e2) {
            try {
               this.close();
            } catch (RuntimeException e) {
               e2.addSuppressed(e);
            }

            throw e2;
         }

         ClientLog.debug("Render", "Framebuffers recreated {}x{}, scale=1/{}, mode={}", i6, i7, i8, target);
      }
   }

   public long memoryBytes() {
      long l = 0L;

      for (SimpleFramebuffer simpleFramebuffer3 : new SimpleFramebuffer[]{this.simpleFramebuffer, this.simpleFramebuffer2, this.y}) {
         if (simpleFramebuffer3 != null) {
            for (GpuTexture gpuTexture : new GpuTexture[]{simpleFramebuffer3.getColorAttachment(), simpleFramebuffer3.getDepthAttachment()}) {
               if (gpuTexture != null) {
                  l += (long)gpuTexture.getWidth(0)
                     * gpuTexture.getHeight(0)
                     * (simpleFramebuffer3 instanceof FloatMaskFramebuffer && gpuTexture == simpleFramebuffer3.getColorAttachment() ? 8 : gpuTexture.getFormat().pixelSize());
               }
            }
         }
      }

      return l;
   }

   @Override
   public void close() {
      SimpleFramebuffer simpleFramebuffer4 = this.simpleFramebuffer;
      SimpleFramebuffer simpleFramebuffer5 = this.simpleFramebuffer2;
      SimpleFramebuffer simpleFramebuffer6 = this.y;
      this.simpleFramebuffer = this.simpleFramebuffer2 = this.y = null;
      this.layout = null;
      RuntimeException e3 = null;

      for (SimpleFramebuffer simpleFramebuffer7 : new SimpleFramebuffer[]{simpleFramebuffer4, simpleFramebuffer5, simpleFramebuffer6}) {
         if (simpleFramebuffer7 != null) {
            try {
               simpleFramebuffer7.delete();
            } catch (RuntimeException e4) {
               if (e3 == null) {
                  e3 = e4;
               } else {
                  e3.addSuppressed(e4);
               }
            }
         }
      }

      if (e3 != null) {
         throw e3;
      }
   }

   @FunctionalInterface
   interface Callback {
      SimpleFramebuffer createFramebuffer(String var1, int var2, int var3, boolean var4, BloomFramebuffers.Format var5);
   }

   public static enum Format {
      RGBA8,
      RGBA16_FLOAT;
   }

   public record Layout(int width, int height, int divisor, BloomFramebuffers.Target mode) {
      public Layout(int width, int height, int divisor, BloomFramebuffers.Target mode) {
         if (width >= 1 && height >= 1 && divisor >= 1 && mode != null) {
            this.width = width;
            this.height = height;
            this.divisor = divisor;
            this.mode = mode;
         } else {
            throw new IllegalArgumentException("Invalid framebuffer layout");
         }
      }

      public int scaledWidth() {
         return Math.max(1, this.width / this.divisor);
      }

      public int scaledHeight() {
         return Math.max(1, this.height / this.divisor);
      }

      public long colorBytes() {
         return (this.mode.flag ? (long)this.width * this.height * 4L : 0L)
            + ((this.mode.flag2 ? 1L : 0L) + (this.mode.flag3 ? 1L : 0L)) * this.scaledWidth() * this.scaledHeight() * 4L;
      }
   }

   public static enum Target {
      COLOR(false, true, false),
      MASK(true, false, false),
      LOCAL_MASK(true, false, false),
      BLUR(false, true, true),
      MASK_AND_BLUR(true, true, true);

      final boolean flag;
      final boolean flag2;
      final boolean flag3;

      private Target(boolean flag6, boolean flag7, boolean flag8) {
         this.flag = flag6;
         this.flag2 = flag7;
         this.flag3 = flag8;
      }
   }
}
