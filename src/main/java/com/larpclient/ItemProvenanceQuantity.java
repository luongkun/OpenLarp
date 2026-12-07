package com.larpclient;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;

public final class ItemProvenanceQuantity {
   public static Map<Integer, ItemProvenanceQuantity.Snapshot> merge(
      Map<Integer, ItemProvenanceQuantity.Snapshot> map, Map<Integer, ItemProvenanceQuantity.Snapshot> map2, boolean flag
   ) {
      HashMap<String, Integer> map3 = new HashMap<>();
      HashMap<String, Integer> map4 = new HashMap<>();
      HashMap<String, Integer> map5 = new HashMap<>();
      map.values().forEach(arg2 -> {
         map3.merge(arg2.item, arg2.purchased, Integer::sum);
         map4.merge(arg2.item, arg2.count, Integer::sum);
      });
      map2.values().forEach(arg -> map5.merge(arg.item, arg.count, Integer::sum));
      map2.values().forEach(arg -> map3.merge(arg.item, arg.purchased, Math::max));
      if (flag) {
         map5.forEach((arg2, arg3) -> map3.merge(arg2, Math.max(0, arg3 - map4.getOrDefault(arg2, 0)), Integer::sum));
      }

      HashMap<Integer, ItemProvenanceQuantity.Snapshot> map6 = new HashMap<>();

      for (Entry entry : new TreeMap<>(map2).entrySet()) {
         ItemProvenanceQuantity.Snapshot snapshot = (ItemProvenanceQuantity.Snapshot)entry.getValue();
         ItemProvenanceQuantity.Snapshot snapshot2 = map.get(entry.getKey());
         int i = Math.max(snapshot.purchased, snapshot2 != null && snapshot2.item.equals(snapshot.item) ? Math.min(snapshot.count, snapshot2.purchased) : 0);
         int i2 = Math.min(i, map3.getOrDefault(snapshot.item, 0));
         map6.put((Integer)entry.getKey(), new ItemProvenanceQuantity.Snapshot(snapshot.item, snapshot.count, i2));
         map3.merge(snapshot.item, -i2, Integer::sum);
      }

      for (Entry entry2 : new TreeMap<>(map6).entrySet()) {
         ItemProvenanceQuantity.Snapshot snapshot3 = (ItemProvenanceQuantity.Snapshot)entry2.getValue();
         ItemProvenanceQuantity.Snapshot snapshot4 = map.get(entry2.getKey());
         int i3 = snapshot3.count - (snapshot4 != null && snapshot4.item.equals(snapshot3.item) ? snapshot4.count : 0);
         int i4 = Math.min(Math.max(0, i3), Math.min(snapshot3.count - snapshot3.purchased, map3.getOrDefault(snapshot3.item, 0)));
         map6.put((Integer)entry2.getKey(), new ItemProvenanceQuantity.Snapshot(snapshot3.item, snapshot3.count, snapshot3.purchased + i4));
         map3.merge(snapshot3.item, -i4, Integer::sum);
      }

      return map6;
   }

   public record Snapshot(String item, int count, int purchased) {
      public Snapshot(String item, int count, int purchased) {
         if (count >= 0 && purchased >= 0 && purchased <= count) {
            this.item = item;
            this.count = count;
            this.purchased = purchased;
         } else {
            throw new IllegalArgumentException("Invalid provenance quantity");
         }
      }
   }
}
