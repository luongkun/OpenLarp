package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;

public final class CapeMesh {
   private static final int INT_VALUE = 32;
   private static final int INT_VALUE2 = 6;
   private static final int INT_VALUE3 = 12;
   public static final List<CapeMesh.Quad> QUADS = buildQuads();
   public static final int INT_VALUE4 = 16;

   private static CapeMesh.Vertex vertex(double d2, double d3, double d4) {
      return new CapeMesh.Vertex(d2, Math.sqrt(Math.max(0.0, 1.0 - d2 * d2 - d3 * d3)) + d4, d3);
   }

   private static CapeMesh.Vertex ringVertex(double d5, int i, double d6) {
      double d7 = i * Math.PI * 2.0 / 32.0;
      return vertex(d5 * Math.cos(d7), d5 * Math.sin(d7), d6);
   }

   private static List<CapeMesh.Quad> buildQuads() {
      ArrayList list = new ArrayList();

      for (int i2 = 0; i2 < 6; i2++) {
         for (int i3 = 0; i3 < 32; i3++) {
            double d8 = i2 / 6.0;
            double d9 = (i2 + 1) / 6.0;
            list.add(
               new CapeMesh.Quad(
                  ringVertex(d8, i3, 0.0), ringVertex(d9, i3, 0.0), ringVertex(d9, i3 + 1, 0.0), ringVertex(d8, i3 + 1, 0.0), false, false
               )
            );
         }
      }

      for (int i5 = 0; i5 < 2; i5++) {
         for (int i7 = 0; i7 < 3; i7++) {
            double d23 = (i5 + i7 * 2) * Math.PI / 3.0 - (Math.PI / 2);
            double d24 = d23 + (Math.PI * 2.0 / 3.0);
            double d10 = 0.57 * Math.cos(d23);
            double d11 = 0.57 * Math.sin(d23);
            double d12 = 0.57 * Math.cos(d24);
            double d13 = 0.57 * Math.sin(d24);
            double d14 = Math.hypot(d12 - d10, d13 - d11);
            double d15 = -(d13 - d11) / d14 * 0.018;
            double d16 = (d12 - d10) / d14 * 0.018;

            for (int i4 = 0; i4 < 12; i4++) {
               double d17 = i4 / 12.0;
               double d18 = (i4 + 1) / 12.0;
               double d19 = d10 + (d12 - d10) * d17;
               double d20 = d11 + (d13 - d11) * d17;
               double d21 = d10 + (d12 - d10) * d18;
               double d22 = d11 + (d13 - d11) * d18;
               list.add(
                  new CapeMesh.Quad(
                     vertex(d19 + d15, d20 + d16, 0.025),
                     vertex(d21 + d15, d22 + d16, 0.025),
                     vertex(d21 - d15, d22 - d16, 0.025),
                     vertex(d19 - d15, d20 - d16, 0.025),
                     true,
                     false
                  )
               );
            }
         }
      }

      for (int i6 = 0; i6 < 32; i6++) {
         list.add(
            new CapeMesh.Quad(
               ringVertex(0.982, i6, 0.015),
               ringVertex(1.0, i6, 0.015),
               ringVertex(1.0, i6 + 1, 0.015),
               ringVertex(0.982, i6 + 1, 0.015),
               false,
               true
            )
         );
      }

      return List.copyOf(list);
   }

   public static void render(GeometrySink geometrySink, Matrix4f matrix, double d25, double d26, double d27, int i8, int i9, boolean flag) {
      for (CapeMesh.Quad quad : QUADS) {
         if (!quad.hem || flag) {
            int i10 = quad.symbol ? i9 : (quad.hem ? ColorMath.lerpColor(i8, i9, 0.25) : i8);
            emitVertex(geometrySink, matrix, quad.a, d25, d26, d27, i10);
            emitVertex(geometrySink, matrix, quad.b, d25, d26, d27, i10);
            emitVertex(geometrySink, matrix, quad.c, d25, d26, d27, i10);
            emitVertex(geometrySink, matrix, quad.d, d25, d26, d27, i10);
         }
      }
   }

   private static void emitVertex(GeometrySink geometrySink2, Matrix4f matrix2, CapeMesh.Vertex vertex2, double d28, double d29, double d30, int i11) {
      geometrySink2.modelVertex(matrix2, (float)(vertex2.x * d28), (float)(-0.5 - d30 - vertex2.rise * d29), (float)(vertex2.z * d28 + 0.035), i11);
   }

   private CapeMesh() {
   }

   public record Quad(CapeMesh.Vertex a, CapeMesh.Vertex b, CapeMesh.Vertex c, CapeMesh.Vertex d, boolean symbol, boolean hem) {
   }

   public record Vertex(double x, double rise, double z) {
   }
}
