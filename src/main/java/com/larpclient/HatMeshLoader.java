package com.larpclient;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import org.joml.Matrix4f;

public final class HatMeshLoader {
   public static final double DOUBLE_VALUE = 0.995;
   public static final float FLOAT_VALUE = 0.13F;
   public static final float FLOAT_VALUE2 = 0.21666665F;
   private static final int[] INTS = new int[]{0, 1, 3, 2, 0, 1, 3, 2};
   private static final List<HatMeshLoader.Snapshot> SNAPSHOTS = crownPoints(0.37F, 0.072F);
   static final int INT_VALUE = 827149390;
   static final int INT_VALUE2 = 8192;
   static final float FLOAT_VALUE3 = 0.065F;
   static final float FLOAT_VALUE4 = 4.0F;
   private static final EnumMap<HatMeshLoader.HatType, HatMeshLoader.Snapshot2> SNAPSHOT2_BY_HAT_TYPE = new EnumMap<>(HatMeshLoader.HatType.class);
   private static final EnumMap<HatMeshLoader.HatType, Boolean> BOOLEAN_BY_HAT_TYPE = new EnumMap<>(HatMeshLoader.HatType.class);

   private static List<HatMeshLoader.Snapshot> crownPoints(float f, float f2) {
      ArrayList list = new ArrayList();

      for (int i = 0; i < INTS.length; i++) {
         float f3 = (float)Math.toRadians(22.5 + 45 * i);
         list.add(new HatMeshLoader.Snapshot(INTS[i], f * (float)Math.sin(f3), f2, -f * (float)Math.cos(f3), f3));
      }

      return List.copyOf(list);
   }

   public static List<HatMeshLoader.Snapshot> crownSnapshots(HatMeshLoader.HatType hatType) {
      return hatType == HatMeshLoader.HatType.CROWN ? SNAPSHOTS : List.of();
   }

   public static Matrix4f placementTransform(Matrix4f matrix, HatMeshLoader.Snapshot snapshot, double d, Matrix4f matrix2) {
      float f4 = (float)d;
      return matrix2.set(matrix)
         .translate(snapshot.x() * f4, -0.5F - snapshot.rise() * f4, snapshot.z() * f4)
         .rotateY((float) Math.PI - snapshot.angle())
         .rotateZ((float) Math.PI)
         .scale(0.21666665F * f4);
   }

   private HatMeshLoader() {
   }

   public static HatMeshLoader.Snapshot2 meshFor(HatMeshLoader.HatType hatType2) {
      HatMeshLoader.Snapshot2 snapshot2 = SNAPSHOT2_BY_HAT_TYPE.get(hatType2);
      if (snapshot2 == null && !BOOLEAN_BY_HAT_TYPE.containsKey(hatType2)) {
         try (InputStream inputStream = HatMeshLoader.class.getResourceAsStream("/assets/larp-client/models/hats/" + hatType2.text2 + ".bin")) {
            if (inputStream == null) {
               throw new IOException("missing resource");
            }

            snapshot2 = loadMesh(inputStream.readAllBytes(), hatType2);
            SNAPSHOT2_BY_HAT_TYPE.put(hatType2, snapshot2);
            ClientLog.info(
               "ChinaHat", "{} mesh loaded; {} triangles, {} blocks tall", hatType2.text, snapshot2.triangles(), String.format(Locale.ROOT, "%.3f", snapshot2.rise())
            );
         } catch (RuntimeException | IOException e) {
            BOOLEAN_BY_HAT_TYPE.put(hatType2, true);
            ClientLog.error("ChinaHat", hatType2.text + " mesh unavailable; accessory hidden until restart", e);
         }

         return snapshot2;
      } else {
         return snapshot2;
      }
   }

   public static HatMeshLoader.Snapshot2 loadMesh(byte[] bs, HatMeshLoader.HatType hatType3) {
      HatMeshLoader.Snapshot2 snapshot22 = parseNlm1(bs);
      if (hatType3.floatValue == 1.0F) {
         return snapshot22;
      } else {
         float[] fs = (float[])snapshot22.points.clone();
         float f5 = Float.MAX_VALUE;
         float f6 = -Float.MAX_VALUE;

         for (int i2 = 1; i2 < fs.length; i2 += 3) {
            f5 = Math.min(f5, fs[i2]);
            f6 = Math.max(f6, fs[i2]);
         }

         float f8 = (f5 + f6) / 2.0F;
         float f7 = 0.0F;

         for (int i3 = 0; i3 < fs.length; i3 += 3) {
            fs[i3] *= hatType3.floatValue;
            fs[i3 + 2] = fs[i3 + 2] * hatType3.floatValue;
            fs[i3 + 1] = hatType3.floatValue2 + (fs[i3 + 1] - f8) * hatType3.floatValue;
            f7 = Math.max(f7, fs[i3 + 1]);
         }

         return new HatMeshLoader.Snapshot2(fs, snapshot22.colors, snapshot22.emissive, f7);
      }
   }

