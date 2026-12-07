package com.larpclient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public final class ScaffoldPositions {
   public static int floorY(double d) {
      return MathHelper.floor(d + 1.0E-6) - 1;
   }

   public static List<BlockPos> candidates(Vec3d vec, Box box, Vec3d vec2, int i) {
      Vec3d vec3 = new Vec3d(vec2.x, 0.0, vec2.z);
      if (vec3.lengthSquared() > 0.36) {
         vec3 = vec3.normalize().multiply(0.6);
      }

      double d2 = Math.clamp(box.getLengthX() * 0.5 - 0.001, 0.0, 0.49);
      double d3 = Math.clamp(box.getLengthZ() * 0.5 - 0.001, 0.0, 0.49);
      LinkedHashSet linkedHashSet = new LinkedHashSet();
      BlockPos pos = new BlockPos(MathHelper.floor(vec.x), i, MathHelper.floor(vec.z));
      linkedHashSet.add(pos);

      for (double d4 : new double[]{0.0, 0.5, 1.0}) {
         Vec3d vec4 = vec.add(vec3.multiply(d4));

         for (double d5 : new double[]{-d2, 0.0, d2}) {
            for (double d6 : new double[]{-d3, 0.0, d3}) {
               linkedHashSet.add(new BlockPos(MathHelper.floor(vec4.x + d5), i, MathHelper.floor(vec4.z + d6)));
            }
         }
      }

      ArrayList list = new ArrayList(linkedHashSet);
      list.remove(pos);
      list.sort(Comparator.comparingDouble(arg -> Vec3d.ofCenter((Vec3i)arg).multiply(1.0, 0.0, 1.0).squaredDistanceTo(vec.multiply(1.0, 0.0, 1.0))));
      list.addFirst(pos);
      return List.copyOf(list.subList(0, Math.min(9, list.size())));
   }

   private ScaffoldPositions() {
   }
}
