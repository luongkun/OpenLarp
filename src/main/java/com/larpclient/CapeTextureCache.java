package com.larpclient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.PlayerSkinTextureDownloader;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.AssetInfo.TextureAsset;

public final class CapeTextureCache {
   private static final long LONG_VALUE = 30000000000L;
   private static final Map<String, CompletableFuture<TextureAsset>> COMPLETABLE_FUTURE_BY_STRING = new HashMap<>();
   private static final Map<String, Long> LONG_BY_STRING = new HashMap<>();
   private static PlayerSkinTextureDownloader playerSkinTextureDownloader;

   public static CompletableFuture<TextureAsset> download(CapeCatalog.Snapshot snapshot) {
      CompletableFuture future = COMPLETABLE_FUTURE_BY_STRING.get(snapshot.hash());
      if (future == null || future.isCompletedExceptionally() && isRetryAllowed(snapshot)) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         if (playerSkinTextureDownloader == null) {
            playerSkinTextureDownloader = new PlayerSkinTextureDownloader(client2.getNetworkProxy(), client2.getTextureManager(), client2);
         }

         Identifier id = Identifier.of("larp-client", "capes/" + snapshot.hash());
         Path path = client2.runDirectory.toPath().resolve("config/larp-client/capes").resolve(snapshot.hash() + ".png");
         ClientLog.debug("Capes", "Loading {} from cache or {}", snapshot.label(), snapshot.url());
         CompletableFuture future2 = playerSkinTextureDownloader.downloadAndRegisterTexture(id, path, snapshot.url(), false).whenCompleteAsync((arg, arg2) -> {
            if (arg2 != null) {
               onDownloadFailed(snapshot, path, arg2);
            }
         }, client2);
         COMPLETABLE_FUTURE_BY_STRING.put(snapshot.hash(), future2);
         LONG_BY_STRING.remove(snapshot.hash());
         return future2;
      } else {
         return future;
      }
   }

   public static TextureAsset textureFor(CapeCatalog.Snapshot snapshot2) {
      CompletableFuture future3 = download(snapshot2);
      return future3.isDone() && !future3.isCompletedExceptionally() ? (TextureAsset)future3.join() : null;
   }

   private static boolean isRetryAllowed(CapeCatalog.Snapshot snapshot3) {
      Long longValue = LONG_BY_STRING.get(snapshot3.hash());
      return longValue == null || System.nanoTime() - longValue >= 30000000000L;
   }

   private static void onDownloadFailed(CapeCatalog.Snapshot snapshot4, Path path2, Throwable t) {
      LONG_BY_STRING.put(snapshot4.hash(), System.nanoTime());
      CompletableFuture.runAsync(() -> {
         try {
            Files.deleteIfExists(path2);
         } catch (Exception e) {
         }
      }, Util.getDownloadWorkerExecutor().named("larpCapeCache"));
      ClientLog.errorOnce("Capes", "Download or decode failed for " + snapshot4.label() + "; retrying", t);
   }

   private CapeTextureCache() {
   }
}
