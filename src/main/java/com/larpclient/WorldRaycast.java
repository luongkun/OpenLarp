package com.larpclient;

import net.minecraft.block.ShapeContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class WorldRaycast {
   public static WorldRaycast.Hit cast(ClientWorld world2, Vec3d vec, Vec3d vec2) {
      if (world2 != null
         && !(vec.squaredDistanceTo(vec2) > 64.0)
         && world2.isChunkLoaded(BlockPos.ofFloored(vec))
         && world2.isChunkLoaded(BlockPos.ofFloored(vec2))) {
         BlockHitResult blockHitResult = world2.raycast(new RaycastContext(vec, vec2, ShapeType.COLLIDER, FluidHandling.NONE, ShapeContext.absent()));
         if (blockHitResult.getType() == Type.BLOCK && !blockHitResult.isInsideBlock()) {
            Direction direction = blockHitResult.getSide();
            return new WorldRaycast.Hit(blockHitResult.getPos(), new Vec3d(direction.getOffsetX(), direction.getOffsetY(), direction.getOffsetZ()));
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private WorldRaycast() {
   }

   @FunctionalInterface
   public interface Caster {
      WorldRaycast.Hit cast(Vec3d var1, Vec3d var2);
   }

   public record Hit(Vec3d point, Vec3d normal) {
   }
}
