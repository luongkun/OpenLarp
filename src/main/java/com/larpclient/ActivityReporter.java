package com.larpclient;

import com.google.gson.JsonObject;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;

public final class ActivityReporter {
   private static ActivityReporter activityReporter;
   private final ActivityQueueStore activityQueueStore;
   private final CompletableFuture<JsonObject> completableFuture;
   private ActivityCollector activityCollector;
   private long longValue;
   private long longValue2;
   private long longValue3 = -1L;
   private Object lock;
   private boolean flag;

   private ActivityReporter() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      this.activityQueueStore = new ActivityQueueStore(
         FabricLoader.getInstance().getConfigDir().resolve("larp-client/activity.json"),
         arg -> client2.execute(() -> ClientLog.errorOnce("Activity", arg, null))
      );
      this.completableFuture = this.activityQueueStore.getCompletableFuture();
   }

   public static void init() {
   }

   private static long nanoTime() {
      return System.nanoTime() / 1000000L;
   }

   public static void tick(MinecraftClient client3) {
      if (activityReporter != null) {
         activityReporter.tickInternal(client3);
      }
   }

   private void tickInternal(MinecraftClient client4) {
      if (!this.flag && this.completableFuture.isDone()) {
         long l = nanoTime();
         if (this.activityCollector == null) {
            this.activityCollector = new ActivityCollector(
               (arg3, arg4) -> this.activityQueueStore
                  .<CompletableFuture<JsonObject>>supplyAsync(
                     () -> {
                        CloudRequestContext cloudRequestContext = SessionManager.requestContext();
                        if (!cloudRequestContext.hwidHash().equals(arg3)) {
                           throw new AuthException(401, "UNAUTHENTICATED");
                        } else {
                           return PlatformService.x
                              .platformOrigin
                              .send(arg4 == null ? "GET" : "POST", arg4 == null ? "/api/activity/preferences" : "/api/activity", arg4, true, null, cloudRequestContext);
                        }
                     }
                  )
                  .thenCompose(arg2 -> (CompletionStage<JsonObject>)arg2),
               arg2 -> ClientLog.debug("Activity", arg2),
               this.completableFuture.join()
            );
         }

         if (l >= this.longValue) {
            this.longValue = l + 1000L;
            if (this.lock != client4.world) {
               this.lock = client4.world;
               this.activityCollector.clear2();
            }

            ServerInfo serverInfo = client4.getCurrentServerEntry();
            String text = client4.player != null && client4.world != null && !client4.isInSingleplayer() && serverInfo != null ? serverInfo.address : null;
            this.activityCollector.beginSession(SessionManager.statusLine(), text, text != null && !client4.isPaused(), l, System.currentTimeMillis());
            if (l >= this.longValue2 || this.longValue3 != this.activityCollector.getY()) {
               this.longValue3 = this.activityCollector.getY();
               this.longValue2 = l + 30000L;
               this.activityQueueStore.enqueue(this.activityCollector.getJsonObject());
            }
         }
      }
   }

   public static void onEntityDamage(EntityDamageS2CPacket entityDamageS2CPacket) {
      ActivityReporter activityReporter2 = activityReporter;
      MinecraftClient client5 = MinecraftClient.getInstance();
      if (activityReporter2 != null && activityReporter2.activityCollector != null && client5.world != null && client5.player != null) {
         if (activityReporter2.lock != client5.world) {
            activityReporter2.lock = client5.world;
            activityReporter2.activityCollector.clear2();
         }

         if (client5.world.getEntityById(entityDamageS2CPacket.entityId()) instanceof PlayerEntity player2 && player2 != client5.player) {
            activityReporter2.activityCollector.recordDamage(player2.getUuid(), entityDamageS2CPacket.sourceCauseId() == client5.player.getId(), nanoTime());
         }
      }
   }

   public static void onEntityStatus(EntityStatusS2CPacket entityStatusS2CPacket) {
      ActivityReporter activityReporter3 = activityReporter;
      MinecraftClient client6 = MinecraftClient.getInstance();
      if (activityReporter3 != null && activityReporter3.activityCollector != null && client6.world != null && entityStatusS2CPacket.getStatus() == 3) {
         if (activityReporter3.lock != client6.world) {
            activityReporter3.lock = client6.world;
            activityReporter3.activityCollector.clear2();
         }

         if (entityStatusS2CPacket.getEntity(client6.world) instanceof PlayerEntity player3 && player3 != client6.player) {
            activityReporter3.activityCollector.recordKill(player3.getUuid(), nanoTime());
         }
      }
   }

   public static void shutdown() {
      ActivityReporter activityReporter4 = activityReporter;
      if (activityReporter4 != null && activityReporter4.activityCollector != null) {
         activityReporter4.activityCollector.stop();
         activityReporter4.activityQueueStore.enqueue(activityReporter4.activityCollector.getJsonObject());
         activityReporter4.lock = null;
      }
   }

   public static void close() {
      ActivityReporter activityReporter5 = activityReporter;
      if (activityReporter5 != null) {
         shutdown();
         activityReporter5.flag = true;
         activityReporter5.activityQueueStore.close();
      }
   }
}
