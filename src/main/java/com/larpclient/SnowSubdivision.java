package com.larpclient;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.Vector2f;
import net.minecraft.client.util.math.MatrixStack.Entry;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class SnowSubdivision {
   public static final float FLOAT_VALUE = 0.55F;
   public static final int INT_VALUE = 9;

   public static VertexConsumer wrap(VertexConsumer consumer) {
      return (VertexConsumer)(TerrainMaterialClassifier.hasMaterial() ? new SnowSubdivision.Output(consumer) : consumer);
   }

   public static void subdivide(
      VertexConsumer consumer2, Entry entry, BakedQuad bakedQuad, float[] fs, float f, float f2, float f3, float f4, int[] is, int i, int i2
   ) {
      if (i2 >= 1 && i2 <= 3) {
         Vector3fc vector3fc = bakedQuad.position0();
         Vector3fc vector3fc2 = bakedQuad.position1();
         Vector3fc vector3fc3 = bakedQuad.position3();
         int i3 = isHorizontal(vector3fc, vector3fc2) ? i2 : 1;
         int i4 = isHorizontal(vector3fc, vector3fc3) ? i2 : 1;

         for (int i5 = 0; i5 < i4; i5++) {
            for (int i6 = 0; i6 < i3; i6++) {
               float f5 = (float)i6 / i3;
               float f6 = (float)(i6 + 1) / i3;
               float f7 = (float)i5 / i4;
               float f8 = (float)(i5 + 1) / i4;
               float[] fs2 = new float[]{f5, f6, f6, f5};
               float[] fs3 = new float[]{f7, f7, f8, f8};
               Vector3f[] vecs = new Vector3f[4];
               long[] ls = new long[4];
               float[] fs4 = new float[4];
               int[] is2 = new int[4];

               for (int i7 = 0; i7 < 4; i7++) {
                  float f9 = fs2[i7];
                  float f10 = fs3[i7];
                  vecs[i7] = new Vector3f(
                     bilinear(vector3fc.x(), vector3fc2.x(), bakedQuad.position2().x(), vector3fc3.x(), f9, f10),
                     bilinear(vector3fc.y(), vector3fc2.y(), bakedQuad.position2().y(), vector3fc3.y(), f9, f10),
                     bilinear(vector3fc.z(), vector3fc2.z(), bakedQuad.position2().z(), vector3fc3.z(), f9, f10)
                  );
                  ls[i7] = Vector2f.toLong(uvAt(bakedQuad, f9, f10, true), uvAt(bakedQuad, f9, f10, false));
                  fs4[i7] = bilinear(fs[0], fs[1], fs[2], fs[3], f9, f10);
                  is2[i7] = colorAt(is, f9, f10);
               }

               BakedQuad bakedQuad2 = new BakedQuad(
                  vecs[0],
                  vecs[1],
                  vecs[2],
                  vecs[3],
                  ls[0],
                  ls[1],
                  ls[2],
                  ls[3],
                  bakedQuad.tintIndex(),
                  bakedQuad.face(),
                  bakedQuad.sprite(),
                  bakedQuad.shade(),
                  bakedQuad.lightEmission()
               );
               consumer2.quad(entry, bakedQuad2, fs4, f, f2, f3, f4, is2, i);
            }
         }
      } else {
         throw new IllegalArgumentException("Unbounded snow subdivision");
      }
   }

   private static boolean isHorizontal(Vector3fc vector3fc4, Vector3fc vector3fc5) {
      return Math.abs(vector3fc4.x() - vector3fc5.x()) + Math.abs(vector3fc4.z() - vector3fc5.z()) > 1.0E-5F;
   }

   private static float bilinear(float f11, float f12, float f13, float f14, float f15, float f16) {
      return f15 >= f16 ? f11 + (f12 - f11) * (f15 - f16) + (f13 - f11) * f16 : f11 + (f13 - f11) * f15 + (f14 - f11) * (f16 - f15);
   }

   private static float uvAt(BakedQuad bakedQuad3, float f17, float f18, boolean flag) {
      return flag
         ? bilinear(
            Vector2f.getX(bakedQuad3.packedUV0()), Vector2f.getX(bakedQuad3.packedUV1()), Vector2f.getX(bakedQuad3.packedUV2()), Vector2f.getX(bakedQuad3.packedUV3()), f17, f18
         )
         : bilinear(
            Vector2f.getY(bakedQuad3.packedUV0()), Vector2f.getY(bakedQuad3.packedUV1()), Vector2f.getY(bakedQuad3.packedUV2()), Vector2f.getY(bakedQuad3.packedUV3()), f17, f18
         );
   }

   private static int colorAt(int[] is3, float f19, float f20) {
      int i8 = 0;

      for (int i9 : new int[]{0, 16}) {
         i8 |= Math.clamp(
               (long)Math.round(bilinear(is3[0] >>> i9 & 65535, is3[1] >>> i9 & 65535, is3[2] >>> i9 & 65535, is3[3] >>> i9 & 65535, f19, f20)),
               0,
               240
            )
            << i9;
      }

      return i8;
   }

   private SnowSubdivision() {
   }

   private record Output(VertexConsumer output) implements VertexConsumer {
      @Override
      public void quad(Entry entry2, BakedQuad bakedQuad4, float[] fs5, float f21, float f22, float f23, float f24, int[] is4, int i10) {
         int i11 = TerrainMaterialClassifier.faceIndex(bakedQuad4, is4);
         if (i11 == 0) {
            this.output.quad(entry2, bakedQuad4, fs5, f21, f22, f23, f24, is4, i10);
         } else {
            SnowSubdivision.subdivide(this.output, entry2, bakedQuad4, fs5, f21, f22, f23, f24, is4, i10, i11);
         }
      }

      @Override
      public VertexConsumer vertex(float f25, float f26, float f27) {
         this.output.vertex(f25, f26, f27);
         return this;
      }

      @Override
      public VertexConsumer color(int i12, int i13, int i14, int i15) {
         this.output.color(i12, i13, i14, i15);
         return this;
      }

      @Override
      public VertexConsumer color(int i16) {
         this.output.color(i16);
         return this;
      }

      @Override
      public VertexConsumer texture(float f28, float f29) {
         this.output.texture(f28, f29);
         return this;
      }

      @Override
      public VertexConsumer overlay(int i17, int i18) {
         this.output.overlay(i17, i18);
         return this;
      }

      @Override
      public VertexConsumer light(int i19, int i20) {
         this.output.light(i19, i20);
         return this;
      }

      @Override
      public VertexConsumer normal(float f30, float f31, float f32) {
         this.output.normal(f30, f31, f32);
         return this;
      }

      @Override
      public VertexConsumer lineWidth(float f33) {
         this.output.lineWidth(f33);
         return this;
      }
   }
}
