package com.larpclient;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen.CreativeScreenHandler;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen.CreativeSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;

public final class VisualInventory {
   private static InventorySlotSnapshot inventorySlotSnapshot = new InventorySlotSnapshot();
   private static Object z;
   private static int[] ints;
   private static int intValue;
   private static int intValue2 = -1;
   private static boolean flag;
   private static ScreenHandler screenHandler;
   private static ScreenHandler screenHandler2;
   private static final Map<Slot, VisualInventory.SlotImpl> SLOT_IMPL_BY_SLOT = new IdentityHashMap<>();
   private static final Map<Slot, CreativeSlot> x = new IdentityHashMap<>();
   private static final SimpleInventory SIMPLE_INVENTORY = new SimpleInventory(1);
   private static boolean flag2 = true;
   private static Object lock;
   private static long longValue;
   private static int intValue3 = -1;

   public static boolean isLocked() {
      return FakeSpawnerTransaction.isActive();
   }

   public static void markDirty() {
      flag2 = true;
   }

   public static long getRevision() {
      return longValue;
   }

   public static void reset() {
      lock = null;
      z = null;
      ints = null;
      screenHandler2 = null;
      screenHandler = null;
      SLOT_IMPL_BY_SLOT.clear();
      x.clear();
      intValue3 = -1;
      intValue2 = -1;
      flag = false;
      inventorySlotSnapshot = new InventorySlotSnapshot();
      flag2 = true;
   }

