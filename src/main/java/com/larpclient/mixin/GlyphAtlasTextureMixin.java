package com.larpclient.mixin;

import com.larpclient.ClientLog;
import com.larpclient.GlyphTextureRegistry;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.util.function.Supplier;
import net.minecraft.client.font.GlyphAtlasTexture;
import net.minecraft.client.font.TextRenderLayerSet;
import net.minecraft.client.texture.AbstractTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GlyphAtlasTexture.class})
public abstract class GlyphAtlasTextureMixin extends AbstractTexture {
   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void onInit(Supplier<String> supplier, TextRenderLayerSet textRenderLayerSet, boolean flag, CallbackInfo callbackInfo) {
      String text = supplier.get();
      if (GlyphTextureRegistry.isOwned(this.glTexture, text, flag)) {
         this.sampler = RenderSystem.getSamplerCache().get(FilterMode.LINEAR);
         ClientLog.debug("Font", "Linear UI glyph sampling selected for {}", text);
      }
   }
}
