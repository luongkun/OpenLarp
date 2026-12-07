package com.larpclient.module;

import com.larpclient.ActionOwnership;
import com.larpclient.ColorMath;
import com.larpclient.GuiTheme;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

public final class MaceFallIndicator {
   private static final int INT_VALUE = 64;
   private static final float FLOAT_VALUE = 3.5F;
   private static final double DOUBLE_VALUE = 0.06;
   private static final double DOUBLE_VALUE2 = 0.07;
   private static Object lock;
   private static long longValue = Long.MIN_VALUE;
   private static double z;
   private static double doubleValue = Double.NaN;

   public static void register() {
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register(MaceFallIndicator::render);
   }

   private static void render(WorldRenderContext worldRenderContext) {
      Mace mace = Mace.getMace();
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (mace != null && mace.isRuntimeActive() && client2.player != null && client2.world != null && client2.currentScreen == null && !client2.options.hudHidden) {
         float f = client2.getRenderTickCounter().getTickProgress(false);
         renderFall(mace, client2, f);
         renderTarget(mace, client2.player, f);
      }
   }

   private static void renderFall(Mace mace2, MinecraftClient client3, float f2) {
      ClientPlayerEntity player2 = client3.player;
      long l = client3.world.getTime();
      if (lock != client3.world || longValue != l) {
         lock = client3.world;
         longValue = l;
         z = mace2.fallHeight(player2);
         doubleValue = z > 0.0 ? groundDistance(client3, player2, z) : Double.NaN;
      }

      drawFallMarker(player2, z, doubleValue, f2);
   }

   private static void drawFallMarker(ClientPlayerEntity player3, double d, double d2, float f3) {
      if (!(d <= 0.0) && !Double.isNaN(d2)) {
         Vec3d vec = player3.getLerpedPos(f3);
         double d3 = ActionOwnership.lerpDamage(d, vec.y + player3.getStandingEyeHeight(), d2);
         if (!(d3 <= 0.0)) {
            Vec3d vec2 = new Vec3d(vec.x, d2 + 0.06, vec.z);
            int i = ColorMath.lerpColor(GuiTheme.intValue, -1, 0.3) | 0xFF000000;

            for (int i2 = 0; i2 < 64; i2++) {
               GizmoDrawing.line(ringPoint(vec2, i2, d3), ringPoint(vec2, i2 + 1, d3), i, 3.5F);
            }
         }
      }
   }

   private static double groundDistance(MinecraftClient client4, ClientPlayerEntity player4, double d4) {
      Vec3d vec3 = player4.getEntityPos().add(0.0, 0.05, 0.0);
      Vec3d vec4 = player4.getEyePos().subtract(0.0, 1.8 + d4, 0.0);
      BlockHitResult blockHitResult = client4.world.raycast(new RaycastContext(vec3, vec4, ShapeType.COLLIDER, FluidHandling.NONE, player4));
      return blockHitResult.getType() == Type.BLOCK ? blockHitResult.getPos().y : Double.NaN;
   }

   private static void renderTarget(Mace mace3, ClientPlayerEntity player5, float f4) {
      LivingEntity living = mace3.getLivingEntity();
      if (living != null) {
         drawTargetBox(player5, living, f4);
      }
   }

   private static void drawTargetBox(ClientPlayerEntity player6, LivingEntity living2, float f5) {
      Box box2 = living2.getBoundingBox().offset(living2.getLerpedPos(f5).subtract(living2.getEntityPos()));
      Vec3d vec5 = player6.getCameraPosVec(f5);
      Vec3d vec6 = player6.getRotationVec(f5);
      Vec3d vec7 = vec5.add(vec6.multiply(vec5.distanceTo(box2.getCenter()) + box2.getAverageSideLength()));
      Optional<Vec3d> optional = box2.expand(living2.getTargetingMargin()).raycast(vec5, vec7);
      int i3 = (optional.isPresent() ? ColorMath.lerpColor(GuiTheme.intValue, -8327246, 0.35) : ColorMath.lerpColor(GuiTheme.intValue, -12672, 0.5)) | 0xFF000000;
      GizmoDrawing.box(box2, DrawStyle.stroked(i3, 2.0F)).ignoreOcclusion();
      Vec3d vec8 = optional.orElseGet(() -> projectOnRay(vec5, vec6, box2.getCenter()));
      GizmoDrawing.box(new Box(vec8, vec8).expand(0.07), DrawStyle.filled(i3)).ignoreOcclusion();
   }

   private static Vec3d projectOnRay(Vec3d vec9, Vec3d vec10, Vec3d vec11) {
      return vec9.add(vec10.multiply(Math.max(0.0, vec11.subtract(vec9).dotProduct(vec10))));
   }

   private static Vec3d ringPoint(Vec3d vec12, int i4, double d5) {
      double d6 = (Math.PI * 2) * i4 / 64.0;
      return vec12.add(Math.cos(d6) * d5, 0.0, Math.sin(d6) * d5);
   }

   private MaceFallIndicator() {
   }
}
