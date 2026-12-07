package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;

public final class ChinaHatMesh {
   private static final int INT_VALUE = 64;
   private static final int INT_VALUE2 = 3;
   public static final List<ChinaHatMesh.Quad> QUADS = buildQuads();
   private static final double[] DOUBLES = new double[65];
   private static final double[] DOUBLES2 = new double[65];

   private static ChinaHatMesh.Ring ring(double d2, int i, double d3) {
      double d4 = i * Math.PI * 2.0 / 64.0;
      double d5 = Math.cos(d4);
      double d6 = Math.sin(d4);
      double d7 = 0.76 + 0.18 * Math.max(0.0, -0.6 * d5 + 0.8 * d6);
      return new ChinaHatMesh.Ring(d5 * d2, d3, d6 * d2, d2, d7);
   }

   private static List<ChinaHatMesh.Quad> buildQuads() {
      ArrayList list = new ArrayList();

      for (int i2 = 0; i2 < 3; i2++) {
         double d8 = i2 / 3.0;
         double d9 = (i2 + 1) / 3.0;

         for (int i3 = 0; i3 < 64; i3++) {
            list.add(
               new ChinaHatMesh.Quad(
                  ring(d8, i3, 1.0 - d8), ring(d9, i3, 1.0 - d9), ring(d9, i3 + 1, 1.0 - d9), ring(d8, i3 + 1, 1.0 - d8), false
               )
            );
         }
      }

      for (int i4 = 0; i4 < 64; i4++) {
         list.add(new ChinaHatMesh.Quad(ring(0.96, i4, -0.022), ring(1.0, i4, 0.0), ring(1.0, i4 + 1, 0.0), ring(0.96, i4 + 1, -0.022), true));
      }

      return List.copyOf(list);
   }

   public static int shade(int i5, double d10) {
      return i5 & 0xFF000000 | (int)((i5 >>> 16 & 0xFF) * d10) << 16 | (int)((i5 >>> 8 & 0xFF) * d10) << 8 | (int)((i5 & 0xFF) * d10);
   }

   public static void render(GeometrySink geometrySink, Matrix4f matrix, double d11, double d12, double d13, int i6, int i7, boolean flag) {
      geometrySink.blend(ParticleStyle.Blend.ALPHA);

      for (ChinaHatMesh.Quad quad : QUADS) {
         renderRing(geometrySink, matrix, quad.a, quad.brim, d11, d12, d13, i6, i7);
         renderRing(geometrySink, matrix, quad.b, quad.brim, d11, d12, d13, i6, i7);
         renderRing(geometrySink, matrix, quad.c, quad.brim, d11, d12, d13, i6, i7);
         renderRing(geometrySink, matrix, quad.d, quad.brim, d11, d12, d13, i6, i7);
      }

      if (flag) {
         geometrySink.blend(ParticleStyle.Blend.ADDITIVE);
         emitVertex(geometrySink, matrix, d11, d13, 0.014, ColorMath.fade(i7, 0.22));
         emitVertex(geometrySink, matrix, d11, d13, 0.004, ColorMath.lerpColor(i7, i7 & 0xFF000000 | 16777215, 0.52));
         geometrySink.blend(ParticleStyle.Blend.ALPHA);
      }
   }

   private static void emitVertex(GeometrySink geometrySink2, Matrix4f matrix2, double d14, double d15, double d16, int i8) {
      float f = (float)(-0.503 - d15);

      for (int i9 = 0; i9 < 64; i9++) {
         geometrySink2.modelVertex(matrix2, (float)(DOUBLES[i9] * (d14 - d16)), f, (float)(DOUBLES2[i9] * (d14 - d16)), i8);
         geometrySink2.modelVertex(matrix2, (float)(DOUBLES[i9] * (d14 + d16)), f, (float)(DOUBLES2[i9] * (d14 + d16)), i8);
         geometrySink2.modelVertex(matrix2, (float)(DOUBLES[i9 + 1] * (d14 + d16)), f, (float)(DOUBLES2[i9 + 1] * (d14 + d16)), i8);
         geometrySink2.modelVertex(matrix2, (float)(DOUBLES[i9 + 1] * (d14 - d16)), f, (float)(DOUBLES2[i9 + 1] * (d14 - d16)), i8);
      }
   }

   private static void renderRing(
      GeometrySink geometrySink3, Matrix4f matrix3, ChinaHatMesh.Ring ring2, boolean flag2, double d17, double d18, double d19, int i10, int i11
   ) {
      int i12 = flag2 ? shade(i11, 0.58) : shade(ColorMath.lerpColor(i10, i11, ring2.radius), ring2.light);
      emitRingVertex(geometrySink3, matrix3, ring2, d17, d18, d19, i12);
   }

   private static void emitRingVertex(GeometrySink geometrySink4, Matrix4f matrix4, ChinaHatMesh.Ring ring3, double d20, double d21, double d22, int i13) {
      geometrySink4.modelVertex(matrix4, (float)(ring3.x * d20), (float)(-0.5 - d22 - ring3.rise * d21), (float)(ring3.z * d20), i13);
   }

   private ChinaHatMesh() {
   }

   static {
      for (int i14 = 0; i14 <= 64; i14++) {
         DOUBLES[i14] = Math.cos(i14 * Math.PI * 2.0 / 64.0);
         DOUBLES2[i14] = Math.sin(i14 * Math.PI * 2.0 / 64.0);
      }
   }

   public record Quad(ChinaHatMesh.Ring a, ChinaHatMesh.Ring b, ChinaHatMesh.Ring c, ChinaHatMesh.Ring d, boolean brim) {
   }

   public record Ring(double x, double rise, double z, double radius, double light) {
   }
}
