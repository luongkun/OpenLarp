package com.larpclient;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class SahurPetPose {
   public static Matrix4f transform(Matrix4f matrix, SahurMeshReader.Mesh mesh, float f, float f2, float f3, float f4, float f5, boolean flag) {
      float f6 = 1.8F / mesh.height() * f5;
      return matrix.identity()
         .translate(f, f2, f3)
         .rotateY(-f4)
         .scale(f6, f6 * (flag ? 0.8333334F : 1.0F), f6)
         .translate(0.0F, -mesh.minimumY(), 0.0F);
   }

   public static Vector3f basePivot(boolean flag2) {
      return flag2 ? new Vector3f(-0.035F, -0.1025F, -0.03F) : new Vector3f(0.066F, -0.105F, -0.053F);
   }

   public static Vector3f pivot(SahurMeshReader.Mesh mesh2, Vector3f vec, float f7, boolean flag3) {
      float f8 = 1.8F / mesh2.height() * f7;
      return new Vector3f(vec.x * f8, (vec.y - mesh2.minimumY()) * f8 * (flag3 ? 0.8333334F : 1.0F), vec.z * f8);
   }

   public static Vector3f pivotFor(SahurMeshReader.Mesh mesh3, boolean flag4, float f9, boolean flag5) {
      return pivot(mesh3, basePivot(flag4), f9, flag5);
   }

   public static void apply(MatrixStack matrices, SahurMeshReader.Mesh mesh4, boolean flag6, float f10, boolean flag7, float f11) {
      applyPivot(matrices, mesh4, flag6, basePivot(flag6), f10, flag7, f11);
   }

   public static void applyPivot(MatrixStack matrices2, SahurMeshReader.Mesh mesh5, boolean flag8, Vector3f vec2, float f12, boolean flag9, float f13) {
      Vector3f vec3 = pivot(mesh5, vec2, f12, flag9);
      float f14 = f13 * 0.9375F;
      matrices2.translate((double)(vec3.x / f14), 1.501 - (vec3.y + (flag9 ? f13 * 0.125F : 0.0F)) / f14, (double)(-vec3.z / f14));
      matrices2.translate((flag8 ? 1 : -1) / 16.0F, -0.625F, 0.125F);
   }

   private SahurPetPose() {
   }
}
