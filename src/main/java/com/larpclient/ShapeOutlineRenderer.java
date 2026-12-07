package com.larpclient;

import net.minecraft.util.math.Box;

public final class ShapeOutlineRenderer {
   public static void render(
      EffectGeometryRenderer effectGeometryRenderer, boolean flag, ShapeOutline shapeOutline, Box box, double d, int i, double d2, double d3, double d4, double d5
   ) {
      effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);
      Box box2 = box;

      for (ShapeOutline.Edge edge : shapeOutline.edges()) {
         double d6 = map(edge.ax(), box2.minX, box2.maxX);
         double d7 = map(edge.ay(), box2.minY, box2.maxY);
         double d8 = map(edge.az(), box2.minZ, box2.maxZ);
         double d9 = map(edge.bx(), box2.minX, box2.maxX);
         double d10 = map(edge.by(), box2.minY, box2.maxY);
         double d11 = map(edge.bz(), box2.minZ, box2.maxZ);
         double d12 = d * d2;
         if (d5 > 0.0) {
            int i2 = ColorMath.fade(i, d12 * d5 * (flag ? 0.25 : 0.09));
            effectGeometryRenderer.triangle(d6, d7, d8, d9, d10, d11, d3 * 3.0, d3 * 3.0, i2, i2);
            if (!flag) {
               effectGeometryRenderer.triangle(d6, d7, d8, d9, d10, d11, d3 * 5.0, d3 * 5.0, ColorMath.fade(i2, 0.35), ColorMath.fade(i2, 0.35));
            }
         }

         if (!flag) {
            int i3 = ColorMath.fade(i, d12);
            effectGeometryRenderer.triangle(d6, d7, d8, d9, d10, d11, d3, d3, i3, i3);
         }
      }

      effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
      if (!flag && d4 > 0.0) {
         for (Box box3 : shapeOutline.boxes()) {
            boxOutline(
               effectGeometryRenderer,
               new Box(
                  map(box3.minX, box2.minX, box2.maxX),
                  map(box3.minY, box2.minY, box2.maxY),
                  map(box3.minZ, box2.minZ, box2.maxZ),
                  map(box3.maxX, box2.minX, box2.maxX),
                  map(box3.maxY, box2.minY, box2.maxY),
                  map(box3.maxZ, box2.minZ, box2.maxZ)
               ),
               ColorMath.fade(i, d * d4)
            );
         }
      }
   }

   private static double map(double d13, double d14, double d15) {
      return ShapeOutline.map(d13, d14, d15);
   }

   private static void boxOutline(EffectGeometryRenderer effectGeometryRenderer2, Box box4, int i4) {
      double d16 = box4.minX;
      double d17 = box4.minY;
      double d18 = box4.minZ;
      double d19 = box4.maxX;
      double d20 = box4.maxY;
      double d21 = box4.maxZ;
      quad(effectGeometryRenderer2, i4, d16, d17, d18, d19, d17, d18, d19, d20, d18, d16, d20, d18);
      quad(effectGeometryRenderer2, i4, d16, d17, d21, d16, d20, d21, d19, d20, d21, d19, d17, d21);
      quad(effectGeometryRenderer2, i4, d16, d17, d18, d16, d20, d18, d16, d20, d21, d16, d17, d21);
      quad(effectGeometryRenderer2, i4, d19, d17, d18, d19, d17, d21, d19, d20, d21, d19, d20, d18);
      quad(effectGeometryRenderer2, i4, d16, d17, d18, d16, d17, d21, d19, d17, d21, d19, d17, d18);
      quad(effectGeometryRenderer2, i4, d16, d20, d18, d19, d20, d18, d19, d20, d21, d16, d20, d21);
   }

   private static void quad(
      EffectGeometryRenderer effectGeometryRenderer3,
      int i5,
      double d22,
      double d23,
      double d24,
      double d25,
      double d26,
      double d27,
      double d28,
      double d29,
      double d30,
      double d31,
      double d32,
      double d33
   ) {
      effectGeometryRenderer3.vertex(d22, d23, d24, i5);
      effectGeometryRenderer3.vertex(d25, d26, d27, i5);
      effectGeometryRenderer3.vertex(d28, d29, d30, i5);
      effectGeometryRenderer3.vertex(d31, d32, d33, i5);
   }

   private ShapeOutlineRenderer() {
   }
}
