package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import com.larpclient.InteractionCoordinator;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.Vec3d;

public final class ElytraMotion extends Module {
   private static ElytraMotion elytraMotion;
   private final NumberSetting distance = this.addSetting(new NumberSetting("Distance", "Distance from your eyes to the Kill Aura target", 3.0, 0.1, 6.0, 0.1));
   private final BooleanSetting swapChestplate = this.addSetting(
      new BooleanSetting("Swap Chestplate", "Equip a chestplate while holding near the target", true)
   );
   private final BooleanSetting useFirework = this.addSetting(new BooleanSetting("Use Firework", "Use a hotbar firework when returning to flight", true));
   private final BooleanSetting legit = this.addSetting(new BooleanSetting("Legit", "Retained reference preference; takeoff uses normal client actions", false));
   private ClientPlayerEntity clientPlayerEntity;
   private ClientPlayerEntity clientPlayerEntity2;
   private ClientWorld clientWorld;
   private ClientWorld clientWorld2;
   private int x = -1;
   private ItemStack itemStack = ItemStack.EMPTY;
   private ItemStack itemStack2 = ItemStack.EMPTY;
   private boolean flag;
   private boolean flag2;

   public ElytraMotion() {
      super("ElytraMotion", "Stay near your Kill Aura target with elytra", Category.MOVEMENT, -1);
      elytraMotion = this;
      this.useFirework.visibleWhen(this.swapChestplate::getValue);
      this.legit.visibleWhen(() -> false);
   }

   public static ElytraMotion getElytraMotion() {
      return elytraMotion;
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.CONSTRAINT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   private boolean isNearTarget() {
      LivingEntity living = ElytraHelper.getLivingEntity();
      return living != null && mc.player.getEyePos().distanceTo(living.getEntityPos()) < this.distance.getValue();
   }

   public boolean isActive() {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && this.isReady()
            && InputUtil.canControl()
            && !mc.player.hasVehicle()
            && this.isNearTarget()
            && (this.x >= 0 && this.isInWorld() || mc.player.isGliding())
         : false;
   }

   @Override
   public void onEnable() {
      this.flag = false;
      this.flag2 = false;
      this.reset();
      this.clientPlayerEntity = mc.player;
      this.clientWorld = mc.world;
   }

   private boolean isReady() {
      return this.isInGame() && mc.player == this.clientPlayerEntity && mc.world == this.clientWorld;
   }

   private boolean isInWorld() {
      return this.isInGame() && mc.player == this.clientPlayerEntity2 && mc.world == this.clientWorld2;
   }

   @Override
   public void onDisable() {
      InteractionCoordinator.cancel(this);
      if (this.hasOwnedElytra() && this.isInventoryIdle()) {
         this.restore();
      } else if (this.x >= 0) {
         ClientLog.warn("ElytraMotion", "Cleanup kept current equipment: owned swap no longer verifiable");
      }

      this.flag = false;
      this.flag2 = false;
      this.reset();
      this.clientPlayerEntity = null;
      this.clientWorld = null;
   }

   @Override
   public void onTick() {
      if (!this.isReady()) {
         InteractionCoordinator.cancel(this);
         this.flag = false;
         this.flag2 = false;
         this.reset();
      } else if (InputUtil.canControl()) {
         if (this.x >= 0 && !this.hasOwnedElytra()) {
            this.reset();
            this.flag = false;
            ClientLog.debug("ElytraMotion", "Equipment changed externally; released swap ownership");
         }

         boolean flag3 = this.isActive();
         if (flag3) {
            mc.player.setVelocity(Vec3d.ZERO);
            if (!this.flag) {
               ClientLog.debug("ElytraMotion", "Holding near Aura target");
            }

            this.flag = true;
            if (this.swapChestplate.getValue() && this.x < 0 && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA) && this.canSwap()) {
               InteractionCoordinator.submit(
                  this,
                  this::equipElytra,
                  () -> this.isActive()
                     && this.swapChestplate.getValue()
                     && this.canSwap()
                     && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
               );
            }
         } else {
            if (this.flag) {
               this.flag = false;
               this.flag2 = this.x >= 0;
               ClientLog.debug("ElytraMotion", "Target left hold range; restoring flight");
            }

            if (this.x >= 0 && this.canSwap()) {
               InteractionCoordinator.submit(this, this::restore, () -> !this.isActive() && this.hasOwnedElytra() && this.canSwap());
            } else if (this.flag2 && this.x < 0) {
               if (!this.canEngage()) {
                  this.flag2 = false;
                  return;
               }

               InteractionCoordinator.submit(this, () -> {
                  if (this.canEngage()) {
                     ElytraHelper.startFlying();
                     if (this.useFirework.getValue()) {
                        ElytraHelper.useFirework(() -> {});
                     }

                     this.flag2 = false;
                     ClientLog.debug("ElytraMotion", "Flight restored; firework={}", this.useFirework.getValue());
                  }
               }, this::canEngage);
            }
         }
      }
   }

