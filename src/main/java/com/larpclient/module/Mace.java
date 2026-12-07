package com.larpclient.module;

import com.larpclient.ActionOwnership;
import com.larpclient.ClickTiming;
import com.larpclient.ClientLog;
import com.larpclient.CombatState;
import com.larpclient.HitboxAim;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import com.larpclient.RayBoxMath;
import com.larpclient.RotationArbiter;
import com.larpclient.ServerBrandMatcher;
import com.larpclient.ViewController;
import com.larpclient.mixin.ClientPlayerEntityAccessor;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class Mace extends Module {
   private static Mace mace;
   private final BooleanSetting autoSwap = this.addSetting(boolSetting("auto-swap", "Auto Swap", "Select a mace immediately before a smash hit", true));
   private final ModeSetting pick = this.addSetting(
      modeSetting("pick", "Pick", "Prefer damage or a Wind Burst mace for smash hits", "Damage", "Damage", "Wind Burst")
   );
   private final BooleanSetting breachSwap = this.addSetting(
      boolSetting(
         "breach-swap",
         "Breach Swap",
         "Use a Breach mace for ordinary hits when expected damage improves by 15%. Skipped on Paper servers, which reset the charge on a swap",
         false
      )
   );
   private final BooleanSetting swapBack = this.addSetting(boolSetting("swap-back", "Swap Back", "Return to the previous hotbar slot after the attack", true));
   private final BooleanSetting smashAssist = this.addSetting(
      boolSetting("smash-assist", "Smash Assist", "Attack the enemy under the crosshair during a qualifying fall", false)
   );
   private final ModeSetting smashTiming = this.addSetting(
      modeSetting("smash-timing", "Smash Timing", "Delay while the next movement step can still reach the target", "Delayed", "Direct", "Delayed")
   );
   private final NumberSetting minFall = this.addSetting(new NumberSetting("min-fall", "Minimum fall distance for automatic smash hits", 3.0, 1.5, 30.0, 0.5) {
      @Override
      public String getDisplayName() {
         return "Min Fall";
      }
   });
   private final BooleanSetting mobs = this.addSetting(boolSetting("mobs", "Mobs", "Allow smash assistance against non-player enemies", false));
   private final BooleanSetting silentAim = this.addSetting(
      boolSetting("silent-aim", "Silent Aim", "Turn toward a nearby enemy and smash it during a fall while your view stays free", false)
   );
   private final NumberSetting aimRange = this.addSetting(
      numberSetting("aim-range", "Aim Range", "Distance at which Silent Aim starts turning toward an enemy", 6.0, 3.0, 10.0, 0.5)
   );
   private final NumberSetting turnSpeed = this.addSetting(
      numberSetting("turn-speed", "Turn Speed", "Maximum Silent Aim turn in degrees per tick", 60.0, 10.0, 180.0, 5.0)
   );
   private final ModeSetting rotation = this.addSetting(
      modeSetting(
         "rotation", "Rotation", "Kill Aura rotation engine that turns the player toward the target", "Sloth", "Sloth", "FunTime", "Polar", "Matrix", "Legit"
      )
   );
   private final BooleanSetting x = this.addSetting(
      boolSetting("lead-turn", "Lead Turn", "In a fast fall, start turning early enough that the turn finishes before the target is in reach", true)
   );
   private final ModeSetting y = this.addSetting(
      modeSetting(
         "stun-slam",
         "Stun Slam",
         "When a smash target raises a shield, hit it with your best axe to disable the shield, then smash. Same Tick sends both hits at once; Next Tick smashes a tick later, which Grim's experimental packet order check does not flag",
         "Same Tick",
         "Same Tick",
         "Next Tick",
         "Off"
      )
   );
   private final ModeSetting rangeRing = this.addSetting(
      modeSetting(
         "range-ring",
         "Range Ring",
         "Draw Silent Aim's reach on the ground below you: an enemy standing inside the ring is in range. In Air shows it only while you are off the ground",
         "In Air",
         "In Air",
         "Always",
         "Off"
      )
   );
   private final BooleanSetting targetMark = this.addSetting(
      boolSetting(
         "target-mark",
         "Target Mark",
         "Outline the enemy Silent Aim is turning toward and mark where your real facing points; green once that facing is on the enemy",
         true
      )
   );
   private final HotbarSwapSession hotbarSwapSession = new HotbarSwapSession(this);
   private final SlothRotation slothRotation = new SlothRotation();
   private final FunTimeRotation funTimeRotation = new FunTimeRotation();
   private final PolarRotation polarRotation = new PolarRotation();
   private final MatrixRotation matrixRotation = new MatrixRotation();
   private final LegitRotation legitRotation = new LegitRotation();
   private RotationEngine rotationEngine;
   private boolean flag;
   private boolean z;
   private ClientPlayerEntity clientPlayerEntity;
   private Object lock;
   private int intValue = Integer.MIN_VALUE;
   private LivingEntity livingEntity;
   private String text = "Waiting";
   private LivingEntity livingEntity2;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private double doubleValue;
   private boolean flag2;
   private LivingEntity livingEntity3;
   private int intValue5 = Integer.MIN_VALUE;
   private boolean flag3;
   private String text2 = "";
   private String text3 = "";

   public Mace() {
      super("Mace", "Select a mace for smash hits, with optional smash assistance and Silent Aim", Category.COMBAT, -1);
      mace = this;
      this.pick.visibleWhen(this.autoSwap::getValue);
      this.breachSwap.visibleWhen(this.autoSwap::getValue);
      this.swapBack.visibleWhen(() -> this.autoSwap.getValue() || this.isAssistEnabled());
      this.smashTiming.visibleWhen(this::isAssistEnabled);
      this.minFall.visibleWhen(this::isAssistEnabled);
      this.mobs.visibleWhen(this::isAssistEnabled);
      this.aimRange.visibleWhen(this.silentAim::getValue);
      this.x.visibleWhen(this.silentAim::getValue);
      this.turnSpeed.visibleWhen(this.silentAim::getValue);
      this.rotation.visibleWhen(this.silentAim::getValue);
      this.rangeRing.visibleWhen(this.silentAim::getValue);
      this.targetMark.visibleWhen(this.silentAim::getValue);
      this.silentAim.onChanged(arg -> this.releaseAim());
   }

   public static Mace getMace() {
      return mace;
   }

   @Override
   public String getDisplayName() {
      return "Auto Mace";
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.INTENT;
   }

   private boolean isAssistEnabled() {
      return this.smashAssist.getValue() || this.silentAim.getValue();
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }

   @Override
   public String getStatus() {
      return this.text;
   }

   @Override
   public void onEnable() {
      this.setWaiting();
      ClientLog.info(
         "Mace",
         "Active; autoSwap={}, smashAssist={}, silentAim={}, timing={}, minFall={}, stunSlam={}, leadTurn={}, rangeRing={}, targetMark={}",
         this.autoSwap.getValue(),
         this.smashAssist.getValue(),
         this.silentAim.getValue(),
         this.smashTiming.getValue(),
         this.minFall.getValue(),
         this.y.getValue(),
         this.x.getValue(),
         this.rangeRing.getValue(),
         this.targetMark.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.setWaiting();
      this.releaseAim();
      this.hotbarSwapSession.restore(getMc(), this.swapBack.getValue());
      ClientLog.debug("Mace", "Disabled or context suspended; hotbar, view and sprint ownership released");
   }

   public static void tickRestore() {
      if (mace != null && mace.isEnabled()) {
         Mace mace2 = mace;
         if (mace2 != null && mace2.isRuntimeActive()) {
            MinecraftClient client2 = getMc();
            mace2.clientPlayerEntity = null;
            mace2.lock = null;
            mace2.intValue = Integer.MIN_VALUE;
            if (client2.player != null && client2.player.isOnGround()) {
               mace2.logStatus();
            }

            if (mace2.livingEntity3 == null) {
               mace2.hotbarSwapSession.tick(client2, mace2.swapBack.getValue());
            }
         }
      }
   }

   private void logStatus() {
      if (this.flag2) {
         ClientLog.info("Mace", "Landed before the server confirmed the smash on {}", nameOf(this.livingEntity2));
      }

      this.flag = this.flag2 = false;
      this.livingEntity2 = null;
      this.intValue4 = 0;
      this.livingEntity3 = null;
      this.text2 = "";
   }

   public void onAttack(ClientPlayerEntity player2, Entity entity2) {
      if (this.isEnabled() && this.isRuntimeActive() && player2 == getMc().player && entity2 instanceof LivingEntity living) {
         boolean flag4 = MaceItem.shouldDealAdditionalDamage(player2);
         if (this.interceptAttack(player2, entity2)) {
            int i3 = CombatState.shieldBreakSlot(player2);
            if (this.hotbarSwapSession.swapTo(player2, i3)) {
               CombatState.onHit(living);
               this.livingEntity3 = living;
               this.intValue5 = player2.age;
               this.flag3 = this.y.is("Same Tick");
               this.text = "Stun Slam";
               ClientLog.info(
                  "Mace", "Stun Slam on {}: axe slot {} for your hit, smash {}", nameOf(living), i3 + 1, this.flag3 ? "in the same tick" : "next tick"
               );
            }
         } else if (this.autoSwap.getValue()
            && (!CombatState.isShielding(living, player2) || CombatState.isRecentTarget(living))
            && (flag4 || this.breachSwap.getValue() && !this.isStunSlamServer("Breach Swap"))) {
            int i = this.bestMaceSlot(player2, living, flag4);
            if (i >= 0
               && ActionOwnership.isChargeReady(
                  flag4, smashDamage(player2, player2.getInventory().getStack(i), living), smashDamage(player2, player2.getMainHandStack(), living)
               )) {
               int i2 = player2.getInventory().getSelectedSlot();
               if (this.hotbarSwapSession.swapTo(player2, i) && i2 != i) {
                  ClientLog.debug("Mace", "Selected hotbar slot {} for {} hit", i + 1, flag4 ? "smash" : "Breach");
               }

               if (flag4) {
                  this.awaitServer(player2, living);
               }
            }
         }
      }
   }

   private boolean isStunSlamServer(String text4) {
      if (!ServerBrandMatcher.isTarget()) {
         return false;
      } else {
         if (!text4.equals(this.text3)) {
            ClientLog.info("Mace", "{} skipped: {} resets the charge on a swap", text4, ServerBrandMatcher.brand());
         }

         this.text3 = text4;
         return true;
      }
   }

   public boolean interceptAttack(ClientPlayerEntity player3, Entity entity3) {
      if (!this.isEnabled()) {
         return false;
      } else if (this.isRuntimeActive()
         && !this.y.is("Off")
         && player3 == getMc().player
         && entity3 instanceof PlayerEntity player4
         && !InteractionCoordinator.isAttackingNow()
         && MaceItem.shouldDealAdditionalDamage(player3)) {
         ActionOwnership.Timing timing2 = ActionOwnership.timingOf(
            this.y.getValue(),
            CombatState.isShielding(player4, player3),
            CombatState.isRecentTarget(player4),
            CombatState.shieldBreakSlot(player3) >= 0,
            this.maceSlotFor(player3, player4) >= 0
         );
         return timing2 == ActionOwnership.Timing.SAME_TICK || timing2 == ActionOwnership.Timing.NEXT_TICK;
      } else {
         return false;
      }
   }

   public void onAxeHit(ClientPlayerEntity player5, Entity entity4) {
      if (this.isEnabled() && this.isRuntimeActive() && entity4 == this.livingEntity3 && this.flag3 && this.intValue5 == player5.age) {
         LivingEntity living2 = this.livingEntity3;
         this.livingEntity3 = null;
         this.smash(getMc(), player5, living2, "Stun Slam smash after your axe hit");
      }
   }

   private boolean smash(MinecraftClient client3, ClientPlayerEntity player6, LivingEntity living3, String text5) {
      int i4 = this.maceSlotFor(player6, living3);
      if (i4 >= 0 && this.hotbarSwapSession.swapTo(player6, i4)) {
         boolean flag5 = InteractionCoordinator.attackNow(this, living3, () -> {
            client3.interactionManager.attackEntity(player6, living3);
            player6.swingHand(Hand.MAIN_HAND);
         });
         if (flag5) {
            this.awaitServer(player6, living3);
            ClientLog.info("Mace", "{}: fall {}, mace slot {}", text5, format(player6.fallDistance), i4 + 1);
         }

         return flag5;
      } else {
         ClientLog.info("Mace", "{} skipped: no usable mace", text5);
         return false;
      }
   }

   private int maceSlotFor(ClientPlayerEntity player7, LivingEntity living4) {
      if (player7.getMainHandStack().isOf(Items.MACE) && !player7.getMainHandStack().willBreakNextUse()) {
         return player7.getInventory().getSelectedSlot();
      } else {
         return this.autoSwap.getValue() ? this.bestMaceSlot(player7, living4, true) : -1;
      }
   }

   private int bestMaceSlot(ClientPlayerEntity player8, LivingEntity living5, boolean flag6) {
      ActionOwnership.Snapshot[] snapshots = new ActionOwnership.Snapshot[PlayerInventory.getHotbarSize()];

      for (int i5 = 0; i5 < snapshots.length; i5++) {
         ItemStack stack = player8.getInventory().getStack(i5);
         if (stack.isOf(Items.MACE) && !stack.willBreakNextUse()) {
            int i6 = enchantmentLevel(stack, Enchantments.BREACH);
            if (flag6 || i6 != 0) {
               snapshots[i5] = new ActionOwnership.Snapshot(
                  i5, true, false, i6, enchantmentLevel(stack, Enchantments.WIND_BURST), smashDamage(player8, stack, living5)
               );
            }
         }
      }

      return ActionOwnership.bestMaceSlot(snapshots, flag6, this.pick.is("Wind Burst"));
   }

   private static float smashDamage(ClientPlayerEntity player9, ItemStack stack2, LivingEntity living6) {
      return ActionOwnership.maceDamageEstimate(
         CombatState.attackDamage(player9.getMainHandStack()),
         CombatState.getAttackCooldownProgress(player9),
         player9.fallDistance,
         stack2.isOf(Items.MACE),
         MaceItem.shouldDealAdditionalDamage(player9),
         enchantmentLevel(stack2, Enchantments.DENSITY),
         CombatState.canCrit(player9, living6),
         enchantmentLevel(stack2, Enchantments.SHARPNESS),
         living6.getArmor(),
         (float)living6.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS),
         enchantmentLevel(stack2, Enchantments.BREACH)
      );
   }

   private static int enchantmentLevel(ItemStack stack3, RegistryKey<Enchantment> registryKey) {
      for (Entry entry2 : stack3.getEnchantments().getEnchantmentEntries()) {
         if (((RegistryEntry)entry2.getKey()).matchesKey(registryKey)) {
            return entry2.getIntValue();
         }
      }

      return 0;
   }

   @Override
   public void onTick() {
      boolean flag7 = this.z;
      this.z = false;
      MinecraftClient client4 = getMc();
      if (client4.player != null) {
         this.confirmSmash(client4.player);
      }

      this.text = this.flag ? (this.flag2 ? "Waiting for the server" : "Smash used this fall") : "Waiting";
      if (this.livingEntity3 != null && !this.flag3) {
         this.tickNextTick(client4);
      } else {
         this.livingEntity3 = this.flag3 && this.livingEntity3 != null && client4.player != null && this.intValue5 == client4.player.age ? this.livingEntity3 : null;
         if (!this.isAssistEnabled()) {
            this.releaseAim();
         } else {
            LivingEntity living7 = this.silentAim.getValue() ? this.findTarget(client4) : null;
            if (living7 == null) {
               this.releaseAim();
            }

            if (CombatState.canAct(client4, ViewController.Owner.MACE) && HotbarSwapSession.isAvailable(this)) {
               ClientPlayerEntity player10 = client4.player;
               EntityHitResult entityHitResult = CombatState.crosshairEntity(client4);
               LivingEntity living8 = this.targetFrom(player10, entityHitResult, living7);
               int i7 = living8 == null && living7 == null ? 0 : 1;
               String text6 = ActionOwnership.describeBlocker(
                  CombatState.isInWorld(player10),
                  CombatState.isAttackPressed(client4),
                  CombatState.isUsePressed(client4),
                  living7 == null && RotationArbiter.isActive(),
                  CombatState.isBusy(client4, player10),
                  player10.getVelocity().y < 0.0,
                  MaceItem.shouldDealAdditionalDamage(player10),
                  player10.fallDistance,
                  this.minFall.getValue(),
                  this.flag && !this.flag2,
                  this.flag2,
                  living8 != null && this.maceSlotFor(player10, living8) >= 0,
                  living8 != null
               );
               if (text6 == null) {
                  this.decideSmash(client4, player10, entityHitResult, living8, living7, flag7);
               } else if (i7 != 0) {
                  this.logHeld(text6, player10, living7);
               }

               if (living7 != null && (!this.flag || this.flag2)) {
                  if (!CombatState.isInWorld(player10)) {
                     this.silentAim(client4, living7);
                  }
               } else {
                  this.releaseAim();
               }
            } else {
               this.releaseAim();
            }
         }
      }
   }

   private LivingEntity targetFrom(ClientPlayerEntity player11, EntityHitResult entityHitResult2, LivingEntity living9) {
      if (!(entityHitResult2 != null && entityHitResult2.getEntity() instanceof LivingEntity living10)) {
         return null;
      } else if (!this.smashAssist.getValue() && living10 != living9) {
         return null;
      } else {
         return CombatState.isValidTarget(player11, living10) && (living10 instanceof PlayerEntity || this.mobs.getValue()) ? living10 : null;
      }
   }

   private void logHeld(String text7, ClientPlayerEntity player12, LivingEntity living11) {
      if (!text7.equals(this.text2)) {
         this.text2 = text7;
         ClientLog.info(
            "Mace",
            "Smash held: {}; fall {}, speed {}{}",
            text7,
            format(player12.fallDistance),
            format(player12.getVelocity().y),
            living11 == null ? "" : ", Silent Aim target " + nameOf(living11) + " at " + format(RayBoxMath.distanceTo(player12.getEyePos(), living11.getBoundingBox()))
         );
      }
   }

   private void decideSmash(MinecraftClient client5, ClientPlayerEntity player13, EntityHitResult entityHitResult3, LivingEntity living12, LivingEntity living13, boolean flag8) {
      this.text2 = "";
      ActionOwnership.Timing timing3 = ActionOwnership.timingOf(
         this.y.getValue(),
         CombatState.isShielding(living12, player13),
         CombatState.isRecentTarget(living12),
         CombatState.shieldBreakSlot(player13) >= 0,
         this.maceSlotFor(player13, living12) >= 0
      );
      if ((timing3 != ActionOwnership.Timing.NEXT_TICK || !hasFallSpace(player13, living12)) && timing3 != ActionOwnership.Timing.BREAK_ONLY) {
         if (timing3 == ActionOwnership.Timing.NONE && CombatState.isShielding(living12, player13) && !CombatState.isRecentTarget(living12)) {
            this.logHeld("raised shield and no axe in the hotbar", player13, living13);
         } else if (this.shouldDelay(player13, living12)) {
            this.z = true;
            this.clientPlayerEntity = player13;
            this.lock = client5.world;
            this.intValue = player13.age;
            player13.setSprinting(false);
            CombatState.larpAttackDelay2(client5, Math.max(CombatState.larpAttackDelay(client5), 1));
            this.text = "Delaying smash";
            if (!flag8) {
               ClientLog.debug("Mace", "Delaying smash while the predicted next step remains in reach");
            }
         } else if (timing3 != ActionOwnership.Timing.NONE) {
            this.shieldBreakHit(client5, player13, living12, timing3);
         } else {
            int i8 = this.maceSlotFor(player13, living12);
            if (i8 == player13.getInventory().getSelectedSlot() || this.hotbarSwapSession.swapTo(player13, i8)) {
               if (CombatState.canAttack(client5, entityHitResult3)) {
                  this.awaitServer(player13, living12);
                  CombatState.resetCooldowns(client5);
                  ClientLog.info(
                     "Mace",
                     "Smash sent on {}: fall {}, speed {}, silent={}",
                     nameOf(living12),
                     format(player13.fallDistance),
                     format(player13.getVelocity().y),
                     living12 == living13
                  );
               } else {
                  ClientLog.info("Mace", "Smash attack refused by the client gate on {}", nameOf(living12));
               }
            }
         }
      } else {
         this.shieldBreakHit(client5, player13, living12, timing3);
      }
   }

   private void shieldBreakHit(MinecraftClient client6, ClientPlayerEntity player14, LivingEntity living14, ActionOwnership.Timing timing4) {
      int i9 = CombatState.shieldBreakSlot(player14);
      int i10 = this.maceSlotFor(player14, living14);
      if (this.hotbarSwapSession.swapTo(player14, i9)) {
         int i11 = timing4 == ActionOwnership.Timing.SAME_TICK ? 1 : 0;
         boolean flag9 = InteractionCoordinator.attackOwned(this, living14, () -> {
            client6.interactionManager.attackEntity(player14, living14);
            player14.swingHand(Hand.MAIN_HAND);
            CombatState.onHit(living14);
            if (i11 != 0 && this.hotbarSwapSession.swapTo(player14, i10)) {
               client6.interactionManager.attackEntity(player14, living14);
               player14.swingHand(Hand.MAIN_HAND);
            }
         });
         if (!flag9) {
            this.hotbarSwapSession.restore(client6, true);
            ClientLog.info("Mace", "Stun Slam refused: this tick's attack belongs to another owner");
         } else {
            CombatState.resetCooldowns(client6);
            if (i11 != 0) {
               this.awaitServer(player14, living14);
               this.text = "Stun Slam";
               ClientLog.info(
                  "Mace", "Stun Slam on {}: axe slot {} then mace slot {} in one tick, fall {}", nameOf(living14), i9 + 1, i10 + 1, format(player14.fallDistance)
               );
            } else if (timing4 == ActionOwnership.Timing.NEXT_TICK) {
               this.livingEntity3 = living14;
               this.intValue5 = player14.age;
               this.flag3 = false;
               this.text = "Stun Slam";
               ClientLog.info("Mace", "Stun Slam on {}: axe slot {} now, smash next tick", nameOf(living14), i9 + 1);
            } else {
               this.text = "Shield break hit";
               ClientLog.info("Mace", "Shield break hit on {} with axe slot {}; no mace for the smash", nameOf(living14), i9 + 1);
            }
         }
      }
   }

   private void tickNextTick(MinecraftClient client7) {
      ClientPlayerEntity player15 = client7.player;
      LivingEntity living15 = this.livingEntity3;
      if (player15 != null && player15.age == this.intValue5 + 1) {
         this.livingEntity3 = null;
         EntityHitResult entityHitResult4 = CombatState.crosshairEntity(client7);
         if (entityHitResult4 != null && entityHitResult4.getEntity() == living15 && MaceItem.shouldDealAdditionalDamage(player15) && !player15.isOnGround()) {
            int i12 = this.maceSlotFor(player15, living15);
            if (i12 >= 0 && this.hotbarSwapSession.swapTo(player15, i12)) {
               boolean flag10 = InteractionCoordinator.attackOwned(this, living15, () -> {
                  client7.interactionManager.attackEntity(player15, living15);
                  player15.swingHand(Hand.MAIN_HAND);
               });
               if (flag10) {
                  this.awaitServer(player15, living15);
                  CombatState.resetCooldowns(client7);
                  ClientLog.info("Mace", "Stun Slam smash on {} one tick after the axe: fall {}", nameOf(living15), format(player15.fallDistance));
               } else {
                  ClientLog.info("Mace", "Next Tick smash on {} refused: this tick's attack belongs to another owner", nameOf(living15));
               }
            } else {
               this.hotbarSwapSession.restore(client7, this.swapBack.getValue());
            }
         } else {
            ClientLog.info(
               "Mace",
               "Next Tick smash on {} skipped: {}",
               nameOf(living15),
               player15.isOnGround() ? "landed" : (!MaceItem.shouldDealAdditionalDamage(player15) ? "fall ended" : "facing left the target")
            );
            this.hotbarSwapSession.restore(client7, this.swapBack.getValue());
         }
      } else if (player15 == null || player15.age > this.intValue5 + 1) {
         this.livingEntity3 = null;
         this.hotbarSwapSession.restore(client7, this.swapBack.getValue());
      }
   }

   private void awaitServer(ClientPlayerEntity player16, LivingEntity living16) {
      this.flag = this.flag2 = true;
      this.livingEntity2 = living16;
      this.intValue2 = player16.age;
      this.intValue3 = living16.hurtTime;
      this.doubleValue = player16.getVelocity().y;
      this.text = "Waiting for the server";
   }

   private void confirmSmash(ClientPlayerEntity player17) {
      if (this.flag2 && this.livingEntity2 != null) {
         if (ActionOwnership.isFallingFast(this.doubleValue, player17.getVelocity().y, this.intValue3, this.livingEntity2.hurtTime)) {
            this.flag2 = false;
            ClientLog.info("Mace", "Smash confirmed on {} after {} ticks", nameOf(this.livingEntity2), player17.age - this.intValue2);
         } else if (player17.age - this.intValue2 >= ActionOwnership.cooldownTicks(this.latencyMs(player17))) {
            this.flag2 = false;
            if (this.intValue4 < 1 && !player17.isOnGround() && MaceItem.shouldDealAdditionalDamage(player17)) {
               this.intValue4++;
               this.flag = false;
               ClientLog.info(
                  "Mace",
                  "No server confirmation for the smash on {} after {} ticks; retrying once this fall",
                  nameOf(this.livingEntity2),
                  player17.age - this.intValue2
               );
            } else {
               ClientLog.info(
                  "Mace",
                  "No server confirmation for the smash on {}; not retrying ({})",
                  nameOf(this.livingEntity2),
                  this.intValue4 >= 1 ? "already retried" : "fall ended"
               );
            }
         }
      }
   }

   private int latencyMs(ClientPlayerEntity player18) {
      ClientPlayNetworkHandler clientPlayNetworkHandler = getMc().getNetworkHandler();
      PlayerListEntry playerListEntry = clientPlayNetworkHandler == null ? null : clientPlayNetworkHandler.getPlayerListEntry(player18.getUuid());
      return playerListEntry == null ? 0 : Math.round(playerListEntry.getLatency() / 50.0F);
   }

   private LivingEntity findTarget(MinecraftClient client8) {
      ClientPlayerEntity player19 = client8.player;
      if (player19 != null
         && client8.world != null
         && (!this.flag || this.flag2)
         && !player19.isOnGround()
         && !(player19.getVelocity().y >= 0.0)
         && ViewController.isOwner(ViewController.Owner.MACE)) {
         if (this.livingEntity != null && this.isReachable(player19, this.livingEntity, this.aimTicks(player19, this.livingEntity))) {
            return this.livingEntity;
         } else {
            Vec3d vec = player19.getEyePos();
            double d = 16.0;
            LivingEntity living17 = null;
            double d2 = Double.MAX_VALUE;

            for (Entity entity5 : client8.world
               .getOtherEntities(player19, player19.getBoundingBox().expand(Math.max(this.aimRange.getValue(), d)), arg2 -> arg2 instanceof LivingEntity)) {
               LivingEntity living18 = (LivingEntity)entity5;
               double d3 = RayBoxMath.distanceTo(vec, living18.getBoundingBox());
               if (d3 < d2 && this.isReachable(player19, living18, this.aimTicks(player19, living18))) {
                  living17 = living18;
                  d2 = d3;
               }
            }

            return living17;
         }
      } else {
         return null;
      }
   }

   private double aimTicks(ClientPlayerEntity player20, LivingEntity living19) {
      RotationAngles rotationAngles = new RotationAngles(player20.getYaw(), player20.getPitch());
      int i13 = this.getRotationEngine().ticksToReach(rotationAngles, RotationMath.anglesTo(aimPoint(player20, living19)));
      return ActionOwnership.attackWindow(this.aimRange.getValue(), this.x.getValue(), -player20.getVelocity().y, i13, player20.getEntityInteractionRange());
   }

   public double fallHeight(ClientPlayerEntity player21) {
      if (!this.isEnabled()) {
         return 0.0;
      } else if (!this.isRuntimeActive()
         || !this.silentAim.getValue()
         || player21 == null
         || this.rangeRing.is("Off")
         || this.rangeRing.is("In Air") && player21.isOnGround()) {
         return 0.0;
      } else {
         RotationAngles rotationAngles2 = new RotationAngles(player21.getYaw(), player21.getPitch());
         int i14 = this.getRotationEngine().ticksToReach(rotationAngles2, new RotationAngles(player21.getYaw(), 90.0F));
         return ActionOwnership.attackWindow(this.aimRange.getValue(), this.x.getValue(), -player21.getVelocity().y, i14, player21.getEntityInteractionRange());
      }
   }

   public LivingEntity getLivingEntity() {
      if (!this.isEnabled()) {
         return null;
      } else {
         return this.targetMark.getValue() && this.hasTarget() ? this.livingEntity : null;
      }
   }

   private boolean isReachable(ClientPlayerEntity player22, LivingEntity living20, double d4) {
      Vec3d vec2 = player22.getEyePos();
      return CombatState.isValidTarget(player22, living20)
         && (living20 instanceof PlayerEntity || this.mobs.getValue())
         && RayBoxMath.distanceTo(vec2, living20.getBoundingBox()) <= d4
         && this.canSmash(player22, living20)
         && CombatState.hasLineOfSight(player22, vec2, aimPoint(player22, living20));
   }

   private static Vec3d aimPoint(ClientPlayerEntity player23, LivingEntity living21) {
      Box box = living21.getBoundingBox();
      Vec3d vec3 = player23.getEyePos();
      Box box2 = box.contract(Math.min(0.1, box.getLengthX() * 0.25), Math.min(0.1, box.getLengthY() * 0.25), Math.min(0.1, box.getLengthZ() * 0.25));
      Vec3d vec4 = new Vec3d(Math.clamp(vec3.x, box2.minX, box2.maxX), Math.clamp(vec3.y, box2.minY, box2.maxY), Math.clamp(vec3.z, box2.minZ, box2.maxZ));
      Vec3d vec5 = new Vec3d(box.getCenter().x, box.minY + box.getLengthY() * 0.6, box.getCenter().z);
      return InteractionCoordinator.aimPoint(living21, player23.getEntityInteractionRange(), vec5, HitboxAim.centerPoint(box, vec4)).orElse(vec5);
   }

   private RotationEngine getRotationEngine() {
      String text8 = this.rotation.getValue();

      return (RotationEngine)(switch (text8) {
         case "FunTime" -> this.funTimeRotation;
         case "Polar" -> this.polarRotation;
         case "Matrix" -> this.matrixRotation;
         case "Legit" -> this.legitRotation;
         default -> this.slothRotation;
      });
   }

   private void silentAim(MinecraftClient client9, LivingEntity living22) {
      ClientPlayerEntity player24 = client9.player;
      if (!InteractionCoordinator.isTurnOf(this)) {
         this.releaseAim();
      } else {
         RotationEngine rotationEngine2 = this.getRotationEngine();
         if (rotationEngine2 != this.rotationEngine) {
            if (this.rotationEngine != null) {
               this.rotationEngine.reset();
            }

            this.rotationEngine = rotationEngine2;
         }

         Box box3 = living22.getBoundingBox();
         if (living22 != this.livingEntity) {
            this.rotationEngine.targetChanged(living22);
            ClientLog.info(
               "Mace",
               "Silent Aim target {} at {} blocks, falling {} blocks/tick, rotation={}",
               nameOf(living22),
               format(RayBoxMath.distanceTo(player24.getEyePos(), box3)),
               format(-player24.getVelocity().y),
               this.rotation.getValue()
            );
         }

         this.livingEntity = living22;
         ViewController.acquire(ViewController.Owner.MACE);
         if (ViewController.getOwner() != ViewController.Owner.MACE) {
            this.livingEntity = null;
         } else {
            RotationAngles rotationAngles3 = new RotationAngles(player24.getYaw(), player24.getPitch());
            double d5 = player24.getEntityInteractionRange();
            int i15 = RayBoxMath.distanceTo(player24.getEyePos(), box3) <= d5 ? 1 : 0;
            ClientPlayerEntityAccessor clientPlayerEntityAccessor = (ClientPlayerEntityAccessor)player24;
            boolean flag11 = PlayerRaycast.canHit(player24, box3.expand(living22.getTargetingMargin()), clientPlayerEntityAccessor.larpYRotLast(), clientPlayerEntityAccessor.larpXRotLast(), d5 + 1.0, false);
            RotationAngles rotationAngles4 = this.rotationEngine.rotate(rotationAngles3, RotationMath.anglesTo(aimPoint(player24, living22)), living22, i15 != 0, flag11);
            float[] fs = ClickTiming.jitterAngles(rotationAngles3.yaw, rotationAngles3.pitch, rotationAngles4.yaw, rotationAngles4.pitch, this.turnSpeed.getValue());
            rotationAngles4 = new RotationAngles(fs[0], fs[1]);
            rotationAngles4 = this.rotationEngine == this.legitRotation ? this.legitRotation.filter(rotationAngles3, rotationAngles4) : RotationMath.snapToGrid(rotationAngles3, rotationAngles4);
            RotationArbiter.request(this, RotationArbiter.Owner.MACE, rotationAngles4.yaw, rotationAngles4.pitch, 1.0);
            if (!RotationArbiter.isOwnedBy(RotationArbiter.Owner.MACE)) {
               ClientLog.debug("Mace", "Silent Aim yielded to a higher rotation owner");
               this.releaseAim();
            } else if (!this.z) {
               this.text = "Silent aim";
            }
         }
      }
   }

   private void releaseAim() {
      if (this.livingEntity != null && this.rotationEngine != null) {
         this.rotationEngine.reset();
      }

      this.livingEntity = null;
      ViewController.tick(ViewController.Owner.MACE);
   }

   public float strafeYaw(float f, float f2) {
      if (this.isEnabled()) {
         return this.hasTarget() ? Aura.angleLerp(f, f2, 35.0F, 0.25F) : f;
      } else {
         return f;
      }
   }

   public boolean hasTarget() {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && this.silentAim.getValue()
            && this.livingEntity != null
            && this.livingEntity.isAlive()
            && !this.livingEntity.isRemoved()
            && InteractionCoordinator.isInteractionAllowed(this)
         : false;
   }

   public void markSmashUsed() {
      if (this.isEnabled()) {
         this.flag = true;
         this.text = "Smash used this fall";
      }
   }

   public boolean canSmash(ClientPlayerEntity player25, LivingEntity living23) {
      if (!this.isEnabled()) {
         return false;
      } else {
         boolean flag12 = player25.getMainHandStack().isOf(Items.MACE);
         int i16 = !flag12
               && this.autoSwap.getValue()
               && this.isRuntimeActive()
               && !this.flag
               && MaceItem.shouldDealAdditionalDamage(player25)
               && player25.fallDistance >= this.minFall.getValue()
               && this.bestMaceSlot(player25, living23, true) >= 0
            ? 1
            : 0;
         return ActionOwnership.canSmash(
            this.isRuntimeActive(),
            this.flag,
            MaceItem.shouldDealAdditionalDamage(player25),
            player25.fallDistance,
            this.minFall.getValue(),
            flag12,
            this.autoSwap.getValue(),
            i16 != 0
         );
      }
   }

   public boolean shouldDelay(ClientPlayerEntity player26, LivingEntity living24) {
      return this.isEnabled()
         ? ActionOwnership.shouldSwap(
            hasFallSpace(player26, living24),
            this.smashTiming.is("Delayed"),
            CombatState.getAttackCooldownProgress(player26),
            player26.getAttackCooldownProgress(1.5F),
            living24.hurtTime,
            player26.isSprinting()
         )
         : false;
   }

   private static boolean hasFallSpace(ClientPlayerEntity player27, LivingEntity living25) {
      Vec3d vec6 = player27.getVelocity();
      return ActionOwnership.hasClearPath(
         player27.getEntityWorld().isSpaceEmpty(player27, player27.getBoundingBox().offset(vec6)),
         player27.getEntityInteractionRange(),
         player27.getEyePos(),
         vec6,
         living25.getBoundingBox(),
         living25.getEntityPos().subtract(living25.lastX, living25.lastY, living25.lastZ),
         living25.getTargetingMargin(),
         player27.getRotationVec(1.0F),
         (arg3, arg4) -> CombatState.hasLineOfSight(player27, arg3, arg4)
      );
   }

   public static boolean isAimActive() {
      if (mace != null && mace.isEnabled()) {
         Mace mace3 = mace;
         if (mace3 != null && mace3.isRuntimeActive() && mace3.isAssistEnabled()) {
            MinecraftClient client10 = getMc();
            if (client10.player == null) {
               return false;
            } else {
               return ViewController.getOwner() == ViewController.Owner.MACE
                  ? true
                  : client10.player == mace3.clientPlayerEntity
                     && client10.world == mace3.lock
                     && client10.currentScreen == null
                     && client10.player.age >= mace3.intValue
                     && (long)client10.player.age - mace3.intValue <= 1L;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static PlayerInput applySprint(ClientPlayerEntity player28, PlayerInput playerInput) {
      if (mace != null && mace.isEnabled()) {
         Mace mace4 = mace;
         if (mace4 != null && mace4.isRuntimeActive() && player28 != null && player28 == getMc().player && ViewController.getOwner() == ViewController.Owner.MACE) {
            if (player28.isSprinting()) {
               player28.setSprinting(false);
               ClientLog.debug("Mace", "Silent Aim lock released sprint");
            }

            return CombatState.withoutMovement(playerInput);
         } else {
            return playerInput;
         }
      } else {
         return playerInput;
      }
   }

   private void setWaiting() {
      this.flag = this.flag2 = false;
      this.z = false;
      this.livingEntity2 = null;
      this.intValue4 = 0;
      this.livingEntity3 = null;
      this.text2 = "";
      this.clientPlayerEntity = null;
      this.lock = null;
      this.intValue = Integer.MIN_VALUE;
      this.text = "Waiting";
   }

   private static String nameOf(Entity entity6) {
      return entity6 == null ? "?" : entity6.getName().getString();
   }

   private static String format(double d6) {
      return String.format(Locale.ROOT, "%.2f", d6);
   }

   private static BooleanSetting boolSetting(String text9, String text10, String text11, boolean flag13) {
      return new BooleanSetting(text9, text11, flag13) {
         @Override
         public String getDisplayName() {
            return text10;
         }
      };
   }

   private static NumberSetting numberSetting(String text12, String text13, String text14, double d7, double d8, double d9, double d10) {
      return new NumberSetting(text12, text14, d7, d8, d9, d10) {
         @Override
         public String getDisplayName() {
            return text13;
         }
      };
   }

   private static ModeSetting modeSetting(String text15, String text16, String text17, String text18, String... var4) {
      return new ModeSetting(text15, text17, text18, var4) {
         @Override
         public String getDisplayName() {
            return text16;
         }
      };
   }
}
