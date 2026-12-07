package com.larpclient;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class BitcoinMeshReader {
   public static final int INT_VALUE = 1024;

   public static BitcoinMeshReader.VerticesColors read(InputStream inputStream) throws IOException {
      if (inputStream == null) {
         throw new IOException("Bitcoin mesh missing");
      } else {
         DataInputStream dataInputStream = new DataInputStream(inputStream);
         if (dataInputStream.readInt() != 1112818481) {
            throw new IOException("Invalid Bitcoin mesh header");
         } else {
            int i = dataInputStream.readInt();
            if (i >= 3 && i <= 3072 && i % 3 == 0) {
               float[] fs = new float[i * 5];
               int[] is = new int[i];

               for (int i2 = 0; i2 < i; i2++) {
                  for (int i3 = 0; i3 < 5; i3++) {
                     float f = dataInputStream.readFloat();
                     if (!Float.isFinite(f) || (i3 < 3 ? Math.abs(f) > 0.5F : f < 0.0F || f > 1.0F)) {
                        throw new IOException("Invalid Bitcoin " + (i3 < 3 ? "coordinate" : "texture coordinate"));
                     }

                     fs[i2 * 5 + i3] = f;
                  }

                  int i4 = dataInputStream.readInt();
                  if (i4 >>> 24 != 255) {
                     throw new IOException("Bitcoin mesh must be opaque");
                  }

                  is[i2] = i4;
               }

               if (dataInputStream.read() != -1) {
                  throw new IOException("Unexpected Bitcoin mesh trailer");
               } else {
                  return new BitcoinMeshReader.VerticesColors(fs, is);
               }
            } else {
               throw new IOException("Invalid Bitcoin triangle budget");
            }
         }
      }
   }

   private BitcoinMeshReader() {
   }

   public record VerticesColors(float[] vertices, int[] colors) {
      public int triangles() {
         return this.colors.length / 3;
      }
   }
}
