package com.larpclient.module;

import com.larpclient.AuctionItemSelectionPanel;
import com.larpclient.AuctionSaleConfirmation;
import com.larpclient.ClientLog;
import com.larpclient.LarpClient;
import com.larpclient.SelectionSettings;
import com.larpclient.ShopMenuMacro;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class AutoSell extends Module {
   private static final int INT_VALUE = 100;
   private static AutoSell autoSell;
   private final TextSetting menuTitle = this.addSetting(new TextSetting("Menu Title", "Exact sell-menu title, ignoring case and surrounding spaces", "Sell"));
   private final NumberSetting minCycleDelay = this.delay("Min Cycle Delay", "Minimum ticks between inventory cycles", 1);
   private final NumberSetting x = this.delay("Max Cycle Delay", "Maximum ticks between inventory cycles", 3);
   private final NumberSetting minClickDelay = this.delay("Min Click Delay", "Archived reference preference; transfers wait for server acknowledgment", 1);
   private final NumberSetting maxClickDelay = this.delay("Max Click Delay", "Archived reference preference; transfers wait for server acknowledgment", 3);
   private final NumberSetting menuOpenWait = this.delay("Menu Open Wait", "Ticks before the additional 20-tick server-response grace period", 3);
   private final BooleanSetting randomizeDelays = this.bool("Randomize Delays", "Random cycle range and source pause jitter", true);
   private final BooleanSetting showMessages = this.bool("Show Messages", "Report menu opening, transfers, sell clicks and recovery", true);
   private final BooleanSetting showStats = this.bool("Show Stats", "Report attempted confirmations and acknowledged transfers when stopped", true);
   private final BooleanSetting backgroundMode = this.bool("Background Mode", "Archived source preference", true);
   private final ModeSetting itemMode = this.addSetting(
      new ModeSetting(
         "Item Mode",
         "Choose selected items or explicitly allow all inventory items; exclusions always win",
         SelectionSettings.STRINGS.getFirst(),
         SelectionSettings.STRINGS.toArray(String[]::new)
      )
   );
   private final BooleanSetting protectHotbar = this.bool("Protect Hotbar", "Keep items in the nine hotbar slots", true);
   private final BooleanSetting protectNamedItems = this.bool("Protect Named Items", "Keep items with a custom name", true);
   private final BooleanSetting protectEnchantedItems = this.bool("Protect Enchanted Items", "Keep enchanted items and enchanted books", true);
   private final BooleanSetting protectFilledContainers = this.bool("Protect Filled Containers", "Keep containers and bundles that contain items", true);
   private final TextSetting selectionVersion = this.hiddenText("Selection Version", "1");
   private final TextSetting selectionError = this.hiddenText("Selection Error", "");
   private final List<TextSetting> textSettings = new ArrayList<>();
   private final List<TextSetting> textSettings2 = new ArrayList<>();
   private final ShopMenuMacro shopMenuMacro = new ShopMenuMacro();
   private Object lock;
   private Object z;
   private Object lock2;
   private GenericContainerScreenHandler genericContainerScreenHandler;
   private final Map<Integer, ItemStack> itemStackByInteger = new LinkedHashMap<>();
   private Map<AuctionSaleConfirmation.Key, Integer> integerByKey = Map.of();
   private Map<AuctionSaleConfirmation.Key, Integer> integerByKey2 = Map.of();
   private AuctionSaleConfirmation.Snapshot snapshot;
   private ItemStack itemStack = ItemStack.EMPTY;
   private int intValue;
   private int intValue2 = -1;
   private int intValue3;
   private int intValue4;
   private int intValue5;
   private int intValue6;
   private int intValue7;
   private int intValue8;
   private long longValue;
   private long longValue2;
   private long longValue3;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private SelectionSettings.Verdict verdict;

   public AutoSell() {
      super("Auto Sell", "Sell chosen inventory items through a validated server sell menu", Category.PLAYER, -1);
      autoSell = this;
      this.minClickDelay.visibleWhen(() -> false);
      this.maxClickDelay.visibleWhen(() -> false);
      this.backgroundMode.visibleWhen(() -> false);

      for (int i = 0; i < 32; i++) {
         this.textSettings.add(this.hiddenText(SelectionSettings.selectedKey(i), ""));
         this.textSettings2.add(this.hiddenText(SelectionSettings.excludedKey(i), ""));
      }

      for (Setting setting : this.getSettings()) {
         if (SelectionSettings.keys().contains(setting.getName())) {
            this.trackChanges(setting);
         }
      }
   }

   private void trackChanges(Setting setting2) {
      setting2.onChanged(arg -> {
         this.verdict = null;
         this.longValue2++;
      });
   }

   private TextSetting hiddenText(String text2, String text3) {
      TextSetting textSetting = this.addSetting(new TextSetting(text2, "Auto Sell item selection data", text3));
      textSetting.visibleWhen(() -> false);
      return textSetting;
   }

   private NumberSetting delay(String text4, String text5, int i2) {
      return this.addSetting(new NumberSetting(text4, text5, i2, 0.0, 20.0, 1.0));
   }

   private BooleanSetting bool(String text6, String text7, boolean flag4) {
      return this.addSetting(new BooleanSetting(text6, text7, flag4));
   }

   public List<Setting<?>> getMenuTitle() {
      return List.of(this.menuTitle, this.menuOpenWait);
   }

   public List<Setting<?>> selectionSettings() {
      return List.of(this.minCycleDelay, this.x, this.minClickDelay, this.maxClickDelay, this.randomizeDelays);
   }

   public List<Setting<?>> displaySettings() {
      return List.of(this.showMessages, this.showStats, this.backgroundMode);
   }

   public List<Setting<?>> timingSettings() {
      return List.of(this.itemMode, this.protectHotbar, this.protectNamedItems, this.protectEnchantedItems, this.protectFilledContainers);
   }

   public SelectionSettings.Verdict getVerdict() {
      if (this.verdict == null) {
         LinkedHashMap map = new LinkedHashMap();

         for (Setting setting3 : this.getSettings()) {
            if (SelectionSettings.keys().contains(setting3.getName())) {
               map.put(setting3.getName(), setting3.getValue());
            }
         }

         this.verdict = SelectionSettings.parse(map);
      }

      return this.verdict;
   }

   public String summary() {
      SelectionSettings.Verdict verdict2 = this.getVerdict();
      if (!verdict2.error().isEmpty()) {
         return verdict2.error();
      } else {
         long l = verdict2.selected().stream().filter(arg2 -> !Registries.ITEM.containsId(Identifier.of(arg2))).count();
         return verdict2.mode()
            + ": "
            + verdict2.selected().size()
            + " selected, "
            + verdict2.excluded().size()
            + " excluded"
            + (l == 0L ? "" : ", " + l + " unavailable")
            + (verdict2.needsSelection() ? ". Choose items to begin." : "");
      }
   }

   public Set<String> itemsFor(boolean flag5) {
      return flag5 ? this.getVerdict().excluded() : this.getVerdict().selected();
   }

   public void setSelection(boolean flag6, Collection<String> items2) {
      List list = SelectionSettings.validateItems(items2);
      List list2 = flag6 ? this.textSettings2 : this.textSettings;
      if (!this.getVerdict().error().isEmpty()) {
         this.itemMode.setValue(SelectionSettings.STRINGS.getFirst());

         for (TextSetting textSetting2 : this.textSettings) {
            textSetting2.setText("");
         }

         for (TextSetting textSetting3 : this.textSettings2) {
            textSetting3.setText("");
         }

         this.protectHotbar.setValue(true);
         this.protectNamedItems.setValue(true);
         this.protectEnchantedItems.setValue(true);
         this.protectFilledContainers.setValue(true);
      }

      for (int i3 = 0; i3 < list2.size(); i3++) {
         ((TextSetting)list2.get(i3)).setText(i3 < list.size() ? (String)list.get(i3) : "");
      }

      this.selectionVersion.setText("1");
      this.selectionError.setText("");
   }

   public void openSelection(Screen screen2, boolean flag7) {
      getMc().setScreen(new AuctionItemSelectionPanel(screen2, this, flag7));
   }

   public void toggleHeld(boolean flag8) {
      if (this.isInGame() && !mc.player.getMainHandStack().isEmpty()) {
         LinkedHashSet linkedHashSet = new LinkedHashSet<>(this.itemsFor(flag8));
         linkedHashSet.add(itemId(mc.player.getMainHandStack()));
         this.setSelection(flag8, linkedHashSet);
         this.save();
      } else {
         throw new IllegalArgumentException("Hold an item first.");
      }
   }

   public void clearSelection(boolean flag9) {
      this.setSelection(flag9, Set.of());
      this.save();
   }

   public void save() {
      LarpClient larpClient = LarpClient.getInstance();
      if (larpClient != null && larpClient.getProfileManager() != null) {
         larpClient.getProfileManager().saveRecovery();
      }
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      if (!this.isRuntimeActive()) {
         return "Idle";
      } else {
         SelectionSettings.Verdict verdict3 = this.getVerdict();
         if (!verdict3.error().isEmpty()) {
            return "Repair item selection";
         } else if (verdict3.needsSelection()) {
            return "Choose items to begin";
         } else if (this.snapshot != null) {
            return "Waiting for item transfer";
         } else if (this.flag2) {
            return "Waiting for sale response";
         } else {
            return switch (this.shopMenuMacro.getStage()) {
               case WAIT_MENU_OPEN -> "Waiting for Sell menu";
               case FILLING_ITEMS, POST_FILL_WAIT -> "Filling Sell menu";
               case CLICK_SELL, POST_SELL_WAIT -> "Confirming selected items";
               default -> "Waiting for eligible items";
            };
         }
      }
   }

   @Override
   public void onEnable() {
      this.reset();
      if (this.isInGame() && mc.player.networkHandler != null) {
         this.lock = mc.player;
         this.z = mc.world;
         this.lock2 = mc.player.networkHandler;
         this.longValue = System.nanoTime();
         this.longValue3 = this.longValue2;
         this.info(this.getVerdict().needsSelection() ? "Choose items to begin; no /sell command will be sent." : "Auto Sell activated.");
         ClientLog.debug(
            "AutoSell", "Activated with policy={}, selected={}, excluded={}", this.itemMode.getValue(), this.itemsFor(false).size(), this.itemsFor(true).size()
         );
      }
   }

   @Override
   public void onDisable() {
      if (this.longValue != 0L && this.showStats.getValue() && this.isInGame()) {
         this.message(
            "Auto Sell stopped: "
               + this.intValue5
               + " confirmation attempts, "
               + this.intValue6
               + " empty-menu acknowledgments, "
               + this.intValue4
               + " acknowledged stack transfers."
         );
      }

      if (this.integerByKey.isEmpty()
         && this.snapshot == null
         && !this.flag2
         && (this.genericContainerScreenHandler == null || this.sellSlotCounts(this.genericContainerScreenHandler).isEmpty())) {
         this.closeMenu();
      }

      this.reset();
   }

   private void reset() {
      this.shopMenuMacro.reset();
      this.lock = this.z = this.lock2 = null;
      this.genericContainerScreenHandler = null;
      this.itemStackByInteger.clear();
      this.integerByKey = this.integerByKey2 = Map.of();
      this.snapshot = null;
      this.itemStack = ItemStack.EMPTY;
      this.intValue2 = -1;
      this.intValue3 = this.intValue4 = this.intValue5 = this.intValue6 = this.intValue7 = this.intValue8 = 0;
      this.flag = this.flag2 = this.flag3 = false;
      this.longValue = 0L;
   }

   @Override
   public void onTick() {
      if (this.isInGame() && mc.player.networkHandler != null) {
         if (mc.player != this.lock || mc.world != this.z || mc.player.networkHandler != this.lock2) {
            this.reset();
            this.onEnable();
         } else if (!mc.player.isAlive()) {
            this.stop("Player is no longer alive; sale cancelled.");
         } else {
            SelectionSettings.Verdict verdict4 = this.getVerdict();
            if (!verdict4.error().isEmpty()) {
               this.stop(verdict4.error());
            } else {
               if (this.longValue2 != this.longValue3) {
                  if (this.genericContainerScreenHandler != null || this.flag) {
                     this.stop("Item selection changed during a sale. Review the menu before restarting.");
                     return;
                  }

                  this.longValue3 = this.longValue2;
               }

               GenericContainerScreenHandler genericContainerScreenHandler2 = this.getGenericContainerScreenHandler();
               if (this.genericContainerScreenHandler != null && genericContainerScreenHandler2 != this.genericContainerScreenHandler) {
                  if (this.flag2 && this.flag3 && genericContainerScreenHandler2 == null && mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
                     AuctionSaleConfirmation.Decision decision = AuctionSaleConfirmation.decide(
                        true, ++this.intValue8, mc.player.currentScreenHandler.getCursorStack().isEmpty(), this.integerByKey2, this.inventoryCounts()
                     );
                     if (decision != AuctionSaleConfirmation.Decision.WAIT) {
                        if (decision == AuctionSaleConfirmation.Decision.CONTINUE) {
                           this.integerByKey = Map.of();
                           this.flag2 = this.flag3 = false;
                           this.intValue8 = 0;
                           this.genericContainerScreenHandler = null;
                           this.itemStackByInteger.clear();
                           this.intValue2 = -1;
                           this.info("Server closed the menu after confirmation. Checking remaining eligible items.");
                           ClientLog.debug("AutoSell", "Native close settled after confirmation; sale revenue/outcome not measured");
                           this.enter(ShopMenuMacro.Stage.IDLE, this.jitteredDelay());
                        } else {
                           this.stop("Sell menu closed with returned or changed inventory. Review the result before restarting.");
                        }
                     }
                  } else {
                     this.stop(
                        this.flag2
                           ? "Sell menu closed or changed after confirmation; check the sale result before restarting."
                           : "Sell menu closed or changed; pending sale cancelled."
                     );
                  }
               } else if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                  if (this.snapshot != null || this.flag2) {
                     this.shopMenuMacro.tick();
                     if (this.shopMenuMacro.getTicks() >= 100) {
                        this.stop("Cursor did not clear after the server response; no further click was sent.");
                     }
                  } else if (this.genericContainerScreenHandler != null || this.flag) {
                     this.stop("Cursor holds an item; sale cancelled without another click.");
                  }
               } else if (mc.currentScreen == null || genericContainerScreenHandler2 != null || this.flag) {
                  this.shopMenuMacro.tick();
                  if (this.genericContainerScreenHandler != null && !this.flag2 && !this.isUnchanged(genericContainerScreenHandler2)) {
                     this.stop("Sell menu controls changed; review the menu before restarting.");
                  } else {
                     switch (this.shopMenuMacro.getStage()) {
                        case WAIT_MENU_OPEN:
                           if (genericContainerScreenHandler2 != null) {
                              this.flag = false;
                              this.intValue7 = 0;
                              if (this.isSellMenu(genericContainerScreenHandler2)) {
                                 this.enter(ShopMenuMacro.Stage.FILLING_ITEMS, 1);
                              }
                           } else if (this.shopMenuMacro.isTimedOut()) {
                              this.flag = false;
                              if (++this.intValue7 >= 3) {
                                 this.stop("Sell menu did not open after three requests.");
                                 return;
                              }

                              this.enter(ShopMenuMacro.Stage.IDLE, this.delayTicks(3));
                           }
                           break;
                        case FILLING_ITEMS:
                           this.recordSale(genericContainerScreenHandler2);
                           break;
                        case POST_FILL_WAIT:
                           if (this.shopMenuMacro.isElapsed()) {
                              this.enter(ShopMenuMacro.Stage.CLICK_SELL, 0);
                           }
                           break;
                        case CLICK_SELL:
                           this.confirmSale(genericContainerScreenHandler2);
                           break;
                        case POST_SELL_WAIT:
                           if (!this.shopMenuMacro.isElapsed()) {
                              return;
                           }

                           Map map2 = this.sellSlotCounts(genericContainerScreenHandler2);
                           if (AuctionSaleConfirmation.isComplete(this.intValue3, genericContainerScreenHandler2.getRevision(), map2, this.integerByKey2, this.inventoryCounts())) {
                              if (!this.isUnchanged(genericContainerScreenHandler2)) {
                                 this.stop("Sell response changed the menu controls; inspect this server layout before restarting.");
                                 return;
                              }

                              this.flag2 = false;
                              this.intValue6++;
                              this.integerByKey = Map.of();
                              this.info("Server cleared the selected sell items.");
                              if (this.hasSellable()) {
                                 this.enter(ShopMenuMacro.Stage.FILLING_ITEMS, this.delayTicks(1));
                              } else {
                                 this.closeMenu();
                                 this.enter(ShopMenuMacro.Stage.IDLE, this.jitteredDelay());
                              }
                           } else if (this.shopMenuMacro.getTicks() >= 100) {
                              this.stop("Sale was rejected, returned items, or did not finish. No duplicate confirmation was sent.");
                           }
                           break;
                        case IDLE:
                           if (this.shopMenuMacro.isElapsed() && !verdict4.needsSelection()) {
                              if (genericContainerScreenHandler2 != null && this.hasSellable()) {
                                 if (this.isSellMenu(genericContainerScreenHandler2)) {
                                    this.enter(ShopMenuMacro.Stage.FILLING_ITEMS, 1);
                                 }
                              } else if (genericContainerScreenHandler2 == null && this.hasSellable()) {
                                 this.enter(ShopMenuMacro.Stage.SEND_COMMAND, 0);
                              } else {
                                 this.enter(ShopMenuMacro.Stage.IDLE, this.jitteredDelay());
                              }
                              break;
                           }

                           return;
                        case SEND_COMMAND:
                           if (!this.hasSellable()) {
                              this.enter(ShopMenuMacro.Stage.IDLE, this.jitteredDelay());
                              return;
                           }

                           if (mc.currentScreen == null && mc.player.currentScreenHandler == mc.player.playerScreenHandler) {
                              this.flag = true;
                              mc.player.networkHandler.sendChatCommand("sell");
                              this.info("Sent /sell command.");
                              this.enter(ShopMenuMacro.Stage.WAIT_MENU_OPEN, this.delayTicks(this.menuOpenWait.getValue().intValue()));
                              break;
                           }

                           return;
                        default:
                           this.enter(ShopMenuMacro.Stage.IDLE, this.jitteredDelay());
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isSellMenu(GenericContainerScreenHandler genericContainerScreenHandler3) {
      this.genericContainerScreenHandler = genericContainerScreenHandler3;
      this.itemStackByInteger.clear();
      this.intValue2 = -1;
      int i4 = genericContainerScreenHandler3.getRows() * 9;

      for (int i5 = i4 - 9; i5 < i4; i5++) {
         ItemStack stack2 = genericContainerScreenHandler3.getSlot(i5).getStack();
         if (!stack2.isEmpty() && stack2.contains(DataComponentTypes.CUSTOM_NAME) && stack2.getCount() == 1) {
            if (AuctionSaleConfirmation.isConfirmButton(itemId(stack2), stack2.getName().getString(), i5, i4)) {
               if (this.intValue2 != -1) {
                  this.stop("Multiple sell controls found. This menu layout needs review.");
                  return false;
               }

               this.intValue2 = i5;
               this.itemStackByInteger.put(i5, stack2.copy());
            } else if (AuctionSaleConfirmation.isCancelButton(itemId(stack2), stack2.getName().getString(), i5, i4)) {
               this.itemStackByInteger.put(i5, stack2.copy());
            }
         }
      }

      if (this.intValue2 < 0) {
         this.stop("Unsupported Sell menu. Expected one named Sell or Confirm pane in its bottom row.");
         return false;
      } else if (!this.sellSlotCounts(genericContainerScreenHandler3).isEmpty()) {
         this.stop("Sell menu already contains items. Empty it manually before starting Auto Sell.");
         return false;
      } else {
         this.integerByKey = Map.of();
         this.longValue3 = this.longValue2;
         ClientLog.debug("AutoSell", "Validated {}-row menu, confirm slot={}, controls={}", genericContainerScreenHandler3.getRows(), this.intValue2 + 1, this.itemStackByInteger.size());
         return true;
      }
   }

   private void recordSale(GenericContainerScreenHandler genericContainerScreenHandler4) {
      if (genericContainerScreenHandler4 != null && mc.interactionManager != null) {
         if (this.snapshot != null) {
            ItemStack stack3 = genericContainerScreenHandler4.getSlot(this.intValue).getStack();
            int i8 = stack3.isEmpty() ? 0 : (ItemStack.areItemsAndComponentsEqual(stack3, this.itemStack) ? stack3.getCount() : -1);
            int i7 = this.snapshot.accepted(genericContainerScreenHandler4.getRevision(), i8, this.sellSlotCounts(genericContainerScreenHandler4), this.inventoryCounts());
            if (i7 > 0) {
               this.integerByKey = AuctionSaleConfirmation.withoutSlot(this.integerByKey, this.snapshot.key(), i7);
               this.intValue4++;
               this.snapshot = null;
               this.itemStack = ItemStack.EMPTY;
               if (!this.verifySellSlots(genericContainerScreenHandler4)) {
                  return;
               }

               this.enter(ShopMenuMacro.Stage.FILLING_ITEMS, this.delayTicks(1));
            } else if (this.shopMenuMacro.getTicks() >= 100) {
               this.stop("Item transfer was rejected, the menu is full, or the server did not respond. No repeat click was sent.");
            }
         } else if (this.shopMenuMacro.isElapsed() && this.verifySellSlots(genericContainerScreenHandler4)) {
            for (int i6 = genericContainerScreenHandler4.getRows() * 9; i6 < genericContainerScreenHandler4.slots.size(); i6++) {
               Slot slot2 = genericContainerScreenHandler4.getSlot(i6);
               if (slot2.inventory == mc.player.getInventory()
                  && this.isEligible(slot2.getStack(), slot2.getIndex())
                  && this.hasItemInSlots(genericContainerScreenHandler4, slot2.getStack())) {
                  if (this.getGenericContainerScreenHandler() == genericContainerScreenHandler4
                     && mc.player.currentScreenHandler == genericContainerScreenHandler4
                     && genericContainerScreenHandler4.getCursorStack().isEmpty()
                     && this.longValue2 == this.longValue3
                     && this.isUnchanged(genericContainerScreenHandler4)) {
                     this.intValue = i6;
                     this.itemStack = slot2.getStack().copy();
                     this.snapshot = new AuctionSaleConfirmation.Snapshot(
                        genericContainerScreenHandler4.getRevision(), keyOf(this.itemStack), this.itemStack.getCount(), this.sellSlotCounts(genericContainerScreenHandler4), this.inventoryCounts()
                     );
                     mc.interactionManager.clickSlot(genericContainerScreenHandler4.syncId, i6, 0, SlotActionType.QUICK_MOVE, mc.player);
                     this.enter(ShopMenuMacro.Stage.FILLING_ITEMS, 1);
                     return;
                  }

                  return;
               }
            }

            if (this.integerByKey.isEmpty()) {
               this.closeMenu();
               this.enter(ShopMenuMacro.Stage.IDLE, this.jitteredDelay());
            } else {
               this.enter(ShopMenuMacro.Stage.POST_FILL_WAIT, this.delayTicks(1));
            }
         }
      }
   }

   private boolean verifySellSlots(GenericContainerScreenHandler genericContainerScreenHandler5) {
      if (!this.sellSlotCounts(genericContainerScreenHandler5).equals(this.integerByKey)) {
         this.stop("Unexplained or returned items in the sell menu. Review them manually; no confirmation was sent.");
         return false;
      } else {
         for (int i9 = 0; i9 < genericContainerScreenHandler5.getRows() * 9; i9++) {
            if (!this.itemStackByInteger.containsKey(i9)) {
               ItemStack stack4 = genericContainerScreenHandler5.getSlot(i9).getStack();
               if (!stack4.isEmpty() && !this.isEligible(stack4, -1)) {
                  this.stop("Protected or excluded item in sell slot " + (i9 + 1) + ". No confirmation was sent.");
                  return false;
               }
            }
         }

         return true;
      }
   }

   private boolean hasItemInSlots(GenericContainerScreenHandler genericContainerScreenHandler6, ItemStack stack5) {
      for (int i10 = 0; i10 < genericContainerScreenHandler6.getRows() * 9; i10++) {
         if (!this.itemStackByInteger.containsKey(i10)) {
            Slot slot3 = genericContainerScreenHandler6.getSlot(i10);
            ItemStack stack6 = slot3.getStack();
            if (AuctionSaleConfirmation.shouldContinue(
               stack6.isEmpty(), ItemStack.areItemsAndComponentsEqual(stack5, stack6), slot3.canInsert(stack5), stack6.getCount(), slot3.getMaxItemCount(stack5)
            )) {
               return true;
            }
         }
      }

      return false;
   }

   private void confirmSale(GenericContainerScreenHandler genericContainerScreenHandler7) {
      if (genericContainerScreenHandler7 != null
         && mc.interactionManager != null
         && !this.flag2
         && !this.integerByKey.isEmpty()
         && this.verifySellSlots(genericContainerScreenHandler7)
         && this.isUnchanged(genericContainerScreenHandler7)
         && this.getGenericContainerScreenHandler() == genericContainerScreenHandler7
         && genericContainerScreenHandler7.getCursorStack().isEmpty()
         && mc.player.currentScreenHandler == genericContainerScreenHandler7
         && this.longValue2 == this.longValue3) {
         this.intValue3 = genericContainerScreenHandler7.getRevision();
         this.integerByKey2 = this.inventoryCounts();
         this.flag2 = true;
         mc.interactionManager.clickSlot(genericContainerScreenHandler7.syncId, this.intValue2, 0, SlotActionType.PICKUP, mc.player);
         this.intValue5++;
         this.info("Sent one confirmation for the selected items.");
         this.enter(ShopMenuMacro.Stage.POST_SELL_WAIT, this.delayTicks(1));
      }
   }

   private boolean isUnchanged(GenericContainerScreenHandler genericContainerScreenHandler8) {
      if (genericContainerScreenHandler8 != null && genericContainerScreenHandler8 == this.genericContainerScreenHandler && this.intValue2 >= 0) {
         for (Entry entry : this.itemStackByInteger.entrySet()) {
            if (!ItemStack.areEqual((ItemStack)entry.getValue(), genericContainerScreenHandler8.getSlot((Integer)entry.getKey()).getStack())) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean hasSellable() {
      for (int i11 = 0; i11 < 36; i11++) {
         if (this.isEligible(mc.player.getInventory().getStack(i11), i11)) {
            return true;
         }
      }

      return false;
   }

   private boolean isEligible(ItemStack stack7, int i12) {
      return this.getVerdict().eligible(snapshot(stack7, i12));
   }

   public static SelectionSettings.Snapshot snapshot(ItemStack stack8, int i13) {
      ContainerComponent containerComponent = stack8.get(DataComponentTypes.CONTAINER);
      BundleContentsComponent bundleContentsComponent = stack8.get(DataComponentTypes.BUNDLE_CONTENTS);
      ItemEnchantmentsComponent itemEnchantmentsComponent = stack8.get(DataComponentTypes.STORED_ENCHANTMENTS);
      int i14 = containerComponent != null && containerComponent.iterateNonEmpty().iterator().hasNext() || bundleContentsComponent != null && !bundleContentsComponent.isEmpty() ? 1 : 0;
      return new SelectionSettings.Snapshot(
         itemId(stack8),
         stack8.getCount(),
         i13,
         stack8.contains(DataComponentTypes.CUSTOM_NAME),
         stack8.hasEnchantments() || itemEnchantmentsComponent != null && !itemEnchantmentsComponent.isEmpty(),
         i14 != 0
      );
   }

   private Map<AuctionSaleConfirmation.Key, Integer> sellSlotCounts(GenericContainerScreenHandler genericContainerScreenHandler9) {
      HashMap map3 = new HashMap();

      for (int i15 = 0; i15 < genericContainerScreenHandler9.getRows() * 9; i15++) {
         if (!this.itemStackByInteger.containsKey(i15)) {
            count(map3, genericContainerScreenHandler9.getSlot(i15).getStack());
         }
      }

      return Map.copyOf(map3);
   }

   private Map<AuctionSaleConfirmation.Key, Integer> inventoryCounts() {
      HashMap map4 = new HashMap();

      for (int i16 = 0; i16 < 36; i16++) {
         count(map4, mc.player.getInventory().getStack(i16));
      }

      return Map.copyOf(map4);
   }

   private static void count(Map<AuctionSaleConfirmation.Key, Integer> map5, ItemStack stack9) {
      if (!stack9.isEmpty()) {
         map5.merge(keyOf(stack9), stack9.getCount(), Integer::sum);
      }
   }

   private static AuctionSaleConfirmation.Key keyOf(ItemStack stack10) {
      return new AuctionSaleConfirmation.Key(itemId(stack10), stack10.copy().getComponents());
   }

   private static String itemId(ItemStack stack11) {
      return Registries.ITEM.getId(stack11.getItem()).toString();
   }

   private GenericContainerScreenHandler getGenericContainerScreenHandler() {
      return mc.currentScreen instanceof GenericContainerScreen genericContainerScreen
            && mc.player.currentScreenHandler instanceof GenericContainerScreenHandler genericContainerScreenHandler10
            && genericContainerScreen.getScreenHandler() == genericContainerScreenHandler10
            && ShopMenuMacro.equalsTrimmed(genericContainerScreen.getTitle().getString(), this.menuTitle.getValue())
         ? genericContainerScreenHandler10
         : null;
   }

   public static boolean isSellMenuOpen(GenericContainerScreenHandler genericContainerScreenHandler11) {
      return autoSell != null && autoSell.isEnabled()
         ? autoSell != null && autoSell.isRuntimeActive() && autoSell.isInGame() && autoSell.getGenericContainerScreenHandler() == genericContainerScreenHandler11
         : false;
   }

   public static void onKey(int i17) {
      AutoSell autoSell2 = autoSell;
      if (autoSell2 != null
         && autoSell2.isRuntimeActive()
         && autoSell2.genericContainerScreenHandler != null
         && autoSell2.flag2
         && autoSell2.genericContainerScreenHandler.syncId == i17) {
         autoSell2.flag3 = true;
         autoSell2.intValue8 = 0;
      }
   }

   private void enter(ShopMenuMacro.Stage stage, int i18) {
      this.shopMenuMacro.enter(stage, i18);
   }

   private int delayTicks(int i19) {
      return ShopMenuMacro.jitter(i19, this.randomizeDelays.getValue(), ThreadLocalRandom.current());
   }

   private int jitteredDelay() {
      return ShopMenuMacro.delay(
         this.minCycleDelay.getValue().intValue(), this.x.getValue().intValue(), this.randomizeDelays.getValue(), ThreadLocalRandom.current()
      );
   }

   private void closeMenu() {
      if (this.genericContainerScreenHandler != null
         && this.isInGame()
         && mc.player == this.lock
         && mc.world == this.z
         && mc.player.currentScreenHandler == this.genericContainerScreenHandler) {
         mc.player.closeHandledScreen();
      }

      this.genericContainerScreenHandler = null;
      this.itemStackByInteger.clear();
      this.intValue2 = -1;
      this.flag = this.flag2 = false;
   }

   private void stop(String text8) {
      ClientLog.warn("AutoSell", "{} Stopped; enable again to retry.", text8);
      this.message(text8);
      this.disable();
   }

   private void info(String text9) {
      if (this.showMessages.getValue()) {
         this.message(text9);
      }
   }

   private void message(String text10) {
      if (this.isInGame()) {
         mc.getMessageHandler().onGameMessage(Text.literal("[Auto Sell] " + text10), false);
      }
   }
}
