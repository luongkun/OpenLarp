package com.larpclient.module;

import com.larpclient.AimAssistMath;
import com.larpclient.AimSmoothing;
import com.larpclient.ClientLog;
import com.larpclient.LarpClient;
import com.larpclient.RotationArbiter;
import com.larpclient.ViewController;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class AimAssist extends Module {
   private static AimAssist aimAssist;
   private final NumberSetting anubisRange = this.addSetting(
      new NumberSetting("Anubis Range", "Maximum eye-to-hitbox acquisition distance", 4.0, 3.0, 6.0, 0.1) {
         @Override
         public String getDisplayName() {
            return "Range";
         }
      }
   );
   private final NumberSetting anubisFov = this.addSetting(
      new NumberSetting("Anubis FOV", "Total acquisition width around the crosshair", 60.0, 10.0, 180.0, 5.0) {
         @Override
         public String getDisplayName() {
            return "FOV";
         }
      }
   );
   private final NumberSetting anubisSpeed = this.addSetting(
      new NumberSetting("Anubis Speed", "Maximum correction in degrees per second, varied slightly for each target", 60.0, 10.0, 180.0, 5.0) {
         @Override
         public String getDisplayName() {
            return "Speed";
         }
      }
   );
   private final BooleanSetting anubisWeaponsOnly = this.addSetting(
      new BooleanSetting("Anubis Weapons Only", "Require a sword, axe, spear, mace or trident", true) {
         @Override
         public String getDisplayName() {
            return "Weapons Only";
         }
      }
   );
   private final BooleanSetting anubisVertical = this.addSetting(new BooleanSetting("Anubis Vertical", "Also ease pitch toward the target's core", true) {
      @Override
      public String getDisplayName() {
         return "Vertical";
      }
   });
   private final AimAssistMath.Tracker z = new AimAssistMath.Tracker();
   private PlayerEntity playerEntity;
   private PlayerEntity playerEntity2;
   private long longValue;
   private long longValue2;
   private double doubleValue = 1.0;
   private ClientPlayerEntity clientPlayerEntity;
   private Object lock;
   private String text = "Waiting for input";

   public AimAssist() {
      super("Aim Assist", "Smooth visible aim correction while you actively aim", Category.COMBAT, -1);
      aimAssist = this;

      for (Setting setting : this.getSettings()) {
         setting.onChanged(arg -> this.resetWith("Settings changed"));
      }

      this.addRetiredSettings();
   }

   private void addRetiredSettings() {
      for (Setting setting2 : List.of(
         new BooleanSetting("Require Attack", "Retired profile value", true),
         new BooleanSetting("Weapons Only", "Retired profile value", true),
         new BooleanSetting("Players Only", "Retired profile value", true),
         new BooleanSetting("Vertical Assistance", "Retired profile value", false),
         new NumberSetting("Range", "Retired profile value", 3.0, 0.5, 6.0, 0.25),
         new NumberSetting("Aim Cone", "Retired profile value", 60.0, 10.0, 180.0, 5.0),
         new NumberSetting("Correction Speed", "Retired profile value", 60.0, 5.0, 180.0, 5.0)
      )) {
         this.addSetting(setting2).visibleWhen(() -> false);
      }
   }

   private String pauseReason() {
      MinecraftClient client2 = getMc();
      if (client2.player == null || client2.world == null || client2.interactionManager == null) {
         return "Waiting for world";
      } else if (!client2.player.isAlive() || client2.player.isSpectator() || client2.player.isSleeping()) {
         return "Paused: player unavailable";
      } else if (client2.currentScreen != null || client2.getOverlay() != null) {
         return "Paused: menu open";
      } else if (client2.isWindowFocused() && client2.mouse.isCursorLocked()) {
         if (client2.getCameraEntity() != client2.player || ViewController.getOwner() != ViewController.Owner.NONE || RotationArbiter.isActive()) {
            return "Paused: rotation owned";
         } else if (!client2.player.isUsingItem() && !client2.options.useKey.isPressed()) {
            return this.anubisWeaponsOnly.getValue() && !isHoldingWeapon(client2.player) ? "Waiting for a melee weapon" : null;
         } else {
            return "Paused: using an item";
         }
      } else {
         return "Paused: mouse not captured";
      }
   }

   private static boolean isHoldingWeapon(PlayerEntity player2) {
      ItemStack stack = player2.getMainHandStack();
      return stack.isIn(ItemTags.SWORDS) || stack.isIn(ItemTags.AXES) || stack.isIn(ItemTags.SPEARS) || stack.isOf(Items.MACE) || stack.isOf(Items.TRIDENT);
   }

   public static void onAttack(PlayerEntity player3, Entity entity2) {
      if (aimAssist != null && aimAssist.isEnabled()) {
         AimAssist aimAssist2 = aimAssist;
         MinecraftClient client3 = getMc();
         if (aimAssist2 != null
            && player3 == client3.player
            && entity2 instanceof PlayerEntity player4
            && player4.isAlive()
            && !player4.isRemoved()
            && player4.getEntityWorld() == client3.world) {
            aimAssist2.playerEntity2 = player4;
            aimAssist2.longValue = System.nanoTime() / 1000000L;
         }
      }
   }

   public static AimAssistMath.Delta correction(ClientPlayerEntity player5, double d, double d2, double d3) {
      if (aimAssist != null && aimAssist.isEnabled()) {
         AimAssist aimAssist3 = aimAssist;
         if (aimAssist3 != null && aimAssist3.isRuntimeActive()) {
            try {
               return aimAssist3.computeCorrection(player5, d, d2, d3);
            } catch (RuntimeException e) {
               aimAssist3.resetWith("Paused: aim correction failed");
               ClientLog.error("AimAssist", "Mouse correction failed; disabling and retaining native input", e);
               aimAssist3.disable();
               return AimAssistMath.Delta.STILL;
            }
         } else {
            return AimAssistMath.Delta.STILL;
         }
      } else {
         return AimAssistMath.Delta.STILL;
      }
   }

   private AimAssistMath.Delta computeCorrection(ClientPlayerEntity player6, double d4, double d5, double d6) {
      String text2 = this.pauseReason();
      if (text2 == null && player6 == mc.player) {
         this.checkWorld(player6);
         long l = System.nanoTime() / 1000000L;
         int i = d4 == 0.0 && d5 == 0.0 && !this.z.isRecentlyActive(l) ? 0 : 1;
         if (i == 0) {
            this.z.reset();
            this.setStatus("Waiting for mouse movement");
            return AimAssistMath.Delta.STILL;
         } else {
            float[] fs = AimAssistMath.stepTowards(player6.getYaw(), player6.getPitch(), d4, d5);
            Vec3d vec = Vec3d.fromPolar(fs[1], fs[0]);
            this.jitter(this.pickTarget(player6, l, fs[0], fs[1], vec));
            float[] fs2 = this.playerEntity == null
               ? null
               : AimAssistMath.aimAnglesToBox(
                  player6.getEyePos(), vec, AimAssistMath.shrinkHitbox(this.playerEntity.getBoundingBox()), this.anubisRange.getValue()
               );
            double d7 = fs2 == null ? 0.0 : AimSmoothing.wrapDegrees(fs2[0] - fs[0]);
            double d8 = fs2 == null ? 0.0 : fs2[1] - fs[1];
            double d9 = AimAssistMath.sensitivityFactor(
               mc.options.getMouseSensitivity().getValue(), mc.options.getPerspective().isFirstPerson(), player6.isUsingSpyglass()
            );
            AimAssistMath.Delta delta = this.z
               .computeStep(
                  d4, d5, d7, d8, fs2 != null, this.anubisVertical.getValue(), d6, this.anubisSpeed.getValue(), this.doubleValue, d9, l
               );
            if (this.playerEntity == null) {
               this.setStatus("No eligible target");
            } else if (fs2 == null) {
               this.setStatus("On target");
            } else if (this.z.isSettled(d7, d8, this.anubisVertical.getValue())) {
               this.setStatus("Following your mouse direction");
            } else {
               this.setStatus("Assisting " + this.playerEntity.getName().getString());
            }

            return delta;
         }
      } else {
         this.resetWith(text2 == null ? "Waiting for input" : text2);
         return AimAssistMath.Delta.STILL;
      }
   }

   private void checkWorld(ClientPlayerEntity player7) {
      if (this.clientPlayerEntity != player7 || this.lock != mc.world) {
         if (this.clientPlayerEntity != null || this.playerEntity2 != null && this.playerEntity2.getEntityWorld() != mc.world) {
            this.playerEntity2 = null;
         }

         this.resetWith("Waiting for input");
         this.clientPlayerEntity = player7;
         this.lock = mc.world;
      }
   }

   private PlayerEntity pickTarget(ClientPlayerEntity player8, long l2, float f, float f2, Vec3d vec2) {
      ArrayList list = new ArrayList(2);
      long l3 = l2 - this.longValue;
      if (l3 >= 0L && l3 <= 1500L) {
         AimAssistMath.Candidate candidate = this.candidateFor(this.playerEntity2, f, f2, vec2);
         if (candidate != null) {
            list.add(candidate);
         }
      }

      AimAssistMath.Candidate candidate3 = this.candidateFor(this.playerEntity, f, f2, vec2);
      if (candidate3 != null) {
         list.add(candidate3);
      }

      PlayerEntity player9 = AimAssistMath.pickTarget(list, this.playerEntity2, l3, this.playerEntity, this.anubisRange.getValue(), this.anubisFov.getValue());
      if (player9 != null) {
         return player9;
      } else {
         ArrayList list2 = new ArrayList();

         for (PlayerEntity player10 : mc.world.getNonSpectatingEntities(PlayerEntity.class, player8.getBoundingBox().expand(this.anubisRange.getValue() + 0.5))) {
            AimAssistMath.Candidate candidate2 = this.candidateFor(player10, f, f2, vec2);
            if (candidate2 != null) {
               list2.add(candidate2);
            }
         }

         return AimAssistMath.pickTarget(
            list2, this.playerEntity2, l2 - this.longValue, this.playerEntity, this.anubisRange.getValue(), this.anubisFov.getValue()
         );
      }
   }

   private void jitter(PlayerEntity player11) {
      if (this.playerEntity != player11) {
         this.playerEntity = player11;
         this.doubleValue = ThreadLocalRandom.current().nextDouble(0.85, 1.15);
         this.z.resetVelocity();
      }
   }

   private AimAssistMath.Candidate<PlayerEntity> candidateFor(PlayerEntity player12, float f3, float f4, Vec3d vec3) {
      if (player12 != null
         && player12 != mc.player
         && player12.isAlive()
         && !player12.isRemoved()
         && player12.getEntityWorld() == mc.world
         && !player12.isSpectator()
         && !player12.isCreative()
         && player12.isAttackable()
         && !player12.isInvisible()
         && mc.player.getVehicle() != player12
         && mc.player.shouldDamagePlayer(player12)
         && mc.player.networkHandler.getPlayerListEntry(player12.getUuid()) != null) {
         LarpClient larpClient = LarpClient.getInstance();
         MCFriend mCFriend = larpClient != null && larpClient.getModuleManager() != null ? larpClient.getModuleManager().get(MCFriend.class) : null;
         if (mCFriend != null && mCFriend.contains(player12.getName().getString())) {
            return null;
         } else {
            Vec3d vec4 = mc.player.getEyePos();
            double d10 = vec4.distanceTo(AimAssistMath.closestPointOnBox(vec4, player12.getBoundingBox()));
            if (d10 > this.anubisRange.getValue() + 0.5) {
               return null;
            } else {
               Box box = AimAssistMath.shrinkHitbox(player12.getBoundingBox());
               float[] fs3 = AimAssistMath.aimAnglesToBox(vec4, vec3, box, this.anubisRange.getValue());
               double d11 = AimAssistMath.angularDistance(f3, f4, fs3);
               if (d11 > this.anubisFov.getValue() / 2.0 * 1.3) {
                  return null;
               } else {
                  Vec3d vec5 = AimAssistMath.aimPointOnBox(vec4, vec3, box, this.anubisRange.getValue());
                  BlockHitResult blockHitResult = mc.world.raycast(new RaycastContext(vec4, vec5, ShapeType.COLLIDER, FluidHandling.NONE, mc.player));
                  return blockHitResult.getType() != Type.MISS && blockHitResult.getPos().squaredDistanceTo(vec4) < vec5.squaredDistanceTo(vec4) - 0.001
                     ? null
                     : new AimAssistMath.Candidate<>(player12, d10, d11);
               }
            }
         }
      } else {
         return null;
      }
   }

   private void setStatus(String text3) {
      if (!this.text.equals(text3)) {
         this.text = text3;
         long l4 = System.nanoTime() / 1000000L;
         if (l4 - this.longValue2 >= 1000L) {
            this.longValue2 = l4;
            ClientLog.debug("AimAssist", "{}", text3);
         }
      }
   }

   private void resetWith(String text4) {
      this.z.reset();
      this.playerEntity = null;
      this.setStatus(text4);
   }

   public static void reset(ClientPlayerEntity player13) {
      AimAssist aimAssist4 = aimAssist;
      if (aimAssist4 != null && aimAssist4.clientPlayerEntity == player13) {
         aimAssist4.resetWith("Waiting for input");
      }
   }

   public static void tickTarget() {
      AimAssist aimAssist5 = aimAssist;
      if (aimAssist5 != null) {
         MinecraftClient client4 = getMc();
         if (aimAssist5.playerEntity2 != null
            && (
               !aimAssist5.playerEntity2.isAlive()
                  || aimAssist5.playerEntity2.isRemoved()
                  || aimAssist5.playerEntity2.getEntityWorld() != client4.world
                  || System.nanoTime() / 1000000L - aimAssist5.longValue > 30000L
            )) {
            aimAssist5.playerEntity2 = null;
         }

         if (!aimAssist5.isRuntimeActive()) {
            aimAssist5.resetWith("Waiting for input");
         } else {
            String text5 = aimAssist5.pauseReason();
            if (text5 != null || aimAssist5.clientPlayerEntity != client4.player || aimAssist5.lock != client4.world) {
               aimAssist5.resetWith(text5 == null ? "Waiting for input" : text5);
            }
         }
      }
   }

   @Override
   public void onTick() {
      tickTarget();
   }

   @Override
   public void onEnable() {
      this.resetWith("Waiting for input");
      ClientLog.debug(
         "AimAssist",
         "Aim assistance active; range={}, FOV={}, speed={}, weapons={}, vertical={}",
         this.anubisRange.getValue(),
         this.anubisFov.getValue(),
         this.anubisSpeed.getValue(),
         this.anubisWeaponsOnly.getValue(),
         this.anubisVertical.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.resetWith("Waiting for input");
      this.clientPlayerEntity = null;
      this.lock = null;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }

   @Override
   public String getStatus() {
      return this.text;
   }
}
