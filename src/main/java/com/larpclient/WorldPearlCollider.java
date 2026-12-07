package com.larpclient;

import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class WorldPearlCollider implements PearlTrajectory.Collider {
   private final World world;
   private final Entity entity;

   public WorldPearlCollider(World world2, Entity entity2) {
      this.world = world2;
      this.entity = entity2;
   }

   @Override
   public double clip(Vec3d vec, Vec3d vec2) {
      double d = vec.distanceTo(vec2);
      if (d < 1.0E-7) {
         return 1.0;
      } else {
         BlockHitResult blockHitResult = this.world.raycast(new RaycastContext(vec, vec2, ShapeType.COLLIDER, FluidHandling.NONE, this.entity));
         double d2 = blockHitResult.getType() == Type.MISS ? 1.0 : vec.distanceTo(blockHitResult.getPos()) / d;

         for (Entity entity3 : this.world
            .getOtherEntities(
               this.entity, new Box(vec, vec2).expand(1.0), arg -> arg.canBeHitByProjectile() && !(arg instanceof ProjectileEntity) && !arg.isSpectator()
            )) {
            Optional optional = entity3.getBoundingBox().expand(0.3).raycast(vec, vec2);
            if (optional.isPresent()) {
               d2 = Math.min(d2, vec.distanceTo((Vec3d)optional.get()) / d);
            }
         }

         return d2;
      }
   }

   @Override
   public boolean water(Vec3d vec3) {
      return this.world.getFluidState(BlockPos.ofFloored(vec3)).isIn(FluidTags.WATER);
   }
}
