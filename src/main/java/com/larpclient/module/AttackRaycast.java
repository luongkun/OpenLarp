package com.larpclient.module;

import com.larpclient.ColorMath;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.GuiTheme;
import com.larpclient.HitboxSilhouette;
import com.larpclient.ParticleEmitterEngine;
import com.larpclient.ParticleStyle;
import com.larpclient.RenderClock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.world.debug.gizmo.VisibilityConfigurable;

public final class AttackRaycast {
   private static Object lock;
   private static int intValue;
   private static long longValue = Long.MIN_VALUE;
   private static Box box;
   private static double doubleValue;
   private static double doubleValue2;
   private static boolean flag;
   private static HitboxSilhouette.Shape shape;
   private static int intValue2;
   private static Vec3d vec3d;

   public static void register() {
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register(AttackRaycast::renderWorld);
   }

   private static void renderWorld(WorldRenderContext worldRenderContext) {
      Aura aura = Aura.getAura();
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (aura != null && aura.isOperational() && client2.player != null && client2.currentScreen == null && !client2.options.hudHidden) {
         float f = client2.getRenderTickCounter().getTickProgress(false);
         if (aura.isActivationHeld()) {
            Vec3d vec = client2.player.getLerpedPos(f).add(0.0, 0.12, 0.0);
            double d = client2.player.getYaw() - aura.getFov() / 2.0;
            int i = Math.max(8, (int)Math.ceil(aura.getFov() / 6.0));

            for (int i2 = 0; i2 < i; i2++) {
               drawLine(
                  aura,
                  rotateOffset(vec, d + aura.getFov() * i2 / i, aura.effectiveReach()),
                  rotateOffset(vec, d + aura.getFov() * (i2 + 1) / i, aura.effectiveReach()),
                  ColorMath.lerpColor(GuiTheme.intValue, -1, 0.3),
                  aura.getIndicatorWidth()
               );
            }

            if (aura.getFov() < 360.0) {
               drawLine(aura, vec, rotateOffset(vec, d, aura.effectiveReach()), ColorMath.lerpColor(GuiTheme.intValue, -1, 0.3), aura.getIndicatorWidth());
               drawLine(
                  aura,
                  vec,
                  rotateOffset(vec, d + aura.getFov(), aura.effectiveReach()),
                  ColorMath.lerpColor(GuiTheme.intValue, -1, 0.3),
                  aura.getIndicatorWidth()
               );
            }
         }
      }
   }

   public static void renderRay() {
      Aura aura2 = Aura.getAura();
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (aura2 != null && aura2.canAttackNow() && client3.world != null && client3.player != null && client3.currentScreen == null && !client3.options.hudHidden) {
         drawHitbox(aura2, client3);
         String text = aura2.rayStatus();
         int i3 = text.equals("Valid attack ray")
            ? ColorMath.lerpColor(GuiTheme.intValue, -8327246, 0.35)
            : (text.equals("Outside reach") ? ColorMath.lerpColor(GuiTheme.intValue, -1277295, 0.55) : ColorMath.lerpColor(GuiTheme.intValue, -12672, 0.5));
         intValue2 = intValue2 == 0 ? i3 : ColorMath.lerpColor(intValue2, i3, 1.0 - Math.exp(-RenderClock.getFrameDelta() * 9.0));
      } else {
         shape = null;
         lock = null;
         intValue2 = 0;
      }
   }

   private static void drawHitbox(Aura aura3, MinecraftClient client4) {
      LivingEntity living = aura3.getLivingEntity();
      Box box2 = living.getBoundingBox();
      double d2 = aura3.effectiveReach();
      double d3 = client4.player.getStandingEyeHeight();
      long l = client4.world.getTime();
      if (shape == null
         || lock != client4.world
         || intValue != living.getId()
         || longValue != l
         || !box2.equals(box)
         || doubleValue != d2
         || doubleValue2 != d3
         || flag != aura3.isZoneFill()) {
         HashMap<Long, List<Box>> map = new HashMap<>();
         double d4 = living.getY();
         ShapeContext shapeContext = ShapeContext.of(client4.player);
         HitboxSilhouette.FootprintSource footprintSource = (arg, arg2) -> {
            int i4 = (int)Math.floor(arg);
            int i6 = (int)Math.floor(arg2);
            long l2 = BlockPos.asLong(i4, 0, i6);
            List list2 = map.computeIfAbsent(l2, arg3 -> {
               ArrayList list = new ArrayList();

               for (int i5 = (int)Math.floor(d4 - 2.5); i5 <= Math.ceil(d4 + 3.1); i5++) {
                  BlockPos pos = new BlockPos(i4, i5, i6);
                  if (client4.world.isChunkLoaded(pos)) {
                     for (Box box3 : client4.world.getBlockState(pos).getCollisionShape(client4.world, pos, shapeContext).getBoundingBoxes()) {
                        list.add(box3.offset(i4, i5, i6));
                     }
                  }
               }

               return list;
            });
            return HitboxSilhouette.footprint(list2, arg, arg2, d4);
         };
         shape = HitboxSilhouette.build(box2, d2, d3, footprintSource, aura3.isZoneFill());
         if (lock != client4.world || intValue != living.getId()) {
            intValue2 = 0;
         }

         lock = client4.world;
         intValue = living.getId();
         longValue = l;
         box = box2;
         doubleValue = d2;
         doubleValue2 = d3;
         flag = aura3.isZoneFill();
      }

      vec3d = box2.getCenter();
   }

