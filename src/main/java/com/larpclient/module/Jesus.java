package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.FluidBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.CollisionView;

public final class Jesus extends Module {
   private static Jesus jesus;
   private static final VoxelShape[] VOXEL_SHAPES = getVoxelShapes();
   private long longValue = Long.MIN_VALUE;
   private boolean flag;

   public Jesus() {
      super("Jesus", "Walk on water surfaces; hold sneak to swim normally", Category.MOVEMENT, -1);
      jesus = this;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onEnable() {
      this.longValue = Long.MIN_VALUE;
      this.flag = false;
      ClientLog.debug("Jesus", "Enabled: water surfaces only; sneak and long falls retain normal swimming");
   }

   @Override
   public void onDisable() {
      this.longValue = Long.MIN_VALUE;
      this.flag = false;
      ClientLog.debug("Jesus", "Released water support; native collision restored");
   }

   @Override
   public String getStatus() {
      if (!this.isRuntimeActive()) {
         return "Inactive";
      } else if (!this.canWalk()) {
         return "Paused; native water movement";
      } else {
         return this.longValue != Long.MIN_VALUE && mc.world.getTime() - this.longValue <= 1L ? "Walking on water" : "Approach the water surface from above";
      }
   }

   private boolean canWalk() {
      if (this.isInGame() && InputUtil.canControl()) {
         ClientPlayerEntity player2 = mc.player;
         if (!player2.isSpectator()
            && !player2.hasVehicle()
            && !player2.isGliding()
            && !player2.getAbilities().flying
            && !player2.noClip
            && !player2.isSleeping()
            && !player2.hasBlindnessEffect()
            && !player2.isClimbing()
            && !player2.isInLava()
            && !player2.isSneaking()
            && !mc.options.sneakKey.isPressed()
            && !(player2.fallDistance > 3.0)) {
            Fly fly = Fly.getFly();
            AirStuck airStuck = AirStuck.getAirStuck();
            ElytraMotion elytraMotion = ElytraMotion.getElytraMotion();
            return (fly == null || !fly.isFlying()) && (airStuck == null || !airStuck.isFrozen()) && (elytraMotion == null || !elytraMotion.isActive());
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static VoxelShape waterShape(BlockState state, CollisionView collisionView, BlockPos pos, EntityShapeContext entityShapeContext, VoxelShape voxelShape) {
      Jesus jesus2 = jesus;
      if (jesus2 != null && jesus2.isRuntimeActive()) {
         try {
            if (collisionView == getMc().world
               && entityShapeContext.getEntity() == mc.player
               && state.getBlock() instanceof FluidBlock
               && voxelShape.isEmpty()
               && !entityShapeContext.isDescending()
               && jesus2.canWalk()) {
               FluidState fluidState = state.getFluidState();
               if (fluidState.isIn(FluidTags.WATER) && !collisionView.getFluidState(pos.up()).isIn(FluidTags.WATER)) {
                  float f = fluidState.getHeight(collisionView, pos);
                  if (Float.isFinite(f) && !(f <= 0.0F) && !(f > 1.0F)) {
                     int i = Math.round(f * 9.0F);
                     VoxelShape voxelShape2 = Math.abs(f - i / 9.0F) < 1.0E-6 ? VOXEL_SHAPES[i] : VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, f, 1.0);
                     if (!entityShapeContext.isAbove(voxelShape2, pos, false)) {
                        return voxelShape;
                     } else {
                        jesus2.longValue = mc.world.getTime();
                        if (!jesus2.flag) {
                           jesus2.flag = true;
                           ClientLog.debug("Jesus", "Water support active at native fluid height; no forced motion or extra packets");
                        }

                        return voxelShape2;
                     }
                  } else {
                     return voxelShape;
                  }
               } else {
                  return voxelShape;
               }
            } else {
               return voxelShape;
            }
         } catch (RuntimeException e) {
            ClientLog.error("Jesus", "Water collision query failed; disabling and returning native collision", e);
            jesus2.disable();
            return voxelShape;
         }
      } else {
         return voxelShape;
      }
   }

   private static VoxelShape[] getVoxelShapes() {
      VoxelShape[] voxelShapes = new VoxelShape[10];
      voxelShapes[0] = VoxelShapes.empty();

      for (int i2 = 1; i2 <= 9; i2++) {
         voxelShapes[i2] = VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, i2 / 9.0F, 1.0);
      }

      return voxelShapes;
   }
}
