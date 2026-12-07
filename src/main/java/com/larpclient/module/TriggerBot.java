package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.InteractionCoordinator;
import com.larpclient.RayBoxMath;
import com.larpclient.TargetDwellTimer;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class TriggerBot extends Module {
   private final NumberSetting delay = this.addSetting(new NumberSetting("Delay", "Attack delay (ticks)", 0.0, 0.0, 10.0, 1.0));
   private final BooleanSetting playersOnly = this.addSetting(new BooleanSetting("Players Only", "Only attack players", false));
   private final BooleanSetting smartDelay = this.addSetting(new BooleanSetting("Smart Delay", "Wait for attack cooldown", true));
   private final TargetDwellTimer targetDwellTimer = new TargetDwellTimer();
   private Entity entity;
   private String text = "Waiting for a target";
   private long z;

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.INTENT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }

   @Override
   public void onDisable() {
      this.reset("Waiting for a target");
      ClientLog.debug("TriggerBot", "Released target and queued attack");
   }

   private void reset(String text2) {
      this.entity = null;
      this.targetDwellTimer.reset();
      InteractionCoordinator.cancel(this);
      this.setStatus(text2);
   }

   public TriggerBot() {
      super("TriggerBot", "Attack the entity you aim at", Category.COMBAT, -1);
   }

   @Override
   public void onTick() {
      if (!this.canAct()) {
         this.reset("Paused: input unavailable");
      } else {
         Entity entity2 = this.getEntity();
         if (!this.isValidTarget(entity2)) {
            this.reset("Waiting for a target");
         } else {
            String text3 = InteractionCoordinator.blockReason(entity2, mc.player.getEntityInteractionRange(), mc.player.getRotationVector());
            if (text3 != null) {
               this.reset("Waiting: " + text3);
            } else {
               this.entity = entity2;
               if (!this.targetDwellTimer.hasDwelled(entity2, mc.world.getTime(), this.delay.getValue().intValue())) {
                  this.setStatus("Waiting for delay");
               } else if (this.smartDelay.getValue() && !InteractionCoordinator.isCooldownReady()) {
                  this.setStatus("Waiting for attack cooldown");
               } else {
                  this.setStatus("Ready");
                  InteractionCoordinator.queueAttackFull(
                     this,
                     entity2,
                     mc.player.getEntityInteractionRange(),
                     this.smartDelay.getValue(),
                     () -> this.canAct() && this.entity == entity2 && this.isValidTarget(entity2),
                     1,
                     () -> {
                        this.targetDwellTimer.refresh(entity2, mc.world.getTime());
                        this.setStatus("Attacked " + entity2.getName().getString());
                     },
                     arg -> this.setStatus("Waiting: " + arg)
                  );
               }
            }
         }
      }
   }

   private boolean canAct() {
      return this.isInGame()
         && InteractionCoordinator.canAct()
         && mc.isWindowFocused()
         && mc.getOverlay() == null
         && !mc.player.isUsingItem()
         && !mc.options.useKey.isPressed();
   }

   private boolean isValidTarget(Entity entity3) {
      return entity3 instanceof LivingEntity living
         && living.isAlive()
         && !entity3.isRemoved()
         && entity3.getEntityWorld() == mc.world
         && entity3 != mc.player
         && (!this.playersOnly.getValue() || entity3 instanceof PlayerEntity);
   }

   private Entity getEntity() {
      Vec3d vec = mc.player.getEyePos();
      Vec3d vec2 = mc.player.getRotationVector();
      double d = mc.player.getEntityInteractionRange();
      Vec3d vec3 = vec.add(vec2.multiply(d));
      return targetAlongRay(mc.player, vec, vec2, d, mc.world.getOtherEntities(mc.player, new Box(vec, vec3).expand(1.0)));
   }

   private static Entity targetAlongRay(Entity entity4, Vec3d vec4, Vec3d vec5, double d2, Iterable<Entity> iterable) {
      Entity entity5 = null;
      double d3 = d2 * d2 + 1.0E-7;

      for (Entity entity6 : iterable) {
         if (entity6 != entity4 && entity6.canHit() && !entity6.isSpectator() && !entity6.isRemoved() && entity6.getRootVehicle() != entity4.getRootVehicle()) {
            Optional optional = RayBoxMath.hitPoint(vec4, vec5, entity6.getBoundingBox(), d2);
            if (!optional.isEmpty()) {
               double d4 = vec4.squaredDistanceTo((Vec3d)optional.get());
               if (d4 < d3) {
                  entity5 = entity6;
                  d3 = d4;
               }
            }
         }
      }

      return entity5;
   }

   private void setStatus(String text4) {
      if (!this.text.equals(text4)) {
         this.text = text4;
         long l = System.nanoTime() / 1000000L;
         if (l - this.z >= 1000L) {
            this.z = l;
            ClientLog.debug("TriggerBot", "{}", text4);
         }
      }
   }

   @Override
   public void onEnable() {
      this.reset("Waiting for a target");
      ClientLog.debug(
         "TriggerBot",
         "Fresh body-ray trigger active; delay={}, cooldown={}, players={}",
         this.delay.getValue(),
         this.smartDelay.getValue(),
         this.playersOnly.getValue()
      );
   }

   @Override
   public String getStatus() {
      return this.text;
   }
}
