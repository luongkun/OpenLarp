package com.larpclient;

import java.util.List;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class BladeAxis {
   private static Vec3d transformPoint(Matrix4fc matrix4fc, Vec3d vec, int i) {
      Vector3f vec2 = matrix4fc.transformPosition(new Vector3f((float)(i * vec.x), (float)vec.y, (float)vec.z));
      return new Vec3d(vec2.x, vec2.y, vec2.z);
   }

   public static BladeAxis.Segment fromVertices(float[] fs) {
      double d = Double.POSITIVE_INFINITY;
      double d2 = Double.NEGATIVE_INFINITY;

      for (int i2 = 0; i2 < fs.length; i2 += 8) {
         d = Math.min(d, (double)fs[i2 + 1]);
         d2 = Math.max(d2, (double)fs[i2 + 1]);
      }

      if (Double.isFinite(d + d2) && !(d2 - d < 0.02)) {
         Vec3d vec4 = vertexAt(fs, d, d + (d2 - d) * 0.055);
         Vec3d vec3 = vertexAt(fs, d2 - (d2 - d) * 0.025, d2);
         return new BladeAxis.Segment(vec4, vec3);
      } else {
         return null;
      }
   }

   private static Vec3d vertexAt(float[] fs2, double d3, double d4) {
      double d5 = 0.0;
      double d6 = 0.0;
      double d7 = 0.0;
      int i3 = 0;

      for (int i4 = 0; i4 < fs2.length; i4 += 8) {
         if (fs2[i4 + 1] >= d3 && fs2[i4 + 1] <= d4) {
            d5 += fs2[i4];
            d6 += fs2[i4 + 1];
            d7 += fs2[i4 + 2];
            i3++;
         }
      }

      return new Vec3d(d5 / i3, d6 / i3, d7 / i3);
   }

   public static BladeAxis.Segment fromPoints(List<Vec3d> list) {
      if (list.size() < 4) {
         return null;
      } else {
         Vec3d vec5 = Vec3d.ZERO;

         for (Vec3d vec6 : list) {
            vec5 = vec5.add(vec6);
         }

         vec5 = vec5.multiply(1.0 / list.size());
         double d15 = 0.0;
         double d8 = 0.0;
         double d9 = 0.0;
         double d10 = 0.0;
         double d11 = 0.0;
         double d12 = 0.0;

         for (Vec3d vec7 : list) {
            Vec3d vec8 = vec7.subtract(vec5);
            d15 += vec8.x * vec8.x;
            d8 += vec8.x * vec8.y;
            d9 += vec8.x * vec8.z;
            d10 += vec8.y * vec8.y;
            d11 += vec8.y * vec8.z;
            d12 += vec8.z * vec8.z;
         }

         Vec3d vec11 = new Vec3d(0.6, 1.0, 0.05).normalize();

         for (int i5 = 0; i5 < 12; i5++) {
            Vec3d vec12 = new Vec3d(
               d15 * vec11.x + d8 * vec11.y + d9 * vec11.z,
               d8 * vec11.x + d10 * vec11.y + d11 * vec11.z,
               d9 * vec11.x + d11 * vec11.y + d12 * vec11.z
            );
            if (vec12.lengthSquared() < 1.0E-12) {
               return null;
            }

            vec11 = vec12.normalize();
         }

         if (vec11.y < 0.0) {
            vec11 = vec11.multiply(-1.0);
         }

         double d16 = Double.POSITIVE_INFINITY;
         double d13 = Double.NEGATIVE_INFINITY;

         for (Vec3d vec9 : list) {
            double d14 = vec9.subtract(vec5).dotProduct(vec11);
            d16 = Math.min(d16, d14);
            d13 = Math.max(d13, d14);
         }

         if (d13 - d16 < 0.1) {
            return null;
         } else {
            Vec3d vec13 = Vec3d.ZERO;
            int i6 = 0;

            for (Vec3d vec10 : list) {
               if (vec10.subtract(vec5).dotProduct(vec11) >= d13 - (d13 - d16) * 0.025) {
                  vec13 = vec13.add(vec10);
                  i6++;
               }
            }

            vec13 = vec13.multiply(1.0 / i6);
            Vec3d vec14 = vec5.add(vec11.multiply(d16 + (d13 - d16) * 0.48));
            return new BladeAxis.Segment(vec14, vec13);
         }
      }
   }

   private BladeAxis() {
   }

   public record Segment(Vec3d root, Vec3d tip) {
      public BladeAxis.Segment transform(Matrix4fc matrix4fc2, int i7) {
         return new BladeAxis.Segment(BladeAxis.transformPoint(matrix4fc2, this.root, i7), BladeAxis.transformPoint(matrix4fc2, this.tip, i7));
      }

      public double length() {
         return this.root.distanceTo(this.tip);
      }
   }
}
