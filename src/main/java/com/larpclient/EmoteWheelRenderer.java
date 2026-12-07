package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.texture.MipmapStrategy;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

final class EmoteWheelRenderer {
   static final int INT_VALUE = 96;
   static final int INT_VALUE2 = 38;
   static final int INT_VALUE3 = 4;
   private static final int INT_VALUE4 = -((int)Math.ceil(96.0 * Math.sqrt(0.5))) - 1;
   private static final int INT_VALUE5 = -97;
   private static final int INT_VALUE6 = -INT_VALUE4 * 2;
   private static final int INT_VALUE7 = 97 - (int)Math.floor(38.0 * Math.sqrt(0.5) - 2.0);
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "emote/wheel_wedge");
   private static EmoteWheelRenderer.ReloadableTextureImpl reloadableTextureImpl;
   private static TextureManager y;
   private static int intValue;

   private EmoteWheelRenderer() {
   }

   static double angleBetween(double d, double d2) {
      double d3 = Math.hypot(d, d2);
      double d4 = -d2;
      double d5 = Math.min(d3 - 38.0, 96.0 - d3);
      double d6 = Math.min((d4 - d) / Math.sqrt(2.0), (d4 + d) / Math.sqrt(2.0)) - 2.0;
      return Math.min(d5, d6);
   }

   private static EmoteWheelRenderer.ReloadableTextureImpl getReloadableTextureImpl() {
      TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
      if (textureManager != y) {
         reloadableTextureImpl = null;
         intValue = 0;
         y = textureManager;
      }

      int i = (int)Math.clamp(Math.ceil(MinecraftClient.getInstance().getWindow().getScaleFactor()), 1.0, 6.0);
      if (i == intValue) {
         return null;
      } else {
         if (reloadableTextureImpl == null || reloadableTextureImpl.intValue != i) {
            EmoteWheelRenderer.ReloadableTextureImpl reloadableTextureImpl2 = null;

            try {
               reloadableTextureImpl2 = new EmoteWheelRenderer.ReloadableTextureImpl(i);
               textureManager.registerTexture(IDENTIFIER, (ReloadableTexture)reloadableTextureImpl2);
            } catch (RuntimeException e) {
               if (reloadableTextureImpl2 != null) {
                  reloadableTextureImpl2.close();
               }

               intValue = i;
               ClientLog.errorOnce("Emotes", "Wheel wedge upload failed; drawing plain slot markers", e);
               return null;
            }

            reloadableTextureImpl = reloadableTextureImpl2;
            ClientLog.debug("Emotes", "Prepared wheel wedge at {} pixels per GUI unit", i);
         }

         return reloadableTextureImpl;
      }
   }

   static void drawSlice(DrawContext context, int i2, double d7, int i3, int i4) {
      EmoteWheelRenderer.ReloadableTextureImpl reloadableTextureImpl3 = getReloadableTextureImpl();
      if (reloadableTextureImpl3 == null) {
         double d8 = (i2 - 1) * Math.PI / 2.0;
         byte b = 67;
         GuiTextureDrawing.fillRect(context, (int)Math.round(Math.cos(d8) * b), (int)Math.round(Math.sin(d8) * b), 22, i3);
      } else {
         context.getMatrices().pushMatrix();

         try {
            context.getMatrices().rotate((float)(i2 * Math.PI / 2.0));
            context.getMatrices().translate(0.0F, (float)(-d7));
            context.drawTexture(
               RenderPipelines.GUI_TEXTURED,
               IDENTIFIER,
               INT_VALUE4,
               -97,
               0.0F,
               0.0F,
               INT_VALUE6,
               INT_VALUE7,
               reloadableTextureImpl3.intValue2,
               reloadableTextureImpl3.intValue3,
               reloadableTextureImpl3.intValue2,
               reloadableTextureImpl3.intValue3 * 2,
               GuiScaleScope.apply(i3)
            );
            if (i4 >>> 24 != 0) {
               context.drawTexture(
                  RenderPipelines.GUI_TEXTURED,
                  IDENTIFIER,
                  INT_VALUE4,
                  -97,
                  0.0F,
                  reloadableTextureImpl3.intValue3,
                  INT_VALUE6,
                  INT_VALUE7,
                  reloadableTextureImpl3.intValue2,
                  reloadableTextureImpl3.intValue3,
                  reloadableTextureImpl3.intValue2,
                  reloadableTextureImpl3.intValue3 * 2,
                  GuiScaleScope.apply(i4)
               );
            }
         } finally {
            context.getMatrices().popMatrix();
         }
      }
   }

   private static final class ReloadableTextureImpl extends ReloadableTexture {
      final int intValue;
      final int intValue2;
      final int intValue3;

      ReloadableTextureImpl(int i5) {
         super(EmoteWheelRenderer.IDENTIFIER);
         this.intValue = i5;
         this.intValue2 = EmoteWheelRenderer.INT_VALUE6 * i5;
         this.intValue3 = EmoteWheelRenderer.INT_VALUE7 * i5;
      }

      @Override
      public TextureContents loadContents(ResourceManager resourceManager) {
         NativeImage nativeImage = new NativeImage(this.intValue2, this.intValue3 * 2, false);

         try {
            for (int i6 = 0; i6 < this.intValue3; i6++) {
               for (int i7 = 0; i7 < this.intValue2; i7++) {
                  double d9 = EmoteWheelRenderer.INT_VALUE4 + (i7 + 0.5) / this.intValue;
                  double d10 = -97.0 + (i6 + 0.5) / this.intValue;
                  double d11 = EmoteWheelRenderer.angleBetween(d9, d10);
                  double d12 = this.alphaAt(d11);
                  double d13 = this.alphaAt(d11) - this.alphaAt(d11 - 1.1);
                  nativeImage.setColorArgb(i7, i6, (int)Math.round(d12 * 255.0) << 24 | 16777215);
                  nativeImage.setColorArgb(i7, i6 + this.intValue3, (int)Math.round(Math.max(0.0, d13) * 255.0) << 24 | 16777215);
               }
            }

            return new TextureContents(nativeImage, new TextureResourceMetadata(true, true, MipmapStrategy.MEAN, 0.0F));
         } catch (RuntimeException e2) {
            nativeImage.close();
            throw e2;
         }
      }

      private double alphaAt(double d14) {
         return Math.clamp(d14 * this.intValue + 0.5, 0.0, 1.0);
      }
   }
}
