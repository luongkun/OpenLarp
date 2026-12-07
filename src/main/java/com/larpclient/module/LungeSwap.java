package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.CombatState;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import com.larpclient.KeybindNames;
import com.larpclient.LarpClient;
import com.larpclient.LungeController;
import com.larpclient.ServerBrandMatcher;
import com.larpclient.mixin.LivingEntityAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry.Reference;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public final class LungeSwap extends Module {
   private static LungeSwap lungeSwap;
   public static final long LONG_VALUE = 15L;
   public static final long LONG_VALUE2 = 30L;
   public static final long LONG_VALUE3 = 10L;
   public static final int INT_VALUE = 10;
   public static final int INT_VALUE2 = 12;
   public static final double DOUBLE_VALUE = 0.4;
   private final ModeSetting mode = this.addSetting(
      new ModeSetting("Mode", "Legit waits for full charges like vanilla; Blatant jabs as soon as the server accepts it", "Legit", "Legit", "Blatant")
   );
   private final KeybindSetting activationKey = this.addSetting(
      new KeybindSetting("Activation Key", "Press to swap to your Lunge spear and jab; separate from the module toggle", 86)
   );
   private final BooleanSetting swapBack = this.addSetting(new BooleanSetting("Swap Back", "Return after the jab; Blatant always returns", true));
   private final BooleanSetting swapBackToSlot = this.addSetting(
      new BooleanSetting("Swap Back To Slot", "Return to a fixed hotbar slot instead of your previous one", false)
   );
   private final NumberSetting swapBackSlot = this.addSetting(new NumberSetting("Swap Back Slot", "Hotbar slot to return to", 1.0, 1.0, 9.0, 1.0));
   private final BooleanSetting holdToLunge = this.addSetting(new BooleanSetting("Hold To Lunge", "Keep jabbing while the activation key is held", false));
   private final BooleanSetting chargeAfterSwap = this.addSetting(
      new BooleanSetting(
         "Charge After Swap", "On a server that resets charge on a swap, hold the spear until its own charge is ready. Off always jabs in the swap tick", true
      )
   );
   private final ModeSetting swapRule = this.addSetting(
      new ModeSetting(
         "Swap Rule",
         "How the server treats charge across a swap. Detect jabs in the swap tick and waits for the spear's charge on a server where that did not lunge",
         "Detect",
         "Detect",
         "Kept",
         "Reset"
      )
   );
   private static final Map<String, Boolean> BOOLEAN_BY_STRING = new HashMap<>();
   private LungeSwap.Stage x = LungeSwap.Stage.IDLE;
   private boolean flag;
   private long longValue;
   private int intValue = -1;
   private int intValue2 = -1;
   private int intValue3;
   private int intValue4;
   private int intValue5;
   private int intValue6;
   private int intValue7;
   private LungeController.SprintState sprintState = LungeController.SprintState.KEPT;
   private String y = "";
   private String text = "";
   private float floatValue;
   private ClientPlayerEntity z;
   private ClientWorld clientWorld;
   private String text2 = "Ready";
   private String text3 = "";
   private int intValue8;
   private int intValue9;
   private double doubleValue;
   private boolean flag2;
   private boolean flag3;
   private Vec3d vec3d = Vec3d.ZERO;

   public LungeSwap() {
      super("Lunge Swap", "Swap to your Lunge spear and jab with an activation key", Category.COMBAT, -1);
      lungeSwap = this;
      this.swapBack.visibleWhen(this::isLegit);
      this.swapBackToSlot.visibleWhen(this::shouldSwapBack);
      this.swapBackSlot.visibleWhen(() -> this.shouldSwapBack() && this.swapBackToSlot.getValue());
      this.swapRule.visibleWhen(this.chargeAfterSwap::getValue);
      this.mode.onChanged(arg -> this.cancel(true));
      this.activationKey.onChanged(arg -> {
         this.cancel(true);
         this.intValue8 = 0;
      });
      this.swapRule.onChanged(arg -> this.cancel(true));
   }

   private boolean isLegit() {
      return this.mode.is("Legit");
   }

   private boolean isBlatant() {
      return this.mode.is("Blatant");
   }

   private boolean shouldSwapBack() {
      return this.isBlatant() || this.swapBack.getValue();
   }

   public static int sprintDelay(boolean flag4) {
      return LungeController.sprintDelay(flag4);
   }

   public static long swapDelayMs(boolean flag5, double d) {
      if (flag5) {
         return 10000000L;
      } else {
         long l = 16L;
         return (15L + Math.min(l - 1L, (long)(Math.clamp(d, 0.0, 1.0) * l))) * 1000000L;
      }
   }

   public static int cooldownTicks(boolean flag6, boolean flag7, int i, int i2, int i3, int i4) {
      int i5 = flag7 ? i : i2;
      return flag6 && i3 == i4 && i5 >= 0 && i5 < 9 && i5 != i3 ? i5 : -1;
   }

   public static LungeController.SprintState sprintStateOf(boolean flag8, String text4, Boolean booleanValue, boolean flag9) {
      if (!flag8 || "Kept".equals(text4)) {
         return LungeController.SprintState.KEPT;
      } else if ("Reset".equals(text4)) {
         return LungeController.SprintState.RESET;
      } else if (booleanValue != null) {
         return booleanValue ? LungeController.SprintState.RESET : LungeController.SprintState.KEPT;
      } else {
         return flag9 ? LungeController.SprintState.RESET : LungeController.SprintState.KEPT;
      }
   }

   public static void onKey(int i6) {
      if (lungeSwap != null && lungeSwap.isEnabled()) {
         LungeSwap lungeSwap2 = lungeSwap;
         if (lungeSwap2 != null && lungeSwap2.isRuntimeActive() && KeybindNames.isBound(i6) && i6 == lungeSwap2.activationKey.getValue()) {
            lungeSwap2.flag = true;
         }
      }
   }

   public boolean isActive() {
      return this.isEnabled() ? this.isRuntimeActive() && this.x != LungeSwap.Stage.IDLE && this.z != null && this.z == getMc().player : false;
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.INTENT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      if (!this.isEnabled()) {
         return "";
      } else {
         return this.x == LungeSwap.Stage.IDLE && !this.text3.isEmpty()
            ? KeybindNames.nameOf(this.activationKey.getValue()) + " also triggers " + this.text3
            : this.text2;
      }
   }

   @Override
   public void onEnable() {
      this.clear();
      this.z = mc.player;
      this.clientWorld = mc.world;
      this.text2 = "Ready";
      this.text3 = "";
      this.intValue8 = 0;
      ClientLog.info(
         "LungeSwap",
         "Enabled; mode={}, activation key={}, hold={}, charge after swap={}, swap rule={}",
         this.mode.getValue(),
         this.activationKey.getValue(),
         this.holdToLunge.getValue(),
         this.chargeAfterSwap.getValue(),
         this.swapRule.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.cancel(true);
      this.z = null;
      this.clientWorld = null;
   }

   private boolean canAct() {
      return this.isInGame()
         && this.z == mc.player
         && this.clientWorld == mc.world
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && mc.currentScreen == null
         && CombatState.canActNow(mc);
   }

   @Override
   public void onTick() {
      boolean flag10 = this.flag;
      this.flag = false;
      if (--this.intValue8 <= 0) {
         this.intValue8 = 20;
         this.warnConflicts();
      }

      if (this.z != mc.player || this.clientWorld != mc.world) {
         this.cancel(false);
         this.z = mc.player;
         this.clientWorld = mc.world;
         this.intValue9 = 0;
      }

      if (this.intValue9 > 0) {
         this.logLunge();
      }

      if (!this.canAct()) {
         this.cancel(true);
         this.text2 = "Paused";
      } else {
         long l2 = System.nanoTime();
         boolean flag11 = KeybindNames.isPressed(mc.getWindow().getHandle(), this.activationKey.getValue());
         if (this.x == LungeSwap.Stage.IDLE && (flag10 || this.holdToLunge.getValue() && flag11)) {
            this.press(flag10);
         }

         if (this.x == LungeSwap.Stage.WAITING) {
            this.jabNow();
         } else if (this.x == LungeSwap.Stage.CHARGING) {
            this.tickCharge();
         } else {
            long l3;
            if (this.x == LungeSwap.Stage.SWAPPED && ((l3 = l2 - this.longValue - 0L) == 0L ? 0 : (l3 < 0L ? -1 : 1)) >= 0) {
               this.updateCooldown();
               this.text2 = "Ready";
            } else if (this.x == LungeSwap.Stage.IDLE && !KeybindNames.isBound(this.activationKey.getValue())) {
               this.text2 = "Set an Activation Key";
            }
         }
      }
   }

   public static String bindLabel(Module module2, int i7, Iterable<Module> iterable) {
      if (!KeybindNames.isBound(i7)) {
         return "";
      } else if (module2.getKeyBind() == i7) {
         return "the Lunge Swap toggle";
      } else {
         for (Module module3 : iterable) {
            if (module3 != module2) {
               if (module3.getKeyBind() == i7) {
                  return module3.getName();
               }

               for (Setting setting : module3.getSettings()) {
                  if (setting instanceof KeybindSetting keybindSetting && keybindSetting.getValue() == i7) {
                     return module3.getName();
                  }
               }
            }
         }

         return "";
      }
   }

   private void warnConflicts() {
      LarpClient larpClient = LarpClient.getInstance();
      int i8 = this.activationKey.getValue();
      String text5 = larpClient != null && larpClient.getModuleManager() != null ? bindLabel(this, i8, larpClient.getModuleManager().getModules()) : "";
      if (!text5.isEmpty() && !text5.equals(this.text3)) {
         ClientLog.warn(
            "LungeSwap",
            "Activation Key {} is also bound to {}; one press triggers both, and a movement module such as Fly cancels the lunge. Rebind one of them",
            KeybindNames.nameOf(i8),
            text5
         );
      }

      this.text3 = text5;
   }

   private void logLunge() {
      ClientPlayerEntity player2 = mc.player;
      this.doubleValue = Math.max(this.doubleValue, player2.getVelocity().horizontalLength());
      if (--this.intValue9 <= 0) {
         int i9 = this.doubleValue >= 0.4 ? 1 : 0;
         ClientLog.info(
            "LungeSwap",
            "Jab result: peak horizontal speed {} blocks/tick, moved {} blocks in {} ticks ({})",
            String.format(Locale.ROOT, "%.3f", this.doubleValue),
            String.format(Locale.ROOT, "%.2f", player2.getEntityPos().subtract(this.vec3d).horizontalLength()),
            12,
            i9 != 0 ? "lunge push arrived" : "no lunge push; the server refused it or another movement owner replaced it"
         );
         if (this.flag2 && this.chargeAfterSwap.getValue() && this.swapRule.is("Detect")) {
            String text6 = this.serverLabel();
            Boolean booleanValue2 = BOOLEAN_BY_STRING.get(text6);
            BOOLEAN_BY_STRING.put(text6, i9 == 0);
            if (i9 == 0 && !Boolean.TRUE.equals(booleanValue2)) {
               ClientLog.info("LungeSwap", "A swap-tick jab did not lunge on {}; later presses there wait for the spear's own charge", text6);
            } else if (i9 != 0 && booleanValue2 == null) {
               ClientLog.info("LungeSwap", "{} keeps the charge across a swap; presses there jab in the swap tick", text6);
            }
         }
      }
   }

   private String serverLabel() {
      ServerInfo serverInfo = mc.getCurrentServerEntry();
      return serverInfo != null ? serverInfo.address : (mc.isIntegratedServerRunning() ? "singleplayer" : "this server");
   }

   private void press(boolean flag12) {
      String text7 = this.blockReason();
      if (text7 != null) {
         this.text2 = text7;
         if (flag12) {
            ClientLog.info("LungeSwap", "Press refused: {}", text7);
         }
      } else if (this.plan() == null) {
         this.text2 = "No Lunge spear in hotbar";
         if (flag12) {
            ClientLog.info("LungeSwap", "Press ignored: no Lunge spear in the hotbar");
         }
      } else {
         this.intValue = mc.player.getInventory().getSelectedSlot();
         this.y = mc.player.getMainHandStack().getName().getString();
         this.floatValue = mc.player.getAttackCooldownProgress(0.0F);
         this.sprintState = sprintStateOf(
            this.chargeAfterSwap.getValue(), this.swapRule.getValue(), BOOLEAN_BY_STRING.get(this.serverLabel()), ServerBrandMatcher.isTarget()
         );
         this.intValue3 = this.intValue4 = 0;
         this.intValue5 = -1;
         this.text = "";
         this.x = LungeSwap.Stage.WAITING;
      }
   }

   private String blockReason() {
      ClientPlayerEntity player3 = mc.player;
      return LungeController.blockReason(
         player3.getHungerManager().getFoodLevel(), player3.getAbilities().creativeMode, player3.isTouchingWater(), player3.hasVehicle(), player3.isGliding()
      );
   }

   private LungeController.Snapshot2 plan() {
      ClientPlayerEntity player4 = mc.player;
      ItemStack stack = player4.getMainHandStack();
      ArrayList list = new ArrayList();

      for (int i10 = 0; i10 < 9; i10++) {
         int i11 = this.lungeLevel(i10);
         if (i11 > 0) {
            ItemStack stack2 = player4.getInventory().getStack(i10);
            if (stack2.isItemEnabled(this.clientWorld.getEnabledFeatures())) {
               list.add(
                  new LungeController.Snapshot(
                     i10,
                     attackSpeed(player4, stack2),
                     stack2.getOrDefault(DataComponentTypes.MINIMUM_ATTACK_CHARGE, 0.0F),
                     i11,
                     stack2.isDamageable() ? stack2.getMaxDamage() - stack2.getDamage() : Integer.MAX_VALUE,
                     stack2.willBreakNextUse(),
                     ItemStack.areItemsEqual(stack2, stack)
                  )
               );
            }
         }
      }

      return LungeController.plan(
         list,
         player4.getInventory().getSelectedSlot(),
         this.sprintState,
         ((LivingEntityAccessor)player4).larpAttackStrengthTicker(),
         player4.getAttackCooldownProgressPerTick(),
         this.isBlatant()
      );
   }

   private static float attackSpeed(ClientPlayerEntity player5, ItemStack stack3) {
      EntityAttributeInstance entityAttributeInstance = player5.getAttributeInstance(EntityAttributes.ATTACK_SPEED);
      if (entityAttributeInstance == null) {
         return player5.getAttackCooldownProgressPerTick();
      } else {
         ArrayList list2 = new ArrayList();

         for (EntityAttributeModifier entityAttributeModifier : entityAttributeInstance.getModifiers()) {
            if (!entityAttributeModifier.id().equals(Item.BASE_ATTACK_SPEED_MODIFIER_ID)) {
               list2.add(entityAttributeModifier);
            }
         }

         stack3.applyAttributeModifiers(EquipmentSlot.MAINHAND, (arg2, arg3) -> {
            if (arg2.equals(EntityAttributes.ATTACK_SPEED)) {
               list2.add(arg3);
            }
         });
         double d3 = entityAttributeInstance.getBaseValue();

         for (EntityAttributeModifier entityAttributeModifier2 : (Iterable<EntityAttributeModifier>) (Iterable<?>) list2) {
            if (entityAttributeModifier2.operation() == Operation.ADD_VALUE) {
               d3 += entityAttributeModifier2.value();
            }
         }

         double d2 = d3;

         for (EntityAttributeModifier entityAttributeModifier3 : (Iterable<EntityAttributeModifier>) (Iterable<?>) list2) {
            if (entityAttributeModifier3.operation() == Operation.ADD_MULTIPLIED_BASE) {
               d2 += d3 * entityAttributeModifier3.value();
            }
         }

         for (EntityAttributeModifier entityAttributeModifier4 : (Iterable<EntityAttributeModifier>) (Iterable<?>) list2) {
            if (entityAttributeModifier4.operation() == Operation.ADD_MULTIPLIED_TOTAL) {
               d2 *= 1.0 + entityAttributeModifier4.value();
            }
         }

         return (float)(1.0 / entityAttributeInstance.getAttribute().value().clamp(d2) * 20.0);
      }
   }

   private void jabNow() {
      LungeController.Snapshot2 snapshot2 = this.plan();
      if (snapshot2 == null) {
         this.clear();
         this.text2 = "No Lunge spear in hotbar";
      } else {
         if (this.intValue5 < 0) {
            this.intValue5 = snapshot2.ticks();
            ClientLog.info(
               "LungeSwap",
               "Press: {} rule, slot {} (Lunge {}) from slot {} ({}, charge {}); {}",
               this.sprintState,
               snapshot2.slot() + 1,
               snapshot2.lunge(),
               this.intValue + 1,
               this.y,
               format(this.floatValue),
               snapshot2.ticks() == 0 ? (snapshot2.swap() ? "swap and jab now" : "jab now") : "server needs " + snapshot2.ticks() + " more ticks"
            );
         }

         this.intValue2 = snapshot2.slot();
         if (snapshot2.ticks() > 0 && !snapshot2.resets()) {
            this.intValue3++;
            this.text2 = "Lunge in " + LungeController.formatSeconds(snapshot2.ticks());
            this.logHeld("charge");
            if (this.intValue3 > this.intValue5 + 10 + 2) {
               this.lapse("the charge never passed");
            }
         } else {
            String text8 = this.owner();
            if (text8 != null) {
               this.logHeld(text8);
               this.text2 = "Waiting for " + text8;
               if (++this.intValue4 > 10) {
                  this.lapse(text8);
               }
            } else {
               this.text2 = "Lunging";
               InteractionCoordinator.submit(this, this::tick, () -> this.owner() == null && this.x == LungeSwap.Stage.WAITING);
            }
         }
      }
   }

   private String owner() {
      if (!this.isRuntimeActive() || !this.canAct()) {
         return "the game";
      } else if (!HotbarSwapSession.isAvailable(this)) {
         return "the hotbar";
      } else if (!CombatState.isBusy(mc, mc.player)) {
         return "free hands";
      } else if (this.isLegit() && CombatState.larpAttackDelay(mc) > 0) {
         return "the miss delay";
      } else if (this.blockReason() != null) {
         return "the Lunge conditions";
      } else {
         return this.intValue2 >= 0 && this.hasLunge(this.intValue2) ? null : "the spear";
      }
   }

   private void logHeld(String text9) {
      if (!text9.equals(this.text)) {
         this.text = text9;
         ClientLog.info("LungeSwap", "Jab held by {}", text9);
      }
   }

   private void lapse(String text10) {
      ClientLog.info("LungeSwap", "Press lapsed after {} ticks, held by {}", this.intValue3 + this.intValue4, text10);
      this.cancel(true);
      this.text2 = "Lunge blocked by " + text10;
   }

   private void tick() {
      LungeController.Snapshot2 snapshot22 = this.plan();
      if (this.x == LungeSwap.Stage.WAITING && snapshot22 != null && (snapshot22.ticks() <= 0 || snapshot22.resets()) && this.owner() == null) {
         ClientPlayerEntity player6 = mc.player;
         this.intValue2 = snapshot22.slot();
         boolean flag13 = snapshot22.swap();
         if (snapshot22.resets()) {
            this.intValue7 = LungeController.waitTicks(this.slotInfo(this.intValue2), false, this.sprintState, 0, 0.0F, this.isBlatant());
            player6.getInventory().setSelectedSlot(this.intValue2);
            this.x = LungeSwap.Stage.CHARGING;
            this.intValue6 = 0;
            this.text2 = "Charging spear " + LungeController.formatSeconds(this.intValue7);
            ClientLog.info("LungeSwap", "Selected spear slot {}; the server restarts its charge, so the jab waits {} ticks", this.intValue2 + 1, this.intValue7);
         } else {
            this.flag3 = flag13 && !ItemStack.areItemsEqual(player6.getMainHandStack(), player6.getInventory().getStack(this.intValue2));
            player6.getInventory().setSelectedSlot(this.intValue2);
            this.jab(flag13);
         }
      }
   }

   private LungeController.Snapshot slotInfo(int i12) {
      ClientPlayerEntity player7 = mc.player;
      ItemStack stack4 = player7.getInventory().getStack(i12);
      return new LungeController.Snapshot(
         i12, attackSpeed(player7, stack4), stack4.getOrDefault(DataComponentTypes.MINIMUM_ATTACK_CHARGE, 0.0F), this.lungeLevel(i12), 0, false, false
      );
   }

   private void tickCharge() {
      ClientPlayerEntity player8 = mc.player;
      this.intValue6++;
      if (player8.getInventory().getSelectedSlot() == this.intValue2 && this.hasLunge(this.intValue2)) {
         int i13 = this.intValue7 - this.intValue6;
         if (i13 > 0) {
            this.text2 = "Charging spear " + LungeController.formatSeconds(i13);
         } else {
            String text11 = this.owner();
            if (text11 != null) {
               this.logHeld(text11);
               this.text2 = "Waiting for " + text11;
               if (++this.intValue4 > 10) {
                  ClientLog.info("LungeSwap", "Charged jab lapsed, held by {}", text11);
                  InteractionCoordinator.cancel(this);
                  this.updateCooldown();
                  this.text2 = "Lunge blocked by " + text11;
               }
            } else {
               InteractionCoordinator.submit(this, () -> {
                  if (this.x == LungeSwap.Stage.CHARGING && this.owner() == null) {
                     this.jab(true);
                  }
               }, () -> this.x == LungeSwap.Stage.CHARGING && this.owner() == null);
            }
         }
      } else {
         ClientLog.info("LungeSwap", "Charge interrupted after {} ticks: slot {} selected", this.intValue6, player8.getInventory().getSelectedSlot() + 1);
         InteractionCoordinator.cancel(this);
         this.clear();
         this.text2 = "Swap interrupted";
      }
   }

   private void jab(boolean flag14) {
      ClientPlayerEntity player9 = mc.player;
      ItemStack stack5 = player9.getInventory().getStack(this.intValue2);
      int i14 = flag14 && this.x == LungeSwap.Stage.WAITING ? 1 : 0;
      if (stack5.isItemEnabled(this.clientWorld.getEnabledFeatures())) {
         mc.interactionManager.attackWithPiercingWeapon(stack5.get(DataComponentTypes.PIERCING_WEAPON));
         player9.swingHand(Hand.MAIN_HAND);
         this.text2 = "Lunged";
         this.intValue9 = 12;
         this.doubleValue = 0.0;
         this.vec3d = player9.getEntityPos();
         this.flag2 = i14 != 0 && this.flag3;
      } else {
         this.text2 = "Spear not enabled here";
      }

      int i15 = this.intValue3 + this.intValue4 + this.intValue6;
      this.x = LungeSwap.Stage.SWAPPED;
      this.longValue = System.nanoTime() + swapDelayMs(this.isBlatant(), ThreadLocalRandom.current().nextDouble());
      ClientLog.info(
         "LungeSwap",
         "{}: {} {} rule, slot {} ({}, charge {}) to spear slot {} (Lunge {}) {} ticks after the press{}; food {}, ground {}, sprint {}",
         this.text2,
         this.mode.getValue(),
         this.sprintState,
         this.intValue + 1,
         this.y,
         format(this.floatValue),
         this.intValue2 + 1,
         this.lungeLevel(this.intValue2),
         i15,
         i14 != 0 ? ", swapped in the jab tick" : (flag14 ? ", spear charged after the swap" : ", spear already held"),
         player9.getHungerManager().getFoodLevel(),
         player9.isOnGround(),
         player9.isSprinting()
      );
   }

   private void updateCooldown() {
      ClientPlayerEntity player10 = getMc() == null ? null : mc.player;
      if (player10 != null && player10 == this.z && player10.getEntityWorld() == this.clientWorld) {
         int i16 = cooldownTicks(
            this.shouldSwapBack(),
            this.swapBackToSlot.getValue(),
            this.swapBackSlot.getValue().intValue() - 1,
            this.intValue,
            player10.getInventory().getSelectedSlot(),
            this.intValue2
         );
         if (i16 >= 0) {
            player10.getInventory().setSelectedSlot(i16);
         }
      }

      this.clear();
   }

   private void cancel(boolean flag15) {
      InteractionCoordinator.cancel(this);
      if (this.x != LungeSwap.Stage.IDLE) {
         ClientLog.info("LungeSwap", "Cancelled at {}; restore={}, status {}", this.x, flag15, this.text2);
      }

      if (flag15 && (this.x == LungeSwap.Stage.SWAPPED || this.x == LungeSwap.Stage.CHARGING)) {
         this.updateCooldown();
      } else {
         this.clear();
      }
   }

   private void clear() {
      this.x = LungeSwap.Stage.IDLE;
      this.flag3 = false;
      this.intValue = this.intValue2 = -1;
      this.longValue = 0L;
      this.intValue3 = this.intValue4 = this.intValue6 = this.intValue7 = 0;
      this.intValue5 = -1;
      this.flag = false;
      this.text = "";
   }

   private boolean hasLunge(int i17) {
      return this.lungeLevel(i17) > 0;
   }

   private int lungeLevel(int i18) {
      if (i18 >= 0 && i18 < 9 && mc.player != null && mc.world != null) {
         ItemStack stack6 = mc.player.getInventory().getStack(i18);
         if (!stack6.contains(DataComponentTypes.PIERCING_WEAPON)) {
            return 0;
         } else {
            Optional<Reference<Enchantment>> optional = mc.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOptional(Enchantments.LUNGE);
            return optional.<Integer>map(arg4 -> EnchantmentHelper.getLevel(arg4, stack6)).orElse(0);
         }
      } else {
         return 0;
      }
   }

   private static String format(double d4) {
      return String.format(Locale.ROOT, "%.2f", d4);
   }

   public static enum Stage {
      IDLE,
      WAITING,
      CHARGING,
      SWAPPED;
   }
}
