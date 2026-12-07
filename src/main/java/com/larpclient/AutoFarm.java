package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.NumberSetting;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class AutoFarm extends AutomationModule {
   private final BooleanSetting legit = this.bool("Legit", "Look at reachable crops and harvest through the real crosshair", false);
   private final NumberSetting range = this.number("Range", "Harvest radius measured from your eyes", 4.0, 1.0, 6.0, 1.0);

   public AutoFarm() {
      super("Auto Farm", "Harvest mature crops around you while walking through a farm");
   }

   private boolean isMatureCrop(BlockPos pos) {
      if (!mc.world.isChunkLoaded(pos)) {
         return false;
      } else {
         BlockState state = mc.world.getBlockState(pos);
         return state.getBlock() instanceof CropBlock cropBlock && cropBlock.isMature(state);
      }
   }

   @Override
   public void onTick() {
      if (!this.canAct()) {
         MiningProgress.stop(this);
      } else {
         double d = Math.min(this.range.getValue(), mc.player.getBlockInteractionRange());
         int i = (int)Math.ceil(d);
         BlockPos pos2 = mc.player.getBlockPos();
         BlockPos pos3 = null;
         double d2 = d * d;

         for (BlockPos pos4 : BlockPos.iterate(pos2.add(-i, -i, -i), pos2.add(i, i, i))) {
            if (this.isMatureCrop(pos4)) {
               double d3 = mc.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos4));
               if (!(d3 >= d2) && (!this.legit.getValue() || MiningProgress.rayHitAny(pos4, d) != null)) {
                  pos3 = pos4.toImmutable();
                  d2 = d3;
               }
            }
         }

         if (pos3 == null) {
            MiningProgress.stop(this);
            this.setState("No mature crops in reach");
         } else {
            BlockPos pos5 = pos3;
            MiningProgress.mine(this, pos5, d, this.legit.getValue(), 35.0F, false, () -> this.isMatureCrop(pos5));
         }
      }
   }
}