   public static HatMeshLoader.Snapshot2 parseNlm1(byte[] bs2) {
      ByteBuffer buffer = ByteBuffer.wrap(bs2).order(ByteOrder.LITTLE_ENDIAN);
      if (bs2.length >= 8 && buffer.getInt() == 827149390) {
         int i4 = buffer.getInt();
         if (i4 > 0 && i4 <= 8192 && bs2.length == 8L + i4 * 56L) {
            float[] fs2 = new float[i4 * 9];
            int[] is = new int[i4];
            boolean[] flags = new boolean[i4];
            float f9 = 0.0F;

            for (int i5 = 0; i5 < i4; i5++) {
               for (int i6 = 0; i6 < 3; i6++) {
                  float f10 = buffer.getFloat();
                  float f11 = buffer.getFloat();
                  float f12 = buffer.getFloat();
                  if (!Float.isFinite(f10)
                     || !Float.isFinite(f11)
                     || !Float.isFinite(f12)
                     || Math.abs(f10) > 64.0F
                     || Math.abs(f11) > 64.0F
                     || Math.abs(f12) > 64.0F) {
                     throw new IllegalArgumentException("Invalid NLM1 vertex");
                  }

                  float f13 = (f11 + 4.0F) * 0.065F - 0.5F;
                  fs2[i5 * 9 + i6 * 3] = f10 * 0.065F;
                  fs2[i5 * 9 + i6 * 3 + 1] = f13;
                  fs2[i5 * 9 + i6 * 3 + 2] = -f12 * 0.065F;
                  f9 = Math.max(f9, f13);
               }

               float f14 = buffer.getFloat();
               float f15 = buffer.getFloat();
               float f16 = buffer.getFloat();
               int i7 = buffer.getInt() & 16777215;
               flags[i5] = buffer.getInt() != 0;
               is[i5] = flags[i5] ? i7 : ChinaHatMesh.shade(0xFF000000 | i7, interpolate(f14, f15, f16)) & 16777215;
            }

            return new HatMeshLoader.Snapshot2(fs2, is, flags, f9);
         } else {
            throw new IllegalArgumentException("Invalid NLM1 triangle count " + i4);
         }
      } else {
         throw new IllegalArgumentException("Not an NLM1 mesh");
      }
   }

   static double interpolate(float f17, float f18, float f19) {
      double d2 = Math.sqrt(f17 * f17 + f18 * f18 + f19 * f19);
      if (!(d2 > 1.0E-6)) {
         return 0.8;
      } else {
         double d3 = f17 / d2;
         double d4 = f18 / d2;
         double d5 = f19 / d2;
         return Math.clamp(d3 * d3 * 0.6 + d5 * d5 * 0.8 + d4 * d4 * (d4 > 0.0 ? 1.0 : 0.5), 0.5, 1.0);
      }
   }

   public static double hatRise(HatMeshLoader.HatType hatType4, double d6) {
      HatMeshLoader.Snapshot2 snapshot23 = meshFor(hatType4);
      return snapshot23 == null ? 0.0 : snapshot23.rise() * d6;
   }

   public static void render(GeometrySink geometrySink, Matrix4f matrix3, HatMeshLoader.HatType hatType5, double d7, double d8, boolean flag) {
      HatMeshLoader.Snapshot2 snapshot24 = meshFor(hatType5);
      if (snapshot24 != null) {
         float f20 = (float)d7;
         int i8 = (int)(Math.clamp(d8, 0.0, 1.0) * 255.0) << 24;
         float[] fs3 = snapshot24.points;
         geometrySink.blend(ParticleStyle.Blend.ALPHA);
         geometrySink.solid(d8 >= 0.995);

         try {
            int i9 = !flag && !crownSnapshots(hatType5).isEmpty() ? 1 : 0;
            int i10 = 0;

            for (int i11 = snapshot24.colors.length; i10 < i11; i10++) {
               if (i9 == 0 || !snapshot24.emissive[i10]) {
                  int i12 = i8 | snapshot24.colors[i10];
                  int i13 = i10 * 9;

                  for (int i14 = 0; i14 < 4; i14++) {
                     int i15 = i13 + Math.min(i14, 2) * 3;
                     geometrySink.modelVertex(matrix3, fs3[i15] * f20, -0.5F - fs3[i15 + 1] * f20, fs3[i15 + 2] * f20, i12);
                  }
               }
            }
         } finally {
            geometrySink.solid(false);
         }
      }
   }

   public static enum HatType {
      CROWN("Crown", "crown", 1.0F, Float.NaN),
      HALO("Halo", "halo", 1.6F, 0.3F);

      public final String text;
      final String text2;
      final float floatValue;
      final float floatValue2;

      private HatType(String text3, String text4, float f21, float f22) {
         this.text = text3;
         this.text2 = text4;
         this.floatValue = f21;
         this.floatValue2 = f22;
      }
   }

   public record Snapshot(int coin, float x, float rise, float z, float angle) {
   }

   public record Snapshot2(float[] points, int[] colors, boolean[] emissive, float rise) {
      public int triangles() {
         return this.colors.length;
      }
   }
}
