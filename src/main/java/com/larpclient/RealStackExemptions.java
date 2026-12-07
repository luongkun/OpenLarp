package com.larpclient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public final class RealStackExemptions {
   private static Map<Integer, ItemProvenanceQuantity.Snapshot> snapshotByInteger = new HashMap<>();
   private static String text;
   private static long longValue;
   private static Path path;
   private static final Map<String, RealStackExemptions.CountUntil> COUNT_UNTIL_BY_STRING = new HashMap<>();
   private static Map<Integer, ItemStack> itemStackByInteger = Map.of();
   private static Object lock;
   private static boolean y;

   public static void exempt(ItemStack stack2, int i) {
      String text2 = Sha256Digest.componentHash(stack2);
      RealStackExemptions.CountUntil countUntil = COUNT_UNTIL_BY_STRING.get(text2);
      COUNT_UNTIL_BY_STRING.put(
         text2, new RealStackExemptions.CountUntil(Math.max(0, i) + (countUntil == null ? 0 : countUntil.count()), System.currentTimeMillis() + 10000L)
      );
   }

   public static void load() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.isOnThread() && !FakeSpawnerTransaction.isActive()) {
         if (client2.player != null && client2.world != null) {
            String text3 = client2.getCurrentServerEntry() == null ? "local" : client2.getCurrentServerEntry().address;
            int i2 = !text3.equals(text) ? 1 : 0;
            if (i2 != 0) {
               text = text3;
               longValue = 0L;
               snapshotByInteger.clear();
               path = FabricLoader.getInstance().getConfigDir().resolve("larp-client/fake-spawner-real-stacks-v2-" + Sha256Digest.sha256(text) + ".txt");

               try {
                  if (Files.exists(path)) {
                     for (String text5 : Files.readAllLines(path)) {
                        String[] texts = text5.split("\t");
                        if (texts.length == 4) {
                           snapshotByInteger.put(
                              Integer.parseInt(texts[0]), new ItemProvenanceQuantity.Snapshot(texts[1], Integer.parseInt(texts[2]), Integer.parseInt(texts[3]))
                           );
                        }
                     }
                  }
               } catch (NumberFormatException | IOException e) {
                  ClientLog.warn("FakeSpawner", "Could not load auction stack exemptions", e);
               }
            }

            long l = System.currentTimeMillis();
            boolean flag = AuctionMenuText.isAuctionScreen();
            if (flag) {
               longValue = l + 10000L;
            } else if (client2.player.currentScreenHandler != client2.player.playerScreenHandler) {
               longValue = 0L;
            }

            HashMap<Integer, ItemStack> map2 = new HashMap<>();
            PlayerInventory playerInventory = client2.player.getInventory();

            for (int i3 = 0; i3 < playerInventory.size(); i3++) {
               recordPurchase(map2, i3, playerInventory.getStack(i3));
            }

            recordPurchase(map2, -1, client2.player.currentScreenHandler.getCursorStack());
            if (!flag) {
               for (Slot slot2 : client2.player.currentScreenHandler.slots) {
                  if (slot2.inventory != playerInventory) {
                     recordPurchase(map2, 1000 + slot2.id, slot2.getStack());
                  }
               }
            }

            COUNT_UNTIL_BY_STRING.values().removeIf(arg3 -> arg3.until() < l);
            int i6 = i2 == 0
                  && lock == client2.player.currentScreenHandler
                  && y == flag
                  && map2.size() == itemStackByInteger.size()
                  && map2.entrySet()
                     .stream()
                     .allMatch(arg -> ItemStack.areEqual(arg.getValue(), itemStackByInteger.getOrDefault(arg.getKey(), ItemStack.EMPTY)))
               ? 1
               : 0;
            if (i6 == 0) {
               itemStackByInteger = new HashMap<>();
               map2.forEach((arg, arg2) -> itemStackByInteger.put(arg, arg2.copy()));
               lock = client2.player.currentScreenHandler;
               y = flag;
               HashMap map4 = new HashMap();
               map2.forEach((arg2, arg3) -> {
                  String text4 = Sha256Digest.componentHash(arg3);
                  ItemProvenanceQuantity.Snapshot snapshot3 = snapshotByInteger.get(arg2);
                  int i8 = Sha256Digest.isRealPurchase(arg3) ? arg3.getCount() : 0;
                  if (i8 > 0 && snapshot3 != null && snapshot3.item().equals(text4)) {
                     i8 = Math.min(i8, snapshot3.purchased());
                  }

                  map4.put(arg2, new ItemProvenanceQuantity.Snapshot(text4, arg3.getCount(), i8));
               });
               if (i2 != 0) {
                  snapshotByInteger.entrySet()
                     .removeIf(
                        arg2 -> !map4.containsKey(arg2.getKey())
                           || !((ItemProvenanceQuantity.Snapshot)map4.get(arg2.getKey())).item().equals(arg2.getValue().item())
                           || ((ItemProvenanceQuantity.Snapshot)map4.get(arg2.getKey())).count() != arg2.getValue().count()
                     );
               }

               Map map3 = ItemProvenanceQuantity.merge(snapshotByInteger, map4, i2 == 0 && l < longValue);
               COUNT_UNTIL_BY_STRING.values().removeIf(arg3 -> arg3.until() < l);

               for (Entry entry : (Iterable<Entry>) (Iterable<?>) new TreeMap(map3).entrySet()) {
                  ItemProvenanceQuantity.Snapshot snapshot = (ItemProvenanceQuantity.Snapshot)entry.getValue();
                  RealStackExemptions.CountUntil countUntil2 = COUNT_UNTIL_BY_STRING.get(snapshot.item());
                  if (countUntil2 != null) {
                     ItemProvenanceQuantity.Snapshot snapshot2 = snapshotByInteger.get(entry.getKey());
                     int i4 = snapshot.count() - (snapshot2 != null && snapshot2.item().equals(snapshot.item()) ? snapshot2.count() : 0);
                     int i5 = Math.min(Math.max(0, i4), Math.min(countUntil2.count(), snapshot.count() - snapshot.purchased()));
                     if (i5 > 0) {
                        map3.put((Integer)entry.getKey(), new ItemProvenanceQuantity.Snapshot(snapshot.item(), snapshot.count(), snapshot.purchased() + i5));
                        if (i5 == countUntil2.count()) {
                           COUNT_UNTIL_BY_STRING.remove(snapshot.item());
                        } else {
                           COUNT_UNTIL_BY_STRING.put(snapshot.item(), new RealStackExemptions.CountUntil(countUntil2.count() - i5, countUntil2.until()));
                        }
                     }
                  }
               }

               map2.forEach(
                  (arg2, arg3) -> Sha256Digest.setRealPurchase(arg3, ((ItemProvenanceQuantity.Snapshot)map3.get(arg2)).purchased() == arg3.getCount())
               );
               int i7 = !map3.equals(snapshotByInteger) ? 1 : 0;
               snapshotByInteger = map3;
               boolean flag2 = hasUnclaimed(client2);
               if (i7 != 0 || flag2) {
                  save();
               }
            }
         } else {
            text = null;
            snapshotByInteger.clear();
            COUNT_UNTIL_BY_STRING.clear();
            longValue = 0L;
            itemStackByInteger = Map.of();
            lock = null;
         }
      }
   }

   private static void save() {
      try {
         Files.createDirectories(path.getParent());
         List list = snapshotByInteger.entrySet()
            .stream()
            .filter(arg4 -> arg4.getKey() < 1000 && arg4.getValue().purchased() > 0)
            .map(arg4 -> arg4.getKey() + "\t" + arg4.getValue().item() + "\t" + arg4.getValue().count() + "\t" + arg4.getValue().purchased())
            .sorted()
            .toList();
         FakeSpawnerStateStore.write(path, String.join("\n", list));
      } catch (IOException e2) {
         ClientLog.warn("FakeSpawner", "Could not save auction stack exemptions", e2);
      }
   }

   private static boolean hasUnclaimed(MinecraftClient client3) {
      if (client3.interactionManager != null
         && client3.player.currentScreenHandler == client3.player.playerScreenHandler
         && client3.player.playerScreenHandler.getCursorStack().isEmpty()) {
         for (Entry entry2 : new TreeMap<>(snapshotByInteger).entrySet()) {
            int i9 = (Integer)entry2.getKey();
            ItemProvenanceQuantity.Snapshot snapshot4 = (ItemProvenanceQuantity.Snapshot)entry2.getValue();
            if (i9 >= 0 && i9 < 36 && snapshot4.purchased() > 0 && snapshot4.purchased() < snapshot4.count()) {
               int i10 = -1;

               for (int i11 = 0; i11 < 36; i11++) {
                  if (client3.player.getInventory().getStack(i11).isEmpty()) {
                     i10 = i11;
                     break;
                  }
               }

               if (i10 < 0) {
                  return false;
               }

               if (i9 < 9) {
                  int i12 = i9 + 36;
               }

               if (i10 < 9) {
                  int i14 = i10 + 36;
               }

               if (!FakeSpawnerController.getInstance().isHiddenIndex(i9)) {
                  int i13 = i10;
                  return FakeSpawnerTransaction.beginCurrent(
                     "separate purchased backing", FakeSpawnerTransaction.planTransfers(i9, i13, snapshot4.purchased(), snapshot4.count()), () -> {
                        Sha256Digest.setRealPurchase(client3.player.getInventory().getStack(i13), true);
                        snapshotByInteger.put(i9, new ItemProvenanceQuantity.Snapshot(snapshot4.item(), snapshot4.count() - snapshot4.purchased(), 0));
                        snapshotByInteger.put(i13, new ItemProvenanceQuantity.Snapshot(snapshot4.item(), snapshot4.purchased(), snapshot4.purchased()));
                        itemStackByInteger = Map.of();
                        save();
                     }, () -> {
                        itemStackByInteger = Map.of();
                        longValue = 0L;
                     }
                  );
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void recordPurchase(Map<Integer, ItemStack> map5, int i15, ItemStack stack3) {
      if (!stack3.isEmpty()) {
         String text6 = stack3.getItem().getRegistryEntry().registryKey().getValue().toString();
         if (FakeSpawnerController.getInstance().catalogFor(stack3.getItem()) != null) {
            map5.put(i15, stack3);
         }
      }
   }

   private record CountUntil(int count, long until) {
   }
}
