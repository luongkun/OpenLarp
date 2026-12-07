package com.larpclient.mixin.render.terrain;

import com.larpclient.WetReflectionEffect;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.render.SectionRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({SectionRenderState.class})
public abstract class SectionRenderStateMixin {
   @Redirect(
      method = {"renderSection(Lnet/minecraft/client/render/BlockRenderLayerGroup;Lnet/minecraft/client/gl/GpuSampler;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V"
      )}
   )
   private void redirectRenderSection(RenderPass renderPass, RenderPipeline renderPipeline) {
      RenderPipeline renderPipeline2 = WetReflectionEffect.terrainPipeline(renderPipeline);
      renderPass.setPipeline(renderPipeline2);
      WetReflectionEffect.bindUniforms(renderPass, renderPipeline2);
   }
}
