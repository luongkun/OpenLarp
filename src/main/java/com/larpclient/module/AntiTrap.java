package com.larpclient.module;

import com.larpclient.ClientLog;
import java.util.Set;
import net.minecraft.block.AbstractBannerBlock;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;

public final class AntiTrap extends Module {
   private static AntiTrap x;
   private final BooleanSetting paintings = this.ignoreToggle("Paintings", true);
   private final BooleanSetting itemFrames = this.ignoreToggle("Item Frames", true);
   private final BooleanSetting minecarts = this.ignoreToggle("Minecarts", true);
   private final BooleanSetting fallingBlocks = this.ignoreToggle("Falling Blocks", false);
   private final BooleanSetting armorStands = this.ignoreToggle("Armor Stands", false);
   private final BooleanSetting banners = this.ignoreToggle("Banners", false);
   private final BooleanSetting villagers = this.ignoreToggle("Villagers", false);
   private final BooleanSetting horses = this.ignoreToggle("Horses", false);
   private final BooleanSetting signs = this.ignoreToggle("Signs", false);
   private final BooleanSetting boats = this.ignoreToggle("Boats", false);

   public AntiTrap() {
      super("AntiTrap", "Skip interactions with selected trap objects", Category.COMBAT, -1);
      x = this;
   }

   private BooleanSetting ignoreToggle(String text, boolean flag) {
      return this.addSetting(new BooleanSetting(text, "Ignore " + text.toLowerCase() + " when interacting", flag));
   }

   public static boolean ignoresEntity(Entity entity2) {
      if (x != null && x.isEnabled()) {
         AntiTrap antiTrap = x;
         return antiTrap != null
            && antiTrap.isRuntimeActive()
            && entity2 != null
            && (
               entity2 instanceof PaintingEntity && antiTrap.paintings.getValue()
                  || entity2 instanceof ItemFrameEntity && antiTrap.itemFrames.getValue()
                  || entity2 instanceof AbstractMinecartEntity && antiTrap.minecarts.getValue()
                  || entity2 instanceof FallingBlockEntity && antiTrap.fallingBlocks.getValue()
                  || entity2 instanceof ArmorStandEntity && antiTrap.armorStands.getValue()
                  || entity2 instanceof VillagerEntity && antiTrap.villagers.getValue()
                  || entity2 instanceof AbstractHorseEntity && antiTrap.horses.getValue()
                  || entity2 instanceof AbstractBoatEntity && antiTrap.boats.getValue()
            );
      } else {
         return false;
      }
   }

   public static boolean ignoresBlock(BlockState state) {
      if (x != null && x.isEnabled()) {
         AntiTrap antiTrap2 = x;
         return antiTrap2 != null
            && antiTrap2.isRuntimeActive()
            && state != null
            && (
               state.getBlock() instanceof AbstractBannerBlock && antiTrap2.banners.getValue()
                  || state.getBlock() instanceof AbstractSignBlock && antiTrap2.signs.getValue()
            );
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      ClientLog.debug("AntiTrap", "Interaction trap filters active");
   }

   @Override
   public void onDisable() {
      ClientLog.debug("AntiTrap", "Interaction trap filters released");
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }
}
