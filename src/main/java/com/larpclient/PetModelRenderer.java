package com.larpclient;

import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

final class PetModelRenderer {
   static void render(EffectGeometryRenderer effectGeometryRenderer, Pets.RenderState renderState, boolean flag) {
      if (renderState.style().equals("Tung Tung Tung Sahur")) {
         if (!flag) {
            SahurPetRenderer.render(effectGeometryRenderer, renderState.center(), renderState.rotation(), (float)renderState.scale());
         }
      } else {
         int i = flag ? ColorMath.fade(renderState.glow(), renderState.glowStrength() * 0.6) : renderState.body();
         int i2 = ColorMath.fade(renderState.glow(), flag ? renderState.glowStrength() : 1.0);
         PetPrimitiveBuilder petPrimitiveBuilder = new PetPrimitiveBuilder(effectGeometryRenderer, renderState.center(), renderState.rotation(), renderState.scale(), flag)
            .withMaterial(renderState.realism() ? "Matte" : renderState.finish(), renderState.view());
         String text = renderState.style();
         switch (text) {
            case "Jellyfish":
               renderJellyfish(petPrimitiveBuilder, renderState, i, i2, flag);
               break;
            case "Rune Orb":
               renderBee(petPrimitiveBuilder, renderState, i, i2, flag);
               break;
            case "Ghost":
               renderRuneOrb(petPrimitiveBuilder, renderState, i, i2, flag);
               break;
            case "Bee":
               renderGhost(petPrimitiveBuilder, renderState, i, flag);
               break;
            default:
               renderDragon(effectGeometryRenderer, petPrimitiveBuilder, renderState, i, i2, flag);
         }
      }
   }

   private static void drawEye(PetPrimitiveBuilder petPrimitiveBuilder2, double d, double d2, double d3, double d4, int i3, boolean flag2) {
      for (int i4 = -1; i4 <= 1; i4 += 2) {
         petPrimitiveBuilder2.box(i4 * d, d2, d3, d4, flag2 ? 0.003 : d4 * 0.8, d4 * 0.5, -658456);
         petPrimitiveBuilder2.box(i4 * d, d2 - 0.001, d3 + d4 * 0.43, d4 * 0.42, flag2 ? 0.002 : d4 * 0.55, d4 * 0.18, -15263967);
         if (!flag2) {
            petPrimitiveBuilder2.box(i4 * d - d4 * 0.12, d2 + d4 * 0.2, d3 + d4 * 0.62, d4 * 0.12, d4 * 0.12, d4 * 0.08, i3);
         }
      }
   }

