package com.larpclient;

import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

final class PetPrimitiveBuilder {
   private final EffectGeometryRenderer effectGeometryRenderer;
   private final Vec3d x;
   private final Quaternionf quaternionf;
   private final double doubleValue;
   private final boolean flag;
   private String text = "Matte";
   private Vec3d vec3d = new Vec3d(0.0, 0.3, 1.0).normalize();

   PetPrimitiveBuilder withMaterial(String text2, Vec3d vec) {
      this.text = text2;
      this.vec3d = vec;
      return this;
   }

   PetPrimitiveBuilder(EffectGeometryRenderer effectGeometryRenderer2, Vec3d vec2, Quaternionf rotation, double d, boolean flag2) {
      this.effectGeometryRenderer = effectGeometryRenderer2;
      this.x = vec2;
      this.quaternionf = rotation;
      this.doubleValue = d;
      this.flag = flag2;
   }

   Vec3d local(double d2, double d3, double d4) {
      Vector3f vec3 = this.quaternionf
         .transform(new Vector3f((float)(d2 * this.doubleValue), (float)(d3 * this.doubleValue), (float)(d4 * this.doubleValue)));
      return this.x.add(vec3.x, vec3.y, vec3.z);
   }

   private void vertex(double d5, double d6, double d7, int i) {
      Vec3d vec4 = this.local(d5, d6, d7);
      this.effectGeometryRenderer.vertex(vec4.x, vec4.y, vec4.z, i);
   }

   void quad(Vec3d vec5, Vec3d vec6, Vec3d vec7, Vec3d vec8, int i2) {
      Vec3d vec9 = vec6.subtract(vec5).crossProduct(vec7.subtract(vec5)).normalize();
      double d8 = this.flag ? 1.0 : 0.68 + 0.32 * Math.max(0.0, vec9.dotProduct(new Vec3d(-0.35, 0.8, 0.45).normalize()));
      int i3 = ColorMath.lerpColor(i2, i2 & 0xFF000000, 1.0 - d8);
      Vector3f vec10 = this.quaternionf.transform(new Vector3f((float)vec9.x, (float)vec9.y, (float)vec9.z));
      Vec3d vec11 = new Vec3d(vec10.x, vec10.y, vec10.z);
      double d9 = Math.abs(vec11.dotProduct(this.vec3d));
      if (!this.flag) {
         String text3 = this.text;
         switch (text3) {
            case "Glass":
               i3 = ColorMath.fade(ColorMath.lerpColor(i3, -1, 0.18 * Math.pow(1.0 - d9, 3.0)), 0.32 + 0.68 * Math.pow(1.0 - d9, 2.0));
               break;
            case "Crystal":
               i3 = ColorMath.lerpColor(i3, ColorMath.withAlpha(-1, (i3 >>> 24) / 255.0), 0.35 * Math.pow(1.0 - d9, 4.0));
               break;
            case "Gold":
               i3 = ColorMath.lerpColor(
                  i3,
                  ColorMath.withAlpha(-4683, (i3 >>> 24) / 255.0),
                  0.65 * Math.pow(Math.max(0.0, vec11.dotProduct(new Vec3d(-0.35, 0.8, 0.45).normalize())), 16.0)
               );
               break;
            case "Obsidian":
               i3 = ColorMath.lerpColor(i3, ColorMath.withAlpha(-7301451, (i3 >>> 24) / 255.0), 0.3 * Math.pow(d9, 28.0));
               break;
            case "Silk":
               i3 = ColorMath.lerpColor(i3, ColorMath.withAlpha(-5893, (i3 >>> 24) / 255.0), 0.3 * Math.pow(1.0 - d9, 2.0));
               break;
            case "Energy":
               i3 = ColorMath.lerpColor(i2, ColorMath.withAlpha(-1, (i2 >>> 24) / 255.0), 0.16 + 0.2 * Math.pow(1.0 - d9, 2.0));
         }
      }

      this.vertex(vec5.x, vec5.y, vec5.z, i3);
      this.vertex(vec6.x, vec6.y, vec6.z, i3);
      this.vertex(vec7.x, vec7.y, vec7.z, i3);
      this.vertex(vec8.x, vec8.y, vec8.z, i3);
   }

   void triangle(Vec3d vec12, Vec3d vec13, Vec3d vec14, int i4) {
      this.quad(vec12, vec13, vec14, vec14, i4);
   }

