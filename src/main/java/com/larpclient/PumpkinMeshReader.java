package com.larpclient;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class PumpkinMeshReader {
   public static final int INT_VALUE = 12;
   public static final int INT_VALUE2 = 4000;
   public static final int INT_VALUE3 = -9416661;

   public static PumpkinMeshReader.ChunksTriangles read(InputStream inputStream) throws IOException {
      if (inputStream == null) {
         throw new IOException("Pumpkin mesh missing");
      } else {
         DataInputStream dataInputStream = new DataInputStream(inputStream);
         if (dataInputStream.readInt() == 1347244081 && dataInputStream.readInt() == 12) {
            ArrayList list = new ArrayList(12);
            int i = 0;

            for (int i2 = 0; i2 < 12; i2++) {
               int i3 = dataInputStream.readInt();
               if (i3 < 3 || i3 % 3 != 0 || i3 > 12000 - i) {
                  throw new IOException("Invalid pumpkin geometry budget");
               }

               i += i3;
               Vec3d vec = new Vec3d(readCoordinate(dataInputStream), readCoordinate(dataInputStream), readCoordinate(dataInputStream));
               float[] fs = new float[i3 * 5];
               int[] is = new int[i3];

               for (int i4 = 0; i4 < i3; i4++) {
                  for (int i5 = 0; i5 < 5; i5++) {
                     float f = readCoordinate(dataInputStream);
                     if (i5 >= 3 && (f < 0.0F || f > 1.0F)) {
                        throw new IOException("Invalid pumpkin UV");
                     }

                     fs[i4 * 5 + i5] = f;
                  }

                  is[i4] = dataInputStream.readInt();
                  if (is[i4] >>> 24 != 255) {
                     throw new IOException("Pumpkin vertex must be opaque");
                  }
               }

               list.add(new PumpkinMeshReader.Snapshot(vec, fs, is));
            }

            if (dataInputStream.read() != -1) {
               throw new IOException("Unexpected pumpkin mesh trailer");
            } else {
               return new PumpkinMeshReader.ChunksTriangles(List.copyOf(list), i / 3);
            }
         } else {
            throw new IOException("Invalid pumpkin mesh header");
         }
      }
   }

   private static float readCoordinate(DataInputStream dataInputStream2) throws IOException {
      float f2 = dataInputStream2.readFloat();
      if (Float.isFinite(f2) && !(Math.abs(f2) > 1.0F)) {
         return f2;
      } else {
         throw new IOException("Invalid pumpkin coordinate");
      }
   }

   private PumpkinMeshReader() {
   }

   public record ChunksTriangles(List<PumpkinMeshReader.Snapshot> chunks, int triangles) {
   }

   public record Snapshot(Vec3d pivot, float[] vertices, int[] colors) {
      public int triangles() {
         return this.colors.length / 3;
      }
   }
}
