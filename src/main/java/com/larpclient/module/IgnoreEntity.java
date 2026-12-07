package com.larpclient.module;

import com.larpclient.ClientLog;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class IgnoreEntity extends Module {
   private static IgnoreEntity ignoreEntity;

   public IgnoreEntity() {
      super("IgnoreEntity", "Place blocks, crystals and fluids through entities", Category.COMBAT, -1);
      ignoreEntity = this;
   }

   public static boolean isIgnored(Entity entity2) {
      if (ignoreEntity != null && ignoreEntity.isEnabled()) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         return ignoreEntity != null
            && ignoreEntity.isRuntimeActive()
            && entity2 != null
            && client2.player != null
            && client2.world != null
            && client2.options.useKey.isPressed()
            && (isPlaceable(client2.player.getMainHandStack()) || isPlaceable(client2.player.getOffHandStack()));
      } else {
         return false;
      }
   }

   private static boolean isPlaceable(ItemStack stack) {
      return !stack.isEmpty()
         && (stack.getItem() instanceof BlockItem || stack.isOf(Items.END_CRYSTAL) || stack.isOf(Items.WATER_BUCKET) || stack.isOf(Items.LAVA_BUCKET));
   }

   @Override
   public void onEnable() {
      ClientLog.debug("IgnoreEntity", "Placement entity pick filter active");
   }

   @Override
   public void onDisable() {
      ClientLog.debug("IgnoreEntity", "Placement entity pick filter released");
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }
}
