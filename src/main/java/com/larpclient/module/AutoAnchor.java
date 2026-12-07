package com.larpclient.module;

import com.larpclient.AnchorDamage;
import com.larpclient.BlockPlacementController;
import com.larpclient.ClientLog;
import com.larpclient.ExplosionDamage;
import com.larpclient.InteractionCoordinator;
import com.larpclient.LarpClient;
import com.larpclient.PlacementPreview;
import com.larpclient.RotationArbiter;
import com.larpclient.SharedRenderEffects;
import com.larpclient.ViewController;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.attribute.EnvironmentAttributes;

public final class AutoAnchor extends Module implements PlacementPreview.Callback, BlockPlacementController.Callback {
   private static final int INT_VALUE = 12;
   private static final int INT_VALUE2 = 2;
   private static AutoAnchor autoAnchor;
   private final NumberSetting range = this.number("Range", "Anchor reach, capped by native block interaction distance", 4.5, 2.0, 6.0, 0.1);
   private final NumberSetting delay = this.number("Delay", "Ticks between confirmed anchor steps", 0.0, 0.0, 20.0, 1.0);
   private final BooleanSetting autoSwitch = this.bool("Auto Switch", "Use hotbar items and restore the selected slot after each step", true);
   private final BooleanSetting safeAnchor = this.bool(
      "Safe Anchor", "Place a block between you and the anchor before detonating, where it leaves you least exposed", true
   );
   private final ModeSetting shieldBlock = this.addSetting(
      new ModeSetting("Shield Block", "Block placed as the shield; the blast hurts players before it breaks blocks", "Glowstone", "Glowstone", "Obsidian")
   );
   private final BooleanSetting players = this.bool("Players", "Target other survival players", true);
   private final BooleanSetting mobs = this.bool("Mobs", "Also target hostile mobs for combat or testing", false);
   private final NumberSetting targetRange = this.number("Target Range", "Search distance for opponents", 8.0, 2.0, 14.0, 0.5);
   private final NumberSetting minDamage = this.number("Min Damage", "Minimum estimated target damage in HP", 6.0, 0.0, 36.0, 0.5);
   private final BooleanSetting antiSelf = this.bool("Anti Self", "Reject excessive or lethal estimated self damage", true);
   private final NumberSetting z = this.number("Max Self Damage", "Maximum estimated self damage in HP", 8.0, 0.0, 36.0, 0.5);
   private final BooleanSetting pauseUsingItem = this.bool("Pause Using Item", "Pause while eating, drinking or using an item", true);
   private final ModeSetting rotation = this.addSetting(
      new ModeSetting("Rotation", "Visible turns the player while your camera stays free; Crosshair waits for your aim", "Visible", "Visible", "Crosshair")
   );
   private final PlacementPreview placementPreview;
   private AutoAnchor.Snapshot snapshot;
   private String text;
   private String text2 = "";
   private String text3 = "";
   private String text4 = "Waiting for a target";
   private BooleanSupplier booleanSupplier;
   private long longValue;
   private long longValue2;
   private Object y;
   private Object lock;
   private Object lock2;
   private Object lock3;
   private int intValue;

   public AutoAnchor() {
      super("AutoAnchor", "Automatically place, charge and detonate respawn anchors", Category.COMBAT, -1);
      autoAnchor = this;
      this.shieldBlock.visibleWhen(this.safeAnchor::getValue);
      this.z.visibleWhen(this.antiSelf::getValue);
      this.rotation.onChanged(arg -> {
         this.cancel("Rotation changed");
         this.claimView();
      });
      this.placementPreview = new PlacementPreview(this, arg -> this.addSetting(arg), 0.5, 0.3);
   }

