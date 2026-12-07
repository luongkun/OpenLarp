package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntBinaryOperator;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;

public record KnifeMesh(List<KnifeMesh.Snapshot> parts, float scale, KnifeMesh.Motion root, KnifeMesh.Motion arm, KnifeMesh.Motion armFit) {
   private static final int MAGIC = 1263422769;
   private static final int MAX_METADATA = 1048576;

   public static int vertexIndex(int i, int i2) {
      return i < 0 && i2 != 0 ? 4 - i2 : i2;
   }

   private static void apply(MatrixStack matrices, float[][] fs, float[] fs2, int i3, float f, int i4) {
      float f2 = Math.clamp(f, 0.0F, 1.0F) * (fs.length - 1);
      int i5 = Math.min((int)f2, Math.max(0, fs.length - 2));
      float f3 = f2 - i5;
      float[] fs3 = fs[i5];
      float[] fs4 = fs[Math.min(i5 + 1, fs.length - 1)];
      Quaternionf rotation2 = new Quaternionf(fs3[3], fs3[4], fs3[5], fs3[6]).slerp(new Quaternionf(fs4[3], fs4[4], fs4[5], fs4[6]), f3);
      if (i3 == 2) {
         float f6 = Math.min(f2, fs.length - 1 - f2);
         if (f6 < 1.0F) {
            float f7 = Math.clamp(f6, 0.0F, 1.0F);
            float[] fs5 = f2 < 1.0F ? fs[0] : fs[fs.length - 1];
            float f5 = 1.0F - f7 * f7 * (3.0F - 2.0F * f7);
            Quaternionf rotation4 = new Quaternionf(fs5[3], fs5[4], fs5[5], fs5[6]).invert().mul(new Quaternionf(fs2[3], fs2[4], fs2[5], fs2[6]));
            rotation2.mul(new Quaternionf().slerp(rotation4, f5));
            matrices.translate(
               i4 * (fs3[0] + (fs4[0] - fs3[0]) * f3 + (fs2[0] - fs5[0]) * f5),
               fs3[1] + (fs4[1] - fs3[1]) * f3 + (fs2[1] - fs5[1]) * f5,
               fs3[2] + (fs4[2] - fs3[2]) * f3 + (fs2[2] - fs5[2]) * f5
            );
         } else {
            matrices.translate(i4 * (fs3[0] + (fs4[0] - fs3[0]) * f3), fs3[1] + (fs4[1] - fs3[1]) * f3, fs3[2] + (fs4[2] - fs3[2]) * f3);
         }

         matrices.multiply(new Quaternionf(rotation2.x, i4 * rotation2.y, i4 * rotation2.z, rotation2.w));
      } else {
         float f4 = i3 == 0 ? 1.0F : Math.clamp((1.0F - f) / 0.08F, 0.0F, 1.0F);
         if (i3 == 2 || i3 == 3) {
            f4 *= Math.clamp(f / 0.06F, 0.0F, 1.0F);
         }

         f4 = f4 * f4 * (3.0F - 2.0F * f4);
         Quaternionf rotation3 = new Quaternionf(fs2[3], fs2[4], fs2[5], fs2[6]).slerp(rotation2, f4);
         matrices.translate(
            i4 * (fs2[0] + (fs3[0] + (fs4[0] - fs3[0]) * f3 - fs2[0]) * f4),
            fs2[1] + (fs3[1] + (fs4[1] - fs3[1]) * f3 - fs2[1]) * f4,
            fs2[2] + (fs3[2] + (fs4[2] - fs3[2]) * f3 - fs2[2]) * f4
         );
         matrices.multiply(new Quaternionf(rotation3.x, i4 * rotation3.y, i4 * rotation3.z, rotation3.w));
      }
   }

   private static KnifeMesh.Motion motion(JsonObject json) throws IOException {
      return new KnifeMesh.Motion(track(json, "idle"), track(json, "equip"), track(json, "inspect"), track(json, "attack"));
   }

