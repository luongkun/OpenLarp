package com.larpclient;

import java.util.IdentityHashMap;
import java.util.Map.Entry;
import java.util.function.Predicate;

public final class KillFadeTracker {
   public static final int INT_VALUE = 64;
   public static final double DOUBLE_VALUE = 3.0;
   private final IdentityHashMap<Object, Double> doubleByObject = new IdentityHashMap<>();
   private final IdentityHashMap<Object, Double> y = new IdentityHashMap<>();

   public void mark(Object obj, boolean flag, double d) {
      this.prune(d, arg -> true);
      if (!flag) {
         this.doubleByObject.remove(obj);
      } else {
         if (this.doubleByObject.size() >= 64 && !this.doubleByObject.containsKey(obj)) {
            clearExpired(this.doubleByObject);
         }

         this.doubleByObject.put(obj, d);
      }
   }

   public boolean isFading(Object obj2, double d2) {
      this.prune(d2, arg2 -> true);
      Double doubleValue = this.doubleByObject.remove(obj2);
      if (this.y.containsKey(obj2)) {
         return false;
      } else {
         if (this.y.size() >= 64) {
            clearExpired(this.y);
         }

         this.y.put(obj2, d2);
         return doubleValue != null && d2 >= doubleValue && d2 - doubleValue <= 3.0;
      }
   }

   public void forget(Object obj3) {
      this.doubleByObject.remove(obj3);
   }

   public void prune(double d3, Predicate<Object> filter) {
      this.doubleByObject.entrySet().removeIf(arg3 -> d3 < arg3.getValue() || d3 - arg3.getValue() > 3.0 || !filter.test(arg3.getKey()));
      this.y.entrySet().removeIf(arg3 -> d3 < arg3.getValue() || d3 - arg3.getValue() > 12.0 || !filter.test(arg3.getKey()));
   }

   public int size() {
      return this.doubleByObject.size();
   }

   public int size2() {
      return this.y.size();
   }

   public void clear() {
      this.doubleByObject.clear();
      this.y.clear();
   }

   private static void clearExpired(IdentityHashMap<Object, Double> identityHashMap) {
      Object obj4 = null;
      double d4 = Double.POSITIVE_INFINITY;

      for (Entry entry : identityHashMap.entrySet()) {
         if ((Double)entry.getValue() < d4) {
            obj4 = entry.getKey();
            d4 = (Double)entry.getValue();
         }
      }

      identityHashMap.remove(obj4);
   }
}
