package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClickTiming;
import com.larpclient.ClientLog;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import com.larpclient.PearlCatchAttempt;
import com.larpclient.PearlTrajectory;
import com.larpclient.RotationArbiter;
import com.larpclient.ViewController;
import com.larpclient.WorldPearlCollider;
import com.larpclient.mixin.ClientPlayerInteractionManagerAccessor;
import com.larpclient.mixin.MinecraftClientAccessor;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UseCooldownComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class AutoPearlCatch extends Module {
   private static final int INT_VALUE = 20;
   private static final int INT_VALUE2 = 20;
   private static final int INT_VALUE3 = 20;
   private static final int INT_VALUE4 = 3;
   private static final int INT_VALUE5 = 4;
   private static final double DOUBLE_VALUE = 0.6;
   private static final double DOUBLE_VALUE2 = 5.0;
   private static final double y = 0.05;
   private static AutoPearlCatch autoPearlCatch;
   private final KeybindSetting x = this.addSetting(
      new KeybindSetting("Catch Bind", "Press for one pearl catch; pressing again while it throws cancels it. Separate from the module toggle", -1)
   );
   private final ModeSetting direction = this.addSetting(
      new ModeSetting("Direction", "Up throws straight up for height; Look throws where you aim for distance", "Up", "Up", "Look")
   );
   private final ModeSetting timing = this.addSetting(
      new ModeSetting(
         "Timing",
         "Instant throws both in one tick for a catch a few blocks out; Solved aims the wind charge a tick or more later for a farther catch; Fixed Delay throws it along the same look after Delay",
         "Instant",
         "Instant",
         "Solved",
         "Fixed Delay"
      )
   );
   private final NumberSetting delay = this.addSetting(
      new NumberSetting("Delay", "Ticks from the pearl to the wind charge; same-look catches work near straight up", 2.0, 1.0, 10.0, 1.0)
   );
   private final NumberSetting turnSpeed = this.addSetting(
      new NumberSetting("Turn Speed", "Maximum player turn in degrees per tick; your camera stays on your look. 180 turns at once", 90.0, 10.0, 180.0, 5.0)
   );
   private final BooleanSetting swapBack = this.addSetting(new BooleanSetting("Swap Back", "Return to your previous hotbar slot after each throw", true));
   private final HotbarSwapSession hotbarSwapSession = new HotbarSwapSession(this);
   private final PearlCatchAttempt pearlCatchAttempt = new PearlCatchAttempt();
   private final Set<Integer> integerSet = new HashSet<>();
   private final List<AutoPearlCatch.State> states = new ArrayList<>();
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;
   private long longValue;
   private long longValue2 = Long.MIN_VALUE;
   private long z = -1L;
   private float[] floats;
   private float floatValue;
   private float floatValue2;
   private List<PearlTrajectory.Path> paths;
   private Vec3d vec3d;
   private Vec3d vec3d2 = Vec3d.ZERO;
   private Vec3d vec3d3;
   private Vec3d vec3d4 = Vec3d.ZERO;
   private Vec3d vec3d5 = Vec3d.ZERO;
   private Vec3d vec3d6 = Vec3d.ZERO;
   private Vec3d vec3d7 = Vec3d.ZERO;
   private float floatValue3;
   private float floatValue4;
   private EnderPearlEntity enderPearlEntity;
   private PearlTrajectory.Plan plan;
   private PearlTrajectory.Plan plan2;
   private String text = "Set a Catch Bind";

   public AutoPearlCatch() {
      super("Auto Pearl Catch", "Throw a pearl, then a wind charge it hits in flight, to teleport mid-air", Category.MOVEMENT, -1);
      autoPearlCatch = this;
      this.delay.visibleWhen(this::isTiming2);
      this.direction.onChanged(arg -> this.cancel("Direction changed"));
      this.timing.onChanged(arg -> this.cancel("Timing changed"));
      this.x.onChanged(arg -> this.cancel("Bind changed"));
   }

   public static AutoPearlCatch getAutoPearlCatch() {
      return autoPearlCatch;
   }

   public List<Setting<?>> generalSettings() {
      return List.of(this.x, this.direction, this.timing, this.delay);
   }

   public List<Setting<?>> getTurnSpeed() {
      return List.of(this.turnSpeed, this.swapBack);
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
      return this.isEnabled() ? this.text : "";
   }

   public boolean isCatching() {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && this.clientPlayerEntity != null
            && this.clientPlayerEntity == mc.player
            && this.clientWorld == mc.world
            && (this.pearlCatchAttempt.isActive() || this.longValue == this.longValue2)
         : false;
   }

   public static void onKey(int i) {
      if (autoPearlCatch != null && autoPearlCatch.isEnabled()) {
         AutoPearlCatch autoPearlCatch2 = autoPearlCatch;
         if (autoPearlCatch2 != null && autoPearlCatch2.isRuntimeActive() && i > 0 && i == autoPearlCatch2.x.getValue() && !autoPearlCatch2.pearlCatchAttempt.tryFire()) {
            autoPearlCatch2.cancel("Cancelled with Catch Bind");
         }
      }
   }

   @Override
   public void onTick() {
      if (!this.isInGame()) {
         this.cancel("Waiting for a world");
         this.states.clear();
      } else {
         if (this.clientPlayerEntity != mc.player || this.clientWorld != mc.world) {
            float[] fs = !this.pearlCatchAttempt.isActive() && this.longValue != this.longValue2 ? null : this.floats;
            this.cancel("World changed");
            this.states.clear();
            this.clientPlayerEntity = mc.player;
            this.clientWorld = mc.world;
            this.vec3d = null;
            if (fs != null) {
               this.clientPlayerEntity.setYaw(fs[0]);
               this.clientPlayerEntity.setPitch(fs[1]);
               this.clientPlayerEntity.lastYaw = fs[0];
               this.clientPlayerEntity.lastPitch = fs[1];
               ClientLog.info("PearlCatch", "World changed during a catch; your look (yaw {} pitch {}) restored", format(fs[0]), format(fs[1]));
            }
         }

         this.longValue++;
         if (ViewController.getOwner() == ViewController.Owner.PEARLCATCH) {
            this.floats = ViewController.mirrored(ViewController.getYawOffset(), ViewController.getY(), mc.options.getPerspective().isFrontView());
         }

         Vec3d vec = this.clientPlayerEntity.getEntityPos();
         double d2;
         this.vec3d2 = this.vec3d != null && ((d2 = vec.squaredDistanceTo(this.vec3d) - 16.0) == 0.0 ? 0 : (d2 < 0.0 ? -1 : 1)) <= 0
            ? vec.subtract(this.vec3d)
            : Vec3d.ZERO;
         this.vec3d = vec;
         this.trackPearl();
         byte b = (byte)(this.pearlCatchAttempt.consumeFired() ? 1 : 0);
         PearlCatchAttempt.Phase phase = this.pearlCatchAttempt.getPhase();
         if (phase == PearlCatchAttempt.Phase.IDLE) {
            if (b != 0 && !this.pearlCatchAttempt.hasLanded()) {
               this.floatValue = this.floatValue2 = 0.0F;
               this.pearlCatchAttempt.markLanding(this.longValue);
            }

            if (this.pearlCatchAttempt.hasLanded()) {
               this.waitCooldown();
            }
         } else {
            String text2 = this.pauseReason();
            if (text2 != null) {
               this.cancel(text2);
            } else if (this.pearlCatchAttempt.isTimedOut(this.longValue)) {
               this.cancel(
                  phase == PearlCatchAttempt.Phase.PEARL
                     ? "The view did not reach the throw angle in time"
                     : (this.isTiming2() ? "The wind charge could not be thrown on its tick" : "No reliable catch before the pearl came down")
               );
            } else if (phase == PearlCatchAttempt.Phase.PEARL) {
               this.tryThrow();
            } else {
               this.aimCharge();
            }
         }
      }
   }

   private void waitCooldown() {
      String text3 = this.pauseReason();
      if (text3 == null) {
         text3 = this.blockReason();
      }

      if (text3 != null) {
         this.pearlCatchAttempt.clearLanding();
         this.refuse(text3);
      } else {
         int i2 = this.chargeCooldown();
         if (i2 > 0) {
            if (i2 <= 30 && !this.pearlCatchAttempt.isLandingStale(this.longValue)) {
               this.text = String.format(Locale.ROOT, "Catch in %.2f s (cooldown)", i2 / 20.0);
            } else {
               this.pearlCatchAttempt.clearLanding();
               this.refuse(String.format(Locale.ROOT, "Ender pearl or wind charge is cooling down (%.1f s left)", i2 / 20.0));
            }
         } else {
            this.pearlCatchAttempt.clearLanding();
            this.aim();
         }
      }
   }

   private int chargeCooldown() {
      float f = this.cooldown(Items.ENDER_PEARL);
      float f2 = this.cooldown(Items.WIND_CHARGE);
      int i3 = Math.max(cooldownTicks(f, this.floatValue, Items.ENDER_PEARL), cooldownTicks(f2, this.floatValue2, Items.WIND_CHARGE));
      this.floatValue = f;
      this.floatValue2 = f2;
      return i3;
   }

   private float cooldown(Item item2) {
      int i4 = BlockPlacementController.slotOf(item2, true);
      if (i4 == -1) {
         return 0.0F;
      } else {
         ItemStack stack = i4 == -2 ? this.clientPlayerEntity.getOffHandStack() : this.clientPlayerEntity.getInventory().getStack(i4);
         return this.clientPlayerEntity.getItemCooldownManager().getCooldownProgress(stack, 0.0F);
      }
   }

   private static int cooldownTicks(float f3, float f4, Item item3) {
      if (f3 <= 0.0F) {
         return 0;
      } else {
         float f5 = f4 - f3;
         if (f5 > 0.0F) {
            return (int)Math.ceil(f3 / f5);
         } else {
            UseCooldownComponent useCooldownComponent = new ItemStack(item3).get(DataComponentTypes.USE_COOLDOWN);
            return (int)Math.ceil(f3 * (useCooldownComponent == null ? 20 : useCooldownComponent.getCooldownTicks()));
         }
      }
   }

   private void aim() {
      String text4 = this.pauseReason();
      if (text4 == null) {
         text4 = this.blockReason();
      }

      if (text4 != null) {
         this.refuse(text4);
      } else {
         float[] fs2 = this.viewAngles();
         float f6 = fs2[0];
         float f7 = fs2[1];
         float f8 = this.isDirection() ? -90.0F : f7;
         Vec3d vec2 = this.clientPlayerEntity.getEyePos();
         PearlTrajectory.Plan plan3;
         if (this.isTiming()) {
            PearlTrajectory.Aim aim2 = PearlTrajectory.aim(vec2, f6, f8, this.velocity(), this.getCollider(), 0.6);
            if (aim2 == null) {
               this.refuse(this.isDirection() ? "No instant catch: clear the space above you" : "No instant catch along this look; clear the space ahead");
               return;
            }

            f8 = aim2.pitch();
            plan3 = aim2.plan();
         } else {
            Vec3d vec3 = PearlTrajectory.direction(f6, f8);
            plan3 = this.isTiming2()
               ? PearlTrajectory.refinePlan(
                  this.simulate(vec2, vec3, this.velocity(), this.delay.getValue().intValue()), vec2, this.velocity(), vec3, this.getCollider()
               )
               : this.plan(vec2, vec3, this.velocity());
            if (plan3 == null || plan3.reliability() < 0.6) {
               this.refuse(this.describePlan(plan3));
               return;
            }
         }

         this.floatValue3 = f6;
         this.floatValue4 = f8;
         this.plan = plan3;
         this.integerSet.clear();

         for (Entity entity2 : mc.world.getEntities()) {
            if (entity2 instanceof EnderPearlEntity enderPearlEntity2 && enderPearlEntity2.getOwner() == this.clientPlayerEntity) {
               this.integerSet.add(enderPearlEntity2.getId());
            }
         }

         this.pearlCatchAttempt.begin(this.longValue, 20);
         this.text = this.isAimedAt(f6, f8) ? "Throwing" : "Turning to throw";
         ClientLog.info(
            "PearlCatch",
            "Catch started; direction={}, timing={}, pitch {}{}, forecast catch on step {} at {} ({}/{} samples)",
            this.direction.getValue(),
            this.timing.getValue(),
            format(f8),
            !this.isDirection() && f8 < f7 - 0.5F ? " raised from " + format(f7) : "",
            plan3.nominal().tick(),
            formatPos(plan3.nominal().point()),
            plan3.score(),
            plan3.samples()
         );
         this.tryThrow();
      }
   }

   private PearlTrajectory.Plan plan(Vec3d vec4, Vec3d vec5, Vec3d vec6) {
      PearlTrajectory.Plan plan4 = null;

      for (int i5 = 1; i5 <= 20; i5++) {
         PearlTrajectory.Plan plan5 = PearlTrajectory.bestPlan(this.simulate(vec4, vec5, vec6, i5), vec4, vec6, this.getCollider());
         if (plan5 != null && plan5.reliability() >= 0.6) {
            return plan5;
         }

         if (plan5 != null && (plan4 == null || plan5.score() > plan4.score())) {
            plan4 = plan5;
         }
      }

      return plan4;
   }

   private List<PearlTrajectory.Path> simulate(Vec3d vec7, Vec3d vec8, Vec3d vec9, int i6) {
      return PearlTrajectory.sweep(vec7, vec8, vec9, i6, this.getCollider());
   }

   private String describePlan(PearlTrajectory.Plan plan6) {
      if (this.isTiming2() && !this.isDirection()) {
         return "Fixed Delay only catches near straight up; use Instant or Solved for Look";
      } else if (plan6 == null) {
         return this.isDirection()
            ? "No catch: the pearl would come down first, so clear the space above you"
            : "No catch at this angle; aim higher or use Instant";
      } else {
         return String.format(
            Locale.ROOT,
            "Only %d of %d samples catch here; %s",
            plan6.score(),
            plan6.samples(),
            this.isTiming2() ? "try another Delay or Instant" : (this.isDirection() ? "clear the space above you" : "aim higher or use Instant")
         );
      }
   }

   private void tryThrow() {
      if (InteractionCoordinator.isTurnOf(this)) {
         this.turnTo(this.floatValue3, this.floatValue4);
      }

      InteractionCoordinator.submit(this, this.isTiming() ? this::throwBoth : this::throwPearl, this::canStart);
   }

   private boolean canStart() {
      if (!this.isRuntimeActive()
         || this.pearlCatchAttempt.getPhase() != PearlCatchAttempt.Phase.PEARL
         || this.pauseReason() != null
         || !this.isAimedAt(this.floatValue3, this.floatValue4)
         || !this.canUse(Items.ENDER_PEARL)
         || !this.canUse(Items.WIND_CHARGE)
         || !this.hasItem(Items.ENDER_PEARL)
         || Aura.isActiveStatic()) {
         return false;
      } else if (!this.isTiming()) {
         return true;
      } else if (!this.hasItem(Items.WIND_CHARGE)) {
         return false;
      } else {
         Vec3d vec10 = this.clientPlayerEntity.getEyePos();
         Vec3d vec11 = PearlTrajectory.direction(this.clientPlayerEntity.getYaw(), this.clientPlayerEntity.getPitch());
         PearlTrajectory.Plan plan7 = PearlTrajectory.refinePlan(
            PearlTrajectory.trajectories(vec10, vec11, this.velocity(), this.getCollider()), vec10, this.velocity(), vec11, this.getCollider()
         );
         if (plan7 != null && !(plan7.reliability() < 0.6)) {
            this.plan2 = plan7;
            return true;
         } else {
            return false;
         }
      }
   }

   private void throwBoth() {
      PearlTrajectory.Plan plan8 = this.plan2;
      this.vec3d4 = this.clientPlayerEntity.getEntityPos();
      boolean flag2 = false;
      byte b2 = 0;

      try {
         flag2 = this.useItem(Items.ENDER_PEARL);
         if (flag2) {
            b2 = (byte)(this.useItem(Items.WIND_CHARGE) ? 1 : 0);
         }
      } finally {
         this.restoreSlot();
      }

      if (!flag2) {
         this.cancel("The pearl throw was rejected");
      } else if (b2 == 0) {
         this.cancel("The wind charge was rejected after the pearl, so the pearl flies on");
      } else {
         this.plan = plan8;
         this.longValue2 = this.longValue;
         this.pearlCatchAttempt.onPearl(this.longValue, 1);
         this.pearlCatchAttempt.cancelCharge();
         this.adoptPlan(plan8);
         this.text = "Pearl and wind charge thrown together";
         ClientLog.info(
            "PearlCatch",
            "Instant pair thrown at yaw {} pitch {} from {}; expected catch on step {} at {} ({}/{} samples)",
            format(this.clientPlayerEntity.getYaw()),
            format(this.clientPlayerEntity.getPitch()),
            formatPos(this.clientPlayerEntity.getEyePos()),
            plan8 == null ? "?" : plan8.nominal().tick(),
            plan8 == null ? "?" : formatPos(plan8.nominal().point()),
            plan8 == null ? 0 : plan8.score(),
            plan8 == null ? 0 : plan8.samples()
         );
      }
   }

   private void throwPearl() {
      this.vec3d4 = this.clientPlayerEntity.getEntityPos();
      Vec3d vec12 = this.clientPlayerEntity.getEyePos();
      Vec3d vec13 = this.velocity();
      if (!this.throwItem(Items.ENDER_PEARL)) {
         this.cancel("The pearl throw was rejected");
      } else {
         this.floatValue3 = this.clientPlayerEntity.getYaw();
         this.floatValue4 = this.clientPlayerEntity.getPitch();
         this.vec3d5 = vec12;
         this.vec3d6 = PearlTrajectory.direction(this.floatValue3, this.floatValue4);
         this.vec3d7 = vec13;
         this.pearlCatchAttempt.onPearl(this.longValue, this.isTiming2() ? this.delay.getValue().intValue() + 1 : 21);
         this.text = this.isTiming2() ? "Pearl thrown; wind charge in " + this.delay.getValue().intValue() + " ticks" : "Pearl thrown; aiming the wind charge";
         ClientLog.info("PearlCatch", "Pearl thrown at yaw {} pitch {} from {}", format(this.floatValue3), format(this.floatValue4), formatPos(vec12));
      }
   }

   private void aimCharge() {
      this.detectPearl();
      if (this.enderPearlEntity != null && this.enderPearlEntity.isRemoved()) {
         this.cancel("The pearl came down before the wind charge");
      } else if (this.isTiming2()) {
         if (InteractionCoordinator.isTurnOf(this)) {
            this.turnTo(this.floatValue3, this.floatValue4);
         }

         if (this.pearlCatchAttempt.chargeTicks(this.longValue) >= this.delay.getValue().intValue()) {
            InteractionCoordinator.submit(this, this::throwCharge, this::isReady);
         }
      } else {
         List list = this.trajectories();
         if (this.vec3d3 == null) {
            this.vec3d3 = ((PearlTrajectory.Path)list.get(0)).getLanding();
         }

         PearlTrajectory.Plan plan9 = PearlTrajectory.bestPlan(list, this.clientPlayerEntity.getEyePos(), this.velocity(), this.getCollider());
         if (plan9 != null && !(plan9.reliability() < 0.6)) {
            this.plan = plan9;
            float[] fs3 = RotationArbiter.anglesBetween(Vec3d.ZERO, plan9.direction());
            this.floatValue3 = fs3[0];
            this.floatValue4 = MathHelper.clamp(fs3[1], -90.0F, 90.0F);
            if (InteractionCoordinator.isTurnOf(this)) {
               this.turnTo(this.floatValue3, this.floatValue4);
            }

            InteractionCoordinator.submit(this, this::throwCharge, this::isReady);
            this.text = "Aiming wind charge";
         } else {
            this.text = "Waiting for a reliable catch line";
         }
      }
   }

   private boolean isReady() {
      if (this.isRuntimeActive()
         && this.pearlCatchAttempt.getPhase() == PearlCatchAttempt.Phase.CHARGE
         && this.pauseReason() == null
         && this.canUse(Items.WIND_CHARGE)
         && this.hasItem(Items.WIND_CHARGE)
         && !Aura.isActiveStatic()) {
         Vec3d vec14 = PearlTrajectory.direction(this.clientPlayerEntity.getYaw(), this.clientPlayerEntity.getPitch());
         PearlTrajectory.Plan plan10 = PearlTrajectory.refinePlan(
            this.trajectories(), this.clientPlayerEntity.getEyePos(), this.velocity(), vec14, this.getCollider()
         );
         if (this.isTiming2()) {
            this.plan2 = plan10;
            return this.pearlCatchAttempt.chargeTicks(this.longValue) == this.delay.getValue().intValue() && this.isAimedAt(this.floatValue3, this.floatValue4);
         } else if (plan10 != null && !(plan10.reliability() < 0.6)) {
            this.plan2 = plan10;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private void throwCharge() {
      PearlTrajectory.Plan plan11 = this.plan2;
      long l = this.pearlCatchAttempt.chargeTicks(this.longValue);
      if (!this.throwItem(Items.WIND_CHARGE)) {
         this.cancel("The wind charge throw was rejected");
      } else {
         this.plan = plan11;
         this.longValue2 = this.longValue;
         this.pearlCatchAttempt.cancelCharge();
         this.adoptPlan(plan11);
         this.text = "Wind charge thrown";
         if (plan11 == null) {
            ClientLog.info("PearlCatch", "Wind charge thrown {} ticks after the pearl; no catch expected along this look", l);
         } else {
            ClientLog.info(
               "PearlCatch",
               "Wind charge thrown {} ticks after the pearl at yaw {} pitch {}; expected catch on step {} at {} ({}/{} samples){}",
               l,
               format(this.clientPlayerEntity.getYaw()),
               format(this.clientPlayerEntity.getPitch()),
               plan11.nominal().tick(),
               formatPos(plan11.nominal().point()),
               plan11.score(),
               plan11.samples(),
               plan11.nominal().burst() ? ", charge bursts on you" : ""
            );
         }
      }
   }

   private void adoptPlan(PearlTrajectory.Plan plan12) {
      if (this.states.size() >= 4) {
         this.states.remove(0);
      }

      int i7 = (plan12 == null ? 60 : plan12.nominal().tick()) + this.latencyMs() + 20;
      AutoPearlCatch.State state = new AutoPearlCatch.State(
         new HashSet<>(this.integerSet), this.vec3d4, plan12, this.vec3d3, this.longValue, this.longValue + i7
      );
      state.enderPearlEntity = this.enderPearlEntity;
      this.states.add(state);
      this.enderPearlEntity = null;
      this.integerSet.clear();
      this.vec3d3 = null;
   }

   private void trackPearl() {
      Iterator it2 = this.states.iterator();

      while (it2.hasNext()) {
         AutoPearlCatch.State state2 = (AutoPearlCatch.State)it2.next();
         if (state2.enderPearlEntity == null) {
            state2.enderPearlEntity = this.findPearl(state2.integerSet);
         }

         EnderPearlEntity enderPearlEntity3 = state2.enderPearlEntity;
         if (state2.longValue3 < 0L && enderPearlEntity3 != null && (enderPearlEntity3.isRemoved() || mc.world.getEntityById(enderPearlEntity3.getId()) != enderPearlEntity3)) {
            state2.longValue3 = this.longValue;
         }

         if (state2.vec3d2 == null && !state2.flag && state2.longValue3 < 0L && enderPearlEntity3 != null) {
            state2.vec3d2 = PearlTrajectory.simulate(new PearlTrajectory.PearlState(enderPearlEntity3.getEntityPos(), enderPearlEntity3.getVelocity(), 1 + enderPearlEntity3.age), this.getCollider())
               .getLanding();
            state2.flag = true;
         }

         if (state2.longValue3 >= 0L && this.longValue > state2.longValue3) {
            this.report(state2);
            it2.remove();
         } else if (this.longValue - state2.longValue2 >= 0L) {
            String text5 = enderPearlEntity3 == null ? "Pearl not seen; the outcome is unknown" : "No catch observed in time";
            ClientLog.info("PearlCatch", "{}, {} ticks after the wind charge", text5, this.longValue - state2.longValue);
            if (!this.pearlCatchAttempt.isActive()) {
               this.text = text5;
            }

            it2.remove();
         }
      }
   }

   private EnderPearlEntity findPearl(Set<Integer> set) {
      for (Entity entity3 : mc.world.getEntities()) {
         if (entity3 instanceof EnderPearlEntity enderPearlEntity4
            && !enderPearlEntity4.isRemoved()
            && enderPearlEntity4.getOwner() == this.clientPlayerEntity
            && !set.contains(enderPearlEntity4.getId())
            && this.states.stream().noneMatch(arg2 -> arg2.enderPearlEntity == enderPearlEntity4)) {
            return enderPearlEntity4;
         }
      }

      return null;
   }

   private void report(AutoPearlCatch.State state3) {
      Vec3d vec15 = this.clientPlayerEntity.getEntityPos();
      Vec3d vec16 = state3.plan == null ? null : state3.plan.nominal().point();
      double d3 = vec16 == null ? Double.NaN : vec15.distanceTo(vec16);
      int i8 = vec15.distanceTo(state3.vec3d) > 1.0 ? 1 : 0;
      String text6;
      if (state3.vec3d2 != null && vec15.distanceTo(state3.vec3d2) <= 1.0) {
         text6 = "Missed: the pearl landed";
      } else if (i8 == 0 || vec16 != null && !(d3 <= 3.0)) {
         if (i8 != 0) {
            text6 = String.format(
               Locale.ROOT,
               "Caught %.1f blocks out, %.1f up, %.1f blocks from the predicted point (a tick of server timing)",
               vec15.distanceTo(state3.vec3d),
               vec15.y - state3.vec3d.y,
               d3
            );
         } else {
            text6 = "No teleport: the pearl ended near where you threw it";
         }
      } else {
         text6 = String.format(Locale.ROOT, "Caught %.1f blocks out, %.1f up", vec15.distanceTo(state3.vec3d), vec15.y - state3.vec3d.y);
      }

      ClientLog.info(
         "PearlCatch",
         "{}; now at {}, expected {} ({} blocks off), {} ticks after the wind charge",
         text6,
         formatPos(vec15),
         vec16 == null ? "unknown" : formatPos(vec16),
         Double.isNaN(d3) ? "?" : format(d3),
         this.longValue - state3.longValue
      );
      if (!this.pearlCatchAttempt.isActive()) {
         this.text = text6;
      }
   }

   private List<PearlTrajectory.Path> trajectories() {
      if (this.z != this.longValue || this.paths == null) {
         this.paths = this.simulate(this.vec3d5, this.vec3d6, this.vec3d7, (int)Math.max(1L, this.pearlCatchAttempt.chargeTicks(this.longValue)));
         this.z = this.longValue;
      }

      return this.paths;
   }

   private void detectPearl() {
      if (this.enderPearlEntity == null) {
         for (Entity entity4 : mc.world.getEntities()) {
            if (entity4 instanceof EnderPearlEntity enderPearlEntity5
               && !enderPearlEntity5.isRemoved()
               && enderPearlEntity5.getOwner() == this.clientPlayerEntity
               && !this.integerSet.contains(enderPearlEntity5.getId())) {
               this.enderPearlEntity = enderPearlEntity5;
               ClientLog.debug(
                  "PearlCatch", "Own pearl seen {} ticks after the throw, {} client ticks old", this.pearlCatchAttempt.chargeTicks(this.longValue), enderPearlEntity5.age
               );
               return;
            }
         }
      }
   }

   private String pauseReason() {
      if (!InteractionCoordinator.canAct() || mc.currentScreen != null) {
         return "Paused: a screen is open";
      } else if (!mc.isWindowFocused()) {
         return "Paused: the window lost focus";
      } else if (ViewController.getOwner() != ViewController.Owner.PEARLCATCH && !ViewController.isOwner(ViewController.Owner.PEARLCATCH)) {
         return "Paused: Freecam or Freelook holds the view";
      } else if (this.clientPlayerEntity.hasVehicle()) {
         return "Not while riding";
      } else {
         return !this.clientPlayerEntity.isSubmergedIn(FluidTags.WATER) && !this.clientPlayerEntity.isInLava() ? null : "Not with your head in water or lava";
      }
   }

   private String blockReason() {
      if (this.clientPlayerEntity.isUsingItem()) {
         return "Stop using your item first";
      } else if (Aura.isActiveStatic()) {
         return "Paused while Kill Aura lowers your shield";
      } else if (BlockPlacementController.slotOf(Items.ENDER_PEARL, true) == -1) {
         return "No ender pearls in your hotbar or hands";
      } else if (BlockPlacementController.slotOf(Items.WIND_CHARGE, true) == -1) {
         return "No wind charges in your hotbar or hands";
      } else {
         return !this.clientPlayerEntity.getAbilities().invulnerable
               && this.clientPlayerEntity.getHealth() + this.clientPlayerEntity.getAbsorptionAmount() <= 5.0
            ? "The 5 HP pearl hit would be lethal"
            : null;
      }
   }

   private boolean canUse(Item item4) {
      int i9 = BlockPlacementController.slotOf(item4, true);
      if (i9 == -1) {
         return false;
      } else {
         ItemStack stack2 = i9 == -2 ? this.clientPlayerEntity.getOffHandStack() : this.clientPlayerEntity.getInventory().getStack(i9);
         return stack2.isItemEnabled(this.clientWorld.getEnabledFeatures()) && !this.clientPlayerEntity.getItemCooldownManager().isCoolingDown(stack2);
      }
   }

   private boolean hasItem(Item item5) {
      int i10 = BlockPlacementController.slotOf(item5, true);
      return i10 == -2 || i10 == this.clientPlayerEntity.getInventory().getSelectedSlot() || i10 >= 0 && HotbarSwapSession.isAvailable(this);
   }

   private boolean throwItem(Item item6) {
      boolean flag3;
      try {
         flag3 = this.useItem(item6);
      } finally {
         this.restoreSlot();
      }

      return flag3;
   }

   private boolean useItem(Item item7) {
      int i11 = BlockPlacementController.slotOf(item7, true);
      if (i11 == -1) {
         return false;
      } else {
         Hand hand = i11 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
         if (i11 >= 0 && i11 != this.clientPlayerEntity.getInventory().getSelectedSlot() && !this.hotbarSwapSession.swapTo(this.clientPlayerEntity, i11)) {
            return false;
         } else {
            boolean flag4 = mc.interactionManager.interactItem(this.clientPlayerEntity, hand).isAccepted();
            if (flag4) {
               this.clientPlayerEntity.swingHand(hand);
               ((MinecraftClientAccessor)mc).larpUseDelay(4);
            }

            return flag4;
         }
      }
   }

   private void restoreSlot() {
      if (this.hotbarSwapSession.isActive()) {
         int i12 = this.clientPlayerEntity == null ? -1 : this.clientPlayerEntity.getInventory().getSelectedSlot();
         this.hotbarSwapSession.restore(getMc(), this.swapBack.getValue());
         if (this.clientPlayerEntity != null
            && this.clientPlayerEntity == mc.player
            && mc.interactionManager != null
            && i12 != this.clientPlayerEntity.getInventory().getSelectedSlot()) {
            ((ClientPlayerInteractionManagerAccessor)mc.interactionManager).larpSyncCarriedItem();
         }
      }
   }

   private float[] viewAngles() {
      return !ViewController.isIndependentView()
         ? new float[]{this.clientPlayerEntity.getYaw(), this.clientPlayerEntity.getPitch()}
         : ViewController.mirrored(ViewController.getYawOffset(), ViewController.getY(), mc.options.getPerspective().isFrontView());
   }

   private void turnTo(float f9, float f10) {
      ViewController.acquire(ViewController.Owner.PEARLCATCH);
      if (ViewController.getOwner() == ViewController.Owner.PEARLCATCH) {
         float[] fs4 = ClickTiming.jitterAngles(this.clientPlayerEntity.getYaw(), this.clientPlayerEntity.getPitch(), f9, f10, this.turnSpeed.getValue());
         RotationArbiter.request(this, RotationArbiter.Owner.PEARLCATCH, fs4[0], fs4[1], 1.0);
      }
   }

   private boolean isAimedAt(float f11, float f12) {
      return Math.abs(MathHelper.wrapDegrees(this.clientPlayerEntity.getYaw() - f11)) <= 0.05 && Math.abs(this.clientPlayerEntity.getPitch() - f12) <= 0.05;
   }

   private Vec3d velocity() {
      return this.clientPlayerEntity.isOnGround() ? new Vec3d(this.vec3d2.x, 0.0, this.vec3d2.z) : this.vec3d2;
   }

   private int latencyMs() {
      ClientPlayNetworkHandler clientPlayNetworkHandler = mc.getNetworkHandler();
      PlayerListEntry playerListEntry = clientPlayNetworkHandler != null && this.clientPlayerEntity != null ? clientPlayNetworkHandler.getPlayerListEntry(this.clientPlayerEntity.getUuid()) : null;
      return playerListEntry == null ? 0 : Math.max(0, Math.round(playerListEntry.getLatency() / 50.0F));
   }

   private PearlTrajectory.Collider getCollider() {
      return new WorldPearlCollider(this.clientWorld, this.clientPlayerEntity);
   }

   private boolean isDirection() {
      return this.direction.is("Up");
   }

   private boolean isTiming2() {
      return this.timing.is("Fixed Delay");
   }

   private boolean isTiming() {
      return this.timing.is("Instant");
   }

   private static String format(double d4) {
      return String.format(Locale.ROOT, "%.2f", d4);
   }

   private static String formatPos(Vec3d vec17) {
      return String.format(Locale.ROOT, "(%.1f, %.1f, %.1f)", vec17.x, vec17.y, vec17.z);
   }

   private void refuse(String text7) {
      this.text = text7;
      ClientLog.info("PearlCatch", "Catch refused: {}", text7);
   }

   private void cancel(String text8) {
      boolean flag5 = this.pearlCatchAttempt.isActive();
      InteractionCoordinator.cancel(this);
      this.restoreSlot();
      this.reset();
      if (flag5) {
         this.text = text8;
         ClientLog.info("PearlCatch", "Catch cancelled: {}", text8);
      }
   }

   private void reset() {
      this.pearlCatchAttempt.reset();
      ViewController.tick(ViewController.Owner.PEARLCATCH);
      this.integerSet.clear();
      this.enderPearlEntity = null;
      this.plan = this.plan2 = null;
      this.paths = null;
      this.z = -1L;
      this.vec3d3 = null;
   }

   @Override
   public void onEnable() {
      this.clientPlayerEntity = null;
      this.clientWorld = null;
      this.vec3d = null;
      this.states.clear();
      this.longValue2 = Long.MIN_VALUE;
      this.reset();
      this.text = this.x.getValue() < 0 ? "Set a Catch Bind" : "Ready";
      ClientLog.info(
         "PearlCatch",
         "Enabled; direction={}, timing={}, delay={}, turn speed={}",
         this.direction.getValue(),
         this.timing.getValue(),
         this.delay.getValue().intValue(),
         this.turnSpeed.getValue().intValue()
      );
   }

   @Override
   public void onDisable() {
      this.cancel("Disabled");
      this.states.clear();
      this.clientPlayerEntity = null;
      this.clientWorld = null;
      ClientLog.info("PearlCatch", "Disabled; pending throws and aim released");
   }

   private static final class State {
      final Set<Integer> integerSet;
      final Vec3d vec3d;
      final PearlTrajectory.Plan plan;
      final long longValue;
      final long longValue2;
      EnderPearlEntity enderPearlEntity;
      Vec3d vec3d2;
      boolean flag;
      long longValue3 = -1L;

      State(Set<Integer> set2, Vec3d vec18, PearlTrajectory.Plan plan13, Vec3d vec19, long l2, long l3) {
         this.integerSet = set2;
         this.vec3d = vec18;
         this.plan = plan13;
         this.vec3d2 = vec19;
         this.longValue = l2;
         this.longValue2 = l3;
      }
   }
}