   public KnifeMesh shaded(int i6, int i7, IntBinaryOperator intBinaryOperator) {
      ArrayList list = new ArrayList(this.parts.size());

      for (KnifeMesh.Snapshot snapshot : this.parts) {
         if (!snapshot.tint()) {
            list.add(snapshot);
         } else {
            float[] fs6 = snapshot.vertices();
            float[] fs7 = new float[fs6.length / 8];

            for (int i8 = 0; i8 < fs7.length; i8++) {
               int i9 = i8 * 8;
               int i10 = intBinaryOperator.applyAsInt(
                  Math.clamp((long)((int)(fs6[i9 + 3] * i6)), 0, i6 - 1), Math.clamp((long)((int)(fs6[i9 + 4] * i7)), 0, i7 - 1)
               );
               fs7[i8] = 0.2126F * (i10 >>> 16 & 0xFF) + 0.7152F * (i10 >>> 8 & 0xFF) + 0.0722F * (i10 & 0xFF);
            }

            float[] fs8 = (float[])fs7.clone();
            Arrays.sort(fs8);
            float f10 = Math.max(1.0F, fs8[(int)((fs8.length - 1) * 0.95)]);
            int[] is = new int[fs7.length];

            for (int i11 = 0; i11 < is.length; i11++) {
               float f8 = Math.abs(fs6[i11 * 8 + 7]);
               float f9 = (0.58F + 0.42F * f8 * f8 * f8) * (0.84F + 0.16F * Math.clamp(fs7[i11] / f10, 0.0F, 1.0F));
               int i12 = Math.clamp((long)Math.round(255.0F * f9), 0, 255);
               is[i11] = 0xFF000000 | i12 << 16 | i12 << 8 | i12;
            }

            list.add(
               new KnifeMesh.Snapshot(
                  snapshot.name(), snapshot.x(), snapshot.y(), snapshot.z(), fs6, snapshot.finishUv(), is, true, snapshot.equip(), snapshot.inspect(), snapshot.attack()
               )
            );
         }
      }

      return new KnifeMesh(List.copyOf(list), this.scale, this.root, this.arm, this.armFit);
   }

   private static float[] finishUv(float[] fs9) {
      float f11 = Float.POSITIVE_INFINITY;
      float f12 = Float.NEGATIVE_INFINITY;
      float f13 = Float.POSITIVE_INFINITY;
      float f14 = Float.NEGATIVE_INFINITY;

      for (int i13 = 0; i13 < fs9.length; i13 += 8) {
         f11 = Math.min(f11, fs9[i13]);
         f12 = Math.max(f12, fs9[i13]);
         f13 = Math.min(f13, fs9[i13 + 1]);
         f14 = Math.max(f14, fs9[i13 + 1]);
      }

      float f15 = Math.max(1.0E-4F, Math.max(f12 - f11, f14 - f13));
      float[] fs10 = new float[fs9.length / 4];

      for (int i14 = 0; i14 < fs9.length; i14 += 8) {
         fs10[i14 / 4] = (fs9[i14] - f11) / f15;
         fs10[i14 / 4 + 1] = (fs9[i14 + 1] - f13) / f15;
      }

      return fs10;
   }

   private static float[][] track(JsonObject json2, String text) throws IOException {
      JsonArray array = json2.getAsJsonArray(text);
      if (array.size() >= (text.equals("idle") ? 1 : 2) && array.size() <= 600) {
         float[][] fs11 = new float[array.size()][7];

         for (int i15 = 0; i15 < fs11.length; i15++) {
            JsonArray array2 = array.get(i15).getAsJsonArray();
            if (array2.size() != 7) {
               throw new IOException("Invalid transform");
            }

            for (int i16 = 0; i16 < 7; i16++) {
               fs11[i15][i16] = array2.get(i16).getAsFloat();
               if (!Float.isFinite(fs11[i15][i16]) || Math.abs(fs11[i15][i16]) > 4.0F) {
                  throw new IOException("Invalid transform value");
               }
            }

            float[] fs12 = fs11[i15];
            if (Math.abs(fs12[3] * fs12[3] + fs12[4] * fs12[4] + fs12[5] * fs12[5] + fs12[6] * fs12[6] - 1.0F) > 0.001) {
               throw new IOException("Invalid rotation");
            }
         }

         return fs11;
      } else {
         throw new IOException("Invalid track length");
      }
   }

