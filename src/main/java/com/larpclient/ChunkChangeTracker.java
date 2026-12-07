package com.larpclient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.LongPredicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class ChunkChangeTracker {
   public static final int INT_VALUE = 625;
   public static final int INT_VALUE2 = 4096;
   private static final byte[] BYTES = new byte[2048];
   private final LinkedHashMap<Long, byte[][]> linkedHashMap = new LinkedHashMap<>();
   private final LinkedHashMap<Long, ChunkChangeTracker.Change> changeByLong = new LinkedHashMap<>();

   public void clear() {
      this.linkedHashMap.clear();
      this.changeByLong.clear();
   }

   public int size2() {
      return this.linkedHashMap.size();
   }

   public int size() {
      return this.changeByLong.size();
   }

   public boolean hasChunk(long l) {
      return this.linkedHashMap.containsKey(l);
   }

   public void removeChunk(long l2) {
      this.linkedHashMap.remove(l2);
      this.changeByLong.values().removeIf(arg -> ChunkPos.toLong(arg.pos().getX() >> 4, arg.pos().getZ() >> 4) == l2);
   }

   public void retain(LongPredicate longPredicate) {
      this.linkedHashMap.keySet().removeIf(arg2 -> !longPredicate.test(arg2));
      this.changeByLong.values().removeIf(arg2 -> !longPredicate.test(ChunkPos.toLong(arg2.pos().getX() >> 4, arg2.pos().getZ() >> 4)));
   }

   public void recordSection(int i, int i2, int i3, BitSet bitSet, BitSet bitSet2, List<byte[]> list, boolean flag) {
      long l3 = ChunkPos.toLong(i, i2);
      if (flag) {
         this.removeChunk(l3);
      }

      byte[][] bs = this.linkedHashMap.computeIfAbsent(l3, arg3 -> new byte[4][]);

      while (this.linkedHashMap.size() > 625) {
         this.removeChunk(this.linkedHashMap.keySet().iterator().next());
      }

      int i4 = 0;

      for (int i5 = bitSet.nextSetBit(0); i5 >= 0; i5 = bitSet.nextSetBit(i5 + 1)) {
         byte[] bs2 = i4 < list.size() ? list.get(i4) : null;
         i4++;
         int i6 = i3 + i5;
         if (i6 >= -4 && i6 < 0 && bs2 != null && bs2.length == 2048) {
            this.diffSection(bs, i, i2, i6, bs2, !flag);
         }
      }

      for (int i7 = bitSet2.nextSetBit(0); i7 >= 0; i7 = bitSet2.nextSetBit(i7 + 1)) {
         int i8 = i3 + i7;
         if (i8 >= -4 && i8 < 0) {
            this.diffSection(bs, i, i2, i8, BYTES, !flag);
         }
      }
   }

   private void diffSection(byte[][] bs3, int i9, int i10, int i11, byte[] bs4, boolean flag2) {
      byte[] bs5 = bs3[i11 + 4];
      if (flag2 && bs5 != null && !Arrays.equals(bs5, bs4)) {
         for (int i12 = 0; i12 < 4096; i12++) {
            int i13 = (i12 & 1) * 4;
            int i14 = bs5[i12 >> 1] >> i13 & 15;
            int i15 = bs4[i12 >> 1] >> i13 & 15;
            if (i14 != i15) {
               BlockPos pos2 = new BlockPos((i9 << 4) + (i12 & 15), (i11 << 4) + (i12 >> 8), (i10 << 4) + (i12 >> 4 & 15));
               this.changeByLong.put(pos2.asLong(), new ChunkChangeTracker.Change(pos2, i14, i15));
               if (this.changeByLong.size() > 4096) {
                  this.changeByLong.remove(this.changeByLong.keySet().iterator().next());
               }
            }
         }
      }

      bs3[i11 + 4] = bs4 == BYTES ? BYTES : (byte[])bs4.clone();
   }

   public List<ChunkChangeTracker.Change> drain(int i16) {
      ArrayList list2 = new ArrayList();
      Iterator it = this.changeByLong.values().iterator();

      while (list2.size() < i16 && it.hasNext()) {
         list2.add((ChunkChangeTracker.Change)it.next());
         it.remove();
      }

      return List.copyOf(list2);
   }

   public record Change(BlockPos pos, int before, int after) {
   }
}
