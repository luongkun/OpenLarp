package com.larpclient.module;

import java.util.List;
import java.util.Set;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoArmor extends Module {
   private int intValue = 0;
   private final BooleanSetting diamond = new BooleanSetting("Diamond", "Equip diamond armor upgrades", true);
   private final BooleanSetting netherite = new BooleanSetting("Netherite", "Equip netherite armor upgrades", true);
   private final BooleanSetting gold = new BooleanSetting("Gold", "Equip gold armor upgrades", true);
   private final BooleanSetting iron = new BooleanSetting("Iron", "Equip iron armor upgrades", true);
   private static final Set<Item> ITEM_SET = Set.of(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
   private static final Set<Item> ITEM_SET2 = Set.of(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS);
   private static final Set<Item> ITEM_SET3 = Set.of(Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);
   private static final Set<Item> ITEM_SET4 = Set.of(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
   private static final Set<Item> ITEM_SET5 = Set.of(
      Items.CHAINMAIL_HELMET,
      Items.CHAINMAIL_CHESTPLATE,
      Items.CHAINMAIL_LEGGINGS,
      Items.CHAINMAIL_BOOTS,
      Items.COPPER_HELMET,
      Items.COPPER_CHESTPLATE,
      Items.COPPER_LEGGINGS,
      Items.COPPER_BOOTS,
      Items.TURTLE_HELMET
   );

   public AutoArmor() {
      super("AutoArmor", "Automatically equip better allowed armor", Category.PLAYER, -1);
      this.addSetting(this.diamond);
      this.addSetting(this.netherite);
      this.addSetting(this.gold);
      this.addSetting(this.iron);
   }

   public List<Setting<?>> materialSettings() {
      return List.of(this.diamond, this.netherite, this.gold, this.iron);
   }

   public boolean isAllowed(ItemStack stack, EquipmentSlot equipmentSlot) {
      if (!fitsSlot(stack, equipmentSlot)) {
         return false;
      } else {
         Item item2 = stack.getItem();
         if (ITEM_SET.contains(item2)) {
            return this.diamond.getValue();
         } else if (ITEM_SET2.contains(item2)) {
            return this.netherite.getValue();
         } else if (ITEM_SET3.contains(item2)) {
            return this.gold.getValue();
         } else {
            return ITEM_SET4.contains(item2) ? this.iron.getValue() : ITEM_SET5.contains(item2);
         }
      }
   }

   @Override
   public void onDisable() {
      this.intValue = 0;
   }

   @Override
   public void onTick() {
      if (this.isInGame() && mc.currentScreen == null) {
         if (this.intValue > 0) {
            this.intValue--;
         } else {
            for (EquipmentSlot equipmentSlot2 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
               int i = this.slotIndex(equipmentSlot2);
               ItemStack stack2 = mc.player.getEquippedStack(equipmentSlot2);
               int i2 = armorScore(stack2, equipmentSlot2);
               int i3 = -1;
               int i4 = i2;

               for (int i5 = 0; i5 < 36; i5++) {
                  ItemStack stack3 = mc.player.getInventory().getStack(i5);
                  if (this.isAllowed(stack3, equipmentSlot2)) {
                     int i6 = armorScore(stack3, equipmentSlot2);
                     if (i6 > i4) {
                        i4 = i6;
                        i3 = i5;
                     }
                  }
               }

               if (i3 != -1) {
                  int i7 = mc.player.currentScreenHandler.syncId;
                  int i8 = i3 < 9 ? i3 + 36 : i3;
                  mc.interactionManager.clickSlot(i7, i8, 0, SlotActionType.PICKUP, mc.player);
                  mc.interactionManager.clickSlot(i7, i, 0, SlotActionType.PICKUP, mc.player);
                  if (!stack2.isEmpty()) {
                     mc.interactionManager.clickSlot(i7, i8, 0, SlotActionType.PICKUP, mc.player);
                  }

                  this.intValue = 3;
                  return;
               }
            }
         }
      }
   }

   private static boolean fitsSlot(ItemStack stack4, EquipmentSlot equipmentSlot3) {
      if (stack4.isEmpty()) {
         return false;
      } else {
         Item item3 = stack4.getItem();
         if (!ITEM_SET.contains(item3) && !ITEM_SET2.contains(item3) && !ITEM_SET3.contains(item3) && !ITEM_SET4.contains(item3) && !ITEM_SET5.contains(item3)) {
            return false;
         } else {
            EquippableComponent equippableComponent = stack4.get(DataComponentTypes.EQUIPPABLE);
            return equippableComponent != null && equippableComponent.slot() == equipmentSlot3;
         }
      }
   }

   private static int armorScore(ItemStack stack5, EquipmentSlot equipmentSlot4) {
      if (!stack5.isEmpty() && fitsSlot(stack5, equipmentSlot4)) {
         double[] ds = new double[]{0.0};
         stack5.applyAttributeModifiers(equipmentSlot4, (arg, arg2) -> {
            if (arg.matches(EntityAttributes.ARMOR) && arg2.operation() == Operation.ADD_VALUE) {
               ds[0] += arg2.value();
            }
         });
         return (int)Math.round(ds[0]);
      } else {
         return -1;
      }
   }

   private int slotIndex(EquipmentSlot equipmentSlot5) {
      return switch (equipmentSlot5) {
         case HEAD -> 5;
         case CHEST -> 6;
         case LEGS -> 7;
         case FEET -> 8;
         default -> -1;
      };
   }
}
