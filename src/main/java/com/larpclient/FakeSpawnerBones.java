package com.larpclient;

import net.minecraft.item.ItemStack;

public final class FakeSpawnerBones {
   private FakeSpawnerBones() {
   }

   public static boolean isWithdrawn(ItemStack stack) {
      return stack != null && ((Object) stack) instanceof FakeSpawnerBones.BoneFlagAccess boneFlagAccess && boneFlagAccess.fakeSpawner$isWithdrawnBone();
   }

   public static void setWithdrawn(ItemStack stack2, boolean flag) {
      if (stack2 != null && !stack2.isEmpty() && ((Object) stack2) instanceof FakeSpawnerBones.BoneFlagAccess boneFlagAccess2) {
         boneFlagAccess2.fakeSpawner$setWithdrawnBone(flag);
      }
   }

   public interface BoneFlagAccess {
      boolean fakeSpawner$isWithdrawnBone();

      void fakeSpawner$setWithdrawnBone(boolean var1);
   }
}