   public static boolean isZoneVisible() {
      Aura aura4 = Aura.getAura();
      return shape != null && !shape.outline().isEmpty() && aura4 != null && aura4.isZoneBloom();
   }

   public static void renderZone(EffectGeometryRenderer effectGeometryRenderer, boolean flag2) {
      Aura aura5 = Aura.getAura();
      if (shape != null && aura5 != null && (!flag2 || aura5.isZoneBloom())) {
         double d5 = aura5.getZoneOpacity() * (flag2 ? 0.65 : 1.0);
         double d6 = aura5.getZoneWidth() * 0.035;
         double d7 = aura5.isZoneMotion() ? RenderClock.getTime() : 0.0;
         effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);

         for (HitboxSilhouette.Line line2 : shape.outline()) {
            Vec3d vec2 = line2.from();
            Vec3d vec3 = line2.to();
            int i7 = rayColor(vec2, d7, d5, aura5.isZoneMotion());
            int i8 = rayColor(vec3, d7, d5, aura5.isZoneMotion());
            effectGeometryRenderer.triangleGradient(vec2.x, vec2.y, vec2.z, vec3.x, vec3.y, vec3.z, d6, d6, i7, i8);
         }

         if (aura5.isZoneMotion()) {
            for (int i9 = 0; i9 < 3; i9++) {
               double d18 = d7 * 0.55 + i9 * Math.PI * 2.0 / 3.0;
               double d19 = Math.cos(d18);
               double d20 = Math.sin(d18);
               double d8 = Double.POSITIVE_INFINITY;
               Vec3d vec4 = null;

               for (HitboxSilhouette.Line line3 : shape.outline()) {
                  Vec3d vec5 = line3.from();
                  Vec3d vec6 = line3.to();
                  double d9 = vec5.x - vec3d.x;
                  double d10 = vec5.z - vec3d.z;
                  double d11 = vec6.x - vec5.x;
                  double d12 = vec6.z - vec5.z;
                  double d13 = d11 * d20 - d12 * d19;
                  double d14 = Math.abs(d13) < 1.0E-8 ? 0.5 : Math.clamp((d10 * d19 - d9 * d20) / d13, 0.0, 1.0);
                  Vec3d vec7 = vec5.lerp(vec6, d14);
                  double d15 = vec7.x - vec3d.x;
                  double d16 = vec7.z - vec3d.z;
                  if (!(d15 * d19 + d16 * d20 <= 0.0)) {
                     double d17 = Math.abs(d15 * d20 - d16 * d19);
                     if (d17 < d8) {
                        d8 = d17;
                        vec4 = vec7;
                     }
                  }
               }

               if (vec4 != null && d8 < 0.08) {
                  int i11 = ColorMath.fade(ColorMath.lerpColor(intValue2, -1, 0.65), d5);
                  effectGeometryRenderer.spriteShaped(
                     vec4.x, vec4.y + 0.018, vec4.z, d6 * 1.6, d7 * 0.6, ColorMath.fade(i11, 0.45), ParticleEmitterEngine.Shape.Glow, 0.0, 0.0, 0.0
                  );
                  effectGeometryRenderer.quad(vec4.x, vec4.y + 0.018, vec4.z, d6 * 0.6, d7 * 0.6, i11);
               }
            }
         }

         effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
         if (!flag2) {
            int i10 = ColorMath.fade(intValue2, d5 * 0.065);

            for (HitboxSilhouette.Triangle triangle : shape.fill()) {
               vertex(effectGeometryRenderer, triangle.a(), i10);
               vertex(effectGeometryRenderer, triangle.b(), i10);
               vertex(effectGeometryRenderer, triangle.c(), i10);
               vertex(effectGeometryRenderer, triangle.c(), i10);
            }
         }
      }
   }

   private static void vertex(EffectGeometryRenderer effectGeometryRenderer2, Vec3d vec8, int i12) {
      effectGeometryRenderer2.vertex(vec8.x, vec8.y, vec8.z, i12);
   }

   private static int rayColor(Vec3d vec9, double d21, double d22, boolean flag3) {
      double d23 = Math.atan2(vec9.z - vec3d.z, vec9.x - vec3d.x);
      double d24 = flag3 ? Math.pow(0.5 + 0.5 * Math.cos(d23 * 3.0 - d21 * 1.65), 12.0) : 0.0;
      return ColorMath.fade(ColorMath.lerpColor(intValue2, -1, 0.15 + d24 * 0.55), d22 * (0.65 + d24 * 0.35));
   }

   private static void drawLine(Aura aura6, Vec3d vec10, Vec3d vec11, int i13, float f2) {
      VisibilityConfigurable visibilityConfigurable = GizmoDrawing.line(vec10, vec11, i13 | 0xFF000000, f2);
      if (aura6.isVisibleLines()) {
         visibilityConfigurable.ignoreOcclusion();
      }
   }

   private static Vec3d rotateOffset(Vec3d vec12, double d25, double d26) {
      double d27 = Math.toRadians(d25);
      return vec12.add(-Math.sin(d27) * d26, 0.0, Math.cos(d27) * d26);
   }

   private AttackRaycast() {
   }
}
