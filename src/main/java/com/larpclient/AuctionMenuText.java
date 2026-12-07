package com.larpclient;

import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public final class AuctionMenuText {
   private AuctionMenuText() {
   }

   public static ItemStack displayStack(ItemStack stack) {
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      return fakeSpawnerController.isHoldingSpawner(stack) ? ItemStack.EMPTY : fakeSpawnerController.decorateStack(stack);
   }

   public static boolean isAuctionScreen() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      return client2 != null && client2.currentScreen != null && client2.currentScreen.getTitle().getString().toLowerCase(Locale.ROOT).contains("auction");
   }

   public static boolean isRealPurchase(ItemStack stack2) {
      if (Sha256Digest.isRealPurchase(stack2)) {
         return true;
      } else if (!isAuctionScreen()) {
         return false;
      } else {
         ClientPlayerEntity player2 = MinecraftClient.getInstance().player;
         if (player2 == null) {
            return false;
         } else {
            for (Slot slot2 : player2.currentScreenHandler.slots) {
               if (slot2.inventory == player2.getInventory()) {
                  break;
               }

               if (slot2.getStack() == stack2) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public static boolean isSellSlot(ItemStack stack3) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (FakeSpawnerController.getInstance().isActive()
         && client3.currentScreen != null
         && client3.currentScreen.getTitle().getString().toLowerCase(Locale.ROOT).contains("sell")) {
         LoreComponent loreComponent = stack3.get(DataComponentTypes.LORE);
         return loreComponent != null && loreComponent.lines().stream().anyMatch(arg -> arg.getString().toUpperCase(Locale.ROOT).contains("CLICK TO SELL ITEMS"));
      } else {
         return false;
      }
   }

   public static long inventoryWorth() {
      ClientPlayerEntity player3 = MinecraftClient.getInstance().player;
      return player3 == null
         ? 0L
         : player3.currentScreenHandler
            .slots
            .stream()
            .filter(arg2 -> arg2.inventory != player3.getInventory())
            .mapToLong(arg3 -> FakeSpawnerController.getInstance().worthOf(arg3.getStack()))
            .sum();
   }

   public static String formatPrice(long l) {
      if (l >= 1000000000L) {
         return formatCompact(l / 1.0E9) + "B";
      } else if (l >= 1000000L) {
         return formatCompact(l / 1000000.0) + "M";
      } else {
         return l >= 1000L ? formatCompact(l / 1000.0) + "K" : Long.toString(l);
      }
   }

   private static String formatCompact(double d) {
      return String.format(Locale.ROOT, "%.1f", d).replaceAll("\\.0$", "");
   }
}
