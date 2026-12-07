package com.larpclient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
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

public final class DiscordAvatarRenderer {
   private static final int INT_VALUE = 128;
   private static final int INT_VALUE2 = 262144;
   private static final int INT_VALUE3 = 256;
   private static final int INT_VALUE4 = 512;
   private static final long LONG_VALUE = TimeUnit.MINUTES.toNanos(1L);
   private static final AtomicInteger ATOMIC_INTEGER = new AtomicInteger();
   private final Identifier identifier = Identifier.of("larp-client", "discord/avatar-" + ATOMIC_INTEGER.getAndIncrement());
   private volatile String text = "";
   private volatile CrosshairSettings.Picture picture;
   private volatile boolean flag;
   private volatile long longValue;
   private DiscordAvatarRenderer.ReloadableTextureImpl reloadableTextureImpl;
   private TextureManager textureManager;
   private int y;

   public boolean render(DrawContext context, int i, int i2, int i3) {
      DiscordAvatarClient discordAvatarClient = DiscordPresenceStatus.current().account();
      if (discordAvatarClient != null && i3 > 0) {
         String text2 = discordAvatarClient.id() + "/" + discordAvatarClient.avatar();
         if (!text2.equals(this.text)) {
            this.release();
            this.text = text2;
         }

         CrosshairSettings.Picture picture2 = this.picture;
         if (picture2 == null) {
            if (!this.flag && System.nanoTime() >= this.longValue) {
               this.download(discordAvatarClient, text2);
            }

            return false;
         } else {
            int i4 = (int)Math.clamp(Math.ceil(MinecraftClient.getInstance().getWindow().getScaleFactor()), 1.0, 6.0);
            int i5 = Math.min(256, i3 * i4);
            if (!this.uploadAvatar(picture2, i5)) {
               return false;
            } else {
               context.drawTexture(
                  RenderPipelines.GUI_TEXTURED, this.identifier, i, i2, 0.0F, 0.0F, i3, i3, this.y, this.y, this.y, this.y, GuiScaleScope.apply(-1)
               );
               return true;
            }
         }
      } else {
         this.release();
         return false;
      }
   }

