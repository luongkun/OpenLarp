package com.larpclient.mixin;

import com.larpclient.ClientLog;
import com.larpclient.RenderCamera;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.memory.ObjectAllocator;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({WorldRenderer.class})
public class WorldRendererRenderMixin {
   @Unique
   private static boolean flag;

   @Inject(
      method = {"render(Lnet/minecraft/client/util/memory/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"},
      at = {@At("HEAD")}
   )
   private void onRender(
      ObjectAllocator objectAllocator,
      RenderTickCounter renderTickCounter,
      boolean flag2,
      Camera camera,
      Matrix4f matrix,
      Matrix4f matrix2,
      Matrix4f matrix3,
      GpuBufferSlice gpuBufferSlice,
      Vector4f vector4f,
      boolean flag3,
      CallbackInfo callbackInfo
   ) {
      RenderCamera.capture(camera, matrix, matrix2, vector4f);
      if (!flag) {
         flag = true;
         ClientLog.debug("Render", "1.21.11 native world matrices and fog captured");
      }
   }
}
