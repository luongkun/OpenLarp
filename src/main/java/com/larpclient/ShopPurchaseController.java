package com.larpclient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public final class ShopPurchaseController {
   private static final Map<Integer, ItemStack> ITEM_STACK_BY_INTEGER = new LinkedHashMap<>();
   private static final Map<Item, Integer> INTEGER_BY_ITEM = new LinkedHashMap<>();
   private static final Map<Item, Integer> INTEGER_BY_ITEM2 = new LinkedHashMap<>();
   private static Object lock;
   private static Object lock2;
   private static BlockPos blockPos;
   private static ScreenHandler screenHandler;
   private static boolean flag;
   private static boolean flag2;
   private static boolean flag3;
   private static boolean flag4;
   private static boolean flag5;
   private static boolean z;
   private static int intValue;
   private static int y;
   private static int intValue2;
   private static int intValue3;
   private static int intValue4;
   private static int intValue5;
   private static int intValue6 = -1;
   private static int intValue7;
   private static Item item;
   private static boolean flag6;

   public static boolean hasSlot(int i) {
      return ITEM_STACK_BY_INTEGER.containsKey(i);
   }

   public static int purchased(Item item2) {
      int i2 = 0;

      for (ItemStack stack : ITEM_STACK_BY_INTEGER.values()) {
         if (stack.isOf(item2)) {
            i2 += stack.getCount();
         }
      }

      return i2;
   }

   public static ItemStack displayStack(int i3, ItemStack stack2) {
      if (!stack2.isEmpty()) {
         return stack2;
      } else {
         ItemStack stack3 = ITEM_STACK_BY_INTEGER.get(i3);
         if (stack3 == null) {
            return stack2;
         } else {
            int i4 = INTEGER_BY_ITEM2.getOrDefault(stack3.getItem(), 0);

            for (Entry entry : ITEM_STACK_BY_INTEGER.entrySet()) {
               if (((ItemStack)entry.getValue()).isOf(stack3.getItem())) {
                  if ((Integer)entry.getKey() == i3) {
                     int i5 = stack3.getCount() - Math.min(i4, stack3.getCount());
                     return i5 <= 0 ? stack2 : Sha256Digest.markPreview(new ItemStack(stack3.getItem(), i5));
                  }

                  i4 = Math.max(0, i4 - ((ItemStack)entry.getValue()).getCount());
               }
            }

            return stack2;
         }
      }
   }

   public static int shopCount(Item item3, int i6) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (!flag
         && i6 > 0
         && SpawnerEntityCatalog.isDropItem(item3)
         && client2.player != null
         && client2.player.currentScreenHandler == client2.player.playerScreenHandler
         && client2.player.playerScreenHandler.getCursorStack().isEmpty()) {
         if (lock != client2.player || lock2 != client2.world) {
            clear();
         }

         lock = client2.player;
         lock2 = client2.world;

         for (int i7 = 0; i7 < 36; i7++) {
            int i8 = VisualInventory.mapSlot(i7);
            if (i8 >= 0 && !FakeSpawnerController.getInstance().isHiddenIndex(i8) && client2.player.getInventory().getStack(i8).isEmpty()) {
               ItemStack stack4 = ITEM_STACK_BY_INTEGER.get(i8);
               if (stack4 == null || stack4.isOf(item3) && stack4.getCount() < 64) {
                  int i9 = Math.min(i6, 64 - (stack4 == null ? 0 : stack4.getCount()));
                  ITEM_STACK_BY_INTEGER.put(i8, new ItemStack(item3, i9 + (stack4 == null ? 0 : stack4.getCount())));
                  VisualInventory.move(i7, i8);
                  return i9;
               }
            }
         }

         return 0;
      } else {
         return 0;
      }
   }

   public static void abort() {
      begin((BlockPos)null);
   }

   public static void begin(BlockPos pos) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (!ITEM_STACK_BY_INTEGER.isEmpty() && !flag && client3.player != null) {
         if (client3.player.currentScreenHandler == client3.player.playerScreenHandler && client3.player.playerScreenHandler.getCursorStack().isEmpty()) {
            INTEGER_BY_ITEM.clear();
            blockPos = pos == null ? null : pos.toImmutable();

            for (ItemStack stack5 : ITEM_STACK_BY_INTEGER.values()) {
               INTEGER_BY_ITEM.merge(stack5.getItem(), stack5.getCount(), Integer::sum);
            }

            INTEGER_BY_ITEM.replaceAll((arg, arg2) -> AuctionPriceGuard.stackCount(arg2));
            flag2 = true;
            flag = true;
            intValue2 = intValue + 120;
            y = intValue + 100;
            client3.player.networkHandler.sendChatCommand("shop");
         } else {
            commit("Empty your cursor before withdrawing loot.");
         }
      }
   }

   public static boolean interceptMenu(OpenScreenS2CPacket openScreenS2CPacket) {
      MinecraftClient client4 = MinecraftClient.getInstance();
      if (!client4.isOnThread() || !flag2 || client4.player == null) {
         return false;
      } else if (client4.currentScreen == null && client4.player == lock && client4.world == lock2 && intValue <= y) {
         ScreenHandler screenHandler2 = openScreenS2CPacket.getScreenHandlerType().create(openScreenS2CPacket.getSyncId(), client4.player.getInventory());
         if (!(screenHandler2 instanceof GenericContainerScreenHandler)) {
            commit("Unsupported shop menu.");
            return false;
         } else {
            screenHandler = screenHandler2;
            client4.player.currentScreenHandler = screenHandler2;
            flag2 = false;
            y = intValue + 100;
            return true;
         }
      } else {
         commit("Shop purchase stopped: another screen opened or the request expired.");
         return false;
      }
   }

   public static void flush() {
      if (MinecraftClient.getInstance().isOnThread()) {
         intValue3++;
         if (flag && flag3 && !z) {
            z = true;
            DelayedTaskScheduler.schedule(0L, () -> {
               z = false;
               if (flag && flag3) {
                  finish(MinecraftClient.getInstance());
               }
            });
         }
      }
   }

   public static boolean isPending() {
      return MinecraftClient.getInstance().isOnThread() && intValue < intValue2;
   }

   public static boolean onChatMessage(Text text2, boolean flag7) {
      if (!isPending()) {
         return false;
      } else {
         String text3 = text2.getString().toLowerCase(Locale.ROOT);
         int i10 = !text3.contains("not enough")
               && !text3.contains("insufficient")
               && !text3.contains("inventory full")
               && !text3.contains("inventory is full")
               && !text3.contains("cannot afford")
               && !text3.contains("can't afford")
            ? 0
            : 1;
         int i11 = i10 == 0
               && !text3.contains("bought")
               && !text3.contains("purchas")
               && !text3.contains("paid")
               && !text3.contains("shop")
               && !text3.contains("received")
               && !text3.contains("successfully")
               && !text3.contains("deducted")
            ? 0
            : 1;
         if (i10 != 0 && flag) {
            commit("Shop purchase failed; remaining withdrawals cancelled.");
         }

         return flag7 || i11 != 0;
      }
   }

   public static void tick(MinecraftClient client5) {
      intValue++;
      finish(client5);
   }

   private static void finish(MinecraftClient client6) {
      if (lock == null || lock == client6.player && lock2 == client6.world && FakeSpawnerController.getInstance().isActive()) {
         if (!flag) {
            if (!ITEM_STACK_BY_INTEGER.isEmpty() && !(client6.currentScreen instanceof SpawnerLootScreen)) {
               clear();
            }
         } else if (client6.player != null && client6.interactionManager != null) {
            if (client6.currentScreen instanceof InventoryScreen) {
               flag5 = true;
               client6.setScreen(null);
            }

            if (client6.currentScreen != null || client6.player.isDead()) {
               commit("Shop purchase cancelled.");
            } else if (intValue > y) {
               commit(flag6 ? "Shop purchase stopped: cannot read the server price (details in latest.log)." : "Shop purchase timed out; no retry was sent.");
            } else if (!flag2) {
               if (flag4) {
                  arrangeLoot(client6);
               } else if (screenHandler != null && client6.player.currentScreenHandler == screenHandler) {
                  if (flag3) {
                     if (intValue3 <= intValue4 || realCount(item) < intValue5 + 64 || !screenHandler.getCursorStack().isEmpty()) {
                        return;
                     }

                     INTEGER_BY_ITEM.computeIfPresent(item, (arg4, arg3) -> arg3 - 1);
                     INTEGER_BY_ITEM2.merge(item, 64, Integer::sum);
                     intValue2 = intValue + 20;
                     flag3 = false;
                     y = intValue + 100;
                  }

                  item = INTEGER_BY_ITEM.entrySet().stream().filter(arg4 -> arg4.getValue() > 0).map(Entry::getKey).findFirst().orElse(null);
                  if (item == null) {
                     client6.player.closeHandledScreen();
                     screenHandler = null;
                     flag4 = true;
                     y = intValue + 100;
                  } else {
                     for (Slot slot2 : screenHandler.slots) {
                        if (slot2.inventory != client6.player.getInventory() && slot2.getStack().isOf(item)) {
                           LoreComponent loreComponent = slot2.getStack().get(DataComponentTypes.LORE);
                           List list = loreComponent == null ? List.of() : loreComponent.lines().stream().map(Text::getString).toList();
                           AuctionPriceGuard.Verdict verdict = AuctionPriceGuard.classify(list);
                           if (verdict == AuctionPriceGuard.Verdict.SAFE) {
                              if (screenHandler.getCursorStack().isEmpty() && fakeCount(item) >= 64) {
                                 flag6 = false;
                                 intValue5 = realCount(item);
                                 intValue4 = intValue3;
                                 flag3 = true;
                                 intValue2 = intValue + 120;
                                 y = intValue + 100;
                                 client6.interactionManager.clickSlot(screenHandler.syncId, slot2.id, 0, SlotActionType.PICKUP, client6.player);
                                 return;
                              }

                              commit("Shop purchase stopped: inventory or cursor is full.");
                              return;
                           }

                           if (verdict == AuctionPriceGuard.Verdict.UNREADABLE && !flag6) {
                              ClientLog.warn("FakeSpawner", "Waiting for shop price for {}. Server lore: {}", Registries.ITEM.getId(item), list);
                           }

                           if (verdict != AuctionPriceGuard.Verdict.UNREADABLE) {
                              ClientLog.warn("FakeSpawner", "Purchase blocked for {}: {}. Server lore: {}", Registries.ITEM.getId(item), verdict, list);
                              commit("Shop purchase blocked: server listing is above $3M.");
                              return;
                           }

                           flag6 = true;
                        }
                     }
                  }
               } else {
                  commit("Shop closed before purchases completed.");
               }
            }
         } else {
            clear();
         }
      } else {
         commit((String)null);
         intValue2 = 0;
      }
   }

   private static int realCount(Item item4) {
      PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
      int i12 = 0;

      for (int i13 = 0; i13 < 36; i13++) {
         if (playerInventory.getStack(i13).isOf(item4)) {
            i12 += playerInventory.getStack(i13).getCount();
         }
      }

      return i12;
   }

   private static int fakeCount(Item item5) {
      PlayerInventory playerInventory2 = MinecraftClient.getInstance().player.getInventory();
      int i14 = 0;

      for (int i15 = 0; i15 < 36; i15++) {
         if (!FakeSpawnerController.getInstance().isHiddenIndex(i15)) {
            ItemStack stack6 = playerInventory2.getStack(i15);
            if (stack6.isEmpty()) {
               i14 += 64;
            } else if (stack6.isOf(item5)) {
               i14 += Math.max(0, stack6.getMaxCount() - stack6.getCount());
            }
         }
      }

      return i14;
   }

   private static int toHandlerSlot(int i16) {
      return i16 < 9 ? i16 + 36 : i16;
   }

   private static void arrangeLoot(MinecraftClient client7) {
      if (client7.player.currentScreenHandler != client7.player.playerScreenHandler) {
         commit("Inventory changed; purchased loot kept.");
      } else if (!FakeSpawnerTransaction.isActive()) {
         if (intValue6 >= 0) {
            if (client7.player.getInventory().getStack(intValue6).getCount() < intValue7 || !client7.player.playerScreenHandler.getCursorStack().isEmpty()) {
               return;
            }

            intValue6 = -1;
         }

         if (client7.player.playerScreenHandler.getCursorStack().isEmpty()) {
            for (Entry entry2 : ITEM_STACK_BY_INTEGER.entrySet()) {
               int i17 = (Integer)entry2.getKey();
               ItemStack stack7 = (ItemStack)entry2.getValue();
               ItemStack stack8 = client7.player.getInventory().getStack(i17);
               if (stack8.isEmpty() || stack8.isOf(stack7.getItem())) {
                  int i18 = stack7.getCount() - stack8.getCount();
                  if (i18 > 0) {
                     for (int i19 = 0; i19 < 36; i19++) {
                        if (i19 != i17) {
                           ItemStack stack9 = client7.player.getInventory().getStack(i19);
                           if (stack9.isOf(stack7.getItem())) {
                              int i20 = ITEM_STACK_BY_INTEGER.containsKey(i19) && ITEM_STACK_BY_INTEGER.get(i19).isOf(stack9.getItem())
                                 ? ITEM_STACK_BY_INTEGER.get(i19).getCount()
                                 : 0;
                              int i21 = Math.min(i18, stack9.getCount() - i20);
                              if (i21 > 0) {
                                 intValue6 = i17;
                                 intValue7 = stack8.getCount() + i21;
                                 intValue4 = intValue3;
                                 y = intValue + 100;
                                 int i22 = stack9.getCount();
                                 FakeSpawnerTransaction.beginCurrent(
                                    "arrange purchased loot",
                                    FakeSpawnerTransaction.planTransfers(i19, i17, i21, i22),
                                    VisualInventory::markDirty,
                                    () -> commit("Inventory corrected; purchased loot kept in its real slots.")
                                 );
                                 return;
                              }
                           }
                        }
                     }
                  }
               }
            }

            commit((String)null);
         }
      }
   }

   private static void commit(String text4) {
      MinecraftClient client8 = MinecraftClient.getInstance();
      int i23 = flag5 && client8.player == lock ? 1 : 0;
      if (blockPos != null && client8.player == lock && client8.world == lock2) {
         LinkedHashMap<Item, Integer> map2 = new LinkedHashMap<>();

         for (ItemStack stack10 : ITEM_STACK_BY_INTEGER.values()) {
            map2.merge(stack10.getItem(), stack10.getCount(), Integer::sum);
         }

         map2.forEach((arg5, arg6) -> FakeSpawnerController.getInstance().addLoot(blockPos, arg5, Math.min(arg6, INTEGER_BY_ITEM2.getOrDefault(arg5, 0))));
      }

      if (client8.player == lock && screenHandler != null && client8.player.currentScreenHandler == screenHandler) {
         client8.player.closeHandledScreen();
      }

      clear();
      intValue2 = intValue + 20;
      if (text4 != null && client8.player != null) {
         ChatMessages.show(Text.literal(text4), false);
      }

      if (i23 != 0 && client8.player != null) {
         client8.setScreen(new InventoryScreen(client8.player));
      }
   }

   public static void cancel() {
      commit((String)null);
      intValue2 = 0;
   }

   private static void clear() {
      ITEM_STACK_BY_INTEGER.clear();
      INTEGER_BY_ITEM.clear();
      INTEGER_BY_ITEM2.clear();
      screenHandler = null;
      blockPos = null;
      lock2 = null;
      lock = null;
      z = false;
      flag5 = false;
      flag6 = false;
      flag4 = false;
      flag3 = false;
      flag2 = false;
      flag = false;
      intValue6 = -1;
      VisualInventory.markDirty();
   }
}
