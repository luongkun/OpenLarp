package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class AnchorDamage {
   public static final double DOUBLE_VALUE = 5.0;

   public static float damageWithArmor(LivingEntity living, BlockPos pos, BlockPos pos2) {
      return living instanceof PlayerEntity player2 && player2.getAbilities().invulnerable ? 0.0F : damageAtDistance(living, pos, rawDamage(living, pos, pos2));
   }

   public static float damageAtDistance(LivingEntity living2, BlockPos pos3, float f) {
      if (living2 instanceof PlayerEntity player3 && player3.getAbilities().invulnerable) {
         return 0.0F;
      } else {
         double d = living2.getEntityPos().distanceTo(Vec3d.ofCenter(pos3));
         return d > 10.0 ? 0.0F : ExplosionDamage.applyArmor(living2, ExplosionDamage.rawDamage(d, f, 5.0));
      }
   }

   public static float rawDamage(LivingEntity living3, BlockPos pos4, BlockPos pos5) {
      Vec3d vec = Vec3d.ofCenter(pos4);
      if (living3.getEntityPos().distanceTo(vec) > 10.0) {
         return 0.0F;
      } else {
         World world2 = living3.getEntityWorld();
         return exposureFraction(
            vec,
            living3.getBoundingBox(),
            pos4,
            pos5,
            (arg, arg2) -> world2.raycast(new RaycastContext(arg, arg2, ShapeType.COLLIDER, FluidHandling.NONE, living3))
         );
      }
   }

   public static List<BlockPos> candidateSpots(BlockPos pos6, Vec3d vec2) {
      Vec3d vec3 = vec2.subtract(Vec3d.ofCenter(pos6));
      ArrayList list = new ArrayList(26);

      for (int i = -1; i <= 1; i++) {
         for (int i2 = -1; i2 <= 1; i2++) {
            for (int i3 = -1; i3 <= 1; i3++) {
               if ((i != 0 || i2 != 0 || i3 != 0) && i * vec3.x + i2 * vec3.y + i3 * vec3.z > 0.0) {
                  list.add(pos6.add(i, i2, i3));
               }
            }
         }
      }

      return list;
   }

   public static float exposureFraction(Vec3d vec4, Box box, BlockPos pos7, BlockPos pos8, BiFunction<Vec3d, Vec3d, BlockHitResult> fn) {
      double d2 = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
      double d3 = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
      double d4 = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
      if (!(d2 < 0.0) && !(d3 < 0.0) && !(d4 < 0.0)) {
         double d5 = (1.0 - Math.floor(1.0 / d2) * d2) / 2.0;
         double d6 = (1.0 - Math.floor(1.0 / d4) * d4) / 2.0;
         Box box2 = pos8 == null ? null : new Box(pos8);
         int i4 = 0;
         int i5 = 0;

         for (double d7 = 0.0; d7 <= 1.0; d7 += d2) {
            for (double d8 = 0.0; d8 <= 1.0; d8 += d3) {
               for (double d9 = 0.0; d9 <= 1.0; d9 += d4) {
                  Vec3d vec5 = new Vec3d(
                     MathHelper.lerp(d7, box.minX, box.maxX) + d5,
                     MathHelper.lerp(d8, box.minY, box.maxY),
                     MathHelper.lerp(d9, box.minZ, box.maxZ) + d6
                  );
                  BlockHitResult blockHitResult = fn.apply(vec5, vec4);
                  int i6 = blockHitResult.getType() == Type.MISS ? 1 : 0;
                  if ((i6 != 0 || blockHitResult.getBlockPos().equals(pos7))
                     && (box2 == null || !box2.contains(vec5) && box2.raycast(vec5, i6 != 0 ? vec4 : blockHitResult.getPos()).isEmpty())) {
                     i4++;
                  }

                  i5++;
               }
            }
         }

         return (float)i4 / i5;
      } else {
         return 0.0F;
      }
   }

   private AnchorDamage() {
   }
}
