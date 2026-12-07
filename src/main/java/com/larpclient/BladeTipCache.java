package com.larpclient;

import java.util.Objects;
import net.minecraft.item.ItemStack;

public final class BladeTipCache {
   private ItemStack x;
   private BladeAxis.Segment segment;
   private Object lock;

   public void clear() {
      this.x = null;
      this.segment = null;
      this.lock = null;
   }

   public Object cached(ItemStack stack, BladeAxis.Segment segment2) {
      if (this.x == null || !ItemStack.areItemsAndComponentsEqual(this.x, stack) || !Objects.equals(this.segment, segment2)) {
         this.x = stack.copy();
         this.segment = segment2;
         this.lock = new Object();
      }

      return this.lock;
   }
}