   private boolean canEngage() {
      AirStuck airStuck = AirStuck.getAirStuck();
      return this.isReady()
         && InputUtil.canControl()
         && InteractionCoordinator.canAct()
         && !mc.player.getAbilities().flying
         && !mc.player.isOnGround()
         && !mc.player.isTouchingWater()
         && !mc.player.isInLava()
         && !mc.player.hasVehicle()
         && !this.isNearTarget()
         && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
         && (airStuck == null || !airStuck.isFrozen());
   }

   private boolean canSwap() {
      return this.isInventoryIdle() && InteractionCoordinator.canAct();
   }

   private boolean isInventoryIdle() {
      return this.isReady()
         && mc.interactionManager != null
         && mc.player.isAlive()
         && !mc.player.isUsingItem()
         && mc.player.currentScreenHandler == mc.player.playerScreenHandler
         && mc.player.playerScreenHandler.getCursorStack().isEmpty();
   }

   private void equipElytra() {
      int i = this.elytraSlot();
      if (i >= 0) {
         ItemStack stack = mc.player.getEquippedStack(EquipmentSlot.CHEST).copy();
         ItemStack stack2 = mc.player.playerScreenHandler.getSlot(i).getStack().copy();
         this.clickSlot(i);
         if (ItemStack.areItemsAndComponentsEqual(mc.player.getEquippedStack(EquipmentSlot.CHEST), stack2)
            && ItemStack.areItemsAndComponentsEqual(mc.player.playerScreenHandler.getSlot(i).getStack(), stack)) {
            this.x = i;
            this.itemStack = stack;
            this.itemStack2 = stack2;
            this.clientPlayerEntity2 = mc.player;
            this.clientWorld2 = mc.world;
            ClientLog.debug("ElytraMotion", "Equipped chestplate from slot {}", i);
         } else {
            ClientLog.warn("ElytraMotion", "Chest swap prediction differed; kept current equipment");
         }
      }
   }

   private int elytraSlot() {
      Item[] items = new Item[]{
         Items.NETHERITE_CHESTPLATE,
         Items.DIAMOND_CHESTPLATE,
         Items.IRON_CHESTPLATE,
         Items.GOLDEN_CHESTPLATE,
         Items.CHAINMAIL_CHESTPLATE,
         Items.LEATHER_CHESTPLATE
      };

      for (int i2 = 9; i2 < 45; i2++) {
         for (Item item2 : items) {
            if (mc.player.playerScreenHandler.getSlot(i2).getStack().isOf(item2)) {
               return i2;
            }
         }
      }

      return -1;
   }

   private boolean hasOwnedElytra() {
      return this.x >= 0
         && this.isInWorld()
         && isSameItem(mc.player.getEquippedStack(EquipmentSlot.CHEST), this.itemStack2)
         && isSameItem(mc.player.playerScreenHandler.getSlot(this.x).getStack(), this.itemStack);
   }

   private static boolean isSameItem(ItemStack stack3, ItemStack stack4) {
      ItemStack stack5 = stack3.copy();
      stack5.setDamage(stack4.getDamage());
      return ItemStack.areEqual(stack5, stack4);
   }

   private void restore() {
      if (this.hasOwnedElytra() && this.isInventoryIdle()) {
         this.clickSlot(this.x);
         if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            ClientLog.debug("ElytraMotion", "Restored owned elytra");
            this.reset();
         } else {
            ClientLog.warn("ElytraMotion", "Elytra restore prediction differed; retaining ownership for retry");
         }
      }
   }

   private void clickSlot(int i3) {
      int i4 = mc.player.playerScreenHandler.syncId;
      mc.interactionManager.clickSlot(i4, i3, 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(i4, 6, 0, SlotActionType.PICKUP, mc.player);
      mc.interactionManager.clickSlot(i4, i3, 0, SlotActionType.PICKUP, mc.player);
   }

   private void reset() {
      this.x = -1;
      this.itemStack = ItemStack.EMPTY;
      this.itemStack2 = ItemStack.EMPTY;
      this.clientPlayerEntity2 = null;
      this.clientWorld2 = null;
   }

   @Override
   public String getStatus() {
      return this.flag ? "Holding" : (this.flag2 ? "Resume" : "");
   }
}
