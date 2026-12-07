package com.larpclient.module;

import com.larpclient.ClientLog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;

public final class CrystalOptimizer extends Module {
   private static CrystalOptimizer crystalOptimizer;
   private String x = "Ready";
   private boolean flag;

   public CrystalOptimizer() {
      super("Crystal Optimizer", "Crystals you break disappear at once client-side for faster placement", Category.COMBAT, -1);
      crystalOptimizer = this;
   }

   public static boolean isDamaging(double d, int i) {
      return d > 0.0 || i > 0;
   }

   public static void onAttack(PlayerEntity player2, Entity entity2) {
      if (crystalOptimizer != null && crystalOptimizer.isEnabled()) {
         CrystalOptimizer crystalOptimizer2 = crystalOptimizer;
         if (crystalOptimizer2 != null && crystalOptimizer2.isRuntimeActive() && entity2 instanceof EndCrystalEntity endCrystalEntity) {
            MinecraftClient client2 = getMc();
            if (player2 == client2.player
               && client2.world != null
               && client2.interactionManager != null
               && !client2.interactionManager.isFlyingLocked()
               && endCrystalEntity.getEntityWorld() == client2.world
               && !endCrystalEntity.isRemoved()
               && !endCrystalEntity.isInvulnerable()) {
               ItemStack stack = player2.getWeaponStack();
               int i2 = client2.world
                  .getRegistryManager()
                  .getOrThrow(RegistryKeys.ENCHANTMENT)
                  .getOptional(Enchantments.SHARPNESS)
                  .map(arg -> EnchantmentHelper.getLevel(arg, stack))
                  .orElse(0);
               if (!isDamaging(player2.getAttributeValue(EntityAttributes.ATTACK_DAMAGE), i2)) {
                  crystalOptimizer2.x = "Your hit deals no damage";
               } else {
                  client2.world.removeEntity(endCrystalEntity.getId(), RemovalReason.KILLED);
                  crystalOptimizer2.x = "Ready";
                  if (!crystalOptimizer2.flag) {
                     ClientLog.debug("CrystalOptimizer", "First crystal {} removed locally after the attack packet", endCrystalEntity.getId());
                     crystalOptimizer2.flag = true;
                  }
               }
            }
         }
      }
   }

   @Override
   public String getStatus() {
      return this.isEnabled() ? this.x : "";
   }

   @Override
   public void onEnable() {
      this.x = "Ready";
      this.flag = false;
      ClientLog.info("CrystalOptimizer", "Enabled; crystals you break are removed client-side after the native attack");
   }
}