   private static void renderJellyfish(PetPrimitiveBuilder petPrimitiveBuilder3, Pets.RenderState renderState2, int i5, int i6, boolean flag3) {
      double d5 = Math.pow(Math.max(0.0, Math.sin(renderState2.time() * 2.4)), 3.0);
      double d6 = 0.2 + d5 * 0.03;
      double d7 = 0.15 - d5 * 0.03;
      petPrimitiveBuilder3.box(0.0, -0.02, 0.0, d6 * 0.45, d7 * 0.5, d6 * 0.45, i6);
      if (!flag3) {
         if (renderState2.finish().equals("Crystal") && !renderState2.realism()) {
            petPrimitiveBuilder3.ellipsoid(d6, d7, d7 * 0.5, renderState2.time() * 0.3, ColorMath.fade(i5, 0.65));
         } else {
            petPrimitiveBuilder3.box(0.0, 0.0, 0.0, d6, d7, d6, ColorMath.fade(ColorMath.lerpColor(i5, -1, 0.35), 0.47));
         }

         petPrimitiveBuilder3.sphere(d6 * 0.9, 0.018, new Quaternionf(), ColorMath.lerpColor(i5, -1, 0.5));
         drawEye(petPrimitiveBuilder3, 0.07, 0.01, d6 * 0.92, 0.02, i6, Math.sin(renderState2.time() * 0.8) > 0.995);
      }

      for (int i7 = 0; i7 < 8; i7++) {
         double d8 = renderState2.time() * 0.3 + i7 * Math.PI / 4.0;
         Vec3d vec = null;

         for (int i8 = 0; i8 < 9; i8++) {
            double d9 = i8 / 8.0;
            double d10 = d6 * 0.75 * (1.0 - d9 * 0.35);
            Vec3d vec2 = new Vec3d(
               Math.cos(d8) * d10 + Math.sin(renderState2.time() * 2.2 - d9 * 4.0 + i7) * 0.06 * d9,
               -d7 * 0.5 - d9 * (0.38 + 0.08 * Math.sin(i7)),
               Math.sin(d8) * d10 + Math.cos(renderState2.time() * 1.9 - d9 * 3.5 + i7) * 0.05 * d9
            );
            if (vec != null) {
               petPrimitiveBuilder3.tube(vec, vec2, 0.012 * (1.0 - (d9 - 0.125) * 0.7), 0.012 * (1.0 - d9 * 0.7), ColorMath.fade(i6, 0.9 * (1.0 - d9 * 0.6)));
            }

            vec = vec2;
         }
      }

      if (renderState2.realism() && !flag3) {
         for (int i9 = 0; i9 < 4; i9++) {
            double d11 = renderState2.time() * 0.3 + i9 * Math.PI / 2.0;
            petPrimitiveBuilder3.box(
               Math.cos(d11) * d6 * 0.32,
               d7 * 0.05,
               Math.sin(d11) * d6 * 0.32,
               d6 * 0.16,
               d7 * 0.18,
               d6 * 0.09,
               ColorMath.lerpColor(i5, -1, 0.5)
            );
         }
      }
   }

   private static void renderBee(PetPrimitiveBuilder petPrimitiveBuilder4, Pets.RenderState renderState3, int i10, int i11, boolean flag4) {
      double d12 = Math.pow(Math.max(0.0, Math.sin(renderState3.time() * 2.6)), 6.0);
      double d13 = 1.0 + d12 * 0.12;
      petPrimitiveBuilder4.ellipsoid(0.13 * d13, 0.042 * d13, 0.042 * d13, renderState3.time() * 0.9, ColorMath.lerpColor(i11, -1, 0.3 + 0.3 * d12));
      if (!flag4) {
         if (renderState3.finish().equals("Crystal") && !renderState3.realism()) {
            petPrimitiveBuilder4.ellipsoid(0.125, 0.13, 0.13, renderState3.time() * 0.9, ColorMath.fade(i10, 0.65));
         } else if (renderState3.finish().equals("Obsidian") && !renderState3.realism()) {
            petPrimitiveBuilder4.cuboid(0.0, 0.0, 0.0, 0.11, 0.11, 0.11, ColorMath.fade(i10, 0.9));
         } else {
            petPrimitiveBuilder4.box(0.0, 0.0, 0.0, 0.125, 0.125, 0.125, ColorMath.fade(i10, 0.5));
         }

         drawEye(petPrimitiveBuilder4, 0.042, 0.03, 0.112, 0.017, i11, Math.sin(renderState3.time() * 0.8) > 0.995);
      }

      for (int i12 = 0; i12 < 2; i12++) {
         Quaternionf rotation2 = new Quaternionf()
            .rotationY((float)(renderState3.time() * (0.5 + i12 * 0.3) + i12 * 1.7))
            .rotateX((float)(0.5 + i12 * 1.1 + Math.sin(renderState3.time() * 0.4 + i12) * 0.25));
         petPrimitiveBuilder4.sphere(0.165 + i12 * 0.03, 0.006, rotation2, i11);
      }
   }

