package com.larpclient;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

public final class PropMeshReader {
   public static final int INT_VALUE = 1280331057;
   public static final int INT_VALUE2 = 262144;
   public static final int INT_VALUE3 = 16384;
   public static final int INT_VALUE4 = 16384;
   private static final int INT_VALUE5 = 4;
   private static final int INT_VALUE6 = 8;
   private static final int INT_VALUE7 = 32;
   private static final float x = 8.0F;
   private static final float FLOAT_VALUE = (float)Math.cos(Math.toRadians(40.0));
   private static final float[] FLOATS = key(0.35F, 0.85F, -0.4F);

   public static PropMeshReader.Parts read(InputStream inputStream) throws IOException {
      if (inputStream == null) {
         throw new IOException("Prop mesh missing");
      } else {
         byte[] bs = inputStream.readNBytes(262145);
         if (bs.length <= 262144 && bs.length >= 8) {
            DataInputStream dataInputStream = new DataInputStream(new ByteArrayInputStream(bs, 0, 8));
            if (dataInputStream.readInt() != 1280331057) {
               throw new IOException("Invalid prop mesh header");
            } else {
               int i = dataInputStream.readInt();
               if (i >= 1 && i <= 1048576) {
                  byte[] bs2 = new byte[i];
                  Inflater inflater = new Inflater();

                  try {
                     inflater.setInput(bs, 8, bs.length - 8);
                     int i2 = 0;

                     while (i2 < i && !inflater.finished()) {
                        int i3 = inflater.inflate(bs2, i2, i - i2);
                        if (i3 == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                           break;
                        }

                        i2 += i3;
                     }

                     if (i2 != i || !inflater.finished() || inflater.getRemaining() != 0) {
                        throw new IOException("Prop mesh payload is truncated or has trailing data");
                     }
                  } catch (DataFormatException dataFormatException) {
                     throw new IOException("Prop mesh payload is corrupt", dataFormatException);
                  } finally {
                     inflater.end();
                  }

                  DataInputStream dataInputStream2 = new DataInputStream(new ByteArrayInputStream(bs2));
                  int i8 = dataInputStream2.readUnsignedByte();
                  if (i8 >= 1 && i8 <= 32) {
                     PropMeshReader.Snapshot[] snapshots = new PropMeshReader.Snapshot[i8];

                     for (int i4 = 0; i4 < i8; i4++) {
                        int i5 = dataInputStream2.readUnsignedByte();
                        if (i5 > 3 || dataInputStream2.readUnsignedByte() != 0) {
                           throw new IOException("Invalid prop material");
                        }

                        snapshots[i4] = new PropMeshReader.Snapshot(
                           i5,
                           requireFinite(dataInputStream2.readFloat()),
                           requireFinite(dataInputStream2.readFloat()),
                           requireFinite(dataInputStream2.readFloat()),
                           requireFinite(dataInputStream2.readFloat())
                        );
                     }

                     int i9 = dataInputStream2.readUnsignedByte();
                     if (i9 >= 1 && i9 <= 4) {
                        ArrayList list = new ArrayList();
                        int i6 = 0;

                        for (int i7 = 0; i7 < i9; i7++) {
                           PropMeshReader.VerticesColors verticesColors = readPart(dataInputStream2, snapshots);
                           i6 += verticesColors.triangles();
                           if (i6 > 16384) {
                              throw new IOException("Prop mesh exceeds its triangle budget");
                           }

                           list.add(verticesColors);
                        }

                        if (dataInputStream2.read() != -1) {
                           throw new IOException("Unexpected prop mesh trailer");
                        } else {
                           return new PropMeshReader.Parts(List.copyOf(list));
                        }
                     } else {
                        throw new IOException("Invalid prop part count");
                     }
                  } else {
                     throw new IOException("Invalid prop material count");
                  }
               } else {
                  throw new IOException("Invalid prop mesh payload size");
               }
            }
         } else {
            throw new IOException("Invalid prop mesh size");
         }
      }
   }

