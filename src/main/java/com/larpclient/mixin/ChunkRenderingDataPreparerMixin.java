package com.larpclient.mixin;

import com.larpclient.BlockSphereIterator;
import com.larpclient.ViewController;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicReferenceArray;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BuiltChunkStorage;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.ChunkRenderingDataPreparer;
import net.minecraft.client.render.ChunkRenderingDataPreparer.ChunkInfo;
import net.minecraft.client.render.chunk.ChunkBuilder.BuiltChunk;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChunkRenderingDataPreparer.class})
public abstract class ChunkRenderingDataPreparerMixin {
   @Shadow
   private BuiltChunkStorage builtChunkStorage;
   @Unique
   private boolean flag;
   @Unique
   private volatile LongOpenHashSet longOpenHashSet;
   @Unique
   private volatile BlockPos blockPos;

   @Shadow
   public abstract void scheduleTerrainUpdate();

   @Inject(
      method = {"updateSectionOcclusionGraph(ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/Frustum;Ljava/util/List;Lit/unimi/dsi/fastutil/longs/LongOpenHashSet;)V"},
      at = {@At("HEAD")}
   )
   private void onUpdateSectionOcclusionGraph(CallbackInfo callbackInfo) {
      boolean flag2 = ViewController.isFreecam();
      if (flag2 != this.flag) {
         this.scheduleTerrainUpdate();
      }

      this.flag = flag2;
   }

   @Inject(
      method = {"updateTerrain(ZLnet/minecraft/client/render/Camera;Lnet/minecraft/util/math/Vec3d;Lit/unimi/dsi/fastutil/longs/LongOpenHashSet;)V"},
      at = {@At("HEAD")}
   )
   private void onUpdateTerrain(boolean flag3, Camera camera, Vec3d vec, LongOpenHashSet longOpenHashSet2, CallbackInfo callbackInfo2) {
      LongOpenHashSet longOpenHashSet3 = null;
      ClientWorld world2 = MinecraftClient.getInstance().world;
      if (this.flag && world2 != null) {
         longOpenHashSet3 = new LongOpenHashSet();
         AtomicReferenceArray atomicReferenceArray = world2.getChunkManager().chunks.chunks;

         for (int i = 0; i < atomicReferenceArray.length(); i++) {
            WorldChunk worldChunk = (WorldChunk)atomicReferenceArray.get(i);
            if (worldChunk != null) {
               ChunkPos chunkPos = worldChunk.getPos();
               if (world2.getChunkManager().getChunk(chunkPos.x, chunkPos.z, ChunkStatus.FULL, false) == worldChunk) {
                  longOpenHashSet3.add(chunkPos.toLong());
               }
            }
         }
      }

      this.blockPos = camera.getBlockPos().toImmutable();
      this.longOpenHashSet = longOpenHashSet3;
   }

   @Inject(
      method = {"scheduleLater(Lnet/minecraft/client/render/Camera;Ljava/util/Queue;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onScheduleLater(Camera camera2, Queue<ChunkInfo> queue, CallbackInfo callbackInfo3) {
      LongOpenHashSet longOpenHashSet4 = this.longOpenHashSet;
      if (longOpenHashSet4 != null && this.builtChunkStorage != null && this.blockPos != null) {
         HeightLimitView heightLimitView = this.builtChunkStorage.getWorld();
         BlockSphereIterator.forEachInSphere(
            longOpenHashSet4, this.blockPos, this.builtChunkStorage.getViewDistance(), heightLimitView.getBottomSectionCoord(), heightLimitView.getTopSectionCoord(), arg -> {
               BuiltChunk builtChunk = this.builtChunkStorage.getRenderedChunk(ChunkSectionPos.from(arg).getMinPos());
               if (builtChunk != null) {
                  queue.add(ChunkInfoInvoker.larpCreateNode(builtChunk, null, 0));
               }
            }
         );
         callbackInfo3.cancel();
      }
   }

   @Inject(
      method = {"addNeighbors(Lnet/minecraft/util/math/ChunkPos;)V"},
      at = {@At("TAIL")}
   )
   private void onAddNeighbors(CallbackInfo callbackInfo4) {
      if (this.flag) {
         this.scheduleTerrainUpdate();
      }
   }

   @Inject(
      method = {"setStorage(Lnet/minecraft/client/render/BuiltChunkStorage;)V"},
      at = {@At("TAIL")}
   )
   private void onSetStorage(BuiltChunkStorage builtChunkStorage2, CallbackInfo callbackInfo5) {
      this.longOpenHashSet = null;
      this.blockPos = null;
      this.flag = false;
   }
}
