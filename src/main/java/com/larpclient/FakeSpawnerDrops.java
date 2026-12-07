package com.larpclient;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.BlockPos;

public final class FakeSpawnerDrops {
   private static Object lock;
   private static final Map<BlockPos, Long> LONG_BY_BLOCK_POS = new HashMap<>();

   private static void prune() {
      ClientWorld world2 = MinecraftClient.getInstance().world;
      if (world2 != lock) {
         lock = world2;
         LONG_BY_BLOCK_POS.clear();
      }

      long l = System.currentTimeMillis();
      LONG_BY_BLOCK_POS.values().removeIf(arg -> arg < l);
   }

   public static void expectDrops(BlockPos pos) {
      prune();
      LONG_BY_BLOCK_POS.put(pos.toImmutable(), System.currentTimeMillis() + 10000L);
   }

   public static void tick() {
      prune();
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.world != null && !LONG_BY_BLOCK_POS.isEmpty()) {
         for (Entity entity2 : client2.world.getEntities()) {
            if (entity2 instanceof ItemEntity itemEntity) {
               maskDrop(itemEntity);
            }
         }
      }
   }

   public static void maskDrop(ItemEntity itemEntity2) {
      prune();
      if (itemEntity2 != null && FakeSpawnerController.getInstance().catalogFor(itemEntity2.getStack().getItem()) != null) {
         for (BlockPos pos2 : LONG_BY_BLOCK_POS.keySet()) {
            if (itemEntity2.squaredDistanceTo(pos2.getX() + 0.5, pos2.getY() + 0.5, pos2.getZ() + 0.5) < 4.0) {
               Sha256Digest.setRealPurchase(itemEntity2.getStack(), true);
               return;
            }
         }
      }
   }
}
