package com.larpclient.mixin;

import com.larpclient.module.Performance;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.ChunkBuilderMode;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({WorldRenderer.class})
public abstract class WorldRendererUpdateChunksMixin {
   @WrapOperation(
      method = {"updateChunks(Lnet/minecraft/client/render/Camera;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;"
      )}
   )
   private Object wrapUpdateChunks(SimpleOption<?> simpleOption, Operation<Object> operation) {
      Object obj = operation.call(new Object[]{simpleOption});
      return simpleOption == MinecraftClient.getInstance().options.getChunkBuilderMode() ? Performance.chunkBuilderMode((ChunkBuilderMode)obj) : obj;
   }
}
