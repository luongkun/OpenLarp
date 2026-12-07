package com.larpclient;

import java.util.Objects;
import net.minecraft.util.math.BlockPos;

public final class TrapPlacementState {
   private BlockPos blockPos;
   private Object lock;
   private Object z;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private boolean y;

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public void reset() {
      this.blockPos = null;
      this.lock = this.z = null;
      this.y = false;
   }

   public void setTarget(BlockPos pos, Object obj, Object obj2, int i) {
      if (!Objects.equals(this.blockPos, pos) || this.lock != obj || this.z != obj2 || i - this.intValue2 != 1) {
         this.blockPos = pos == null ? null : pos.toImmutable();
         this.lock = obj;
         this.z = obj2;
         this.intValue = i;
         this.y = false;
      }

      this.intValue2 = i;
   }

   public boolean shouldPlace(int i2, int i3, boolean flag) {
      if (this.blockPos == null || i2 < this.intValue) {
         return false;
      } else if (!flag) {
         this.y = false;
         return false;
      } else {
         if (!this.y) {
            this.y = true;
            this.intValue3 = i2;
         }

         return i2 - this.intValue >= Math.max(2, i3) && i2 - this.intValue3 >= 1;
      }
   }
}
