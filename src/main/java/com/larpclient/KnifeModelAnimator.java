package com.larpclient;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class KnifeModelAnimator {
   public static final double DOUBLE_VALUE = 0.08;
   private KnifeMesh knifeMesh;
   private int intValue;
   private int intValue2;
   private float floatValue;
   private double doubleValue = Double.NaN;
   private double doubleValue2 = Double.NEGATIVE_INFINITY;
   private Matrix4f[] matrix4fs;
   private Matrix4f[] matrix4fs2;

   public void reset() {
      this.knifeMesh = null;
      this.matrix4fs = this.matrix4fs2 = null;
      this.doubleValue = Double.NaN;
      this.doubleValue2 = Double.NEGATIVE_INFINITY;
   }

   public Matrix4f[] animate(KnifeMesh knifeMesh2, KnifeType knifeType, KnifeInspectState.Pose pose, int i, float f, double d) {
      int i2 = this.knifeMesh == knifeMesh2
            && this.intValue == i
            && this.floatValue == f
            && Double.isFinite(d)
            && Double.isFinite(this.doubleValue)
            && !(d < this.doubleValue)
            && !(d - this.doubleValue > 0.5)
         ? 0
         : 1;
      if (i2 != 0) {
         this.reset();
         this.knifeMesh = knifeMesh2;
         this.intValue = i;
         this.floatValue = f;
         this.matrix4fs = identities(knifeMesh2.parts().size() + 2);
         this.matrix4fs2 = identities(this.matrix4fs.length);
      } else if (pose.flag || d - this.doubleValue2 < 0.08 && pose.intValue != this.intValue2) {
         for (int i3 = 0; i3 < this.matrix4fs.length; i3++) {
            this.matrix4fs2[i3].set(this.matrix4fs[i3]);
         }

         this.doubleValue2 = d;
      }

      KnifeArmPose knifeArmPose = KnifeArmPose.sample(knifeMesh2, knifeType, pose.intValue, pose.floatValue2, i, f);
      this.matrix4fs[0].set(knifeArmPose.weapon());
      this.matrix4fs[1].set(knifeArmPose.arm());
      MatrixStack matrices = new MatrixStack();

      for (int i4 = 0; i4 < knifeMesh2.parts().size(); i4++) {
         matrices.push();
         knifeMesh2.parts().get(i4).transform(matrices, pose.intValue, pose.floatValue2, i);
         this.matrix4fs[i4 + 2].set(matrices.peek().getPositionMatrix());
         matrices.pop();
      }

      float f2 = (float)Math.clamp((d - this.doubleValue2) / 0.08, 0.0, 1.0);
      if (f2 < 1.0F) {
         f2 = 1.0F - (1.0F - f2) * (1.0F - f2);
         Matrix4f matrix = new Matrix4f(this.matrix4fs[0]).invert().mul(this.matrix4fs[1]);
         Matrix4f matrix2 = new Matrix4f(this.matrix4fs2[0]).invert().mul(this.matrix4fs2[1]);
         lerpTransform(matrix2, matrix, f2);
         lerpTransform(this.matrix4fs2[0], this.matrix4fs[0], f2);
         this.matrix4fs[1].set(this.matrix4fs[0]).mul(matrix);

         for (int i5 = 2; i5 < this.matrix4fs.length; i5++) {
            lerpTransform(this.matrix4fs2[i5], this.matrix4fs[i5], f2);
         }
      }

      this.doubleValue = d;
      this.intValue2 = pose.intValue;
      return this.matrix4fs;
   }

   private static Matrix4f[] identities(int i6) {
      Matrix4f[] matrixs = new Matrix4f[i6];

      for (int i7 = 0; i7 < i6; i7++) {
         matrixs[i7] = new Matrix4f();
      }

      return matrixs;
   }

   private static void lerpTransform(Matrix4f matrix3, Matrix4f matrix4, float f3) {
      Vector3f vec = matrix3.getTranslation(new Vector3f()).lerp(matrix4.getTranslation(new Vector3f()), f3);
      Quaternionf rotation = matrix3.getUnnormalizedRotation(new Quaternionf()).normalize().slerp(matrix4.getUnnormalizedRotation(new Quaternionf()).normalize(), f3);
      Vector3f vec2 = matrix3.getScale(new Vector3f()).lerp(matrix4.getScale(new Vector3f()), f3);
      matrix4.translationRotateScale(vec, rotation, vec2);
   }
}