   public static KnifeMesh read(InputStream inputStream) throws IOException {
      if (inputStream == null) {
         throw new IOException("Missing knife mesh");
      } else {
         try (DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(inputStream))) {
            if (dataInputStream.readInt() != 1263422769) {
               throw new IOException("Invalid knife mesh header");
            } else {
               int i17 = dataInputStream.readInt();
               if (i17 < 2 || i17 > 1048576) {
                  throw new IOException("Invalid knife metadata length");
               } else {
                  byte[] bs = dataInputStream.readNBytes(i17);
                  if (bs.length != i17) {
                     throw new EOFException("Truncated knife metadata");
                  } else {
                     JsonObject json3 = JsonParser.parseString(new String(bs, StandardCharsets.UTF_8)).getAsJsonObject();
                     int i18 = json3.get("version").getAsInt();
                     if (i18 != 3 && i18 != 4) {
                        throw new IOException("Unsupported mesh version");
                     } else {
                        ArrayList list2 = new ArrayList();
                        HashSet set = new HashSet();

                        for (JsonElement json5 : json3.getAsJsonArray("parts")) {
                           JsonObject json4 = json5.getAsJsonObject();
                           String text2 = json4.get("name").getAsString();
                           if ((i18 == 4 ? Set.of("body", "case") : Set.of("body", "safe", "blade", "bite", "latch")).contains(text2) && set.add(text2)) {
                              JsonArray array3 = json4.getAsJsonArray("pivot");
                              if (array3.size() != 3) {
                                 throw new IOException("Invalid pivot");
                              }

                              int i19 = json4.get("vertices").getAsInt();
                              if (i19 > 0 && i19 % 32 == 0 && i19 <= 2000000) {
                                 float[] fs13 = new float[i19];

                                 for (int i20 = 0; i20 < fs13.length; i20++) {
                                    fs13[i20] = dataInputStream.readFloat();
                                    if (!Float.isFinite(fs13[i20]) || Math.abs(fs13[i20]) > 4.0F) {
                                       throw new IOException("Invalid vertex");
                                    }
                                 }

                                 float f19 = array3.get(0).getAsFloat();
                                 float f16 = array3.get(1).getAsFloat();
                                 float f17 = array3.get(2).getAsFloat();
                                 if (Float.isFinite(f19 + f16 + f17) && !(Math.max(Math.abs(f19), Math.max(Math.abs(f16), Math.abs(f17))) > 2.0F)) {
                                    list2.add(
                                       new KnifeMesh.Snapshot(
                                          text2,
                                          f19,
                                          f16,
                                          f17,
                                          fs13,
                                          finishUv(fs13),
                                          white(fs13.length / 8),
                                          json4.get("tint").getAsBoolean(),
                                          track(json4, "equip"),
                                          track(json4, "inspect"),
                                          track(json4, "attack")
                                       )
                                    );
                                    continue;
                                 }

                                 throw new IOException("Invalid pivot coordinate");
                              }

                              throw new IOException("Invalid quad count");
                           }

                           throw new IOException("Invalid or duplicate knife part: " + text2);
                        }

                        if (dataInputStream.read() != -1) {
                           throw new IOException("Unexpected knife mesh trailer");
                        } else if (i18 == 4
                           ? set.equals(Set.of("body", "case")) || set.equals(Set.of("body"))
                           : set.equals(Set.of("body", "blade")) || set.equals(Set.of("safe", "blade", "bite", "latch"))) {
                           float f18 = json3.get("scale").getAsFloat();
                           if (Float.isFinite(f18) && !(f18 < 0.1F) && !(f18 > 2.0F)) {
                              return new KnifeMesh(
                                 List.copyOf(list2),
                                 f18,
                                 motion(json3.getAsJsonObject("root")),
                                 motion(json3.getAsJsonObject("arm")),
                                 json3.has("arm_fit") ? fit(json3.getAsJsonObject("arm_fit")) : null
                              );
                           } else {
                              throw new IOException("Invalid source scale");
                           }
                        } else {
                           throw new IOException("Incomplete knife assembly");
                        }
                     }
                  }
               }
            }
         } catch (IllegalArgumentException | IllegalStateException | UnsupportedOperationException | NullPointerException | JsonParseException jsonParseException) {
            throw new IOException("Malformed knife mesh", jsonParseException);
         }
      }
   }

   public KnifeMesh sharing(KnifeMesh knifeMesh, String text3) throws IOException {
      if (knifeMesh == null) {
         throw new IOException("Missing owner of shared knife part " + text3);
      } else {
         KnifeMesh.Snapshot snapshot2 = knifeMesh.parts()
            .stream()
            .filter(arg -> arg.name().equals(text3))
            .findFirst()
            .orElseThrow(() -> new IOException("Missing shared knife part " + text3));
         if (this.parts.stream().anyMatch(arg -> arg.name().equals(text3))) {
            throw new IOException("Duplicate shared knife part " + text3);
         } else {
            ArrayList list3 = new ArrayList<>(this.parts);
            list3.add(snapshot2);
            return new KnifeMesh(List.copyOf(list3), this.scale, this.root, this.arm, this.armFit);
         }
      }
   }

   private static int[] white(int i21) {
      int[] is2 = new int[i21];
      Arrays.fill(is2, -1);
      return is2;
   }

   private static KnifeMesh.Motion fit(JsonObject json6) throws IOException {
      KnifeMesh.Motion motion2 = motion(json6);

      for (float[][] fs14 : new float[][][]{motion2.idle(), motion2.equip(), motion2.inspect(), motion2.attack()}) {
         for (float[] fs15 : fs14) {
            if (fs15[0] * fs15[0] + fs15[1] * fs15[1] + fs15[2] * fs15[2] > 0.0484F || fs15[3] != 0.0F || fs15[4] != 0.0F || fs15[5] != 0.0F || fs15[6] != 1.0F
               )
             {
               throw new IOException("Invalid native arm clearance offset");
            }
         }
      }

      return motion2;
   }

   public record Motion(float[][] idle, float[][] equip, float[][] inspect, float[][] attack) {
      public void transform(MatrixStack matrices2, int i22, float f20, int i23) {
         float[][] fs16 = switch (i22) {
            case 1 -> this.equip;
            case 2 -> this.inspect;
            case 3 -> this.attack;
            default -> this.idle;
         };
         KnifeMesh.apply(matrices2, fs16, this.idle[0], i22, f20, i23);
      }

      public void translate(MatrixStack matrices3, int i24, float f21, int i25) {
         float[][] fs17 = switch (i24) {
            case 1 -> this.equip;
            case 2 -> this.inspect;
            case 3 -> this.attack;
            default -> this.idle;
         };
         float f22 = Math.clamp(f21, 0.0F, 1.0F) * (fs17.length - 1);
         int i26 = (int)f22;
         float f23 = f22 - i26;
         float[] fs18 = fs17[i26];
         float[] fs19 = fs17[Math.min(i26 + 1, fs17.length - 1)];
         matrices3.translate(i25 * (fs18[0] + (fs19[0] - fs18[0]) * f23), fs18[1] + (fs19[1] - fs18[1]) * f23, fs18[2] + (fs19[2] - fs18[2]) * f23);
      }
   }

   public record Snapshot(
      String name,
      float x,
      float y,
      float z,
      float[] vertices,
      float[] finishUv,
      int[] finishColor,
      boolean tint,
      float[][] equip,
      float[][] inspect,
      float[][] attack
   ) {
      public void transform(MatrixStack matrices4, int i27, float f24, int i28) {
         if (i27 != 0) {
            float[][] fs20 = switch (i27) {
               case 1 -> this.equip;
               case 2 -> this.inspect;
               default -> this.attack;
            };
            KnifeMesh.apply(matrices4, fs20, new float[]{0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F}, i27, f24, i28);
         }
      }
   }
}
