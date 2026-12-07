package com.larpclient;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.LongPredicate;
import net.minecraft.util.math.ChunkPos;

public final class CandidateGroup {
   public static final int INT_VALUE = 8192;
   private final Map<Long, CandidateGroup.Shape[]> z = new LinkedHashMap<>();
   private final Set<Long> longSet = new HashSet<>();
   private final Set<Long> longSet2 = new HashSet<>();
   private final Set<Long> longSet3 = new HashSet<>();
   private int x;
   private int intValue;

   public void clear() {
      this.z.clear();
      this.longSet.clear();
      this.longSet2.clear();
      this.longSet3.clear();
      this.x = 0;
   }

   public void remove(long l) {
      this.z.remove(l);
      this.longSet.remove(l);
      this.longSet2.remove(l);
      this.longSet3.remove(l);
   }

   public static boolean isUniform(CandidateGroup.Shape[] shapes, int i, int i2) {
      for (int i3 = 1; i3 <= Math.min(i, shapes.length - 1); i3++) {
         int i4 = (i2 + i3 - 1) * 16;
         int i5 = i4 + 15;
         if (i5 >= -64 && i4 <= 184 && i5 < 62 && shapes[i3] == CandidateGroup.Shape.ZEROED_PRESENT) {
            return true;
         }
      }

      return false;
   }

   public boolean recordSection(int i6, int i7, int i8, int i9, BitSet bitSet, BitSet bitSet2, List<CandidateGroup.Shape> list) {
      if (i8 > 0 && i8 <= 256) {
         if (i8 != this.x || i9 != this.intValue) {
            this.clear();
            this.x = i8;
            this.intValue = i9;
         }

         long l2 = ChunkPos.toLong(i6, i7);
         int i10 = !this.z.containsKey(l2) && this.z.size() >= 8192 ? 1 : 0;
         if (i10 != 0) {
            this.remove(this.z.keySet().iterator().next());
         }

         CandidateGroup.Shape[] shapes2 = this.z.computeIfAbsent(l2, arg -> {
            CandidateGroup.Shape[] shapes3 = new CandidateGroup.Shape[this.x + 2];
            Arrays.fill(shapes3, CandidateGroup.Shape.UNKNOWN);
            return shapes3;
         });
         int i11 = 0;

         for (int i12 = 0; i12 < shapes2.length; i12++) {
            if (bitSet != null && bitSet.get(i12)) {
               shapes2[i12] = i11 < list.size() ? list.get(i11) : CandidateGroup.Shape.UNKNOWN;
               i11++;
            } else if (bitSet2 != null && bitSet2.get(i12)) {
               shapes2[i12] = CandidateGroup.Shape.EMPTY_MASK;
            }
         }

         int i13 = isUniform(shapes2, this.x, this.intValue) && this.longSet.add(l2) ? 1 : 0;
         return i13 != 0 || i10 != 0;
      } else {
         return false;
      }
   }

   public Set<Long> copyOf2() {
      return Set.copyOf(this.longSet);
   }

   public Set<Long> copyOf() {
      return Set.copyOf(this.longSet3);
   }

   public int size() {
      return this.z.size();
   }

   public static CandidateGroup.Shape classify(byte[] bs) {
      if (bs != null && bs.length == 2048) {
         byte b = 1;
         byte b2 = 1;

         for (byte b3 : bs) {
            b = (byte)(b & (b3 == 0 ? 1 : 0));
            b2 = (byte)(b2 & (b3 == -1 ? 1 : 0));
            if (b == 0 && b2 == 0) {
               return CandidateGroup.Shape.NORMAL;
            }
         }

         return b != 0 ? CandidateGroup.Shape.ZEROED_PRESENT : CandidateGroup.Shape.UNIFORM_MAX;
      } else {
         return CandidateGroup.Shape.UNKNOWN;
      }
   }

   public static List<List<Long>> floodFill(Set<Long> set) {
      TreeSet treeSet = new TreeSet<>(set);
      ArrayList list2 = new ArrayList();

      while (!treeSet.isEmpty()) {
         long l3 = (Long)treeSet.iterator().next();
         treeSet.remove(l3);
         ArrayDeque queue = new ArrayDeque();
         queue.add(l3);
         ArrayList list3 = new ArrayList();

         while (!queue.isEmpty()) {
            long l4 = (Long)queue.removeFirst();
            list3.add(l4);
            ChunkPos chunkPos = new ChunkPos(l4);

            for (int i14 = -2; i14 <= 2; i14++) {
               for (int i15 = -2; i15 <= 2; i15++) {
                  if (i14 != 0 || i15 != 0) {
                     long l5 = ChunkPos.toLong(chunkPos.x + i14, chunkPos.z + i15);
                     if (treeSet.remove(l5)) {
                        queue.addLast(l5);
                     }
                  }
               }
            }
         }

         list2.add(List.copyOf(list3));
      }

      return List.copyOf(list2);
   }

   public static long representative(List<Long> list4, int i16, int i17) {
      if (list4.isEmpty()) {
         throw new IllegalArgumentException("Empty candidate group");
      } else {
         return list4.stream().min(Comparator.<Long>comparingDouble(arg2 -> {
            ChunkPos chunkPos2 = new ChunkPos(arg2);
            double d = (double)chunkPos2.x - i16;
            double d2 = (double)chunkPos2.z - i17;
            return d * d + d2 * d2;
         }).thenComparingLong(Long::longValue)).orElseThrow();
      }
   }

   public List<Long> pickCandidates(int i18, int i19, int i20) {
      ArrayList list5 = new ArrayList();

      for (List list6 : floodFill(this.longSet)) {
         if (list6.size() >= i18) {
            boolean flag = list6.stream().anyMatch(this.longSet2::contains);
            this.longSet2.addAll(list6);
            if (!flag) {
               long l6 = representative(list6, i19, i20);
               if (this.longSet3.add(l6)) {
                  list5.add(l6);
               }
            }
         }
      }

      return List.copyOf(list5);
   }

   public boolean retain(LongPredicate longPredicate) {
      byte b4 = 0;

      for (long l7 : List.copyOf(this.z.keySet())) {
         if (!longPredicate.test(l7)) {
            this.remove(l7);
            b4 = 1;
         }
      }

      return b4 != 0;
   }

   public static enum Shape {
      UNKNOWN,
      EMPTY_MASK,
      ZEROED_PRESENT,
      UNIFORM_MAX,
      NORMAL;
   }
}
