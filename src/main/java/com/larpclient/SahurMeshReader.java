package com.larpclient;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class SahurMeshReader {
   public static final int INT_VALUE = 3000;

   public static SahurMeshReader.Mesh read(InputStream inputStream) throws IOException {
      if (inputStream == null) {
         throw new IOException("Sahur mesh missing");
      } else {
         DataInputStream dataInputStream = new DataInputStream(inputStream);
         if (dataInputStream.readInt() != 1396787249) {
            throw new IOException("Invalid Sahur mesh header");
         } else {
            int i = dataInputStream.readInt();
            if (i >= 3 && i <= 9000 && i % 3 == 0) {
               float[] fs = new float[i * 5];
               int[] is = new int[i];
               float f = Float.POSITIVE_INFINITY;
               float f2 = Float.NEGATIVE_INFINITY;

               for (int i2 = 0; i2 < i; i2++) {
                  for (int i3 = 0; i3 < 5; i3++) {
                     float f3 = dataInputStream.readFloat();
                     if (!Float.isFinite(f3) || (i3 < 3 ? Math.abs(f3) > 0.5F : f3 < 0.0F || f3 > 1.0F)) {
                        throw new IOException("Invalid Sahur " + (i3 < 3 ? "coordinate" : "texture coordinate"));
                     }

                     fs[i2 * 5 + i3] = f3;
                     if (i3 == 1) {
                        f = Math.min(f, f3);
                        f2 = Math.max(f2, f3);
                     }
                  }

                  int i4 = dataInputStream.readInt();
                  if (i4 >>> 24 != 255) {
                     throw new IOException("Sahur mesh must be opaque");
                  }

                  is[i2] = i4;
               }

               if (dataInputStream.read() != -1) {
                  throw new IOException("Unexpected Sahur mesh trailer");
               } else if (f2 - f < 0.001F) {
                  throw new IOException("Invalid Sahur height");
               } else {
                  return new SahurMeshReader.Mesh(fs, is, f, f2 - f);
               }
            } else {
               throw new IOException("Invalid Sahur triangle budget");
            }
         }
      }
   }

   private SahurMeshReader() {
   }

   public record Mesh(float[] vertices, int[] colors, float minimumY, float height) {
      public int triangles() {
         return this.colors.length / 3;
      }
   }
}
