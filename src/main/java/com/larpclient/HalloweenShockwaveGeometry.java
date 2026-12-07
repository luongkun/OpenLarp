package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class HalloweenShockwaveGeometry {
   public static final double DOUBLE_VALUE = 2.2;
   public static final double DOUBLE_VALUE2 = 0.18;
   public static final double DOUBLE_VALUE3 = 0.56;
   public static final double DOUBLE_VALUE4 = 0.78;
   public static final double DOUBLE_VALUE5 = 2.2;
   public static final double DOUBLE_VALUE6 = 0.035;
   public static final double DOUBLE_VALUE7 = 1.9042969F;

   private static double ease(double d2) {
      return ParticleCurves.smoothstep(d2);
   }

   public static double fadeProgress(double d3) {
      return Double.isFinite(d3) && !(d3 < 0.0) && !(d3 >= 2.2) ? ease(d3 / 0.12) * spreadProgress(d3) : 0.0;
   }

   public static double spreadProgress(double d4) {
      return Double.isFinite(d4) && !(d4 < 0.0) && !(d4 >= 2.2) ? ease((2.2 - d4) / 0.65) : 0.0;
   }

   public static double waveProgress(double d5) {
      return Double.isFinite(d5) ? 1.0 - 0.9 * ease((d5 - 0.56) / 0.21999999999999997) : 1.0;
   }

   public static double riseProgress(double d6) {
      if (d6 >= 0.56) {
         return 0.035 + 1.9042969F * waveProgress(d6);
      } else {
         double d7 = Math.clamp((d6 - 0.18) / 0.38000000000000006, 0.0, 1.0);
         return 1.939296875 + 1.495703125 * (1.0 - d7 * d7);
      }
   }

   private static Vec3d offset(Vec3d vec, Vec3d vec2, double d8) {
      double d9 = Math.cos(d8);
      double d10 = Math.sin(d8);
      return vec2.add(vec.x * d9 + vec.z * d10, vec.y, -vec.x * d10 + vec.z * d9);
   }

   public static HalloweenShockwaveGeometry.Soul soul(Vec3d vec3, double d11, double d12, CinematicQuality cinematicQuality) {
      double d13 = fadeProgress(d12);
      if (!(d13 <= 0.0) && Double.isFinite(d11) && Double.isFinite(vec3.x + vec3.y + vec3.z)) {
         ArrayList list = new ArrayList(cinematicQuality.particleBudget() * 2);
         if (d12 >= 0.78 && d12 < 1.48) {
            double d14 = (d12 - 0.78) / 0.7;
            double d15 = 0.28 + 2.32 * ease(d14);
            double d16 = 0.1 + 0.07 * (1.0 - d14);
            int i = ColorMath.withAlpha(-3046331, 0.95 * Math.pow(1.0 - d14, 1.4) * cinematicQuality.doubleValue3);
            int i2 = ColorMath.withAlpha(i, 0.0);
            int i3 = cinematicQuality.particleBudget();

            for (int i4 = 0; i4 < 2; i4++) {
               double d17 = d15 + (i4 - 1) * d16;
               double d18 = d17 + d16;

               for (int i5 = 0; i5 < i3; i5++) {
                  double d19 = i5 * Math.PI * 2.0 / i3;
                  double d20 = (i5 + 1) * Math.PI * 2.0 / i3;
                  list.add(
                     new HalloweenShockwaveGeometry.Snapshot(
                        offset(new Vec3d(Math.cos(d19) * d17, 0.025, Math.sin(d19) * d17), vec3, d11),
                        offset(new Vec3d(Math.cos(d20) * d17, 0.025, Math.sin(d20) * d17), vec3, d11),
                        offset(new Vec3d(Math.cos(d20) * d18, 0.025, Math.sin(d20) * d18), vec3, d11),
                        offset(new Vec3d(Math.cos(d19) * d18, 0.025, Math.sin(d19) * d18), vec3, d11),
                        i4 == 0 ? i2 : i,
                        i4 == 0 ? i : i2
                     )
                  );
               }
            }
         }

         return new HalloweenShockwaveGeometry.Soul(vec3, d11, new HalloweenShockwaveGeometry.Pumpkin(riseProgress(d12), d13), List.copyOf(list));
      } else {
         return HalloweenShockwaveGeometry.Soul.EMPTY;
      }
   }

   public static Matrix4f soulTransform(HalloweenShockwaveGeometry.Soul soul2, Vec3d vec4) {
      return new Matrix4f()
         .translate((float)(soul2.origin.x - vec4.x), (float)(soul2.origin.y - vec4.y), (float)(soul2.origin.z - vec4.z))
         .rotateY((float)soul2.yaw)
         .translate(0.0F, (float)soul2.pumpkin.bottom, 0.0F)
         .scale(2.2F);
   }

   public static KillAnimation.LimbPose[] limbPoses(KillAnimation killAnimation, double d21) {
      KillAnimation.LimbPose[] limbPoses2 = new KillAnimation.LimbPose[6];
      double d22 = waveProgress(d21);
      double d23 = 1.0 + 0.3 * (1.0 - d22);
      double d24 = spreadProgress(d21);
      Quaternionf rotation = new Quaternionf().rotateY((float)(Math.PI + killAnimation.doubleValue));
      Vec3d vec5 = new Vec3d(d23, d22, d23);

      for (int i6 = 0; i6 < limbPoses2.length; i6++) {
         double d25 = KillAnimation.limbOffset(i6, killAnimation.flag) / 16.0 * 0.9375;
         double d26 = (24.0 - KillAnimation.DOUBLES[i6][1]) / 16.0 * 0.9375;
         Vec3d vec6 = offset(new Vec3d(d25 * d23, 0.035 + d26 * d22, 0.0), killAnimation.vec3d, killAnimation.doubleValue);
         limbPoses2[i6] = new KillAnimation.LimbPose(vec6, 0.0, 0.0, 0.0, 1.0, d24, 0.0, d21 >= 0.78, rotation, vec5);
      }

      return limbPoses2;
   }

   public static void render(
      EffectGeometryRenderer effectGeometryRenderer, MatrixStack matrices, EffectDrawBuffers effectDrawBuffers, HalloweenShockwaveGeometry.Soul soul3, Vec3d vec7, boolean flag2
   ) {
      PumpkinRenderer.render(matrices, effectDrawBuffers, soul3, vec7, flag2);
      effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
      double d27 = flag2 ? 0.3 : 1.0;

      for (HalloweenShockwaveGeometry.Snapshot snapshot : soul3.wave) {
         int i7 = ColorMath.fade(snapshot.inner, d27);
         int i8 = ColorMath.fade(snapshot.outer, d27);
         effectGeometryRenderer.vertex(snapshot.a.x, snapshot.a.y, snapshot.a.z, i7);
         effectGeometryRenderer.vertex(snapshot.b.x, snapshot.b.y, snapshot.b.z, i7);
         effectGeometryRenderer.vertex(snapshot.c.x, snapshot.c.y, snapshot.c.z, i8);
         effectGeometryRenderer.vertex(snapshot.d.x, snapshot.d.y, snapshot.d.z, i8);
      }

      DebugProfiler.addTime("Halloween shockwave vertices", soul3.vertices());
   }

   private HalloweenShockwaveGeometry() {
   }

   public record Pumpkin(double bottom, double alpha) {
   }

   public record Snapshot(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int inner, int outer) {
   }

   public record Soul(Vec3d origin, double yaw, HalloweenShockwaveGeometry.Pumpkin pumpkin, List<HalloweenShockwaveGeometry.Snapshot> wave) {
      public static final HalloweenShockwaveGeometry.Soul EMPTY = new HalloweenShockwaveGeometry.Soul(Vec3d.ZERO, 0.0, null, List.of());

      public int vertices() {
         return this.wave.size() * 4;
      }
   }
}
