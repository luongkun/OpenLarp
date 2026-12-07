package com.larpclient;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.Map.Entry;

final class SahurArticulation {
   private static SahurMeshReader.Mesh mesh;
   private static SahurArticulation.MeshArm x;
   private static SahurMeshReader.Mesh mesh2;
   private static SahurArticulation.MeshJoints meshJoints;
   private static SahurMeshReader.Mesh mesh3;
   private static SahurArticulation.MeshJoints meshJoints2;

   private static SahurArticulation.Snapshot2 joint(float[] fs, int i) {
      int i2 = i * 5;
      return new SahurArticulation.Snapshot2(
         Math.round(fs[i2] * 1000000.0F), Math.round(fs[i2 + 1] * 1000000.0F), Math.round(fs[i2 + 2] * 1000000.0F)
      );
   }

   private static int compareJoints(SahurArticulation.Snapshot2 snapshot2, SahurArticulation.Snapshot2 snapshot22) {
      int i3 = Integer.compare(snapshot2.x, snapshot22.x);
      if (i3 == 0) {
         i3 = Integer.compare(snapshot2.y, snapshot22.y);
      }

      return i3 == 0 ? Integer.compare(snapshot2.z, snapshot22.z) : i3;
   }

   private static boolean isInside(double d, double d2, double d3) {
      int i4 = d < -0.014 && d2 < -0.035 && d3 > -0.113 - 0.65 * d2 ? 1 : 0;
      int i5 = d < -0.024 && d2 > -0.092 && d2 < 0.095 && d3 > -0.094 && d3 < -0.027 ? 1 : 0;
      return i4 != 0 || i5 != 0;
   }

   static SahurArticulation.MeshArm arm(SahurMeshReader.Mesh mesh4) {
      if (mesh4 == mesh) {
         return x;
      } else {
         SahurArticulation.MeshJoints meshJoints3 = joints(mesh4, false, false);
         boolean[] flags = new boolean[meshJoints3.joints.length];

         for (int i6 = 0; i6 < flags.length; i6++) {
            flags[i6] = meshJoints3.joints[i6] == 1;
         }

         mesh = mesh4;
         x = new SahurArticulation.MeshArm(meshJoints3.mesh, flags);
         return x;
      }
   }

   static SahurArticulation.MeshJoints armJoints(SahurMeshReader.Mesh mesh5) {
      if (mesh5 != mesh2) {
         meshJoints = joints(mesh5, true, false);
         mesh2 = mesh5;
      }

      return meshJoints;
   }

   static SahurArticulation.MeshJoints legJoints(SahurMeshReader.Mesh mesh6) {
      if (mesh6 != mesh3) {
         meshJoints2 = joints(mesh6, true, true);
         mesh3 = mesh6;
      }

      return meshJoints2;
   }

   private static int bucketIndex(double d4, double d5, double d6, double d7, boolean flag) {
      if (d4 < -0.014 && d5 < -0.095 && d6 > -0.05 + (-d5 - 0.095) * 0.42) {
         return flag ? 1 : -1;
      } else if (d5 < -0.104) {
         return d4 < 0.026 ? 3 : 4;
      } else {
         if (d5 > -0.104 && d5 < 0.096 && d7 < 0.095) {
            double[] ds = new double[]{0.096, 0.035, -0.005, -0.045, -0.08, -0.104};
            double[] ds2 = new double[]{-0.031, -0.038, -0.039, -0.036, -0.025, -0.014};
            double[] ds3 = new double[]{0.09, 0.095, 0.095, 0.088, 0.074, 0.062};
            double[] ds4 = new double[]{-0.067, -0.063, -0.052, -0.039, -0.035, -0.05};
            int i7 = 0;

            while (i7 < ds.length - 2 && d5 < ds[i7 + 1]) {
               i7++;
            }

            double d8 = Math.clamp((ds[i7] - d5) / (ds[i7] - ds[i7 + 1]), 0.0, 1.0);
            double d9 = ds2[i7] + (ds2[i7 + 1] - ds2[i7]) * d8;
            double d10 = ds3[i7] + (ds3[i7 + 1] - ds3[i7]) * d8;
            double d11 = ds4[i7] + (ds4[i7 + 1] - ds4[i7]) * d8;
            double d12 = d5 < -0.06 ? 0.016 : 0.01;
            if (Math.hypot(d4 - d9, d6 - d11) < d12) {
               return 1;
            }

            if (Math.hypot(d4 - d10, d6 - d11) < d12) {
               return 2;
            }
         }

         return 0;
      }
   }