   private static void renderRuneOrb(PetPrimitiveBuilder petPrimitiveBuilder5, Pets.RenderState renderState4, int i13, int i14, boolean flag5) {
      double d14 = 0.135;
      double d15 = Math.min(0.12, renderState4.speed() * 0.03);
      int i15 = flag5 ? ColorMath.fade(i14, 0.32) : ColorMath.fade(ColorMath.lerpColor(i13, -1, 0.35), 0.88);

      for (int i16 = 0; i16 < 18; i16++) {
         for (int i17 = 0; i17 < 32; i17++) {
            double d16 = i17 / 32.0;
            double d17 = i16 / 18.0;
            petPrimitiveBuilder5.quad(
               bellCurve(d16, d17, renderState4.time(), d14, d15),
               bellCurve(d16, (i16 + 1) / 18.0, renderState4.time(), d14, d15),
               bellCurve((i17 + 1) / 32.0, (i16 + 1) / 18.0, renderState4.time(), d14, d15),
               bellCurve((i17 + 1) / 32.0, d17, renderState4.time(), d14, d15),
               i15
            );
         }
      }

      if (!flag5) {
         int i18 = Math.sin(renderState4.time() * 0.8) > 0.995 ? 1 : 0;
         drawEye(petPrimitiveBuilder5, 0.045, 0.07, d14 * 0.96, 0.018, -1, i18 != 0);
         petPrimitiveBuilder5.box(0.0, 0.015, d14 * 0.98, 0.014, renderState4.reaction() > 0.0 ? 0.022 : 0.01, 0.008, -14408136);

         for (int i19 = -1; i19 <= 1; i19 += 2) {
            double d18 = Math.sin(renderState4.time() * 3.2 + i19) * 0.25 + (renderState4.reaction() > 0.0 ? Math.sin(renderState4.time() * 14.0) * 0.4 : 0.0);
            Vec3d vec4 = new Vec3d(i19 * d14 * 1.05, -0.02, 0.01);
            Vec3d vec3 = vec4.add(i19 * Math.cos(0.9 + d18) * 0.065, -Math.sin(0.9 + d18) * 0.065, 0.0);
            petPrimitiveBuilder5.tube(vec4, vec3, 0.028, 0.025, i15);
         }
      }
   }

