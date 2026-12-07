package com.larpclient.module;

import java.util.Arrays;
import net.minecraft.util.math.MathHelper;

public final class TickRateMonitor {
   private static final float[] FLOATS = new float[20];
   private static int intValue;
   private static long longValue = -1L;

   private TickRateMonitor() {
   }

   public static void onTimeUpdate() {
      long l = System.nanoTime();
      if (longValue != -1L) {
         float f = (float)(l - longValue) / 1.0E9F;
         FLOATS[intValue % FLOATS.length] = MathHelper.clamp(20.0F / f, 0.0F, 20.0F);
         intValue++;
      }

      longValue = l;
   }

   public static void reset() {
      Arrays.fill(FLOATS, 0.0F);
      intValue = 0;
      longValue = -1L;
   }

   public static float averageTps() {
      float f2 = 0.0F;
      float f3 = 0.0F;

      for (float f4 : FLOATS) {
         if (f4 > 0.0F) {
            f2 += f4;
            f3++;
         }
      }

      return MathHelper.clamp(f2 / f3, 0.0F, 20.0F);
   }

   public static float tps() {
      float f5 = averageTps();
      return Float.isFinite(f5) && f5 > 0.0F ? f5 : 20.0F;
   }
}
