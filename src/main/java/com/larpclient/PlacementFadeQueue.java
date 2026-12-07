package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;

public final class PlacementFadeQueue {
   public static final int INT_VALUE = 4;
   public static final double DOUBLE_VALUE = 0.06;
   public static final double DOUBLE_VALUE2 = 0.06;
   public static final double DOUBLE_VALUE3 = 0.18;
   private final List<PlacementFadeQueue.Entry> entrys = new ArrayList<>(4);
   private double doubleValue = Double.NaN;

   public void clear() {
      this.entrys.clear();
      this.doubleValue = Double.NaN;
   }

   public List<PlacementFadeQueue.Fade> fading(BlockPos pos2, double d) {
      return this.fadingWith(pos2, d, 0.06, 0.18);
   }

   public List<PlacementFadeQueue.Fade> fadingWith(BlockPos pos3, double d2, double d3, double d4) {
      d3 = Math.clamp(d3, 0.0, 3.0);
      d4 = Math.clamp(d4, 0.01, 2.0);
      double d5 = d3 + d4;
      if (d2 < this.doubleValue || d2 - this.doubleValue > 1.0) {
         this.clear();
      }

      this.doubleValue = d2;
      this.entrys.removeIf(arg -> d2 - arg.doubleValue3 >= d5);
      if (pos3 != null) {
         PlacementFadeQueue.Entry entry = this.entrys.stream().filter(arg2 -> arg2.blockPos.equals(pos3)).findFirst().orElse(null);
         if (entry == null) {
            if (this.entrys.size() == 4) {
               this.entrys.removeFirst();
            }

            this.entrys.add(new PlacementFadeQueue.Entry(pos3, d2));
         } else {
            if (d2 - entry.doubleValue3 > d3) {
               entry.doubleValue2 = alphaOf(entry, d2, d3, d4);
               entry.doubleValue = d2;
            }

            entry.doubleValue3 = d2;
            this.entrys.remove(entry);
            this.entrys.add(entry);
         }
      }

      ArrayList list = new ArrayList(this.entrys.size());

      for (PlacementFadeQueue.Entry entry2 : this.entrys) {
         double d6 = alphaOf(entry2, d2, d3, d4);
         if (d6 > 0.001) {
            list.add(new PlacementFadeQueue.Fade(entry2.blockPos, d6));
         }
      }

      return List.copyOf(list);
   }

   private static double alphaOf(PlacementFadeQueue.Entry entry3, double d7, double d8, double d9) {
      return (entry3.doubleValue2 + (1.0 - entry3.doubleValue2) * smoothstep((d7 - entry3.doubleValue) / 0.06))
         * (1.0 - smoothstep((d7 - entry3.doubleValue3 - d8) / d9));
   }

   private static double smoothstep(double d10) {
      d10 = Math.clamp(d10, 0.0, 1.0);
      return d10 * d10 * (3.0 - 2.0 * d10);
   }

   private static final class Entry {
      final BlockPos blockPos;
      double doubleValue;
      double doubleValue2;
      double doubleValue3;

      Entry(BlockPos pos4, double d11) {
         this.blockPos = pos4.toImmutable();
         this.doubleValue = this.doubleValue3 = d11;
      }
   }

   public record Fade(BlockPos pos, double alpha) {
   }
}