   private static PropMeshReader.VerticesColors readPart(DataInputStream dataInputStream3, PropMeshReader.Snapshot[] snapshots2) throws IOException {
      int i10 = dataInputStream3.readUnsignedByte();
      if (i10 > 1) {
         throw new IOException("Invalid prop part flags");
      } else {
         int i11 = i10 == 1 ? 1 : 0;
         float[] fs = new float[3];
         float[] fs2 = new float[3];

         for (int i12 = 0; i12 < 3; i12++) {
            fs[i12] = coordinate(dataInputStream3.readFloat());
         }

         for (int i22 = 0; i22 < 3; i22++) {
            fs2[i22] = coordinate(dataInputStream3.readFloat()) - fs[i22];
            if (fs2[i22] < 0.0F) {
               throw new IOException("Invalid prop part bounds");
            }
         }

         if (i11 != 0 && fs[0] != 0.0F) {
            throw new IOException("A mirrored prop part must start at x = 0");
         } else {
            int i23 = dataInputStream3.readUnsignedShort();
            if (i23 >= 3 && i23 <= 16384) {
               int[][] is2 = new int[3][i23];

               for (int i13 = 0; i13 < 3; i13++) {
                  int i14 = 0;

                  for (int i15 = 0; i15 < i23; i15++) {
                     is2[i13][i15] = i14 = i14 + dataInputStream3.readShort() & 65535;
                  }
               }

               float[] fs3 = new float[i23 * 3];

               for (int i24 = 0; i24 < i23; i24++) {
                  for (int i26 = 0; i26 < 3; i26++) {
                     fs3[i24 * 3 + i26] = fs[i26] + is2[i26][i24] / 65535.0F * fs2[i26];
                  }
               }

               int i25 = dataInputStream3.readUnsignedShort();
               if (i25 >= 1 && i25 <= 16384) {
                  int[] is3 = new int[i25 * 3];
                  int i16 = 0;

                  for (int i17 = 0; i17 < i25; i17++) {
                     int i18 = i16 + dataInputStream3.readShort();
                     int i19 = i18 + dataInputStream3.readShort();
                     int i20 = i18 + dataInputStream3.readShort();

                     for (int i21 : new int[]{i18, i19, i20}) {
                        if (i21 < 0 || i21 >= i23) {
                           throw new IOException("Prop triangle index out of range");
                        }
                     }

                     is3[i17 * 3] = i18;
                     is3[i17 * 3 + 1] = i19;
                     is3[i17 * 3 + 2] = i20;
                     i16 = i18;
                  }

                  int[] is4 = new int[i25];

                  for (int i27 = 0; i27 < i25; i27++) {
                     is4[i27] = dataInputStream3.readUnsignedByte();
                     if (is4[i27] >= snapshots2.length) {
                        throw new IOException("Prop triangle material out of range");
                     }
                  }

                  int i28 = dataInputStream3.readUnsignedByte();
                  if (i28 >= 1 && i28 <= 8) {
                     float[][] fs4 = new float[i28][4];

                     for (int i29 = 0; i29 < i28; i29++) {
                        for (int i30 = 0; i30 < 3; i30++) {
                           fs4[i29][i30] = coordinate(dataInputStream3.readFloat());
                        }

                        int i31 = dataInputStream3.readUnsignedByte();
                        if (i31 > 1) {
                           throw new IOException("Invalid prop instance flags");
                        }

                        fs4[i29][3] = i31;
                     }

                     return build(fs3, is3, is4, snapshots2, i11 != 0, fs4);
                  } else {
                     throw new IOException("Invalid prop instance count");
                  }
               } else {
                  throw new IOException("Invalid prop triangle count");
               }
            } else {
               throw new IOException("Invalid prop vertex count");
            }
         }
      }
   }

   private static PropMeshReader.VerticesColors build(float[] fs5, int[] is5, int[] is6, PropMeshReader.Snapshot[] snapshots3, boolean flag, float[][] fs6) throws IOException {
      int i32 = fs5.length / 3;
      int i33 = is6.length;
      int i34 = flag ? 2 : 1;
      int i35 = fs6.length * i34 * i33 * 3;
      float[] fs7 = new float[i35 * 5];
      int[] is7 = new int[i35];
      int i36 = 0;

      for (int i37 = 0; i37 < fs6.length; i37++) {
         for (int i38 = 0; i38 < i34; i38++) {
            int i39 = i38 == 1 != (fs6[i37][3] == 1.0F) ? 1 : 0;
            float f = i39 != 0 ? -1.0F : 1.0F;

            for (int i40 = 0; i40 < i33; i40++) {
               PropMeshReader.Snapshot snapshot = snapshots3[is6[i40]];

               for (int i41 = 0; i41 < 3; i41++) {
                  int i42 = is5[i40 * 3 + (i39 != 0 ? (3 - i41) % 3 : i41)];
                  float f2 = fs5[i42 * 3];
                  float f3 = fs5[i42 * 3 + 1];
                  float f4 = fs5[i42 * 3 + 2];
                  int i43 = i36 * 5;
                  fs7[i43] = f2 * f + fs6[i37][0];
                  fs7[i43 + 1] = f3 + fs6[i37][1];
                  fs7[i43 + 2] = f4 + fs6[i37][2];

                  float f5 = switch (snapshot.kind) {
                     case 1 -> f4;
                     case 2 -> f4;
                     case 3 -> f2;
                     default -> 0.0F;
                  };

                  float f6 = switch (snapshot.kind) {
                     case 1 -> f3;
                     case 2 -> f2;
                     case 3 -> f3;
                     default -> 0.0F;
                  };
                  float f7 = snapshot.a * f5 + snapshot.b;
                  float f8 = snapshot.c * f6 + snapshot.d;
                  if (!(f7 >= -1.0E-4F) || !(f7 <= 1.0001F) || !(f8 >= -1.0E-4F) || !(f8 <= 1.0001F)) {
                     throw new IOException("Prop texture coordinate outside the atlas");
                  }

                  fs7[i43 + 3] = Math.clamp(f7, 0.0F, 1.0F);
                  fs7[i43 + 4] = Math.clamp(f8, 0.0F, 1.0F);
                  int i44 = i38 == 1 && f2 == 0.0F ? 1 : 0;
                  is7[i36] = (i37 * i34 + (i44 != 0 ? 0 : i38)) * i32 + i42;
                  i36++;
               }
            }
         }
      }

      return new PropMeshReader.VerticesColors(fs7, dedupe(fs7, is7));
   }

