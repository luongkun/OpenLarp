package com.larpclient;

import net.minecraft.util.math.Vec3d;

public final class KillAnimationEffects {
   public static void render(
      EffectGeometryRenderer effectGeometryRenderer,
      KillAnimation killAnimation,
      KillAnimation.LimbPose[] limbPoses,
      double d,
      int i,
      int i2,
      boolean flag,
      KillAnimationLimbs.Basis basis,
      SahurBatRig.Frame frame,
      SahurDanceRig.Frame frame2
   ) {
      effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);
      double d2 = flag ? 0.55 : 1.0;
      switch (killAnimation.style) {
         case EXECUTION:
            renderFloss(effectGeometryRenderer, killAnimation, limbPoses, d, i, i2, d2);
            break;
         case SINGULARITY:
            renderBurst(effectGeometryRenderer, killAnimation, d, i, i2, d2);
            break;
         case SOUL_PYRE:
            renderSpin(effectGeometryRenderer, killAnimation, d, i, i2, d2);
            break;
         case STAR_OF_DAVID:
            renderAscend(effectGeometryRenderer, killAnimation, d, i, i2, d2, basis);
            break;
         case TUNG_TUNG:
            renderBat(effectGeometryRenderer, killAnimation, frame, d, i, i2, d2);
            break;
         case TUNG_TUNG_FLOSS:
            renderDance(effectGeometryRenderer, killAnimation, frame2, d, i, i2, d2);
      }
   }

   private static void renderDance(EffectGeometryRenderer effectGeometryRenderer2, KillAnimation killAnimation2, SahurDanceRig.Frame frame3, double d3, int i3, int i4, double d4) {
      if (frame3 != null) {
         double d5 = KillAnimation.window(d3, 0.0, 0.78) * d4;
         renderGlow(effectGeometryRenderer2, frame3.feet().add(0.0, 0.025, 0.0), 0.52, 0.025, i3, d5 * 0.7);
         double d6 = d3 - 1.62;
         Vec3d vec = killAnimation2.vec3d.add(-Math.sin(killAnimation2.doubleValue) * 0.84, 0.42, Math.cos(killAnimation2.doubleValue) * 0.84);
         double d7 = KillAnimation.window(d6, 0.0, 0.55) * d4;
         renderGlow(effectGeometryRenderer2, vec, 0.18 + Math.max(0.0, d6) * 2.4, 0.04, i3, d7);
         renderGlow(effectGeometryRenderer2, vec.add(0.0, 0.015, 0.0), 0.15 + Math.max(0.0, d6) * 1.8, 0.016, i4, d7 * 0.7);
         renderSpray(effectGeometryRenderer2, killAnimation2, d6, vec, i3, i4, 28, 1.1, d4 * 0.7);
         double d8 = KillAnimation.window(d3, 2.16, 6.94) * d4;
         double d9 = 0.5 + 0.5 * Math.cos((d3 - 2.16) * Math.PI * 4.0 / 1.12);
         renderGlow(effectGeometryRenderer2, vec.add(0.0, 0.025, 0.0), 0.38 + d9 * 0.06, 0.012, i3, d8 * 0.22);

         for (Vec3d vec2 : new Vec3d[]{frame3.rightHand(), frame3.leftHand()}) {
            effectGeometryRenderer2.quad(vec2.x, vec2.y, vec2.z, 0.035, 0.0, ColorMath.fade(i4, d8 * 0.65));
         }

         double d11 = KillAnimation.window(d3, 6.640000000000001, 7.5) * d4;

         for (int i5 = 0; i5 < 12; i5++) {
            double d12 = killAnimation2.limbAge(i5 + 970) * Math.PI * 2.0;
            double d10 = killAnimation2.limbAge(i5 + 990) * 3.6;
            Vec3d vec3 = frame3.feet().add(Math.cos(d12) * 0.45, d10 + (d3 - 6.640000000000001) * 0.3, Math.sin(d12) * 0.45);
            effectGeometryRenderer2.quad(vec3.x, vec3.y, vec3.z, 0.022, d12, ColorMath.fade(i3, d11 * 0.5));
         }
      }
   }

   private static void renderBat(EffectGeometryRenderer effectGeometryRenderer3, KillAnimation killAnimation3, SahurBatRig.Frame frame4, double d13, int i6, int i7, double d14) {
      if (frame4 != null) {
         double d15 = KillAnimation.window(d13, 0.0, 1.8) * d14;
         renderGlow(effectGeometryRenderer3, frame4.feet().add(0.0, 0.035, 0.0), 0.72, 0.024, i6, d15 * 0.65);
         renderGlow(effectGeometryRenderer3, frame4.feet().add(0.0, 0.04, 0.0), 0.92, 0.01, i7, d15 * 0.35);
         double d16 = KillAnimation.window(d13, 0.0, 0.85) * d14;

         for (int i8 = 0; i8 < 24; i8++) {
            double d17 = i8 / 24.0;
            double d18 = d17 * Math.PI * 5.0 + d13 * 5.0;
            Vec3d vec4 = frame4.feet().add(Math.cos(d18) * 0.52, d17 * 3.6, Math.sin(d18) * 0.52);
            effectGeometryRenderer3.quad(vec4.x, vec4.y, vec4.z, 0.025, d18, ColorMath.fade(i7, d16 * Math.sin(d17 * Math.PI)));
         }

         double d22 = KillAnimation.window(d13, 1.28, 1.86) * d14;

         for (int i9 = 1; i9 < frame4.trail().length; i9++) {
            double d23 = (double)i9 / frame4.trail().length;
            renderRibbon(effectGeometryRenderer3, frame4.trail()[i9 - 1], frame4.trail()[i9], 0.085 * d23, i6, i7, d22 * d23);
         }

         Vec3d vec7 = frame4.tip();
         effectGeometryRenderer3.quad(vec7.x, vec7.y, vec7.z, 0.09, 0.0, ColorMath.fade(i7, d22 * 0.8));
         double d24 = d13 - 1.56;
         double d25 = KillAnimation.window(d24, 0.0, 0.65) * d14;
         Vec3d vec5 = killAnimation3.vec3d.add(0.0, 1.65, 0.0);
         effectGeometryRenderer3.quad(vec5.x, vec5.y, vec5.z, 0.18 + d25 * 0.22, d13, ColorMath.fade(i7, d25));
         renderGlow(effectGeometryRenderer3, killAnimation3.vec3d.add(0.0, 0.04, 0.0), 0.15 + Math.max(0.0, d24) * 3.1, 0.06, i6, d25);
         renderGlow(effectGeometryRenderer3, killAnimation3.vec3d.add(0.0, 0.045, 0.0), 0.12 + Math.max(0.0, d24) * 2.35, 0.018, i7, d25 * 0.7);
         renderSpray(effectGeometryRenderer3, killAnimation3, d24, vec5, i6, i7, 40, 1.7, d14);
         double d19 = KillAnimation.window(d13, 3.25, 4.6) * d14;

         for (int i10 = 0; i10 < 16; i10++) {
            double d20 = killAnimation3.limbAge(i10 + 930);
            double d21 = killAnimation3.limbAge(i10 + 950) * Math.PI * 2.0;
            Vec3d vec6 = frame4.feet()
               .add(Math.cos(d21) * (0.35 + d20 * 0.4), d20 * 3.6 + Math.max(0.0, d13 - 3.25) * 0.45, Math.sin(d21) * (0.35 + d20 * 0.4));
            effectGeometryRenderer3.quad(vec6.x, vec6.y, vec6.z, 0.025, d21, ColorMath.fade(i6, d19 * 0.65));
         }
      }
   }

   private static void renderAscend(
      EffectGeometryRenderer effectGeometryRenderer4, KillAnimation killAnimation4, double d26, int i11, int i12, double d27, KillAnimationLimbs.Basis basis2
   ) {
      double d28 = KillAnimationLimbs.swingProgress(d26);
      double d29 = KillAnimation.ease((4.6 - d26) / 0.75);
      double d30 = KillAnimation.window(d26, 0.0, 1.55) * d27;
      double d31 = 1.7 * KillAnimation.ease(d26 / 0.85);
      renderGlow(effectGeometryRenderer4, killAnimation4.vec3d.add(0.0, 0.04, 0.0), 0.65 + 0.2 * Math.sin(d26 * 3.0), 0.025, i11, d30);

      for (int i13 = 0; i13 < 2; i13++) {
         Vec3d vec8 = null;

         for (int i14 = 0; i14 <= 30; i14++) {
            double d32 = i14 / 30.0;
            double d33 = d32 * Math.PI * 3.0 + d26 * 4.0 + i13 * Math.PI;
            Vec3d vec9 = killAnimation4.vec3d.add(Math.cos(d33) * 0.52, d31 + d32 * 1.8, Math.sin(d33) * 0.52);
            if (vec8 != null) {
               renderRibbon(effectGeometryRenderer4, vec8, vec9, 0.025, i11, i12, d30 * Math.sin(d32 * Math.PI));
            }

            vec8 = vec9;
         }
      }

      Vec3d vec14 = KillAnimationLimbs.bodyCenter(killAnimation4, d26);
      double d37 = KillAnimation.window(d26, 1.75, 2.5);
      double d38 = d28 * d29 * d27 * (0.6 + 0.12 * Math.sin(d26 * 4.0) + d37 * 0.35);

      for (int i16 = 0; i16 < 6; i16++) {
         KillAnimationLimbs.LimbSegment limbSegment2 = KillAnimationLimbs.limbSegment(killAnimation4, d26, basis2, i16);
         Vec3d vec15 = limbSegment2.center().lerp(limbSegment2.from(), d28);
         Vec3d vec10 = limbSegment2.center().lerp(limbSegment2.to(), d28);
         renderRibbon(effectGeometryRenderer4, vec15, vec10, 0.065, i11, i12, d38);
         Vec3d vec11 = limbSegment2.from();
         effectGeometryRenderer4.quad(vec11.x, vec11.y, vec11.z, 0.07 + d37 * 0.055, d26 + i16, ColorMath.fade(i12, d38));

         for (int i15 = 0; i15 < 3; i15++) {
            double d34 = (d26 * 0.45 + i16 * 0.13 + i15 / 3.0) % 1.0;
            Vec3d vec12 = vec15.lerp(vec10, d34).add(basis2.normal().multiply(0.13));
            effectGeometryRenderer4.quad(vec12.x, vec12.y, vec12.z, 0.025, 0.0, ColorMath.fade(i12, d38 * 0.7));
         }
      }

      double d39 = (d28 * 0.6 + d37 * 0.4) * d29 * d27;
      if (d39 > 0.001) {
         effectGeometryRenderer4.sprite(
            vec14.x,
            vec14.y,
            vec14.z,
            1.1729999999999998 + d37 * 0.18,
            0.018,
            ColorMath.fade(i11, d39 * 0.55),
            basis2.normal().x,
            basis2.normal().y,
            basis2.normal().z
         );
      }

      double d40 = d26 - 3.8;
      if (d40 >= 0.0) {
         double d41 = KillAnimation.window(d40, 0.0, 0.8) * d27;

         for (int i17 = 0; i17 < 24; i17++) {
            double d35 = killAnimation4.limbAge(i17 + 700) * Math.PI * 2.0;
            double d36 = 1.02 + d40 * (0.4 + killAnimation4.limbAge(i17 + 730));
            Vec3d vec13 = vec14.add(basis2.right().multiply(Math.cos(d35) * d36)).add(basis2.up().multiply(Math.sin(d35) * d36));
            effectGeometryRenderer4.quad(vec13.x, vec13.y, vec13.z, 0.025, d35, ColorMath.fade(i12, d41));
         }
      }
   }

   private static void renderFloss(EffectGeometryRenderer effectGeometryRenderer5, KillAnimation killAnimation5, KillAnimation.LimbPose[] limbPoses2, double d42, int i18, int i19, double d43) {
      double d44 = 1.7 * KillAnimation.ease(d42 / 0.85);
      double d45 = KillAnimation.window(d42, 0.0, 1.4) * d43;
      renderGlow(effectGeometryRenderer5, killAnimation5.vec3d.add(0.0, 0.035, 0.0), 0.65 + 0.35 * KillAnimation.ease(d42 / 0.8), 0.035, i18, d45);
      renderGlow(effectGeometryRenderer5, killAnimation5.vec3d.add(0.0, 0.04, 0.0), 1.08, 0.012, i19, d45 * 0.6);

      for (int i20 = 0; i20 < 2; i20++) {
         Vec3d vec16 = null;

         for (int i21 = 0; i21 <= 40; i21++) {
            double d46 = i21 / 40.0;
            double d47 = d46 * Math.PI * 3.0 + d42 * 4.0 + i20 * Math.PI;
            Vec3d vec18 = killAnimation5.vec3d.add(Math.cos(d47) * 0.64, d44 + d46 * 1.95, Math.sin(d47) * 0.64);
            if (vec16 != null) {
               renderRibbon(effectGeometryRenderer5, vec16, vec18, 0.022, i18, i19, d45 * Math.sin(d46 * Math.PI));
            }

            vec16 = vec18;
         }
      }

      for (int i22 = 0; i22 < 3; i22++) {
         double d51 = d42 - (0.82 + i22 * 0.14);
         double d52 = KillAnimation.window(d51, 0.0, 0.55) * d43;
         if (!(d52 <= 0.0)) {
            Vec3d vec20 = killAnimation5.vec3d.add(0.0, 2.25 + i22 * 0.55, 0.0);
            Vec3d vec17 = null;

            for (int i24 = 0; i24 <= 28; i24++) {
               double d48 = i24 / 28.0;
               double d49 = -2.7 + d48 * 4.6 + Math.min(d51 / 0.12, 1.0) * 0.5;
               Vec3d vec19 = vec20.add(Math.cos(d49) * 1.1, Math.sin(d49) * 0.3 * (i22 == 1 ? -1 : 1), Math.sin(d49) * 1.1);
               if (vec17 != null) {
                  renderRibbon(effectGeometryRenderer5, vec17, vec19, 0.085 * Math.sin(d48 * Math.PI), i18, i19, d52);
               }

               vec17 = vec19;
            }

            renderGlow(effectGeometryRenderer5, vec20, 0.45 + d51 * 2.0, 0.028, i19, d52 * 0.55);
         }
      }

      renderSpray(effectGeometryRenderer5, killAnimation5, d42 - 1.25, killAnimation5.vec3d.add(0.0, 2.65, 0.0), i18, i19, 48, 1.7, d43);
      double d50 = d42 - 1.25;
      renderGlow(effectGeometryRenderer5, killAnimation5.vec3d.add(0.0, 0.035, 0.0), 0.2 + Math.max(0.0, d50) * 2.6, 0.07, i19, KillAnimation.window(d50, 0.0, 0.75) * d43);

      for (int i23 = 0; i23 < limbPoses2.length; i23++) {
         if (limbPoses2[i23].landed()) {
            KillAnimation.LimbPose limbPose = limbPoses2[i23];
            effectGeometryRenderer5.quad(limbPose.position().x, limbPose.position().y + 0.01, limbPose.position().z, 0.11, 0.0, ColorMath.fade(i18, limbPose.alpha() * 0.6 * d43));
         }
      }
   }

   private static void renderBurst(EffectGeometryRenderer effectGeometryRenderer6, KillAnimation killAnimation6, double d53, int i25, int i26, double d54) {
      double d55 = KillAnimation.window(d53, 0.0, 2.05) * d54;
      Vec3d vec21 = killAnimation6.vec3d.add(0.0, 1.15, 0.0);
      double d56 = KillAnimation.ease((d53 - 1.45) / 0.45);

      for (int i27 = 0; i27 < 3; i27++) {
         Vec3d vec22 = null;

         for (int i28 = 0; i28 <= 56; i28++) {
            double d57 = i28 / 56.0;
            double d58 = d57 * Math.PI * 5.0 - d53 * 5.0 + i27 * Math.PI * 2.0 / 3.0;
            double d59 = (1.45 * (1.0 - d57) + 0.08) * (1.0 - d56);
            Vec3d vec23 = vec21.add(Math.cos(d58) * d59, (d57 - 0.5) * 1.4 * (1.0 - d56), Math.sin(d58) * d59);
            if (vec22 != null) {
               renderRibbon(effectGeometryRenderer6, vec22, vec23, 0.032, i25, i26, d55 * Math.sin(d57 * Math.PI));
            }

            vec22 = vec23;
         }
      }

      renderGlow(effectGeometryRenderer6, killAnimation6.vec3d.add(0.0, 0.04, 0.0), 1.3 * (1.0 - d56), 0.05, i25, d55);
      double d60 = KillAnimation.window(d53, 1.83, 2.3) * d54;
      effectGeometryRenderer6.quad(vec21.x, vec21.y, vec21.z, 0.2 + d60 * 0.5, d53, ColorMath.fade(i26, d60));
      renderGlow(effectGeometryRenderer6, vec21, Math.max(0.0, d53 - 1.85) * 4.0, 0.065, i26, d60);
      renderSpray(effectGeometryRenderer6, killAnimation6, d53 - 1.9, vec21, i25, i26, 56, 2.4, d54);

      for (int i29 = 0; i29 < 48; i29++) {
         double d61 = (d53 * 0.75 + killAnimation6.limbAge(i29)) % 1.0;
         double d62 = killAnimation6.limbAge(i29 + 70) * Math.PI * 2.0 + d53 * 3.0;
         double d63 = (1.0 - d61) * 2.2;
         Vec3d vec24 = vec21.add(Math.cos(d62) * d63, (killAnimation6.limbAge(i29 + 140) - 0.5) * d63, Math.sin(d62) * d63);
         effectGeometryRenderer6.quad(
            vec24.x, vec24.y, vec24.z, 0.025 + 0.035 * d61, d62, ColorMath.fade(ColorMath.lerpColor(i25, i26, d61), d55 * Math.sin(d61 * Math.PI))
         );
      }
   }

   private static void renderSpin(EffectGeometryRenderer effectGeometryRenderer7, KillAnimation killAnimation7, double d64, int i30, int i31, double d65) {
      double d66 = KillAnimation.window(d64, 0.0, 2.9) * d65;
      renderGlow(effectGeometryRenderer7, killAnimation7.vec3d.add(0.0, 0.04, 0.0), 0.65 + Math.sin(d64 * 3.0) * 0.06, 0.045, i30, d66);

      for (int i32 = 0; i32 < 3; i32++) {
         Vec3d vec25 = null;

         for (int i33 = 0; i33 <= 36; i33++) {
            double d67 = i33 / 36.0;
            double d68 = d67 * 5.0 + d64 * 2.0 + i32 * Math.PI * 2.0 / 3.0;
            double d69 = 0.45 * (1.0 - d67) + 0.05;
            Vec3d vec26 = killAnimation7.vec3d.add(Math.cos(d68) * d69, 0.2 + d67 * 3.4, Math.sin(d68) * d69);
            if (vec25 != null) {
               renderRibbon(effectGeometryRenderer7, vec25, vec26, 0.04 * (1.0 - d67), i30, i31, d66 * Math.sin(d67 * Math.PI));
            }

            vec25 = vec26;
         }
      }

      for (int i34 = 0; i34 < 88; i34++) {
         double d71 = killAnimation7.limbAge(i34) * 1.5 + 0.3;
         double d72 = d64 - d71;
         if (!(d72 < 0.0) && !(d72 > 2.0)) {
            double d73 = killAnimation7.limbAge(i34 + 100) * Math.PI * 2.0 + d72 * 1.4;
            double d74 = (0.12 + killAnimation7.limbAge(i34 + 200) * 0.5) * (1.0 - d72 / 2.0);
            Vec3d vec28 = killAnimation7.vec3d.add(Math.cos(d73) * d74, killAnimation7.limbAge(i34 + 300) * 1.8 + d72 * 1.65, Math.sin(d73) * d74);
            Vec3d vec27 = vec28.add(-Math.cos(d73) * 0.02, -0.1 - d72 * 0.03, -Math.sin(d73) * 0.02);
            double d70 = KillAnimation.window(d72, 0.0, 2.0) * d65;
            renderRibbon(effectGeometryRenderer7, vec27, vec28, 0.025, i30, i31, d70);
            effectGeometryRenderer7.quad(vec28.x, vec28.y, vec28.z, 0.035, d73, ColorMath.fade(ColorMath.lerpColor(i30, i31, d72 / 2.0), d70));
         }
      }

      renderGlow(effectGeometryRenderer7, killAnimation7.vec3d.add(0.0, 0.05, 0.0), Math.max(0.0, d64 - 1.55) * 1.9, 0.045, i31, KillAnimation.window(d64, 1.55, 2.5) * d65);
   }

   private static void renderSpray(
      EffectGeometryRenderer effectGeometryRenderer8, KillAnimation killAnimation8, double d75, Vec3d vec29, int i35, int i36, int i37, double d76, double d77
   ) {
      if (!(d75 < 0.0) && !(d75 > 1.2)) {
         for (int i38 = 0; i38 < i37; i38++) {
            double d78 = killAnimation8.limbAge(i38 + 400) * Math.PI * 2.0;
            Vec3d vec30 = new Vec3d(Math.cos(d78) * d76, (killAnimation8.limbAge(i38 + 500) - 0.3) * d76, Math.sin(d78) * d76);
            Vec3d vec31 = vec29.add(vec30.multiply(d75)).add(0.0, -d75 * d75 * 0.9, 0.0);
            Vec3d vec32 = vec31.subtract(vec30.multiply(0.06));
            double d79 = KillAnimation.window(d75, 0.0, 1.2) * d77;
            renderRibbon(effectGeometryRenderer8, vec32, vec31, 0.022, i35, i36, d79);
            effectGeometryRenderer8.quad(vec31.x, vec31.y, vec31.z, 0.027, d78, ColorMath.fade(i36, d79));
         }
      }
   }

   private static void renderGlow(EffectGeometryRenderer effectGeometryRenderer9, Vec3d vec33, double d80, double d81, int i39, double d82) {
      if (d82 > 0.001 && d80 > 0.001) {
         effectGeometryRenderer9.spriteAt(vec33, d80, d81, ColorMath.fade(i39, d82));
      }
   }

   private static void renderRibbon(EffectGeometryRenderer effectGeometryRenderer10, Vec3d vec34, Vec3d vec35, double d83, int i40, int i41, double d84) {
      if (!(d84 <= 0.001) && !(d83 <= 0.001)) {
         effectGeometryRenderer10.ribbon(vec34, vec35, d83, ColorMath.fade(i40, d84 * 0.5), ColorMath.fade(i41, d84 * 0.5));
         effectGeometryRenderer10.ribbon(vec34, vec35, d83 * 0.3, ColorMath.fade(ColorMath.lerpColor(i40, -1, 0.75), d84), ColorMath.fade(-1, d84));
      }
   }

   private KillAnimationEffects() {
   }
}
