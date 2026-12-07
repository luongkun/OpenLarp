package com.larpclient.mixin;

import com.larpclient.ViewController;
import com.larpclient.module.Freecam;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({WorldRenderer.class})
public abstract class WorldRendererFillEntityRenderStatesMixin {
   @Unique
   private boolean flag;

   @WrapOperation(
      method = {"fillEntityRenderStates(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;Lnet/minecraft/client/render/RenderTickCounter;Lnet/minecraft/client/render/state/WorldRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/EntityRenderManager;shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z"
      )}
   )
   private boolean wrapFillEntityRenderStates(
      EntityRenderManager entityRenderManager, Entity entity2, Frustum frustum, double d, double d2, double d3, Operation<Boolean> operation
   ) {
      return (!ViewController.isFreecam() || Freecam.isActive() || entity2 != MinecraftClient.getInstance().player)
         && (Boolean)operation.call(new Object[]{entityRenderManager, entity2, frustum, d, d2, d3});
   }

   @Redirect(
      method = {"fillEntityRenderStates(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;Lnet/minecraft/client/render/RenderTickCounter;Lnet/minecraft/client/render/state/WorldRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/WorldRenderer;isRenderingReady(Lnet/minecraft/util/math/BlockPos;)Z"
      )}
   )
   private boolean redirectFillEntityRenderStates(WorldRenderer worldRenderer, BlockPos pos) {
      return ViewController.isFreecam() || worldRenderer.isRenderingReady(pos);
   }

   @WrapOperation(
      method = {"render(Lnet/minecraft/client/util/memory/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/WorldRenderer;updateCamera(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;Z)V"
      )}
   )
   private void wrapRender(WorldRenderer worldRenderer2, Camera camera, Frustum frustum2, boolean flag2, Operation<Void> operation2) {
      boolean flag3 = ViewController.isFreecam();
      if (flag3 != this.flag) {
         worldRenderer2.scheduleTerrainUpdate();
      }

      this.flag = flag3;
      if (!flag3) {
         operation2.call(new Object[]{worldRenderer2, camera, frustum2, flag2});
      } else {
         MinecraftClient client2 = MinecraftClient.getInstance();
         boolean flag4 = client2.chunkCullingEnabled;

         try {
            client2.chunkCullingEnabled = false;
            operation2.call(new Object[]{worldRenderer2, camera, frustum2, flag2});
         } finally {
            client2.chunkCullingEnabled = flag4;
         }
      }
   }
}
