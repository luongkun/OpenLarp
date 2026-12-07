package com.larpclient;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class KnifeHoldTransforms {
   public static final float FLOAT_VALUE = 0.72F;
   public static final float FLOAT_VALUE2 = (float)Math.toRadians(70.0);
   public static final float FLOAT_VALUE3 = 0.8F;

   public static float holdScale(KnifeType knifeType) {
      return switch (knifeType) {
         case BAYONET, STILETTO, BUTTERFLY -> 7.5F;
         default -> 8.0F;
      };
   }

   public static float yawOffset(KnifeType knifeType2) {
      return 0.0F;
   }

   public static Quaternionf gripRotation(KnifeMesh knifeMesh) {
      float[] fs = knifeMesh.root().idle()[0];
      float[] fs2 = knifeMesh.arm().idle()[0];
      Quaternionf rotation2 = new Quaternionf(fs2[3], fs2[4], fs2[5], fs2[6]);
      Quaternionf rotation3 = new Quaternionf().rotateZ(0.1F);
      Vector3f vec = new Quaternionf(fs[3], fs[4], fs[5], fs[6]).transform(new Vector3f(0.0F, 1.0F, 0.0F));
      Vector3f vec2 = rotation2.transform(rotation3.transform(new Vector3f(0.0F, 1.0F, 0.0F)));
      Vector3f vec3 = rotation2.transform(rotation3.transform(new Vector3f(0.0F, 0.0F, -1.0F)));
      Vector3f vec4 = new Vector3f(vec2).cross(vec);
      Vector3f vec5 = new Vector3f(vec2);
      if (vec4.lengthSquared() > 1.0E-8F) {
         new Quaternionf().fromAxisAngleRad(vec4.normalize(), (float)Math.acos(Math.clamp(vec2.dot(vec), -1.0F, 1.0F)) - FLOAT_VALUE2).transform(vec5);
      }

      Vector3f vec6 = project(vec, new Vector3f(vec5).lerp(project(vec, new Vector3f(0.0F, 1.0F, 0.0F)), 0.8F));
      Quaternionf rotation4 = new Quaternionf().rotationTo(vec2, vec6);
      rotation4.transform(vec2);
      rotation4.transform(vec3);
      Vector3f vec7 = new Vector3f(vec).fma(-vec.dot(vec2), vec2).normalize();
      Quaternionf rotation5 = new Quaternionf().fromAxisAngleRad(vec2, (float)Math.atan2(new Vector3f(vec3).cross(vec7).dot(vec2), vec3.dot(vec7)));
      return new Quaternionf(rotation2).conjugate().mul(rotation5).mul(rotation4).mul(rotation2).normalize();
   }

   private static Vector3f project(Vector3f vec8, Vector3f vec9) {
      Vector3f vec10 = new Vector3f(vec9).fma(-vec9.dot(vec8), vec8).normalize();
      return vec10.mul((float)Math.sin(FLOAT_VALUE2)).fma((float)Math.cos(FLOAT_VALUE2), vec8);
   }

   public static float pitchOffset(KnifeType knifeType3) {
      return switch (knifeType3) {
         case BAYONET -> -0.03F;
         case STILETTO -> -0.07F;
         case BUTTERFLY -> -0.09F;
         default -> 0.0F;
      };
   }

   public static Vector3f gripOffset(KnifeMesh knifeMesh2, KnifeType knifeType4, Quaternionf rotation6, float f) {
      float[] fs3 = knifeMesh2.root().idle()[0];
      float[] fs4 = knifeMesh2.arm().idle()[0];
      Vector3f vec11 = new Quaternionf(fs3[3], fs3[4], fs3[5], fs3[6]).transform(new Vector3f(0.0F, pitchOffset(knifeType4) * knifeMesh2.scale() * f, 0.0F));
      return new Quaternionf(fs4[3], fs4[4], fs4[5], fs4[6]).mul(rotation6).conjugate().transform(vec11);
   }

   public static void applyHold(MatrixStack matrices, KnifeType knifeType5, int i, boolean flag) {
      double d = flag ? -0.5 : -1.0;
      double d2 = holdScale(knifeType5);
      matrices.translate(
         i * (5.0 - d * Math.cos(0.1) + d2 * Math.sin(0.1)) / 16.0,
         -(2.0 + d * Math.sin(0.1) + d2 * Math.cos(0.1)) / 16.0,
         (double)(-yawOffset(knifeType5) / 16.0F)
      );
   }

   public static Matrix4f holdTransform(Matrix4f matrix, KnifeType knifeType6, int i2, boolean flag2) {
      MatrixStack matrices2 = new MatrixStack();
      matrices2.multiplyPositionMatrix(matrix);
      matrices2.scale(0.72F, 0.72F, 0.72F);
      applyHold(matrices2, knifeType6, i2, flag2);
      matrices2.translate(i2 * -5 / 16.0F, 0.125F, 0.0F);
      matrices2.multiply(RotationAxis.POSITIVE_Z.rotation(i2 * 0.1F));
      return new Matrix4f(matrices2.peek().getPositionMatrix());
   }

   private KnifeHoldTransforms() {
   }
}
