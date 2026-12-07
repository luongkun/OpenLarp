package com.larpclient;

import java.util.ArrayList;
import java.util.List;

public final class LightLayerDecoder {
   public static boolean isBrighter(int i, int i2) {
      return i > 0 && i > i2;
   }

   public static int lightAt(int i3, int i4) {
      float f = Math.clamp(i3 / 15.0F, 0.0F, 1.0F);
      return Math.clamp((long)i4, 0, 255) << 24
         | Math.round(50.0F + 150.0F * f) << 16
         | Math.round(130.0F * f) << 8
         | Math.round(70.0F + 185.0F * f);
   }

   public static List<LightLayerDecoder.LightRun> decode(byte[] bs, int i5, int i6, int i7) {
      if (bs.length % 256 != 0) {
         throw new IllegalArgumentException("Incomplete light layers");
      } else {
         ArrayList list = new ArrayList();
         int i8 = 0;

         while (i8 < bs.length) {
            int i9 = bs[i8] & 15;
            int i10 = i8;
            if (i9 == 0) {
               i8++;
            } else {
               do {
                  i8++;
               } while ((i8 & 15) != 0 && i8 < bs.length && bs[i8] == i9);

               list.add(new LightLayerDecoder.LightRun(i5 * 16 + (i10 & 15), i7 + (i10 >> 8), i6 * 16 + (i10 >> 4 & 15), i8 - i10, i9));
            }
         }

         return List.copyOf(list);
      }
   }

   private LightLayerDecoder() {
   }

   public record LightRun(int x, int y, int z, int length, int light) {
   }
}
