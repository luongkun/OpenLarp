package com.larpclient;

import com.larpclient.module.SelfVisuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class SelfCometsRenderer {
   private static final CometOrbitTrail COMET_ORBIT_TRAIL = new CometOrbitTrail();
   private static final RibbonCapacity.State2[] STATE2S = new RibbonCapacity.State2[3];
   private static final Vec3d[] VEC3DS = new Vec3d[3];
   private static Object lock;
   private static Object lock2;
   private static Vec3d vec3d;
   private static Vec3d vec3d2;
   private static double doubleValue;
   private static double doubleValue2;
   private static double doubleValue3;
   private static double doubleValue4;
   private static double z;
   private static double doubleValue5;
   private static int intValue;
   private static int intValue2;
   private static boolean flag;
   private static boolean flag2;

   public static void clear() {
      COMET_ORBIT_TRAIL.clear();
      lock2 = null;
      lock = null;
      vec3d2 = null;
      vec3d = null;
      flag = false;
   }

   public static void tick(float f) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      SelfVisuals selfVisuals = SelfVisuals.getSelfVisuals();
      ClientPlayerEntity player2 = client2.player;
      if (selfVisuals != null && selfVisuals.isActive() && selfVisuals.z.is("Comets") && player2 != null && player2.isAlive() && !player2.isInvisible() && !player2.isSpectator()) {
         Vec3d vec = player2.getEntityPos();
         int i = lock != player2 || lock2 != client2.world || vec3d != null && vec3d.squaredDistanceTo(vec) > 64.0 ? 1 : 0;
         if (i != 0) {
            clear();
         }

         lock = player2;
         lock2 = client2.world;
         vec3d = vec;
         vec3d2 = player2.getLerpedPos(f).squaredDistanceTo(vec) > 64.0 ? vec : player2.getLerpedPos(f);
         doubleValue2 = player2.getHeight();
         doubleValue3 = CometOrbitTrail.min(selfVisuals.cometSize.getValue(), doubleValue2);
         doubleValue4 = selfVisuals.trailLength.getValue();
         z = selfVisuals.glowIntensity.getValue();
         flag2 = selfVisuals.cometBloom.getValue();
         intValue = selfVisuals.themeColors.getValue() ? GuiTheme.intValue : selfVisuals.cometColor.getValue();
         intValue2 = selfVisuals.themeColors.getValue() ? GuiTheme.intValue2 : selfVisuals.tailColor.getValue();
         doubleValue = RenderClock.getTime();
         double d = Math.max(selfVisuals.orbitRadius.getValue(), player2.getWidth() * 0.71 + doubleValue3);
         COMET_ORBIT_TRAIL.advance(doubleValue, selfVisuals.orbitSpeed.getValue(), d, doubleValue4);
         doubleValue5 = COMET_ORBIT_TRAIL.phase(doubleValue);
         Vec3d vec2 = client2.gameRenderer.getCamera().getCameraPos();

         for (int i2 = 0; i2 < 3; i2++) {
            RibbonCapacity.State2 state2 = STATE2S[i2];
            state2.clear();
            Vec3d vec3 = VEC3DS[i2] = CometOrbitTrail.toWorld(COMET_ORBIT_TRAIL.headPosition(i2), vec3d2, doubleValue2, doubleValue3);

            for (int i3 = 0; i3 <= COMET_ORBIT_TRAIL.getLength(); i3++) {
               Vec3d vec4 = i3 == COMET_ORBIT_TRAIL.getLength()
                  ? vec3
                  : CometOrbitTrail.toWorld(COMET_ORBIT_TRAIL.trailPoint(i2, i3), vec3d2, doubleValue2, doubleValue3);
               double d2 = i3 == COMET_ORBIT_TRAIL.getLength()
                  ? 1.0
                  : Math.clamp(1.0 - (doubleValue - COMET_ORBIT_TRAIL.timeAt(i3)) / doubleValue4, 0.0, 1.0);
               state2.add(
                  vec4, doubleValue3 * 1.4 * d2 * d2, ColorMath.fade(ColorMath.lerpColor(intValue2, intValue, d2), d2 * d2 * z * doubleValue5)
               );
            }

            state2.shade();
            state2.addPoint(vec2);
         }

         flag = true;
      } else {
         clear();
      }
   }

   public static boolean isActive() {
      return flag && flag2;
   }

   public static void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag3) {
      if (flag && (!flag3 || flag2)) {
         effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);

         for (int i4 = 0; i4 < 3; i4++) {
            Vec3d vec5 = VEC3DS[i4];
            effectGeometryRenderer.particleColored(STATE2S[i4], true);
            effectGeometryRenderer.spriteShaped(
               vec5.x,
               vec5.y,
               vec5.z,
               doubleValue3 * 2.2,
               0.0,
               ColorMath.fade(intValue, 0.35 * z * doubleValue5),
               ParticleEmitterEngine.Shape.Glow,
               0.0,
               0.0,
               0.0
            );
            effectGeometryRenderer.spriteShaped(
               vec5.x, vec5.y, vec5.z, doubleValue3, 0.0, ColorMath.fade(intValue, 0.9 * doubleValue5), ParticleEmitterEngine.Shape.Circle, 0.0, 0.0, 0.0
            );
            effectGeometryRenderer.spriteShaped(
               vec5.x,
               vec5.y,
               vec5.z,
               doubleValue3 * 0.55,
               0.0,
               ColorMath.fade(ColorMath.lerpColor(intValue, intValue & 0xFF000000 | 16777215, 0.8), doubleValue5),
               ParticleEmitterEngine.Shape.Glow,
               0.0,
               0.0,
               0.0
            );
         }

         effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
      }
   }

   private SelfCometsRenderer() {
   }

   static {
      for (int i5 = 0; i5 < STATE2S.length; i5++) {
         STATE2S[i5] = new RibbonCapacity.State2(257);
      }
   }
}
