package com.larpclient;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public enum SpawnerEntityCatalog {
   SKELETON("Skeleton", EntityType.SKELETON, Items.BONE, Items.ARROW, null),
   IRON_GOLEM("Iron Golem", EntityType.IRON_GOLEM, Items.IRON_INGOT, Items.AIR, "MHF_Golem"),
   PIGLIN("Zombified Piglin", EntityType.ZOMBIFIED_PIGLIN, Items.ROTTEN_FLESH, Items.GOLD_NUGGET, "MHF_PigZombie");

   public final String text;
   public final EntityType<?> entityType;
   public final Item item;
   public final Item item2;
   private final String text2;
   private ProfileComponent profileComponent;

   private SpawnerEntityCatalog(String text3, EntityType<?> entityType2, Item item3, Item item4, String text4) {
      this.text = text3;
      this.entityType = entityType2;
      this.item = item3;
      this.item2 = item4;
      this.text2 = text4;
   }

   public ItemStack getItemStack() {
      ItemStack stack = new ItemStack(this.text2 == null ? Items.SKELETON_SKULL : Items.PLAYER_HEAD);
      if (this.text2 != null) {
         if (this.profileComponent == null) {
            JsonObject json = new JsonObject();
            json.addProperty("name", this.text2);
            this.profileComponent = (ProfileComponent)ProfileComponent.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
         }

         stack.set(DataComponentTypes.PROFILE, this.profileComponent);
         stack.set(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplayComponent.DEFAULT.with(DataComponentTypes.PROFILE, true));
      }

      return stack;
   }

   public static boolean isDropItem(Item item5) {
      for (SpawnerEntityCatalog spawnerEntityCatalog : values()) {
         if (item5 == spawnerEntityCatalog.item || item5 != Items.AIR && item5 == spawnerEntityCatalog.item2) {
            return true;
         }
      }

      return false;
   }
}
