package com.larpclient;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class KnifeInspectPose {
   private static final Vector3f x = new Vector3f(0.0F, -0.375F, 0.21F);

   public static void applyArm(MatrixStack matrices, int i, float f, float f2) {
      float f3 = Float.isFinite(f) ? Math.clamp(f, 0.0F, 1.0F) : 0.0F;
      float f4 = Float.isFinite(f2) ? Math.clamp(f2, 0.0F, 1.0F) : 0.0F;
      matrices.translate(i * 0.56F, -0.52F - f4 * 0.6F, -0.72F);
      float f5 = MathHelper.sqrt(f3);
      matrices.translate(
         i * -0.4F * MathHelper.sin(f5 * (float) Math.PI),
         0.2F * MathHelper.sin(f5 * (float) (Math.PI * 2)),
         -0.2F * MathHelper.sin(f3 * (float) Math.PI)
      );
      float f6 = MathHelper.sin(f3 * f3 * (float) Math.PI);
      float f7 = MathHelper.sin(f5 * (float) Math.PI);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * (45.0F + f6 * -20.0F)));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(i * f7 * -20.0F));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f7 * -80.0F));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(i * -45));
   }

   public static KnifeArmPose inspectPose(int i2, float f8, float f9) {
      MatrixStack matrices2 = new MatrixStack();
      applyArm(matrices2, i2, f8, f9);
      matrices2.translate(i2 * -0.25F, 0.35F, -0.18F);
      Quaternionf rotation2 = new Quaternionf().rotationXYZ((float)Math.toRadians(-50.0), 0.0F, (float)Math.toRadians(25.0));
      matrices2.multiply(new Quaternionf(rotation2.x, i2 * rotation2.y, i2 * rotation2.z, rotation2.w));
      MatrixStack matrices3 = new MatrixStack();
      matrices3.multiplyPositionMatrix(matrices2.peek().getPositionMatrix());
      matrices3.scale(0.72F, 0.72F, 0.72F);
      matrices3.multiply(RotationAxis.POSITIVE_Z.rotation(i2 * 0.1F));
      return new KnifeArmPose(new Matrix4f(matrices3.peek().getPositionMatrix()), new Matrix4f(matrices2.peek().getPositionMatrix()));
   }

   public static KnifeArmPose inspectPoseAt(int i3, float f10, float f11, float f12) {
      Matrix4f matrix = inspectPose(i3, f10, f11).arm();
      MatrixStack matrices4 = new MatrixStack();
      applyArm(matrices4, i3, f10, f11);
      matrices4.translate(i3 * -0.25F, 0.35F, -0.18F);
      Quaternionf rotation3 = new Quaternionf().rotationXYZ((float)Math.toRadians(15.0), (float)Math.toRadians(-20.0), (float)Math.toRadians(15.0));
      matrices4.multiply(new Quaternionf(rotation3.x, i3 * rotation3.y, i3 * rotation3.z, rotation3.w));
      matrices4.scale(0.72F * f12, 0.72F * f12, 0.72F * f12);
      return new KnifeArmPose(new Matrix4f(matrices4.peek().getPositionMatrix()), new Matrix4f(matrix));
   }

   public static float ease(float f13) {
      float f14 = Float.isFinite(f13) ? Math.clamp(f13, 0.0F, 1.0F) : 0.0F;
      float f15 = smootherstep(Math.clamp(f14 / 0.22F, 0.0F, 1.0F));
      float f16 = smootherstep(Math.clamp((1.0F - f14) / 0.22F, 0.0F, 1.0F));
      return f15 * f16;
   }

   public static KnifeArmPose adjustPose(KnifeArmPose knifeArmPose, int i4, float f17, float f18) {
      float f19 = Float.isFinite(f18) ? Math.clamp(f18, 0.0F, 1.0F) : 0.0F;
      if (f19 <= 0.0F) {
         return knifeArmPose;
      } else {
         float f20 = Float.isFinite(f17) ? Math.clamp(f17, 0.0F, 1.0F) : 0.0F;
         Matrix4f matrix2 = knifeArmPose.weapon();
         Vector3f vec = matrix2.transformPosition(new Vector3f(x));
         Matrix3f matrix3f = lookRotation(matrix2.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F)), matrix2.transformDirection(new Vector3f(0.0F, -1.0F, 0.0F)));
         Vector3f vec2 = new Vector3f(i4 * 0.09F, -0.18F, -0.5F);
         Vector3f vec3 = new Vector3f(i4 * 0.72F, -0.5F, 0.48F);
         Matrix3f matrix3f2 = lookRotation(new Vector3f(vec2).negate().add(0.0F, 0.1F, 0.0F), vec3);
         Quaternionf rotation4 = new Quaternionf().setFromNormalized(matrix3f2.mul(matrix3f.transpose(new Matrix3f()), new Matrix3f()));
         Quaternionf rotation5 = new Quaternionf().slerp(rotation4, f19);
         float f21 = Math.clamp((f20 - 0.22F) / 0.56F, 0.0F, 1.0F);
         float f22 = (float)Math.toRadians(11.0) * (float)Math.sin(f21 * Math.PI * 2.0);
         Vector3f vec4 = rotation5.transform(matrix2.transformDirection(new Vector3f(0.0F, -1.0F, 0.0F)).normalize());
         rotation5.premul(new Quaternionf().rotationAxis(i4 * f22 * f19, vec4));
         float f23 = 0.012F * (float)Math.sin(f21 * Math.PI) * f19;
         Vector3f vec5 = new Vector3f(vec).lerp(vec2, f19).add(0.0F, f23, 0.0F);
         Matrix4f matrix3 = new Matrix4f().translation(vec5).rotate(rotation5).translate(-vec.x, -vec.y, -vec.z);
         return new KnifeArmPose(new Matrix4f(matrix3).mul(knifeArmPose.weapon()), new Matrix4f(matrix3).mul(knifeArmPose.arm()));
      }
   }

   private static Matrix3f lookRotation(Vector3f vec6, Vector3f vec7) {
      Vector3f vec8 = new Vector3f(vec6).normalize();
      Vector3f vec9 = new Vector3f(vec7).sub(new Vector3f(vec8).mul(vec8.dot(vec7))).normalize();
      return new Matrix3f(vec8, vec9, new Vector3f(vec8).cross(vec9));
   }

   private static float smootherstep(float f24) {
      return f24 * f24 * f24 * (f24 * (f24 * 6.0F - 15.0F) + 10.0F);
   }

   public static void scaleCase(MatrixStack matrices5, float f25) {
      matrices5.translate(0.0F, -0.375F, 0.165F);
      matrices5.scale(f25, f25, f25);
      matrices5.translate(0.0F, 0.375F, -0.165F);
   }

   private KnifeInspectPose() {
   }
}
