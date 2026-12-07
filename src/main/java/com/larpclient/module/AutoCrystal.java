package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClickTiming;
import com.larpclient.ClientLog;
import com.larpclient.CrystalTimingTracker;
import com.larpclient.ExplosionDamage;
import com.larpclient.InteractionCoordinator;
import com.larpclient.LarpClient;
import com.larpclient.PlacementPreview;
import com.larpclient.RayBoxMath;
import com.larpclient.RotationArbiter;
import com.larpclient.SharedRenderEffects;
import com.larpclient.ViewController;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class AutoCrystal extends Module implements PlacementPreview.Callback {
   private final PlacementPreview placementPreview;
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;
   private final NumberSetting range = this.number("Range", "Maximum crystal interaction distance", 4.5, 2.0, 6.0, 0.5);
   private final NumberSetting targetRange = this.number("Target Range", "Search distance for opponents", 10.0, 2.0, 16.0, 1.0);
   private final NumberSetting y = this.number("Break Delay", "Ticks between executed attacks", 2.0, 0.0, 10.0, 1.0);
   private final NumberSetting placeDelay = this.number("Place Delay", "Ticks between placement attempts", 2.0, 0.0, 10.0, 1.0);
   private final NumberSetting minDamage = this.number(
      "Min Damage", "Minimum estimated target damage in HP; a hit that kills or pops always qualifies", 4.0, 0.0, 20.0, 0.5
   );
   private final NumberSetting facePlaceHealth = this.number(
      "Face Place Health", "Once a target's health and absorption fall to this, crystals down to 1.5 HP qualify; 0 turns it off", 8.0, 0.0, 36.0, 0.5
   );
   private final NumberSetting predictTicks = this.number(
      "Predict Ticks", "Score new crystals and obsidian against where a moving target will be after this many ticks", 2.0, 0.0, 10.0, 1.0
   );
   private final NumberSetting x = this.number("Max Self Damage", "Maximum estimated self damage in HP", 6.0, 0.0, 36.0, 0.5);
   private final BooleanSetting antiSelf = this.bool("Anti Self", "Reject excessive or lethal estimated self damage", true);
   private final BooleanSetting players = this.bool("Players", "Target other survival players", true);
   private final BooleanSetting mobs = this.bool("Mobs", "Also target hostile mobs for combat or testing", false);
   private final BooleanSetting autoSwitch = this.bool("Auto Switch", "Use hotbar crystals and restore the selected slot", true);
   private final BooleanSetting pauseUsingItem = this.bool("Pause Using Item", "Pause while eating, drinking or using an item", true);
   private final BooleanSetting place = this.bool("Place", "Place crystals on existing obsidian or bedrock", true);
   private final BooleanSetting placeObsidian = this.bool("Place Obsidian", "Place an obsidian base first when no existing base is good enough", true);
   private final ModeSetting obsidianMode = this.addSetting(
      new ModeSetting(
         "Obsidian Mode",
         "Best places obsidian when no base qualifies, or when a new one kills or adds Obsidian Gain; Lethal only where its crystal kills or pops; Damage only when no existing base qualifies",
         "Best",
         "Best",
         "Lethal",
         "Damage"
      )
   );
   private final NumberSetting obsidianGain = this.number(
      "Obsidian Gain", "Extra target damage in HP a new obsidian base must add over the best existing base", 3.0, 0.0, 20.0, 0.5
   );
   private final NumberSetting obsidianDelay = this.number("Obsidian Delay", "Ticks after placing obsidian before the crystal goes on it", 1.0, 0.0, 10.0, 1.0);
   private final BooleanSetting breakValue = this.bool("Break", "Attack crystals that can damage a target", true);
   private final ModeSetting rotation = this.addSetting(
      new ModeSetting("Rotation", "Visible turns the player while your camera stays free; Crosshair waits for your aim", "Visible", "Visible", "Crosshair")
   );
   private final NumberSetting turnSpeed = this.number("Turn Speed", "Maximum visible turn in degrees per tick", 45.0, 5.0, 180.0, 5.0);
   private final NumberSetting aimHold = this.number("Aim Hold", "Consecutive aligned ticks before acting", 1.0, 1.0, 5.0, 1.0);
   private final NumberSetting placeRange = this.number("Place Range", "Placement reach, capped by Range and native block reach", 4.5, 2.0, 6.0, 0.5);
   private final NumberSetting breakRange = this.number("Break Range", "Attack reach, capped by Range and native entity reach", 3.0, 2.0, 6.0, 0.5);
   private final NumberSetting scanInterval = this.number("Scan Interval", "Ticks to retain a valid selected action before rescoring", 2.0, 1.0, 10.0, 1.0);
   private final NumberSetting responseTimeout = this.number(
      "Response Timeout", "Ticks to wait for server crystal spawn or removal before retrying", 10.0, 2.0, 40.0, 1.0
   );
   private final BooleanSetting pauseWeakness = this.bool("Pause Weakness", "Pause placement too when weakness prevents crystal attacks", true);
   private final BooleanSetting pauseOnKill = this.bool(
      "Pause On Kill", "Stop placing and breaking after a nearby opponent dies, so explosions spare their drops", false
   );
   private final NumberSetting killPause = this.number("Kill Pause", "Seconds to stay paused after a kill", 10.0, 1.0, 60.0, 1.0);
   private final BooleanSetting workWithCrystal = this.bool("Work with Crystal", "Start while holding an end crystal", true);
   private final BooleanSetting workWithSword = this.bool("Work with Sword", "Start while holding a sword", true);
   private final BooleanSetting workWithTotem = this.bool("Work with Totem", "Start while holding a totem", true);
   private final BooleanSetting workWithFist = this.bool("Work with Fist", "Start with an empty main hand", true);
   private final NumberSetting switchDelayMin = this.delaySetting("Switch Delay Min", 1.0);
   private final NumberSetting switchDelayMax = this.delaySetting("Switch Delay Max", 50.0);
   private final NumberSetting placeDelayMin = this.delaySetting("Place Delay Min", 50.0);
   private final NumberSetting placeDelayMax = this.delaySetting("Place Delay Max", 100.0);
   private final NumberSetting breakDelayMin = this.delaySetting("Break Delay Min", 50.0);
   private final NumberSetting breakDelayMax = this.delaySetting("Break Delay Max", 100.0);
   private final BooleanSetting swapBack = this.bool("Swap Back", "Restore your starting slot after releasing use", true);
   private final NumberSetting swapBackDelayMin = this.delaySetting("Swap Back Delay Min", 50.0);
   private final NumberSetting z = this.delaySetting("Swap Back Delay Max", 100.0);
   private static final double[][] DOUBLES = new double[][]{{0.5, 0.5}, {0.15, 0.15}, {0.15, 0.85}, {0.85, 0.15}, {0.85, 0.85}};
   private static final Direction[] DIRECTIONS = new Direction[]{
      Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.DOWN
   };
   private static final int INT_VALUE = 24;
   private static final int INT_VALUE2 = 96;
   public static final double DOUBLE_VALUE = 1.5;
   private AutoCrystal.Snapshot2 snapshot2;
   private long longValue;
   private String text = "";
   private final Map<LivingEntity, Vec3d> vec3dByLivingEntity = new IdentityHashMap<>();
   private BlockPos blockPos;
   private LivingEntity livingEntity;
   private Object lock;
   private Object lock2;
   private int intValue;
   private String text2 = "";
   private Object lock3;
   private LivingEntity livingEntity2;
   private long longValue2;
   private long longValue3;
   private final ClickTiming clickTiming = new ClickTiming();
   private static AutoCrystal autoCrystal;
   private final CrystalTimingTracker crystalTimingTracker = new CrystalTimingTracker();
   private String text3 = "Waiting for a target";

   @Override
   public PlacementPreview placementHighlight() {
      return this.placementPreview;
   }

   public static AutoCrystal getAutoCrystal() {
      return autoCrystal;
   }

   public List<Setting<?>> placeSettings() {
      return List.of(
         this.place,
         this.breakValue,
         this.range,
         this.placeRange,
         this.breakRange,
         this.placeDelay,
         this.y,
         this.responseTimeout,
         this.scanInterval,
         this.autoSwitch
      );
   }

   public List<Setting<?>> breakSettings() {
      return List.of(this.placeObsidian, this.obsidianMode, this.obsidianGain, this.obsidianDelay);
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.players, this.mobs, this.targetRange, this.predictTicks);
   }

   public List<Setting<?>> rotationSettings() {
      return List.of(this.rotation, this.turnSpeed, this.aimHold);
   }

   public List<Setting<?>> damageSettings() {
      return List.of(this.minDamage, this.facePlaceHealth, this.antiSelf, this.x, this.pauseUsingItem, this.pauseWeakness, this.pauseOnKill, this.killPause);
   }

   public AutoCrystal() {
      super("AutoCrystal", "Automatically place and break end crystals", Category.COMBAT, -1);
      autoCrystal = this;
      this.turnSpeed.visibleWhen(() -> this.rotation.is("Visible"));
      this.placeRange.visibleWhen(this.place::getValue);
      this.placeDelay.visibleWhen(this.place::getValue);
      this.placeObsidian.visibleWhen(this.place::getValue);
      this.obsidianMode.visibleWhen(() -> this.place.getValue() && this.placeObsidian.getValue());
      this.obsidianGain.visibleWhen(() -> this.place.getValue() && this.placeObsidian.getValue() && this.obsidianMode.is("Best"));
      this.obsidianDelay.visibleWhen(() -> this.place.getValue() && this.placeObsidian.getValue());
      this.breakRange.visibleWhen(this.breakValue::getValue);
      this.y.visibleWhen(this.breakValue::getValue);
      this.x.visibleWhen(this.antiSelf::getValue);
      this.killPause.visibleWhen(this.pauseOnKill::getValue);
      this.pauseOnKill.onChanged(arg -> {
         if (!arg) {
            this.longValue3 = 0L;
         }
      });
      this.rotation.onChanged(arg -> {
         this.cancel();
         this.claimView();
      });

      for (Setting setting : List.of(
         this.workWithCrystal,
         this.workWithSword,
         this.workWithTotem,
         this.workWithFist,
         this.switchDelayMin,
         this.switchDelayMax,
         this.placeDelayMin,
         this.placeDelayMax,
         this.breakDelayMin,
         this.breakDelayMax,
         this.swapBack,
         this.swapBackDelayMin,
         this.z
      )) {
         setting.visibleWhen(() -> false);
      }

      this.placementPreview = new PlacementPreview(this, arg -> this.addSetting(arg), 0.5, 0.3);
   }

   private NumberSetting number(String text4, String text5, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text4, text5, d, d2, d3, d4));
   }

   private BooleanSetting bool(String text6, String text7, boolean flag) {
      return this.addSetting(new BooleanSetting(text6, text7, flag));
   }

   private NumberSetting delaySetting(String text8, double d5) {
      return this.number(text8, "Random delay endpoint in milliseconds; reversed endpoints are ordered automatically", d5, 0.0, 500.0, 1.0);
   }

   public static long delayMs(double d6, double d7, double d8) {
      long l = Math.round(Math.min(d6, d7));
      long l2 = Math.round(Math.max(d6, d7));
      return l + Math.min(l2 - l, (long)(Math.clamp(d8, 0.0, 1.0) * (l2 - l + 1L)));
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
      return this.isEnabled() ? this.text3 : "";
   }

   @Override
   public void onEnable() {
      this.reset();
      this.placementPreview.onToggle();
      ClientLog.info(
         "AutoCrystal",
         "Autonomous target selection enabled; native reach, damage limits and final look-ray validation; obsidian bases {}",
         this.placeObsidian.getValue() ? this.obsidianMode.getValue() : "off"
      );
   }

   @Override
   public void onDisable() {
      this.reset();
      ClientLog.info("AutoCrystal", "Autonomous actions cancelled; target and server-response waits cleared");
   }

   private void reset() {
      this.crystalTimingTracker.reset();
      this.cancel();
      this.claimView();
      this.placementPreview.clearFades();
      this.clientPlayerEntity = null;
      this.clientWorld = null;
      this.blockPos = null;
      this.livingEntity = null;
      this.longValue3 = 0L;
      this.longValue = 0L;
      this.vec3dByLivingEntity.clear();
      this.text3 = "Waiting for a target";
   }

   private boolean canAct() {
      return this.isRuntimeActive()
         && this.isInGame()
         && InteractionCoordinator.canAct()
         && mc.isWindowFocused()
         && this.isVisibleMode()
         && (!this.pauseUsingItem.getValue() || !mc.player.isUsingItem())
         && (!this.pauseWeakness.getValue() || !this.hasWeakness());
   }

   private boolean isVisibleMode() {
      ViewController.Owner owner = ViewController.getOwner();
      return this.rotation.is("Visible") ? ViewController.isOwner(ViewController.Owner.AUTOCRYSTAL) : owner == ViewController.Owner.NONE;
   }

   private void claimView() {
      this.lock = this.lock2 = null;
      ViewController.tick(ViewController.Owner.AUTOCRYSTAL);
   }

   public boolean isRendering() {
      if (!this.isEnabled()) {
         return false;
      } else if (this.isRuntimeActive()
         && this.rotation.is("Visible")
         && mc.player != null
         && this.lock == mc.player
         && this.lock2 == mc.world
         && mc.player.age >= this.intValue
         && (!this.pauseUsingItem.getValue() || !mc.player.isUsingItem())) {
         int i = mc.player.age - this.intValue;
         return i <= 1
            || (this.crystalTimingTracker.hasPendingPlace() || this.crystalTimingTracker.hasPendingBreak()) && i <= this.responseTimeout.getValue();
      } else {
         return false;
      }
   }

   public float headYaw(float f) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && ViewController.getOwner() == ViewController.Owner.AUTOCRYSTAL) {
            mc.player.setHeadYaw(mc.player.getYaw());
            return mc.player.getYaw();
         } else {
            return f;
         }
      } else {
         return f;
      }
   }

   private boolean isValidTarget(LivingEntity living) {
      return living.isAlive() && !living.isRemoved() && this.isEligible(living);
   }

   private boolean isEligible(LivingEntity living2) {
      if (living2 == mc.player
         || living2.isSpectator()
         || living2.getEntityWorld() != mc.world
         || mc.player.distanceTo(living2) > this.targetRange.getValue()
         || mc.player.isTeammate(living2)) {
         return false;
      } else if (living2 instanceof PlayerEntity player2) {
         if (this.players.getValue() && !player2.getAbilities().invulnerable) {
            MCFriend mCFriend = LarpClient.getInstance().getModuleManager().get(MCFriend.class);
            return mCFriend == null || !mCFriend.contains(player2.getName().getString());
         } else {
            return false;
         }
      } else {
         return this.mobs.getValue() && living2 instanceof Monster;
      }
   }

   public static double cappedDamage(double d9, double d10, double d11) {
      double d12 = d11 > 0.0 && d9 <= d11 ? Math.min(d10, 1.5) : d10;
      return Math.min(d12, d9);
   }

   public static boolean isLethal(String text9, double d13, boolean flag2, double d14, boolean flag3, double d15) {
      if (Double.isNaN(d13)) {
         return true;
      } else if (flag2) {
         return false;
      } else {
         return switch (text9) {
            case "Lethal" -> flag3;
            case "Damage" -> false;
            default -> flag3 || d14 >= d13 + d15;
         };
      }
   }

   private AutoCrystal.Snapshot evaluate(Vec3d vec, List<LivingEntity> list) {
      return this.evaluateAt(vec, list, null, null, false, false);
   }

   private static double totalHealth(LivingEntity living3) {
      return living3.getHealth() + living3.getAbsorptionAmount();
   }

   private double effectiveHealth(LivingEntity living4) {
      return cappedDamage(totalHealth(living4), this.minDamage.getValue(), this.facePlaceHealth.getValue());
   }

   private Vec3d velocityOf(LivingEntity living5) {
      int i2 = this.predictTicks.getValue().intValue();
      return i2 <= 0 ? Vec3d.ZERO : this.vec3dByLivingEntity.computeIfAbsent(living5, arg2 -> {
         Vec3d vec3 = new Vec3d(arg2.getX() - arg2.lastX, 0.0, arg2.getZ() - arg2.lastZ);
         if (!(vec3.lengthSquared() < 1.0E-6) && !(vec3.lengthSquared() > 1.0)) {
            Vec3d vec2 = vec3.multiply(i2);
            return mc.world.isSpaceEmpty(arg2, arg2.getBoundingBox().offset(vec2)) ? vec2 : Vec3d.ZERO;
         } else {
            return Vec3d.ZERO;
         }
      });
   }

   private AutoCrystal.Snapshot evaluateAt(Vec3d vec4, List<LivingEntity> list2, AutoCrystal.State state, BlockPos pos2, boolean flag4, boolean flag5) {
      double d16 = ExplosionDamage.crystalDamageAt(mc.player, vec4, pos2);
      if (this.antiSelf.getValue() && !ExplosionDamage.isLethal(d16, this.x.getValue(), mc.player.getHealth() + mc.player.getAbsorptionAmount())) {
         if (state != null) {
            state.intValue2++;
            state.doubleValue = Math.min(state.doubleValue, d16);
         }

         return null;
      } else {
         AutoCrystal.Snapshot snapshot = null;

         for (LivingEntity living6 : list2) {
            if (this.isValidTarget(living6)) {
               double d17 = ExplosionDamage.crystalDamageAtBlock(living6, vec4, pos2, flag4 ? this.velocityOf(living6) : Vec3d.ZERO);
               if (!(d17 <= 0.0) && !(d17 < this.effectiveHealth(living6))) {
                  if (!flag5 || !(d17 < totalHealth(living6))) {
                     AutoCrystal.Snapshot snapshot3 = new AutoCrystal.Snapshot(living6, d17, d16, d17 >= totalHealth(living6));
                     if (snapshot == null || snapshot3.value() > snapshot.value()) {
                        snapshot = snapshot3;
                     }
                  } else if (state != null && (Double.isNaN(state.doubleValue4) || d17 - totalHealth(living6) > state.doubleValue3 - state.doubleValue4)) {
                     state.doubleValue3 = d17;
                     state.doubleValue4 = totalHealth(living6);
                  }
               } else if (state != null) {
                  state.doubleValue2 = Math.max(state.doubleValue2, d17);
               }
            }
         }

         return snapshot;
      }
   }

   private Optional<Vec3d> breakPoint(EndCrystalEntity endCrystalEntity, Vec3d vec5) {
      return InteractionCoordinator.aimPoint(endCrystalEntity, this.breakReach(), vec5 == null ? endCrystalEntity.getBoundingBox().getCenter() : vec5, vec5);
   }

   public static Box crystalBox(BlockPos pos3) {
      return EntityType.END_CRYSTAL.getDimensions().getBoxAt(Vec3d.ofBottomCenter(pos3.up()));
   }

   public static List<Vec3d> adjacentFaces(BlockPos pos4, Vec3d vec6) {
      ArrayList list3 = new ArrayList(15);
      Vec3d vec7 = Vec3d.ofCenter(pos4);

      for (Direction direction : DIRECTIONS) {
         int i3 = direction.getOffsetX();
         int i4 = direction.getOffsetY();
         int i5 = direction.getOffsetZ();
         if (!((vec6.x - vec7.x - i3 * 0.5) * i3 + (vec6.y - vec7.y - i4 * 0.5) * i4 + (vec6.z - vec7.z - i5 * 0.5) * i5 <= 0.0)) {
            for (double[] ds : DOUBLES) {
               double d18 = ds[0];
               double d19 = ds[1];

               list3.add(switch (direction.getAxis()) {
                  case Y -> new Vec3d(pos4.getX() + d18, pos4.getY() + (i4 > 0 ? 1 : 0), pos4.getZ() + d19);
                  case X -> new Vec3d(pos4.getX() + (i3 > 0 ? 1 : 0), pos4.getY() + d18, pos4.getZ() + d19);
                  case Z -> new Vec3d(pos4.getX() + d18, pos4.getY() + d19, pos4.getZ() + (i5 > 0 ? 1 : 0));
               });
            }
         }
      }

      return list3;
   }

   @Override
   public void onTick() {
      this.placementPreview.setTarget(null);
      if (!this.isInGame()) {
         this.reset();
      } else {
         if (this.clientPlayerEntity != mc.player || this.clientWorld != mc.world) {
            this.reset();
            this.clientPlayerEntity = mc.player;
            this.clientWorld = mc.world;
         }

         this.breakCrystal();
         String text10 = this.text3.contains(":") ? this.text3.substring(0, this.text3.indexOf(58)) : this.text3;
         if (!text10.equals(this.text2)) {
            this.text2 = text10;
            ClientLog.debug("AutoCrystal", "Status: {}", this.text3);
         }
      }
   }

   private void breakCrystal() {
      this.vec3dByLivingEntity.clear();
      if (!this.canAct()) {
         this.cancel();
         this.text3 = "Paused: held-use optimizer, screen, focus, camera, item use or weakness";
      } else {
         long l3 = mc.world.getTime();
         if (l3 < this.longValue3) {
            this.cancel();
            this.text3 = String.format(Locale.ROOT, "Paused after kill: %.1f s left", (this.longValue3 - l3) / 20.0);
         } else {
            this.crystalTimingTracker
               .prune(
                  l3,
                  arg3 -> mc.world.getEntityById(arg3) != null,
                  arg3 -> !mc.world
                     .getOtherEntities((Entity)null, new Box(arg3.up()).stretch(0.0, 1.0, 0.0), arg4 -> arg4 instanceof EndCrystalEntity)
                     .isEmpty()
               );
            if (!this.crystalTimingTracker.hasPendingPlace() && !this.crystalTimingTracker.hasPendingBreak()) {
               this.blockPos = null;
            } else {
               this.placementPreview.setTarget(this.blockPos);
               if (this.livingEntity != null && this.isValidTarget(this.livingEntity)) {
                  SharedRenderEffects.setTarget(this.livingEntity);
               }
            }

            if (this.snapshot2 != null && l3 - this.snapshot2.created() < this.scanInterval.getValue() && this.isPlanValid(this.snapshot2)) {
               this.executePlan(this.snapshot2, l3);
            } else {
               this.snapshot2 = null;
               ArrayList list4 = new ArrayList();

               for (Entity entity2 : mc.world.getEntities()) {
                  if (entity2 instanceof LivingEntity living7 && this.isValidTarget(living7)) {
                     list4.add(living7);
                  }
               }

               list4.sort(Comparator.comparingDouble((net.minecraft.entity.Entity entity) -> mc.player.squaredDistanceTo(entity)));
               if (list4.size() > 8) {
                  list4 = new ArrayList(list4.subList(0, 8));
               }

               if (list4.isEmpty()) {
                  this.text3 = "No target (enable Mobs to test on hostile mobs)";
               } else {
                  if (this.breakValue.getValue() && !this.hasWeakness()) {
                     EndCrystalEntity endCrystalEntity3 = null;
                     AutoCrystal.Snapshot snapshot6 = null;
                     Vec3d vec8 = null;

                     for (Entity entity3 : mc.world.getEntities()) {
                        if (entity3 instanceof EndCrystalEntity endCrystalEntity2
                           && this.crystalTimingTracker.canBreak(l3, entity3.getId())
                           && !(InteractionCoordinator.distanceTo(entity3) > this.breakReach())) {
                           AutoCrystal.Snapshot snapshot4 = this.evaluate(entity3.getEntityPos(), list4);
                           if (snapshot4 != null && (snapshot6 == null || !(snapshot4.value() <= snapshot6.value()))) {
                              Optional optional = this.breakPoint(endCrystalEntity2, null);
                              if (!optional.isEmpty()) {
                                 endCrystalEntity3 = endCrystalEntity2;
                                 snapshot6 = snapshot4;
                                 vec8 = (Vec3d)optional.get();
                              }
                           }
                        }
                     }

                     if (endCrystalEntity3 != null) {
                        this.snapshot2 = new AutoCrystal.Snapshot2(null, endCrystalEntity3, snapshot6.target(), l3, vec8, null);
                        this.executePlan(this.snapshot2, l3);
                        return;
                     }
                  }

                  if (this.crystalTimingTracker.hasPendingBreak()) {
                     this.text3 = "Waiting for crystal removal";
                  } else if (!this.place.getValue()) {
                     this.text3 = "No suitable crystal to break";
                  } else if (this.crystalTimingTracker.hasPendingPlace()) {
                     this.text3 = "Waiting for crystal spawn";
                  } else if (!this.crystalTimingTracker.canPlace(l3)) {
                     this.text3 = "Placement cooldown";
                  } else if (this.crystalSlot() == -1) {
                     this.text3 = "No crystals in hands or hotbar";
                  } else {
                     BlockHitResult blockHitResult2 = null;
                     AutoCrystal.Snapshot snapshot7 = null;
                     AutoCrystal.State state2 = new AutoCrystal.State();
                     int i6 = (int)Math.ceil(this.reach());
                     BlockPos pos5 = BlockPos.ofFloored(mc.player.getEyePos());

                     for (BlockPos pos6 : BlockPos.iterate(pos5.add(-i6, -i6, -i6), pos5.add(i6, i6, i6))) {
                        BlockPos pos7 = pos6.toImmutable();
                        BlockHitResult blockHitResult = this.baseHit(pos7, null);
                        if (blockHitResult != null) {
                           state2.intValue++;
                           AutoCrystal.Snapshot snapshot5 = this.evaluateAt(Vec3d.ofBottomCenter(pos7.up()), list4, state2, null, true, false);
                           if (snapshot5 != null && (snapshot7 == null || snapshot5.value() > snapshot7.value())) {
                              blockHitResult2 = blockHitResult;
                              snapshot7 = snapshot5;
                           }
                        }
                     }

                     if (this.placeObsidian.getValue() && (snapshot7 == null || !snapshot7.lethal() && !this.obsidianMode.is("Damage"))) {
                        AutoCrystal.Snapshot2 snapshot22 = this.plan(list4, snapshot7, l3, state2);
                        if (snapshot22 != null) {
                           this.snapshot2 = snapshot22;
                           this.executePlan(this.snapshot2, l3);
                           return;
                        }

                        if (blockHitResult2 == null) {
                           this.text3 = this.text;
                           return;
                        }
                     }

                     if (blockHitResult2 == null) {
                        this.text3 = this.noPlanReason(state2);
                     } else {
                        this.snapshot2 = new AutoCrystal.Snapshot2(blockHitResult2.getBlockPos(), null, snapshot7.target(), l3, blockHitResult2.getPos(), null);
                        this.executePlan(this.snapshot2, l3);
                     }
                  }
               }
            }
         }
      }
   }

   private AutoCrystal.Snapshot2 plan(List<LivingEntity> list5, AutoCrystal.Snapshot snapshot8, long l4, AutoCrystal.State state3) {
      boolean flag6 = this.obsidianMode.is("Lethal");
      double d20 = snapshot8 == null ? Double.NaN : snapshot8.damage();
      if (l4 < this.longValue) {
         this.text = "Waiting for a crystal on the new obsidian";
         return null;
      } else if (BlockPlacementController.slotOf(Items.OBSIDIAN, this.autoSwitch.getValue()) == -1) {
         this.text = this.noPlanReason(state3) + "; no obsidian in hands or hotbar";
         return null;
      } else {
         Vec3d vec9 = mc.player.getEyePos();
         double d21 = this.reach();
         int i7 = (int)Math.ceil(d21);
         BlockPos pos8 = BlockPos.ofFloored(vec9);
         ArrayList list6 = new ArrayList();

         for (BlockPos pos9 : BlockPos.iterate(pos8.add(-i7, -i7, -i7), pos8.add(i7, i7, i7))) {
            if (this.canPlaceCrystal(pos9, vec9, d21)) {
               Vec3d vec10 = Vec3d.ofBottomCenter(pos9.up());
               double d22 = Double.MAX_VALUE;

               for (LivingEntity living8 : list5) {
                  double d23 = living8.getEntityPos().add(this.velocityOf(living8)).distanceTo(vec10);
                  double d24 = flag6 ? totalHealth(living8) : this.effectiveHealth(living8);
                  if (snapshot8 != null && this.obsidianMode.is("Best")) {
                     d24 = Math.max(d24, Math.min(totalHealth(living8), d20 + this.obsidianGain.getValue()));
                  }

                  if (ExplosionDamage.rawCrystalDamage(d23, 1.0) * 1.5 >= d24) {
                     d22 = Math.min(d22, d23);
                  }
               }

               if (d22 < Double.MAX_VALUE) {
                  list6.add(new AutoCrystal.PosDistance(pos9.toImmutable(), d22));
               }
            }
         }

         list6.sort(Comparator.comparingDouble(AutoCrystal.PosDistance::distance));
         AutoCrystal.State state4 = new AutoCrystal.State();
         AutoCrystal.Snapshot snapshot9 = null;
         BlockHitResult blockHitResult4 = null;
         BlockPos pos10 = null;
         int i8 = 0;

         for (AutoCrystal.PosDistance posDistance : (Iterable<AutoCrystal.PosDistance>) (Iterable<?>) list6.subList(0, Math.min(96, list6.size()))) {
            if (i8 >= 24) {
               break;
            }

            BlockPos pos11 = posDistance.pos();
            if (this.isBlocked(pos11) && this.isVisible(pos11, vec9, d21)) {
               BlockHitResult blockHitResult3 = BlockPlacementController.findHit(pos11, Items.OBSIDIAN, d21, true, this.autoSwitch.getValue());
               if (blockHitResult3 != null) {
                  state4.intValue++;
                  i8++;
                  AutoCrystal.Snapshot snapshot10 = this.evaluateAt(Vec3d.ofBottomCenter(pos11.up()), list5, state4, pos11, true, flag6);
                  if (snapshot10 != null
                     && isLethal(this.obsidianMode.getValue(), d20, false, snapshot10.damage(), snapshot10.lethal(), this.obsidianGain.getValue())
                     && (snapshot9 == null || !(snapshot10.value() <= snapshot9.value()))) {
                     snapshot9 = snapshot10;
                     blockHitResult4 = blockHitResult3;
                     pos10 = pos11;
                  }
               }
            }
         }

         if (snapshot9 == null) {
            this.text = this.statusText(state4, flag6);
            return null;
         } else {
            return new AutoCrystal.Snapshot2(pos10, null, snapshot9.target(), l4, blockHitResult4.getPos(), blockHitResult4);
         }
      }
   }

   private boolean canPlaceCrystal(BlockPos pos12, Vec3d vec11, double d25) {
      if (!(vec11.squaredDistanceTo(Vec3d.ofCenter(pos12)) > (d25 + 1.0) * (d25 + 1.0))
         && BlockPlacementController.isPlaceable2(pos12)
         && mc.world.isAir(pos12.up())) {
         if (this.breakValue.getValue() && RayBoxMath.distanceTo(vec11, crystalBox(pos12)) > this.breakReach()) {
            return false;
         } else {
            for (Direction direction2 : Direction.values()) {
               if (BlockPlacementController.isPlaceable(pos12.offset(direction2))) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private boolean isBlocked(BlockPos pos13) {
      return mc.world.getOtherEntities((Entity)null, new Box(pos13).stretch(0.0, 2.0, 0.0)).isEmpty();
   }

   private boolean isVisible(BlockPos pos14, Vec3d vec12, double d26) {
      for (Vec3d vec13 : adjacentFaces(pos14, vec12)) {
         if (!(vec12.squaredDistanceTo(vec13) > d26 * d26)
            && mc.world.raycast(new RaycastContext(vec12, vec13, ShapeType.OUTLINE, FluidHandling.NONE, mc.player)).getType() == Type.MISS) {
            return true;
         }
      }

      return false;
   }

   private BlockHitResult supportHit(BlockHitResult blockHitResult5, BlockPos pos15, Vec3d vec14) {
      BlockHitResult blockHitResult6 = BlockPlacementController.rayHit(blockHitResult5.getBlockPos(), vec14, this.reach());
      if (blockHitResult6 != null && blockHitResult6.getSide() == blockHitResult5.getSide() && BlockPlacementController.isPlaceable(blockHitResult6.getBlockPos())) {
         BlockPlacementController.TargetState targetState2 = BlockPlacementController.targetState(blockHitResult6, Items.OBSIDIAN, this.autoSwitch.getValue());
         return targetState2 != null && targetState2.target().equals(pos15) ? blockHitResult6 : null;
      } else {
         return null;
      }
   }

   private String statusText(AutoCrystal.State state5, boolean flag7) {
      if (state5.intValue == 0) {
         return "No reachable obsidian or bedrock base, or open spot to place one";
      } else {
         return flag7 && !Double.isNaN(state5.doubleValue4) && state5.intValue2 < state5.intValue
            ? String.format(Locale.ROOT, "No lethal obsidian spot: best %.1f HP against %.1f HP health", state5.doubleValue3, state5.doubleValue4)
            : this.noPlanReason(state5);
      }
   }

   public void onEntityStatus(EntityStatusS2CPacket entityStatusS2CPacket) {
      if (this.isEnabled()
         && entityStatusS2CPacket.getStatus() == 3
         && this.pauseOnKill.getValue()
         && this.isRuntimeActive()
         && this.isInGame()
         && entityStatusS2CPacket.getEntity(mc.world) instanceof LivingEntity living9
         && this.isEligible(living9)) {
         this.longValue3 = mc.world.getTime() + Math.round(this.killPause.getValue() * 20.0);
         this.crystalTimingTracker.reset();
         this.cancel();
         this.claimView();
         this.blockPos = null;
         this.livingEntity = null;
         this.text3 = String.format(Locale.ROOT, "Paused after kill: %.1f s left", this.killPause.getValue());
         ClientLog.info(
            "AutoCrystal",
            "{} died nearby; placing and breaking paused for {} s to protect drops",
            living9.getName().getString(),
            this.killPause.getValue().intValue()
         );
      }
   }

   private String noPlanReason(AutoCrystal.State state6) {
      if (state6.intValue == 0) {
         return "No reachable obsidian or bedrock base";
      } else {
         return state6.intValue2 == state6.intValue
            ? String.format(Locale.ROOT, "Self damage too high: lowest %.1f HP, Max Self Damage %.1f", state6.doubleValue, this.x.getValue())
            : String.format(Locale.ROOT, "Target damage too low: best %.1f HP, Min Damage %.1f", state6.doubleValue2, this.minDamage.getValue());
      }
   }

   private void cancel() {
      this.snapshot2 = null;
      this.lock3 = null;
      this.livingEntity2 = null;
      this.clickTiming.reset();
      InteractionCoordinator.cancel(this);
   }

   private double reach() {
      return Math.min(this.range.getValue(), Math.min(this.placeRange.getValue(), mc.player.getBlockInteractionRange()));
   }

   private double breakReach() {
      return Math.min(this.range.getValue(), Math.min(this.breakRange.getValue(), mc.player.getEntityInteractionRange()));
   }

   private boolean hasWeakness() {
      return mc.player.hasStatusEffect(StatusEffects.WEAKNESS) && mc.player.getAttributeValue(EntityAttributes.ATTACK_DAMAGE) <= 0.0;
   }

   private boolean isPlanValid(AutoCrystal.Snapshot2 snapshot23) {
      if (this.canAct() && this.isValidTarget(snapshot23.victim())) {
         long l5 = mc.world.getTime();
         if (snapshot23.crystal() != null) {
            return this.breakValue.getValue()
               && !this.hasWeakness()
               && this.crystalTimingTracker.canBreak(l5, snapshot23.crystal().getId())
               && this.breakPoint(snapshot23.crystal(), snapshot23.aim()).isPresent()
               && this.evaluate(snapshot23.crystal().getEntityPos(), List.of(snapshot23.victim())) != null;
         } else if (snapshot23.support() != null) {
            Vec3d vec15 = mc.player.getEyePos();
            return this.place.getValue()
               && this.placeObsidian.getValue()
               && this.crystalTimingTracker.canPlace(l5)
               && l5 >= this.longValue
               && this.crystalSlot() != -1
               && BlockPlacementController.slotOf(Items.OBSIDIAN, this.autoSwitch.getValue()) != -1
               && this.canPlaceCrystal(snapshot23.base(), vec15, this.reach())
               && this.isBlocked(snapshot23.base())
               && this.isVisible(snapshot23.base(), vec15, this.reach())
               && this.supportHit(snapshot23.support(), snapshot23.base(), snapshot23.aim().subtract(vec15)) != null
               && this.evaluateAt(Vec3d.ofBottomCenter(snapshot23.base().up()), List.of(snapshot23.victim()), null, snapshot23.base(), true, this.obsidianMode.is("Lethal"))
                  != null;
         } else {
            return this.place.getValue()
               && this.crystalTimingTracker.canPlace(l5)
               && this.crystalSlot() != -1
               && this.baseHit(snapshot23.base(), snapshot23.aim()) != null
               && this.evaluateAt(Vec3d.ofBottomCenter(snapshot23.base().up()), List.of(snapshot23.victim()), null, null, true, false) != null;
         }
      } else {
         return false;
      }
   }

   private boolean isAimed(AutoCrystal.Snapshot2 snapshot24) {
      if (snapshot24.support() != null) {
         return this.supportHit(snapshot24.support(), snapshot24.base(), mc.player.getRotationVector()) != null;
      } else {
         return snapshot24.crystal() != null
            ? InteractionCoordinator.isTurnOf(snapshot24.crystal(), this.breakReach())
            : InteractionCoordinator.rayHitBlock(snapshot24.base(), this.reach()) != null;
      }
   }

   public void tick() {
      if (this.isEnabled() && this.isRuntimeActive() && this.isInGame() && this.snapshot2 != null && this.longValue2 == mc.world.getTime()) {
         if (InteractionCoordinator.isTurnOf(this) && this.isPlanValid(this.snapshot2)) {
            if (this.rotation.is("Visible")) {
               if (!ViewController.isOwner(ViewController.Owner.AUTOCRYSTAL)) {
                  this.clickTiming.reset();
                  return;
               }

               ViewController.acquire(ViewController.Owner.AUTOCRYSTAL);
               this.lock = mc.player;
               this.lock2 = mc.world;
               this.intValue = mc.player.age;
               float[] fs = RotationArbiter.anglesBetween(mc.player.getEyePos(), this.snapshot2.aim());
               float[] fs2 = ClickTiming.jitterAngles(mc.player.getYaw(), mc.player.getPitch(), fs[0], fs[1], this.turnSpeed.getValue());
               RotationArbiter.apply(RotationArbiter.Owner.AUTOCRYSTAL, fs2[0], fs2[1], 1.0);
               RotationArbiter.release();
            }

            this.clickTiming.recordClick(mc.player.age, this.isAimed(this.snapshot2));
            this.text3 = this.clickTiming.isTickLimitReached(mc.player.age, this.aimHold.getValue().intValue())
               ? "Aim ready"
               : (
                  !this.rotation.is("Visible")
                     ? "Waiting for your crosshair"
                     : (this.snapshot2.support() != null ? "Aiming at obsidian spot" : "Aiming at crystal action")
               );
         } else {
            this.clickTiming.reset();
         }
      }
   }

   private boolean isReady(AutoCrystal.Snapshot2 snapshot25) {
      return this.snapshot2 == snapshot25
         && this.longValue2 == mc.world.getTime()
         && this.isPlanValid(snapshot25)
         && this.clickTiming.isTickLimitReached(mc.player.age, this.aimHold.getValue().intValue())
         && this.isAimed(snapshot25);
   }

   private void executePlan(AutoCrystal.Snapshot2 snapshot26, long l6) {
      BlockPos pos16 = snapshot26.base() != null ? snapshot26.base() : snapshot26.crystal().getBlockPos().down();
      this.placementPreview.setTarget(pos16);
      SharedRenderEffects.setTarget(snapshot26.victim());
      this.livingEntity = snapshot26.victim();
      this.longValue2 = l6;
      Object obj = snapshot26.support() != null ? new AutoCrystal.Pos(snapshot26.base()) : (snapshot26.crystal() == null ? snapshot26.base() : snapshot26.crystal());
      if (!Objects.equals(this.lock3, obj) || this.livingEntity2 != snapshot26.victim()) {
         this.clickTiming.reset();
      }

      this.lock3 = obj;
      this.livingEntity2 = snapshot26.victim();
      if (snapshot26.crystal() != null) {
         InteractionCoordinator.queueAttackFull(
            this,
            snapshot26.crystal(),
            this.breakReach(),
            false,
            () -> this.isReady(snapshot26),
            1,
            () -> {
               this.crystalTimingTracker
                  .recordBreakWithDelay(mc.world.getTime(), snapshot26.crystal().getId(), this.y.getValue().intValue(), this.responseTimeout.getValue().intValue());
               this.blockPos = pos16;
               this.text3 = "Waiting for crystal removal";
               this.cancel();
            },
            arg5 -> {
               if (this.isReady(snapshot26)) {
                  this.text3 = "Waiting: " + arg5;
               }
            }
         );
      } else if (snapshot26.support() != null) {
         InteractionCoordinator.submit(this, () -> this.placeBase(snapshot26), () -> this.isReady(snapshot26));
      } else {
         InteractionCoordinator.submit(this, () -> this.placeCrystal(snapshot26.base()), () -> this.isReady(snapshot26));
      }
   }

   private void placeBase(AutoCrystal.Snapshot2 snapshot27) {
      BlockHitResult blockHitResult7 = this.supportHit(snapshot27.support(), snapshot27.base(), mc.player.getRotationVector());
      int i9 = BlockPlacementController.slotOf(Items.OBSIDIAN, this.autoSwitch.getValue());
      if (blockHitResult7 != null && i9 != -1) {
         int i10 = mc.player.getInventory().getSelectedSlot();
         int i11 = i9 >= 0 && i9 != i10 ? 1 : 0;

         try {
            if (i11 != 0) {
               mc.player.getInventory().setSelectedSlot(i9);
            }

            Hand hand2 = i9 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
            ActionResult actionResult = mc.interactionManager.interactBlock(mc.player, hand2, blockHitResult7);
            long l7 = mc.world.getTime();
            if (actionResult.isAccepted()) {
               mc.player.swingHand(hand2);
               this.crystalTimingTracker.delayPlace(l7, this.obsidianDelay.getValue().intValue());
               this.longValue = l7 + this.responseTimeout.getValue().intValue();
               this.text3 = "Placed obsidian; crystal next";
               ClientLog.debug(
                  "AutoCrystal",
                  "Obsidian base at {} for {} ({} mode)",
                  snapshot27.base().toShortString(),
                  snapshot27.victim().getName().getString(),
                  this.obsidianMode.getValue()
               );
            } else {
               this.crystalTimingTracker.delayPlace(l7, this.placeDelay.getValue().intValue());
               this.text3 = "Obsidian placement rejected; retrying";
            }

            this.cancel();
         } finally {
            if (i11 != 0) {
               mc.player.getInventory().setSelectedSlot(i10);
            }
         }
      }
   }

   private int crystalSlot() {
      if (mc.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
         return -2;
      } else {
         int i12 = mc.player.getInventory().getSelectedSlot();
         if (mc.player.getMainHandStack().isOf(Items.END_CRYSTAL)) {
            return i12;
         } else {
            if (this.autoSwitch.getValue()) {
               for (int i13 = 0; i13 < 9; i13++) {
                  if (mc.player.getInventory().getStack(i13).isOf(Items.END_CRYSTAL)) {
                     return i13;
                  }
               }
            }

            return -1;
         }
      }
   }

   private BlockHitResult baseHit(BlockPos pos17, Vec3d vec16) {
      if (mc.world.isChunkLoaded(pos17) && mc.world.getWorldBorder().contains(pos17)) {
         BlockState state7 = mc.world.getBlockState(pos17);
         if ((state7.isOf(Blocks.OBSIDIAN) || state7.isOf(Blocks.BEDROCK))
            && mc.world.isAir(pos17.up())
            && mc.world.getOtherEntities(null, new Box(pos17.up()).stretch(0.0, 1.0, 0.0)).isEmpty()) {
            Vec3d vec17 = mc.player.getEyePos();
            double d27 = this.reach();
            if (vec17.squaredDistanceTo(Vec3d.ofCenter(pos17)) > (d27 + 1.0) * (d27 + 1.0)) {
               return null;
            } else if (this.breakValue.getValue() && RayBoxMath.distanceTo(vec17, crystalBox(pos17)) > this.breakReach()) {
               return null;
            } else {
               if (vec16 != null) {
                  BlockHitResult blockHitResult8 = InteractionCoordinator.rayHitBlockFrom(pos17, d27, vec16.subtract(vec17));
                  if (blockHitResult8 != null) {
                     return blockHitResult8;
                  }
               }

               for (Vec3d vec18 : adjacentFaces(pos17, vec17)) {
                  BlockHitResult blockHitResult9 = InteractionCoordinator.rayHitBlockFrom(pos17, d27, vec18.subtract(vec17));
                  if (blockHitResult9 != null) {
                     return blockHitResult9;
                  }
               }

               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private void placeCrystal(BlockPos pos18) {
      BlockHitResult blockHitResult10 = InteractionCoordinator.rayHitBlock(pos18, this.reach());
      int i14 = this.crystalSlot();
      if (blockHitResult10 != null && i14 != -1 && this.baseHit(pos18, blockHitResult10.getPos()) != null) {
         int i15 = mc.player.getInventory().getSelectedSlot();
         int i16 = i14 >= 0 && i14 != i15 ? 1 : 0;

         try {
            if (i16 != 0) {
               mc.player.getInventory().setSelectedSlot(i14);
            }

            Hand hand3 = i14 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
            ActionResult actionResult2 = mc.interactionManager.interactBlock(mc.player, hand3, blockHitResult10);
            this.crystalTimingTracker
               .recordPlaceWithTimeout(
                  mc.world.getTime(), pos18, this.placeDelay.getValue().intValue(), actionResult2.isAccepted(), this.responseTimeout.getValue().intValue()
               );
            if (actionResult2.isAccepted()) {
               mc.player.swingHand(hand3);
               this.blockPos = pos18;
               this.longValue = 0L;
               this.text3 = "Waiting for crystal spawn";
            } else {
               this.text3 = "Placement rejected; retrying";
            }

            this.cancel();
         } finally {
            if (i16 != 0) {
               mc.player.getInventory().setSelectedSlot(i15);
            }
         }
      }
   }

   private record Pos(BlockPos pos) {
   }

   private record PosDistance(BlockPos pos, double distance) {
   }

   private record Snapshot(LivingEntity target, double damage, double self, boolean lethal) {
      double value() {
         return this.lethal ? 1000.0 - this.self : this.damage - this.self * 0.25;
      }
   }

   private record Snapshot2(BlockPos base, EndCrystalEntity crystal, LivingEntity victim, long created, Vec3d aim, BlockHitResult support) {
   }

   private static final class State {
      int intValue;
      int intValue2;
      double doubleValue = Double.MAX_VALUE;
      double doubleValue2;
      double doubleValue3;
      double doubleValue4 = Double.NaN;
   }
}