   void box(double d10, double d11, double d12, double d13, double d14, double d15, int i5) {
      byte b = 10;
      byte b2 = 20;

      for (int i6 = 0; i6 < b; i6++) {
         for (int i7 = 0; i7 < b2; i7++) {
            double d16 = Math.PI * i6 / b;
            double d17 = Math.PI * (i6 + 1) / b;
            double d18 = (Math.PI * 2) * i7 / b2;
            double d19 = (Math.PI * 2) * (i7 + 1) / b2;
            this.quad(
               trilinear(d10, d11, d12, d13, d14, d15, d16, d18),
               trilinear(d10, d11, d12, d13, d14, d15, d17, d18),
               trilinear(d10, d11, d12, d13, d14, d15, d17, d19),
               trilinear(d10, d11, d12, d13, d14, d15, d16, d19),
               i5
            );
         }
      }
   }

   private static Vec3d trilinear(double d20, double d21, double d22, double d23, double d24, double d25, double d26, double d27) {
      return new Vec3d(d20 + d23 * Math.sin(d26) * Math.cos(d27), d21 + d24 * Math.cos(d26), d22 + d25 * Math.sin(d26) * Math.sin(d27));
   }

   void cuboid(double d28, double d29, double d30, double d31, double d32, double d33, int i8) {
      Vec3d[] vecs = new Vec3d[8];

      for (int i9 = 0; i9 < 8; i9++) {
         vecs[i9] = new Vec3d(
            d28 + ((i9 & 1) == 0 ? -d31 : d31), d29 + ((i9 & 2) == 0 ? -d32 : d32), d30 + ((i9 & 4) == 0 ? -d33 : d33)
         );
      }

      int[][] is2 = new int[][]{{0, 2, 3, 1}, {4, 5, 7, 6}, {0, 4, 6, 2}, {1, 3, 7, 5}, {0, 1, 5, 4}, {2, 6, 7, 3}};

      for (int[] is : is2) {
         this.quad(vecs[is[0]], vecs[is[1]], vecs[is[2]], vecs[is[3]], i8);
      }
   }

   void ellipsoid(double d34, double d35, double d36, double d37, int i10) {
      for (int i11 = 0; i11 < 8; i11++) {
         double d38 = d37 + i11 * Math.PI / 4.0;
         double d39 = d37 + (i11 + 1) * Math.PI / 4.0;
         Vec3d vec15 = new Vec3d(Math.cos(d38) * d34, 0.0, Math.sin(d38) * d34);
         Vec3d vec16 = new Vec3d(Math.cos(d39) * d34, 0.0, Math.sin(d39) * d34);
         this.triangle(new Vec3d(0.0, d35, 0.0), vec16, vec15, i10);
         this.triangle(new Vec3d(0.0, -d36, 0.0), vec15, vec16, i10);
      }
   }

   void sphere(double d40, double d41, Quaternionf rotation2, int i12) {
      for (int i13 = 0; i13 < 48; i13++) {
         double d42 = (Math.PI * 2) * i13 / 48.0;
         double d43 = (Math.PI * 2) * (i13 + 1) / 48.0;
         this.quad(
            rotateLocal(d40 - d41, d42, rotation2),
            rotateLocal(d40 + d41, d42, rotation2),
            rotateLocal(d40 + d41, d43, rotation2),
            rotateLocal(d40 - d41, d43, rotation2),
            i12
         );
      }
   }

   private static Vec3d rotateLocal(double d44, double d45, Quaternionf rotation3) {
      Vector3f vec17 = rotation3.transform(new Vector3f((float)(Math.cos(d45) * d44), 0.0F, (float)(Math.sin(d45) * d44)));
      return new Vec3d(vec17.x, vec17.y, vec17.z);
   }

   void tube(Vec3d vec18, Vec3d vec19, double d46, double d47, int i14) {
      Vec3d vec20 = vec19.subtract(vec18).normalize();
      Vec3d vec21 = vec20.crossProduct(Math.abs(vec20.y) > 0.9 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0)).normalize();
      Vec3d vec22 = vec20.crossProduct(vec21).normalize();

      for (int i15 = 0; i15 < 8; i15++) {
         double d48 = i15 * Math.PI / 4.0;
         double d49 = (i15 + 1) * Math.PI / 4.0;
         Vec3d vec23 = vec21.multiply(Math.cos(d48)).add(vec22.multiply(Math.sin(d48)));
         Vec3d vec24 = vec21.multiply(Math.cos(d49)).add(vec22.multiply(Math.sin(d49)));
         this.quad(vec18.add(vec23.multiply(d46)), vec19.add(vec23.multiply(d47)), vec19.add(vec24.multiply(d47)), vec18.add(vec24.multiply(d46)), i14);
      }
   }
}
