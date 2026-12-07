package com.larpclient.mixin.fakespawner;

import com.larpclient.AuctionMenuText;
import com.larpclient.ChatMessages;
import com.larpclient.FakePaymentNotice;
import com.larpclient.FakeSpawnerController;
import com.larpclient.VisualInventory;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Set;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({HandledScreen.class})
public abstract class HandledScreenMixin {
   @Shadow
   protected ScreenHandler handler;
   @Shadow
   protected Slot focusedSlot;
   @Shadow
   @Final
   protected Set<Slot> cursorDragSlots;

   @ModifyVariable(
      method = {"drawSlot(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/screen/slot/Slot;II)V"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private Slot modifyVarDrawSlot(Slot slot2) {
      return VisualInventory.visualSlot(this.handler, slot2);
   }

   @Inject(
      method = {"getSlotAt(DD)Lnet/minecraft/screen/slot/Slot;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetSlotAt(double d, double d2, CallbackInfoReturnable<Slot> callbackInfoReturnable) {
      if (callbackInfoReturnable.getReturnValue() != null) {
         callbackInfoReturnable.setReturnValue(VisualInventory.visualSlotFor(this.handler, (Slot)callbackInfoReturnable.getReturnValue(), this.cursorDragSlots));
      }
   }

   @WrapOperation(
      method = {"drawSlot(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/screen/slot/Slot;II)V", "renderCursorStack(Lnet/minecraft/client/gui/DrawContext;II)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemStack;copyWithCount(I)Lnet/minecraft/item/ItemStack;"
      )}
   )
   private ItemStack wrapDrawSlot(ItemStack stack, int i, Operation<ItemStack> operation2) {
      return FakeSpawnerController.getInstance().debugStack(stack, (ItemStack)operation2.call(new Object[]{stack, i}));
   }

   @Inject(
      method = {"drawSlots(Lnet/minecraft/client/gui/DrawContext;II)V"},
      at = {@At("TAIL")}
   )
   private void onDrawSlots(DrawContext context, int i2, int i3, CallbackInfo callbackInfo) {
      if (this.focusedSlot != null) {
         this.focusedSlot = VisualInventory.visualSlot(this.handler, this.focusedSlot);
      }
   }

   @Inject(
      method = {"onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnMouseClick(Slot slot3, int i4, int i5, SlotActionType slotActionType, CallbackInfo callbackInfo2) {
      if (VisualInventory.isLocked()) {
         callbackInfo2.cancel();
      } else if (slotActionType == SlotActionType.PICKUP && FakeSpawnerController.getInstance().interceptPickup(this.handler, slot3, i5)) {
         callbackInfo2.cancel();
      } else if (VisualInventory.isHiddenSlot(slot3)) {
         ChatMessages.show(Text.literal("This slot is reserved or awaiting real items. Free a physical slot or finish the operation first."), true);
         callbackInfo2.cancel();
      } else if (slotActionType == SlotActionType.PICKUP_ALL && FakeSpawnerController.getInstance().isHiddenStack(this.handler.getCursorStack())) {
         ChatMessages.show(Text.literal("These backing stacks are reserved by placed spawners. Move visible stacks individually."), true);
         callbackInfo2.cancel();
      } else if (slotActionType == SlotActionType.SWAP && i5 >= 0 && i5 < 9 && VisualInventory.isActive()) {
         VisualInventory.swapToHotbar(this.handler, slot3, i5);
         callbackInfo2.cancel();
      } else {
         if (slotActionType == SlotActionType.QUICK_MOVE) {
            FakeSpawnerController.getInstance().onSlotChanged(slot3);
         }

         if (slotActionType == SlotActionType.SWAP && slot3 != null && slot3.getStack().isOf(Items.BONE) && i5 >= 0 && i5 < 9) {
            FakeSpawnerController.getInstance().setPreviewSlot(VisualInventory.mapSlot(i5));
         }

         FakeSpawnerController.getInstance().onSlotUpdate(this.handler, slot3);
         VisualInventory.onSlotClick(slot3);
      }
   }

   @Inject(
      method = {"removed()V"},
      at = {@At("HEAD")}
   )
   private void onRemoved(CallbackInfo callbackInfo3) {
      FakeSpawnerController.getInstance().onSaleConfirmed(((Screen)((Screen) (Object) this)).getTitle(), this.handler);
   }

   @Inject(
      method = {"onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V"},
      at = {@At("HEAD")}
   )
   private void onOnMouseClick2(Slot slot4, int i6, int i7, SlotActionType slotActionType2, CallbackInfo callbackInfo4) {
      if (slot4 != null && slotActionType2 == SlotActionType.PICKUP && AuctionMenuText.isSellSlot(slot4.getStack())) {
         long l = AuctionMenuText.inventoryWorth();
         if (l > 0L) {
            FakePaymentNotice.schedule(l);
         }
      }
   }
}
