package com.larpclient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Base64;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

public final class SkinImageValidation {
   public static NativeImage decode(String text, boolean flag) throws IOException {
      if (text.isEmpty()) {
         return null;
      } else if (text.length() > 175000) {
         throw new IOException("PNG exceeds 128 KiB");
      } else {
         byte[] bs = Base64.getDecoder().decode(text);
         validate(bs, flag);
         return NativeImage.read(new ByteArrayInputStream(bs));
      }
   }

   public static void validate(byte[] bs2, boolean flag2) throws IOException {
      if (bs2.length >= 33 && bs2.length <= 131072) {
         ByteBuffer buffer = ByteBuffer.wrap(bs2);
         if (buffer.getLong() == -8552249625308161526L && buffer.getInt() == 13 && buffer.getInt() == 1229472850) {
            int i = buffer.getInt();
            int i2 = buffer.getInt();
            if (flag2 ? i != 64 || i2 != 64 : i < 64 || i > 512 || i2 * 2 != i || (i & i - 1) != 0) {
               throw new IOException(flag2 ? "Skin must be 64x64 PNG" : "Cape must be 64x32, 128x64, 256x128 or 512x256 PNG");
            }
         } else {
            throw new IOException("Expected PNG");
         }
      } else {
         throw new IOException("PNG must be at most 128 KiB");
      }
   }

   public static Identifier register(String text2, NativeImage nativeImage) {
      if (nativeImage == null) {
         return null;
      } else {
         Identifier id = Identifier.of("larp-client", "appearance/" + text2);
         MinecraftClient.getInstance().getTextureManager().registerTexture(id, new NativeImageBackedTexture(id::toString, nativeImage));
         return id;
      }
   }

   public static void release(Identifier id2) {
      if (id2 != null) {
         MinecraftClient.getInstance().getTextureManager().destroyTexture(id2);
      }
   }
}
