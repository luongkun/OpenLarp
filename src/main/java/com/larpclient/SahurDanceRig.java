package com.larpclient;

import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SahurDanceRig {
   public static final double DOUBLE_VALUE = 3.6;
   public static final double DOUBLE_VALUE2 = 0.78;
   public static final double DOUBLE_VALUE3 = 1.62;
   public static final double DOUBLE_VALUE4 = 2.16;
   public static final double DOUBLE_VALUE5 = 1.12;
   public static final double DOUBLE_VALUE6 = 6.640000000000001;
   public static final double DOUBLE_VALUE7 = 7.5;
   public static final double DOUBLE_VALUE8 = 0.42;
   public static final double y = 0.84;
   private static final double DOUBLE_VALUE9 = 0.028;
   private static final double DOUBLE_VALUE10 = -0.062;
   private static final double DOUBLE_VALUE11 = -0.105;
   private static final Vec3d z = new Vec3d(0.028, -0.105, -0.062);
   private static final Vec3d[] VEC3DS = new Vec3d[]{new Vec3d(-0.031, 0.08, -0.067), new Vec3d(0.088, 0.08, -0.067)};
   private static final Vec3d[] VEC3DS2 = new Vec3d[]{new Vec3d(-0.038, 0.002, -0.068), new Vec3d(0.096, 0.002, -0.068)};
   private static final Vec3d[] x = new Vec3d[]{new Vec3d(-0.027, -0.077, -0.05), new Vec3d(0.077, -0.077, -0.05)};
   private static final Vec3d[] VEC3DS3 = new Vec3d[]{new Vec3d(0.001, -0.105, -0.062), new Vec3d(0.055, -0.105, -0.062)};
   private static final Vec3d[] VEC3DS4 = new Vec3d[]{new Vec3d(-0.001, -0.194, -0.067), new Vec3d(0.057, -0.194, -0.067)};
   private static final Vec3d[] VEC3DS5 = new Vec3d[]{new Vec3d(-0.003, -0.28, -0.068), new Vec3d(0.057, -0.28, -0.068)};
   private static final double[] DOUBLES = new double[]{1.0, 1.0, 1.0, -1.0, -1.0, -1.0, 1.0};
   private static final double[] DOUBLES2 = new double[]{0.0, 1.0, 0.0, 0.0, 1.0, 0.0, 0.0};
   private static final Vec3d VEC3D = new Vec3d(0.0, 0.0, 1.0);
   private static final Vec3d VEC3D2 = new Vec3d(0.0, 0.0, -1.0);
   private final SahurMeshReader.Mesh mesh;
   private final int[] ints;
   private final float[] floats;
   private final double doubleValue;
   private final Matrix4f matrix4f = new Matrix4f();
   private final Matrix4f matrix4f2 = new Matrix4f();
   private final SahurDanceRig.JointMatrices[] jointMatricess = new SahurDanceRig.JointMatrices[]{
      new SahurDanceRig.JointMatrices(), new SahurDanceRig.JointMatrices()
   };
   private final SahurDanceRig.JointMatrices[] jointMatricess2 = new SahurDanceRig.JointMatrices[]{
      new SahurDanceRig.JointMatrices(), new SahurDanceRig.JointMatrices()
   };
   private final Vector3f vector3f = new Vector3f();
   private final Vector3f vector3f2 = new Vector3f();

   public SahurDanceRig(SahurMeshReader.Mesh mesh2) {
      SahurArticulation.MeshJoints meshJoints = SahurArticulation.armJoints(mesh2);
      this.mesh = meshJoints.mesh();
      this.ints = meshJoints.joints();
      this.floats = (float[])this.mesh.vertices().clone();
      this.doubleValue = 3.6 / mesh2.height();
   }

   private static double ease(double d) {
      return KillAnimation.ease(d);
   }

   private static double lerp(double d2, double d3, double d4) {
      return d2 + (d3 - d2) * d4;
   }

   public static SahurDanceRig.Pose pose(double d5) {
      double d6 = Math.max(0.0, d5);
      double d7 = Math.clamp((d6 - 0.78) / 0.8400000000000001, 0.0, 1.0);
      double d8 = ease(d7);
      double d9 = 4.0 * d7 * (1.0 - d7);
      double d10 = d6 < 0.78 ? ease((d6 - 0.32) / 0.34) : 0.0;
      double d11 = 1.0 - ease((d6 - 0.78) / 0.14);
      double d12 = ease((d6 - 1.62) / 0.085) * (1.0 - ease((d6 - 1.62 - 0.085) / 0.31));
      double d13 = ease((d6 - 2.16) / 0.22) * (1.0 - ease((d6 - 6.640000000000001) / 0.3));
      double d14 = Math.max(0.0, d6 - 2.16) / 1.12;
      double d15 = (d14 - Math.floor(d14)) * 6.0;
      int i = (int)d15;
      double d16 = ease(d15 - i);
      double d17 = lerp(DOUBLES[i], DOUBLES[i + 1], d16);
      double d18 = lerp(DOUBLES2[i], DOUBLES2[i + 1], d16);
      double d19 = -d17 * 0.018 * d13;
      double d20 = 0.008
         + 0.043 * d10
         + 0.043 * (d6 >= 0.78 && d6 < 1.62 ? d11 : 0.0)
         + 0.05 * d12
         + 0.007 * d13 * (0.5 + 0.5 * Math.cos(d14 * Math.PI * 4.0));
      double d21 = 0.18 * d10 + (d6 >= 0.78 && d6 < 1.62 ? 0.18 * d11 - 0.09 * d9 : 0.0) + 0.15 * d12;
      double d22 = d6 >= 0.78 && d6 < 1.62 ? 0.05 * d9 : 0.0;
      Vec3d[] vecs = new Vec3d[2];

      for (int i2 = 0; i2 < 2; i2++) {
         double d23 = i2 == 0 ? -1.0 : 1.0;
         double d24 = (1.0 + d23 * d17) * 0.5;
         Vec3d vec = new Vec3d(0.028 + d17 * 0.102 + d23 * 0.017, -0.02, lerp(0.025, -0.173, d18 * d24));
         double d25 = d6 >= 0.78 && d6 < 1.62 ? d9 : 0.0;
         double d26 = d6 < 0.78 ? d10 : (d6 < 1.62 ? d11 : 0.0);
         Vec3d vec2 = x[i2].add(d23 * 0.028 * d25, 0.105 * d25, -0.055 * d26 + 0.095 * d25);
         vecs[i2] = vec2.lerp(vec, d13);
      }

      return new SahurDanceRig.Pose(
         new Vec3d(0.0, 0.42 * d8 + 1.75 * d9, lerp(-1.48, 0.84, d8)), d20, d19, d21, -d17 * 0.045 * d13, d22, vecs[0], vecs[1], d13
      );
   }

   private static Vec3d transform(Matrix4f matrix, Vec3d vec3) {
      Vector3f vec4 = matrix.transformPosition(new Vector3f((float)vec3.x, (float)vec3.y, (float)vec3.z));
      return new Vec3d(vec4.x, vec4.y, vec4.z);
   }

   public SahurDanceRig.Frame frame(KillAnimation killAnimation, double d27, Vec3d vec5) {
      SahurDanceRig.Pose pose2 = pose(d27);
      this.matrix4f
         .identity()
         .translate((float)(z.x + pose2.hipShift), (float)(z.y - pose2.compression), (float)z.z)
         .rotateY((float)(pose2.roll * 2.2))
         .rotateX((float)pose2.lean)
         .rotateZ((float)pose2.roll)
         .translate((float)(-z.x), (float)(-z.y), (float)(-z.z));
      this.matrix4f2
         .set(this.matrix4f)
         .translate(0.028F, 0.135F, -0.062F)
         .rotateY((float)(-pose2.roll * 1.5))
         .rotateZ((float)(-pose2.roll * 0.7))
         .rotateX((float)(-pose2.lean * 0.55))
         .translate(-0.028F, -0.135F, 0.062F);

      for (int i3 = 0; i3 < 2; i3++) {
         this.jointMatricess[i3]
            .solve(VEC3DS[i3], VEC3DS2[i3], x[i3], transform(this.matrix4f, VEC3DS[i3]), i3 == 0 ? pose2.rightHand : pose2.leftHand, VEC3D2);
         Vec3d vec6 = VEC3DS5[i3].add(i3 == 0 ? 0.011 : -0.011, pose2.tuck, -0.007 + pose2.tuck * 0.42);
         this.jointMatricess2[i3].solve(VEC3DS3[i3], VEC3DS4[i3], VEC3DS5[i3], transform(this.matrix4f, VEC3DS3[i3]), vec6, VEC3D);
      }

      float[] fs = this.mesh.vertices();

      for (int i7 = 0; i7 < this.ints.length; i7++) {
         int i4 = i7 * 5;
         int i5 = this.ints[i7];
         float f = fs[i4];
         float f2 = fs[i4 + 1];
         float f3 = fs[i4 + 2];
         this.vector3f.set(f, f2, f3);
         this.vector3f2.set(this.vector3f);
         if (i5 == 0) {
            this.matrix4f.transformPosition(this.vector3f);
            this.matrix4f2.transformPosition(this.vector3f2);
            this.vector3f.lerp(this.vector3f2, (float)ease((f2 - 0.105) / 0.07));
         } else {
            int i6 = i5 >= 3 ? 1 : 0;
            SahurDanceRig.JointMatrices jointMatrices = (i6 != 0 ? this.jointMatricess2 : this.jointMatricess)[(i5 - 1) % 2];
            jointMatrices.matrix4f.transformPosition(this.vector3f);
            jointMatrices.matrix4f2.transformPosition(this.vector3f2);
            this.vector3f.lerp(this.vector3f2, (float)ease(((i6 != 0 ? -0.194 : 0.002) + 0.013 - f2) / 0.026));
            if (i6 != 0) {
               this.vector3f2.set(f, f2, f3);
               jointMatrices.y.transformPosition(this.vector3f2);
               this.vector3f.lerp(this.vector3f2, (float)ease((-0.257 - f2) / 0.018));
            }
         }

         this.floats[i4] = this.vector3f.x;
         this.floats[i4 + 1] = this.vector3f.y;
         this.floats[i4 + 2] = this.vector3f.z;
      }

      double d28 = Math.cos(killAnimation.doubleValue);
      double d29 = Math.sin(killAnimation.doubleValue);
      Vec3d vec7 = killAnimation.vec3d.add(pose2.root.x * d28 - pose2.root.z * d29, pose2.root.y, pose2.root.x * d29 + pose2.root.z * d28);
      Matrix4f matrix2 = new Matrix4f()
         .translation((float)(vec7.x - vec5.x), (float)(vec7.y - vec5.y), (float)(vec7.z - vec5.z))
         .rotateY((float)(-killAnimation.doubleValue))
         .scale((float)this.doubleValue)
         .translate(-0.028F, -this.mesh.minimumY(), 0.062F);
      double d30 = ease(d27 / 0.3) * ease((7.5 - d27) / 0.65);
      return new SahurDanceRig.Frame(
         this.floats,
         this.mesh.colors(),
         matrix2,
         d30,
         vec7,
         transformOffset(matrix2, this.jointMatricess[0].vec3d, vec5),
         transformOffset(matrix2, this.jointMatricess[1].vec3d, vec5),
         transformOffset(matrix2, this.jointMatricess2[0].vec3d, vec5),
         transformOffset(matrix2, this.jointMatricess2[1].vec3d, vec5)
      );
   }

   private static Vec3d transformOffset(Matrix4f matrix3, Vec3d vec8, Vec3d vec9) {
      return transform(matrix3, vec8).add(vec9);
   }

   public static KillAnimation.LimbPose limbPose(KillAnimation killAnimation2, int i8, double d31) {
      double d32 = ease((d31 - 0.22) / 0.48);
      double d33 = d32 * Math.PI / 2.0;
      double d34 = KillAnimation.limbOffset(i8, killAnimation2.flag) / 16.0 * 0.9375;
      double d35 = (24.0 - KillAnimation.DOUBLES[i8][1]) / 16.0 * 0.9375;
      double d36 = d35 * Math.sin(d33);
      double d37 = Math.cos(killAnimation2.doubleValue);
      double d38 = Math.sin(killAnimation2.doubleValue);
      Vec3d vec10 = killAnimation2.vec3d.add(d34 * d37 - d36 * d38, d35 * Math.cos(d33) + 0.27 * d32, d34 * d38 + d36 * d37);
      double d39 = ease((d31 - 6.790000000000001) / 0.65);
      double d40 = ease((7.5 - d31) / 0.65);
      return new KillAnimation.LimbPose(vec10, -d33, 0.0, 0.0, 1.0, d40, d39, d32 >= 1.0);
   }

   public record Frame(
      float[] vertices, int[] colors, Matrix4f transform, double opacity, Vec3d feet, Vec3d rightHand, Vec3d leftHand, Vec3d rightFoot, Vec3d leftFoot
   ) {
   }

   private static final class JointMatrices {
      final Matrix4f matrix4f = new Matrix4f();
      final Matrix4f matrix4f2 = new Matrix4f();
      final Matrix4f y = new Matrix4f();
      Vec3d vec3d = Vec3d.ZERO;

      void solve(Vec3d vec11, Vec3d vec12, Vec3d vec13, Vec3d vec14, Vec3d vec15, Vec3d vec16) {
         double d41 = vec11.distanceTo(vec12);
         double d42 = vec12.distanceTo(vec13);
         Vec3d vec17 = vec15.subtract(vec14);
         double d43 = Math.clamp(vec17.length(), 0.001, d41 + d42 - 1.0E-5);
         Vec3d vec18 = vec17.lengthSquared() < 1.0E-12 ? new Vec3d(0.0, -1.0, 0.0) : vec17.normalize();
         this.vec3d = vec14.add(vec18.multiply(d43));
         Vec3d vec19 = vec16.subtract(vec18.multiply(vec16.dotProduct(vec18)));
         if (vec19.lengthSquared() < 1.0E-10) {
            vec19 = new Vec3d(1.0, 0.0, 0.0).crossProduct(vec18);
         }

         vec19 = vec19.normalize();
         double d44 = (d41 * d41 - d42 * d42 + d43 * d43) / (2.0 * d43);
         Vec3d vec20 = vec14.add(vec18.multiply(d44)).add(vec19.multiply(Math.sqrt(Math.max(0.0, d41 * d41 - d44 * d44))));
         aimJoint(this.matrix4f, vec11, vec12, vec14, vec20);
         aimJoint(this.matrix4f2, vec12, vec13, vec20, this.vec3d);
         this.y.translation((float)(this.vec3d.x - vec13.x), (float)(this.vec3d.y - vec13.y), (float)(this.vec3d.z - vec13.z));
      }

      private static void aimJoint(Matrix4f matrix4, Vec3d vec21, Vec3d vec22, Vec3d vec23, Vec3d vec24) {
         Vector3f vec25 = new Vector3f((float)(vec22.x - vec21.x), (float)(vec22.y - vec21.y), (float)(vec22.z - vec21.z)).normalize();
         Vector3f vec26 = new Vector3f((float)(vec24.x - vec23.x), (float)(vec24.y - vec23.y), (float)(vec24.z - vec23.z)).normalize();
         matrix4.translation((float)vec23.x, (float)vec23.y, (float)vec23.z)
            .rotate(new Quaternionf().rotationTo(vec25, vec26))
            .translate((float)(-vec21.x), (float)(-vec21.y), (float)(-vec21.z));
      }
   }

   public record Pose(Vec3d root, double compression, double hipShift, double lean, double roll, double tuck, Vec3d rightHand, Vec3d leftHand, double dance) {
   }
}