   private static int[] dedupe(float[] fs8, int[] is8) {
      int i45 = is8.length / 3;
      float[] fs9 = new float[i45 * 3];
      HashMap<Integer, ArrayList<Integer>> map = new HashMap<>();

      for (int i46 = 0; i46 < i45; i46++) {
         int i47 = i46 * 15;
         int i48 = i47 + 5;
         int i49 = i47 + 10;
         float f9 = fs8[i48] - fs8[i47];
         float f10 = fs8[i48 + 1] - fs8[i47 + 1];
         float f11 = fs8[i48 + 2] - fs8[i47 + 2];
         float f12 = fs8[i49] - fs8[i47];
         float f13 = fs8[i49 + 1] - fs8[i47 + 1];
         float f14 = fs8[i49 + 2] - fs8[i47 + 2];
         fs9[i46 * 3] = f10 * f14 - f11 * f13;
         fs9[i46 * 3 + 1] = f11 * f12 - f9 * f14;
         fs9[i46 * 3 + 2] = f9 * f13 - f10 * f12;

         for (int i50 = 0; i50 < 3; i50++) {
            map.computeIfAbsent(is8[i46 * 3 + i50], arg -> new ArrayList<>()).add(i46);
         }
      }

      int[] is9 = new int[is8.length];

      for (int i51 = 0; i51 < i45; i51++) {
         float[] fs10 = key(fs9[i51 * 3], fs9[i51 * 3 + 1], fs9[i51 * 3 + 2]);

         for (int i52 = 0; i52 < 3; i52++) {
            float f15 = 0.0F;
            float f16 = 0.0F;
            float f17 = 0.0F;

            for (int i53 : map.get(is8[i51 * 3 + i52])) {
               float[] fs12 = key(fs9[i53 * 3], fs9[i53 * 3 + 1], fs9[i53 * 3 + 2]);
               if (!(fs12[0] * fs10[0] + fs12[1] * fs10[1] + fs12[2] * fs10[2] < FLOAT_VALUE)) {
                  f15 += fs9[i53 * 3];
                  f16 += fs9[i53 * 3 + 1];
                  f17 += fs9[i53 * 3 + 2];
               }
            }

            float[] fs11 = key(f15, f16, f17);
            float f18 = 0.5F + 0.38F * Math.max(0.0F, fs11[0] * FLOATS[0] + fs11[1] * FLOATS[1] + fs11[2] * FLOATS[2]) + 0.12F * (0.5F + 0.5F * fs11[1]);
            int i54 = Math.round(255.0F * Math.min(1.0F, f18));
            is9[i51 * 3 + i52] = 0xFF000000 | i54 << 16 | i54 << 8 | i54;
         }
      }

      return is9;
   }

   private static float[] key(float f19, float f20, float f21) {
      float f22 = (float)Math.sqrt(f19 * f19 + f20 * f20 + f21 * f21);
      return f22 < 1.0E-12F ? new float[]{0.0F, 1.0F, 0.0F} : new float[]{f19 / f22, f20 / f22, f21 / f22};
   }

   private static float requireFinite(float f23) throws IOException {
      if (!Float.isFinite(f23)) {
         throw new IOException("Prop mesh value is not finite");
      } else {
         return f23;
      }
   }

   private static float coordinate(float f24) throws IOException {
      if (Float.isFinite(f24) && !(Math.abs(f24) > 8.0F)) {
         return f24;
      } else {
         throw new IOException("Prop mesh coordinate out of range");
      }
   }

   private PropMeshReader() {
   }

   public record Parts(List<PropMeshReader.VerticesColors> parts) {
      public int triangles() {
         return this.parts.stream().mapToInt(PropMeshReader.VerticesColors::triangles).sum();
      }
   }

   private record Snapshot(int kind, float a, float b, float c, float d) {
   }

   public record VerticesColors(float[] vertices, int[] colors) {
      public int triangles() {
         return this.colors.length / 3;
      }
   }
}
