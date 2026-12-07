package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;

public record ShapeOutline(Box bounds, List<ShapeOutline.Edge> edges, List<Box> boxes) {
   public static final int MAX_EDGES = 128;
   public static final int MAX_BOXES = 32;

   public static ShapeOutline build(VoxelShape voxelShape) {
      if (voxelShape != null && !voxelShape.isEmpty()) {
         Box box = voxelShape.getBoundingBox();
         ArrayList list = new ArrayList();
         boolean[] flags = new boolean[]{false};
         voxelShape.forEachEdge(
            (arg6, arg, arg2, arg3, arg4, arg5) -> {
               if (list.size() >= 128) {
                  flags[0] = true;
               } else {
                  list.add(
                     new ShapeOutline.Edge(
                        normal(arg6, box.minX, box.maxX),
                        normal(arg, box.minY, box.maxY),
                        normal(arg2, box.minZ, box.maxZ),
                        normal(arg3, box.minX, box.maxX),
                        normal(arg4, box.minY, box.maxY),
                        normal(arg5, box.minZ, box.maxZ)
                     )
                  );
               }
            }
         );
         ArrayList list2 = new ArrayList();
         voxelShape.forEachBox(
            (arg6, arg, arg2, arg3, arg4, arg5) -> {
               if (list2.size() >= 32) {
                  flags[0] = true;
               } else {
                  list2.add(
                     new Box(
                        normal(arg6, box.minX, box.maxX),
                        normal(arg, box.minY, box.maxY),
                        normal(arg2, box.minZ, box.maxZ),
                        normal(arg3, box.minX, box.maxX),
                        normal(arg4, box.minY, box.maxY),
                        normal(arg5, box.minZ, box.maxZ)
                     )
                  );
               }
            }
         );
         return !flags[0] && !list.isEmpty() ? new ShapeOutline(box, List.copyOf(list), List.copyOf(list2)) : null;
      } else {
         return null;
      }
   }

   private static double normal(double d, double d2, double d3) {
      return d3 - d2 < 1.0E-8 ? 0.5 : (d - d2) / (d3 - d2);
   }

   public static double map(double d4, double d5, double d6) {
      return d5 + d4 * (d6 - d5);
   }

   public record Edge(double ax, double ay, double az, double bx, double by, double bz) {
   }
}
