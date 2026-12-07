package com.larpclient;

import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class SahurBatRig {
   public static final double DOUBLE_VALUE = 3.6;
   public static final double DOUBLE_VALUE2 = 1.56;
   public static final double DOUBLE_VALUE3 = 1.28;
   public static final double z = 1.12;
   public static final Vec3d VEC3D = new Vec3d(-0.031, 0.08, -0.067);
   public static final Vec3d VEC3D2 = new Vec3d(-0.02649, -0.064244, -0.046604);
   public static final Vec3d VEC3D3 = new Vec3d(-0.088521, -0.283297, 0.098837);
   private static final double DOUBLE_VALUE4 = -0.105;
   private static final double DOUBLE_VALUE5 = 1.65;
   private final SahurMeshReader.Mesh mesh;
   private final float[] floats;
   private final float[] floats2;
   private final float[] floats3;
   private final double doubleValue;
   private final double doubleValue2;
   private final Vec3d vec3d;
   private final Matrix4f matrix4f = new Matrix4f();
   private final Matrix4f matrix4f2 = new Matrix4f();
   private final Vector3f vector3f = new Vector3f();

   public SahurBatRig(SahurMeshReader.Mesh mesh2) {
      SahurArticulation.MeshArm meshArm = SahurArticulation.arm(mesh2);
      this.mesh = meshArm.mesh();
      this.floats = (float[])this.mesh.vertices().clone();
      this.floats2 = new float[this.mesh.colors().length];
      this.floats3 = new float[this.floats2.length];
      this.doubleValue = 3.6 / mesh2.height();

      for (int i = 0; i < this.floats2.length; i++) {
         double d = this.floats[i * 5 + 1];
         this.floats2[i] = meshArm.arm()[i] ? 1.0F : 0.0F;
         this.floats3[i] = (float)Math.max((double)this.floats2[i], KillAnimation.ease((d + 0.17) / 0.1));
      }

      double d4 = -1.5;
      double d2 = 0.0;

      for (int i2 = 0; i2 < 40; i2++) {
         double d3 = (d4 + d2) * 0.5;
         if (this.floorHeight(d3) > 1.65) {
            d4 = d3;
         } else {
            d2 = d3;
         }
      }

      this.doubleValue2 = (d4 + d2) * 0.5;
      Vec3d vec = this.transformPoint(VEC3D3, 1.56);
      this.vec3d = new Vec3d(-vec.x * this.doubleValue, 0.0, -vec.z * this.doubleValue);
   }

   private double floorHeight(double d5) {
      this.setTransform(d5, progress(1.56), 0.0);
      this.vector3f.set((float)VEC3D3.x, (float)VEC3D3.y, (float)VEC3D3.z);
      this.matrix4f.transformPosition(this.vector3f);
      this.matrix4f2.transformPosition(this.vector3f);
      return (this.vector3f.y - this.mesh.minimumY()) * this.doubleValue;
   }

   private void setTransform(double d6, double d7, double d8) {
      this.matrix4f
         .identity()
         .translate((float)VEC3D.x, (float)VEC3D.y, (float)VEC3D.z)
         .rotateY((float)d8)
         .rotateX((float)d6)
         .translate((float)(-VEC3D.x), (float)(-VEC3D.y), (float)(-VEC3D.z));
      this.matrix4f2.identity().translate(0.0F, -0.105F, 0.0F).rotateX((float)d7).translate(0.0F, 0.105F, 0.0F);
   }

   public double swing(double d9) {
      if (d9 < 1.28) {
         return -2.65 * KillAnimation.ease((d9 - 0.36) / 0.7600000000000001);
      } else if (d9 < 1.56) {
         double d10 = Math.clamp((d9 - 1.28) / 0.28, 0.0, 1.0);
         return -2.65 + (this.doubleValue2 + 2.65) * d10 * d10;
      } else if (d9 < 1.6800000000000002) {
         return this.doubleValue2 + 0.13 * KillAnimation.ease((d9 - 1.56) / 0.12);
      } else {
         return d9 < 2.12
            ? this.doubleValue2 + 0.13 - 0.27 * KillAnimation.ease((d9 - 1.56 - 0.12) / 0.44000000000000006)
            : (this.doubleValue2 - 0.14) * (1.0 - KillAnimation.ease((d9 - 2.35) / 0.8));
      }
   }

   private static double lift(double d11) {
      return 0.7 * Math.sin(Math.PI * KillAnimation.ease((d11 - 0.36) / 0.7600000000000001));
   }

   public static double progress(double d12) {
      double d13 = -0.055 * KillAnimation.ease((d12 - 0.36) / 0.7600000000000001);
      if (d12 < 1.28) {
         return d13;
      } else if (d12 < 1.56) {
         return -0.055 + 0.235 * KillAnimation.ease((d12 - 1.28) / 0.28);
      } else {
         return d12 < 2.12 ? 0.18 - 0.12 * KillAnimation.ease((d12 - 1.56) / 0.56) : 0.06 * (1.0 - KillAnimation.ease((d12 - 2.35) / 0.8));
      }
   }

   private Vec3d transformPoint(Vec3d vec2, double d14) {
      this.setTransform(this.swing(d14), progress(d14), lift(d14));
      this.vector3f.set((float)vec2.x, (float)vec2.y, (float)vec2.z);
      this.matrix4f.transformPosition(this.vector3f);
      this.matrix4f2.transformPosition(this.vector3f);
      return new Vec3d(this.vector3f.x, this.vector3f.y, this.vector3f.z);
   }

   private Vec3d groundPoint(KillAnimation killAnimation, Vec3d vec3) {
      Vec3d vec4 = vec3.add(0.0, -this.mesh.minimumY(), 0.0).multiply(this.doubleValue).add(this.vec3d);
      double d15 = Math.cos(killAnimation.doubleValue);
      double d16 = Math.sin(killAnimation.doubleValue);
      return killAnimation.vec3d.add(vec4.x * d15 - vec4.z * d16, vec4.y, vec4.x * d16 + vec4.z * d15);
   }

   public Vec3d batTip(KillAnimation killAnimation2, double d17) {
      return this.groundPoint(killAnimation2, this.transformPoint(VEC3D3, d17));
   }

   public Vec3d batGrip(KillAnimation killAnimation3, double d18) {
      return this.groundPoint(killAnimation3, this.transformPoint(VEC3D2, d18));
   }

   public SahurBatRig.Frame frame(KillAnimation killAnimation4, double d19, Vec3d vec5) {
      this.setTransform(this.swing(d19), progress(d19), lift(d19));
      float[] fs = this.mesh.vertices();

      for (int i3 = 0; i3 < this.floats2.length; i3++) {
         int i4 = i3 * 5;
         float f = fs[i4];
         float f2 = fs[i4 + 1];
         float f3 = fs[i4 + 2];
         this.vector3f.set(f, f2, f3);
         this.matrix4f.transformPosition(this.vector3f);
         float f4 = this.floats2[i3];
         float f5 = this.floats3[i3];
         float f6 = f + (this.vector3f.x - f) * f4;
         float f7 = f2 + (this.vector3f.y - f2) * f4;
         float f8 = f3 + (this.vector3f.z - f3) * f4;
         this.vector3f.set(f6, f7, f8);
         this.matrix4f2.transformPosition(this.vector3f);
         this.floats[i4] = f6 + (this.vector3f.x - f6) * f5;
         this.floats[i4 + 1] = f7 + (this.vector3f.y - f7) * f5;
         this.floats[i4 + 2] = f8 + (this.vector3f.z - f8) * f5;
      }

      double d20 = Math.cos(killAnimation4.doubleValue);
      double d21 = Math.sin(killAnimation4.doubleValue);
      Vec3d vec6 = killAnimation4.vec3d.add(this.vec3d.x * d20 - this.vec3d.z * d21, 0.0, this.vec3d.x * d21 + this.vec3d.z * d20);
      Matrix4f matrix = new Matrix4f()
         .translation((float)(vec6.x - vec5.x), (float)(vec6.y - vec5.y), (float)(vec6.z - vec5.z))
         .rotateY((float)(-killAnimation4.doubleValue))
         .scale((float)this.doubleValue)
         .translate(0.0F, -this.mesh.minimumY(), 0.0F);
      Vec3d[] vecs = new Vec3d[14];

      for (int i5 = 0; i5 < vecs.length; i5++) {
         vecs[i5] = this.batTip(killAnimation4, Math.max(1.28, d19 - 0.13 + i5 * 0.13 / (vecs.length - 1)));
      }

      double d22 = KillAnimation.ease(d19 / 0.42) * KillAnimation.ease((4.6 - d19) / 1.15);
      return new SahurBatRig.Frame(this.floats, this.mesh.colors(), matrix, d22, vec6, this.batGrip(killAnimation4, d19), this.batTip(killAnimation4, d19), vecs);
   }

   public static KillAnimation.LimbPose limbPose(KillAnimation killAnimation5, int i6, double d23) {
      double d24 = KillAnimation.ease((d23 - 1.56) / 0.28);
      double d25 = d24 * Math.PI / 2.0;
      double d26 = KillAnimation.limbOffset(i6, killAnimation5.flag) / 16.0 * 0.9375;
      double d27 = (24.0 - KillAnimation.DOUBLES[i6][1]) / 16.0 * 0.9375;
      double d28 = d27 * Math.sin(d25);
      double d29 = Math.cos(killAnimation5.doubleValue);
      double d30 = Math.sin(killAnimation5.doubleValue);
      Vec3d vec7 = killAnimation5.vec3d.add(d26 * d29 - d28 * d30, d27 * Math.cos(d25) + 0.27 * d24, d26 * d30 + d28 * d29);
      double d31 = KillAnimation.ease((3.65 - d23) / 0.9);
      double d32 = KillAnimation.ease((d23 - 2.6) / 1.05);
      return new KillAnimation.LimbPose(vec7, -d25, 0.0, 0.0, 1.0, d31, d32, d24 >= 1.0);
   }

   public record Frame(float[] vertices, int[] colors, Matrix4f transform, double opacity, Vec3d feet, Vec3d grip, Vec3d tip, Vec3d[] trail) {
   }
}
