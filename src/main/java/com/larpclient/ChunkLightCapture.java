package com.larpclient;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents.AfterClientWorldChange;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.LightData;
import net.minecraft.util.math.ChunkPos;

public final class ChunkLightCapture {
   private static final ChunkSectionCache CHUNK_SECTION_CACHE = new ChunkSectionCache();
   private static ClientWorld clientWorld;
   private static boolean flag;

   public static void register() {
      if (!flag) {
         flag = true;
         ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((AfterClientWorldChange)(arg, arg2) -> cacheFor(arg2));
         ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(arg, arg2) -> {
            if (arg == clientWorld) {
               CHUNK_SECTION_CACHE.remove(arg2.getPos().toLong());
            }
         });
         ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(arg, arg2) -> {
            CHUNK_SECTION_CACHE.clear();
            clientWorld = null;
         });
      }
   }

   public static ChunkSectionCache cacheFor(ClientWorld world2) {
      if (world2 != clientWorld) {
         CHUNK_SECTION_CACHE.clear();
         clientWorld = world2;
      }

      return CHUNK_SECTION_CACHE;
   }

   public static void onLightUpdate(ClientWorld world3, int i, int i2, LightData lightData) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (world3 != null && client2.world == world3 && client2.player != null && client2.isOnThread()) {
         try {
            ChunkPos chunkPos = client2.player.getChunkPos();
            ChunkSectionCache chunkSectionCache = cacheFor(world3);
            chunkSectionCache.retain(
               arg3 -> {
                  ChunkPos chunkPos2 = new ChunkPos(arg3);
                  return Math.abs((long)chunkPos2.x - chunkPos.x) <= 12L
                     && Math.abs((long)chunkPos2.z - chunkPos.z) <= 12L
                     && world3.getChunkManager().getWorldChunk(chunkPos2.x, chunkPos2.z) != null;
               }
            );
            if (Math.abs((long)i - chunkPos.x) > 12L || Math.abs((long)i2 - chunkPos.z) > 12L || world3.getChunkManager().getWorldChunk(i, i2) == null) {
               return;
            }

            chunkSectionCache.recordSection(i, i2, (world3.getBottomY() >> 4) - 1, lightData.getInitedBlock(), lightData.getUninitedBlock(), lightData.getBlockNibbles());
         } catch (RuntimeException e) {
            ClientLog.errorOnce("BaseFinding", "Received light capture failed; ordinary block scans remain available", e);
         }
      }
   }

   private ChunkLightCapture() {
   }
}
