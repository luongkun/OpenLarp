package com.larpclient;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.TextureFormat;
import java.nio.ByteBuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.texture.GlTexture;
import org.lwjgl.opengl.GL11;

public final class FloatMaskFramebuffer extends SimpleFramebuffer {
   public FloatMaskFramebuffer(String text, int i, int i2, boolean flag) {
      super(text, i, i2, flag);
   }

   @Override
   public void initFbo(int i3, int i4) {
      super.initFbo(i3, i4);
      this.getColorAttachmentView().close();
      this.getColorAttachment().close();
      this.colorAttachmentView = null;
      this.colorAttachment = null;
      int i5 = GL11.glGenTextures();
      int i6 = GL11.glGetInteger(32873);

      try {
         GL11.glBindTexture(3553, i5);
         GL11.glTexParameteri(3553, 33084, 0);
         GL11.glTexParameteri(3553, 33085, 0);
         GL11.glTexImage2D(3553, 0, 34842, i3, i4, 0, 6408, 5126, (ByteBuffer)null);
         if (GL11.glGetTexLevelParameteri(3553, 0, 4099) != 34842) {
            throw new IllegalStateException("RGBA16F mask allocation did not retain floating storage");
         }

         this.colorAttachment = new FloatMaskFramebuffer.FloatTexture(this.name, i3, i4, i5);
         this.colorAttachmentView = RenderSystem.getDevice().createTextureView(this.colorAttachment);
      } catch (RuntimeException e) {
         if (this.colorAttachment == null) {
            GL11.glDeleteTextures(i5);
         }

         this.delete();
         throw e;
      } finally {
         GL11.glBindTexture(3553, i6);
      }
   }

   private static final class FloatTexture extends GlTexture {
      FloatTexture(String text2, int i7, int i8, int i9) {
         super(14, text2, TextureFormat.RGBA8, i7, i8, 1, 1, i9);
      }
   }
}
