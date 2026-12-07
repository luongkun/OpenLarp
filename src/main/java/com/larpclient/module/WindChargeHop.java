package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClientLog;
import com.larpclient.HotbarSwapSession;
import com.larpclient.InteractionCoordinator;
import com.larpclient.RotationArbiter;
import com.larpclient.ViewController;
import com.larpclient.WindChargeSolver;
import com.larpclient.mixin.ClientPlayerInteractionManagerAccessor;
import com.larpclient.mixin.MinecraftClientAccessor;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UseCooldownComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class WindChargeHop extends Module {
   private static final int INT_VALUE = 40;
   private static WindChargeHop windChargeHop;
   private final KeybindSetting hopBind = this.addSetting(new KeybindSetting("Hop Bind", "Press for one wind charge hop; separate from the module toggle", -1));
   private final ModeSetting direction = this.addSetting(
      new ModeSetting(
         "Direction", "Up throws straight down for height; Forward throws behind you so the burst pushes you where you look", "Up", "Up", "Forward"
      )
   );
   private final ModeSetting jump = this.addSetting(
      new ModeSetting(
         "Jump",
         "With Throw jumps as you throw, so the push adds to the jump; Timed jumps just before the push arrives, from your ping and measured hops; Off never jumps",
         "With Throw",
         "With Throw",
         "Timed",
         "Off"
      )
   );
   private final BooleanSetting swapBack = this.addSetting(new BooleanSetting("Swap Back", "Return to your previous hotbar slot after the throw", true));
   private final HotbarSwapSession hotbarSwapSession = new HotbarSwapSession(this);
   private static final Map<String, Integer> INTEGER_BY_STRING = new HashMap<>();
   private WindChargeHop.Stage stage = WindChargeHop.Stage.IDLE;
   private boolean flag;
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;
   private WindChargeSolver.LaunchPlan launchPlan;
   private long longValue;
   private long longValue2 = Long.MIN_VALUE;
   private int intValue;
   private int intValue2;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private boolean flag2;
   private String text = "Set a Hop Bind";
   private int intValue3;

   public WindChargeHop() {
      super("Wind Charge Hop", "Throw a wind charge at the ground for a timed boost, with a silent turn", Category.MOVEMENT, -1);
      windChargeHop = this;
      this.direction.onChanged(arg -> this.cancel("Direction changed"));
      this.hopBind.onChanged(arg -> this.cancel("Bind changed"));
   }

   public static WindChargeHop getWindChargeHop() {
      return windChargeHop;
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

   public boolean isActive() {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && this.clientPlayerEntity != null
            && this.clientPlayerEntity == mc.player
            && this.clientWorld == mc.world
            && (this.stage == WindChargeHop.Stage.THROW || this.longValue == this.longValue2)
         : false;
   }

   public static void onKey(int i) {
      if (windChargeHop != null && windChargeHop.isEnabled()) {
         WindChargeHop windChargeHop2 = windChargeHop;
         if (windChargeHop2 != null && windChargeHop2.isRuntimeActive() && i > 0 && i == windChargeHop2.hopBind.getValue()) {
            windChargeHop2.flag = true;
         }
      }
   }

   @Override
   public void onTick() {
      if (!this.isInGame()) {
         this.cancel("Waiting for a world");
      } else {
         if (this.clientPlayerEntity != mc.player || this.clientWorld != mc.world) {
            this.cancel("World changed");
            this.clientPlayerEntity = mc.player;
            this.clientWorld = mc.world;
            this.intValue2 = 0;
         }

         this.longValue++;
         if (this.intValue2 > 0) {
            this.report();
         }

         boolean flag3 = this.flag;
         this.flag = false;
         if (this.stage == WindChargeHop.Stage.IDLE) {
            if (flag3) {
               this.start();
            } else if (this.hopBind.getValue() < 0) {
               this.text = "Set a Hop Bind";
            }
         } else if (this.stage == WindChargeHop.Stage.JUMP) {
            this.jump();
         } else {
            String text2 = this.pauseReason();
            if (text2 != null) {
               this.cancel(text2);
            } else {
               this.aim();
               InteractionCoordinator.submit(
                  this, this::tickThrow, () -> this.stage == WindChargeHop.Stage.THROW && this.pauseReason() == null && this.isChargeReady()
               );
               if (++this.intValue3 > 10) {
                  this.cancel("The throw could not go out");
               }
            }
         }
      }
   }

   private void start() {
      String text3 = this.pauseReason();
      if (text3 == null) {
         text3 = this.blockReason();
      }

      if (text3 != null) {
         this.text = text3;
         ClientLog.info("WindHop", "Hop refused: {}", text3);
      } else {
         ClientPlayerEntity player2 = this.clientPlayerEntity;
         float f = this.viewAngles()[0];
         int i2 = !this.jump.is("Off") && player2.isOnGround() ? 1 : 0;
         int i3 = this.jump.is("With Throw") && i2 != 0 ? 1 : 0;
         this.launchPlan = WindChargeSolver.bestLaunch(
            player2.getEntityPos(),
            player2.getStandingEyeHeight(),
            player2.getVelocity(),
            player2.isOnGround(),
            i3 != 0,
            f,
            this.direction.is("Forward"),
            this::raycast
         );
         if (this.launchPlan == null) {
            this.text = "No ground close enough for a boost";
            ClientLog.info("WindHop", "Hop refused: no burst within {} blocks of you", 2.4);
         } else {
            this.stage = WindChargeHop.Stage.THROW;
            this.intValue3 = 0;
            ClientLog.info(
               "WindHop",
               "Hop: {}, throw yaw {} pitch {}, burst after {} ticks at {}, predicted push {} up {} along ({} blocks/tick), jump {}",
               this.direction.getValue(),
               format(this.launchPlan.yaw()),
               format(this.launchPlan.pitch()),
               this.launchPlan.ticks(),
               formatPos(this.launchPlan.burst()),
               format(this.launchPlan.push().y),
               format(Math.hypot(this.launchPlan.push().x, this.launchPlan.push().z)),
               format(this.launchPlan.push().length()),
               i2 != 0 ? this.jump.getValue() : "none"
            );
            this.aim();
            InteractionCoordinator.submit(
               this, this::tickThrow, () -> this.stage == WindChargeHop.Stage.THROW && this.pauseReason() == null && this.isChargeReady()
            );
         }
      }
   }

   private WindChargeSolver.Hit raycast(Vec3d vec, Vec3d vec2) {
      BlockHitResult blockHitResult = this.clientWorld.raycast(new RaycastContext(vec, vec2, ShapeType.COLLIDER, FluidHandling.NONE, this.clientPlayerEntity));
      return blockHitResult.getType() == Type.MISS ? null : new WindChargeSolver.Hit(blockHitResult.getPos(), Vec3d.of(blockHitResult.getSide().getVector()));
   }

   private void aim() {
      if (InteractionCoordinator.isTurnOf(this)) {
         ViewController.acquire(ViewController.Owner.WINDHOP);
         if (ViewController.getOwner() == ViewController.Owner.WINDHOP) {
            RotationArbiter.request(this, RotationArbiter.Owner.WINDHOP, this.launchPlan.yaw(), this.launchPlan.pitch(), 1.0);
         }
      }
   }

   private void tickThrow() {
      ClientPlayerEntity player3 = this.clientPlayerEntity;
      if (this.stage == WindChargeHop.Stage.THROW
         && !(Math.abs(MathHelper.wrapDegrees(player3.getYaw() - this.launchPlan.yaw())) > 0.05)
         && !(Math.abs(player3.getPitch() - this.launchPlan.pitch()) > 0.05)) {
         int i4 = !this.jump.is("Off") && player3.isOnGround() ? 1 : 0;
         if (this.jump.is("With Throw") && i4 != 0) {
            player3.jump();
         }

         boolean flag4;
         try {
            flag4 = this.throwCharge();
         } finally {
            this.restoreSlot();
         }

         if (!flag4) {
            this.cancel("The wind charge throw was rejected");
         } else {
            this.longValue2 = this.longValue;
            this.doubleValue = this.doubleValue2 = player3.getY();
            this.doubleValue3 = player3.getVelocity().y;
            this.flag2 = false;
            this.intValue2 = 40;
            String text4 = this.serverLabel();
            int i5 = INTEGER_BY_STRING.getOrDefault(text4, 0);
            this.intValue = WindChargeSolver.flightTicks(this.launchPlan.ticks(), this.latencyMs(), i5);
            if (this.jump.is("Timed") && i4 != 0 && this.intValue > 0) {
               this.stage = WindChargeHop.Stage.JUMP;
               this.text = "Wind charge thrown; jump in " + this.intValue + " ticks";
            } else {
               if (this.jump.is("Timed") && i4 != 0) {
                  player3.jump();
               }

               this.stage = WindChargeHop.Stage.IDLE;
               this.text = "Wind charge thrown";
            }

            ClientLog.info(
               "WindHop",
               "Thrown at yaw {} pitch {}; jump {} ({} ticks from {}), round trip {} ticks",
               format(player3.getYaw()),
               format(player3.getPitch()),
               i4 != 0 ? this.jump.getValue() : "none",
               this.intValue,
               i5 > 0 ? "measured hops" : "ping",
               this.latencyMs()
            );
         }
      }
   }

   private void jump() {
      if (this.longValue - this.longValue2 >= this.intValue) {
         this.stage = WindChargeHop.Stage.IDLE;
         if (this.clientPlayerEntity.isOnGround() && !this.flag2) {
            this.clientPlayerEntity.jump();
            this.text = "Jumped for the burst";
         } else {
            this.text = this.flag2 ? "The push came before the jump" : "Left the ground before the jump";
         }
      }
   }

   private void report() {
      ClientPlayerEntity player4 = this.clientPlayerEntity;
      double d = player4.getVelocity().y;
      if (!this.flag2 && d - this.doubleValue3 > 0.5) {
         this.flag2 = true;
         int i6 = (int)(this.longValue - this.longValue2);
         INTEGER_BY_STRING.put(this.serverLabel(), i6);
         ClientLog.info("WindHop", "Push arrived {} ticks after the throw: vertical speed {} to {}", i6, format(this.doubleValue3), format(d));
      }

      this.doubleValue3 = d;
      this.doubleValue2 = Math.max(this.doubleValue2, player4.getY());
      if (--this.intValue2 <= 0) {
         ClientLog.info(
            "WindHop",
            "Hop result: rose {} blocks{}",
            format(this.doubleValue2 - this.doubleValue),
            this.flag2 ? "" : "; no push seen, so the burst missed you"
         );
         if (this.stage == WindChargeHop.Stage.IDLE) {
            this.text = String.format(Locale.ROOT, "Hopped %.1f blocks", this.doubleValue2 - this.doubleValue);
         }
      }
   }

   private String pauseReason() {
      if (!InteractionCoordinator.canAct() || mc.currentScreen != null) {
         return "Paused: a screen is open";
      } else if (!mc.isWindowFocused()) {
         return "Paused: the window lost focus";
      } else if (ViewController.getOwner() != ViewController.Owner.WINDHOP && !ViewController.isOwner(ViewController.Owner.WINDHOP)) {
         return "Paused: Freecam, Freelook or a pearl catch holds the view";
      } else if (this.clientPlayerEntity.hasVehicle()) {
         return "Not while riding";
      } else if (!this.clientPlayerEntity.isTouchingWater() && !this.clientPlayerEntity.isSubmergedIn(FluidTags.WATER) && !this.clientPlayerEntity.isInLava()) {
         return this.clientPlayerEntity.isGliding() ? "Not while gliding" : null;
      } else {
         return "Not in water or lava";
      }
   }

   private String blockReason() {
      if (this.clientPlayerEntity.isUsingItem()) {
         return "Stop using your item first";
      } else if (Aura.isActiveStatic()) {
         return "Paused while Kill Aura lowers your shield";
      } else {
         int i7 = BlockPlacementController.slotOf(Items.WIND_CHARGE, true);
         if (i7 == -1) {
            return "No wind charges in your hotbar or hands";
         } else {
            ItemStack stack = this.stackInSlot(i7);
            if (!stack.isItemEnabled(this.clientWorld.getEnabledFeatures())) {
               return "Wind charges are disabled here";
            } else {
               float f2 = this.clientPlayerEntity.getItemCooldownManager().getCooldownProgress(stack, 0.0F);
               if (f2 > 0.0F) {
                  UseCooldownComponent useCooldownComponent = stack.get(DataComponentTypes.USE_COOLDOWN);
                  return String.format(Locale.ROOT, "Wind charge cooling down (%.2f s)", f2 * (useCooldownComponent == null ? 10 : useCooldownComponent.getCooldownTicks()) / 20.0);
               } else {
                  return i7 >= 0 && i7 != this.clientPlayerEntity.getInventory().getSelectedSlot() && !HotbarSwapSession.isAvailable(this)
                     ? "Hotbar busy"
                     : null;
               }
            }
         }
      }
   }

   private ItemStack stackInSlot(int i8) {
      return i8 == -2 ? this.clientPlayerEntity.getOffHandStack() : this.clientPlayerEntity.getInventory().getStack(i8);
   }

   private boolean isChargeReady() {
      int i9 = BlockPlacementController.slotOf(Items.WIND_CHARGE, true);
      return i9 != -1
         && !this.clientPlayerEntity.getItemCooldownManager().isCoolingDown(this.stackInSlot(i9))
         && !Aura.isActiveStatic()
         && (i9 == -2 || i9 == this.clientPlayerEntity.getInventory().getSelectedSlot() || HotbarSwapSession.isAvailable(this));
   }

   private boolean throwCharge() {
      int i10 = BlockPlacementController.slotOf(Items.WIND_CHARGE, true);
      if (i10 == -1) {
         return false;
      } else {
         Hand hand = i10 == -2 ? Hand.OFF_HAND : Hand.MAIN_HAND;
         if (i10 >= 0 && i10 != this.clientPlayerEntity.getInventory().getSelectedSlot() && !this.hotbarSwapSession.swapTo(this.clientPlayerEntity, i10)) {
            return false;
         } else {
            boolean flag5 = mc.interactionManager.interactItem(this.clientPlayerEntity, hand).isAccepted();
            if (flag5) {
               this.clientPlayerEntity.swingHand(hand);
               ((MinecraftClientAccessor)mc).larpUseDelay(4);
            }

            return flag5;
         }
      }
   }

   private void restoreSlot() {
      if (this.hotbarSwapSession.isActive()) {
         int i11 = this.clientPlayerEntity == null ? -1 : this.clientPlayerEntity.getInventory().getSelectedSlot();
         this.hotbarSwapSession.restore(getMc(), this.swapBack.getValue());
         if (this.clientPlayerEntity != null
            && this.clientPlayerEntity == mc.player
            && mc.interactionManager != null
            && i11 != this.clientPlayerEntity.getInventory().getSelectedSlot()) {
            ((ClientPlayerInteractionManagerAccessor)mc.interactionManager).larpSyncCarriedItem();
         }
      }
   }

   private float[] viewAngles() {
      return !ViewController.isIndependentView()
         ? new float[]{this.clientPlayerEntity.getYaw(), this.clientPlayerEntity.getPitch()}
         : ViewController.mirrored(ViewController.getYawOffset(), ViewController.getY(), mc.options.getPerspective().isFrontView());
   }

   private int latencyMs() {
      ClientPlayNetworkHandler clientPlayNetworkHandler = mc.getNetworkHandler();
      PlayerListEntry playerListEntry = clientPlayNetworkHandler != null && this.clientPlayerEntity != null ? clientPlayNetworkHandler.getPlayerListEntry(this.clientPlayerEntity.getUuid()) : null;
      return playerListEntry == null ? 0 : Math.max(0, Math.round(playerListEntry.getLatency() / 50.0F));
   }

   private String serverLabel() {
      ServerInfo serverInfo = mc.getCurrentServerEntry();
      return serverInfo != null ? serverInfo.address : (mc.isIntegratedServerRunning() ? "singleplayer" : "this server");
   }

   private void cancel(String text5) {
      int i12 = this.stage != WindChargeHop.Stage.IDLE ? 1 : 0;
      InteractionCoordinator.cancel(this);
      this.restoreSlot();
      this.stage = WindChargeHop.Stage.IDLE;
      ViewController.tick(ViewController.Owner.WINDHOP);
      if (i12 != 0) {
         this.text = text5;
         ClientLog.info("WindHop", "Hop cancelled: {}", text5);
      }
   }

   private static String format(double d2) {
      return String.format(Locale.ROOT, "%.2f", d2);
   }

   private static String formatPos(Vec3d vec3) {
      return String.format(Locale.ROOT, "(%.1f, %.1f, %.1f)", vec3.x, vec3.y, vec3.z);
   }

   @Override
   public void onEnable() {
      this.clientPlayerEntity = null;
      this.clientWorld = null;
      this.stage = WindChargeHop.Stage.IDLE;
      this.longValue2 = Long.MIN_VALUE;
      this.intValue2 = 0;
      this.text = this.hopBind.getValue() < 0 ? "Set a Hop Bind" : "Ready";
      ClientLog.info("WindHop", "Enabled; direction={}, jump={}, swap back={}", this.direction.getValue(), this.jump.getValue(), this.swapBack.getValue());
   }

   @Override
   public void onDisable() {
      this.cancel("Disabled");
      this.clientPlayerEntity = null;
      this.clientWorld = null;
      ClientLog.info("WindHop", "Disabled; pending throw and view released");
   }

   private static enum Stage {
      IDLE,
      THROW,
      JUMP;
   }
}