   private NumberSetting number(String text5, String text6, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text5, text6, d, d2, d3, d4));
   }

   private BooleanSetting bool(String text7, String text8, boolean flag) {
      return this.addSetting(new BooleanSetting(text7, text8, flag));
   }

   public static AutoAnchor getAutoAnchor() {
      return autoAnchor;
   }

   public List<Setting<?>> placementSettings() {
      return List.of(this.range, this.delay, this.autoSwitch, this.safeAnchor, this.shieldBlock);
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.players, this.mobs, this.targetRange);
   }

   public List<Setting<?>> damageSettings() {
      return List.of(this.minDamage, this.antiSelf, this.z, this.pauseUsingItem);
   }

   public List<Setting<?>> getRotation() {
      return List.of(this.rotation);
   }

   @Override
   public PlacementPreview placementHighlight() {
      return this.placementPreview;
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
      return this.isEnabled() ? this.text4 : "";
   }

   @Override
   public void onEnable() {
      this.y = this.lock = null;
      this.cancel("Waiting for a target");
      this.placementPreview.onToggle();
      ClientLog.info(
         "AutoAnchor",
         "Enabled; rotation={}, range={}, safeAnchor={}, minDamage={}, maxSelf={}",
         this.rotation.getValue(),
         this.range.getValue(),
         this.safeAnchor.getValue(),
         this.minDamage.getValue(),
         this.antiSelf.getValue() ? this.z.getValue() : "off"
      );
   }

   @Override
   public void onDisable() {
      this.cancel("Waiting for a target");
      this.claimView();
      this.placementPreview.clearFades();
      this.y = this.lock = null;
      ClientLog.info("AutoAnchor", "Disabled; anchor intents and server waits cleared");
   }

   @Override
   public void aimPlacement(float f, float f2) {
      if (this.isEnabled() && ViewController.isOwner(ViewController.Owner.AUTOANCHOR)) {
         RotationArbiter.apply(RotationArbiter.Owner.PLACEMENT, f, f2, 1.0);
         if (RotationArbiter.isOwnedBy(RotationArbiter.Owner.PLACEMENT)) {
            this.lock2 = mc.player;
            this.lock3 = mc.world;
            this.intValue = mc.player.age;
            ViewController.acquire(ViewController.Owner.AUTOANCHOR);
         } else {
            this.claimView();
         }
      }
   }

   private void claimView() {
      this.lock2 = this.lock3 = null;
      ViewController.tick(ViewController.Owner.AUTOANCHOR);
   }

   public boolean isVisibleMode() {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && this.rotation.is("Visible")
            && mc.player != null
            && this.lock2 == mc.player
            && this.lock3 == mc.world
            && mc.player.age >= this.intValue
            && mc.player.age - this.intValue <= 1
            && (!this.pauseUsingItem.getValue() || !mc.player.isUsingItem())
         : false;
   }

   public float headYaw(float f3) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive()
            && ViewController.getOwner() == ViewController.Owner.AUTOANCHOR
            && RotationArbiter.isOwnedBy(RotationArbiter.Owner.PLACEMENT)) {
            mc.player.setHeadYaw(mc.player.getYaw());
            return mc.player.getYaw();
         } else {
            return f3;
         }
      } else {
         return f3;
      }
   }

   @Override
   public void onTick() {
      this.placementPreview.setTarget(null);
      BlockPlacementController.cancel(this);
      if (!this.isInGame()) {
         this.cancel("Waiting for a world");
      } else {
         if (this.y != mc.player || this.lock != mc.world) {
            this.cancel("Waiting for a target");
            this.y = mc.player;
            this.lock = mc.world;
         }

         boolean flag2 = false;

         try {
            flag2 = true;
            this.awaitConfirmation();
            flag2 = false;
         } finally {
            if (flag2 && !this.text4.equals(this.text3)) {
               this.text3 = this.text4;
               ClientLog.debug("AutoAnchor", "Status: {}", this.text4);
            }
         }

         if (!this.text4.equals(this.text3)) {
            this.text3 = this.text4;
            ClientLog.debug("AutoAnchor", "Status: {}", this.text4);
         }
      }
   }

   private void awaitConfirmation() {
      long l = mc.world.getTime();
      if (this.text != null) {
         if (!this.booleanSupplier.getAsBoolean()) {
            if (l - this.longValue > 12L) {
               ClientLog.info("AutoAnchor", "No server update after {} ticks for: {}; replanning", 12, this.text);
               this.cancel("Server did not confirm the last step");
               return;
            }

            if (this.snapshot != null) {
               this.placementPreview.setTarget(this.snapshot.anchor());
            }

            this.text4 = "Waiting for " + this.text;
            return;
         }

         ClientLog.debug("AutoAnchor", "Server confirmed: {}", this.text);
         if (this.text.equals("detonation")) {
            this.snapshot = null;
         }

         this.text = null;
         this.longValue2 = l + this.delay.getValue().intValue();
      }

      String text9 = this.pauseReason();
      if (text9 != null) {
         this.snapshot = null;
         this.text4 = text9;
      } else if (l < this.longValue2) {
         if (this.snapshot != null) {
            this.placementPreview.setTarget(this.snapshot.anchor());
         }
      } else {
         List list = this.targets();
         if (list.isEmpty()) {
            this.snapshot = null;
            this.text4 = this.mobs.getValue() ? "No target in range" : "No target (enable Mobs to test on hostile mobs)";
         } else {
            if (this.snapshot != null) {
               this.snapshot = this.nextStep(this.snapshot, list);
            }

            if (this.snapshot == null) {
               this.snapshot = this.plan(list);
            }

            if (this.snapshot == null) {
               this.text4 = this.text2;
            } else {
               this.placementPreview.setTarget(this.snapshot.anchor());
               SharedRenderEffects.setTarget(this.snapshot.target());
               this.executeStep(this.snapshot);
            }
         }
      }
   }

   private String pauseReason() {
      if (!InteractionCoordinator.canAct() || !mc.isWindowFocused()) {
         return "Paused: screen, focus or detached camera";
      } else if (this.pauseUsingItem.getValue() && mc.player.isUsingItem()) {
         return "Paused while using an item";
      } else if (mc.player.shouldCancelInteraction()) {
         return "Paused while sneaking";
      } else if (this.isAnchorWorking(mc.player.getBlockPos())) {
         return "Anchors set spawn here, so they cannot explode";
      } else {
         return this.rotation.is("Visible") && !ViewController.isOwner(ViewController.Owner.AUTOANCHOR) ? "Paused for another camera owner" : null;
      }
   }

   private void executeStep(AutoAnchor.Snapshot snapshot2) {
      BlockState state = mc.world.getBlockState(snapshot2.anchor());
      BlockPos pos2 = snapshot2.anchor();
      if (!state.isOf(Blocks.RESPAWN_ANCHOR)) {
         this.retryStep(true, pos2, Items.RESPAWN_ANCHOR, "anchor placement", () -> mc.world.getBlockState(pos2).isOf(Blocks.RESPAWN_ANCHOR));
      } else if (state.get(RespawnAnchorBlock.CHARGES) == 0) {
         this.retryStep(false, pos2, Items.GLOWSTONE, "anchor charge", () -> this.chargesAt(pos2) > 0);
      } else if (snapshot2.shield() != null && BlockPlacementController.isPlaceable2(snapshot2.shield())) {
         BlockPos pos3 = snapshot2.shield();
         this.retryStep(true, pos3, this.shieldItem(), "shield placement", () -> !BlockPlacementController.isPlaceable2(pos3));
      } else {
         if (mc.player.getOffHandStack().isOf(Items.GLOWSTONE) && state.get(RespawnAnchorBlock.CHARGES) < 4) {
            this.text4 = "Move offhand glowstone before detonation";
            return;
         }

         Item item2 = this.getItem();
         if (item2 == null) {
            this.text4 = "A hotbar item other than glowstone is required to detonate";
            return;
         }

         this.retryStep(false, pos2, item2, "detonation", () -> !mc.world.getBlockState(pos2).isOf(Blocks.RESPAWN_ANCHOR));
      }
   }

   private void retryStep(boolean flag3, BlockPos pos4, Item item3, String text10, BooleanSupplier condition) {
      AutoAnchor.Snapshot snapshot3 = this.snapshot;
      BooleanSupplier condition2 = () -> this.snapshot == snapshot3 && this.text == null && this.pauseReason() == null;
      Consumer consumer = arg2 -> {
         if (!(Boolean)arg2) {
            this.text4 = "Anchor " + text10 + " rejected; retrying";
         } else {
            this.text = text10;
            this.booleanSupplier = condition;
            this.longValue = mc.world.getTime();
            if (text10.equals("detonation")) {
               ClientLog.info(
                  "AutoAnchor",
                  "Detonating anchor at {}: {} HP on {}, {} HP to you, {}% exposed{}",
                  pos4.toShortString(),
                  String.format(Locale.ROOT, "%.1f", snapshot3.damage()),
                  snapshot3.target().getName().getString(),
                  String.format(Locale.ROOT, "%.1f", snapshot3.self()),
                  Math.round(snapshot3.exposure() * 100.0),
                  snapshot3.shield() == null ? "" : " behind a shield at " + snapshot3.shield().toShortString()
               );
            }
         }
      };
      boolean flag4 = this.rotation.is("Visible");
      boolean flag5 = flag3
         ? BlockPlacementController.place(this, pos4, item3, this.range.getValue(), flag4, this.autoSwitch.getValue(), condition2, consumer)
         : BlockPlacementController.placeFacing(this, pos4, item3, this.range.getValue(), flag4, this.autoSwitch.getValue(), condition2, consumer);
      this.text4 = flag5
         ? String.format(
            Locale.ROOT,
            "%s%s; %.1f HP on %s",
            Character.toUpperCase(text10.charAt(0)),
            text10.substring(1),
            this.snapshot.damage(),
            this.snapshot.target().getName().getString()
         )
         : (flag4 ? "No reachable face for " + text10 : "Aim at the " + (flag3 ? "support" : "anchor") + " for " + text10);
   }

   private boolean isAnchorWorking(BlockPos pos5) {
      return Boolean.TRUE.equals(mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, pos5));
   }

   private int chargesAt(BlockPos pos6) {
      BlockState state2 = mc.world.getBlockState(pos6);
      return state2.isOf(Blocks.RESPAWN_ANCHOR) ? state2.get(RespawnAnchorBlock.CHARGES) : 0;
   }

   private Item shieldItem() {
      return this.shieldBlock.is("Obsidian") ? Items.OBSIDIAN : Items.GLOWSTONE;
   }

   private Item getItem() {
      ItemStack stack = mc.player.getOffHandStack();
      ItemStack stack2 = mc.player.getMainHandStack();
      if (!stack2.isOf(Items.GLOWSTONE)) {
         return stack2.isEmpty() ? Items.AIR : stack2.getItem();
      } else {
         if (this.autoSwitch.getValue()) {
            for (int i = 0; i < 9; i++) {
               ItemStack stack3 = mc.player.getInventory().getStack(i);
               if (!stack3.isOf(Items.GLOWSTONE) && (stack3.isEmpty() ? !stack.isEmpty() : !stack.isOf(stack3.getItem()))) {
                  return stack3.isEmpty() ? Items.AIR : stack3.getItem();
               }
            }
         }

         return null;
      }
   }

   private boolean isValidTarget(LivingEntity living) {
      if (living == mc.player
         || !living.isAlive()
         || living.isRemoved()
         || living.isSpectator()
         || living.getEntityWorld() != mc.world
         || mc.player.distanceTo(living) > this.targetRange.getValue()
         || mc.player.isTeammate(living)) {
         return false;
      } else if (living instanceof PlayerEntity player2) {
         if (this.players.getValue() && !player2.getAbilities().invulnerable) {
            MCFriend mCFriend = LarpClient.getInstance().getModuleManager().get(MCFriend.class);
            return mCFriend == null || !mCFriend.contains(player2.getName().getString());
         } else {
            return false;
         }
      } else {
         return this.mobs.getValue() && living instanceof Monster;
      }
   }

   private List<LivingEntity> targets() {
      ArrayList list2 = new ArrayList();

      for (Entity entity2 : mc.world.getEntities()) {
         if (entity2 instanceof LivingEntity living2 && this.isValidTarget(living2)) {
            list2.add(living2);
         }
      }

      list2.sort(Comparator.comparingDouble((net.minecraft.entity.Entity entity) -> mc.player.squaredDistanceTo(entity)));
      return list2.size() > 4 ? new ArrayList<>(list2.subList(0, 4)) : list2;
   }

   private double reach() {
      return Math.min(this.range.getValue(), mc.player.getBlockInteractionRange());
   }

   private boolean isSelfSafe(double d5) {
      return !this.antiSelf.getValue() || ExplosionDamage.isLethal(d5, this.z.getValue(), mc.player.getHealth() + mc.player.getAbsorptionAmount());
   }

   private AutoAnchor.Snapshot evaluate(BlockPos pos7, BlockPos pos8, List<LivingEntity> list3, double d6, double d7) {
      LivingEntity living3 = null;
      double d8 = 0.0;

      for (LivingEntity living4 : list3) {
         double d9 = AnchorDamage.damageWithArmor(living4, pos7, pos8);
         if (d9 > d8) {
            d8 = d9;
            living3 = living4;
         }
      }

      return living3 == null ? null : new AutoAnchor.Snapshot(pos7, pos8, living3, d8, d6, d7);
   }

   private AutoAnchor.Snapshot nextStep(AutoAnchor.Snapshot snapshot4, List<LivingEntity> list4) {
      boolean flag6 = mc.world.getBlockState(snapshot4.anchor()).isOf(Blocks.RESPAWN_ANCHOR);
      if ((flag6 || BlockPlacementController.isPlaceable2(snapshot4.anchor())) && !this.isAnchorWorking(snapshot4.anchor())) {
         if (this.hasAnchorItem(snapshot4.anchor(), flag6) && this.canPlaceAt(snapshot4.anchor(), flag6)) {
            BlockPos pos9 = snapshot4.shield() == null
                  || BlockPlacementController.isPlaceable2(snapshot4.shield())
                     && (!this.canPlaceShield(snapshot4.shield()) || !this.hasLineOfSight(snapshot4.anchor(), snapshot4.shield()))
               ? null
               : snapshot4.shield();
            float f4 = AnchorDamage.rawDamage(mc.player, snapshot4.anchor(), pos9);
            double d10 = AnchorDamage.damageAtDistance(mc.player, snapshot4.anchor(), f4);
            if (!this.isSelfSafe(d10)) {
               return null;
            } else {
               AutoAnchor.Snapshot snapshot5 = this.evaluate(snapshot4.anchor(), pos9, list4, d10, f4);
               return snapshot5 != null && snapshot5.damage() >= this.minDamage.getValue() ? snapshot5 : null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private AutoAnchor.Snapshot plan(List<LivingEntity> list5) {
      Vec3d vec = mc.player.getEyePos();
      double d11 = this.reach();
      int i2 = BlockPlacementController.slotOf(Items.RESPAWN_ANCHOR, this.autoSwitch.getValue()) != -1 ? 1 : 0;
      int i3 = BlockPlacementController.slotOf(Items.GLOWSTONE, this.autoSwitch.getValue()) != -1 ? 1 : 0;
      HashSet set2 = new HashSet();
      ArrayList list6 = new ArrayList();
      int i4 = 0;

      record u(BlockPos pos, double bound) {
      }

      for (LivingEntity living5 : list5) {
         BlockPos pos10 = living5.getBlockPos();

         for (int i5 = -1; i5 <= 2; i5++) {
            for (int i6 = -2; i6 <= 2; i6++) {
               for (int i7 = -2; i7 <= 2; i7++) {
                  BlockPos pos11 = pos10.add(i6, i5, i7);
                  if (set2.add(pos11)
                     && mc.world.isChunkLoaded(pos11)
                     && !(vec.squaredDistanceTo(Vec3d.ofCenter(pos11)) > (d11 + 1.0) * (d11 + 1.0))
                     && !this.isAnchorWorking(pos11)) {
                     boolean flag7 = mc.world.getBlockState(pos11).isOf(Blocks.RESPAWN_ANCHOR);
                     if (flag7) {
                        i4++;
                     }

                     if (flag7 ? this.hasAnchorItem(pos11, true) : i2 != 0 && i3 != 0 && BlockPlacementController.isPlaceable2(pos11)) {
                        double d12 = 0.0;

                        for (LivingEntity living6 : list5) {
                           d12 = Math.max(
                              d12,
                              (double)ExplosionDamage.applyArmor(
                                 living6, ExplosionDamage.rawDamage(living6.getEntityPos().distanceTo(Vec3d.ofCenter(pos11)), 1.0, 5.0)
                              )
                           );
                        }

                        if (d12 >= this.minDamage.getValue()) {
                           list6.add(new u(pos11, d12));
                        }
                     }
                  }
               }
            }
         }
      }

      if (list6.isEmpty()) {
         this.text2 = i2 == 0 && i4 == 0
            ? "No respawn anchors in hotbar or hands"
            : (i3 == 0 && i4 == 0 ? "No glowstone in hotbar or hands" : "No anchor spot in reach can reach Min Damage");
         return null;
      } else {
         list6.sort(Comparator.comparingDouble(u::bound).reversed());
         AutoAnchor.Snapshot snapshot8 = null;
         double d14 = Double.MAX_VALUE;
         double d15 = 0.0;

         for (u var32 : (Iterable<u>) (Iterable<?>) list6) {
            if (snapshot8 != null && var32.bound() <= snapshot8.value()) {
               break;
            }

            BlockPos pos13 = var32.pos();
            boolean flag8 = mc.world.getBlockState(pos13).isOf(Blocks.RESPAWN_ANCHOR);
            AutoAnchor.Snapshot snapshot6 = this.evaluate(pos13, null, list5, 0.0, 0.0);
            if (snapshot6 != null) {
               d15 = Math.max(d15, snapshot6.damage());
               if (!(snapshot6.damage() < this.minDamage.getValue()) && (snapshot8 == null || !(snapshot6.damage() <= snapshot8.value()))) {
                  float f6 = AnchorDamage.rawDamage(mc.player, pos13, null);
                  ArrayList list7 = new ArrayList();
                  if (this.safeAnchor.getValue() && f6 > 0.0F && BlockPlacementController.slotOf(this.shieldItem(), this.autoSwitch.getValue()) != -1) {
                     for (BlockPos pos12 : AnchorDamage.candidateSpots(pos13, mc.player.getEyePos())) {
                        if (BlockPlacementController.isPlaceable2(pos12)) {
                           float f5 = AnchorDamage.rawDamage(mc.player, pos13, pos12);
                           if (f5 < f6) {
                              list7.add(new AutoAnchor.PosExposure(pos12, f5));
                           }
                        }
                     }

                     list7.sort(Comparator.comparingDouble(AutoAnchor.PosExposure::exposure));
                  }

                  list7.add(new AutoAnchor.PosExposure(null, f6));
                  Boolean booleanValue = null;

                  for (AutoAnchor.PosExposure posExposure : (Iterable<AutoAnchor.PosExposure>) (Iterable<?>) list7) {
                     double d13 = AnchorDamage.damageAtDistance(mc.player, pos13, posExposure.exposure());
                     AutoAnchor.Snapshot snapshot7 = posExposure.pos() == null
                        ? new AutoAnchor.Snapshot(pos13, null, snapshot6.target(), snapshot6.damage(), d13, (double)f6)
                        : this.evaluate(pos13, posExposure.pos(), list5, d13, posExposure.exposure());
                     if (snapshot7 != null) {
                        d14 = Math.min(d14, snapshot7.self());
                        if (this.isSelfSafe(snapshot7.self())
                           && !(snapshot7.damage() < this.minDamage.getValue())
                           && (snapshot8 == null || !(snapshot7.value() <= snapshot8.value()))) {
                           if (booleanValue == null) {
                              booleanValue = this.canPlaceAt(pos13, flag8);
                           }

                           if (!booleanValue) {
                              break;
                           }

                           if (snapshot7.shield() == null || this.canPlaceShield(snapshot7.shield()) && this.hasLineOfSight(pos13, snapshot7.shield())) {
                              snapshot8 = snapshot7;
                              break;
                           }
                        }
                     }
                  }
               }
            }
         }

         if (snapshot8 == null) {
            this.text2 = d14 != Double.MAX_VALUE && !this.isSelfSafe(d14)
               ? String.format(Locale.ROOT, "Self damage too high: lowest %.1f HP, Max Self Damage %.1f", d14, this.z.getValue())
               : (
                  d15 < this.minDamage.getValue()
                     ? String.format(Locale.ROOT, "Target damage too low: best %.1f HP, Min Damage %.1f", d15, this.minDamage.getValue())
                     : (
                        this.rotation.is("Visible")
                           ? "No anchor spot with a reachable face or support"
                           : "Aim at an anchor or at a support beside an anchor spot"
                     )
               );
         } else {
            ClientLog.debug(
               "AutoAnchor",
               "Planned anchor at {}{}: {} HP on {}, {} HP to you",
               snapshot8.anchor().toShortString(),
               snapshot8.shield() == null ? "" : " with shield at " + snapshot8.shield().toShortString(),
               String.format(Locale.ROOT, "%.1f", snapshot8.damage()),
               snapshot8.target().getName().getString(),
               String.format(Locale.ROOT, "%.1f", snapshot8.self())
            );
         }

         return snapshot8;
      }
   }

   private boolean hasAnchorItem(BlockPos pos14, boolean flag9) {
      int i8 = BlockPlacementController.slotOf(Items.GLOWSTONE, this.autoSwitch.getValue()) != -1 ? 1 : 0;
      return !flag9
         ? i8 != 0 && BlockPlacementController.slotOf(Items.RESPAWN_ANCHOR, this.autoSwitch.getValue()) != -1
         : this.chargesAt(pos14) > 0 || i8 != 0;
   }

   private boolean canPlaceAt(BlockPos pos15, boolean flag10) {
      boolean flag11 = this.rotation.is("Visible");
      if (!flag10) {
         return BlockPlacementController.findHit(pos15, Items.RESPAWN_ANCHOR, this.range.getValue(), flag11, this.autoSwitch.getValue()) != null;
      } else if (!flag11) {
         return InteractionCoordinator.rayHitBlock(pos15, this.reach()) != null;
      } else {
         Vec3d vec2 = mc.player.getEyePos();

         for (Vec3d vec3 : AutoCrystal.adjacentFaces(pos15, vec2)) {
            if (InteractionCoordinator.rayHitBlockFrom(pos15, this.reach(), vec3.subtract(vec2)) != null) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean canPlaceShield(BlockPos pos16) {
      return BlockPlacementController.findHit(pos16, this.shieldItem(), this.range.getValue(), this.rotation.is("Visible"), this.autoSwitch.getValue()) != null;
   }

   private boolean hasLineOfSight(BlockPos pos17, BlockPos pos18) {
      Vec3d vec4 = mc.player.getEyePos();
      Box box = new Box(pos18);
      double d16 = this.reach();

      for (Vec3d vec5 : AutoCrystal.adjacentFaces(pos17, vec4)) {
         if (!(vec4.squaredDistanceTo(vec5) > d16 * d16) && !box.raycast(vec4, vec5).isPresent()) {
            BlockHitResult blockHitResult = mc.world.raycast(new RaycastContext(vec4, vec5, ShapeType.OUTLINE, FluidHandling.NONE, mc.player));
            if (blockHitResult.getType() == Type.MISS || blockHitResult.getBlockPos().equals(pos17)) {
               return true;
            }
         }
      }

      return false;
   }

   private void cancel(String text11) {
      BlockPlacementController.cancel(this);
      this.snapshot = null;
      this.text = null;
      this.booleanSupplier = null;
      this.longValue = this.longValue2 = 0L;
      this.text4 = text11;
   }

   private record PosExposure(BlockPos pos, float exposure) {
   }

   private record Snapshot(BlockPos anchor, BlockPos shield, LivingEntity target, double damage, double self, double exposure) {
      double value() {
         return this.damage - this.self * 0.25;
      }
   }
}
