package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.CombatState;
import com.larpclient.TotemSwapPlanner;
import com.larpclient.ViewController;
import com.larpclient.mixin.ClientPlayerEntityAccessor;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class AutoTotem extends Module {
   private static AutoTotem autoTotem;
   private Object lock;
   private Object lock2;
   private long longValue = Long.MIN_VALUE;
   private final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "When to protect your offhand", "Health", "Health", "Always"));
   private final NumberSetting health = this.addSetting(
      new NumberSetting("Health", "Equip at or below this health; an empty offhand is always protected", 10.0, 1.0, 20.0, 0.5)
   );
   private final BooleanSetting includeAbsorption = this.addSetting(
      new BooleanSetting("Include Absorption", "Count absorption hearts when comparing health", false)
   );
   private final ModeSetting swapMode = this.addSetting(new ModeSetting("Swap Mode", "Route from inventory to offhand", "Direct", "Direct", "Hotbar"));
   private final ModeSetting swapStyle = this.addSetting(
      new ModeSetting(
         "Swap Style", "Legit stops and clicks like a player in the inventory; Instant clicks at once and gets flagged", "Legit", "Legit", "Instant"
      )
   );
   private final NumberSetting y = this.addSetting(
      new NumberSetting("Click Delay", "Shortest pause in milliseconds before each legit inventory step", 100.0, 0.0, 1000.0, 10.0)
   );
   private final NumberSetting clickDelayMax = this.addSetting(
      new NumberSetting("Click Delay Max", "Longest pause in milliseconds before each legit inventory step", 200.0, 0.0, 1000.0, 10.0)
   );
   private final BooleanSetting offhandKey = this.addSetting(
      new BooleanSetting("Offhand Key", "Equip hotbar totems with the swap hands key, which works while moving", true)
   );
   private final BooleanSetting openInventory = this.addSetting(
      new BooleanSetting("Open Inventory", "Show the inventory during legit clicks, which also stops camera turns", false)
   );
   private final NumberSetting delay = this.addSetting(new NumberSetting("Delay", "Milliseconds before equipping", 0.0, 0.0, 1000.0, 10.0));
   private final NumberSetting randomDelay = this.addSetting(
      new NumberSetting("Random Delay", "Maximum additional milliseconds, sampled once per equip", 0.0, 0.0, 1000.0, 10.0)
   );
   private final BooleanSetting hotbarRefill = this.addSetting(
      new BooleanSetting("Hotbar Refill", "Keep spare totems in empty hotbar slots without replacing items", false)
   );
   private final NumberSetting hotbarReserves = this.addSetting(
      new NumberSetting("Hotbar Reserves", "Desired number of hotbar slots holding spare totems", 1.0, 1.0, 9.0, 1.0)
   );
   private final BooleanSetting inInventory = this.addSetting(
      new BooleanSetting("In Inventory", "Allow swaps in the survival inventory when the cursor is empty", true)
   );
   private final TotemSwapPlanner.ClickThrottle clickThrottle = new TotemSwapPlanner.ClickThrottle();
   private final TotemSwapPlanner.InventorySession inventorySession = new TotemSwapPlanner.InventorySession();
   private final TotemSwapPlanner.OffhandRestore offhandRestore = new TotemSwapPlanner.OffhandRestore();
   private ClientPlayerEntity clientPlayerEntity;
   private Object lock3;
   private Screen screen;
   private boolean flag;

   public AutoTotem() {
      super("AutoTotem", "Automatically equip offhand totems", Category.COMBAT, -1);
      autoTotem = this;
      this.health.visibleWhen(() -> this.mode.is("Health"));
      this.includeAbsorption.visibleWhen(() -> this.mode.is("Health"));
      this.hotbarReserves.visibleWhen(this.hotbarRefill::getValue);
      this.y.linkRange(this.clickDelayMax).displayName("Click Delay");
      this.y.visibleWhen(() -> this.swapStyle.is("Legit"));
      this.clickDelayMax.visibleWhen(() -> this.swapStyle.is("Legit"));
      this.offhandKey.visibleWhen(() -> this.swapStyle.is("Legit"));
      this.openInventory.visibleWhen(() -> this.swapStyle.is("Legit"));
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onEnable() {
      this.clickThrottle.reset();
      this.lock = this.lock2 = null;
      this.resetAll();
   }

   @Override
   public void onDisable() {
      this.finish("module disabled", true);
      this.clickThrottle.reset();
      this.lock = this.lock2 = null;
   }

   public static boolean isSwapping(ClientPlayerEntity player2) {
      if (autoTotem != null && autoTotem.isEnabled()) {
         AutoTotem autoTotem2 = autoTotem;
         return autoTotem2 != null && player2 != null && autoTotem2.inventorySession.isActive() && autoTotem2.clientPlayerEntity == player2 && autoTotem2.isRuntimeActive();
      } else {
         return false;
      }
   }

   public static boolean isIdle() {
      return checkState(false);
   }

   public static boolean isActive() {
      return checkState(true);
   }

   private static boolean checkState(boolean flag2) {
      AutoTotem autoTotem3 = autoTotem;
      if (autoTotem3 != null && autoTotem3.isRuntimeActive()) {
         MinecraftClient client2 = getMc();
         ClientPlayerEntity player3 = client2.player;
         if (player3 == null || autoTotem3.clientPlayerEntity != player3 || !autoTotem3.offhandRestore.isActive() && (!autoTotem3.inventorySession.isActive() || flag2)) {
            if (player3 != null
               && client2.world != null
               && player3.isAlive()
               && !player3.isSpectator()
               && !ViewController.isFreecam()
               && player3.currentScreenHandler == player3.playerScreenHandler
               && player3.playerScreenHandler.getCursorStack().isEmpty()
               && (client2.currentScreen == null || autoTotem3.inInventory.getValue() && client2.currentScreen instanceof InventoryScreen)) {
               if (flag2 && !autoTotem3.swapMode.is("Hotbar")) {
                  return false;
               } else if (autoTotem3.lock == player3 && autoTotem3.lock2 == client2.world && Util.getMeasuringTimeMs() - autoTotem3.longValue < 100L) {
                  return true;
               } else {
                  boolean flag3 = TotemSwapPlanner.needsTotem(
                     player3.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING),
                     player3.getOffHandStack().isEmpty(),
                     autoTotem3.mode.is("Always"),
                     player3.getHealth(),
                     player3.getAbsorptionAmount(),
                     autoTotem3.includeAbsorption.getValue(),
                     autoTotem3.health.getValue()
                  );
                  long l = 0L;
                  int i = 0;

                  for (int i2 = 0; i2 < 36; i2++) {
                     ItemStack stack = player3.getInventory().getStack(i2);
                     if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
                        l |= 1L << i2;
                     } else if (i2 < 9 && stack.isEmpty()) {
                        i |= 1 << i2;
                     }
                  }

                  return TotemSwapPlanner.planMove(
                        l, i, flag3, autoTotem3.swapMode.is("Hotbar"), autoTotem3.hotbarRefill.getValue(), autoTotem3.hotbarReserves.getValue().intValue()
                     )
                     != null;
               }
            } else {
               return false;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public void onTick() {
      if (this.clientPlayerEntity != null && (this.clientPlayerEntity != mc.player || this.lock3 != mc.world)) {
         ClientLog.debug("AutoTotem", "Player or world changed during a swap; state dropped without packets");
         this.resetAll();
      }

      if (this.isInGame()
         && mc.interactionManager != null
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && !ViewController.isFreecam()
         && mc.player.currentScreenHandler == mc.player.playerScreenHandler
         && mc.player.playerScreenHandler.getCursorStack().isEmpty()
         && this.isAllowedScreen(mc.currentScreen)) {
         long l2 = Util.getMeasuringTimeMs();
         boolean flag4 = this.flag;
         this.flag = mc.player.isUsingItem();
         if (this.offhandRestore.isActive()) {
            this.tickRestore(l2, flag4);
         } else if (this.inventorySession.isActive()) {
            this.tickSession(l2);
         } else {
            boolean flag5 = this.needsTotem();
            if (!flag5) {
               this.clickThrottle.clearPending();
            }

            TotemSwapPlanner.SlotMove slotMove = this.planMove(flag5);
            if (slotMove == null) {
               this.clickThrottle.clearPending();
            } else {
               if (!flag5) {
                  if (!this.clickThrottle.isReady(l2)) {
                     return;
                  }
               } else {
                  double d;
                  int i3 = !this.clickThrottle.hasPending() && ((d = this.randomDelay.getValue() - 0.0) == 0.0 ? 0 : (d < 0.0 ? -1 : 1)) > 0
                     ? ThreadLocalRandom.current().nextInt(this.randomDelay.getValue().intValue() + 1)
                     : 0;
                  if (!this.clickThrottle.canClick(l2, this.delay.getValue().intValue() + i3)) {
                     return;
                  }
               }

               if (!this.isMovable(slotMove)) {
                  this.clickThrottle.clearPending();
               } else if (this.swapStyle.is("Legit")) {
                  this.performMove(l2, slotMove, flag5);
               } else {
                  PlayerScreenHandler playerScreenHandler2 = mc.player.playerScreenHandler;
                  mc.interactionManager.clickSlot(playerScreenHandler2.syncId, slotMove.menuSlot(), slotMove.button(), SlotActionType.SWAP, mc.player);
                  this.lock = mc.player;
                  this.lock2 = mc.world;
                  this.longValue = l2;
                  this.clickThrottle.recordClick(l2, slotMove.equips());
               }
            }
         }
      } else {
         this.finish("context changed", true);
         this.clickThrottle.clearPending();
      }
   }

   private void performMove(long l3, TotemSwapPlanner.SlotMove slotMove2, boolean flag6) {
      Screen screen2 = mc.currentScreen;
      if (slotMove2.equips() && slotMove2.source() < 9 && this.offhandKey.getValue() && screen2 == null) {
         if (!mc.player.isUsingItem()) {
            this.clientPlayerEntity = mc.player;
            this.lock3 = mc.world;
            int i5 = mc.player.getInventory().getSelectedSlot();
            this.offhandRestore.begin(l3, i5, slotMove2.source(), this.clickDelay());
            ClientLog.debug("AutoTotem", "Swap hands route: hotbar {} to offhand, selected slot {}", slotMove2.source() + 1, i5 + 1);
            this.tickRestore(l3, mc.player.isUsingItem());
         }
      } else if (flag6 || screen2 != null || this.isStandingStill()) {
         this.clientPlayerEntity = mc.player;
         this.lock3 = mc.world;
         int i4 = screen2 == null ? 1 : 0;
         this.inventorySession.tick(l3, i4 != 0);
         if (i4 != 0 && this.openInventory.getValue()) {
            this.screen = new InventoryScreen(mc.player);
            mc.setScreen(this.screen);
         }

         ClientLog.debug(
            "AutoTotem",
            "Inventory visit for {} from slot {}: {}, waiting for idle input and no sprint",
            flag6 ? "equip" : "refill",
            slotMove2.source(),
            i4 != 0 ? (this.openInventory.getValue() ? "opened the inventory" : "silent visit") : "player inventory already open"
         );
         this.tickSession(l3);
      }
   }

   private void tickSession(long l4) {
      if (this.screen != null && mc.currentScreen != this.screen) {
         ClientLog.debug("AutoTotem", "Opened inventory was closed after {} clicks; visit ended", this.inventorySession.getSlot());
         this.screen = null;
         this.inventorySession.clearClose();
         this.resetIfIdle();
      } else if (this.inventorySession.isOpen(l4)) {
         ClientLog.warn("AutoTotem", "Inventory visit timed out in stage {}; closing and releasing input", this.inventorySession.getPhase());
         this.finish("timed out", true);
      } else {
         boolean flag7 = this.isStandingStill();
         switch (this.inventorySession.getPhase()) {
            case STOPPING:
               if (this.inventorySession.shouldClose(l4, flag7, this.clickDelay())) {
                  ClientLog.debug("AutoTotem", "Server has idle input and no sprint; first click after a human pause");
               }
               break;
            case CLICKING:
               if (!this.inventorySession.isTimedOut(l4, flag7)) {
                  return;
               }

               TotemSwapPlanner.SlotMove slotMove3 = this.planMove(this.needsTotem());
               if (slotMove3 != null && this.isMovable(slotMove3)) {
                  PlayerScreenHandler playerScreenHandler3 = mc.player.playerScreenHandler;
                  mc.interactionManager.clickSlot(playerScreenHandler3.syncId, slotMove3.menuSlot(), slotMove3.button(), SlotActionType.SWAP, mc.player);
                  this.lock = mc.player;
                  this.lock2 = mc.world;
                  this.longValue = l4;
                  this.clickThrottle.recordClick(l4, slotMove3.equips());
                  this.inventorySession.recordClick(l4, this.clickDelay());
                  ClientLog.debug(
                     "AutoTotem",
                     "Clicked slot {} to {} (state {})",
                     slotMove3.menuSlot(),
                     slotMove3.button() == 40 ? "offhand" : "hotbar " + (slotMove3.button() + 1),
                     playerScreenHandler3.getRevision()
                  );
                  break;
               }

               if (this.inventorySession.canClick(l4, this.clickDelay())) {
                  ClientLog.debug("AutoTotem", "Clicks done ({}); closing the inventory after a pause", this.inventorySession.getSlot());
               } else {
                  ClientLog.debug("AutoTotem", "Visit ended after {} clicks", this.inventorySession.getSlot());
                  this.abortSession();
               }

               return;
            case CLOSING:
               if (!this.inventorySession.shouldOpen(l4, flag7)) {
                  return;
               }

               this.closeInventory();
               ClientLog.debug("AutoTotem", "Closed the inventory while still; input released");
               this.abortSession();
               break;
            default:
               this.abortSession();
         }
      }
   }

   private void tickRestore(long l5, boolean flag8) {
      ClientPlayerEntity player4 = mc.player;
      PlayerInventory playerInventory = player4.getInventory();
      if (this.offhandRestore.isStale(l5)) {
         ClientLog.warn("AutoTotem", "Swap hands route timed out in stage {}", this.offhandRestore.getPhase());
         this.finish("timed out", true);
      } else if (this.offhandRestore.isReady(l5)) {
         int i6 = this.offhandRestore.getTargetSlot();
         switch (this.offhandRestore.getPhase()) {
            case SELECT:
               if (!playerInventory.getStack(i6).isOf(Items.TOTEM_OF_UNDYING) || player4.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
                  ClientLog.debug("AutoTotem", "Hotbar totem moved before selection; route cancelled");
                  this.offhandRestore.reset();
                  this.resetIfIdle();
                  return;
               }

               if (flag8 || player4.isUsingItem()) {
                  return;
               }

               playerInventory.setSelectedSlot(i6);
               this.offhandRestore.advance(l5, this.clickDelay());
               ClientLog.debug("AutoTotem", "Selected hotbar {}; swap hands follows on a later tick", i6 + 1);
               break;
            case SWAP:
               if (playerInventory.getSelectedSlot() != i6) {
                  ClientLog.debug("AutoTotem", "Player changed the selected slot; swap hands route cancelled");
                  this.offhandRestore.reset();
                  this.resetIfIdle();
                  return;
               }

               if (player4.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) || !playerInventory.getStack(i6).isOf(Items.TOTEM_OF_UNDYING)) {
                  ClientLog.debug("AutoTotem", "Offhand or hotbar changed before swap hands; restoring the slot");
                  this.offhandRestore.advance(l5, this.clickDelay());
                  return;
               }

               if (flag8 || !CombatState.isBusy(mc, player4) || player4.handSwinging && player4.handSwingTicks < 0) {
                  return;
               }

               player4.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ORIGIN, Direction.DOWN));
               this.lock = player4;
               this.lock2 = mc.world;
               this.longValue = l5;
               this.clickThrottle.recordClick(l5, true);
               this.offhandRestore.advance(l5, this.clickDelay());
               ClientLog.debug("AutoTotem", "Pressed swap hands for hotbar {}", i6 + 1);
               break;
            case RESTORE:
               if (this.offhandRestore.isActiveFor(playerInventory.getSelectedSlot())) {
                  playerInventory.setSelectedSlot(this.offhandRestore.getSourceSlot());
                  ClientLog.debug("AutoTotem", "Restored hotbar {}", this.offhandRestore.getSourceSlot() + 1);
               } else {
                  ClientLog.debug("AutoTotem", "Player chose another slot; restore skipped");
               }

               this.offhandRestore.reset();
               this.resetIfIdle();
               break;
            default:
               this.offhandRestore.reset();
               this.resetIfIdle();
         }
      }
   }

   private void finish(String text, boolean flag9) {
      int i7 = this.clientPlayerEntity != null && this.clientPlayerEntity == mc.player && this.lock3 == mc.world ? 1 : 0;
      if (this.inventorySession.isActive()) {
         if (flag9 && i7 != 0 && this.inventorySession.isClosing() && (this.inventorySession.getSlot() > 0 || this.screen != null)) {
            this.closeInventory();
         }

         ClientLog.debug("AutoTotem", "Inventory visit stopped ({}) after {} clicks", text, this.inventorySession.getSlot());
      }

      if (this.offhandRestore.isActive()
         && i7 != 0
         && this.offhandRestore.getPhase() != TotemSwapPlanner.OffhandRestore.Phase.SELECT
         && this.offhandRestore.isActiveFor(this.clientPlayerEntity.getInventory().getSelectedSlot())) {
         this.clientPlayerEntity.getInventory().setSelectedSlot(this.offhandRestore.getSourceSlot());
         ClientLog.debug("AutoTotem", "Swap hands route stopped ({}); restored hotbar {}", text, this.offhandRestore.getSourceSlot() + 1);
      }

      this.resetAll();
   }

   private void closeInventory() {
      ClientPlayerEntity player5 = mc.player;
      if (player5 != null && player5 == this.clientPlayerEntity && player5.currentScreenHandler == player5.playerScreenHandler) {
         if (this.screen != null && mc.currentScreen == this.screen) {
            player5.closeHandledScreen();
         } else if (mc.currentScreen == null) {
            player5.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(player5.playerScreenHandler.syncId));
         }

         this.screen = null;
      }
   }

   private void abortSession() {
      this.inventorySession.clearClose();
      this.resetIfIdle();
   }

   private void resetIfIdle() {
      if (!this.inventorySession.isActive() && !this.offhandRestore.isActive()) {
         this.resetAll();
      }
   }

   private void resetAll() {
      this.inventorySession.clearClose();
      this.offhandRestore.reset();
      this.clientPlayerEntity = null;
      this.lock3 = null;
      this.screen = null;
      this.flag = false;
   }

   private boolean isAllowedScreen(Screen screen3) {
      return screen3 == null || this.screen != null && screen3 == this.screen || this.inInventory.getValue() && screen3 instanceof InventoryScreen;
   }

   private boolean isStandingStill() {
      ClientPlayerEntityAccessor clientPlayerEntityAccessor = (ClientPlayerEntityAccessor)mc.player;
      PlayerInput playerInput = clientPlayerEntityAccessor.larpLastSentInput();
      return playerInput != null
         && TotemSwapPlanner.isIdle(clientPlayerEntityAccessor.larpWasSprinting(), playerInput.forward(), playerInput.backward(), playerInput.left(), playerInput.right(), playerInput.jump(), playerInput.sneak());
   }

   private int clickDelay() {
      return TotemSwapPlanner.delayMs(this.y.getValue().intValue(), this.clickDelayMax.getValue().intValue(), ThreadLocalRandom.current().nextDouble());
   }

   private boolean needsTotem() {
      ItemStack stack2 = mc.player.getOffHandStack();
      return TotemSwapPlanner.needsTotem(
         stack2.isOf(Items.TOTEM_OF_UNDYING),
         stack2.isEmpty(),
         this.mode.is("Always"),
         mc.player.getHealth(),
         mc.player.getAbsorptionAmount(),
         this.includeAbsorption.getValue(),
         this.health.getValue()
      );
   }

   private TotemSwapPlanner.SlotMove planMove(boolean flag10) {
      long l6 = 0L;
      int i8 = 0;

      for (int i9 = 0; i9 < 36; i9++) {
         ItemStack stack3 = mc.player.getInventory().getStack(i9);
         if (stack3.isOf(Items.TOTEM_OF_UNDYING)) {
            l6 |= 1L << i9;
         } else if (i9 < 9 && stack3.isEmpty()) {
            i8 |= 1 << i9;
         }
      }

      return TotemSwapPlanner.planMove(l6, i8, flag10, this.swapMode.is("Hotbar"), this.hotbarRefill.getValue(), this.hotbarReserves.getValue().intValue());
   }

   private boolean isMovable(TotemSwapPlanner.SlotMove slotMove4) {
      Slot slot2 = mc.player.playerScreenHandler.getSlot(slotMove4.menuSlot());
      return slot2.getStack().isOf(Items.TOTEM_OF_UNDYING)
         && slot2.canTakeItems(mc.player)
         && slot2.canInsert(slotMove4.equips() ? mc.player.getOffHandStack() : ItemStack.EMPTY)
         && (slotMove4.equips() || mc.player.getInventory().getStack(slotMove4.button()).isEmpty());
   }
}
