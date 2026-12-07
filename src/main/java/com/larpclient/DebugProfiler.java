package com.larpclient;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DebugProfiler {
   private static final Map<String, Double> DOUBLE_BY_STRING = new LinkedHashMap<>();
   private static final Map<String, Long> LONG_BY_STRING = new LinkedHashMap<>();
   private static final Map<String, Long> LONG_BY_STRING2 = new LinkedHashMap<>();

   public static void setCounter(String text, long l) {
      if (Boolean.getBoolean("larp.debug")) {
         LONG_BY_STRING.put(text, l);
      }
   }

   public static void addTime(String text2, long l2) {
      if (Boolean.getBoolean("larp.debug")) {
         LONG_BY_STRING.merge(text2, l2, Long::sum);
      }
   }

   public static void endFrame() {
      LONG_BY_STRING2.clear();
      if (Boolean.getBoolean("larp.debug")) {
         LONG_BY_STRING2.putAll(LONG_BY_STRING);
      }

      LONG_BY_STRING.clear();
   }

   public static Map<String, Long> snapshot() {
      return Collections.unmodifiableMap(LONG_BY_STRING2.isEmpty() ? LONG_BY_STRING : LONG_BY_STRING2);
   }

   public static long startTimer() {
      return Boolean.getBoolean("larp.debug") ? System.nanoTime() : 0L;
   }

   public static void addSample(String text3, long l3) {
      if (l3 != 0L) {
         DOUBLE_BY_STRING.merge(text3, (System.nanoTime() - l3) / 1000000.0, (arg, arg2) -> arg * 0.9 + arg2 * 0.1);
      }
   }

   public static Map<String, Double> unmodifiableMap() {
      return Collections.unmodifiableMap(DOUBLE_BY_STRING);
   }
}
