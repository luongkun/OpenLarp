package com.larpclient.mixin;

import com.larpclient.GlyphTextureRegistry;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.client.gui.render.state.GlyphGuiElementRenderState;
import net.minecraft.client.texture.TextureSetup;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({GlyphGuiElementRenderState.class})
public abstract class GlyphGuiElementRenderStateMixin {
   @Shadow
   @Final
   private TextDrawable renderable;

   @Inject(
      method = {"textureSetup()Lnet/minecraft/client/texture/TextureSetup;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onTextureSetup(CallbackInfoReturnable<TextureSetup> callbackInfoReturnable) {
      GpuTextureView gpuTextureView = this.renderable.textureView();
      GpuTexture gpuTexture = gpuTextureView.texture();
      if (gpuTexture.getFormat() == TextureFormat.RED8 && GlyphTextureRegistry.contains(gpuTexture)) {
         callbackInfoReturnable.setReturnValue(TextureSetup.withLightmap(gpuTextureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR)));
      }
   }
}