   public static boolean isActive() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      return client2.player != null && FakeSpawnerController.getInstance().isActive();
   }

   public static void invalidate() {
      flag2 = true;
      rebuild();
   }

   private static void rebuild() {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (!isActive()) {
         z = null;
         ints = null;
      } else {
         if (client3.player.currentScreenHandler.getCursorStack().isEmpty()) {
            intValue3 = -1;
         }

         if (z != client3.player) {
            z = client3.player;
            inventorySlotSnapshot = new InventorySlotSnapshot();
            ints = null;
            intValue2 = client3.player.getInventory().getSelectedSlot();
            intValue = intValue2;
            flag = false;
            flag2 = true;
            ClientLog.debug("FakeSpawner", "Visual inventory initialized; ordinary slot positions retained");
         }

         if (lock != client3.player.currentScreenHandler) {
            lock = client3.player.currentScreenHandler;
            flag2 = true;
         }

         if ((flag2 || ints == null) && (ints == null || !isLocked())) {
            long l = 0L;
            long l2 = 0L;

            for (int i = 0; i < 36; i++) {
               if (!client3.player.getInventory().getStack(i).isEmpty()
                  || ShopPurchaseController.hasSlot(i)
                  || FakeSpawnerController.getInstance().isHiddenSlot(i)) {
                  l |= 1L << i;
               }

               if (FakeSpawnerController.getInstance().isHiddenIndex(i)
                  && FakeSpawnerController.getInstance().fakeCountAt(i, client3.player.getInventory().getStack(i)) == 0) {
                  l2 |= 1L << i;
               }
            }

            flag2 = false;
            int[] is = inventorySlotSnapshot.diffBetween(l, l2);
            if (is != ints) {
               ints = is;
               longValue++;
               ClientLog.debug("FakeSpawner", "Mapping snapshot {} occupancy={} reserved={}", longValue, Long.toHexString(l), Long.toHexString(l2));
            }
         }
      }
   }

   public static int mapSlot(int i2) {
      rebuild();
      return ints != null && i2 >= 0 && i2 < 36 ? ints[i2] : i2;
   }

   public static ItemStack displayStack(int i3) {
      int i4 = mapSlot(i3);
      return i4 < 0 ? ItemStack.EMPTY : displayStackFor(i4, MinecraftClient.getInstance().player.getInventory().getStack(i4));
   }

   public static ItemStack displayStackFor(int i5, ItemStack stack) {
      return FakeSpawnerController.getInstance().isHiddenIndex(i5)
         ? FakeSpawnerController.getInstance().slotDisplayStack(i5, stack)
         : FakeSpawnerController.getInstance().displayStackAt(i5, ShopPurchaseController.displayStack(i5, stack));
   }

   public static int realSlot(int i6) {
      rebuild();
      if (!isActive()) {
         return i6;
      } else {
         if (i6 != intValue2) {
            intValue = i6;
            flag = false;
         }

         intValue2 = i6;
         if (flag && ints != null && intValue >= 0 && intValue < 9 && ints[intValue] < 0) {
            return intValue;
         } else {
            flag = false;
            if (ints != null) {
               for (int i7 = 0; i7 < 9; i7++) {
                  if (ints[i7] == i6) {
                     intValue = i7;
                     break;
                  }
               }
            }

            return intValue;
         }
      }
   }

   public static int freeSlot() {
      rebuild();

      for (int i8 = 0; i8 < 36; i8++) {
         int i9 = ints == null ? i8 : ints[i8];
         if (i9 < 0
            || MinecraftClient.getInstance().player.getInventory().getStack(i9).isEmpty()
               && !FakeSpawnerController.getInstance().isHiddenSlot(i9)
               && !ShopPurchaseController.hasSlot(i9)) {
            return i8;
         }
      }

      return -1;
   }

   public static void setSlot(int i10, ItemStack stack2, int i11) {
      if (i11 >= 0) {
         inventorySlotSnapshot.assignSlot(i11, i10);
      }

      invalidate();
   }

   public static void placeStack(int i12, ItemStack stack3) {
      setSlot(i12, stack3, freeSlot());
   }

   public static Slot visualSlot(ScreenHandler screenHandler3, Slot slot2) {
      MinecraftClient client4 = MinecraftClient.getInstance();
      if (screenHandler3 instanceof CreativeScreenHandler) {
         if (isActive() && slot2 instanceof CreativeSlot creativeSlot && !(creativeSlot.slot instanceof VisualInventory.SlotImpl)) {
            trackHandler(screenHandler3);
            return mirrorSlot(slot2, visualSlot(client4.player.playerScreenHandler, creativeSlot.slot));
         } else {
            return slot2;
         }
      } else if (isActive()
         && !(slot2 instanceof VisualInventory.SlotImpl)
         && slot2.inventory == client4.player.getInventory()
         && slot2.getIndex() >= 0
         && slot2.getIndex() < 36) {
         int i13 = mapSlot(slot2.getIndex());
         Slot slot3 = null;
         if (i13 >= 0) {
            for (Slot slot4 : screenHandler3.slots) {
               if (slot4.inventory == slot2.inventory && slot4.getIndex() == i13) {
                  slot3 = slot4;
                  break;
               }
            }
         }

         if (screenHandler != screenHandler3) {
            SLOT_IMPL_BY_SLOT.clear();
            x.clear();
            screenHandler = screenHandler3;
         }

         VisualInventory.SlotImpl slotImpl = SLOT_IMPL_BY_SLOT.get(slot2);
         if (slotImpl == null || slotImpl.slot != slot3) {
            slotImpl = new VisualInventory.SlotImpl(slot2, slot3);
            SLOT_IMPL_BY_SLOT.put(slot2, slotImpl);
         }

         return slotImpl;
      } else {
         return slot2;
      }
   }

   private static Slot mirrorSlot(Slot slot5, Slot slot6) {
      CreativeSlot creativeSlot2 = x.get(slot5);
      if (creativeSlot2 == null || creativeSlot2.slot != slot6) {
         creativeSlot2 = new CreativeSlot(slot6, slot5.getIndex(), slot5.x, slot5.y);
         creativeSlot2.id = slot5.id;
         x.put(slot5, creativeSlot2);
      }

      return creativeSlot2;
   }

   private static void trackHandler(ScreenHandler screenHandler4) {
      if (screenHandler2 != screenHandler4) {
         x.clear();
         screenHandler2 = screenHandler4;
      }
   }

   public static Slot unwrapCreative(Slot slot7) {
      return slot7 instanceof CreativeSlot creativeSlot3 ? creativeSlot3.slot : slot7;
   }

   public static Slot visualSlotFor(ScreenHandler screenHandler5, Slot slot8, Set<Slot> set) {
      if (isActive() && screenHandler5 instanceof CreativeScreenHandler && slot8 instanceof CreativeSlot creativeSlot4) {
         trackHandler(screenHandler5);
         PlayerScreenHandler playerScreenHandler2 = MinecraftClient.getInstance().player.playerScreenHandler;
         HashSet set2 = new HashSet();

         for (Slot slot15 : set) {
            set2.add(unwrapCreative(slot15));
         }

         Slot slot14 = visualSlotFor(playerScreenHandler2, creativeSlot4.slot, set2);
         if (!set.isEmpty()) {
            set.clear();

            for (Slot slot16 : (Iterable<Slot>) (Iterable<?>) set2) {
               for (Slot slot17 : screenHandler5.slots) {
                  Slot slot18 = visualSlot(screenHandler5, slot17);
                  if (unwrapCreative(slot18) == slot16) {
                     set.add(slot18);
                     break;
                  }
               }
            }
         }

         return mirrorSlot(slot8, slot14);
      } else {
         Slot slot9 = visualSlot(screenHandler5, slot8);
         if (slot9 instanceof VisualInventory.SlotImpl slotImpl2
            && slotImpl2.slot == null
            && !isLocked()
            && screenHandler5.syncId >= 0
            && !screenHandler5.getCursorStack().isEmpty()
            && !Sha256Digest.isPreview(screenHandler5.getCursorStack())) {
            PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();

            for (int i14 = 0; i14 < 2; i14++) {
               for (Slot slot10 : screenHandler5.slots) {
                  int i15 = slot10.getIndex();
                  if (slot10.inventory == playerInventory
                     && i15 >= 0
                     && i15 < 36
                     && !slot10.hasStack()
                     && (i14 != 0 || i15 != intValue3)
                     && (i14 != 1 || i15 == intValue3)
                     && !isMasked(i15, slot10.getStack())
                     && slot10.canInsert(screenHandler5.getCursorStack())
                     && slot10.isEnabled()
                     && slot10.getMaxItemCount(screenHandler5.getCursorStack()) >= 1
                     && !set.stream().anyMatch(arg -> arg.inventory == playerInventory && arg.getIndex() == i15)) {
                     inventorySlotSnapshot.assignSlot(slotImpl2.intValue, i15);
                     markDirty();
                     rebuild();
                     if (!set.isEmpty()) {
                        ArrayList list = new ArrayList(set.size());

                        for (Slot slot11 : set) {
                           Slot slot12 = slot11;
                           if (slot11.inventory == playerInventory) {
                              for (Slot slot13 : screenHandler5.slots) {
                                 if (slot13.inventory == playerInventory && slot13.getIndex() >= 0 && slot13.getIndex() < 36 && mapSlot(slot13.getIndex()) == slot11.getIndex()
                                    )
                                  {
                                    slot12 = visualSlot(screenHandler5, slot13);
                                    break;
                                 }
                              }
                           }

                           list.add(slot12);
                        }

                        set.clear();
                        set.addAll(list);
                     }

                     ClientLog.debug("FakeSpawner", "Visual gap bound logical={} physical={} menu={}", slotImpl2.intValue, i15, screenHandler5.syncId);
                     return visualSlot(screenHandler5, slot8);
                  }
               }
            }

            return slot9;
         } else {
            return slot9;
         }
      }
   }

   public static Slot wrapSlot(ScreenHandler screenHandler6, Slot slot19) {
      if (slot19 instanceof VisualInventory.SlotImpl slotImpl3 && slotImpl3.slot != null) {
         for (Slot slot20 : screenHandler6.slots) {
            if (slot20.inventory == slot19.inventory && slot20.getIndex() == slot19.getIndex()) {
               return new VisualInventory.SlotImpl(new Slot(slot19.inventory, slotImpl3.intValue, slot19.x, slot19.y), slot20);
            }
         }

         return slot19;
      } else {
         return slot19;
      }
   }

   public static void onSlotClick(Slot slot21) {
      if (!isLocked() && slot21 instanceof VisualInventory.SlotImpl slotImpl4 && slotImpl4.slot != null) {
         if (MinecraftClient.getInstance().player.currentScreenHandler.getCursorStack().isEmpty() && slotImpl4.hasStack()) {
            intValue3 = slotImpl4.slot.getIndex();
         }

         inventorySlotSnapshot.assignSlot(slotImpl4.intValue, slotImpl4.slot.getIndex());
         markDirty();
      }
   }

   private static boolean isMasked(int i16, ItemStack stack4) {
      return i16 < 0
         || FakeSpawnerController.getInstance().isHiddenIndex(i16)
         || ShopPurchaseController.hasSlot(i16)
         || FakeSpawnerController.getInstance().isHiddenSlot(i16);
   }

   public static boolean isHiddenSlot(Slot slot22) {
      return slot22 instanceof VisualInventory.SlotImpl slotImpl5 && (slotImpl5.slot == null || isMasked(slotImpl5.slot.getIndex(), slotImpl5.slot.getStack()));
   }

   public static void move(int i17, int i18) {
      inventorySlotSnapshot.assignSlot(i17, i18);
      invalidate();
   }

   public static void swapToHotbar(ScreenHandler screenHandler7, Slot slot23, int i19) {
      if (!isLocked()) {
         MinecraftClient client5 = MinecraftClient.getInstance();
         if (slot23 != null && !isHiddenSlot(slot23) && client5.interactionManager != null && screenHandler7.getCursorStack().isEmpty()) {
            int i20 = mapSlot(i19);
            Slot slot24 = null;

            for (Slot slot25 : screenHandler7.slots) {
               if (slot25.inventory == client5.player.getInventory() && slot25.getIndex() == i20) {
                  slot24 = slot25;
                  break;
               }
            }

            if (slot24 != null
               && slot24.id != slot23.id
               && !isMasked(i20, slot24.getStack())
               && slot23.canTakeItems(client5.player)
               && slot24.canTakeItems(client5.player)
               && (slot24.getStack().isEmpty() || slot23.canInsert(slot24.getStack()) && slot24.getStack().getCount() <= slot23.getMaxItemCount(slot24.getStack()))
               && (slot23.getStack().isEmpty() || slot24.canInsert(slot23.getStack()))) {
               if (i20 < 9) {
                  if (!FakeSpawnerController.getInstance()
                     .dispatchClick(screenHandler7, List.of(new FakeSpawnerTransaction.Snapshot(slot23.id, i20, SlotActionType.SWAP)))) {
                     client5.interactionManager.clickSlot(screenHandler7.syncId, slot23.id, i20, SlotActionType.SWAP, client5.player);
                  }
               } else {
                  int i21 = 0;

                  while (slot23.inventory == client5.player.getInventory() && slot23.getIndex() == i21) {
                     i21++;
                  }

                  if (FakeSpawnerController.getInstance().isHiddenIndex(i21)) {
                     return;
                  }

                  List list2 = List.of(
                     new FakeSpawnerTransaction.Snapshot(slot23.id, i21, SlotActionType.SWAP),
                     new FakeSpawnerTransaction.Snapshot(slot24.id, i21, SlotActionType.SWAP),
                     new FakeSpawnerTransaction.Snapshot(slot23.id, i21, SlotActionType.SWAP)
                  );
                  if (!FakeSpawnerController.getInstance().dispatchClick(screenHandler7, list2)) {
                     FakeSpawnerTransaction.beginEmpty(screenHandler7, "visual number-key swap", list2, VisualInventory::markDirty, VisualInventory::markDirty);
                  }
               }

               inventorySlotSnapshot.assignSlot(i19, i20);
               if (slot23 instanceof VisualInventory.SlotImpl) {
                  onSlotClick(slot23);
               } else if (slot23.inventory == client5.player.getInventory()) {
                  inventorySlotSnapshot.assignSlot(slot23.getIndex(), slot23.getIndex());
               }

               invalidate();
            }
         }
      }
   }

   public static void selectHotbar(int i22) {
      if (!isLocked()) {
         MinecraftClient client6 = MinecraftClient.getInstance();
         if (!isActive()) {
            client6.player.getInventory().setSelectedSlot(i22);
         } else {
            int i23 = mapSlot(i22);
            if (i23 >= 0) {
               flag = false;
               if (i23 < 9) {
                  client6.player.getInventory().setSelectedSlot(i23);
                  intValue2 = i23;
                  intValue = i22;
               } else if (client6.interactionManager != null
                  && client6.player.currentScreenHandler == client6.player.playerScreenHandler
                  && client6.player.playerScreenHandler.getCursorStack().isEmpty()) {
                  for (int i26 = 0; i26 < 9; i26++) {
                     if (!FakeSpawnerController.getInstance().isHiddenIndex(i26)) {
                        FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
                        if (client6.player.getInventory().getStack(i23).isOf(Items.BONE)) {
                           fakeSpawnerController.setPreviewSlot(i26);
                        }

                        if (client6.player.getInventory().getStack(i26).isOf(Items.BONE)) {
                           fakeSpawnerController.setPreviewSlot(i23);
                        }

                        client6.interactionManager.clickSlot(0, i23, i26, SlotActionType.SWAP, client6.player);
                        inventorySlotSnapshot.setSlot(i23, i26);
                        markDirty();
                        client6.player.getInventory().setSelectedSlot(i26);
                        intValue2 = i26;
                        intValue = i22;
                        return;
                     }
                  }

                  if (FakeSpawnerController.getInstance().isSellSlotClick(i23, i22)) {
                     inventorySlotSnapshot.setSlot(i23, i22);
                     inventorySlotSnapshot.assignSlot(i22, i22);
                     client6.player.getInventory().setSelectedSlot(i22);
                     intValue2 = i22;
                     intValue = i22;
                     invalidate();
                  }
               }
            } else {
               int i24 = 0;

               int i25;
               while (true) {
                  if (i24 >= 36) {
                     i24 = i22;

                     for (int i27 = 0; i27 < 9; i27++) {
                        if (FakeSpawnerController.getInstance().isHiddenIndex(i27)) {
                           i24 = i27;
                           break;
                        }
                     }

                     client6.player.getInventory().setSelectedSlot(i24);
                     intValue2 = i24;
                     intValue = i22;
                     flag = true;
                     return;
                  }

                  if (!isMasked(i24, client6.player.getInventory().getStack(i24)) && client6.player.getInventory().getStack(i24).isEmpty()) {
                     i25 = i24;
                     if (i24 < 9) {
                        break;
                     }

                     i25 = i22;
                     if (FakeSpawnerController.getInstance().isSellSlotClick(i24, i22)) {
                        inventorySlotSnapshot.setSlot(i24, i22);
                        inventorySlotSnapshot.assignSlot(i22, i22);
                        markDirty();
                        break;
                     }
                  }

                  i24++;
               }

               client6.player.getInventory().setSelectedSlot(i25);
               intValue2 = i25;
               intValue = i22;
               flag = true;
            }
         }
      }
   }

   public static final class SlotImpl extends Slot {
      private final Slot slot;
      private final int intValue;

      SlotImpl(Slot slot26, Slot slot27) {
         super((Inventory)(slot27 == null ? VisualInventory.SIMPLE_INVENTORY : slot27.inventory), slot27 == null ? 0 : slot27.getIndex(), slot26.x, slot26.y);
         this.slot = slot27;
         this.intValue = slot26.getIndex();
         this.id = slot27 == null ? -1 : slot27.id;
      }

      @Override
      public ItemStack getStack() {
         return this.slot == null ? ItemStack.EMPTY : VisualInventory.displayStackFor(this.slot.getIndex(), this.slot.getStack());
      }

      @Override
      public boolean canInsert(ItemStack stack5) {
         return this.slot != null && !VisualInventory.isHiddenSlot(this) && this.slot.canInsert(stack5);
      }

      @Override
      public boolean canTakeItems(PlayerEntity player2) {
         return this.slot != null
            && (!VisualInventory.isHiddenSlot(this) || FakeSpawnerController.getInstance().fakeCountAt(this.slot.getIndex(), this.slot.getStack()) > 0)
            && this.slot.canTakeItems(player2);
      }

      @Override
      public int getMaxItemCount() {
         return this.slot == null ? 0 : this.slot.getMaxItemCount();
      }

      @Override
      public int getMaxItemCount(ItemStack stack6) {
         return this.slot == null ? 0 : this.slot.getMaxItemCount(stack6);
      }

      @Override
      public boolean isEnabled() {
         return this.slot != null && this.slot.isEnabled();
      }

      @Override
      public Identifier getBackgroundSprite() {
         return this.slot == null ? null : this.slot.getBackgroundSprite();
      }

      @Override
      public boolean disablesDynamicDisplay() {
         return this.slot != null && this.slot.disablesDynamicDisplay();
      }
   }
}
