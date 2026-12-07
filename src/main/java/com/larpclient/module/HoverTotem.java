package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.TotemClickPlanner;
import com.larpclient.ViewController;
import com.larpclient.VisualInventory;
import com.larpclient.mixin.ClientPlayerEntityAccessor;
import com.larpclient.mixin.HandledScreenAccessor;
import java.util.Set;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.PlayerInput;

public final class HoverTotem extends Module {
   private static HoverTotem hoverTotem;
   private final BooleanSetting hotbarRefill = this.addSetting(
      new BooleanSetting("Hotbar Refill", "After filling the offhand, move hovered totems into the chosen hotbar slot", false)
   );
   private final NumberSetting hotbarSlot = this.addSetting(
      new NumberSetting("Hotbar Slot", "Hotbar slot to refill, replacing its current item when needed", 1.0, 1.0, 9.0, 1.0)
   );

   public HoverTotem() {
      super("HoverTotem", "Move hovered totems into your offhand or chosen hotbar slot", Category.COMBAT, -1);
      this.hotbarSlot.visibleWhen(this.hotbarRefill::getValue);
      hoverTotem = this;
   }

   public static HoverTotem getHoverTotem() {
      return hoverTotem;
   }

   @Override
   public String getDisplayName() {
      return "Hover Totem";
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onEnable() {
      ClientLog.debug("HoverTotem", "Ready for native container hover swaps; AutoTotem has priority");
   }

   @Override
   public void onTick() {
      if (this.isInGame()
         && mc.interactionManager != null
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && !mc.player.isInCreativeMode()
         && !ViewController.isFreecam()
         && mc.isWindowFocused()
         && mc.currentScreen instanceof HandledScreen handledScreen
         && !AutoTotem.isIdle()) {
         ClientPlayerEntityAccessor clientPlayerEntityAccessor = (ClientPlayerEntityAccessor)mc.player;
         PlayerInput playerInput = clientPlayerEntityAccessor.larpLastSentInput();
         if (playerInput != null
            && TotemClickPlanner.isIdle(clientPlayerEntityAccessor.larpWasSprinting(), playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), playerInput.jump(), playerInput.sneak())) {
            ScreenHandler screenHandler = handledScreen.getScreenHandler();
            if (screenHandler == mc.player.currentScreenHandler
               && screenHandler.canUse(mc.player)
               && screenHandler.getCursorStack().isEmpty()
               && mc.player.playerScreenHandler.getCursorStack().isEmpty()) {
               Slot slot2 = ((HandledScreenAccessor)handledScreen).larpHoveredSlot();
               Slot slot3 = findTotem(screenHandler, slot2);
               if (slot3 != null && slot3.isEnabled() && !slot3.disablesDynamicDisplay() && slot3.canTakeItems(mc.player)) {
                  int i = this.hotbarSlot.getValue().intValue();
                  int i2 = slot3.inventory == mc.player.getInventory() ? slot3.getIndex() : -1;
                  TotemClickPlanner.Click click = TotemClickPlanner.plan(
                     slot3.id,
                     slot3.getStack().isOf(Items.TOTEM_OF_UNDYING),
                     i2,
                     mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING),
                     this.hotbarRefill.getValue(),
                     i,
                     mc.player.getInventory().getStack(i - 1).isOf(Items.TOTEM_OF_UNDYING)
                  );
                  if (click != null && this.canSwap(screenHandler, click.button())) {
                     ItemStack stack = mc.player.getInventory().getStack(click.button());
                     if (stack.isEmpty() || slot3.canInsert(stack) && stack.getCount() <= slot3.getMaxItemCount(stack)) {
                        mc.interactionManager.clickSlot(screenHandler.syncId, click.menuSlot(), click.button(), SlotActionType.SWAP, mc.player);
                        ClientLog.debug(
                           "HoverTotem",
                           "Swapped hovered menu slot {} to {} in container {}",
                           click.menuSlot(),
                           click.button() == 40 ? "offhand" : "hotbar " + (click.button() + 1),
                           screenHandler.syncId
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static Slot findTotem(ScreenHandler screenHandler2, Slot slot4) {
      if (slot4 != null && slot4.getStack().isOf(Items.TOTEM_OF_UNDYING) && !VisualInventory.isHiddenSlot(slot4) && slot4.id >= 0 && slot4.id < screenHandler2.slots.size()) {
         Slot slot5 = screenHandler2.slots.get(slot4.id);
         if (slot5 != slot4 && !(slot4 instanceof VisualInventory.SlotImpl)) {
            return null;
         } else {
            return slot5.inventory == slot4.inventory && slot5.getIndex() == slot4.getIndex() && ItemStack.areEqual(slot5.getStack(), slot4.getStack()) ? slot5 : null;
         }
      } else {
         return null;
      }
   }

   private boolean canSwap(ScreenHandler screenHandler3, int i3) {
      if (i3 != 40 && VisualInventory.isActive()) {
         for (Slot slot6 : screenHandler3.slots) {
            if (slot6.inventory == mc.player.getInventory() && slot6.getIndex() == i3) {
               Slot slot7 = VisualInventory.visualSlot(screenHandler3, slot6);
               return slot7.id == slot6.id && !VisualInventory.isHiddenSlot(slot7) && ItemStack.areEqual(slot7.getStack(), slot6.getStack());
            }
         }

         return false;
      } else {
         return true;
      }
   }
}
