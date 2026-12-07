package com.larpclient;

import com.larpclient.module.AnchorTap;
import com.larpclient.module.AutoCrystal;
import com.larpclient.module.Criticals;
import com.larpclient.module.Module;
import com.larpclient.module.RodSwap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public final class InteractionCoordinator {
   private static final List<InteractionCoordinator.QueuedAction> QUEUED_ACTIONS = new ArrayList<>();
   private static boolean flag;
   private static boolean flag2;
   private static final List<InteractionCoordinator.PendingInteraction> PENDING_INTERACTIONS = new ArrayList<>();
   private static InteractionCoordinator.PendingInteraction pendingInteraction;
   private static int intValue;
   private static long longValue = Long.MIN_VALUE;
   private static final Set<Integer> y = new HashSet<>();
   private static String text;
   private static boolean flag3;

   public static void submit(Module module2, Runnable task, BooleanSupplier condition) {
      QUEUED_ACTIONS.add(new InteractionCoordinator.QueuedAction(module2, task, condition));
   }

   public static boolean isTurnOf(Module module3) {
      syncTick();
      return mayAct(module3) && (text == null || text.equals(module3.getName()));
   }

   public static boolean runOwned(Module module4, Runnable task2, BooleanSupplier condition2) {
      syncTick();
      if (module4 != null
         && module4.isRuntimeActive()
         && canAct()
         && condition2.getAsBoolean()
         && pendingInteraction == null
         && !flag
         && y.isEmpty()
         && (text == null || text.equals(module4.getName()))) {
         text = module4.getName();
         flag = true;
         flag2 = true;

         try {
            task2.run();
         } finally {
            flag2 = false;
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean canAttack(Module module5, Entity entity2, double d) {
      syncTick();
      if (module5 != null
         && entity2 != null
         && module5.isRuntimeActive()
         && pendingInteraction == null
         && !flag
         && isEligible(module5.getName(), entity2)
         && isTurnOf(entity2, d)) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         InteractionCoordinator.PendingInteraction pendingInteraction2 = new InteractionCoordinator.PendingInteraction(module5, entity2, d, false, () -> true, 1);
         executePending(pendingInteraction2);
         return CombatState.isInWorld(client2.player);
      } else {
         return false;
      }
   }

   public static boolean attackOwned(Module module6, Entity entity3, Runnable task3) {
      syncTick();
      if (module6 != null && entity3 != null && module6.isRuntimeActive() && mayAct(module6) && pendingInteraction == null && !flag && isEligibleFor(module6.getName(), entity3)) {
         flag3 = true;

         try {
            task3.run();
         } finally {
            flag3 = false;
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean attackNow(Module module7, Entity entity4, Runnable task4) {
      syncTick();
      if (module7 != null && entity4 != null && module7.isRuntimeActive() && mayAct(module7) && y.contains(entity4.getId())) {
         flag3 = true;

         try {
            task4.run();
         } finally {
            flag3 = false;
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean isBusy() {
      return flag3 || flag2;
   }

   public static boolean isManualTurn() {
      if (!canAct()) {
         return false;
      } else {
         syncTick();
         if (flag2) {
            return true;
         } else if (AnchorTap.isHoldingUse()) {
            return false;
         } else if (pendingInteraction != null || text != null && !text.equals("Manual")) {
            return false;
         } else {
            flag = true;
            text = "Manual";
            return true;
         }
      }
   }

   public static boolean canInteractNow() {
      return isPlayerAlive() && MinecraftClient.getInstance().currentScreen == null;
   }

   private static boolean isPlayerAlive() {
      MinecraftClient client3 = MinecraftClient.getInstance();
      return client3.player != null && client3.world != null && client3.interactionManager != null && client3.player.isAlive() && !client3.player.isSpectator();
   }

   public static boolean canAct() {
      return canInteractNow() && !ViewController.isFreecam();
   }

   public static boolean mayAct(Module module8) {
      return isInteractionAllowed(module8) && !ViewController.isFreecam();
   }

   public static boolean isInteractionAllowed(Module module9) {
      return isPlayerAlive() && isScreenAllowed(MinecraftClient.getInstance().currentScreen != null, module9);
   }

   public static boolean isScreenAllowed(boolean flag4, Module module10) {
      return !flag4 || module10 != null && module10.isRuntimeActive() && module10.allowsScreenInteractions();
   }

   public static boolean isAttacking() {
      return !PENDING_INTERACTIONS.isEmpty() || !QUEUED_ACTIONS.isEmpty() || pendingInteraction != null;
   }

   public static void cancel() {
      PENDING_INTERACTIONS.clear();
      QUEUED_ACTIONS.clear();
      syncTick();
   }

   private static void syncTick() {
      ClientWorld world2 = MinecraftClient.getInstance().world;
      if (world2 != null) {
         resetTick(world2.getTime());
      }
   }

   private static void resetTick(long l) {
      if (longValue != l) {
         longValue = l;
         y.clear();
         text = null;
         flag = false;
      }
   }

   public static void reset() {
      CriticalHitState.reset();
      BlockPlacementController.reset();
      PENDING_INTERACTIONS.clear();
      QUEUED_ACTIONS.clear();
      flag = false;
      flag2 = false;
      pendingInteraction = null;
      y.clear();
      text = null;
      longValue = Long.MIN_VALUE;
      flag3 = false;
   }

   public static void cancel(Module module11) {
      PENDING_INTERACTIONS.removeIf(arg -> arg.source == module11);
      QUEUED_ACTIONS.removeIf(arg -> arg.source == module11);
      if (pendingInteraction != null && pendingInteraction.source == module11) {
         pendingInteraction = null;
      }
   }

   public static void queueAttackOnce(Module module12, Entity entity5, double d2, boolean flag5, BooleanSupplier condition3) {
      queueAttack(module12, entity5, d2, flag5, condition3, 1);
   }

   public static void queueAttack(Module module13, Entity entity6, double d3, boolean flag6, BooleanSupplier condition4, int i) {
      PENDING_INTERACTIONS.add(new InteractionCoordinator.PendingInteraction(module13, entity6, d3, flag6, condition4, i));
   }

   public static void queueAimedAttack(Module module14, Entity entity7, double d4, BooleanSupplier condition5, Supplier<float[]> supplier, Runnable task5) {
      PENDING_INTERACTIONS.add(new InteractionCoordinator.PendingInteraction(module14, entity7, d4, false, condition5, 1, supplier, task5, arg2 -> {}));
   }

   public static double distanceTo(Entity entity8) {
      return RayBoxMath.distanceTo(MinecraftClient.getInstance().player.getEyePos(), entity8.getBoundingBox());
   }

   public static boolean isTurnOf(Entity entity9, double d5) {
      ClientPlayerEntity player2 = MinecraftClient.getInstance().player;
      return player2 != null && canReach(entity9, d5, player2.getRotationVector());
   }

   public static void queueAttackFull(Module module15, Entity entity10, double d6, boolean flag7, BooleanSupplier condition6, int i2, Runnable task6, Consumer<String> consumer) {
      PENDING_INTERACTIONS.add(new InteractionCoordinator.PendingInteraction(module15, entity10, d6, flag7, condition6, i2, null, task6, consumer));
   }

   public static boolean isCooldownReady() {
      return MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().player.getAttackCooldownProgress(0.0F) >= 1.0F;
   }

   public static double effectiveRange(double d7) {
      ClientPlayerEntity player3 = MinecraftClient.getInstance().player;
      return player3 == null ? 0.0 : Math.max(0.0, Math.min(d7, player3.getEntityInteractionRange()));
   }

   public static boolean canReach(Entity entity11, double d8, Vec3d vec) {
      return blockReason(entity11, d8, vec) == null;
   }

   public static String blockReason(Entity entity12, double d9, Vec3d vec2) {
      if (!canAct() || entity12 == null) {
         return "interaction ownership";
      } else if (RodSwap.isActive()) {
         return "temporary rod selection";
      } else {
         MinecraftClient client4 = MinecraftClient.getInstance();
         if (entity12 != client4.player && entity12.getEntityWorld() == client4.world && entity12.isAlive() && !entity12.isRemoved() && !entity12.isSpectator() && entity12.canHit()) {
            double d10 = effectiveRange(d9);
            Vec3d vec3 = client4.player.getEyePos();
            if (distanceTo(entity12) > d10 + 1.0E-7) {
               return "range";
            } else {
               Optional optional = RayBoxMath.hitPoint(vec3, vec2, entity12.getBoundingBox(), d10);
               if (optional.isEmpty()) {
                  return "alignment";
               } else {
                  return isObstructed(entity12, vec3, (Vec3d)optional.get(), obstacles(entity12, vec3)) ? null : "obstruction";
               }
            }
         } else {
            return "target invalid";
         }
      }
   }

   private static List<Entity> obstacles(Entity entity13, Vec3d vec4) {
      MinecraftClient client5 = MinecraftClient.getInstance();
      return client5.world.getOtherEntities(client5.player, entity13.getBoundingBox().union(new Box(vec4, vec4)).expand(1.0));
   }

   private static boolean isObstructed(Entity entity14, Vec3d vec5, Vec3d vec6, List<Entity> list) {
      MinecraftClient client6 = MinecraftClient.getInstance();
      BlockHitResult blockHitResult = client6.world.raycast(new RaycastContext(vec5, vec6, ShapeType.COLLIDER, FluidHandling.NONE, client6.player));
      if (blockHitResult.getType() != Type.MISS && vec5.squaredDistanceTo(blockHitResult.getPos()) + 1.0E-7 < vec5.squaredDistanceTo(vec6)) {
         return false;
      } else {
         for (Entity entity15 : list) {
            if (entity15 != entity14 && entity15.canHit() && !entity15.isSpectator() && RayBoxMath.intersects(vec5, vec6, entity15.getBoundingBox())) {
               return false;
            }
         }

         return true;
      }
   }

   public static BlockHitResult rayHitBlock(BlockPos pos, double d11) {
      return !canAct() ? null : rayHitBlockFrom(pos, d11, MinecraftClient.getInstance().player.getRotationVector());
   }

   public static BlockHitResult rayHitBlockFrom(BlockPos pos2, double d12, Vec3d vec7) {
      if (!canAct()) {
         return null;
      } else {
         MinecraftClient client7 = MinecraftClient.getInstance();
         double d13 = Math.max(0.0, Math.min(d12, client7.player.getBlockInteractionRange()));
         Vec3d vec8 = client7.player.getEyePos();
         Vec3d vec9 = vec8.add(vec7.normalize().multiply(d13));
         BlockHitResult blockHitResult2 = client7.world.raycast(new RaycastContext(vec8, vec9, ShapeType.OUTLINE, FluidHandling.NONE, client7.player));
         if (blockHitResult2.getType() == Type.BLOCK && blockHitResult2.getBlockPos().equals(pos2)) {
            for (Entity entity16 : client7.world.getOtherEntities(client7.player, new Box(vec8, vec9).expand(1.0))) {
               if (entity16.canHit() && !entity16.isSpectator() && RayBoxMath.intersects(vec8, blockHitResult2.getPos(), entity16.getBoundingBox())) {
                  return null;
               }
            }

            return blockHitResult2;
         } else {
            return null;
         }
      }
   }

   public static Optional<Vec3d> aimPoint(Entity entity17, double d14, Vec3d vec10, Vec3d vec11) {
      if (canAct() && entity17 != null && !(distanceTo(entity17) > d14 + 1.0E-7)) {
         Vec3d vec12 = MinecraftClient.getInstance().player.getEyePos();
         List list2 = obstacles(entity17, vec12);
         return HitboxAim.visiblePoint(entity17.getBoundingBox(), vec12, vec10, vec11, arg3 -> {
            Optional optional2 = RayBoxMath.hitPoint(vec12, arg3.subtract(vec12), entity17.getBoundingBox(), d14);
            return optional2.isPresent() && isObstructed(entity17, vec12, (Vec3d)optional2.get(), list2);
         });
      } else {
         return Optional.empty();
      }
   }

   public static int priorityOf(String text2) {
      return switch (text2) {
         case "Aura" -> 4;
         case "AutoCart" -> 5;
         case "AutoCrystal" -> 6;
         case "Auto MLG" -> 7;
         case "Auto Pearl Catch" -> 8;
         case "Wind Charge Hop" -> 8;
         case "TriggerBot" -> 2;
         case "AutoClicker" -> 1;
         case "Scaffold" -> 1;
         case "Auto Drain" -> 1;
         case "Rod Swap" -> 0;
         default -> 5;
      };
   }

   private static Vec3d lookVector(InteractionCoordinator.PendingInteraction pendingInteraction3) {
      if (pendingInteraction3.aim != null) {
         float[] fs = pendingInteraction3.aim.get();
         return Vec3d.fromPolar(fs[1], fs[0]);
      } else {
         return MinecraftClient.getInstance().player.getRotationVector();
      }
   }

   public static void tick() {
      syncTick();
      if (canAct()) {
         AutoCrystal autoCrystal = AutoCrystal.getAutoCrystal();
         if (autoCrystal != null) {
            autoCrystal.tick();
         }

         BlockPlacementController.tick();
      }
   }

   private static boolean validatePending(InteractionCoordinator.PendingInteraction pendingInteraction4) {
      Object obj = null;
      if ((pendingInteraction4.source == null || pendingInteraction4.source.isRuntimeActive()) && pendingInteraction4.valid.getAsBoolean()) {
         if (pendingInteraction4.cooldown && !isCooldownReady()) {
            obj = "cooldown";
         } else {
            obj = blockReason(pendingInteraction4.target, pendingInteraction4.range, lookVector(pendingInteraction4));
         }
      } else {
         obj = "intent expired / item use";
      }

      if (obj != null) {
         pendingInteraction4.rejected.accept((String)obj);
      }

      return obj == null;
   }

   public static void process() {
      syncTick();
      if (isPlayerAlive() && !ViewController.isFreecam()) {
         if (!canInteractNow()) {
            PENDING_INTERACTIONS.clear();
            pendingInteraction = null;
            BlockPlacementController.reset();
         }

         MinecraftClient client8 = MinecraftClient.getInstance();
         PENDING_INTERACTIONS.sort(Comparator.<InteractionCoordinator.PendingInteraction>comparingInt(arg4 -> priorityOf(arg4.source.getName())).reversed());
         if (pendingInteraction != null) {
            int i3 = !QUEUED_ACTIONS.stream()
                     .anyMatch(
                        arg4 -> arg4.source.isRuntimeActive()
                           && arg4.valid.getAsBoolean()
                           && priorityOf(arg4.source.getName()) > priorityOf(ownerName(pendingInteraction))
                     )
                  && validatePending(pendingInteraction)
                  && Criticals.isActive()
                  && (client8.player.age == intValue || !client8.player.isOnGround())
                  && PENDING_INTERACTIONS.stream()
                     .noneMatch(arg4 -> validatePending(arg4) && priorityOf(ownerName(arg4)) > priorityOf(ownerName(pendingInteraction)))
               ? 1
               : 0;
            switch (AttackReadiness.evaluate(client8.player.age - intValue, i3 != 0, Criticals.isAirborne())) {
               case CANCEL:
                  pendingInteraction.rejected.accept("critical delay cancelled");
                  pendingInteraction = null;
                  break;
               case READY:
                  executePending(pendingInteraction);
                  pendingInteraction = null;
                  break;
               case WAIT:
                  PENDING_INTERACTIONS.clear();
                  QUEUED_ACTIONS.clear();
                  return;
            }
         }

         QUEUED_ACTIONS.sort(Comparator.<InteractionCoordinator.QueuedAction>comparingInt(arg4 -> priorityOf(arg4.source.getName())).reversed());

         for (InteractionCoordinator.PendingInteraction pendingInteraction5 : List.copyOf(PENDING_INTERACTIONS)) {
            if (QUEUED_ACTIONS.stream()
               .anyMatch(
                  arg5 -> arg5.source.isRuntimeActive() && arg5.valid.getAsBoolean() && priorityOf(arg5.source.getName()) > priorityOf(ownerName(pendingInteraction5))
               )) {
               pendingInteraction5.rejected.accept("interaction ownership");
            } else if (!isEligible(ownerName(pendingInteraction5), pendingInteraction5.target) || y.size() >= pendingInteraction5.limit) {
               pendingInteraction5.rejected.accept("interaction ownership");
            } else if (validatePending(pendingInteraction5)) {
               if (checkCritical(pendingInteraction5)) {
                  break;
               }

               executePending(pendingInteraction5);
            }
         }

         PENDING_INTERACTIONS.clear();
         if (pendingInteraction == null && !flag) {
            for (InteractionCoordinator.QueuedAction queuedAction : List.copyOf(QUEUED_ACTIONS)) {
               if (mayAct(queuedAction.source) && queuedAction.source.isRuntimeActive() && queuedAction.valid.getAsBoolean() && (text == null || text.equals(queuedAction.source.getName()))) {
                  text = queuedAction.source.getName();
                  flag = true;
                  flag2 = true;

                  try {
                     queuedAction.action.run();
                     break;
                  } finally {
                     flag2 = false;
                  }
               }
            }
         }

         QUEUED_ACTIONS.clear();
      } else {
         reset();
      }
   }

   private static String ownerName(InteractionCoordinator.PendingInteraction pendingInteraction6) {
      return pendingInteraction6.source == null ? "Manual" : pendingInteraction6.source.getName();
   }

   private static boolean checkCritical(InteractionCoordinator.PendingInteraction pendingInteraction7) {
      if (pendingInteraction7.target instanceof LivingEntity && Criticals.isCritReady()) {
         pendingInteraction7.rejected.accept("critical delay");
         pendingInteraction = pendingInteraction7;
         intValue = MinecraftClient.getInstance().player.age;
         return true;
      } else {
         return false;
      }
   }

   private static void executePending(InteractionCoordinator.PendingInteraction pendingInteraction8) {
      if (validatePending(pendingInteraction8) && y.size() < pendingInteraction8.limit && isEligibleFor(ownerName(pendingInteraction8), pendingInteraction8.target)) {
         MinecraftClient client9 = MinecraftClient.getInstance();
         int i4 = pendingInteraction8.aim != null ? 1 : 0;
         flag3 = true;

         try {
            if (i4 != 0) {
               float[] fs2 = pendingInteraction8.aim.get();
               client9.player.networkHandler.sendPacket(new LookAndOnGround(fs2[0], fs2[1], client9.player.isOnGround(), client9.player.horizontalCollision));
            }

            client9.interactionManager.attackEntity(client9.player, pendingInteraction8.target);
            client9.player.swingHand(Hand.MAIN_HAND);
            pendingInteraction8.completed.run();
         } finally {
            flag3 = false;
            if (i4 != 0) {
               client9.player
                  .networkHandler
                  .sendPacket(new LookAndOnGround(client9.player.getYaw(), client9.player.getPitch(), client9.player.isOnGround(), client9.player.horizontalCollision));
            }
         }
      }
   }

   private static boolean isEligible(String text3, Entity entity18) {
      return (text == null || text.equals(text3)) && !y.contains(entity18.getId());
   }

   private static boolean isEligibleFor(String text4, Entity entity19) {
      if (!isEligible(text4, entity19)) {
         return false;
      } else {
         text = text4;
         y.add(entity19.getId());
         return true;
      }
   }

   public static boolean manualAttack(Entity entity20) {
      if (!flag3) {
         RodSwap.onSwordInput();
      }

      if (flag3) {
         return true;
      } else if (!isTurnOf(entity20, Double.MAX_VALUE)) {
         return false;
      } else {
         syncTick();
         if (pendingInteraction != null) {
            return false;
         } else {
            MinecraftClient client10 = MinecraftClient.getInstance();
            InteractionCoordinator.PendingInteraction pendingInteraction9 = new InteractionCoordinator.PendingInteraction(
               null,
               entity20,
               client10.player.getEntityInteractionRange(),
               true,
               () -> client10.options.attackKey.isPressed() && client10.crosshairTarget instanceof EntityHitResult entityHitResult && entityHitResult.getEntity() == entity20,
               1
            );
            return isEligible("Manual", entity20) && !checkCritical(pendingInteraction9) ? isEligibleFor("Manual", entity20) : false;
         }
      }
   }

   public static boolean hasPending() {
      return pendingInteraction != null;
   }

   public static boolean isAttackingNow() {
      return flag3;
   }

   private InteractionCoordinator() {
   }

   private record PendingInteraction(
      Module source,
      Entity target,
      double range,
      boolean cooldown,
      BooleanSupplier valid,
      int limit,
      Supplier<float[]> aim,
      Runnable completed,
      Consumer<String> rejected
   ) {
      PendingInteraction(Module module16, Entity entity21, double d15, boolean flag8, BooleanSupplier condition7, int i5) {
         this(module16, entity21, d15, flag8, condition7, i5, null, () -> {}, arg6 -> {});
      }
   }

   private record QueuedAction(Module source, Runnable action, BooleanSupplier valid) {
   }
}
