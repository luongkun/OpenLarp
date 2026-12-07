package com.larpclient;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.util.math.ChunkPos;

public final class FindingZoneBounds {
   public static List<FindingZoneBounds.Snapshot> split(Set<Long> set, int i) {
      if (i >= 0 && i <= 4 && set.size() <= 1024) {
         TreeSet treeSet = new TreeSet<>(set);
         ArrayList list = new ArrayList();

         while (!treeSet.isEmpty()) {
            HashSet set2 = new HashSet();
            ArrayDeque queue = new ArrayDeque();
            long l = (Long)treeSet.first();
            treeSet.remove(l);
            queue.add(l);
            double d = 0.0;
            double d2 = 0.0;

            while (!queue.isEmpty()) {
               long l2 = (Long)queue.removeFirst();
               set2.add(l2);
               ChunkPos chunkPos = new ChunkPos(l2);
               d += chunkPos.getStartX() + 8.0;
               d2 += chunkPos.getStartZ() + 8.0;

               for (int i2 = -i; i2 <= i; i2++) {
                  for (int i3 = -i; i3 <= i; i3++) {
                     long l3 = ChunkPos.toLong(chunkPos.x + i2, chunkPos.z + i3);
                     if (treeSet.remove(l3)) {
                        queue.addLast(l3);
                     }
                  }
               }
            }

            list.add(new FindingZoneBounds.Snapshot(Set.copyOf(set2), d / set2.size(), d2 / set2.size()));
         }

         return List.copyOf(list);
      } else {
         throw new IllegalArgumentException("Invalid finding zone bounds");
      }
   }

   private FindingZoneBounds() {
   }

   public record Snapshot(Set<Long> members, double x, double z) {
   }
}
