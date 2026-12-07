package com.larpclient;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class SahurPetRig {
   private static final Vector3f[] VECTOR3FS = new Vector3f[]{new Vector3f(-0.031F, 0.08F, -0.067F), new Vector3f(0.088F, 0.08F, -0.067F)};
   private static final Vector3f[] VECTOR3FS2 = new Vector3f[]{new Vector3f(-0.038F, 0.002F, -0.068F), new Vector3f(0.096F, 0.002F, -0.068F)};
   private static final Vector3f[] VECTOR3FS3 = new Vector3f[]{new Vector3f(0.001F, -0.105F, -0.062F), new Vector3f(0.055F, -0.105F, -0.062F)};
   private static final Vector3f[] VECTOR3FS4 = new Vector3f[]{new Vector3f(-0.001F, -0.194F, -0.067F), new Vector3f(0.057F, -0.194F, -0.067F)};
   private static final float FLOAT_VALUE = 0.002F;
   private static final float FLOAT_VALUE2 = -0.194F;
   private static final float FLOAT_VALUE3 = 0.9F;
   private static final float FLOAT_VALUE4 = 0.7F;
   private final SahurMeshReader.Mesh mesh;
   private final SahurMeshReader.Mesh mesh2;
   private final int[] ints;
   private final float[] floats;
   private final Matrix4f[] matrix4fs = new Matrix4f[]{new Matrix4f(), new Matrix4f(), new Matrix4f(), new Matrix4f()};
   private final Matrix4f[] matrix4fs2 = new Matrix4f[]{new Matrix4f(), new Matrix4f(), new Matrix4f(), new Matrix4f()};
   private final Vector3f vector3f = new Vector3f();
   private final Vector3f vector3f2 = new Vector3f();
   private float floatValue;

   public SahurPetRig(SahurMeshReader.Mesh mesh3) {
      SahurArticulation.MeshJoints meshJoints = SahurArticulation.legJoints(mesh3);
      this.mesh = mesh3;
      this.mesh2 = meshJoints.mesh();
      this.ints = meshJoints.joints();
      this.floats = (float[])this.mesh2.vertices().clone();
   }

   public SahurMeshReader.Mesh getMesh2() {
      return this.mesh;
   }

   public SahurMeshReader.Mesh getMesh() {
      return this.mesh2;
   }

   public float[] getVertices() {
      return this.floats;
   }

   private static void rotateAround(Matrix4f matrix, Matrix4f matrix2, Vector3f vec, float f) {
      matrix.set(matrix2).translate(vec).rotateX(f).translate(-vec.x, -vec.y, -vec.z);
   }

   private static float smoothstep(float f2) {
      f2 = Math.clamp(f2, 0.0F, 1.0F);
      return f2 * f2 * (3.0F - 2.0F * f2);
   }

   public float[] animate(float f3, float f4) {
      float f5 = Math.clamp(f4, 0.0F, 1.0F);
      float f6 = f3 * 0.6662F;
      float f7 = (float)Math.cos(f6) * f5;
      float f8 = (float)Math.sin(f6) * f5;
      float[] fs = new float[]{f7 * 0.9F, -f7 * 0.9F};
      float[] fs2 = new float[]{-f7 * 0.7F, f7 * 0.7F};
      float[] fs3 = new float[]{Math.max(0.0F, f8) * 0.9F, Math.max(0.0F, -f8) * 0.9F};
      Matrix4f matrix3 = new Matrix4f();

      for (int i = 0; i < 2; i++) {
         float f9 = -0.3F * f5 - (i == 0 ? Math.max(0.0F, fs2[i]) : 0.0F);
         rotateAround(this.matrix4fs[i], matrix3, VECTOR3FS[i], fs2[i]);
         rotateAround(this.matrix4fs2[i], this.matrix4fs[i], VECTOR3FS2[i], f9);
         rotateAround(this.matrix4fs[i + 2], matrix3, VECTOR3FS3[i], fs[i]);
         rotateAround(this.matrix4fs2[i + 2], this.matrix4fs[i + 2], VECTOR3FS4[i], fs3[i]);
      }

      float[] fs4 = this.mesh2.vertices();
      float f13 = Float.POSITIVE_INFINITY;

      for (int i2 = 0; i2 < this.ints.length; i2++) {
         int i3 = i2 * 5;
         int i4 = this.ints[i2];
         float f10 = fs4[i3];
         float f11 = fs4[i3 + 1];
         float f12 = fs4[i3 + 2];
         this.vector3f.set(f10, f11, f12);
         if (i4 > 0) {
            int i5 = i4 >= 3 ? 1 : 0;
            int i6 = (i4 - 1) % 2 + (i5 != 0 ? 2 : 0);
            this.vector3f2.set(this.vector3f);
            this.matrix4fs[i6].transformPosition(this.vector3f);
            this.matrix4fs2[i6].transformPosition(this.vector3f2);
            this.vector3f.lerp(this.vector3f2, smoothstep(((i5 != 0 ? -0.194F : 0.002F) + 0.013F - f11) / 0.026F));
            if (i5 != 0) {
               f13 = Math.min(f13, this.vector3f.y);
            }
         }

         this.floats[i3] = this.vector3f.x;
         this.floats[i3 + 1] = this.vector3f.y;
         this.floats[i3 + 2] = this.vector3f.z;
      }

      this.floatValue = f13 - this.mesh2.minimumY();

      for (int i7 = 1; i7 < this.floats.length; i7 += 5) {
         this.floats[i7] = this.floats[i7] - this.floatValue;
      }

      return this.floats;
   }

   public Vector3f project(boolean flag, Vector3f vec2) {
      return this.matrix4fs2[flag ? 0 : 1].transformPosition(vec2).sub(0.0F, this.floatValue, 0.0F);
   }
}
