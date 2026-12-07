package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class HitboxSilhouette {
   public static final double DOUBLE_VALUE = 0.25;
   public static final double DOUBLE_VALUE2 = 0.012;

   public static HitboxSilhouette.Shape build(Box box, double d, double d2, HitboxSilhouette.FootprintSource footprintSource, boolean flag) {
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();
      if (d > 0.0 && Double.isFinite(d)) {
         double d3 = Math.min(8.0, d + Math.max(box.getLengthX(), box.getLengthZ()) / 2.0 + 0.25);
         Vec3d vec = box.getCenter();
         int i = (int)Math.floor((vec.x - d3) / 0.25);
         int i2 = (int)Math.ceil((vec.x + d3) / 0.25);
         int i3 = (int)Math.floor((vec.z - d3) / 0.25);
         int i4 = (int)Math.ceil((vec.z + d3) / 0.25);

         for (int i5 = i; i5 < i2; i5++) {
            for (int i6 = i3; i6 < i4; i6++) {
               double d4 = i5 * 0.25;
               double d5 = i6 * 0.25;
               HitboxSilhouette.Footprint footprint2 = footprintSource.footprintAt(d4 + 0.125, d5 + 0.125);
               if (footprint2 != null) {
                  double d6 = Math.max(d4, footprint2.minX);
                  double d7 = Math.min(d4 + 0.25, footprint2.maxX);
                  double d8 = Math.max(d5, footprint2.minZ);
                  double d9 = Math.min(d5 + 0.25, footprint2.maxZ);
                  if (!(d6 >= d7)
                     && !(d8 >= d9)
                     && isCovered(footprintSource, d6 + 1.0E-5, d8 + 1.0E-5, footprint2.y)
                     && isCovered(footprintSource, d7 - 1.0E-5, d8 + 1.0E-5, footprint2.y)
                     && isCovered(footprintSource, d7 - 1.0E-5, d9 - 1.0E-5, footprint2.y)
                     && isCovered(footprintSource, d6 + 1.0E-5, d9 - 1.0E-5, footprint2.y)) {
                     Vec3d vec2 = new Vec3d(d6, footprint2.y + 0.012, d8);
                     Vec3d vec3 = new Vec3d(d7, footprint2.y + 0.012, d8);
                     Vec3d vec4 = new Vec3d(d7, footprint2.y + 0.012, d9);
                     Vec3d vec5 = new Vec3d(d6, footprint2.y + 0.012, d9);
                     addEdge(box, d, d2, vec2, vec3, vec4, list, flag ? list2 : null);
                     addEdge(box, d, d2, vec2, vec4, vec5, list, flag ? list2 : null);
                     traceEdge(box, d, d2, footprintSource, vec2, vec3, 0.0, -0.003, footprint2.y, list);
                     traceEdge(box, d, d2, footprintSource, vec3, vec4, 0.003, 0.0, footprint2.y, list);
                     traceEdge(box, d, d2, footprintSource, vec4, vec5, 0.0, 0.003, footprint2.y, list);
                     traceEdge(box, d, d2, footprintSource, vec5, vec2, -0.003, 0.0, footprint2.y, list);
                  }
               }
            }
         }

         return new HitboxSilhouette.Shape(List.copyOf(list), List.copyOf(list2));
      } else {
         return new HitboxSilhouette.Shape(List.of(), List.of());
      }
   }

   private static boolean isCovered(HitboxSilhouette.FootprintSource footprintSource2, double d10, double d11, double d12) {
      HitboxSilhouette.Footprint footprint3 = footprintSource2.footprintAt(d10, d11);
      return footprint3 != null && Math.abs(footprint3.y - d12) < 0.001;
   }

   private static void traceEdge(
      Box box2,
      double d13,
      double d14,
      HitboxSilhouette.FootprintSource footprintSource3,
      Vec3d vec6,
      Vec3d vec7,
      double d15,
      double d16,
      double d17,
      List<HitboxSilhouette.Line> list3
   ) {
      HitboxSilhouette.Footprint footprint4 = footprintSource3.footprintAt((vec6.x + vec7.x) / 2.0 + d15, (vec6.z + vec7.z) / 2.0 + d16);
      if (footprint4 != null && !(d17 - footprint4.y < 0.001) && !(d17 - footprint4.y > 1.05)) {
         Vec3d vec8 = vec6.add(d15, 0.0, d16);
         Vec3d vec9 = vec7.add(d15, 0.0, d16);
         Vec3d vec10 = new Vec3d(vec9.x, footprint4.y + 0.012, vec9.z);
         Vec3d vec11 = new Vec3d(vec8.x, footprint4.y + 0.012, vec8.z);
         addEdge(box2, d13, d14, vec8, vec9, vec10, list3, null);
         addEdge(box2, d13, d14, vec8, vec10, vec11, list3, null);
      }
   }

   public static double heightAbove(Box box3, Vec3d vec12, double d18, double d19) {
      return RayBoxMath.distanceTo(vec12.add(0.0, d18 - 0.012, 0.0), box3) - d19;
   }

   private static void addEdge(
      Box box4, double d20, double d21, Vec3d vec13, Vec3d vec14, Vec3d vec15, List<HitboxSilhouette.Line> list4, List<HitboxSilhouette.Triangle> list5
   ) {
      Vec3d[] vecs = new Vec3d[]{vec13, vec14, vec15};
      double[] ds = new double[]{heightAbove(box4, vec13, d21, d20), heightAbove(box4, vec14, d21, d20), heightAbove(box4, vec15, d21, d20)};
      if ((!(ds[0] > 0.0) || !(ds[1] > 0.0) || !(ds[2] > 0.0)) && (list5 != null || !(ds[0] <= 0.0) || !(ds[1] <= 0.0) || !(ds[2] <= 0.0))) {
         ArrayList list6 = new ArrayList(4);
         ArrayList list7 = new ArrayList(2);

         for (int i7 = 0; i7 < 3; i7++) {
            int i8 = (i7 + 1) % 3;
            if (ds[i7] <= 0.0) {
               list6.add(vecs[i7]);
            }

            if (ds[i7] <= 0.0 != ds[i8] <= 0.0) {
               Vec3d vec16 = projectPoint(box4, d20, d21, vecs[i7], vecs[i8], ds[i7] <= 0.0);
               list6.add(vec16);
               list7.add(vec16);
            }
         }

         if (list7.size() == 2 && ((Vec3d)list7.get(0)).squaredDistanceTo((Vec3d)list7.get(1)) > 1.0E-12) {
            list4.add(new HitboxSilhouette.Line((Vec3d)list7.get(0), (Vec3d)list7.get(1)));
         }

         if (list5 != null) {
            for (int i9 = 1; i9 + 1 < list6.size(); i9++) {
               list5.add(new HitboxSilhouette.Triangle((Vec3d)list6.get(0), (Vec3d)list6.get(i9), (Vec3d)list6.get(i9 + 1)));
            }
         }
      }
   }

   private static Vec3d projectPoint(Box box5, double d22, double d23, Vec3d vec17, Vec3d vec18, boolean flag2) {
      double d24 = 0.0;
      double d25 = 1.0;

      for (int i10 = 0; i10 < 12; i10++) {
         double d26 = (d24 + d25) / 2.0;
         if (heightAbove(box5, vec17.lerp(vec18, d26), d23, d22) <= 0.0 == flag2) {
            d24 = d26;
         } else {
            d25 = d26;
         }
      }

      return vec17.lerp(vec18, (d24 + d25) / 2.0);
   }

   public static HitboxSilhouette.Footprint footprint(List<Box> list8, double d27, double d28, double d29) {
      Box box6 = null;

      for (Box box7 : list8) {
         if (!(d27 < box7.minX)
            && !(d27 >= box7.maxX)
            && !(d28 < box7.minZ)
            && !(d28 >= box7.maxZ)
            && !(box7.maxY < d29 - 1.5)
            && !(box7.maxY > d29 + 1.05)) {
            byte b2 = 0;

            for (Box box8 : list8) {
               if (d27 >= box8.minX
                  && d27 < box8.maxX
                  && d28 >= box8.minZ
                  && d28 < box8.maxZ
                  && box8.minY <= box7.maxY + 0.001
                  && box8.maxY > box7.maxY + 0.001) {
                  b2 = 1;
                  break;
               }
            }

            if (b2 == 0
               && (
                  box6 == null
                     || Math.abs(box7.maxY - d29) < Math.abs(box6.maxY - d29)
                     || Math.abs(box7.maxY - d29) == Math.abs(box6.maxY - d29) && box7.maxY > box6.maxY
               )) {
               box6 = box7;
            }
         }
      }

      return box6 == null ? null : new HitboxSilhouette.Footprint(box6.minX, box6.minZ, box6.maxX, box6.maxZ, box6.maxY);
   }

   private HitboxSilhouette() {
   }

   public record Footprint(double minX, double minZ, double maxX, double maxZ, double y) {
   }

   @FunctionalInterface
   public interface FootprintSource {
      HitboxSilhouette.Footprint footprintAt(double var1, double var3);
   }

   public record Line(Vec3d from, Vec3d to) {
   }

   public record Shape(List<HitboxSilhouette.Line> outline, List<HitboxSilhouette.Triangle> fill) {
   }

   public record Triangle(Vec3d a, Vec3d b, Vec3d c) {
   }
}