   public void release() {
      if (this.reloadableTextureImpl != null || !this.text.isEmpty()) {
         if (this.reloadableTextureImpl != null) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(this.identifier);
            this.reloadableTextureImpl = null;
         }

         this.text = "";
         this.picture = null;
         this.y = 0;
         this.longValue = 0L;
      }
   }

   private boolean uploadAvatar(CrosshairSettings.Picture picture3, int i6) {
      TextureManager textureManager2 = MinecraftClient.getInstance().getTextureManager();
      if (textureManager2 != this.textureManager) {
         this.reloadableTextureImpl = null;
         this.y = 0;
         this.textureManager = textureManager2;
      }

      if (this.reloadableTextureImpl != null && this.y == i6) {
         return true;
      } else {
         DiscordAvatarRenderer.ReloadableTextureImpl reloadableTextureImpl2 = new DiscordAvatarRenderer.ReloadableTextureImpl(this.identifier, picture3, i6);

         try {
            textureManager2.registerTexture(this.identifier, (ReloadableTexture)reloadableTextureImpl2);
         } catch (RuntimeException e) {
            reloadableTextureImpl2.close();
            this.picture = null;
            this.reloadableTextureImpl = null;
            this.y = 0;
            this.longValue = System.nanoTime() + LONG_VALUE;
            ClientLog.errorOnce("Discord", "Avatar upload failed; the account card keeps the game head", e);
            return false;
         }

         this.reloadableTextureImpl = reloadableTextureImpl2;
         this.y = i6;
         ClientLog.debug("Discord", "Prepared the linked avatar at {} pixels", i6);
         return true;
      }
   }

   private void download(DiscordAvatarClient discordAvatarClient2, String text3) {
      this.flag = true;
      String text4 = discordAvatarClient2.avatarUrl(128);
      Thread.ofPlatform().daemon().name("Larp-Discord-Avatar").start(() -> {
         try {
            byte[] bs = HttpsJsonClient.getWithAccept(text4, 262144, "image/png");
            validatePng(bs);
            CrosshairSettings.PictureOriginal pictureOriginal = CrosshairSettings.readPng(new ByteArrayInputStream(bs));
            if (text3.equals(this.text)) {
               this.picture = pictureOriginal.picture();
            }
         } catch (Exception e2) {
            this.longValue = System.nanoTime() + LONG_VALUE;
            ClientLog.errorOnce("Discord", "Avatar download failed; the account card keeps the game head", e2);
         } finally {
            this.flag = false;
         }
      });
   }

   private static void validatePng(byte[] bs2) throws IOException {
      if (bs2.length < 24) {
         throw new IOException("Avatar response is not a PNG");
      } else {
         ByteBuffer buffer = ByteBuffer.wrap(bs2);
         if (buffer.getLong() == -8552249625308161526L && buffer.getInt() == 13 && buffer.getInt() == 1229472850) {
            int i7 = buffer.getInt();
            int i8 = buffer.getInt();
            if (i7 < 1 || i8 < 1 || i7 > 512 || i8 > 512) {
               throw new IOException("Avatar is " + i7 + "x" + i8 + "; at most 512 per side");
            }
         } else {
            throw new IOException("Avatar response is not a PNG");
         }
      }
   }

   private static int[] scalePixels(CrosshairSettings.Picture picture4, int i9) {
      int i10 = picture4.width();
      int i11 = picture4.height();
      int[] is2 = new int[i9 * i9];

      for (int i12 = 0; i12 < i9; i12++) {
         int i13 = i12 * i11 / i9;
         int i14 = Math.max(i13 + 1, (i12 + 1) * i11 / i9);

         for (int i15 = 0; i15 < i9; i15++) {
            int i16 = i15 * i10 / i9;
            int i17 = Math.max(i16 + 1, (i15 + 1) * i10 / i9);
            long l = 0L;
            long l2 = 0L;
            long l3 = 0L;
            long l4 = 0L;
            int i18 = 0;

            for (int i19 = i13; i19 < i14; i19++) {
               for (int i20 = i16; i20 < i17; i20++) {
                  int i21 = picture4.pixels()[i19 * i10 + i20];
                  int i22 = i21 >>> 24;
                  l += i22;
                  l2 += (i21 >> 16 & 0xFF) * i22;
                  l3 += (i21 >> 8 & 0xFF) * i22;
                  l4 += (i21 & 0xFF) * i22;
                  i18++;
               }
            }

            is2[i12 * i9 + i15] = l == 0L
               ? 0
               : (int)(l / i18) << 24 | (int)(l2 / l) << 16 | (int)(l3 / l) << 8 | (int)(l4 / l);
         }
      }

      return is2;
   }

   private static final class ReloadableTextureImpl extends ReloadableTexture {
      private final CrosshairSettings.Picture picture;
      private final int intValue;

      ReloadableTextureImpl(Identifier id2, CrosshairSettings.Picture picture5, int i23) {
         super(id2);
         this.picture = picture5;
         this.intValue = i23;
      }

      @Override
      public TextureContents loadContents(ResourceManager resourceManager) {
         int[] is3 = DiscordAvatarRenderer.scalePixels(this.picture, this.intValue);
         NativeImage nativeImage = new NativeImage(this.intValue, this.intValue, false);

         try {
            double d = this.intValue / 2.0;

            for (int i24 = 0; i24 < this.intValue; i24++) {
               for (int i25 = 0; i25 < this.intValue; i25++) {
                  double d2 = d - Math.hypot(i25 + 0.5 - d, i24 + 0.5 - d);
                  int i26 = is3[i24 * this.intValue + i25];
                  int i27 = (int)Math.round((i26 >>> 24) * Math.clamp(d2 + 0.5, 0.0, 1.0));
                  nativeImage.setColorArgb(i25, i24, i27 << 24 | i26 & 16777215);
               }
            }

            return new TextureContents(nativeImage, new TextureResourceMetadata(true, true, MipmapStrategy.MEAN, 0.0F));
         } catch (RuntimeException e3) {
            nativeImage.close();
            throw e3;
         }
      }
   }
}
