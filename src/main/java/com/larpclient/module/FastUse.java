package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.InteractionCoordinator;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ProjectileItem;

public final class FastUse extends Module {
   public static final int INT_VALUE = 4;
   private static FastUse fastUse;
   private final NumberSetting x = this.addSetting(new NumberSetting("Use Interval", "Ticks between uses while Use is held. Vanilla is 4", 1.0, 1.0, 4.0, 1.0));
   private final BooleanSetting blocks = this.addSetting(new BooleanSetting("Blocks", "Place blocks faster", true));
   private final BooleanSetting projectiles = this.addSetting(
      new BooleanSetting("Projectiles", "Throw experience bottles, pearls, snowballs, eggs, potions, wind charges and fireworks faster", true)
   );
   private final BooleanSetting z = this.addSetting(new BooleanSetting("Other Items", "Use every other item faster", true));

   public FastUse() {
      super("Fast Use", "Remove the delay between item uses", Category.PLAYER, -1);
      fastUse = this;
   }

   public static int clampDelay(int i) {
      return Math.clamp((long)i, 1, 4);
   }

   public static boolean isFastUsable(ItemStack stack, boolean flag, boolean flag2, boolean flag3) {
      if (stack != null && !stack.isEmpty()) {
         Item item2 = stack.getItem();
         if (item2 instanceof BlockItem) {
            return flag;
         } else {
            return !(item2 instanceof ProjectileItem) && !(item2 instanceof EnderPearlItem) ? flag3 : flag2;
         }
      } else {
         return false;
      }
   }

   public static int useDelay(int i2) {
      if (fastUse != null && fastUse.isEnabled()) {
         FastUse fastUse2 = fastUse;
         if (fastUse2 != null && fastUse2.isRuntimeActive() && !InteractionCoordinator.isBusy()) {
            ClientPlayerEntity player2 = getMc().player;
            if (player2 == null) {
               return i2;
            } else {
               boolean flag4 = fastUse2.blocks.getValue();
               boolean flag5 = fastUse2.projectiles.getValue();
               boolean flag6 = fastUse2.z.getValue();
               return !isFastUsable(player2.getMainHandStack(), flag4, flag5, flag6) && !isFastUsable(player2.getOffHandStack(), flag4, flag5, flag6)
                  ? i2
                  : Math.min(i2, clampDelay(fastUse2.x.getValue().intValue()));
            }
         } else {
            return i2;
         }
      } else {
         return i2;
      }
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onEnable() {
      ClientLog.debug(
         "FastUse",
         "Enabled; use interval {} ticks (blocks {}, projectiles {}, other items {})",
         this.x.getValue().intValue(),
         this.blocks.getValue(),
         this.projectiles.getValue(),
         this.z.getValue()
      );
   }

   @Override
   public String getStatus() {
      int i3 = clampDelay(this.x.getValue().intValue());
      return i3 == 1 ? "Every tick" : i3 + " ticks";
   }
}
