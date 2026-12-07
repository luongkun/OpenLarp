package com.larpclient;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public final class TextMeasureCache {
   private final Map<TextMeasureCache.Key, Integer> integerByKey = lruMap();
   private final Map<TextMeasureCache.Key, String> stringByKey = lruMap();
   private Object lock;
   private int intValue;

   private static <V> Map<TextMeasureCache.Key, V> lruMap() {
      return new LinkedHashMap<TextMeasureCache.Key, V>(64, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<TextMeasureCache.Key, V> entry) {
            return this.size() > 512;
         }
      };
   }

   public void invalidate(Object obj, int i) {
      if (this.lock != obj || this.intValue != i) {
         this.integerByKey.clear();
         this.stringByKey.clear();
         this.lock = obj;
         this.intValue = i;
      }
   }

   public int width(String text2, int i2, IntSupplier intSupplier) {
      return text2.length() > 256 ? intSupplier.getAsInt() : this.integerByKey.computeIfAbsent(new TextMeasureCache.Key(text2, i2, 0), arg -> intSupplier.getAsInt());
   }

   public String truncate(String text3, int i3, int i4, Supplier<String> supplier) {
      return text3.length() > 256 ? supplier.get() : this.stringByKey.computeIfAbsent(new TextMeasureCache.Key(text3, i3, i4), arg2 -> supplier.get());
   }

   int size2() {
      return this.integerByKey.size();
   }

   int size() {
      return this.stringByKey.size();
   }

   private record Key(String text, int style, int width) {
   }
}
