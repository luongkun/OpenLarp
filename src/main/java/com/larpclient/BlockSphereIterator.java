package com.larpclient;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.function.LongConsumer;
import net.minecraft.server.network.ChunkFilter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;

public final class BlockSphereIterator {
   public static void forEachInSphere(LongSet longSet, BlockPos pos, int i, int i2, int i3, LongConsumer longConsumer) {
      int i4 = ChunkSectionPos.getSectionCoord(pos.getX());
      int i5 = ChunkSectionPos.getSectionCoord(pos.getZ());
      int i6 = Math.clamp((long)ChunkSectionPos.getSectionCoord(pos.getY()), i2, i3);
      LongIterator longIterator = longSet.iterator();

      while (longIterator.hasNext()) {
         long l = longIterator.nextLong();
         int i7 = ChunkPos.getPackedX(l);
         int i8 = ChunkPos.getPackedZ(l);
         if (ChunkFilter.isWithinDistanceExcludingEdge(i4, i5, i, i7, i8)) {
            longConsumer.accept(ChunkSectionPos.asLong(i7, i6, i8));
         }
      }
   }

   private BlockSphereIterator() {
   }
}
