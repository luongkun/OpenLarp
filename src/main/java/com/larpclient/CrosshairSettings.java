package com.larpclient;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Optional;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.texture.MipmapStrategy;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public final class CrosshairSettings {
   public static final Identifier x = Identifier.of("larp-client", "crosshair/crosshair.png");
   static final int INT_VALUE = 4096;
   static final int INT_VALUE2 = 512;
   static final int INT_VALUE3 = 16777216;
   private static final CrosshairSettings.State STATE = new CrosshairSettings.State("live");
   private static final CrosshairSettings.State STATE2 = new CrosshairSettings.State("preview");
   private static CrosshairSettings.Picture picture;
   private static boolean flag;
   private static TextureManager textureManager;

   private CrosshairSettings() {
   }

   public static CrosshairSettings.Snapshot prepare(int i, boolean flag2) {
      if (!flag) {
         flag = true;
         picture = getPicture();
      }

      if (picture == null) {
         return null;
      } else {
         TextureManager textureManager2 = MinecraftClient.getInstance().getTextureManager();
         if (textureManager2 != textureManager) {
            STATE.reloadableTextureImpl = STATE2.reloadableTextureImpl = null;
            STATE.intValue = STATE2.intValue = -1;
            textureManager = textureManager2;
         }

         CrosshairSettings.State state = flag2 ? STATE2 : STATE;
         int i2 = Math.clamp((long)i, 1, 512);
         int i3 = pixelSize(picture, i2);
         if (state.reloadableTextureImpl == null || i3 != state.intValue) {
            CrosshairSettings.ReloadableTextureImpl reloadableTextureImpl2 = new CrosshairSettings.ReloadableTextureImpl(state.identifier, scaleTo(picture, i2));

            try {
               textureManager.registerTexture(state.identifier, (ReloadableTexture)reloadableTextureImpl2);
            } catch (RuntimeException e) {
               reloadableTextureImpl2.close();
               picture = null;
               STATE.release(textureManager);
               STATE2.release(textureManager);
               ClientLog.error("Crosshair", "Image upload failed; using Star of David until the module is re-enabled", e);
               return null;
            }

            state.reloadableTextureImpl = reloadableTextureImpl2;
            state.intValue = i3;
            ClientLog.debug("Crosshair", "Prepared image at {}x{} for {} pixels", reloadableTextureImpl2.picture.width(), reloadableTextureImpl2.picture.height(), i2);
         }

         return new CrosshairSettings.Snapshot(state.identifier, state.reloadableTextureImpl.picture.width(), state.reloadableTextureImpl.picture.height());
      }
   }

   public static void releaseTextures() {
      flag = false;
      picture = null;
      if (STATE.reloadableTextureImpl != null || STATE2.reloadableTextureImpl != null) {
         TextureManager textureManager3 = MinecraftClient.getInstance().getTextureManager();
         STATE.release(textureManager3);
         STATE2.release(textureManager3);
      }
   }

   private static CrosshairSettings.Picture getPicture() {
      Optional optional = MinecraftClient.getInstance().getResourceManager().getResource(x);
      if (optional.isEmpty()) {
         ClientLog.warn("Crosshair", "{} is not in the mod; using Star of David", x);
         return null;
      } else {
         try {
            CrosshairSettings.Picture picture2;
            try (InputStream inputStream = ((Resource)optional.get()).getInputStream()) {
               CrosshairSettings.PictureOriginal pictureOriginal = readPng(inputStream);
               ClientLog.info("Crosshair", "Loaded {} ({}), kept at {}x{}", x, pictureOriginal.original(), pictureOriginal.picture().width(), pictureOriginal.picture().height());
               picture2 = pictureOriginal.picture();
            }

            return picture2;
         } catch (RuntimeException | IOException e2) {
            ClientLog.warn("Crosshair", "Could not read {}; using Star of David: {}", x, e2.toString());
            return null;
         }
      }
   }

   public static CrosshairSettings.PictureOriginal readPng(InputStream inputStream2) throws IOException {
      byte[] bs = inputStream2.readNBytes(16777217);
      if (bs.length > 16777216) {
         throw new IOException("file is larger than 16 MB");
      } else {
         BufferedImage bufferedImage;
         try (ImageInputStream imageInputStream = ImageIO.createImageInputStream(new ByteArrayInputStream(bs))) {
            Iterator it = ImageIO.getImageReaders(imageInputStream);
            if (!it.hasNext()) {
               throw new IOException("not a PNG image");
            }

            ImageReader imageReader = (ImageReader)it.next();

            try {
               imageReader.setInput(imageInputStream);
               if (!imageReader.getFormatName().equalsIgnoreCase("png")) {
                  throw new IOException("expected PNG, found " + imageReader.getFormatName());
               }

               int i4 = imageReader.getWidth(0);
               int i5 = imageReader.getHeight(0);
               if (i4 > 4096 || i5 > 4096) {
                  throw new IOException(i4 + "x" + i5 + " is too large; use at most 4096 pixels per side");
               }

               bufferedImage = imageReader.read(0);
            } finally {
               imageReader.dispose();
            }
         }

         int i6 = bufferedImage.getWidth();
         int i7 = bufferedImage.getHeight();
         CrosshairSettings.Picture picture3 = new CrosshairSettings.Picture(i6, i7, bufferedImage.getRGB(0, 0, i6, i7, null, 0, i6));

         while (Math.max(picture3.width(), picture3.height()) > 512) {
            picture3 = downscale(picture3);
         }

         return new CrosshairSettings.PictureOriginal(copyPicture(picture3), i6 + "x" + i7);
      }
   }

   public static int pixelSize(CrosshairSettings.Picture picture4, int i8) {
      int i9 = 0;
      int i10 = Math.max(picture4.width(), picture4.height());

      for (int i11 = Math.min(picture4.width(), picture4.height()); i10 >= i8 * 2 && i11 > 1; i11 = Math.max(1, i11 / 2)) {
         i9++;
         i10 = Math.max(1, i10 / 2);
      }

      return i9;
   }

   public static CrosshairSettings.Picture scaleTo(CrosshairSettings.Picture picture5, int i12) {
      CrosshairSettings.Picture picture6 = picture5;

      for (int i13 = pixelSize(picture5, i12); i13 > 0; i13--) {
         picture6 = downscale(picture6);
      }

      return picture6 == picture5 ? picture5 : copyPicture(picture6);
   }

   private static CrosshairSettings.Picture downscale(CrosshairSettings.Picture picture7) {
      int i14 = Math.max(1, picture7.width() / 2);
      int i15 = Math.max(1, picture7.height() / 2);
      int[] is2 = new int[i14 * i15];

      for (int i16 = 0; i16 < i15; i16++) {
         for (int i17 = 0; i17 < i14; i17++) {
            long l = 0L;
            long l2 = 0L;
            long l3 = 0L;
            long l4 = 0L;

            for (int i18 = 0; i18 < 2; i18++) {
               for (int i19 = 0; i19 < 2; i19++) {
                  int i20 = picture7.pixels()[Math.min(i16 * 2 + i18, picture7.height() - 1) * picture7.width() + Math.min(i17 * 2 + i19, picture7.width() - 1)];
                  int i21 = i20 >>> 24;
                  l += i21;
                  l2 += (i20 >> 16 & 0xFF) * i21;
                  l3 += (i20 >> 8 & 0xFF) * i21;
                  l4 += (i20 & 0xFF) * i21;
               }
            }

            is2[i16 * i14 + i17] = l == 0L
               ? 0
               : (int)Math.round(l / 4.0) << 24 | (int)(l2 / l) << 16 | (int)(l3 / l) << 8 | (int)(l4 / l);
         }
      }

      return new CrosshairSettings.Picture(i14, i15, is2);
   }

   private static CrosshairSettings.Picture copyPicture(CrosshairSettings.Picture picture8) {
      int i22 = picture8.width();
      int i23 = picture8.height();
      int[] is3 = (int[])picture8.pixels().clone();

      for (int i24 = 0; i24 < i23; i24++) {
         for (int i25 = 0; i25 < i22; i25++) {
            if (picture8.pixels()[i24 * i22 + i25] >>> 24 == 0) {
               for (int i26 = 0; i26 < 4; i26++) {
                  int i27 = i25 + (i26 == 0 ? -1 : (i26 == 1 ? 1 : 0));
                  int i28 = i24 + (i26 == 2 ? -1 : (i26 == 3 ? 1 : 0));
                  if (i27 >= 0 && i28 >= 0 && i27 < i22 && i28 < i23) {
                     int i29 = picture8.pixels()[i28 * i22 + i27];
                     if (i29 >>> 24 != 0) {
                        is3[i24 * i22 + i25] = i29 & 16777215;
                        break;
                     }
                  }
               }
            }
         }
      }

      return new CrosshairSettings.Picture(i22, i23, is3);
   }

   public record Picture(int width, int height, int[] pixels) {
   }

   public record PictureOriginal(CrosshairSettings.Picture picture, String original) {
   }

   private static final class ReloadableTextureImpl extends ReloadableTexture {
      final CrosshairSettings.Picture picture;

      ReloadableTextureImpl(Identifier id2, CrosshairSettings.Picture picture9) {
         super(id2);
         this.picture = picture9;
      }

      @Override
      public TextureContents loadContents(ResourceManager resourceManager) {
         NativeImage nativeImage = new NativeImage(this.picture.width(), this.picture.height(), false);

         try {
            for (int i30 = 0; i30 < this.picture.height(); i30++) {
               for (int i31 = 0; i31 < this.picture.width(); i31++) {
                  nativeImage.setColorArgb(i31, i30, this.picture.pixels()[i30 * this.picture.width() + i31]);
               }
            }

            return new TextureContents(nativeImage, new TextureResourceMetadata(true, true, MipmapStrategy.MEAN, 0.0F));
         } catch (RuntimeException e3) {
            nativeImage.close();
            throw e3;
         }
      }
   }

   public record Snapshot(Identifier id, int width, int height) {
   }

   private static final class State {
      final Identifier identifier;
      CrosshairSettings.ReloadableTextureImpl reloadableTextureImpl;
      int intValue = -1;

      State(String text) {
         this.identifier = Identifier.of("larp-client", "crosshair/image-" + text);
      }

      void release(TextureManager textureManager4) {
         if (this.reloadableTextureImpl != null) {
            textureManager4.destroyTexture(this.identifier);
            this.reloadableTextureImpl = null;
         }

         this.intValue = -1;
      }
   }
}
