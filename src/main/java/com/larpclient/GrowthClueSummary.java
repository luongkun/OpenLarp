package com.larpclient;

import java.util.ArrayList;

public record GrowthClueSummary(int light, int kelp, int bamboo, int berries, int vines, int dripstone) {
   public static final GrowthClueSummary EMPTY = new GrowthClueSummary(0, 0, 0, 0, 0, 0);

   public int score() {
      return 6 * Math.min(this.light, 16)
         + 2 * (Math.min(this.kelp, 6) + Math.min(this.bamboo, 6) + Math.min(this.berries, 5) + Math.min(this.vines, 6) + Math.min(this.dripstone, 5));
   }

   public GrowthClueSummary plus(GrowthClueSummary growthClueSummary) {
      return new GrowthClueSummary(
         Math.min(16, this.light + growthClueSummary.light),
         Math.min(6, this.kelp + growthClueSummary.kelp),
         Math.min(6, this.bamboo + growthClueSummary.bamboo),
         Math.min(5, this.berries + growthClueSummary.berries),
         Math.min(6, this.vines + growthClueSummary.vines),
         Math.min(5, this.dripstone + growthClueSummary.dripstone)
      );
   }

   public String describe() {
      ArrayList list = new ArrayList();
      if (this.light > 0) {
         list.add(this.light + " low-light clues");
      }

      if (this.kelp > 0) {
         list.add(this.kelp + " kelp");
      }

      if (this.bamboo > 0) {
         list.add(this.bamboo + " bamboo");
      }

      if (this.berries > 0) {
         list.add(this.berries + " mature berries");
      }

      if (this.vines > 0) {
         list.add(this.vines + " vines");
      }

      if (this.dripstone > 0) {
         list.add(this.dripstone + " dripstone");
      }

      return "Score " + this.score() + " · " + String.join(", ", list);
   }
}
