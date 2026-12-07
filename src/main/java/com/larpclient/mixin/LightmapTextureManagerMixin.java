package com.larpclient.mixin;

import com.larpclient.LightmapTintEffect;
import com.larpclient.module.WorldColor;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LightmapTextureManager.class})
public abstract class LightmapTextureManagerMixin {
   @Shadow
   private boolean dirty;
   @Unique
   private int intValue = -1;
   @Unique
   private float floatValue;
   @Unique
   private Object lock;

   @Inject(
      method = {"update(F)V"},
      at = {@At("HEAD")}
   )
   private void onUpdate(float f, CallbackInfo callbackInfo) {
      WorldColor worldColor = WorldColor.getWorldColor();
      boolean flag = worldColor != null && worldColor.isRuntimeActive();
      int i = flag ? worldColor.ambientColor.getValue() : -1;
      float f2 = flag ? worldColor.ambientStrength.getValue().floatValue() : 0.0F;
      ClientWorld world2 = MinecraftClient.getInstance().world;
      if (world2 != this.lock || i != this.intValue || f2 != this.floatValue) {
         this.dirty = true;
         this.lock = world2;
         this.intValue = i;
         this.floatValue = f2;
      }
   }

   @WrapOperation(
      method = {"update(F)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V"
      )}
   )
   private void wrapUpdate(RenderPass renderPass, RenderPipeline renderPipeline, Operation<Void> operation) {
      RenderPipeline renderPipeline2 = LightmapTintEffect.tintPipeline(renderPipeline, this.intValue, this.floatValue);
      operation.call(new Object[]{renderPass, renderPipeline2});
      LightmapTintEffect.bindUniforms(renderPass, renderPipeline2);
   }
}
