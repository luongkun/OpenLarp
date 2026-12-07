package com.larpclient;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class ScreenProjection {
   public static ScreenProjection.Point projectPoint(Vec3d vec, Vec3d vec2, Matrix4f matrix, Vector3f vec3, int i, int i2, boolean flag) {
      Vector4f vector4f = matrix.transform(new Vector4f((float)(vec.x - vec2.x), (float)(vec.y - vec2.y), (float)(vec.z - vec2.z), 1.0F));
      if (!(vector4f.w <= 1.0E-4F) && !(vector4f.z > vector4f.w) && !(vector4f.z < (flag ? 0.0F : -vector4f.w)) && !(Math.abs(vector4f.x) > vector4f.w) && !(Math.abs(vector4f.y) > vector4f.w)) {
         Vector4f vector4f2 = matrix.transform(new Vector4f(vec3.x, vec3.y, vec3.z, 0.0F));
         float f = (vector4f.x / vector4f.w + 1.0F) * i * 0.5F;
         float f2 = (1.0F - vector4f.y / vector4f.w) * i2 * 0.5F;
         float f3 = vector4f.w + vector4f2.w;
         if (f3 <= 1.0E-4F) {
            return null;
         } else {
            float f4 = ((vector4f.x + vector4f2.x) / f3 - vector4f.x / vector4f.w) * i * 0.5F;
            float f5 = ((vector4f.y + vector4f2.y) / f3 - vector4f.y / vector4f.w) * i2 * 0.5F;
            float f6 = (float)Math.hypot(f4, f5);
            return Float.isFinite(f) && Float.isFinite(f2) && Float.isFinite(f6) && f6 > 0.0F
               ? new ScreenProjection.Point(f, f2, f6)
               : null;
         }
      } else {
         return null;
      }
   }

   public static ScreenProjection.Rect projectBox(Box box, Vec3d vec4, Matrix4f matrix2, int i3, int i4, boolean flag2) {
      if (box.contains(vec4)) {
         return null;
      } else {
         Vector4f[] vector4fs = new Vector4f[8];

         for (int i5 = 0; i5 < 8; i5++) {
            vector4fs[i5] = matrix2.transform(
               new Vector4f(
                  (float)(((i5 & 1) == 0 ? box.minX : box.maxX) - vec4.x),
                  (float)(((i5 & 2) == 0 ? box.minY : box.maxY) - vec4.y),
                  (float)(((i5 & 4) == 0 ? box.minZ : box.maxZ) - vec4.z),
                  1.0F
               )
            );
         }

         float f12 = Float.POSITIVE_INFINITY;
         float f7 = f12;
         float f8 = Float.NEGATIVE_INFINITY;
         float f9 = f8;

         for (int i6 = 0; i6 < 8; i6++) {
            for (int i7 = 1; i7 <= 4; i7 <<= 1) {
               if ((i6 & i7) == 0) {
                  Vector4f vector4f3 = new Vector4f(vector4fs[i6]);
                  Vector4f vector4f4 = new Vector4f(vector4fs[i6 | i7]);
                  if (clipToNear(vector4f3, vector4f4, flag2)) {
                     for (Vector4f vector4f5 : new Vector4f[]{vector4f3, vector4f4}) {
                        float f10 = (vector4f5.x / vector4f5.w + 1.0F) * i3 * 0.5F;
                        float f11 = (1.0F - vector4f5.y / vector4f5.w) * i4 * 0.5F;
                        f12 = Math.min(f12, f10);
                        f8 = Math.max(f8, f10);
                        f7 = Math.min(f7, f11);
                        f9 = Math.max(f9, f11);
                     }
                  }
               }
            }
         }

         if (Float.isFinite(f12) && !(f8 < 0.0F) && !(f9 < 0.0F) && !(f12 > i3) && !(f7 > i4)) {
            int i8 = (int)Math.floor(Math.clamp(f12, 0.0F, (float)i3));
            int i9 = (int)Math.ceil(Math.clamp(f8, 0.0F, (float)i3));
            int i10 = (int)Math.floor(Math.clamp(f7, 0.0F, (float)i4));
            int i11 = (int)Math.ceil(Math.clamp(f9, 0.0F, (float)i4));
            return i9 - i8 >= 2 && i11 - i10 >= 3 ? new ScreenProjection.Rect(i8, i10, i9, i11) : null;
         } else {
            return null;
         }
      }
   }

   public static ScreenProjection.Line projectLine(Vec3d vec5, Vec3d vec6, Vec3d vec7, Matrix4f matrix3, int i12, int i13, boolean flag3) {
      Vector4f vector4f6 = matrix3.transform(new Vector4f((float)(vec5.x - vec7.x), (float)(vec5.y - vec7.y), (float)(vec5.z - vec7.z), 1.0F));
      Vector4f vector4f7 = matrix3.transform(new Vector4f((float)(vec6.x - vec7.x), (float)(vec6.y - vec7.y), (float)(vec6.z - vec7.z), 1.0F));
      if (!clipToNear(vector4f6, vector4f7, flag3)) {
         return null;
      } else {
         float f13 = (vector4f6.x / vector4f6.w + 1.0F) * i12 * 0.5F;
         float f14 = (1.0F - vector4f6.y / vector4f6.w) * i13 * 0.5F;
         float f15 = (vector4f7.x / vector4f7.w + 1.0F) * i12 * 0.5F;
         float f16 = (1.0F - vector4f7.y / vector4f7.w) * i13 * 0.5F;
         return Float.isFinite(f13)
               && Float.isFinite(f14)
               && Float.isFinite(f15)
               && Float.isFinite(f16)
               && !(Math.max(f13, f15) < 0.0F)
               && !(Math.max(f14, f16) < 0.0F)
               && !(Math.min(f13, f15) > i12)
               && !(Math.min(f14, f16) > i13)
            ? new ScreenProjection.Line(f13, f14, f15, f16)
            : null;
      }
   }

   private static boolean clipToNear(Vector4f vector4f8, Vector4f vector4f9, boolean flag4) {
      for (int i14 = 0; i14 < 3; i14++) {
         float f17 = i14 == 0 ? vector4f8.w - 1.0E-4F : (i14 == 1 ? (flag4 ? vector4f8.z : vector4f8.w + vector4f8.z) : vector4f8.w - vector4f8.z);
         float f18 = i14 == 0 ? vector4f9.w - 1.0E-4F : (i14 == 1 ? (flag4 ? vector4f9.z : vector4f9.w + vector4f9.z) : vector4f9.w - vector4f9.z);
         if (f17 < 0.0F && f18 < 0.0F) {
            return false;
         }

         if (f17 < 0.0F) {
            vector4f8.lerp(vector4f9, f17 / (f17 - f18));
         } else if (f18 < 0.0F) {
            vector4f9.lerp(vector4f8, f18 / (f18 - f17));
         }
      }

      return true;
   }

   private ScreenProjection() {
   }

   public record Line(float x1, float y1, float x2, float y2) {
   }

   public record Point(float x, float y, float scale) {
   }

   public record Rect(int left, int top, int right, int bottom) {
   }
}
