package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class DragonWingMesh {
   public static final float FLOAT_VALUE = 0.12F;
   public static final int INT_VALUE = 73;
   private static final int[] INTS = new int[]{4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 0};
   private static final float[] FLOATS = new float[]{0.27F, 0.2F, 0.2F, 0.1F};
   public static final List<DragonWingMesh.Point> POINTS = buildOutline();
   public static final List<DragonWingMesh.Face> FACES;
   public static final List<DragonWingMesh.Bone> BONES = List.of(
      new DragonWingMesh.Bone(0, 1, 0.028F, true),
      new DragonWingMesh.Bone(1, 2, 0.024F, true),
      new DragonWingMesh.Bone(2, 3, 0.019F, true),
      new DragonWingMesh.Bone(3, 4, 0.012F, false),
      new DragonWingMesh.Bone(2, 19, 0.013F, false),
      new DragonWingMesh.Bone(19, 7, 0.008F, false),
      new DragonWingMesh.Bone(2, 22, 0.012F, false),
      new DragonWingMesh.Bone(22, 10, 0.007F, false),
      new DragonWingMesh.Bone(2, 25, 0.01F, false),
      new DragonWingMesh.Bone(25, 13, 0.005F, false)
   );
   public static final float FLOAT_VALUE2 = 1.38F;
   public static final float FLOAT_VALUE3 = 0.16F;
   public static final float FLOAT_VALUE4 = 2.0F;

   private static List<DragonWingMesh.Point> buildOutline() {
      ArrayList list = new ArrayList<>(
         List.of(
            new DragonWingMesh.Point(0.0F, 0.0F, 0.0F),
            new DragonWingMesh.Point(0.21F, 0.29F, -0.015F),
            new DragonWingMesh.Point(0.48F, 0.47F, 0.045F),
            new DragonWingMesh.Point(1.14F, 0.49F, 0.05F),
            new DragonWingMesh.Point(1.52F, 0.12F, 0.08F),
            new DragonWingMesh.Point(0.0F, 0.0F, 0.0F),
            new DragonWingMesh.Point(0.0F, 0.0F, 0.0F),
            new DragonWingMesh.Point(1.18F, -0.45F, 0.06F),
            new DragonWingMesh.Point(0.0F, 0.0F, 0.0F),
            new DragonWingMesh.Point(0.0F, 0.0F, 0.0F),
            new DragonWingMesh.Point(0.68F, -0.55F, 0.03F),
            new DragonWingMesh.Point(0.0F, 0.0F, 0.0F),
            new DragonWingMesh.Point(0.0F, 0.0F, 0.0F),
            new DragonWingMesh.Point(0.1F, -0.7F, 0.005F),
            new DragonWingMesh.Point(0.0F, 0.0F, 0.0F),
            new DragonWingMesh.Point(0.0F, 0.0F, 0.0F)
         )
      );

      for (int i = 0; i < 4; i++) {
         DragonWingMesh.Point point = (DragonWingMesh.Point)list.get(INTS[i * 3]);
         DragonWingMesh.Point point2 = (DragonWingMesh.Point)list.get(INTS[i * 3 + 3]);
         DragonWingMesh.Point point3 = lerp(lerp(point, point2, 0.5F), (DragonWingMesh.Point)list.get(2), FLOATS[i] * 2.0F);

         for (int i2 = 1; i2 < 3; i2++) {
            float f = i2 / 3.0F;
            list.set(INTS[i * 3 + i2], lerp(lerp(point, point3, f), lerp(point3, point2, f), f));
         }
      }

      return List.copyOf(list);
   }

   public static DragonWingMesh.WingPose poseFor(boolean flag2, boolean flag3, float f2, float f3) {
      return pose(flag2 ? 1.0F : 0.0F, flag3 ? 1.0F : 0.0F, f2, f3);
   }

   public static DragonWingMesh.WingPose pose(float f4, float f5, float f6, float f7) {
      float f8 = Math.clamp(f4, 0.0F, 1.0F);
      float f9 = Math.clamp(f5, 0.0F, 1.0F);
      float f10 = Math.clamp(f6 * f6 / 100.0F, 0.0F, 1.0F) * (-90.0F - f7);
      return new DragonWingMesh.WingPose(
         0.34F * f9,
         0.46F * f9,
         (1.38F - 0.42F * f8) * (1.0F - f9),
         0.16F * (1.0F - f9),
         18.0F * f8 * (1.0F - f9) + f10 * f9,
         1.0F - 0.24F * f9,
         1.0F - 0.08F * f9,
         7.0F * (1.0F - f9) + 2.0F * f9,
         11.0F * (1.0F - f9) + 1.5F * f9,
         0.09F,
         0.025F,
         -6.0F - 3.0F * f8,
         -3.0F,
         0.12F
      );
   }

   public static Matrix4f tipTransform(DragonWingMesh.WingPose wingPose, float f11, float f12, float f13, float f14, int i3) {
      return boneTransform(
         new Matrix4f()
            .rotateY(toRadians(180.0F - f11))
            .translate(0.0F, wingPose.preY, wingPose.preZ)
            .rotateX(toRadians(wingPose.pitch))
            .translate(0.0F, wingPose.anchorY, wingPose.anchorZ),
         wingPose,
         f12,
         f13,
         f14,
         i3
      );
   }

   public static Matrix4f wingTransform(DragonWingMesh.WingPose wingPose2, float f15, float f16, float f17, int i4, boolean flag4) {
      return boneTransform(
         new Matrix4f()
            .translate(0.0F, flag4 ? 0.125F : 0.0F, 0.0F)
            .translate(0.0F, 1.501F, 0.0F)
            .scale(1.0666667F)
            .scale(-1.0F, -1.0F, 1.0F)
            .translate(0.0F, 1.38F, 0.16F),
         wingPose2,
         f15,
         f16,
         f17,
         i4
      );
   }

   private static Matrix4f boneTransform(Matrix4f matrix, DragonWingMesh.WingPose wingPose3, float f18, float f19, float f20, int i5) {
      float f21 = f18 * wingPose3.frequency;
      float f22 = (float)(Math.sin(f21) + 0.16 * Math.sin(f21 * 2.0F)) * wingPose3.amplitude;
      float f23 = (18.0F + f22 + Math.clamp(f19, 0.0F, 1.0F) * wingPose3.walkSpread) * wingPose3.openScale;
      return matrix.scale(f20 * wingPose3.scale)
         .translate(i5 * wingPose3.hingeX, 0.0F, wingPose3.hingeZ)
         .rotateY(toRadians(-i5 * f23))
         .rotateZ(toRadians(i5 * (wingPose3.splay + 3.5F * (float)Math.cos(f21))))
         .rotateX(toRadians(wingPose3.wingPitch));
   }

   public static DragonWingMesh.Outline outline(float f24, float f25, float f26, float f27) {
      ArrayList list2 = new ArrayList<>(POINTS);
      DragonWingMesh.Point point4 = (DragonWingMesh.Point)list2.get(2);
      float f28 = f24 * 0.12F;
      float f29 = 0.075F + 0.018F * (float)Math.sin(f28 - 0.7F);

      for (int i6 = 0; i6 < 13; i6++) {
         DragonWingMesh.Point point5 = lerp(point4, (DragonWingMesh.Point)list2.get(INTS[i6]), 0.5F);
         list2.add(new DragonWingMesh.Point(point5.x, point5.y, point5.z + (i6 % 3 != 0 ? f29 : 0.008F)));
      }

      float f39 = toRadians(8.0F + 7.0F * (float)Math.sin(f28 - 0.65F) + 5.0F * Math.clamp(f25, 0.0F, 1.0F) + 7.0F * f26);
      float f40 = toRadians(-4.0F * f26 + 2.0F * (float)Math.sin(f28 - 0.95F));
      float f30 = 1.0F - 0.7F * Math.clamp(f27, 0.0F, 1.0F);

      for (int i7 = 0; i7 < list2.size(); i7++) {
         if (i7 != 0 && i7 != 1 && i7 != 2) {
            DragonWingMesh.Point point6 = (DragonWingMesh.Point)list2.get(i7);
            float f31 = Math.clamp(point6.x / 0.48F, 0.0F, 1.0F);
            float f32 = f39 * f31 * f30;
            float f33 = f40 * f31 * f30;
            float f34 = point6.x - point4.x;
            float f35 = point6.y - point4.y;
            float f36 = point6.z - point4.z;
            float f37 = f34 * (float)Math.cos(f32) + f36 * (float)Math.sin(f32);
            float f38 = -f34 * (float)Math.sin(f32) + f36 * (float)Math.cos(f32);
            list2.set(
               i7,
               new DragonWingMesh.Point(
                  point4.x + f37 * (float)Math.cos(f33) - f35 * (float)Math.sin(f33),
                  point4.y + f37 * (float)Math.sin(f33) + f35 * (float)Math.cos(f33),
                  point4.z + f38
               )
            );
         }
      }

      return new DragonWingMesh.Outline(List.copyOf(list2), 0.88F + 0.12F * (float)Math.sin(f28 - 0.25F));
   }

   public static Vec3d project(Vec3d vec, Matrix4f matrix2, int i8, DragonWingMesh.Point point7) {
      float f41 = i8 * point7.x;
      float f42 = point7.y;
      float f43 = point7.z;
      return vec.add(
         matrix2.m00() * f41 + matrix2.m10() * f42 + matrix2.m20() * f43 + matrix2.m30(),
         matrix2.m01() * f41 + matrix2.m11() * f42 + matrix2.m21() * f43 + matrix2.m31(),
         matrix2.m02() * f41 + matrix2.m12() * f42 + matrix2.m22() * f43 + matrix2.m32()
      );
   }

   public static DragonWingMesh.Membrane buildMembrane(Vec3d vec2, Matrix4f matrix3, int i9, DragonWingMesh.Outline outline2, int i10, int i11, float f44) {
      return new DragonWingMesh.Membrane(
         outline2.points.stream().map(arg -> project(vec2, matrix3, i9, arg)).toList(),
         new Vec3d(matrix3.m20(), matrix3.m21(), matrix3.m22()).normalize(),
         i10,
         i11,
         f44,
         outline2.pulse
      );
   }

   public static int primaryColor(DragonWingMesh.Membrane membrane, int i12) {
      float f45 = i12 < POINTS.size() ? POINTS.get(i12).x / 1.52F : 0.4F;
      int i13 = ColorMath.lerpColor(membrane.primary, membrane.secondary, Math.clamp(f45, 0.0F, 1.0F));
      int i14 = i12 >= POINTS.size() && (i12 - POINTS.size()) % 3 != 0 ? 1 : 0;
      double d2 = i14 != 0 ? 0.9 : (i12 >= POINTS.size() ? 0.56 : (i12 < 3 ? 0.3 : 0.62));
      int i15 = i12 >= POINTS.size() ? 212 : (i12 < 3 ? 225 : 145);
      return withAlpha(ColorMath.lerpColor(-15526620, i13, d2), Math.round(i15 * (i13 >>> 24) / 255.0F));
   }

   public static int secondaryColor(DragonWingMesh.Membrane membrane2, int i16, boolean flag5) {
      double d3 = i16 >= POINTS.size() ? 0.4 : Math.clamp(POINTS.get(i16).x / 1.52F, 0.0F, 1.0F);
      int i17 = ColorMath.lerpColor(membrane2.primary, membrane2.secondary, d3);
      return withAlpha(ColorMath.lerpColor(i17, -1, flag5 ? 0.22 : 0.38), Math.round((flag5 ? 88 : 215) * membrane2.pulse * (i17 >>> 24) / 255.0F));
   }

   public static boolean isVisible(DragonWingMesh.Membrane membrane3) {
      return membrane3.primary >>> 24 > 0 || membrane3.secondary >>> 24 > 0;
   }

   public static void render(GeometrySink geometrySink, DragonWingMesh.Membrane membrane4, DragonWingMesh.Layer layer) {
      List list3 = membrane4.points;
      if (layer != DragonWingMesh.Layer.SURFACE) {
         geometrySink.blend(ParticleStyle.Blend.ADDITIVE);
         double d4 = (layer == DragonWingMesh.Layer.HALO ? 0.047 : 0.008) * membrane4.size;

         for (int i20 = 0; i20 < POINTS.size(); i20++) {
            geometrySink.ribbon(
               (Vec3d)list3.get(i20),
               (Vec3d)list3.get((i20 + 1) % POINTS.size()),
               d4,
               secondaryColor(membrane4, i20, layer == DragonWingMesh.Layer.HALO),
               secondaryColor(membrane4, (i20 + 1) % POINTS.size(), layer == DragonWingMesh.Layer.HALO)
            );
         }
      } else {
         geometrySink.blend(ParticleStyle.Blend.ALPHA);

         for (DragonWingMesh.Face face : FACES) {
            vertex(geometrySink, (Vec3d)list3.get(face.a), primaryColor(membrane4, face.a));
            vertex(geometrySink, (Vec3d)list3.get(face.b), primaryColor(membrane4, face.b));
            vertex(geometrySink, (Vec3d)list3.get(face.c), primaryColor(membrane4, face.c));
            vertex(geometrySink, (Vec3d)list3.get(face.d), primaryColor(membrane4, face.d));
         }

         for (DragonWingMesh.Bone bone : BONES) {
            int i18 = secondaryColor(membrane4, bone.a, false);
            int i19 = secondaryColor(membrane4, bone.b, false);
            geometrySink.ribbon((Vec3d)list3.get(bone.a), (Vec3d)list3.get(bone.b), bone.width * membrane4.size, i18, i19);
            if (bone.ridge) {
               renderBone(geometrySink, (Vec3d)list3.get(bone.a), (Vec3d)list3.get(bone.b), membrane4.normal, bone.width * membrane4.size, i18, i19);
            }
         }

         renderEdge(geometrySink, (Vec3d)list3.get(1), (Vec3d)list3.get(0), (Vec3d)list3.get(2), membrane4.normal, 0.045 * membrane4.size, secondaryColor(membrane4, 1, false));
         renderEdge(geometrySink, (Vec3d)list3.get(2), (Vec3d)list3.get(1), (Vec3d)list3.get(3), membrane4.normal, 0.036 * membrane4.size, secondaryColor(membrane4, 2, false));
      }
   }

   public static void renderMembrane(EffectGeometryRenderer effectGeometryRenderer, DragonWingMesh.Membrane membrane5) {
      if (isVisible(membrane5)) {
         effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);
         List list4 = membrane5.points;

         for (int i21 = 0; i21 < POINTS.size(); i21++) {
            effectGeometryRenderer.ribbon(
               (Vec3d)list4.get(i21),
               (Vec3d)list4.get((i21 + 1) % POINTS.size()),
               0.016 * membrane5.size,
               secondaryColor(membrane5, i21, false),
               secondaryColor(membrane5, (i21 + 1) % POINTS.size(), false)
            );
         }

         for (DragonWingMesh.Bone bone2 : BONES) {
            if (bone2.a == 2) {
               effectGeometryRenderer.ribbon(
                  (Vec3d)list4.get(bone2.a), (Vec3d)list4.get(bone2.b), 0.01 * membrane5.size, secondaryColor(membrane5, bone2.a, false), secondaryColor(membrane5, bone2.b, false)
               );
            }
         }
      }
   }

   private static void renderBone(GeometrySink geometrySink2, Vec3d vec3, Vec3d vec4, Vec3d vec5, double d5, int i22, int i23) {
      Vec3d vec6 = vec5.multiply(d5 * 0.4);
      vertex(geometrySink2, vec3.add(vec6), ColorMath.fade(i22, 0.72));
      vertex(geometrySink2, vec4.add(vec6), ColorMath.fade(i23, 0.72));
      vertex(geometrySink2, vec4.subtract(vec6), ColorMath.fade(i23, 0.45));
      vertex(geometrySink2, vec3.subtract(vec6), ColorMath.fade(i22, 0.45));
   }

   private static void renderEdge(GeometrySink geometrySink3, Vec3d vec7, Vec3d vec8, Vec3d vec9, Vec3d vec10, double d6, int i24) {
      Vec3d vec11 = vec9.subtract(vec8).normalize().multiply(d6);
      Vec3d vec12 = vec11.crossProduct(vec10).normalize().multiply(d6);
      vertex(geometrySink3, vec7.add(vec11), i24);
      vertex(geometrySink3, vec7.add(vec12), ColorMath.fade(i24, 0.75));
      vertex(geometrySink3, vec7.subtract(vec11), ColorMath.fade(i24, 0.55));
      vertex(geometrySink3, vec7.subtract(vec12), i24);
   }

   private static DragonWingMesh.Point lerp(DragonWingMesh.Point point8, DragonWingMesh.Point point9, float f46) {
      return new DragonWingMesh.Point(point8.x + (point9.x - point8.x) * f46, point8.y + (point9.y - point8.y) * f46, point8.z + (point9.z - point8.z) * f46);
   }

   private static void vertex(GeometrySink geometrySink4, Vec3d vec13, int i25) {
      geometrySink4.vertex(vec13.x, vec13.y, vec13.z, i25);
   }

   private static int withAlpha(int i26, int i27) {
      return i27 << 24 | i26 & 16777215;
   }

   private static float toRadians(float f47) {
      return f47 * (float) (Math.PI / 180.0);
   }

   private DragonWingMesh() {
   }

   static {
      ArrayList list5 = new ArrayList();

      for (int i28 = 0; i28 < 12; i28++) {
         list5.add(new DragonWingMesh.Face(2, 16 + i28, 17 + i28, 2));
         list5.add(new DragonWingMesh.Face(16 + i28, INTS[i28], INTS[i28 + 1], 17 + i28));
      }

      list5.add(new DragonWingMesh.Face(0, 1, 2, 28));
      list5.add(new DragonWingMesh.Face(2, 3, 4, 16));
      FACES = List.copyOf(list5);
   }

   public record Bone(int a, int b, float width, boolean ridge) {
   }

   public record Face(int a, int b, int c, int d) {
   }

   public static final class FlapState {
      private boolean flag;
      private float floatValue;
      private float floatValue2;
      private float floatValue3;
      private float floatValue4;
      private float floatValue5;
      private float floatValue6;
      private float floatValue7;
      private Vec3d vec3d;

      public void tick(float f48, boolean flag6, float f49, boolean flag7, Vec3d vec14) {
         this.tickFull(f48, flag6, f49, flag7, false, vec14);
      }

      public void tickFull(float f50, boolean flag8, float f51, boolean flag9, boolean flag10, Vec3d vec15) {
         float f52 = Math.clamp(f51, 0.0F, 1.0F);
         int i29 = !this.flag || f50 < this.floatValue || f50 - this.floatValue > 10.0F || this.vec3d != null && vec15.squaredDistanceTo(this.vec3d) > 64.0
            ? 1
            : 0;
         if (i29 != 0) {
            this.floatValue2 = flag8 ? 1.0F : 0.0F;
            this.floatValue3 = f52;
            this.floatValue4 = flag9 ? 1.0F : 0.0F;
            this.floatValue5 = flag10 ? 1.0F : 0.0F;
            this.floatValue6 = 0.0F;
         } else {
            float f53 = Math.clamp((f50 - this.floatValue) * 0.05F, 0.0F, 0.1F);
            float f54 = 1.0F - (float)Math.exp(-f53 / 0.13F);
            float f55 = 1.0F - (float)Math.exp(-f53 / 0.19F);
            this.floatValue2 = this.floatValue2 + ((flag8 ? 1 : 0) - this.floatValue2) * f54;
            this.floatValue4 = this.floatValue4 + ((flag9 ? 1 : 0) - this.floatValue4) * f54;
            this.floatValue5 = this.floatValue5 + ((flag10 ? 1 : 0) - this.floatValue5) * f54;
            this.floatValue3 = this.floatValue3 + (f52 - this.floatValue3) * f55;
            this.floatValue6 = f53 * 20.0F;
         }

         this.floatValue = f50;
         this.vec3d = vec15;
         this.flag = true;
      }

      public void advancePhase(float f56) {
         this.floatValue7 = (float)((this.floatValue7 + this.floatValue6 * f56) % (Math.PI * 2));
      }

      public float getFlap() {
         return this.floatValue2;
      }

      public float getOpen() {
         return this.floatValue3;
      }

      public float getSpread() {
         return this.floatValue4;
      }

      public float getTilt() {
         return this.floatValue5;
      }

      public float getPhase() {
         return this.floatValue7;
      }
   }

   public static enum Layer {
      HALO,
      SURFACE,
      DETAIL;
   }

   public record Membrane(List<Vec3d> points, Vec3d normal, int primary, int secondary, float size, float pulse) {
   }

   public record Outline(List<DragonWingMesh.Point> points, float pulse) {
   }

   public record Point(float x, float y, float z) {
   }

   public record WingPose(
      float preY,
      float preZ,
      float anchorY,
      float anchorZ,
      float pitch,
      float openScale,
      float scale,
      float walkSpread,
      float amplitude,
      float hingeX,
      float hingeZ,
      float splay,
      float wingPitch,
      float frequency
   ) {
   }
}
