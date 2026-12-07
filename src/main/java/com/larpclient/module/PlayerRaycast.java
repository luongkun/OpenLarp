package com.larpclient.module;

import java.util.Optional;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class PlayerRaycast {
   private PlayerRaycast() {
   }

   public static double distanceToBox(ClientPlayerEntity player2, Box box) {
      Vec3d vec = player2.getEyePos();
      Vec3d vec2 = new Vec3d(
         MathHelper.clamp(vec.x, box.minX, box.maxX), MathHelper.clamp(vec.y, box.minY, box.maxY), MathHelper.clamp(vec.z, box.minZ, box.maxZ)
      );
      return vec2.subtract(vec).length();
   }

   public static boolean isMovementRestricted(ClientPlayerEntity player3) {
      return player3 != null && player3.getEntityWorld() != null
         ? !player3.hasStatusEffect(StatusEffects.LEVITATION)
            && !player3.hasStatusEffect(StatusEffects.BLINDNESS)
            && !player3.isTouchingWater()
            && !player3.isInLava()
            && !player3.getAbilities().flying
            && !player3.isGliding()
            && !player3.isClimbing()
            && !player3.hasVehicle()
         : false;
   }

   public static boolean canCrit(ClientPlayerEntity player4) {
      if (!isMovementRestricted(player4)) {
         return false;
      } else {
         return isUnderCobweb() ? !player4.isOnGround() : player4.fallDistance > 0.0 && !player4.isOnGround();
      }
   }

   public static boolean canHit(ClientPlayerEntity player5, Box box2, float f, float f2, double d, boolean flag) {
      Vec3d vec3 = player5.getEyePos();
      Vec3d vec4 = RotationMath.directionOf(f, f2);
      Vec3d vec5 = vec3.add(vec4.multiply(d + 1.0));
      double d2 = d;
      if (!flag) {
         BlockHitResult blockHitResult = player5.getEntityWorld().raycast(new RaycastContext(vec3, vec5, ShapeType.COLLIDER, FluidHandling.NONE, player5));
         if (blockHitResult.getType() != Type.MISS) {
            d2 = vec3.distanceTo(blockHitResult.getPos());
         }
      }

      Vec3d vec6 = vec3.add(vec4.multiply(d2));
      return box2.raycast(vec3, vec6).isPresent() || box2.contains(vec3);
   }

   public static EntityHitResult raycastEntity(ClientPlayerEntity player6, float f3, float f4, double d3, boolean flag2) {
      if (player6 != null && player6.getEntityWorld() != null && !(d3 <= 0.0)) {
         Vec3d vec7 = player6.getEyePos();
         Vec3d vec8 = RotationMath.directionOf(f3, f4);
         Vec3d vec9 = vec7.add(vec8.multiply(d3));
         double d4 = d3 * d3;
         if (!flag2) {
            BlockHitResult blockHitResult2 = player6.getEntityWorld().raycast(new RaycastContext(vec7, vec9, ShapeType.COLLIDER, FluidHandling.NONE, player6));
            if (blockHitResult2.getType() != Type.MISS) {
               d4 = vec7.squaredDistanceTo(blockHitResult2.getPos());
            }
         }

         Box box3 = player6.getBoundingBox().stretch(vec8.multiply(d3)).expand(1.0);
         return ProjectileUtil.raycast(player6, vec7, vec9, box3, arg -> arg != player6 && arg.canHit() && arg.isAlive() && !arg.isSpectator(), d4);
      } else {
         return null;
      }
   }

   public static boolean hasLineOfSight(Vec3d vec10, double d5, Box box4) {
      ClientPlayerEntity player7 = MinecraftClient.getInstance().player;
      if (player7 == null) {
         return false;
      } else {
         Vec3d vec11 = player7.getEyePos();
         if (box4.contains(vec11)) {
            return true;
         } else {
            Optional optional = box4.raycast(vec11, vec11.add(vec10.multiply(d5)));
            return optional.isPresent();
         }
      }
   }

   public static boolean isBlocking() {
      ClientPlayerEntity player8 = MinecraftClient.getInstance().player;
      if (player8 != null && player8.isUsingItem()) {
         ItemStack stack = player8.getActiveItem();
         if (stack.isEmpty()) {
            return false;
         } else if (stack.contains(DataComponentTypes.FOOD)) {
            return true;
         } else {
            UseAction useAction = stack.getUseAction();
            return useAction == UseAction.EAT || useAction == UseAction.DRINK;
         }
      } else {
         return false;
      }
   }

   public static boolean isUnderCobweb() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.player != null && client2.world != null) {
         BlockPos pos = client2.player.getBlockPos();
         if (!client2.world.getBlockState(pos).isOf(Blocks.COBWEB)
            && !client2.world.getBlockState(pos.up()).isOf(Blocks.COBWEB)
            && !client2.world.getBlockState(BlockPos.ofFloored(client2.player.getX(), client2.player.getY() + 0.5, client2.player.getZ())).isOf(Blocks.COBWEB)
            && !client2.world.getBlockState(BlockPos.ofFloored(client2.player.getX(), client2.player.getY() + 1.2F, client2.player.getZ())).isOf(Blocks.COBWEB)) {
            Box box5 = client2.player.getBoundingBox();

            for (int i = pos.getX() - 2; i <= pos.getX() + 2; i++) {
               for (int i2 = pos.getY() - 1; i2 <= pos.getY() + 4; i2++) {
                  for (int i3 = pos.getZ() - 2; i3 <= pos.getZ() + 2; i3++) {
                     BlockPos pos2 = new BlockPos(i, i2, i3);
                     if (box5.intersects(new Box(pos2)) && client2.world.getBlockState(pos2).isOf(Blocks.COBWEB)) {
                        return true;
                     }
                  }
               }
            }

            return false;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static Vec3d eyePoint(Entity entity2) {
      Vec3d vec12 = MinecraftClient.getInstance().player.getEyePos();
      Box box6 = entity2.getBoundingBox();
      return new Vec3d(
         MathHelper.clamp(vec12.x, box6.minX, box6.maxX), MathHelper.clamp(vec12.y, box6.minY, box6.maxY), MathHelper.clamp(vec12.z, box6.minZ, box6.maxZ)
      );
   }
}
