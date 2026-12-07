package com.larpclient;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;

public final class BlockChangeEvidence {
   public static final int INT_VALUE = 2048;
   public static final int INT_VALUE2 = 2048;
   public static final int INT_VALUE3 = 64;
   public static final long LONG_VALUE = 600L;
   private final LinkedHashMap<Long, BlockChangeEvidence.Snapshot2> snapshot2ByLong = new LinkedHashMap<>();
   private final ArrayDeque<BlockChangeEvidence.Snapshot> snapshots = new ArrayDeque<>();
   private long longValue = Long.MIN_VALUE;
   private int intValue;
   private long longValue2;
   private long longValue3;
   private long longValue4;
   private long longValue5;
   private long longValue6;
   private long y;
   private long longValue7;
   private long longValue8;
   private long x;

   public void clear() {
      this.snapshot2ByLong.clear();
      this.snapshots.clear();
      this.longValue = Long.MIN_VALUE;
      this.intValue = 0;
      this.longValue2 = this.longValue3 = this.longValue4 = this.longValue5 = this.longValue6 = this.y = this.longValue7 = this.longValue8 = this.x = 0L;
   }

   public void nextTick() {
      this.longValue2++;
   }

   public boolean hasChunk(long l) {
      if (this.longValue != l) {
         this.longValue = l;
         this.intValue = 0;
      }

      return this.intValue < 2048;
   }

   public void setSource(BlockChangeEvidence.Source source2, long l2) {
      this.y = this.y + Math.max(0L, l2);
      if (source2 == BlockChangeEvidence.Source.UPDATE) {
         this.longValue3 = this.longValue3 + Math.max(0L, l2);
      }
   }

   private void append(BlockChangeEvidence.Snapshot snapshot2) {
      if (this.snapshots.size() == 64) {
         this.snapshots.removeFirst();
         this.x++;
      }

      this.snapshots.addLast(snapshot2);
   }

   public void recordValue(long l3, long l4, String text, boolean flag, boolean flag2, BlockChangeEvidence.Source source3, long l5) {
      if (source3 == BlockChangeEvidence.Source.UPDATE) {
         this.longValue3++;
      }

      if (!this.hasChunk(l5)) {
         this.y++;
      } else {
         this.intValue++;
         BlockChangeEvidence.Snapshot2 snapshot22 = this.snapshot2ByLong.get(l3);
         if (snapshot22 != null && l5 - snapshot22.tick() >= 600L) {
            this.snapshot2ByLong.remove(l3);
            this.longValue8++;
            snapshot22 = null;
         }

         if (snapshot22 != null || flag) {
            if (flag) {
               this.longValue4++;
            }

            if (snapshot22 == null && flag) {
               this.append(new BlockChangeEvidence.Snapshot(l3, l4, "<not previously observed>", text, "identifying state received", source3, l5));
            }

            if (snapshot22 != null && !snapshot22.identity().equals(text)) {
               String text2;
               if (snapshot22.clue() && !flag) {
                  if (flag2) {
                     this.longValue5++;
                     text2 = "clue to terrain, cause unknown";
                  } else {
                     this.longValue6++;
                     text2 = "clue replaced, cause unknown";
                  }
               } else if (flag) {
                  text2 = snapshot22.clue() ? "identifying state changed" : "identifying state received again";
               } else {
                  text2 = null;
               }

               if (text2 != null) {
                  this.append(new BlockChangeEvidence.Snapshot(l3, l4, snapshot22.identity(), text, text2, source3, l5));
               }
            }

            if (snapshot22 == null && this.snapshot2ByLong.size() == 2048) {
               this.snapshot2ByLong.remove(this.snapshot2ByLong.keySet().iterator().next());
               this.longValue7++;
            }

            this.snapshot2ByLong.put(l3, new BlockChangeEvidence.Snapshot2(l4, text, flag, l5));
         }
      }
   }

   public void pruneBefore(long l6) {
      this.snapshot2ByLong.values().removeIf(arg -> {
         if (l6 - arg.tick() < 600L) {
            return false;
         } else {
            this.longValue8++;
            return true;
         }
      });
      this.snapshots.removeIf(arg -> {
         if (l6 - arg.tick() < 600L) {
            return false;
         } else {
            this.x++;
            return true;
         }
      });
   }

   public void removeChunk(long l7) {
      this.snapshot2ByLong.values().removeIf(arg2 -> arg2.chunk() == l7);
      this.snapshots.removeIf(arg2 -> arg2.chunk() == l7);
   }

   public List<Long> forChunk(long l8) {
      return this.snapshot2ByLong.entrySet().stream().filter(arg3 -> arg3.getValue().chunk() == l8).map(Entry::getKey).toList();
   }

   public List<BlockChangeEvidence.Snapshot> recent(int i) {
      ArrayList list = new ArrayList();

      for (int i2 = 0; i2 < Math.max(0, i) && !this.snapshots.isEmpty(); i2++) {
         list.add(this.snapshots.removeFirst());
      }

      return List.copyOf(list);
   }

   public BlockChangeEvidence.Snapshot3 snapshot() {
      return new BlockChangeEvidence.Snapshot3(
         this.longValue2,
         this.longValue3,
         this.longValue4,
         this.longValue5,
         this.longValue6,
         this.y,
         this.longValue7,
         this.longValue8,
         this.x,
         this.snapshot2ByLong.size()
      );
   }

   public record Snapshot(long position, long chunk, String before, String after, String transition, BlockChangeEvidence.Source source, long tick) {
   }

   private record Snapshot2(long chunk, String identity, boolean clue, long tick) {
   }

   public record Snapshot3(
      long chunks,
      long updates,
      long clues,
      long terrainReplacements,
      long otherReplacements,
      long budgetDrops,
      long evictions,
      long expired,
      long omittedDetails,
      int tracked
   ) {
   }

   public static enum Source {
      CHUNK,
      UPDATE;
   }
}
