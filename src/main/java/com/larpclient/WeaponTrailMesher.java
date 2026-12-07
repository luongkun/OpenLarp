package com.larpclient;

import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class WeaponTrailMesher {
   public static WeaponTrailMesher.Mesh build(List<WeaponTrailHistory.Sample> list, double d, WeaponTrailMesher.Style style2) {
      if (list.size() >= 2 && !(d - list.getLast().time() >= style2.duration)) {
         int i = style2.smoothing ? Math.clamp((long)style2.subdivisions, 1, 4) : 1;
         WeaponTrailMesher.VertexBuffer vertexBuffer = new WeaponTrailMesher.VertexBuffer(list.size() * i * 12);
         WeaponTrailMesher.VertexBuffer vertexBuffer2 = new WeaponTrailMesher.VertexBuffer(list.size() * i * 20 + list.size() * 4);

         for (int i2 = 1; i2 < list.size(); i2++) {
            WeaponTrailHistory.Sample sample = list.get(i2 - 1);
            WeaponTrailHistory.Sample sample2 = list.get(i2);
            if (sample.stroke() == sample2.stroke() && !(sample.tip().squaredDistanceTo(sample2.tip()) < 1.0E-9)) {
               WeaponTrailHistory.Sample sample3 = i2 > 1 && list.get(i2 - 2).stroke() == sample.stroke() ? list.get(i2 - 2) : sample;
               WeaponTrailHistory.Sample sample4 = i2 + 1 < list.size() && list.get(i2 + 1).stroke() == sample.stroke() ? list.get(i2 + 1) : sample2;
               int i3 = i2 - 1;

               while (i3 > 0 && list.get(i3 - 1).stroke() == sample.stroke()) {
                  i3--;
               }

               int i4 = i2;

               while (i4 + 1 < list.size() && list.get(i4 + 1).stroke() == sample.stroke()) {
                  i4++;
               }

               WeaponTrailMesher.Section section2 = section(sample3, sample, sample2, sample4, 0.0, i2 - 1 - i3, i4 - i3, d, style2);

               for (int i5 = 1; i5 <= i; i5++) {
                  double d2 = (double)i5 / i;
                  WeaponTrailMesher.Section section3 = section(sample3, sample, sample2, sample4, d2, i2 - 1 - i3 + d2, i4 - i3, d, style2);
                  emitSection(vertexBuffer, vertexBuffer2, section2, section3, style2, sample.serial() + (sample2.serial() - sample.serial()) * d2);
                  section2 = section3;
               }

               if (style2.sparks && sample2.serial() % 7L == 0L && i2 > 1) {
                  emitSegment(vertexBuffer2, sample, sample2, d, style2);
               }
            }
         }

         return new WeaponTrailMesher.Mesh(vertexBuffer, vertexBuffer2);
      } else {
         return WeaponTrailMesher.Mesh.EMPTY;
      }
   }

   private static WeaponTrailMesher.Section section(
      WeaponTrailHistory.Sample sample5,
      WeaponTrailHistory.Sample sample6,
      WeaponTrailHistory.Sample sample7,
      WeaponTrailHistory.Sample sample8,
      double d3,
      double d4,
      int i6,
      double d5,
      WeaponTrailMesher.Style style3
   ) {
      Vec3d vec = style3.smoothing ? RibbonCapacity.interpolate(sample5.tip(), sample6.tip(), sample7.tip(), sample8.tip(), d3) : sample6.tip().lerp(sample7.tip(), d3);
      Vec3d vec2 = style3.smoothing
         ? RibbonCapacity.interpolate(sample5.root(), sample6.root(), sample7.root(), sample8.root(), d3)
         : sample6.root().lerp(sample7.root(), d3);
      Vec3d vec3 = vec2.subtract(vec);
      double d6 = vec3.length();
      if (d6 < 1.0E-8) {
         vec3 = new Vec3d(0.0, -1.0, 0.0);
      } else {
         vec3 = vec3.multiply(1.0 / d6);
      }

      double d7 = Math.clamp((d5 - (sample6.time() + (sample7.time() - sample6.time()) * d3)) / style3.duration, 0.0, 1.0);
      double d8 = Math.clamp(d4 / Math.max(1.0, i6 * 0.2), 0.0, 1.0);
      d8 = d8 * d8 * (3.0 - 2.0 * d8);
      double d9 = Math.pow(1.0 - d7, 1.65) * d8;
      double d10 = d6 * style3.width * (0.78 + 0.22 * Math.cos(d7 * 3.0)) * Math.sqrt(d9);
      if (style3.style.equals("Void")) {
         d10 *= 0.7 + 0.3 * (1.0 - d7);
      }

      int i7 = ColorMath.lerpColor(style3.secondary, style3.primary, 1.0 - d7 * 0.8);
      if (style3.style.equals("Prismatic")) {
         int i8 = ColorMath.HSBtoRGB((float)((0.53 + d7 * 0.35 + d5 * 0.08) % 1.0), 0.5F, 1.0F);
         i7 = ColorMath.lerpColor(i7, i8, 0.45);
      }

      return new WeaponTrailMesher.Section(vec, vec3, d10, i7, d9 * style3.intensity);
   }

   private static void emitSection(
      WeaponTrailMesher.VertexBuffer vertexBuffer3,
      WeaponTrailMesher.VertexBuffer vertexBuffer4,
      WeaponTrailMesher.Section section4,
      WeaponTrailMesher.Section section5,
      WeaponTrailMesher.Style style4,
      double d11
   ) {
      if (!(section4.width < 1.0E-7) || !(section5.width < 1.0E-7)) {
         boolean flag = style4.style.equals("Void");
         int i9 = flag ? ColorMath.lerpColor(section4.color, -16317420, 0.95) : section4.color;
         int i10 = flag ? ColorMath.lerpColor(section5.color, -16317420, 0.95) : section5.color;
         emitFace(vertexBuffer3, section4, section5, 1.0, 0.8, i9, i10, 0.0, flag ? 0.68 : 0.09);
         emitFace(vertexBuffer3, section4, section5, 0.8, 0.12, i9, i10, flag ? 0.68 : 0.09, flag ? 0.85 : 0.32);
         emitFace(vertexBuffer3, section4, section5, 0.12, 0.0, i9, i10, flag ? 0.85 : 0.32, 0.05);
         double d12 = style4.style.equals("Prismatic") ? 0.009 : 0.014;
         emitEdge(vertexBuffer4, section4, section5, 0.0, d12, ColorMath.lerpColor(section4.color, -1, 0.72), ColorMath.lerpColor(section5.color, -1, 0.72), 0.92);
         emitEdge(vertexBuffer4, section4, section5, 0.56, d12 * 0.46, section4.color, section5.color, 0.34);
         if (flag) {
            emitEdge(vertexBuffer4, section4, section5, 0.95, d12 * 0.65, section4.color, section5.color, 0.7);
         }

         if (style4.style.equals("Prismatic")) {
            double d13 = Math.sin(d11 * 1.3);
            double d14 = Math.max(0.0, d13) * Math.max(0.0, d13);
            emitEdge(
               vertexBuffer4,
               section4,
               section5,
               0.84,
               d12 * 0.5,
               ColorMath.lerpColor(section4.color, style4.secondary, 0.7),
               ColorMath.lerpColor(section5.color, style4.secondary, 0.7),
               0.48 * d14
            );
         }

         if (style4.halo) {
            emitEdge(vertexBuffer4, section4, section5, 0.0, d12 * 4.5, section4.color, section5.color, 0.085);
            emitEdge(vertexBuffer4, section4, section5, 0.0, d12 * 2.5, section4.color, section5.color, 0.13);
         }
      }
   }

   private static void emitFace(
      WeaponTrailMesher.VertexBuffer vertexBuffer5,
      WeaponTrailMesher.Section section6,
      WeaponTrailMesher.Section section7,
      double d15,
      double d16,
      int i11,
      int i12,
      double d17,
      double d18
   ) {
      quad(
         vertexBuffer5,
         section6.atAsVec3d(d15),
         section7.atAsVec3d(d15),
         section7.atAsVec3d(d16),
         section6.atAsVec3d(d16),
         ColorMath.fade(i11, section6.opacity * d17),
         ColorMath.fade(i12, section7.opacity * d17),
         ColorMath.fade(i12, section7.opacity * d18),
         ColorMath.fade(i11, section6.opacity * d18)
      );
   }

   private static void emitEdge(
      WeaponTrailMesher.VertexBuffer vertexBuffer6,
      WeaponTrailMesher.Section section8,
      WeaponTrailMesher.Section section9,
      double d19,
      double d20,
      int i13,
      int i14,
      double d21
   ) {
      Vec3d vec4 = section8.atAsVec3d(d19);
      Vec3d vec5 = section9.atAsVec3d(d19);
      Vec3d vec6 = section8.axis.multiply(d20 * Math.sqrt(Math.max(0.0, section8.opacity)) * 0.5);
      Vec3d vec7 = section9.axis.multiply(d20 * Math.sqrt(Math.max(0.0, section9.opacity)) * 0.5);
      int i15 = ColorMath.fade(i13, section8.opacity * d21);
      int i16 = ColorMath.fade(i14, section9.opacity * d21);
      quad(vertexBuffer6, vec4.add(vec6), vec5.add(vec7), vec5.subtract(vec7), vec4.subtract(vec6), i15, i16, i16, i15);
   }

   private static void emitSegment(
      WeaponTrailMesher.VertexBuffer vertexBuffer7, WeaponTrailHistory.Sample sample9, WeaponTrailHistory.Sample sample10, double d22, WeaponTrailMesher.Style style5
   ) {
      double d23 = d22 - sample10.time();
      double d24 = Math.min(0.3, style5.duration * 1.2);
      if (!(d23 < 0.0) && !(d23 >= d24)) {
         Vec3d vec8 = sample10.tip().subtract(sample9.tip());
         if (!(vec8.lengthSquared() < 1.0E-4)) {
            Vec3d vec9 = sample10.root().subtract(sample10.tip()).normalize();
            double d25 = (sample10.serial() & 1L) == 0L ? -1.0 : 1.0;
            Vec3d vec10 = vec8.normalize().multiply(0.3).add(vec9.crossProduct(new Vec3d(0.0, 0.0, 1.0)).multiply(d25 * 0.25));
            Vec3d vec11 = sample10.tip().add(vec10.multiply(d23)).add(0.0, -0.18 * d23 * d23, 0.0);
            Vec3d vec12 = vec11.subtract(vec10.multiply(0.035));
            Vec3d vec13 = new Vec3d(-vec10.y, vec10.x, 0.0).normalize().multiply(0.0025 * (1.0 - d23 / d24));
            int i17 = ColorMath.fade(ColorMath.lerpColor(style5.primary, -1, 0.55), (1.0 - d23 / d24) * style5.intensity * 0.8);
            quad(vertexBuffer7, vec11.add(vec13), vec12.add(vec13), vec12.subtract(vec13), vec11.subtract(vec13), i17, 0, 0, i17);
         }
      }
   }

   private static void quad(WeaponTrailMesher.VertexBuffer vertexBuffer8, Vec3d vec14, Vec3d vec15, Vec3d vec16, Vec3d vec17, int i18, int i19, int i20, int i21) {
      vertexBuffer8.add(vec14, i18);
      vertexBuffer8.add(vec15, i19);
      vertexBuffer8.add(vec16, i20);
      vertexBuffer8.add(vec17, i21);
   }

   private WeaponTrailMesher() {
   }

   public record Mesh(WeaponTrailMesher.VertexBuffer body, WeaponTrailMesher.VertexBuffer light) {
      public static final WeaponTrailMesher.Mesh EMPTY = new WeaponTrailMesher.Mesh(
         new WeaponTrailMesher.VertexBuffer(0), new WeaponTrailMesher.VertexBuffer(0)
      );

      public int vertices() {
         return this.body.getCount() + this.light.getCount();
      }
   }

   private record Section(Vec3d tip, Vec3d axis, double width, int color, double opacity) {
      Vec3d atAsVec3d(double d26) {
         return this.tip.add(this.axis.multiply(this.width * d26));
      }
   }

   public record Style(
      String style,
      double duration,
      double width,
      double intensity,
      int primary,
      int secondary,
      boolean halo,
      boolean sparks,
      boolean smoothing,
      int subdivisions
   ) {
   }

   public static final class VertexBuffer {
      private final float[] floats;
      private final int[] ints;
      private int intValue;

      private VertexBuffer(int i22) {
         this.floats = new float[i22 * 3];
         this.ints = new int[i22];
      }

      public int getCount() {
         return this.intValue;
      }

      public boolean isEmpty() {
         return this.intValue == 0;
      }

      public float xAt(int i23) {
         return this.floats[i23 * 3];
      }

      public float yAt(int i24) {
         return this.floats[i24 * 3 + 1];
      }

      public float zAt(int i25) {
         return this.floats[i25 * 3 + 2];
      }

      public int colorAt(int i26) {
         return this.ints[i26];
      }

      private void add(Vec3d vec18, int i27) {
         this.floats[this.intValue * 3] = (float)vec18.x;
         this.floats[this.intValue * 3 + 1] = (float)vec18.y;
         this.floats[this.intValue * 3 + 2] = (float)vec18.z;
         this.ints[this.intValue++] = i27;
      }
   }
}
