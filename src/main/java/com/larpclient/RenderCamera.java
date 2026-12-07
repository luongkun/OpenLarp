package com.larpclient;

import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public final class RenderCamera {
   private static final Matrix4f MATRIX4F = new Matrix4f();
   private static final Matrix4f MATRIX4F2 = new Matrix4f();
   private static final Vector4f VECTOR4F = new Vector4f();
   private static CameraSubmersionType x = CameraSubmersionType.NONE;
   private static boolean flag;
   private static float z;
   private static float floatValue;
   private static Frustum y;

   public static void setZ(float f) {
      z = f;
   }

   public static void setTickDelta(float f2) {
      floatValue = f2;
   }

   public static float getTickDelta() {
      return floatValue;
   }

   public static void setY(Frustum frustum) {
      y = frustum;
   }

   public static Frustum getY() {
      return y;
   }

   public static void capture(Camera camera, Matrix4fc matrix4fc, Matrix4fc matrix4fc2, Vector4fc vector4fc) {
      MATRIX4F.set(matrix4fc);
      MATRIX4F2.set(matrix4fc2);
      VECTOR4F.set(vector4fc);
      x = camera.getSubmersionType();
      flag = true;
   }

   public static boolean isSubmerged() {
      return flag;
   }

   public static Matrix4fc getView() {
      return MATRIX4F;
   }

   public static Matrix4fc getProjection() {
      return MATRIX4F2;
   }

   public static Matrix4f viewProjection(Matrix4f matrix) {
      return matrix.set(MATRIX4F2).mul(MATRIX4F);
   }

   public static Vector4fc getVector4f() {
      return VECTOR4F;
   }

   public static CameraSubmersionType getX() {
      return x;
   }

   public static float getZ() {
      return z;
   }

   private RenderCamera() {
   }
}
