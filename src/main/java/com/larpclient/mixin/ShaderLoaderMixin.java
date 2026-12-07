package com.larpclient.mixin;

import com.larpclient.BloomQuality;
import com.larpclient.FlameParticles;
import com.larpclient.HandEffectRenderer;
import com.larpclient.KnifeAssets;
import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.client.gl.ShaderLoader.Definitions;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.profiler.Profiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ShaderLoader.class})
public class ShaderLoaderMixin {
   @Inject(
      method = {"apply(Lnet/minecraft/client/gl/ShaderLoader$Definitions;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V"},
      at = {@At("TAIL")}
   )
   private void onApply(Definitions definitions, ResourceManager resourceManager, Profiler profiler2, CallbackInfo callbackInfo) {
      BloomQuality.cleanup();
      FlameParticles.reset();
      HandEffectRenderer.close();
      KnifeAssets.load();
   }
}