   static Vec3d bellCurve(double d19, double d20, double d21, double d22, double d23) {
      double d24 = d19 * Math.PI * 2.0;
      double d25 = d20 < 0.42 ? d22 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow(1.0 - d20 / 0.42, 2.0))) : d22 * (1.0 + (d20 - 0.42) * 0.45);
      double d26 = Math.max(0.0, (d20 - 0.55) / 0.45);
      double d27 = Math.sin(d21 * 2.0 + d20 * 2.5) * 0.02 * d26;
      return new Vec3d(
         Math.cos(d24) * d25 + d27,
         0.171 - d20 * 0.38 + Math.sin(d24 * 6.0 + d21 * 5.0) * 0.022 * d26 * d26 * 2.5,
         Math.sin(d24) * d25 - d23 * d26 * d26
      );
   }

   private static void renderDragon(EffectGeometryRenderer effectGeometryRenderer2, PetPrimitiveBuilder petPrimitiveBuilder6, Pets.RenderState renderState5, int i20, int i21, boolean flag6) {
      int i22 = ColorMath.lerpColor(i20, -9830, 0.5);
      int i23 = ColorMath.lerpColor(i20, -728387, 0.65);
      petPrimitiveBuilder6.box(0.0, -renderState5.wings() * 0.015, 0.0, 0.085, 0.085, 0.13, i20);
      petPrimitiveBuilder6.box(0.0, -0.01, -0.1, 0.07, 0.065, 0.08, i20);
      if (!flag6) {
         for (int i24 = 0; i24 < 5; i24++) {
            petPrimitiveBuilder6.box(0.0, -0.06 + i24 * 0.004, 0.08 - i24 * 0.042, 0.05, 0.022, 0.028, i22);
         }
      }

      petPrimitiveBuilder6.tube(new Vec3d(0.0, 0.04, 0.1), new Vec3d(0.0, 0.15, 0.17), 0.05, 0.043, i20);
      Vec3d vec9 = petPrimitiveBuilder6.local(0.0, 0.15, 0.17);
      PetPrimitiveBuilder petPrimitiveBuilder7 = new PetPrimitiveBuilder(
            effectGeometryRenderer2, vec9, new Quaternionf(renderState5.rotation()).rotateY((float)(-renderState5.gazeYaw())).rotateX((float)renderState5.gazePitch()), renderState5.scale(), flag6
         )
         .withMaterial(renderState5.realism() ? "Matte" : renderState5.finish(), renderState5.view());
      petPrimitiveBuilder7.box(0.0, 0.0, 0.0, 0.075, 0.068, 0.08, i20);
      petPrimitiveBuilder7.box(0.0, -0.026, 0.06, 0.055, 0.032, 0.085, ColorMath.lerpColor(i20, i22, 0.25));
      if (!flag6) {
         drawEye(petPrimitiveBuilder7, 0.042, 0.018, 0.078, 0.018, i21, Math.sin(renderState5.time() * 0.8) > 0.995);

         for (int i25 = -1; i25 <= 1; i25 += 2) {
            petPrimitiveBuilder7.tube(new Vec3d(i25 * 0.035, 0.045, -0.01), new Vec3d(i25 * 0.065, 0.065, -0.11), 0.017, 0.002, i23);
            petPrimitiveBuilder7.box(i25 * 0.018, -0.003, 0.135, 0.006, 0.004, 0.005, -14540244);
            petPrimitiveBuilder7.triangle(
               new Vec3d(i25 * 0.035, 0.0, -0.005), new Vec3d(i25 * 0.11, 0.022, -0.07), new Vec3d(i25 * 0.065, -0.04, -0.04), ColorMath.fade(i21, 0.8)
            );
         }

         for (int i28 = -1; i28 <= 1; i28 += 2) {
            petPrimitiveBuilder6.box(i28 * 0.06, -0.06, 0.07, 0.02, 0.032, 0.022, i22);
            petPrimitiveBuilder6.box(i28 * 0.055, -0.07, -0.08, 0.028, 0.036, 0.035, i22);

            for (int i26 = -1; i26 <= 1; i26++) {
               petPrimitiveBuilder6.tube(new Vec3d(i28 * 0.055 + i26 * 0.011, -0.1, -0.058), new Vec3d(i28 * 0.055 + i26 * 0.011, -0.106, -0.025), 0.006, 0.001, i23);
            }
         }
      }

      for (int i29 = -1; i29 <= 1; i29 += 2) {
         double d31 = 0.35 + renderState5.wings() * 0.7;
         Vec3d vec5 = new Vec3d(i29 * 0.06, 0.06, 0.05);
         Vec3d vec6 = vec5.add(i29 * 0.13 * Math.cos(d31), 0.13 * Math.sin(d31), -0.03);
         Vec3d vec7 = vec5.add(i29 * 0.24 * Math.cos(d31 * 0.8), 0.24 * Math.sin(d31 * 0.8) + 0.02, -0.02);
         Vec3d vec8 = new Vec3d(i29 * 0.07, 0.0, -0.08);
         petPrimitiveBuilder6.tube(vec5, vec6, 0.016, 0.012, i22);
         petPrimitiveBuilder6.tube(vec6, vec7, 0.012, 0.01, i22);
         Vec3d[] vecs = new Vec3d[3];
         double[] ds = new double[]{0.35, -0.15, -0.75};
         double[] ds2 = new double[]{0.2, 0.24, 0.2};

         for (int i27 = 0; i27 < 3; i27++) {
            double d29 = ds[i27] + renderState5.wings() * 0.25;
            double d30 = ds2[i27];
            vecs[i27] = vec7.add(
               i29 * d30 * Math.cos(d29) * Math.cos(d31 * 0.5), d30 * Math.sin(d31 * 0.5) * 0.6 - 0.08 * i27, d30 * Math.sin(d29) * 0.9
            );
            petPrimitiveBuilder6.tube(vec7, vecs[i27], 0.008, 0.003, i22);
         }

         int i34 = ColorMath.fade(ColorMath.lerpColor(i20, i21, 0.3), flag6 ? 0.25 : 0.78);
         petPrimitiveBuilder6.triangle(vec5, vec7, vecs[0], i34);
         petPrimitiveBuilder6.triangle(vec7, vecs[0], vecs[1], i34);
         petPrimitiveBuilder6.triangle(vec7, vecs[1], vecs[2], i34);
         petPrimitiveBuilder6.triangle(vec7, vecs[2], vec8, i34);
         petPrimitiveBuilder6.triangle(vec5, vec7, vec8, i34);
      }

      Vec3d vec10 = new Vec3d(0.0, -0.01, -0.1);

      for (int i30 = 1; i30 <= 12; i30++) {
         double d28 = i30 / 12.0;
         Vec3d vec11 = new Vec3d(Math.sin(renderState5.time() * 2.4 - d28 * 3.0) * 0.08 * d28, -0.01 - d28 * 0.07 + d28 * d28 * 0.1, -0.15 - d28 * 0.32);
         petPrimitiveBuilder6.tube(vec10, vec11, 0.045 * (1.0 - (d28 - 0.08333333333333333) * 0.82), 0.045 * (1.0 - d28 * 0.82), i20);
         vec10 = vec11;
      }

      if (!flag6) {
         petPrimitiveBuilder6.box(vec10.x, vec10.y, vec10.z, 0.04, 0.02, 0.07, i21);

         for (int i31 = 0; i31 < 6; i31++) {
            double d33 = i31 / 5.0;
            petPrimitiveBuilder6.triangle(
               new Vec3d(-0.012, 0.08 - d33 * 0.03, 0.08 - d33 * 0.2),
               new Vec3d(0.0, 0.13 - d33 * 0.04, 0.04 - d33 * 0.2),
               new Vec3d(0.012, 0.08 - d33 * 0.03, 0.08 - d33 * 0.2),
               i23
            );
         }

         if (renderState5.realism() || renderState5.finish().equals("Scales")) {
            for (int i32 = 0; i32 < 5; i32++) {
               for (int i33 = -1; i33 <= 1; i33 += 2) {
                  double d34 = 0.075 - i32 * 0.04;
                  petPrimitiveBuilder6.box(i33 * 0.07, 0.035, d34, 0.013, 0.008, 0.014, ColorMath.lerpColor(i20, -1, 0.15));
               }
            }
         }
      }

      double d32 = renderState5.time() % 4.0 / 4.0;
      if (d32 < 0.2 && !flag6) {
         petPrimitiveBuilder7.box(0.0, -0.02, 0.15 + d32 * 0.6, 0.025 + d32 * 0.1, 0.025 + d32 * 0.1, 0.05 + d32 * 0.2, ColorMath.withAlpha(i21, 1.0 - d32 * 5.0));
      }
   }

   private static void renderGhost(PetPrimitiveBuilder petPrimitiveBuilder8, Pets.RenderState renderState6, int i35, boolean flag7) {
      petPrimitiveBuilder8.box(0.0, 0.0, 0.0, 0.1, 0.08, 0.15, i35);
      if (!flag7) {
         for (int i36 = 0; i36 < 3; i36++) {
            petPrimitiveBuilder8.box(0.0, 0.0, -0.075 + i36 * 0.065, 0.101, 0.081, 0.022, -13358815);
         }

         petPrimitiveBuilder8.box(0.0, 0.015, 0.12, 0.07, 0.065, 0.065, -1721248);
         drawEye(petPrimitiveBuilder8, 0.032, 0.03, 0.17, 0.015, -1, false);
         double d35 = Math.sin(renderState6.time() * 35.0) * 0.05;

         for (int i37 = -1; i37 <= 1; i37 += 2) {
            petPrimitiveBuilder8.triangle(
               new Vec3d(i37 * 0.025, 0.065, 0.0), new Vec3d(i37 * 0.19, 0.09 + d35, -0.045), new Vec3d(i37 * 0.1, 0.095 + d35, 0.065), -1428296209
            );
            petPrimitiveBuilder8.tube(new Vec3d(i37 * 0.035, 0.07, 0.12), new Vec3d(i37 * 0.055, 0.12, 0.13), 0.004, 0.003, -13424351);
         }
      }
   }

   private PetModelRenderer() {
   }
}
