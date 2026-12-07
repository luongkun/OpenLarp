package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class SahurSkeleton {
   public static final List<ShockwaveEdgeTracer.Edge> EDGES = bones();

   private static List<ShockwaveEdgeTracer.Edge> bones() {
      Vec3d[] vecs = new Vec3d[6];

      for (int i = 0; i < 6; i++) {
         double d = i * Math.PI / 3.0 - (Math.PI / 2);
         vecs[i] = new Vec3d(Math.cos(d), 0.0, Math.sin(d));
      }

      ArrayList list = new ArrayList();

      for (int i3 = 0; i3 < 2; i3++) {
         for (int i2 = 0; i2 < 3; i2++) {
            list.add(new ShockwaveEdgeTracer.Edge(vecs[i3 + i2 * 2], vecs[i3 + (i2 * 2 + 2) % 6], 0.5));
         }
      }

      return List.copyOf(list);
   }

   public static double offset(double d2, double d3, double d4) {
      return d2 + d3 * d4;
   }

   private SahurSkeleton() {
   }
}
