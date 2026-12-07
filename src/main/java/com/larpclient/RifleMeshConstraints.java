package com.larpclient;

import java.util.Arrays;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class RifleMeshConstraints {
   public static final String TEXT = "ak47";
   public static final double DOUBLE_VALUE = -1.0;
   public static final double DOUBLE_VALUE2 = 8.0;
   public static final double DOUBLE_VALUE3 = -1.5;
   public static final double DOUBLE_VALUE4 = -2.0;
   public static final double DOUBLE_VALUE5 = 1.2;
   public static final double x = 3.3;
   public static final double DOUBLE_VALUE6 = 0.64;
   public static final float FLOAT_VALUE = -0.11886F;
   public static final float FLOAT_VALUE2 = -0.77511F;
   public static final float FLOAT_VALUE3 = -0.04688F;
   public static final float FLOAT_VALUE4 = -0.11886F;
   public static final float FLOAT_VALUE5 = -0.19011F;
   public static final int z = 32;
   public static final int INT_VALUE = 2;
   public static final int INT_VALUE2 = 12;
   public static final int INT_VALUE3 = 8;
   static final float FLOAT_VALUE6 = 1.0F;
   static final float FLOAT_VALUE7 = 4.5F;
   static final float FLOAT_VALUE8 = 1.6F;
   static final float FLOAT_VALUE9 = 14.0F;
   static final int INT_VALUE4 = 4;
   static final float FLOAT_VALUE10 = 7.0F;
   static final float FLOAT_VALUE11 = 0.035F;
   private static final float FLOAT_VALUE12 = 0.03125F;
   private static final float FLOAT_VALUE13 = 0.0625F;
   private static final int INT_VALUE5 = 2;
   private static final int INT_VALUE6 = 4;

   private RifleMeshConstraints() {
   }

   public static float[] buildVertices(PropMeshReader.Parts parts2) {
      if (parts2.parts().size() != 1) {
         throw new IllegalArgumentException("The rifle mesh has one part");
      } else {
         float[] fs = parts2.parts().getFirst().vertices();
         int i = fs.length / 15;
         float[] fs2 = new float[i * 4 * 8];
         int i2 = 0;

         for (int i3 = 0; i3 < i; i3++) {
            int i4 = i3 * 15;
            int[] is = null;
            if (i3 + 1 < i) {
               int i5 = i4 + 15;
               if (isDegenerate(fs, i4, i5) && isDegenerate(fs, i4 + 10, i5 + 5)) {
                  is = new int[]{i4, i4 + 5, i4 + 10, i5 + 10};
               } else if (isDegenerate(fs, i4, i5) && isDegenerate(fs, i4 + 5, i5 + 10)) {
                  is = new int[]{i5, i5 + 5, i5 + 10, i4 + 10};
               }
            }

            if (is == null) {
               is = new int[]{i4, i4 + 5, i4 + 10, i4 + 10};
            } else {
               i3++;
            }

            float[] fs3 = normals(fs, is[0], is[1], is[2]);

            for (int i6 : is) {
               int i7 = i2++ * 8;
               System.arraycopy(fs, i6, fs2, i7, 5);
               System.arraycopy(fs3, 0, fs2, i7 + 5, 3);
            }
         }

         return Arrays.copyOf(fs2, i2 * 8);
      }
   }

   private static boolean isDegenerate(float[] fs4, int i8, int i9) {
      return fs4[i8] == fs4[i9] && fs4[i8 + 1] == fs4[i9 + 1] && fs4[i8 + 2] == fs4[i9 + 2];
   }

   private static float[] normals(float[] fs5, int i10, int i11, int i12) {
      Vector3f vec = new Vector3f(fs5[i11] - fs5[i10], fs5[i11 + 1] - fs5[i10 + 1], fs5[i11 + 2] - fs5[i10 + 2])
         .cross(fs5[i12] - fs5[i10], fs5[i12 + 1] - fs5[i10 + 1], fs5[i12 + 2] - fs5[i10 + 2]);
      if (vec.lengthSquared() < 1.0E-20F) {
         return new float[]{0.0F, -1.0F, 0.0F};
      } else {
         vec.normalize();
         return new float[]{vec.x, vec.y, vec.z};
      }
   }

   public static void applyHold(MatrixStack matrices, boolean flag, double d, double d2, double d3, double d4) {
      if (flag) {
         matrices.translate(-0.0625, 0.5, -0.09375);
         matrices.multiply(new Quaternionf().rotationZYX((float)d3, (float)d2, (float)d));
      } else {
         matrices.translate(-0.125, 0.075, 0.20625);
         matrices.multiply(getQuaternionf());
      }

      matrices.scale((float)d4, (float)d4, (float)d4);
   }

   public static Quaternionf getQuaternionf() {
      float f = (float)Math.sin(0.64);
      float f2 = (float)Math.cos(0.64);
      return new Quaternionf().setFromNormalized(new Matrix3f(0.0F, 0.0F, 1.0F, -f2, f, 0.0F, -f, -f2, 0.0F));
   }

   public static int boneIndex(float f3, int i13) {
      if (!(f3 >= 0.0F)) {
         return -1;
      } else {
         int i14 = (int)Math.floor(f3 * 32.0F / 2.0F) - i13;
         return i14 >= 0 && i14 < 12 ? i14 : -1;
      }
   }

   public static float boneY(float f4, int i15) {
      return f4 * 32.0F - i15 * 2;
   }

   public static float[] animate(float f5) {
      RifleMeshConstraints.State state = new RifleMeshConstraints.State();
      int i16 = boneIndex(f5, 0);
      if (i16 >= 0) {
         float f6 = boneY(f5, i16);
         if (f6 < 1.0F) {
            float f7 = (float)Math.sqrt(1.0F - f6 / 1.0F);
            float f8 = 0.3F * f7;
            float f9 = 0.085F * f7;
            float f10 = 0.5F;
            float f11 = 1.0F;
            float f12 = -0.78511F;
            float f13 = f12 - f8;
            state.addQuad(
               new float[]{-f9, -0.11886F, f12, f10, 0.0F},
               new float[]{f9, -0.11886F, f12, f10, 1.0F},
               new float[]{f9, -0.11886F, f13, f11, 1.0F},
               new float[]{-f9, -0.11886F, f13, f11, 0.0F}
            );
            state.addQuad(
               new float[]{0.0F, -0.11886F - f9, f12, f10, 0.0F},
               new float[]{0.0F, -0.11886F + f9, f12, f10, 1.0F},
               new float[]{0.0F, -0.11886F + f9, f13, f11, 1.0F},
               new float[]{0.0F, -0.11886F - f9, f13, f11, 0.0F}
            );
            double d5 = i16 * 1.1;
            float f15 = f9 * 1.5F;
            float f16 = (float)Math.cos(d5) * f15;
            float f17 = (float)Math.sin(d5) * f15;
            float f18 = f12 - 0.02F;
            state.addQuad(
               new float[]{-f16 + f17, -0.11886F - f17 - f16, f18, f10, 0.0F},
               new float[]{f16 + f17, -0.11886F + f17 - f16, f18, f11, 0.0F},
               new float[]{f16 - f17, -0.11886F + f17 + f16, f18, f11, 1.0F},
               new float[]{-f16 - f17, -0.11886F - f17 + f16, f18, f10, 1.0F}
            );
         }
      }

      for (int i17 = 0; i17 < 2; i17++) {
         int i18 = boneIndex(f5, i17);
         if (i18 >= 0) {
            float f19 = boneY(f5, i18) * 4.5F;
            float f20 = Math.max(0.0F, f19 - 1.6F);
            if (!(f20 >= 14.0F)) {
               float f21 = (float)Math.sin(i18 * 2.39) * 0.022F;
               float f22 = (float)Math.sin(i18 * 1.71 + 1.0) * 0.018F;
               Vector3f vec2 = new Vector3f(f21, f22, -1.0F).normalize();
               float f23 = 0.018F;
               float f24 = 0.15625F;
               float f14 = 0.015625F;
               float f25 = 0.484375F;
               float[] fs6 = transform(vec2, f20);
               float[] fs7 = transform(vec2, Math.min(f19, 14.0F));
               state.addQuad(
                  new float[]{fs6[0] - f23, fs6[1], fs6[2], f14, f24},
                  new float[]{fs6[0] + f23, fs6[1], fs6[2], f14, f24},
                  new float[]{fs7[0] + f23, fs7[1], fs7[2], f25, f24},
                  new float[]{fs7[0] - f23, fs7[1], fs7[2], f25, f24}
               );
               state.addQuad(
                  new float[]{fs6[0], fs6[1] - f23, fs6[2], f14, f24},
                  new float[]{fs6[0], fs6[1] + f23, fs6[2], f14, f24},
                  new float[]{fs7[0], fs7[1] + f23, fs7[2], f25, f24},
                  new float[]{fs7[0], fs7[1] - f23, fs7[2], f25, f24}
               );
            }
         }
      }

      return state.toArray();
   }

   private static float[] transform(Vector3f vec3, float f26) {
      return new float[]{vec3.x * f26, -0.11886F + vec3.y * f26, -0.77511F + vec3.z * f26};
   }

   public static float[] aimPose(float f27, Vector3f vec4) {
      RifleMeshConstraints.State state2 = new RifleMeshConstraints.State();

      for (int i19 = 0; i19 < 4; i19++) {
         int i20 = boneIndex(f27, i19);
         if (i20 >= 0) {
            float f28 = boneY(f27, i20);
            if (!(f28 >= 7.0F)) {
               float f29 = (float)Math.sin(i20 * 3.7) * 0.008F;
               Vector3f vec5 = new Vector3f(-0.04688F, -0.11886F, -0.19011F)
                  .add(new Vector3f(-0.055F + f29, -0.045F, 0.012F).mul(f28))
                  .add(new Vector3f(vec4).mul(0.0175F * f28 * f28));
               Quaternionf rotation = new Quaternionf().rotationXYZ(f28 * 0.9F + i20, f28 * 1.3F, i20 * 0.7F);
               addBone(state2, vec5, rotation, 0.011F, 0.011F, 0.028F, 0.28125F);
            }
         }
      }

      return state2.toArray();
   }

   private static void addBone(RifleMeshConstraints.State state3, Vector3f vec6, Quaternionf rotation2, float f30, float f31, float f32, float f33) {
      float[][] fs8 = new float[][]{{1.0F, 0.0F, 0.0F}, {-1.0F, 0.0F, 0.0F}, {0.0F, 1.0F, 0.0F}, {0.0F, -1.0F, 0.0F}, {0.0F, 0.0F, 1.0F}, {0.0F, 0.0F, -1.0F}};
      float[] fs9 = new float[]{f30, f31, f32};

      for (float[] fs10 : fs8) {
         int i21 = fs10[0] != 0.0F ? 0 : (fs10[1] != 0.0F ? 1 : 2);
         int i22 = (i21 + 1) % 3;
         int i23 = (i21 + 2) % 3;
         float f34 = fs10[i21];
         float f35 = (i21 == 2 ? 1.5F : 0.5F) * 0.03125F;
         float[][] fs11 = new float[4][];
         float[][] fs12 = new float[][]{{-1.0F, -1.0F}, {1.0F, -1.0F}, {1.0F, 1.0F}, {-1.0F, 1.0F}};

         for (int i24 = 0; i24 < 4; i24++) {
            float[] fs13 = fs12[f34 > 0.0F ? i24 : 3 - i24];
            Vector3f vec7 = new Vector3f();
            vec7.setComponent(i21, f34 * fs9[i21]);
            vec7.setComponent(i22, fs13[0] * fs9[i22]);
            vec7.setComponent(i23, fs13[1] * fs9[i23]);
            rotation2.transform(vec7).add(vec6);
            fs11[i24] = new float[]{vec7.x, vec7.y, vec7.z, f35, f33};
         }

         Vector3f vec8 = rotation2.transform(new Vector3f(fs10[0], fs10[1], fs10[2]));
         state3.append(fs11, vec8);
      }
   }

   private static final class State {
      private float[] floats = new float[512];
      private int intValue;

      void addQuad(float[] fs14, float[] fs15, float[] fs16, float[] fs17) {
         this.append(new float[][]{fs14, fs15, fs16, fs17}, null);
         this.append(new float[][]{fs17, fs16, fs15, fs14}, null);
      }

      void append(float[][] fs18, Vector3f vec9) {
         if (vec9 == null) {
            Vector3f vec10 = new Vector3f(fs18[1][0] - fs18[0][0], fs18[1][1] - fs18[0][1], fs18[1][2] - fs18[0][2])
               .cross(fs18[2][0] - fs18[0][0], fs18[2][1] - fs18[0][1], fs18[2][2] - fs18[0][2]);
            vec9 = vec10.lengthSquared() < 1.0E-20F ? new Vector3f(0.0F, -1.0F, 0.0F) : vec10.normalize();
         }

         if (this.intValue + 32 > this.floats.length) {
            this.floats = Arrays.copyOf(this.floats, this.floats.length * 2);
         }

         for (float[] fs19 : fs18) {
            System.arraycopy(fs19, 0, this.floats, this.intValue, 5);
            this.floats[this.intValue + 5] = vec9.x;
            this.floats[this.intValue + 6] = vec9.y;
            this.floats[this.intValue + 7] = vec9.z;
            this.intValue += 8;
         }
      }

      float[] toArray() {
         return Arrays.copyOf(this.floats, this.intValue);
      }
   }
}
