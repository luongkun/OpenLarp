package com.larpclient;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongPredicate;

public final class ChunkEvidenceStore {
   private final Map<Long, ChunkEvidenceStore.Evidence> evidenceByLong = new HashMap<>();
   private final Map<Long, ChunkEvidenceStore.Evidence> evidenceByLong2 = new HashMap<>();
   private final Map<Long, Long> longByLong = new HashMap<>();
   private final LinkedHashMap<Long, Long> longByLong2 = new LinkedHashMap<>();
   public static final int INT_VALUE = 1024;
   private static final long LONG_VALUE = 1200L;
   private static final long LONG_VALUE2 = 6000L;

   public Map<Long, ChunkEvidenceStore.Evidence> copyOf2() {
      return Map.copyOf(this.evidenceByLong);
   }

   public void forget(long l) {
      this.longByLong.remove(l);
   }

   public Map<Long, ChunkEvidenceStore.Evidence> copyOf() {
      return Map.copyOf(this.evidenceByLong2);
   }

   public int size2() {
      return this.evidenceByLong2.size();
   }

   public int size3() {
      return this.longByLong.size();
   }

   public int size() {
      return this.longByLong2.size();
   }

   public boolean isCoolingDown(long l2, long l3, long l4) {
      Long longValue = this.longByLong.get(l2);
      return longValue == null || l3 - longValue >= l4;
   }

   public boolean offer(long l5, ChunkEvidenceStore.Evidence evidence, boolean flag, long l6) {
      if (this.evidenceByLong.size() >= 1024 && !this.evidenceByLong.containsKey(l5)) {
         return false;
      } else {
         this.longByLong.put(l5, l6);
         this.evidenceByLong.put(l5, evidence);
         return this.offerFresh(l5, evidence, flag, l6);
      }
   }

   public boolean offerFresh(long l7, ChunkEvidenceStore.Evidence evidence2, boolean flag2, long l8) {
      if (!this.evidenceByLong.containsKey(l7)) {
         return false;
      } else if (!flag2) {
         this.evidenceByLong2.remove(l7);
         return false;
      } else {
         int i = this.evidenceByLong2.put(l7, evidence2) == null ? 1 : 0;
         Long longValue2 = this.longByLong2.get(l7);
         if (i != 0 && (longValue2 == null || l8 - longValue2 >= 1200L)) {
            this.longByLong2.remove(l7);
            this.longByLong2.put(l7, l8);

            while (this.longByLong2.size() > 1024) {
               this.longByLong2.remove(this.longByLong2.keySet().iterator().next());
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public void remove(long l9) {
      this.evidenceByLong2.remove(l9);
      this.evidenceByLong.remove(l9);
      this.longByLong.remove(l9);
   }

   public void retain(LongPredicate longPredicate, long l10) {
      this.evidenceByLong.keySet().removeIf(arg -> !longPredicate.test(arg));
      this.evidenceByLong2.keySet().removeIf(arg -> !longPredicate.test(arg));
      this.longByLong.keySet().removeIf(arg -> !longPredicate.test(arg));
      this.longByLong2.values().removeIf(arg2 -> l10 - arg2 >= 6000L);
   }

   public void clear() {
      this.evidenceByLong.clear();
      this.evidenceByLong2.clear();
      this.longByLong.clear();
      this.longByLong2.clear();
   }

   public record Evidence(int mature, int buds, int spawners, int sampleY, BaseEvidence base, GrowthClueSummary sus, List<ChunkEvidenceStore.SpawnerHit> hits) {
      public Evidence(int mature, int buds, int spawners, int sampleY, BaseEvidence base, GrowthClueSummary sus, List<ChunkEvidenceStore.SpawnerHit> hits) {
         hits = List.copyOf(hits);
         this.mature = mature;
         this.buds = buds;
         this.spawners = spawners;
         this.sampleY = sampleY;
         this.base = base;
         this.sus = sus;
         this.hits = hits;
      }

      public Evidence(int i2, int i3, int i4, int i5, BaseEvidence baseEvidence) {
         this(i2, i3, i4, i5, baseEvidence, GrowthClueSummary.EMPTY, List.of());
      }

      public Evidence(int i6, int i7, int i8, int i9) {
         this(i6, i7, i8, i9, BaseEvidence.EMPTY);
      }

      public boolean matureAmethyst(int i10, int i11) {
         long l11 = (long)this.mature + this.buds;
         return this.mature >= i10 && l11 > 0L && this.mature * 100L >= l11 * i11;
      }

      public int maturePercent() {
         long l12 = (long)this.mature + this.buds;
         return l12 == 0L ? 0 : (int)(this.mature * 100L / l12);
      }
   }

   public record SpawnerHit(int x, int y, int z, boolean trial, String name) {
   }
}
