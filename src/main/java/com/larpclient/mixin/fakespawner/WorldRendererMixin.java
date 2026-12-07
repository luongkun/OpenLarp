package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import com.larpclient.RenderCamera;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Collection;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.MobSpawnerBlockEntityRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({WorldRenderer.class})
public abstract class WorldRendererMixin {
   @Shadow
   private ClientWorld world;
   @Shadow
   @Final
   private BlockEntityRenderManager blockEntityRenderManager;

   @WrapMethod(
      method = {"fillBlockEntityRenderStates(Lnet/minecraft/client/render/Camera;FLnet/minecraft/client/render/state/WorldRenderState;)V"}
   )
   private void wrapMethodFillBlockEntityRenderStates(Camera camera, float f, WorldRenderState worldRenderState, Operation<Void> operation) {
      operation.call(new Object[]{camera, f, worldRenderState});
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      if (this.world != null && fakeSpawnerController.isActive()) {
         Collection items = fakeSpawnerController.allSpawners(this.world);
         if (!items.isEmpty()) {
            BlockEntityRenderer blockEntityRenderer = this.blockEntityRenderManager.get((MobSpawnerBlockEntity)items.iterator().next());
            if (blockEntityRenderer != null) {
               Collection items2 = fakeSpawnerController.spawnersInRange(this.world, camera.getCameraPos(), blockEntityRenderer.getRenderDistance());
               LongOpenHashSet longOpenHashSet = new LongOpenHashSet();
               worldRenderState.blockEntityRenderStates
                  .removeIf(arg -> fakeSpawnerController.isFakeAt(arg.pos) && !blockEntityRenderer.rendersOutsideBoundingBox() && !RenderCamera.getY().isVisible(new Box(arg.pos)));

               for (BlockEntityRenderState blockEntityRenderState : worldRenderState.blockEntityRenderStates) {
                  if (fakeSpawnerController.isFakeAt(blockEntityRenderState.pos)) {
                     longOpenHashSet.add(blockEntityRenderState.pos.asLong());
                  }
               }

               int i2 = 0;

               for (BlockEntity blockEntity : (Iterable<BlockEntity>) (Iterable<?>) items2) {
                  BlockPos pos2 = blockEntity.getPos();
                  if (!blockEntity.isRemoved() && this.world.isChunkLoaded(pos2) && fakeSpawnerController.isFakeAt(pos2)) {
                     BlockEntityRenderer blockEntityRenderer2 = this.blockEntityRenderManager.get(blockEntity);
                     if (blockEntityRenderer2 != null
                        && blockEntityRenderer2.isInRenderDistance(blockEntity, camera.getCameraPos())
                        && (blockEntityRenderer2.rendersOutsideBoundingBox() || RenderCamera.getY().isVisible(new Box(pos2)))) {
                        if (longOpenHashSet.contains(pos2.asLong())) {
                           i2++;
                        } else {
                           BlockEntityRenderState blockEntityRenderState2 = this.blockEntityRenderManager.getRenderState(blockEntity, f, null);
                           if (blockEntityRenderState2 != null) {
                              worldRenderState.blockEntityRenderStates.add(blockEntityRenderState2);
                              i2++;
                           }
                        }
                     }
                  }
               }

               fakeSpawnerController.countRenders(items2.size(), i2);

               for (BlockEntityRenderState blockEntityRenderState3 : worldRenderState.blockEntityRenderStates) {
                  if (blockEntityRenderState3 instanceof MobSpawnerBlockEntityRenderState mobSpawnerBlockEntityRenderState && mobSpawnerBlockEntityRenderState.displayEntityRenderState != null && fakeSpawnerController.isFakeAt(blockEntityRenderState3.pos)) {
                     int i3 = LightmapTextureManager.getBlockLightCoordinates(blockEntityRenderState3.lightmapCoordinates);
                     int i4 = LightmapTextureManager.getSkyLightCoordinates(blockEntityRenderState3.lightmapCoordinates);

                     for (Direction direction : Direction.values()) {
                        BlockPos pos3 = blockEntityRenderState3.pos.offset(direction);
                        if (this.world.isChunkLoaded(pos3)) {
                           int i = WorldRenderer.getLightmapCoordinates(this.world, pos3);
                           i3 = Math.max(i3, LightmapTextureManager.getBlockLightCoordinates(i));
                           i4 = Math.max(i4, LightmapTextureManager.getSkyLightCoordinates(i));
                        }
                     }

                     blockEntityRenderState3.lightmapCoordinates = LightmapTextureManager.pack(i3, i4);
                     mobSpawnerBlockEntityRenderState.displayEntityRenderState.light = blockEntityRenderState3.lightmapCoordinates;
                  }
               }
            }
         }
      }
   }
}
