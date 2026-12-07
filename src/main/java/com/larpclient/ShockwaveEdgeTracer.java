package com.larpclient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class ShockwaveEdgeTracer {
   public static final double DOUBLE_VALUE = 8.0;
   public static final double DOUBLE_VALUE2 = 0.012;
   public static final int INT_VALUE = 361;
   public static final int INT_VALUE2 = 32;
   public static final int INT_VALUE3 = 128;
   public static final int INT_VALUE4 = 4096;

   public static List<ShockwaveEdgeTracer.Edge> edges(Vec3d vec, double d, ShockwaveEdgeTracer.ShapeSource shapeSource) {
      double d2 = Math.clamp(d, 0.5, 8.0);
      ArrayList<int[]> list = new ArrayList<>();

      for (int i = (int)Math.floor(vec.x - d2); i <= Math.floor(vec.x + d2); i++) {
         for (int i2 = (int)Math.floor(vec.z - d2); i2 <= Math.floor(vec.z + d2); i2++) {
            double d3 = Math.max(Math.max(i - vec.x, vec.x - (i + 1)), 0.0);
            double d4 = Math.max(Math.max(i2 - vec.z, vec.z - (i2 + 1)), 0.0);
            if (d3 * d3 + d4 * d4 <= d2 * d2) {
               list.add(new int[]{i, i2});
            }
         }
      }

      list.sort(Comparator.comparingDouble(arg -> Math.hypot(arg[0] + 0.5 - vec.x, arg[1] + 0.5 - vec.z)));
      LinkedHashMap map = new LinkedHashMap();
      int i4 = 0;

      for (int[] is : list) {
         if (i4++ >= 361 || map.size() >= 4096) {
            break;
         }

         int i5 = is[0];
         int i3 = is[1];
         List list2 = shapeSource.boxesAt(i5, i3);
         if (list2.size() <= 32) {
            List list3 = trace(list2, i5, i3, vec.y);

            for (ShockwaveEdgeTracer.Strip strip : (Iterable<ShockwaveEdgeTracer.Strip>) (Iterable<?>) list3) {
               addEdge(map, strip, stripHeight(list3, strip, 0), 0, vec, d2);
               addEdge(map, strip, stripHeight(list3, strip, 1), 1, vec, d2);
               addEdge(map, strip, stripHeight(list3, strip, 2), 2, vec, d2);
               addEdge(map, strip, stripHeight(list3, strip, 3), 3, vec, d2);
               if (map.size() >= 4096) {
                  break;
               }
            }
         }
      }

      return List.copyOf(map.values());
   }

   private static List<ShockwaveEdgeTracer.Strip> trace(List<Box> list4, int i6, int i7, double d5) {
      TreeSet<Double> treeSet = new TreeSet<>(List.of((double)i6, i6 + 1.0));
      TreeSet<Double> treeSet2 = new TreeSet<>(List.of((double)i7, i7 + 1.0));

      for (Box box : list4) {
         treeSet.add(Math.clamp(box.minX, (double)i6, (double)(i6 + 1)));
         treeSet.add(Math.clamp(box.maxX, (double)i6, (double)(i6 + 1)));
         treeSet2.add(Math.clamp(box.minZ, (double)i7, (double)(i7 + 1)));
         treeSet2.add(Math.clamp(box.maxZ, (double)i7, (double)(i7 + 1)));
      }

      if ((treeSet.size() - 1) * (treeSet2.size() - 1) > 128) {
         return List.of();
      } else {
         Double[] doubles = treeSet.toArray(Double[]::new);
         Double[] doubles2 = treeSet2.toArray(Double[]::new);
         ArrayList list5 = new ArrayList();

         for (int i8 = 0; i8 + 1 < doubles.length; i8++) {
            for (int i9 = 0; i9 + 1 < doubles2.length; i9++) {
               double d6 = groundHeight(list4, (doubles[i8] + doubles[i8 + 1]) / 2.0, (doubles2[i9] + doubles2[i9 + 1]) / 2.0, d5);
               if (Double.isFinite(d6)) {
                  list5.add(new ShockwaveEdgeTracer.Strip(doubles[i8], doubles2[i9], doubles[i8 + 1], doubles2[i9 + 1], d6));
               }
            }
         }

         return list5;
      }
   }

   public static double groundHeight(List<Box> list6, double d7, double d8, double d9) {
      ArrayList<Box> list7 = new ArrayList<>();

      for (Box box2 : list6) {
         if (contains(box2, d7, d8)) {
            list7.add(box2);
         }
      }

      list7.sort(Comparator.comparingDouble(arg2 -> arg2.minY));
      double d12 = Double.NaN;
      int i10 = 0;

      while (i10 < list7.size()) {
         double d10 = list7.get(i10).minY;
         double d11 = list7.get(i10++).maxY;

         while (i10 < list7.size() && list7.get(i10).minY <= d11 + 0.001) {
            d11 = Math.max(d11, list7.get(i10++).maxY);
         }

         if (!(d11 < d9 - 1.5)
            && !(d11 > d9 + 1.05)
            && (!(d11 > d9 + 0.05) || !(d10 > d9 + 0.05))
            && (!Double.isFinite(d12) || Math.abs(d11 - d9) < Math.abs(d12 - d9))) {
            d12 = d11;
         }
      }

      return d12;
   }

   private static boolean contains(Box box3, double d13, double d14) {
      return d13 >= box3.minX && d13 < box3.maxX && d14 >= box3.minZ && d14 < box3.maxZ;
   }

   private static double stripHeight(List<ShockwaveEdgeTracer.Strip> list8, ShockwaveEdgeTracer.Strip strip2, int i11) {
      double d15 = (strip2.x0 + strip2.x1) / 2.0;
      double d16 = (strip2.z0 + strip2.z1) / 2.0;
      if (i11 == 0) {
         d16 = strip2.z0 - 1.0E-4;
      }

      if (i11 == 1) {
         d15 = strip2.x1 + 1.0E-4;
      }

      if (i11 == 2) {
         d16 = strip2.z1 + 1.0E-4;
      }

      if (i11 == 3) {
         d15 = strip2.x0 - 1.0E-4;
      }

      for (ShockwaveEdgeTracer.Strip strip3 : list8) {
         if (d15 >= strip3.x0 && d15 < strip3.x1 && d16 >= strip3.z0 && d16 < strip3.z1) {
            return strip3.y;
         }
      }

      return Double.NaN;
   }

   private static void addEdge(Map<String, ShockwaveEdgeTracer.Edge> map2, ShockwaveEdgeTracer.Strip strip4, double d17, int i12, Vec3d vec2, double d18) {
      if (!(Math.abs(d17 - strip4.y) < 0.001) && map2.size() < 4096) {
         double d19 = strip4.y + 0.012;
         Vec3d vec3;
         Vec3d vec4;
         if (i12 == 0) {
            vec3 = new Vec3d(strip4.x0, d19, strip4.z0);
            vec4 = new Vec3d(strip4.x1, d19, strip4.z0);
         } else if (i12 == 1) {
            vec3 = new Vec3d(strip4.x1, d19, strip4.z0);
            vec4 = new Vec3d(strip4.x1, d19, strip4.z1);
         } else if (i12 == 2) {
            vec3 = new Vec3d(strip4.x0, d19, strip4.z1);
            vec4 = new Vec3d(strip4.x1, d19, strip4.z1);
         } else {
            vec3 = new Vec3d(strip4.x0, d19, strip4.z0);
            vec4 = new Vec3d(strip4.x0, d19, strip4.z1);
         }

         double d20 = Math.hypot((vec3.x + vec4.x) / 2.0 - vec2.x, (vec3.z + vec4.z) / 2.0 - vec2.z);
         if (!(d20 > d18)) {
            String text = vec3.toString() + "/" + vec4;
            map2.putIfAbsent(text, new ShockwaveEdgeTracer.Edge(vec3, vec4, d20));
         }
      }
   }

   private ShockwaveEdgeTracer() {
   }

   public record Edge(Vec3d from, Vec3d to, double distance) {
   }

   public interface ShapeSource {
      List<Box> boxesAt(int var1, int var2);
   }

   private record Strip(double x0, double z0, double x1, double z1, double y) {
   }
}
