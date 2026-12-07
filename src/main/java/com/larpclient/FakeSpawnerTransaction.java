package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public final class FakeSpawnerTransaction {
   private static ScreenHandler screenHandler;
   private static Object lock;
   private static Object lock2;
   private static List<FakeSpawnerTransaction.Snapshot> y = List.of();
   private static List<ItemStack> itemStacks = List.of();
   private static ItemStack itemStack = ItemStack.EMPTY;
   private static ItemStack itemStack2 = ItemStack.EMPTY;
   private static Runnable x;
   private static Runnable runnable;
   private static String text;
   private static int intValue;
   private static int intValue2;
   private static boolean flag;

   private FakeSpawnerTransaction() {
   }

   public static boolean isActive() {
      return screenHandler != null;
   }

   public static boolean isLocked() {
      return flag;
   }

   public static void runIfActive(Runnable task) {
      if (!isActive() || flag) {
         boolean flag2 = flag;
         flag = true;

         try {
            task.run();
         } finally {
            flag = flag2;
         }
      }
   }

   public static int toHandlerSlot(int i) {
      return i == 40 ? 45 : (i < 9 ? i + 36 : i);
   }

   public static List<FakeSpawnerTransaction.Snapshot> planTransfers(int i2, int i3, int i4, int i5) {
      if (i2 != i3 && i4 > 0 && i4 <= i5 && i5 <= 64) {
         ArrayList list = new ArrayList();
         list.add(new FakeSpawnerTransaction.Snapshot(toHandlerSlot(i2), 0, SlotActionType.PICKUP));
         if (i4 == i5) {
            list.add(new FakeSpawnerTransaction.Snapshot(toHandlerSlot(i3), 0, SlotActionType.PICKUP));
         } else {
            for (int i6 = 0; i6 < i4; i6++) {
               list.add(new FakeSpawnerTransaction.Snapshot(toHandlerSlot(i3), 1, SlotActionType.PICKUP));
            }

            list.add(new FakeSpawnerTransaction.Snapshot(toHandlerSlot(i2), 0, SlotActionType.PICKUP));
         }

         return list;
      } else {
         throw new IllegalArgumentException("Invalid backing transfer");
      }
   }

   public static boolean beginCurrent(String text2, List<FakeSpawnerTransaction.Snapshot> list2, Runnable task2, Runnable task3) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      return client2.player != null && beginEmpty(client2.player.playerScreenHandler, text2, list2, task2, task3);
   }

   public static boolean beginEmpty(ScreenHandler screenHandler2, String text3, List<FakeSpawnerTransaction.Snapshot> list3, Runnable task4, Runnable task5) {
      return begin(screenHandler2, text3, list3, ItemStack.EMPTY, task4, task5);
   }

   public static boolean begin(ScreenHandler screenHandler3, String text4, List<FakeSpawnerTransaction.Snapshot> list4, ItemStack stack, Runnable task6, Runnable task7) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (!isActive()
         && !list4.isEmpty()
         && list4.size() <= 132
         && client3.player != null
         && client3.interactionManager != null
         && client3.player.currentScreenHandler == screenHandler3
         && screenHandler3.getCursorStack().isEmpty()) {
         screenHandler = screenHandler3;
         lock = client3.player;
         lock2 = client3.world;
         y = List.copyOf(list4);
         intValue2 = 0;
         intValue = 0;
         x = task6;
         runnable = task7;
         text = text4;
         itemStack2 = stack.copy();
         snapshotSlots();
         ClientLog.debug("FakeSpawner", "Transaction started: {} clicks={} container={}", text4, list4.size(), screenHandler.syncId);
         return true;
      } else {
         return false;
      }
   }

   private static void snapshotSlots() {
      itemStacks = screenHandler.slots.stream().map(arg -> arg.getStack().copy()).toList();
      itemStack = screenHandler.getCursorStack().copy();
   }

   static boolean isSynced(ScreenHandler screenHandler4, List<ItemStack> list5, ItemStack stack2) {
      if (screenHandler4.slots.size() == list5.size() && ItemStack.areEqual(screenHandler4.getCursorStack(), stack2)) {
         for (int i7 = 0; i7 < list5.size(); i7++) {
            if (!ItemStack.areEqual(screenHandler4.getSlot(i7).getStack(), list5.get(i7))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static void resync() {
      if (isActive() && !isSynced(screenHandler, itemStacks, itemStack)) {
         finish("server inventory correction");
      }

      VisualInventory.markDirty();
   }

   public static void tick() {
      if (isActive()) {
         MinecraftClient client4 = MinecraftClient.getInstance();
         if (client4.player == lock
            && client4.world == lock2
            && client4.player.currentScreenHandler == screenHandler
            && client4.player.isAlive()
            && FakeSpawnerController.getInstance().isActive()) {
            if (++intValue2 <= 200 && isSynced(screenHandler, itemStacks, itemStack)) {
               if (intValue == y.size()) {
                  if (!ItemStack.areEqual(screenHandler.getCursorStack(), itemStack2)) {
                     finish("unexpected cursor at completion");
                  } else {
                     Runnable task8 = x;
                     ClientLog.debug("FakeSpawner", "Transaction predicted complete: {} clicks={}", text, intValue);
                     clear();
                     if (task8 != null) {
                        task8.run();
                     }

                     VisualInventory.markDirty();
                  }
               } else {
                  for (int i8 = 0; i8 < 4 && intValue < y.size(); i8++) {
                     FakeSpawnerTransaction.Snapshot snapshot = y.get(intValue++);
                     flag = true;

                     try {
                        client4.interactionManager.clickSlot(screenHandler.syncId, snapshot.slot, snapshot.button, snapshot.type, client4.player);
                     } finally {
                        flag = false;
                     }

                     snapshotSlots();
                     VisualInventory.markDirty();
                  }
               }
            } else {
               finish(intValue2 > 200 ? "timeout" : "inventory changed");
            }
         } else {
            finish("owner or container changed");
         }
      }
   }

   public static void finish(String text5) {
      if (isActive()) {
         MinecraftClient client5 = MinecraftClient.getInstance();
         Runnable task9 = runnable;
         int i9 = client5.player == lock && client5.world == lock2 && client5.player.currentScreenHandler == screenHandler ? 1 : 0;
         ClientLog.debug("FakeSpawner", "Transaction cancelled: {} step={}/{} reason={}; native cursor recovery={}", text, intValue, y.size(), text5, i9 != 0);
         clear();
         if (i9 != 0) {
            client5.player.closeHandledScreen();
         }

         if (task9 != null) {
            task9.run();
         }

         VisualInventory.markDirty();
      }
   }

   private static void clear() {
      screenHandler = null;
      lock2 = null;
      lock = null;
      y = List.of();
      itemStacks = List.of();
      itemStack = itemStack2 = ItemStack.EMPTY;
      runnable = null;
      x = null;
      text = null;
      intValue2 = 0;
      intValue = 0;
   }

   public record Snapshot(int slot, int button, SlotActionType type) {
   }
}
