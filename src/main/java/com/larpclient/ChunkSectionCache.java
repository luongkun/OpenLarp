package com.larpclient;

import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongPredicate;
import net.minecraft.util.math.ChunkPos;

public final class ChunkSectionCache {
   public static final int INT_VALUE = -4;
   public static final int x = 8;
   public static final int INT_VALUE2 = 625;
   private final Map<Long, byte[][]> map = new HashMap<>();
   private final Map<Long, BitSet> bitSetByLong = new HashMap<>();
   private final Set<Long> longSet = new HashSet<>();
   private static final byte[] BYTES = new byte[2048];

   public void clear() {
      this.map.clear();
      this.bitSetByLong.clear();
      this.longSet.clear();
   }

   public void remove(long l) {
      this.map.remove(l);
      this.bitSetByLong.remove(l);
      this.longSet.remove(l);
   }

   public void retain(LongPredicate longPredicate) {
      this.map.keySet().removeIf(arg -> !longPredicate.test(arg));
      this.bitSetByLong.keySet().retainAll(this.map.keySet());
      this.longSet.retainAll(this.map.keySet());
   }

   public int size() {
      return this.map.size();
   }

   public Set<Long> drainDirty() {
      Set set2 = Set.copyOf(this.longSet);
      this.longSet.clear();
      return set2;
   }

   public void recordSection(int i, int i2, int i3, BitSet bitSet, BitSet bitSet2, List<byte[]> list) {
      long l2 = ChunkPos.toLong(i, i2);
      if (this.map.containsKey(l2) || this.map.size() < 625) {
         byte[][] bs = this.map.computeIfAbsent(l2, arg2 -> new byte[13][]);
         BitSet bitSet3 = this.bitSetByLong.computeIfAbsent(l2, arg2 -> new BitSet());
         byte b = 0;
         int i4 = 0;

         for (int i5 = bitSet.nextSetBit(0); i5 >= 0; i5 = bitSet.nextSetBit(i5 + 1)) {
            byte[] bs2 = i4 < list.size() ? list.get(i4) : null;
            i4++;
            int i6 = i3 + i5;
            if (i6 >= -4 && i6 <= 8 && bs2 != null && bs2.length == 2048) {
               int i7 = i6 - -4;
               bitSet3.set(i7, hasInterestingLight(bs2));
               if (!Arrays.equals(bs[i7], bs2)) {
                  bs[i7] = (byte[])bs2.clone();
                  b = 1;
               }
            }
         }

         for (int i8 = bitSet2.nextSetBit(0); i8 >= 0; i8 = bitSet2.nextSetBit(i8 + 1)) {
            int i9 = i3 + i8;
            if (i9 >= -4 && i9 <= 8) {
               int i10 = i9 - -4;
               bitSet3.clear(i10);
               if (bs[i10] == null || !Arrays.equals(bs[i10], BYTES)) {
                  bs[i10] = BYTES;
                  b = 1;
               }
            }
         }

         if (b != 0) {
            this.longSet.add(l2);
         }
      }
   }

   private static boolean hasInterestingLight(byte[] bs3) {
      for (byte b2 : bs3) {
         if (isLightLevel(b2 & 15) || isLightLevel((b2 & 255) >> 4)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isLightLevel(int i11) {
      return i11 >= 3 && i11 <= 5;
   }

   public boolean hasSection(int i12, int i13, int i14) {
      BitSet bitSet4 = this.bitSetByLong.get(ChunkPos.toLong(i12, i14));
      return bitSet4 != null && i13 >= -4 && i13 <= 8 && bitSet4.get(i13 - -4);
   }

   public int lightAt(int i15, int i16, int i17) {
      byte[][] bs4 = this.map.get(ChunkPos.toLong(i15 >> 4, i17 >> 4));
      int i18 = i16 >> 4;
      if (bs4 != null && i18 >= -4 && i18 <= 8 && bs4[i18 - -4] != null) {
         int i19 = (i16 & 15) << 8 | (i17 & 15) << 4 | i15 & 15;
         int i20 = bs4[i18 - -4][i19 >> 1] & 255;
         return i20 >> (i19 & 1) * 4 & 15;
      } else {
         return -1;
      }
   }
}
