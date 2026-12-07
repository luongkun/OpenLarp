package com.larpclient.mixin;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.PlayerSkinTextureDownloader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({PlayerSkinTextureDownloader.class})
public interface PlayerSkinTextureDownloaderInvoker {
   @Invoker("remapTexture")
   static NativeImage larpProcessSkin(NativeImage nativeImage, String text) {
      throw new AssertionError("Mixin invoker");
   }
}
