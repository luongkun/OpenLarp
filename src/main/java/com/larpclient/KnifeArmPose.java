package com.larpclient;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public record KnifeArmPose(Matrix4f weapon, Matrix4f arm) {
   public static KnifeArmPose sample(KnifeMesh knifeMesh, KnifeType knifeType, int i, float f, int i2, float f2) {
      MatrixStack matrices = new MatrixStack();
      knifeMesh.root().transform(matrices, i, f, i2);
      float f3 = knifeMesh.scale() * f2;
      matrices.translate(i2 * knifeType.floatValue * knifeMesh.scale(), knifeType.floatValue2 * knifeMesh.scale(), knifeType.floatValue3 * knifeMesh.scale());
      matrices.scale(f3, f3, f3);
      matrices.translate(-i2 * knifeType.floatValue, -knifeType.floatValue2, -knifeType.floatValue3);
      MatrixStack matrices2 = new MatrixStack();
      knifeMesh.arm().transform(matrices2, i, f, i2);
      if (knifeMesh.armFit() != null) {
         knifeMesh.armFit().translate(matrices2, i, f, i2);
      }

      Quaternionf rotation = KnifeHoldTransforms.gripRotation(knifeMesh);
      Vector3f vec = KnifeHoldTransforms.gripOffset(knifeMesh, knifeType, rotation, f2);
      matrices2.multiply(new Quaternionf(rotation.x, i2 * rotation.y, i2 * rotation.z, rotation.w));
      matrices2.translate(i2 * vec.x, vec.y, vec.z);
      return new KnifeArmPose(new Matrix4f(matrices.peek().getPositionMatrix()), new Matrix4f(matrices2.peek().getPositionMatrix()));
   }
}
