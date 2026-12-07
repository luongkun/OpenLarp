package com.larpclient.module;

import com.larpclient.BlockPlacementController;
import com.larpclient.ClientLog;
import com.larpclient.CombatState;
import com.larpclient.CriticalHitState;
import com.larpclient.InputUtil;
import com.larpclient.InteractionCoordinator;
import com.larpclient.KeybindNames;
import com.larpclient.LarpClient;
import com.larpclient.RotationArbiter;
import com.larpclient.ViewController;
import com.larpclient.mixin.ClientPlayerEntityAccessor;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public final class Aura extends Module {
   private static Aura aura;
   public static volatile boolean flag;
   private final ModeSetting activation = (ModeSetting)this.addSetting(
         new ModeSetting("Activation", "Toggle acts until you switch it off; Hold only acts while the module shortcut is held", "Toggle", "Toggle", "Hold")
      )
      .displayName("Keybind Mode");
   private final ModeSetting rotation = this.addSetting(
      new ModeSetting("Rotation", "Rotation engine that turns the player toward the aim point", "Sloth", "Sloth", "FunTime", "Polar", "Matrix", "Legit") {
         @Override
         public void setValue(String text2) {
            super.setValue(Aura.normalizeRotationMode(text2));
         }

         @Override
         public boolean acceptsValue(String text2) {
            return super.acceptsValue(Aura.normalizeRotationMode(text2));
         }
      }
   );
   private final ModeSetting auraMode = this.addSetting(
      new ModeSetting("Aura Mode", "Blatant aims and swings on every chance; Normal waits until the attack is about to land", "Normal", "Blatant", "Normal") {
         @Override
         public void setValue(String text3) {
            super.setValue(Aura.normalizeAuraMode(text3));
         }

         @Override
         public boolean acceptsValue(String text3) {
            return super.acceptsValue(Aura.normalizeAuraMode(text3));
         }
      }
   );
   private final ModeSetting combatVersion = this.addSetting(
      new ModeSetting("Combat Version", "1.9+ waits for the attack charge; 1.8 clicks at the CPS range", "1.9", "1.9", "1.8") {
         @Override
         public void setValue(String text4) {
            super.setValue("1.9+".equals(text4) ? "1.9" : text4);
         }

         @Override
         public boolean acceptsValue(String text4) {
            return "1.9+".equals(text4) || super.acceptsValue(text4);
         }

         @Override
         public String getModeLabel(String text4) {
            return "1.9".equals(text4) ? "1.9+" : text4;
         }

         @Override
         public String getValueAsString() {
            return this.getModeLabel(this.getValue());
         }
      }
   );
   private final NumberSetting attackRange = this.addSetting(
      new NumberSetting("Attack Range", "Maximum distance to the target box for an attack", 3.0, 2.0, 6.0, 0.1)
   );
   private final NumberSetting aimRange = this.addSetting(
      new NumberSetting("Aim Range", "Extra distance beyond Attack Range where targets are tracked", 1.5, 0.0, 9.0, 0.1)
   );
   private final NumberSetting fov = this.addSetting(new NumberSetting("FOV", "Field of view around your camera for new targets", 360.0, 30.0, 360.0, 5.0));
   private final BooleanSetting x = this.addSetting(new BooleanSetting("Players", "Target players", true));
   private final BooleanSetting mobs = this.addSetting(new BooleanSetting("Mobs", "Target hostile and neutral mobs", true));
   private final BooleanSetting animals = this.addSetting(new BooleanSetting("Animals", "Target animals", false));
   private final BooleanSetting invisibles = this.addSetting(new BooleanSetting("Invisibles", "Target invisible players", true));
   private final BooleanSetting nakedPlayers = this.addSetting(new BooleanSetting("Naked Players", "Target players without armor", true));
   private final ModeSetting criticals = this.addSetting(
      new ModeSetting(
         "Criticals", "Adaptive lands criticals when available; Always waits for a falling hit; None ignores them", "Adaptive", "Adaptive", "Always", "None"
      )
   );
   private final ModeSetting aimPoint = this.addSetting(
      new ModeSetting("Aim Point", "Where on the target box to aim", "Nearest", "Nearest", "Center", "Multipoint", "Head", "Body")
   );
   private final BooleanSetting predict = this.addSetting(new BooleanSetting("Predict", "Lead moving targets", false));
   private final NumberSetting predictValue = this.addSetting(new NumberSetting("Predict Value", "Ticks of target motion to lead", 1.0, 0.0, 4.0, 0.1));
   private final NumberSetting reachBuffer = this.addSetting(
      new NumberSetting("Reach Buffer", "Distance subtracted from Attack Range as a safety margin", 0.2, 0.0, 1.0, 0.05)
   );
   private final BooleanSetting rotationEta = this.addSetting(
      new BooleanSetting("Rotation ETA", "Retained from the reference, which never reads it; it has no effect", true)
   );
   private final BooleanSetting entityRaycast = this.addSetting(
      new BooleanSetting("Entity Raycast", "Attack whichever valid entity the final aim ray actually hits", true)
   );
   private final BooleanSetting dynamicSafeReach = this.addSetting(
      new BooleanSetting("Dynamic Safe Reach", "Shorten reach while the gap to the target is changing quickly, scaled by ping", true)
   );
   private final BooleanSetting predictCriticals = this.addSetting(
      new BooleanSetting("Predict Criticals", "Start the sprint reset a tick or two before the jump arc falls", true)
   );
   private final BooleanSetting randomizeTiming = this.addSetting(
      new BooleanSetting("Randomize Timing", "Attack at a randomized charge between 97 and 100 percent", true)
   );
   private final ModeSetting sprintMode = this.addSetting(
      new ModeSetting(
         "Sprint Mode",
         "Legit drops sprint a tick before criticals; Keep Sprint keeps it held; None leaves sprint alone",
         "Legit",
         "Legit",
         "Keep Sprint",
         "None"
      )
   );
   private final BooleanSetting throughWalls = this.addSetting(new BooleanSetting("Through Walls", "Select and attack targets behind blocks", false));
   private final BooleanSetting wallBypass = this.addSetting(
      new BooleanSetting("Wall Bypass", "Through-wall attacks that first send break start/abort actions for blocks along the line of sight", false)
   );
   private final BooleanSetting shieldBreaker = this.addSetting(
      new BooleanSetting("Shield Breaker", "Swap to your best hotbar axe for hits on a raised shield, then back next tick", true)
   );
   private final BooleanSetting shieldUnpress = this.addSetting(new BooleanSetting("Shield Unpress", "Lower your own shield right before attacking", false));
   private final BooleanSetting raycast = this.addSetting(new BooleanSetting("Raycast", "Require a block-free line to the target for each attack", true));
   private final BooleanSetting tpsSync = this.addSetting(new BooleanSetting("TPS Sync", "Scale timing and prediction to the measured server TPS", true));
   private final BooleanSetting eating = this.addSetting(new BooleanSetting("Eating", "Do not attack while eating or drinking", true));
   private final BooleanSetting breaking = this.addSetting(new BooleanSetting("Breaking", "Do not attack while mining", false));
   private final BooleanSetting placing = this.addSetting(new BooleanSetting("Placing", "Do not attack while placing blocks", false));
   private final BooleanSetting inInventory = this.addSetting(new BooleanSetting("In Inventory", "Do not attack with a screen open", false));
   private final BooleanSetting inLava = this.addSetting(new BooleanSetting("In Lava", "Do not attack while in lava", false));
   private final BooleanSetting inWeb = this.addSetting(new BooleanSetting("In Web", "Do not attack while in cobweb", false));
   private final BooleanSetting inWater = this.addSetting(new BooleanSetting("In Water", "Do not attack while in water", false));
   private final ModeSetting movementReference = this.addSetting(
      new ModeSetting("Movement Reference", "Target follows combat facing; Camera uses Move Fix to follow your view", "Target", "Target", "Camera")
   );
   private final ModeSetting moveFix = this.addSetting(
      new ModeSetting(
         "Move Fix",
         "Silent and Free steer your keys toward the camera direction; Targeted walks at the target on W; None moves exactly with the camera",
         "Silent",
         "Silent",
         "Targeted",
         "Free",
         "None"
      )
   );
   private final NumberSetting minCps = this.addSetting(new NumberSetting("Min CPS", "Lowest 1.8 clicks per second", 8.0, 4.0, 16.0, 0.5));
   private final NumberSetting maxCps = this.addSetting(new NumberSetting("Max CPS", "Highest 1.8 clicks per second", 11.0, 4.0, 16.0, 0.5));
   private final BooleanSetting autoJump = this.addSetting(new BooleanSetting("Auto Jump", "Jump to set up criticals", false));
   private final BooleanSetting smartAimVisibility = this.addSetting(
      new BooleanSetting("Smart Aim Visibility", "Move the aim point to the nearest visible part of the target", true) {
         @Override
         public String getDisplayName() {
            return "Smart Aim (Visibility)";
         }
      }
   );
   private final BooleanSetting focusTarget = this.addSetting(new BooleanSetting("Focus Target", "Keep the current target while it stays valid", true));
   private final ModeSetting sortMode = this.addSetting(
      new ModeSetting("Sort Mode", "Order for choosing a new target", "Distance", "Distance", "Health", "FOV", "Armor")
   );
   private final BooleanSetting deliberateMiss = this.addSetting(new BooleanSetting("Deliberate Miss", "Occasionally swing just past the target", false));
   private final NumberSetting missThreshold = this.addSetting(
      new NumberSetting("Miss Threshold", "Average hits between deliberate misses", 28.0, 10.0, 80.0, 1.0)
   );
   private final BooleanSetting fovCone = this.addSetting(new BooleanSetting("FOV Cone", "Show the attack range arc on the ground", true));
   private final NumberSetting indicatorWidth = this.addSetting(new NumberSetting("Indicator Width", "Thickness of FOV range lines", 3.5, 1.0, 6.0, 0.5));
   private final BooleanSetting visibleLines = this.addSetting(new BooleanSetting("Visible Lines", "Keep FOV lines visible over terrain and entities", false));
   private final BooleanSetting hitZone = this.addSetting(new BooleanSetting("Hit Zone", "Terrain positioning guide around the current target", true));
   private final NumberSetting zoneWidth = this.addSetting(new NumberSetting("Zone Width", "Ground boundary stroke width", 2.0, 1.0, 6.0, 0.5));
   private final NumberSetting zoneOpacity = this.addSetting(new NumberSetting("Zone Opacity", "Ground guide opacity", 0.65, 0.05, 1.0, 0.05));
   private final BooleanSetting zoneFill = this.addSetting(new BooleanSetting("Zone Fill", "Faint fill on supported collision surfaces", false));
   private final BooleanSetting zoneBloom = this.addSetting(new BooleanSetting("Zone Bloom", "Soft glow through the shared visual effects", true));
   private final BooleanSetting zoneMotion = this.addSetting(new BooleanSetting("Zone Motion", "Traveling highlights along the terrain boundary", true));
   private final TargetSelector targetSelector = new TargetSelector();
   private final AttackController attackController = new AttackController(this);
   private final SwingJitter swingJitter = new SwingJitter();
   private final PerlinNoise perlinNoise = new PerlinNoise();
   private final SlothRotation slothRotation = new SlothRotation();
   private final FunTimeRotation funTimeRotation = new FunTimeRotation();
   private final PolarRotation polarRotation = new PolarRotation();
   private final MatrixRotation matrixRotation = new MatrixRotation();
   private final LegitRotation z = new LegitRotation();
   private RotationEngine rotationEngine;
   private LivingEntity livingEntity;
   private LivingEntity livingEntity2;
   private float floatValue;
   private float floatValue2;
   private long longValue;
   private int intValue = Integer.MIN_VALUE;
   private double doubleValue = 1.0;
   private boolean flag2;
   private int intValue2;
   private boolean flag3;
   private String text = "Idle";
   private int intValue3;
   private int y = Integer.MIN_VALUE;

   public Aura() {
      super("Aura", "Automatically attacks nearby entities", Category.COMBAT, -1);
      aura = this;
      this.predictValue.visibleWhen(this.predict::getValue);
      this.moveFix.visibleWhen(() -> this.movementReference.is("Camera"));
      this.predictCriticals.visibleWhen(() -> !this.criticals.is("None"));
      this.randomizeTiming.visibleWhen(() -> !this.isCombatVersion());
      this.minCps.visibleWhen(this::isCombatVersion);
      this.maxCps.visibleWhen(this::isCombatVersion);
      this.missThreshold.visibleWhen(this.deliberateMiss::getValue);
      this.indicatorWidth.visibleWhen(this.fovCone::getValue);
      this.visibleLines.visibleWhen(this.fovCone::getValue);
      this.zoneWidth.visibleWhen(this.hitZone::getValue);
      this.zoneOpacity.visibleWhen(this.hitZone::getValue);
      this.zoneFill.visibleWhen(this.hitZone::getValue);
      this.zoneBloom.visibleWhen(this.hitZone::getValue);
      this.zoneMotion.visibleWhen(this.hitZone::getValue);
      this.rotation.onChanged(arg -> this.debug("Rotation engine: " + arg));
   }

   public static Aura getAura() {
      return aura;
   }

   @Override
   public String getDisplayName() {
      return "Kill Aura";
   }

   public boolean isActivation() {
      return this.activation.is("Hold");
   }

   @Override
   public ModeSetting keybindMode() {
      return this.activation;
   }

   @Override
   public void toggle() {
      if (this.isActivation() && mc != null && mc.inGameHud != null && mc.currentScreen == null) {
         this.setEnabled(true);
      } else {
         super.toggle();
      }
   }

   private boolean isKeyHeld() {
      if (!this.isActivation()) {
         return true;
      } else {
         int i = this.getKeyBind();
         if (KeybindNames.isBound(i) && mc.getWindow() != null) {
            return mc.currentScreen == null && mc.isWindowFocused() ? KeybindNames.isPressed(mc.getWindow().getHandle(), i) : false;
         } else {
            return false;
         }
      }
   }

   private static String normalizeAuraMode(String text5) {
      if (!"Balanced".equalsIgnoreCase(text5) && !"Balant".equalsIgnoreCase(text5)) {
         return "Legit".equalsIgnoreCase(text5) ? "Normal" : text5;
      } else {
         return "Blatant";
      }
   }

   private static String normalizeRotationMode(String text6) {
      if ("TEST".equalsIgnoreCase(text6)) {
         return "Legit";
      } else {
         return !"HolyWorld".equals(text6) && !"Neuro".equals(text6) && !"Smooth".equals(text6) ? text6 : "Sloth";
      }
   }

   @Override
   public boolean allowsScreenInteractions() {
      return !this.inInventory.getValue();
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.INTENT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
   }

   public List<Setting<?>> visualSettings() {
      return List.of(
         this.rotation,
         this.auraMode,
         this.movementReference,
         this.moveFix,
         this.aimPoint,
         this.predict,
         this.predictValue,
         this.smartAimVisibility,
         this.rotationEta
      );
   }

   public List<Setting<?>> renderSettings() {
      return List.of(
         this.combatVersion,
         this.attackRange,
         this.aimRange,
         this.reachBuffer,
         this.dynamicSafeReach,
         this.criticals,
         this.predictCriticals,
         this.sprintMode,
         this.autoJump,
         this.randomizeTiming,
         this.minCps,
         this.maxCps,
         this.entityRaycast,
         this.deliberateMiss,
         this.missThreshold
      );
   }

   public List<Setting<?>> targetSettings() {
      return List.of(this.x, this.mobs, this.animals, this.invisibles, this.nakedPlayers);
   }

   public List<Setting<?>> selectionSettings() {
      return List.of(this.fov, this.sortMode, this.focusTarget);
   }

   public List<Setting<?>> rotationSettings() {
      return List.of(this.throughWalls, this.wallBypass, this.shieldBreaker, this.shieldUnpress, this.raycast, this.tpsSync);
   }

   public List<Setting<?>> extraSettings() {
      return List.of(this.eating, this.breaking, this.placing, this.inInventory, this.inLava, this.inWeb, this.inWater);
   }

   public List<Setting<?>> timingSettings() {
      return List.of(
         this.fovCone, this.indicatorWidth, this.visibleLines, this.hitZone, this.zoneWidth, this.zoneOpacity, this.zoneFill, this.zoneBloom, this.zoneMotion
      );
   }

   @Override
   public void onEnable() {
      this.intValue3 = 3;
      this.y = Integer.MIN_VALUE;
      this.attackController.tick();
      this.targetSelector.reset();
      this.swingJitter.reset();
      AimPointTracker.reset();
      this.livingEntity = this.livingEntity2 = null;
      flag = false;
      this.floatValue = this.floatValue2 = 0.0F;
      this.longValue = 0L;
      this.intValue = Integer.MIN_VALUE;
      this.doubleValue = 1.0;
      this.resetClicks();
      this.text = "Idle";
      ClientLog.info(
         "Aura",
         "Movement: Reference="
            + this.movementReference.getValue()
            + "; Move Fix="
            + this.moveFix.getValue()
            + "; vanilla sprint eligibility; attacks wait for matching sprint reports"
      );
   }

   @Override
   public void onDisable() {
      this.livingEntity = this.livingEntity2 = null;
      flag = false;
      this.floatValue = this.floatValue2 = 0.0F;
      this.longValue = 0L;
      this.intValue = Integer.MIN_VALUE;
      this.doubleValue = 1.0;
      this.resetClicks();
      this.claimView();
      if (this.rotationEngine != null) {
         this.rotationEngine.reset();
      }

      this.rotationEngine = null;
      this.attackController.clearSprintReset(this.getPlayer());
      this.attackController.restoreSlot(mc);
      this.attackController.tick();
      this.targetSelector.reset();
      this.swingJitter.reset();
      AimPointTracker.reset();
      this.text = "Idle";
   }

   @Override
   public void onTick() {
      this.attackController.tickSwap(mc);
      if (this.isInGame()) {
         ClientPlayerEntity player2 = mc.player;
         if (!this.isKeyHeld()) {
            this.pause("Hold released");
         } else if (InteractionCoordinator.mayAct(this) && !player2.isSpectator() && player2.isAlive()) {
            if (this.intValue2 > 0) {
               this.intValue2--;
            }

            boolean flag4 = this.auraMode.is("Blatant");
            boolean flag5 = this.isPlacementBusy();
            int i2 = !flag5 && this.attackController.isReady(player2, this.isCombatVersion(), this.tpsSync.getValue(), this.randomizeTiming.getValue(), flag4)
               ? 1
               : 0;
            float f = this.attackController.chargeProgress(player2, this.isCombatVersion(), this.tpsSync.getValue(), this.randomizeTiming.getValue(), flag4);
            int i3 = !this.throughWalls.getValue() && !this.wallBypass.getValue() ? 0 : 1;
            TargetSelector.Filter filter2 = new TargetSelector.Filter(
               this.attackRange.getValue() + this.aimRange.getValue(),
               this.x.getValue(),
               this.mobs.getValue(),
               this.animals.getValue(),
               this.invisibles.getValue(),
               this.nakedPlayers.getValue(),
               this.focusTarget.getValue(),
               i3 != 0,
               this.sortMode.getValue(),
               this.fov.getValue()
            );
            this.livingEntity = this.targetSelector.select(filter2);
            RotationAngles rotationAngles = new RotationAngles(player2.getYaw(), player2.getPitch());
            if (this.livingEntity != this.livingEntity2) {
               if (this.rotationEngine != null) {
                  this.rotationEngine.targetChanged(this.livingEntity);
               }

               AimPointTracker.reset();
               if (this.livingEntity != null) {
                  this.longValue = System.currentTimeMillis();
                  this.attackController.reset();
                  this.debug("Target acquired: entity=" + this.livingEntity.getId());
               } else {
                  this.claimView();
                  this.debug("Target lost");
               }

               this.livingEntity2 = this.livingEntity;
            }

            if (this.livingEntity == null) {
               this.resetClicks();
               flag = false;
               this.attackController.clearSprintReset(player2);
               this.longValue = 0L;
               this.claimView();
               this.text = "No target";
            } else {
               RotationEngine rotationEngine2 = this.getRotationEngine();
               if (rotationEngine2 != this.rotationEngine) {
                  if (this.rotationEngine != null) {
                     this.rotationEngine.reset();
                  }

                  this.rotationEngine = rotationEngine2;
               }

               Box box2 = this.livingEntity.getBoundingBox();
               double d2 = this.targetSpeed(this.livingEntity);
               double d7;
               int i4 = ((d7 = PlayerRaycast.distanceToBox(player2, box2) - d2) == 0.0 ? 0 : (d7 < 0.0 ? -1 : 1)) <= 0 ? 1 : 0;
               float f2 = 1.25F;
               if (i4 != 0) {
                  RotationAngles rotationAngles2 = RotationMath.anglesTo(AimPointTracker.nearestPoint(box2));
                  f2 = Math.max(f2, this.rotationEngine.ticksToReach(rotationAngles, rotationAngles2) + 0.35F);
                  f2 = Math.max(f2, flag4 ? 1.0F : 4.5F);
               }

               int i9 = !flag5 && i4 != 0 && (i2 != 0 || f <= f2) ? 1 : 0;
               int i5 = i4 != 0 && this.longValue > 0L && System.currentTimeMillis() - this.longValue < (flag4 ? 150L : 500L) ? 1 : 0;
               int i6 = i4 != 0 && (flag4 || i9 != 0 || i5 != 0) ? 1 : 0;
               Vec3d vec = this.aimPointFor(this.livingEntity, i6 != 0);
               RotationAngles rotationAngles3 = RotationMath.anglesTo(vec);
               boolean i10 = PlayerRaycast.distanceToBox(player2, box2) <= d2 && (flag4 || i9 != 0);
               int i7 = i10 && (i2 != 0 || f <= (flag4 ? 0.5F : 1.15F)) ? 1 : 0;
               boolean flag6 = this.stopUsingItem(i7 != 0);
               int i8 = this.rotationEngine == this.z ? 1 : 0;
               if (this.longValue > 0L && !i10 && i8 == 0) {
                  long l = System.currentTimeMillis() - this.longValue;
                  long l2 = flag4 ? 0L : 120L;
                  float f3 = MathHelper.clamp((float)l / (float)l2, 0.0F, 1.0F);
                  if (f3 < 1.0F) {
                     rotationAngles3 = new RotationAngles(rotationAngles.yaw + RotationMath.quantize(rotationAngles.yaw, rotationAngles3.yaw) * f3, rotationAngles.pitch + (rotationAngles3.pitch - rotationAngles.pitch) * f3);
                  }
               }

               RotationAngles rotationAngles4 = serverRotation(player2);
               boolean flag7 = PlayerRaycast.canHit(
                  player2, box2.expand(this.livingEntity.getTargetingMargin()), rotationAngles4.yaw, rotationAngles4.pitch, this.attackRange.getValue() + 1.0, i3 != 0
               );
               RotationAngles rotationAngles6 = this.rotationEngine.rotate(rotationAngles, rotationAngles3, this.livingEntity, i10, flag7);
               if (flag4 && i8 == 0) {
                  this.floatValue += 0.015F;
                  double d3 = this.perlinNoise.sample(this.floatValue, 0.0, 0.0);
                  double d4 = this.perlinNoise.sample(0.0, this.floatValue, 0.0);
                  float f4 = i10 ? 0.15F : 1.0F;
                  rotationAngles6.yaw += (float)(d3 * 0.12F * f4);
                  rotationAngles6.pitch = MathHelper.clamp(rotationAngles6.pitch + (float)(d4 * 0.08F * f4), -90.0F, 90.0F);
               }

               if (this.deliberateMiss.getValue()) {
                  this.swingJitter.setInterval(this.missThreshold.getValue().intValue());
                  this.swingJitter.maybeSwing();
                  if (this.swingJitter.isActive()) {
                     rotationAngles6 = this.swingJitter.apply(rotationAngles6);
                  }
               } else {
                  this.swingJitter.reset();
               }

               if (this.rotationEngine == this.z) {
                  rotationAngles6 = this.z.filter(rotationAngles, rotationAngles6);
               } else {
                  rotationAngles6 = RotationMath.snapToGrid(rotationAngles, rotationAngles6);
               }

               this.applyRotation(rotationAngles6);
               if (!flag6 && !flag5 && (!this.deliberateMiss.getValue() || !this.swingJitter.isActive())) {
                  boolean flag8 = PlayerRaycast.canHit(player2, box2.expand(this.livingEntity.getTargetingMargin()), rotationAngles6.yaw, rotationAngles6.pitch, d2, i3 != 0);
                  RotationAngles rotationAngles5 = !flag4 && !flag8 ? rotationAngles4 : rotationAngles6;
                  LivingEntity living2 = this.livingEntity;
                  Box box3 = box2;
                  double d5 = d2;
                  byte b = 1;
                  if (this.entityRaycast.getValue()) {
                     EntityHitResult entityHitResult = PlayerRaycast.raycastEntity(player2, rotationAngles5.yaw, rotationAngles5.pitch, d2, i3 != 0);
                     b = 0;
                     if (entityHitResult != null && entityHitResult.getEntity() instanceof LivingEntity living && this.targetSelector.isValid(living, filter2)) {
                        double d6 = this.targetSpeed(living);
                        Box box4 = living.getBoundingBox();
                        if (PlayerRaycast.distanceToBox(player2, box4) <= d6) {
                           living2 = living;
                           box3 = box4;
                           d5 = d6;
                           b = 1;
                        }
                     }
                  }

                  LivingEntity living3 = living2;
                  Runnable task = this.wallBypass.getValue() ? () -> lookAtTarget(living3) : null;
                  boolean flag9 = this.attackController
                     .attack(
                        player2,
                        new AttackController.Decision(
                           living2,
                           box3,
                           rotationAngles5.yaw,
                           rotationAngles5.pitch,
                           d5,
                           i3 != 0,
                           this.getCritMode(),
                           this.getSprintReset(),
                           this.shieldBreaker.getValue(),
                           this.eating.getValue(),
                           this.raycast.getValue() && i3 == 0,
                           b != 0,
                           this.autoJump.getValue(),
                           this.predictCriticals.getValue(),
                           task,
                           this.isCombatVersion(),
                           this.tpsSync.getValue(),
                           this.randomizeTiming.getValue(),
                           flag4,
                           this.minCps.getValue().floatValue(),
                           this.maxCps.getValue().floatValue()
                        )
                     );
                  this.releaseClicks();
                  if (flag9) {
                     this.debug("Attack executed: entity=" + living2.getId());
                     if (this.deliberateMiss.getValue()) {
                        this.swingJitter.tick();
                     }
                  }
               } else if (flag5) {
                  this.attackController.clearSprintReset(player2);
               }

               this.text = i4 != 0 ? (i2 != 0 ? "Attacking" : "Charging") : "Tracking";
            }
         } else {
            this.pause("Interaction unavailable");
         }
      }
   }

   private void pause(String text7) {
      if (this.livingEntity != null || this.livingEntity2 != null) {
         this.debug("Paused: " + text7);
      }

      this.livingEntity = this.livingEntity2 = null;
      flag = false;
      this.attackController.clearSprintReset(this.getPlayer());
      this.resetClicks();
      this.claimView();
      this.text = text7;
   }

   private double targetSpeed(LivingEntity living4) {
      double d8 = Math.max(0.0, this.attackRange.getValue() - this.reachBuffer.getValue());
      if (this.dynamicSafeReach.getValue() && mc.player != null && living4 != null) {
         Box box5 = living4.getBoundingBox();
         double d9 = (box5.minX + box5.maxX) * 0.5 - mc.player.getX();
         double d10 = (box5.minZ + box5.maxZ) * 0.5 - mc.player.getZ();
         double d11 = d9 * d9 + d10 * d10;
         if (d11 <= 1.0E-6) {
            return d8;
         } else {
            double d12 = 1.0 / Math.sqrt(d11);
            d9 *= d12;
            d10 *= d12;
            Vec3d vec2 = mc.player.getVelocity();
            Vec3d vec3 = living4.getVelocity();
            double d13 = Math.abs((vec3.x - vec2.x) * d9 + (vec3.z - vec2.z) * d10);
            boolean flag10 = this.auraMode.is("Blatant");
            double d14 = d13 * this.latencyMs() * (flag10 ? 0.15 : 0.4);
            double d15 = MathHelper.clamp(d14, 0.0, flag10 ? 0.08 : 0.25);
            return Math.max(0.0, d8 - d15);
         }
      } else {
         return d8;
      }
   }

   private double latencyMs() {
      int i11 = mc.player.age;
      if (this.intValue == Integer.MIN_VALUE || i11 < this.intValue || i11 - this.intValue >= 20) {
         double d16 = 1.0;
         if (mc.getNetworkHandler() != null) {
            PlayerListEntry playerListEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (playerListEntry != null) {
               d16 = playerListEntry.getLatency() / 50.0F;
            }
         }

         this.doubleValue = MathHelper.clamp(d16, 0.5, 3.0);
         this.intValue = i11;
      }

      return this.doubleValue;
   }

   private Vec3d aimPointFor(LivingEntity living5, boolean flag11) {
      double d17 = this.attackRange.getValue() + this.aimRange.getValue();
      int i12 = this.rotationEngine == this.z ? 1 : 0;
      int i13 = this.rotationEngine == this.z && this.predict.getValue() && !flag11 ? 1 : 0;
      Vec3d vec4 = i13 != 0
         ? AimPoints.predict(living5, this.tickScale())
         : (this.predict.getValue() && !flag11 && i12 == 0 ? AimPoints.predict(living5, this.serverTickScale()) : living5.getEntityPos());
      Box box6 = living5.getBoundingBox().offset(vec4.x - living5.getX(), vec4.y - living5.getY(), vec4.z - living5.getZ());
      Vec3d vec5;
      if (i12 == 0
         && !this.aimPoint.is("Center")
         && (!this.auraMode.is("Normal") || this.aimPoint.is("Head") || this.aimPoint.is("Body") || this.aimPoint.is("Multipoint"))) {
         if (this.aimPoint.is("Multipoint")) {
            vec5 = AimPointTracker.aimPoint(living5, box6, d17);
         } else if (this.aimPoint.is("Head")) {
            vec5 = new Vec3d(box6.getCenter().x, box6.minY + box6.getLengthY() * 0.78F, box6.getCenter().z);
         } else if (this.aimPoint.is("Body")) {
            vec5 = new Vec3d(box6.getCenter().x, box6.minY + box6.getLengthY() * 0.55F, box6.getCenter().z);
         } else {
            vec5 = AimPointTracker.nearestPoint(box6);
         }
      } else {
         vec5 = new Vec3d(box6.getCenter().x, box6.minY + box6.getLengthY() * 0.6F, box6.getCenter().z);
      }

      if (flag11 && i12 != 0) {
         vec5 = predictedPoint(living5, box6, vec5);
      }

      int i14 = flag11 || !this.auraMode.is("Normal") && i12 == 0 || i12 != 0 && i12 == 0 || i12 != 0 && isMoving(living5) ? 0 : 1;
      if (i14 != 0) {
         float f5 = i12 != 0 ? 0.032F : 0.012F;
         double d18 = living5.getWidth() * (i12 != 0 ? 0.24F : 0.15F);
         double d19 = living5.getHeight() * (i12 != 0 ? 0.16F : 0.12F);
         this.floatValue2 += f5;
         double d20 = this.perlinNoise.sample(this.floatValue2, 120.0, 0.0) * d18;
         double d21 = this.perlinNoise.sample(0.0, this.floatValue2, 240.0) * d19;
         double d22 = this.perlinNoise.sample(0.0, 120.0, this.floatValue2) * d18;
         vec5 = clampToBox(vec5.add(d20, d21, d22), box6);
      }

      if (this.smartAimVisibility.getValue() && !this.throughWalls.getValue() && !this.wallBypass.getValue()) {
         vec5 = AimPointTracker.pointFor(box6, vec5, d17);
      }

      return vec5;
   }

   private double serverTickScale() {
      double d23 = 1.0;
      if (this.tpsSync.getValue()) {
         float f6 = TickRateMonitor.averageTps();
         if (Float.isFinite(f6) && f6 > 0.0F) {
            d23 = 20.0F / MathHelper.clamp(f6, 10.0F, 20.0F);
         }
      }

      return MathHelper.clamp(this.predictValue.getValue() * d23, 0.0, 4.0);
   }

   private double tickScale() {
      return MathHelper.clamp(Math.max(1.0, this.serverTickScale()) + 1.0, 1.0, 3.0);
   }

   private static Vec3d predictedPoint(LivingEntity living6, Box box7, Vec3d vec6) {
      ClientPlayerEntity player3 = MinecraftClient.getInstance().player;
      if (player3 != null && living6 != null && box7 != null) {
         Vec3d vec7 = living6.getVelocity();
         Vec3d vec8 = player3.getVelocity();
         double d24 = (living6.getX() - living6.lastX) * 0.7F + vec7.x * 0.3F - vec8.x;
         double d25 = (living6.getY() - living6.lastY) * 0.7F + vec7.y * 0.3F - vec8.y;
         double d26 = (living6.getZ() - living6.lastZ) * 0.7F + vec7.z * 0.3F - vec8.z;
         double d27 = Math.min(0.08F, box7.getLengthX() * 0.25);
         double d28 = Math.min(0.08F, box7.getLengthZ() * 0.25);
         double d29 = Math.min(0.12F, box7.getLengthY() * 0.12F);
         double d30 = box7.getLengthX() * 0.22F;
         double d31 = box7.getLengthZ() * 0.22F;
         double d32 = box7.getLengthY() * 0.1F;
         Vec3d vec9 = box7.getCenter();
         return new Vec3d(
            MathHelper.clamp(vec9.x + MathHelper.clamp(d24 * 0.65F, -d30, d30), box7.minX + d27, box7.maxX - d27),
            MathHelper.clamp(vec9.y + MathHelper.clamp(d25 * 0.45F, -d32, d32), box7.minY + d29, box7.maxY - d29),
            MathHelper.clamp(vec9.z + MathHelper.clamp(d26 * 0.65F, -d31, d31), box7.minZ + d28, box7.maxZ - d28)
         );
      } else {
         return vec6;
      }
   }

   private static boolean isMoving(LivingEntity living7) {
      ClientPlayerEntity player4 = MinecraftClient.getInstance().player;
      if (living7 != null && player4 != null) {
         Vec3d vec10 = living7.getVelocity();
         Vec3d vec11 = player4.getVelocity();
         double d33 = (living7.getX() - living7.lastX) * 0.7F + vec10.x * 0.3F - vec11.x;
         double d34 = (living7.getZ() - living7.lastZ) * 0.7F + vec10.z * 0.3F - vec11.z;
         return d33 * d33 + d34 * d34 >= 0.0025F;
      } else {
         return false;
      }
   }

   private static Vec3d clampToBox(Vec3d vec12, Box box8) {
      double d35 = 0.001F;
      return new Vec3d(
         MathHelper.clamp(vec12.x, box8.minX + d35, box8.maxX - d35),
         MathHelper.clamp(vec12.y, box8.minY + d35, box8.maxY - d35),
         MathHelper.clamp(vec12.z, box8.minZ + d35, box8.maxZ - d35)
      );
   }

   private RotationEngine getRotationEngine() {
      String text8 = this.rotation.getValue();

      return (RotationEngine)(switch (text8) {
         case "FunTime" -> this.funTimeRotation;
         case "Polar" -> this.polarRotation;
         case "Matrix" -> this.matrixRotation;
         case "Legit" -> this.z;
         default -> this.slothRotation;
      });
   }

   private AttackController.CritMode getCritMode() {
      String text9 = this.criticals.getValue();

      return switch (text9) {
         case "Always" -> AttackController.CritMode.ALWAYS;
         case "None" -> AttackController.CritMode.NONE;
         default -> AttackController.CritMode.ADAPTIVE;
      };
   }

   private AttackController.SprintReset getSprintReset() {
      String text10 = this.sprintMode.getValue();

      return switch (text10) {
         case "Keep Sprint" -> AttackController.SprintReset.KEEP;
         case "None" -> AttackController.SprintReset.NONE;
         default -> AttackController.SprintReset.LEGIT;
      };
   }

   private boolean isCombatVersion() {
      return this.combatVersion.is("1.8");
   }

   private boolean isPlacementBusy() {
      if (mc.player != null && mc.world != null) {
         AutoTrap autoTrap = AutoTrap.getAutoTrap();
         AutoWeb autoWeb = LarpClient.getInstance().getModuleManager().get(AutoWeb.class);
         if (autoTrap != null && autoTrap.isRuntimeActive() && BlockPlacementController.isContextValid(autoTrap)) {
            return true;
         } else if (autoWeb != null && autoWeb.isRuntimeActive() && BlockPlacementController.isContextValid(autoWeb)) {
            return true;
         } else {
            AutoAnchor autoAnchor = AutoAnchor.getAutoAnchor();
            if (autoAnchor != null && autoAnchor.isRuntimeActive() && BlockPlacementController.isContextValid(autoAnchor)) {
               return true;
            } else if (this.eating.getValue() && PlayerRaycast.isBlocking()) {
               return true;
            } else if (this.breaking.getValue() && this.isMining()) {
               return true;
            } else if (this.placing.getValue() && this.isUsingItem()) {
               return true;
            } else if (this.inInventory.getValue() && mc.currentScreen != null) {
               return true;
            } else if (this.inLava.getValue() && mc.player.isInLava()) {
               return true;
            } else {
               return this.inWeb.getValue() && PlayerRaycast.isUnderCobweb()
                  ? true
                  : this.inWater.getValue() && (mc.player.isTouchingWater() || mc.player.isSubmergedInWater());
            }
         }
      } else {
         return true;
      }
   }

   private boolean isMining() {
      return mc.interactionManager != null && mc.interactionManager.isBreakingBlock()
         ? true
         : mc.options != null && mc.options.attackKey.isPressed() && mc.crosshairTarget != null && mc.crosshairTarget.getType() == Type.BLOCK;
   }

   private boolean isUsingItem() {
      return mc.options != null && mc.options.useKey.isPressed()
         ? mc.player.getMainHandStack().getItem() instanceof BlockItem || mc.player.getOffHandStack().getItem() instanceof BlockItem
         : false;
   }

   private boolean stopUsingItem(boolean flag12) {
      if (!this.shieldUnpress.getValue() || !flag12) {
         this.resetClicks();
         return false;
      } else if (this.flag2) {
         return false;
      } else if (!mc.player.isUsingItem() || !(mc.player.getActiveItem().getItem() instanceof ShieldItem)) {
         return false;
      } else if (mc.interactionManager == null) {
         return false;
      } else {
         if (mc.options != null) {
            mc.options.useKey.setPressed(false);
            this.flag3 = true;
         }

         mc.interactionManager.stopUsingItem(mc.player);
         this.flag2 = true;
         return true;
      }
   }

   private void releaseClicks() {
      if (this.flag2) {
         this.intValue2 = 1;
      }

      this.flag2 = false;
      this.syncAttackKey();
   }

   private void resetClicks() {
      this.flag2 = false;
      this.intValue2 = 0;
      this.syncAttackKey();
   }

   private void syncAttackKey() {
      if (this.flag3 && mc.options != null) {
         int i15 = this.attackButton();
         int i16;
         if (i15 >= 0 && mc.getWindow() != null) {
            i16 = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), i15) == 1 ? 1 : 0;
         } else {
            i16 = mc.options.useKey.isPressed() ? 1 : 0;
         }

         mc.options.useKey.setPressed(i16 != 0);
         this.flag3 = false;
      } else {
         this.flag3 = false;
      }
   }

   private int attackButton() {
      if (mc.options == null) {
         return -1;
      } else {
         for (int i17 = 0; i17 <= 7; i17++) {
            if (mc.options.useKey.matchesMouse(new Click(0.0, 0.0, new MouseInput(i17, 0)))) {
               return i17;
            }
         }

         return -1;
      }
   }

   private static void lookAtTarget(LivingEntity living8) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.player != null && client2.world != null && living8 != null) {
         Vec3d vec13 = client2.player.getEyePos();
         Vec3d vec14 = living8.getEyePos().subtract(vec13);
         double d36 = vec14.length();
         if (!(d36 < 0.01)) {
            Vec3d vec15 = vec14.normalize();

            for (double d37 = 0.5; d37 < d36; d37 += 0.5) {
               Vec3d vec16 = vec13.add(vec15.multiply(d37));
               BlockPos pos2 = new BlockPos((int)Math.floor(vec16.x), (int)Math.floor(vec16.y), (int)Math.floor(vec16.z));
               if (!client2.world.isAir(pos2)) {
                  client2.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.START_DESTROY_BLOCK, pos2, Direction.UP));
                  client2.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.ABORT_DESTROY_BLOCK, pos2, Direction.UP));
               }
            }
         }
      }
   }

   private void applyRotation(RotationAngles rotationAngles7) {
      if (mc.currentScreen == null && !InputUtil.isModuleActive("Freelook") && !InputUtil.isModuleActive("Freecam")) {
         ViewController.acquire(ViewController.Owner.AURA);
      }

      RotationArbiter.request(this, RotationArbiter.Owner.AURA, rotationAngles7.yaw, rotationAngles7.pitch, 1.0);
   }

   private void claimView() {
      ViewController.tick(ViewController.Owner.AURA);
   }

   private static RotationAngles serverRotation(ClientPlayerEntity player5) {
      ClientPlayerEntityAccessor clientPlayerEntityAccessor = (ClientPlayerEntityAccessor)player5;
      return new RotationAngles(clientPlayerEntityAccessor.larpYRotLast(), clientPlayerEntityAccessor.larpXRotLast());
   }

   public boolean isActive() {
      return this.isEnabled() ? this.isRuntimeActive() && this.livingEntity != null && InteractionCoordinator.isInteractionAllowed(this) : false;
   }

   public boolean usesMoveFix() {
      return this.isEnabled()
         ? this.isActive() && this.movementReference.is("Camera") && this.moveFix.is("None") && ViewController.getOwner() == ViewController.Owner.AURA
         : false;
   }

   public static PlayerInput applySprint(ClientPlayerEntity player6, PlayerInput playerInput2) {
      if (aura != null && aura.isEnabled()) {
         Aura aura2 = aura;
         if (aura2 != null && aura2.isRuntimeActive() && aura2.livingEntity != null && player6 != null) {
            float f7 = playerInput2.forward() == playerInput2.backward() ? 0.0F : (playerInput2.forward() ? 1.0F : -1.0F);
            byte b2 = (byte)(playerInput2.sprint() ? 1 : 0);
            if (aura2.attackController.isSprintResetDone(player6)) {
               b2 = 0;
            } else if (aura2.sprintMode.is("Keep Sprint")
               && f7 > 0.0F
               && !playerInput2.sneak()
               && !player6.horizontalCollision
               && !player6.isTouchingWater()
               && !player6.isSubmergedInWater()) {
               b2 = 1;
            } else if (aura2.sprintMode.is("Legit")
               && (playerInput2.sprint() || getMc().options != null && getMc().options.sprintKey.isPressed())
               && f7 > 0.0F
               && !playerInput2.sneak()
               && !player6.horizontalCollision) {
               b2 = 1;
            }

            PlayerInput playerInput3 = new PlayerInput(playerInput2.forward(), playerInput2.backward(), playerInput2.left(), playerInput2.right(), playerInput2.jump(), playerInput2.sneak(), b2 != 0);
            if (ViewController.getOwner() == ViewController.Owner.AURA) {
               double d38 = aura2.livingEntity.getX() - player6.getX();
               double d39 = aura2.livingEntity.getZ() - player6.getZ();
               double d40 = MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(d39, d38)) - 90.0);
               playerInput3 = aura2.fixMovement(player6.input, playerInput3, player6.getYaw(), aura2.movementReference.is("Camera") ? cameraYaw() : player6.getYaw(), d40);
            }

            return playerInput3;
         } else {
            return playerInput2;
         }
      } else {
         return playerInput2;
      }
   }

   public PlayerInput fixMovement(Input input2, PlayerInput playerInput4, float f8, float f9, double d41) {
      if (!this.isEnabled()) {
         return playerInput4;
      } else if (!this.movementReference.is("Target") && !this.moveFix.is("None")) {
         float f10 = playerInput4.forward() == playerInput4.backward() ? 0.0F : (playerInput4.forward() ? 1.0F : -1.0F);
         float f11 = playerInput4.left() == playerInput4.right() ? 0.0F : (playerInput4.left() ? 1.0F : -1.0F);
         if (f10 == 0.0F && f11 == 0.0F) {
            return playerInput4;
         } else {
            double d42 = this.moveFix.is("Targeted") && f10 > 0.0F && f11 == 0.0F
               ? d41
               : MathHelper.wrapDegrees(Math.toDegrees(yawDifference(f9, f10, f11)));
            float[] fs = sinCos(d42, f8);
            input2.movementVector = new Vec2f(fs[1], fs[0]).normalize();
            return new PlayerInput(fs[0] > 0.0F, fs[0] < 0.0F, fs[1] > 0.0F, fs[1] < 0.0F, playerInput4.jump(), playerInput4.sneak(), playerInput4.sprint());
         }
      } else {
         return playerInput4;
      }
   }

   public static double yawDifference(float f12, float f13, float f14) {
      if (f13 < 0.0F) {
         f12 += 180.0F;
      }

      float f15 = 1.0F;
      if (f13 < 0.0F) {
         f15 = -0.5F;
      }

      if (f13 > 0.0F) {
         f15 = 0.5F;
      }

      if (f14 > 0.0F) {
         f12 -= 90.0F * f15;
      }

      if (f14 < 0.0F) {
         f12 += 90.0F * f15;
      }

      return Math.toRadians(f12);
   }

   public static float[] sinCos(double d43, float f16) {
      double d44 = MathHelper.wrapDegrees(d43 - f16);
      if (d44 >= -22.5 && d44 <= 22.5) {
         return new float[]{1.0F, 0.0F};
      } else if (d44 > 22.5 && d44 <= 67.5) {
         return new float[]{1.0F, -1.0F};
      } else if (d44 > 67.5 && d44 <= 112.5) {
         return new float[]{0.0F, -1.0F};
      } else if (d44 > 112.5 && d44 <= 157.5) {
         return new float[]{-1.0F, -1.0F};
      } else if (d44 > 157.5 || d44 <= -157.5) {
         return new float[]{-1.0F, 0.0F};
      } else if (d44 < -22.5 && d44 >= -67.5) {
         return new float[]{1.0F, 1.0F};
      } else {
         return d44 < -67.5 && d44 >= -112.5 ? new float[]{0.0F, 1.0F} : new float[]{-1.0F, 1.0F};
      }
   }

   public static boolean isActiveStatic() {
      if (aura != null && aura.isEnabled()) {
         Aura aura3 = aura;
         return aura3 != null && aura3.isRuntimeActive() && aura3.shieldUnpress.getValue() && player() != null && (aura3.flag2 || aura3.intValue2 > 0);
      } else {
         return false;
      }
   }

   public float strafeYaw(float f17, float f18) {
      if (this.isEnabled()) {
         if (!this.isActive()) {
            return f17;
         } else if (this.isMovingAway()) {
            float f19 = MathHelper.wrapDegrees(cameraYaw() - f17);
            return Math.abs(f19) > 0.5F ? f17 + f19 * 0.45F : cameraYaw();
         } else {
            boolean flag13 = this.auraMode.is("Normal");
            return angleLerp(f17, f18, flag13 ? 35.0F : 50.0F, flag13 ? 0.25F : 0.3F);
         }
      } else {
         return f17;
      }
   }

   public static float angleLerp(float f20, float f21, float f22, float f23) {
      float f24 = MathHelper.wrapDegrees(f21 - f20);
      if (Math.abs(f24) <= f22) {
         return f20;
      } else {
         float f25 = f24 < 0.0F ? f21 + f22 : f21 - f22;
         return f20 + MathHelper.wrapDegrees(f25 - f20) * f23;
      }
   }

   private boolean isMovingAway() {
      ClientPlayerEntity player7 = player();
      if (this.movementReference.is("Camera") && this.moveFix.is("Targeted") && player7 != null && player7.input != null && this.livingEntity != null) {
         Vec2f vec2f = player7.input.getMovementInput();
         if (!(vec2f.y <= 0.0F) && !(Math.abs(vec2f.x) > 0.05F)) {
            float f26 = MathHelper.wrapDegrees(
               (float)Math.toDegrees(Math.atan2(this.livingEntity.getZ() - player7.getZ(), this.livingEntity.getX() - player7.getX())) - 90.0F
            );
            return Math.abs(MathHelper.wrapDegrees(f26 - cameraYaw())) <= 15.0F;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static ClientPlayerEntity player() {
      return getMc().player;
   }

   public static boolean isRunning() {
      if (aura != null && aura.isEnabled()) {
         Aura aura4 = aura;
         return aura4 != null && aura4.isRuntimeActive() && flag;
      } else {
         return false;
      }
   }

   public static float cameraYaw() {
      MinecraftClient client3 = MinecraftClient.getInstance();
      return isAuraOwner()
         ? ViewController.mirrored(ViewController.getYawOffset(), ViewController.getY(), client3.options.getPerspective().isFrontView())[0]
         : client3.player.getYaw();
   }

   private static boolean isAuraOwner() {
      ViewController.Owner owner = ViewController.getOwner();
      return owner == ViewController.Owner.AURA || owner == ViewController.Owner.MACE;
   }

   public static float cameraPitch() {
      MinecraftClient client4 = MinecraftClient.getInstance();
      return isAuraOwner()
         ? ViewController.mirrored(ViewController.getYawOffset(), ViewController.getY(), client4.options.getPerspective().isFrontView())[1]
         : client4.player.getPitch();
   }

   public static Vec3d cameraDirection() {
      return RotationMath.directionOf(cameraYaw(), cameraPitch());
   }

   public LivingEntity getLivingEntity() {
      if (this.isEnabled()) {
         return this.isRuntimeActive() ? this.livingEntity : null;
      } else {
         return null;
      }
   }

   public double getFov() {
      return this.fov.getValue();
   }

   public double effectiveReach() {
      return InteractionCoordinator.effectiveRange(this.attackReach());
   }

   private double attackReach() {
      return Math.max(0.0, this.attackRange.getValue() - this.reachBuffer.getValue());
   }

   public boolean isActivationHeld() {
      return this.isEnabled() ? this.isOperational() && this.isInGame() && mc.currentScreen == null && this.fovCone.getValue() && this.isKeyHeld() : false;
   }

   public float getIndicatorWidth() {
      return this.indicatorWidth.getValue().floatValue();
   }

   public boolean isVisibleLines() {
      return this.visibleLines.getValue();
   }

   public boolean canAttackNow() {
      return this.isEnabled()
         ? this.isRuntimeActive() && this.livingEntity != null && this.hitZone.getValue() && InteractionCoordinator.canAct() && this.isKeyHeld()
         : false;
   }

   public float getZoneWidth() {
      return this.zoneWidth.getValue().floatValue();
   }

   public double getZoneOpacity() {
      return this.zoneOpacity.getValue();
   }

   public boolean isZoneFill() {
      return this.zoneFill.getValue();
   }

   public boolean isZoneBloom() {
      return this.zoneBloom.getValue();
   }

   public boolean isZoneMotion() {
      return this.zoneMotion.getValue();
   }

   public String rayStatus() {
      if (this.livingEntity != null && mc.player != null) {
         String text11 = InteractionCoordinator.blockReason(this.livingEntity, this.attackReach(), mc.player.getRotationVector());
         return "range".equals(text11) ? "Outside reach" : (text11 == null ? "Valid attack ray" : "Inside reach: " + text11);
      } else {
         return "No lock";
      }
   }

   @Override
   public String getStatus() {
      return this.text;
   }

   private void debug(String text12) {
      ClientLog.debug("Aura", text12);
   }

   public static void applyMovementFix(ClientPlayerEntity player8, String text13) {
      Aura aura5 = aura;
      if (aura5 != null && aura5.isRuntimeActive() && aura5.livingEntity != null && player8 != null) {
         if (text13.equals("jump-before")) {
            if (aura5.intValue3 <= 0) {
               return;
            }

            aura5.intValue3--;
            aura5.y = player8.age + 16;
         }

         if (player8.age <= aura5.y) {
            PlayerInput playerInput5 = player8.input.playerInput;
            Vec2f vec2f2 = player8.input.getMovementInput();
            Vec3d vec17 = player8.getVelocity();
            RotationAngles rotationAngles8 = serverRotation(player8);
            GameOptions gameOptions = getMc().options;
            PlayerInput playerInput6 = new PlayerInput(
               gameOptions.forwardKey.isPressed(),
               gameOptions.backKey.isPressed(),
               gameOptions.leftKey.isPressed(),
               gameOptions.rightKey.isPressed(),
               gameOptions.jumpKey.isPressed(),
               gameOptions.sneakKey.isPressed(),
               gameOptions.sprintKey.isPressed()
            );
            ClientLog.info(
               "AuraMovement",
               String.format(
                  Locale.ROOT,
                  "%s tick=%d mode=%s/%s/%s reference=%s target=%d ground=%s sprint=%s sprintReportMatches=%s reset=%s yaw=%.4f sentYaw=%.4f keys=%s physical=%s input=(%.5f,%.5f) pos=(%.6f,%.6f,%.6f) velocity=(%.6f,%.6f,%.6f) fall=%.5f orbit=%s",
                  text13,
                  player8.age,
                  aura5.rotation.getValue(),
                  aura5.moveFix.getValue(),
                  aura5.sprintMode.getValue(),
                  aura5.movementReference.getValue(),
                  aura5.livingEntity.getId(),
                  player8.isOnGround(),
                  player8.isSprinting(),
                  CriticalHitState.isGroundStateSynced(player8.isSprinting()),
                  flag,
                  player8.getYaw(),
                  rotationAngles8.yaw,
                  playerInput5,
                  playerInput6,
                  vec2f2.x,
                  vec2f2.y,
                  player8.getX(),
                  player8.getY(),
                  player8.getZ(),
                  vec17.x,
                  vec17.y,
                  vec17.z,
                  player8.fallDistance,
                  TargetStrafe.isOrbiting()
               )
            );
         }
      }
   }

   public static PlayerInput stripSprint(PlayerInput playerInput7) {
      return CombatState.withoutMovement(playerInput7);
   }
}
