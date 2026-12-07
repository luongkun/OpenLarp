package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.tooltip.TooltipSubmenuHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

public final class AuctionConfirmScreen extends GenericContainerScreen {
   private final BlockPos blockPos;
   private final SpawnerEntityCatalog spawnerEntityCatalog;
   private final int intValue;
   private final int intValue2;
   private final long longValue;
   private ItemStack itemStack = ItemStack.EMPTY;
   private int intValue3 = -1;
   private long longValue2;
   private boolean flag;

   public AuctionConfirmScreen(BlockPos pos, SpawnerEntityCatalog spawnerEntityCatalog2, int i, int i2) {
      super(createMenu(spawnerEntityCatalog2, i, i2), MinecraftClient.getInstance().player.getInventory(), Text.literal("Confirm Sell"));
      this.blockPos = pos == null ? null : pos.toImmutable();
      this.spawnerEntityCatalog = spawnerEntityCatalog2;
      this.intValue = i;
      this.intValue2 = i2;
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      this.longValue = fakeSpawnerController.unitPrice(spawnerEntityCatalog2.item, i) + fakeSpawnerController.unitPrice(spawnerEntityCatalog2.item2, i2);
   }

   private static GenericContainerScreenHandler createMenu(SpawnerEntityCatalog spawnerEntityCatalog3, int i3, int i4) {
      SimpleInventory simpleInventory = new SimpleInventory(27);
      simpleInventory.setStack(
         11,
         withLore(
            new ItemStack(Items.RED_STAINED_GLASS_PANE),
            Text.literal("Cancel").formatted(Formatting.WHITE),
            List.of(Text.literal("Click to cancel").formatted(Formatting.GRAY, Formatting.ITALIC))
         )
      );
      ArrayList list = new ArrayList();
      if (i4 > 0) {
         list.add(itemName(spawnerEntityCatalog3.item2, i4));
      }

      if (i3 > 0) {
         list.add(itemName(spawnerEntityCatalog3.item, i3));
      }

      simpleInventory.setStack(13, withLore(spawnerEntityCatalog3.getItemStack(), Text.literal("Loot").formatted(Formatting.WHITE), list));
      long l = FakeSpawnerController.getInstance().unitPrice(spawnerEntityCatalog3.item, i3) + FakeSpawnerController.getInstance().unitPrice(spawnerEntityCatalog3.item2, i4);
      simpleInventory.setStack(
         15,
         withLore(
            new ItemStack(Items.LIME_STAINED_GLASS_PANE),
            FakeSpawnerController.getInstance().shortPriceText(l),
            List.of(Text.literal("Click to sell items").formatted(Formatting.GRAY, Formatting.ITALIC))
         )
      );
      return new GenericContainerScreenHandler(ScreenHandlerType.GENERIC_9X3, 0, MinecraftClient.getInstance().player.getInventory(), simpleInventory, 3);
   }

   private static ItemStack withLore(ItemStack stack, Text text2, List<Text> list2) {
      stack.set(DataComponentTypes.CUSTOM_NAME, text2.copy().styled(arg -> arg.withItalic(false)));
      if (!list2.isEmpty()) {
         stack.set(DataComponentTypes.LORE, new LoreComponent(list2));
      }

      return stack;
   }

   private static Text itemName(Item item3, int i5) {
      String text3 = item3 == Items.ROTTEN_FLESH ? "Rotten Flesh" : item3.getName(new ItemStack(item3)).getString() + "s";
      return Text.literal(i5 + " ").styled(arg2 -> arg2.withColor(64648).withItalic(false)).append(Text.literal(text3).formatted(Formatting.WHITE));
   }

   @Override
   protected void addTooltipSubmenuHandler(TooltipSubmenuHandler tooltipSubmenuHandler) {
   }

   private void confirm() {
      this.handler.setCursorStack(ItemStack.EMPTY);
      this.client.setScreen(null);
      FakeSpawnerController.getInstance().openSpawnerMenu(this.blockPos);
   }

   @Override
   public void render(DrawContext context, int i6, int i7, float f) {
      if (!this.itemStack.isEmpty() && System.currentTimeMillis() >= this.longValue2) {
         if (this.flag) {
            this.confirm();
            return;
         }

         this.handler.getSlot(this.intValue3).setStackNoCallbacks(this.itemStack);
         this.itemStack = ItemStack.EMPTY;
      }

      this.handler.setCursorStack(this.itemStack.isEmpty() ? this.client.player.playerScreenHandler.getCursorStack() : this.itemStack);
      super.render(context, i6, i7, f);
      this.drawMouseoverTooltip(context, i6, i7);
   }

   @Override
   public boolean mouseClicked(Click click, boolean flag2) {
      if (this.itemStack.isEmpty() && (click.button() == 0 || click.button() == 1)) {
         for (int i8 : new int[]{11, 13, 15}) {
            Slot slot2 = this.handler.getSlot(i8);
            int i9 = this.x + slot2.x;
            int i10 = this.y + slot2.y;
            if (!(click.x() < i9) && !(click.x() >= i9 + 16) && !(click.y() < i10) && !(click.y() >= i10 + 16)) {
               if (i8 == 11) {
                  this.confirm();
                  return true;
               }

               if (i8 == 15) {
                  if (this.longValue <= 0L) {
                     ChatMessages.show(Text.literal("Spawner loot price unavailable").formatted(Formatting.RED), true);
                     return true;
                  }

                  FakeSpawnerController.getInstance().addLoot(this.blockPos, this.spawnerEntityCatalog.item, this.intValue);
                  FakeSpawnerController.getInstance().addLoot(this.blockPos, this.spawnerEntityCatalog.item2, this.intValue2);
                  FakePaymentNotice.schedule(this.longValue);
                  this.flag = true;
               }

               this.intValue3 = i8;
               this.itemStack = slot2.getStack().copy();
               slot2.setStackNoCallbacks(ItemStack.EMPTY);
               this.handler.setCursorStack(this.itemStack);
               this.longValue2 = System.currentTimeMillis() + 200L;
               return true;
            }
         }

         return true;
      } else {
         return true;
      }
   }

   @Override
   protected void onMouseClick(Slot slot3, int i11, int i12, SlotActionType slotActionType) {
   }

   @Override
   public void close() {
      this.confirm();
   }

   @Override
   public void removed() {
      this.handler.setCursorStack(ItemStack.EMPTY);
   }
}
