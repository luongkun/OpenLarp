package com.larpclient;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.tooltip.TooltipSubmenuHandler;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

public class SpawnerLootScreen extends GenericContainerScreen {
   private final BlockPos blockPos;
   private ItemStack itemStack = ItemStack.EMPTY;
   private int intValue = -1;
   private long longValue;
   private long longValue2;
   private int intValue2;
   private int intValue3;
   private boolean flag;
   private static final SimpleInventory SIMPLE_INVENTORY = new SimpleInventory(1);

   private void clearSlot() {
      if (!this.itemStack.isEmpty()) {
         if (this.intValue < 54) {
            this.handler.getSlot(this.intValue).setStackNoCallbacks(this.itemStack);
         }

         this.itemStack = ItemStack.EMPTY;
         this.intValue = -1;
      }
   }

   private void takeSlot(int i) {
      this.intValue = i;
      Slot slot2 = this.handler.getSlot(i);
      this.itemStack = (i < 54 ? slot2 : VisualInventory.visualSlot(this.handler, slot2)).getStack().copy();
      if (i < 54) {
         slot2.setStackNoCallbacks(ItemStack.EMPTY);
      }

      this.handler.setCursorStack(this.itemStack);
      this.longValue = System.currentTimeMillis() + 200L;
   }

   private int countOf(Item item3) {
      int i2 = 0;

      for (int i3 = 0; i3 < 45; i3++) {
         if (this.handler.getSlot(i3).getStack().isOf(item3)) {
            i2 += this.handler.getSlot(i3).getStack().getCount();
         }
      }

      return i2;
   }

   public SpawnerLootScreen(GenericContainerScreenHandler genericContainerScreenHandler, PlayerInventory playerInventory, Text text2) {
      this(genericContainerScreenHandler, playerInventory, text2, null);
   }

   public SpawnerLootScreen(GenericContainerScreenHandler genericContainerScreenHandler2, PlayerInventory playerInventory2, Text text3, BlockPos pos) {
      super(genericContainerScreenHandler2, playerInventory2, text3);
      this.blockPos = pos == null ? null : pos.toImmutable();
   }

   @Override
   protected void addTooltipSubmenuHandler(TooltipSubmenuHandler tooltipSubmenuHandler) {
   }

   @Override
   public void render(DrawContext context, int i4, int i5, float f) {
      if (!this.itemStack.isEmpty() && System.currentTimeMillis() >= this.longValue) {
         this.clearSlot();
      }

      if (this.flag && System.currentTimeMillis() >= this.longValue2) {
         this.flag = false;
         this.client
            .setScreen(new AuctionConfirmScreen(this.blockPos, FakeSpawnerController.getInstance().catalogAt(this.blockPos), this.intValue2, this.intValue3));
      } else {
         if (this.client.player != null) {
            this.handler.setCursorStack(this.itemStack.isEmpty() ? this.client.player.playerScreenHandler.getCursorStack() : this.itemStack);
         }

         super.render(context, i4, i5, f);
         this.drawMouseoverTooltip(context, i4, i5);
      }
   }

   @Override
   protected void drawSlot(DrawContext context2, Slot slot3, int i6, int i7) {
      if (this.intValue >= 54 && slot3.id == this.intValue && !this.itemStack.isEmpty()) {
         Slot slot4 = new Slot(SIMPLE_INVENTORY, 0, slot3.x, slot3.y);
         slot4.id = slot3.id;
         super.drawSlot(context2, slot4, i6, i7);
      } else {
         super.drawSlot(context2, slot3, i6, i7);
      }
   }

   @Override
   public boolean mouseClicked(Click click, boolean flag2) {
      if (this.itemStack.isEmpty() && !this.flag) {
         if (click.button() != 0 && click.button() != 1) {
            return true;
         } else {
            for (int i8 = 0; i8 < this.handler.slots.size(); i8++) {
               Slot slot5 = this.handler.slots.get(i8);
               int i9 = this.x + slot5.x;
               int i10 = this.y + slot5.y;
               if (!(click.x() < i9) && !(click.x() >= i9 + 16) && !(click.y() < i10) && !(click.y() >= i10 + 16)) {
                  FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
                  if (i8 < 45 && SpawnerEntityCatalog.isDropItem(slot5.getStack().getItem())) {
                     int i13 = !this.client.options.sneakKey.isPressed() && !this.client.player.isSneaking() ? 0 : 1;
                     int i14 = i13 != 0
                        ? fakeSpawnerController.shopPrice(slot5.getStack().getItem(), slot5.getStack().getCount())
                        : fakeSpawnerController.sellPrice(slot5.getStack().getItem(), click.button() == 1 ? 1 : slot5.getStack().getCount());
                     if (i14 > 0) {
                        slot5.getStack().decrement(i14);
                     }
                  } else if ((i8 == 48 || i8 == 50) && this.client.player.playerScreenHandler.getCursorStack().isEmpty()) {
                     SpawnerEntityCatalog spawnerEntityCatalog = fakeSpawnerController.catalogAt(this.blockPos);
                     int i11 = this.countOf(spawnerEntityCatalog.item);
                     int i12 = this.countOf(spawnerEntityCatalog.item2);
                     if (i11 + i12 == 0) {
                        this.takeSlot(i8);
                        if (i8 == 48) {
                           ChatMessages.show(Text.literal("Spawner has no loot").formatted(Formatting.RED), true);
                        }
                     } else if (i8 == 48) {
                        this.takeSlot(i8);
                        this.intValue2 = i11;
                        this.intValue3 = i12;
                        this.longValue2 = this.longValue + 50L;
                        this.flag = true;
                     }
                  } else if (i8 == 49 && this.client.player.playerScreenHandler.getCursorStack().isEmpty()) {
                     this.takeSlot(i8);
                  } else if (i8 < 54) {
                     fakeSpawnerController.isSellAllSlot(i8);
                  } else if (i8 >= 54
                     && !VisualInventory.visualSlot(this.handler, slot5).getStack().isEmpty()
                     && this.client.player.playerScreenHandler.getCursorStack().isEmpty()) {
                     this.takeSlot(i8);
                  }

                  if (this.client.player != null) {
                     this.handler.setCursorStack(this.itemStack.isEmpty() ? this.client.player.playerScreenHandler.getCursorStack() : this.itemStack);
                  }
                  break;
               }
            }

            return true;
         }
      } else {
         return true;
      }
   }

   @Override
   protected void onMouseClick(Slot slot6, int i15, int i16, SlotActionType slotActionType) {
   }

   @Override
   public void close() {
      this.client.setScreen(null);
      ShopPurchaseController.begin(this.blockPos);
   }

   @Override
   public void removed() {
      this.clearSlot();
   }
}