   private static SahurArticulation.MeshJoints joints(SahurMeshReader.Mesh mesh7, boolean flag2, boolean flag3) {
      float[] fs2 = mesh7.vertices();
      int i8 = mesh7.colors().length;
      int[] is = new int[i8 / 3];
      HashMap<SahurArticulation.Snapshot3, ArrayList<SahurArticulation.Snapshot>> map = new HashMap<>();
      HashMap map2 = new HashMap();

      for (int i9 = 0; i9 < is.length; i9++) {
         double d13 = 0.0;
         double d14 = 0.0;
         double d15 = 0.0;
         double d16 = 1.0;
         double d17 = -1.0;

         for (int i10 = 0; i10 < 3; i10++) {
            int i11 = (i9 * 3 + i10) * 5;
            d13 += fs2[i11] / 3.0;
            d14 += fs2[i11 + 1] / 3.0;
            d15 += fs2[i11 + 2] / 3.0;
            d16 = Math.min(d16, (double)fs2[i11 + 1]);
            d17 = Math.max(d17, (double)fs2[i11 + 1]);
         }

         is[i9] = flag2 ? bucketIndex(d13, d14, d15, d17 - d16, flag3) : (isInside(d13, d14, d15) ? 1 : 0);

         for (int i23 = 0; i23 < 3; i23++) {
            int i26 = i9 * 3 + i23;
            int i12 = i9 * 3 + (i23 + 1) % 3;
            SahurArticulation.Snapshot2 snapshot24 = joint(fs2, i26);
            SahurArticulation.Snapshot2 snapshot25 = joint(fs2, i12);
            map2.putIfAbsent(snapshot24, i26);
            map2.putIfAbsent(snapshot25, i12);
            if (!snapshot24.equals(snapshot25)) {
               SahurArticulation.Snapshot3 snapshot3 = compareJoints(snapshot24, snapshot25) < 0
                  ? new SahurArticulation.Snapshot3(snapshot24, snapshot25)
                  : new SahurArticulation.Snapshot3(snapshot25, snapshot24);
               map.computeIfAbsent(snapshot3, arg -> new ArrayList<>()).add(new SahurArticulation.Snapshot(i9, i26, i12));
            }
         }
      }

      ArrayList list2 = new ArrayList();

      for (int i13 = 0; i13 < is.length; i13++) {
         list2.add(new HashSet());
      }

      for (ArrayList list : map.values()) {
         if (list.size() == 2) {
            ((Set)list2.get(((SahurArticulation.Snapshot)list.get(0)).face)).add(((SahurArticulation.Snapshot)list.get(1)).face);
            ((Set)list2.get(((SahurArticulation.Snapshot)list.get(1)).face)).add(((SahurArticulation.Snapshot)list.get(0)).face);
         }
      }

      int[] is2 = (int[])is.clone();

      for (int i14 = 0; i14 < is.length; i14++) {
         int i15 = ((Set)list2.get(i14)).size() == 3 ? 1 : 0;

         for (int i17 : (Iterable<Integer>) (Iterable<?>) (Set)list2.get(i14)) {
            i15 &= is[i14] != is[i17] ? 1 : 0;
         }

         if (i15 != 0 && (!flag2 || is[i14] >= 0)) {
            int i16 = is[(Integer) ((Set) list2.get(i14)).iterator().next()];
            byte b2 = 1;

            for (int i18 : (Iterable<Integer>) (Iterable<?>) (Set)list2.get(i14)) {
               b2 = (byte)(b2 & (is[i18] == i16 ? 1 : 0));
            }

            if (b2 != 0) {
               is2[i14] = i16;
            }
         }
      }

      is = is2;
      ArrayList list3 = new ArrayList();
      HashMap<SahurArticulation.Snapshot2, HashSet<SahurArticulation.Snapshot2>> map3 = new HashMap<>();

      for (Entry entry : map.entrySet()) {
         ArrayList list4 = (ArrayList)entry.getValue();
         if (list4.size() == 2 && is[((SahurArticulation.Snapshot)list4.get(0)).face] != is[((SahurArticulation.Snapshot)list4.get(1)).face]) {
            for (SahurArticulation.Snapshot snapshot : (Iterable<SahurArticulation.Snapshot>) (Iterable<?>) list4) {
               if (is[snapshot.face] >= 0) {
                  list3.add(snapshot);
               }
            }

            SahurArticulation.Snapshot2 snapshot26 = ((SahurArticulation.Snapshot3)entry.getKey()).a;
            SahurArticulation.Snapshot2 snapshot28 = ((SahurArticulation.Snapshot3)entry.getKey()).b;
            map3.computeIfAbsent(snapshot26, arg -> new HashSet<>()).add(snapshot28);
            map3.computeIfAbsent(snapshot28, arg -> new HashSet<>()).add(snapshot26);
         }
      }

      if (list3.size() > 512) {
         throw new IllegalStateException("Sahur articulation exceeds seam budget");
      } else {
         HashMap map4 = new HashMap();
         HashSet set = new HashSet();

         for (SahurArticulation.Snapshot2 snapshot27 : map3.keySet()) {
            if (set.add(snapshot27)) {
               ArrayList list6 = new ArrayList();
               ArrayDeque queue = new ArrayDeque();
               queue.add(snapshot27);

               while (!queue.isEmpty()) {
                  SahurArticulation.Snapshot2 snapshot23 = (SahurArticulation.Snapshot2)queue.removeFirst();
                  list6.add(snapshot23);

                  for (SahurArticulation.Snapshot2 snapshot29 : map3.get(snapshot23)) {
                     if (set.add(snapshot29)) {
                        queue.addLast(snapshot29);
                     }
                  }
               }

               float[] fs4 = new float[5];

               for (SahurArticulation.Snapshot2 snapshot210 : (Iterable<SahurArticulation.Snapshot2>) (Iterable<?>) list6) {
                  for (int i28 = 0; i28 < 5; i28++) {
                     fs4[i28] += fs2[(Integer) map2.get(snapshot210) * 5 + i28] / list6.size();
                  }
               }

               for (SahurArticulation.Snapshot2 snapshot211 : (Iterable<SahurArticulation.Snapshot2>) (Iterable<?>) list6) {
                  map4.put(snapshot211, fs4);
               }
            }
         }

         ArrayList list5 = new ArrayList();

         for (SahurArticulation.Snapshot snapshot4 : (Iterable<SahurArticulation.Snapshot>) (Iterable<?>) list3) {
            int i21 = mesh7.colors()[snapshot4.from];
            int i22 = -16777216;

            for (int i24 = 0; i24 < 24; i24 += 8) {
               i22 |= (int)((i21 >>> i24 & 0xFF) * 0.72) << i24;
            }

            list5.add(new SahurArticulation.Snapshot4(snapshot4.to, snapshot4.from, (float[])map4.get(joint(fs2, snapshot4.from)), i22, is[snapshot4.face]));
         }

         int i19 = 0;

         for (int i25 : is) {
            if (i25 >= 0) {
               i19 += 3;
            }
         }

         int i20 = i19 + list5.size() * 3;
         float[] fs3 = new float[i20 * 5];
         int[] is3 = new int[i20];
         int[] is4 = new int[i20];
         int i27 = 0;

         for (int i29 = 0; i29 < i8; i29++) {
            if (is[i29 / 3] >= 0) {
               System.arraycopy(fs2, i29 * 5, fs3, i27 * 5, 5);
               is3[i27] = mesh7.colors()[i29];
               is4[i27++] = is[i29 / 3];
            }
         }

         for (SahurArticulation.Snapshot4 snapshot42 : (Iterable<SahurArticulation.Snapshot4>) (Iterable<?>) list5) {
            System.arraycopy(fs2, snapshot42.from * 5, fs3, i27 * 5, 5);
            System.arraycopy(fs2, snapshot42.to * 5, fs3, (i27 + 1) * 5, 5);
            System.arraycopy(snapshot42.center, 0, fs3, (i27 + 2) * 5, 5);

            for (int i30 = 0; i30 < 3; i30++) {
               fs3[(i27 + i30) * 5 + 3] = 0.58F;
               fs3[(i27 + i30) * 5 + 4] = 0.52F;
               is3[i27 + i30] = snapshot42.color;
               is4[i27 + i30] = snapshot42.joint;
            }

            i27 += 3;
         }

         return new SahurArticulation.MeshJoints(new SahurMeshReader.Mesh(fs3, is3, mesh7.minimumY(), mesh7.height()), is4);
      }
   }

   private SahurArticulation() {
   }

   record MeshArm(SahurMeshReader.Mesh mesh, boolean[] arm) {
   }

   record MeshJoints(SahurMeshReader.Mesh mesh, int[] joints) {
   }

   private record Snapshot(int face, int from, int to) {
   }

   private record Snapshot2(int x, int y, int z) {
   }

   private record Snapshot3(SahurArticulation.Snapshot2 a, SahurArticulation.Snapshot2 b) {
   }

   private record Snapshot4(int from, int to, float[] center, int color, int joint) {
   }
}
