package com.larpclient.module;

import com.larpclient.BoatFlyController;
import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import java.util.Set;
import net.minecraft.block.AbstractBlock.AbstractBlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.util.math.Vec3d;

public final class BoatFly extends Module {
   private static BoatFly boatFly;
   private final NumberSetting speed = this.addSetting(new NumberSetting("Speed", "Horizontal flight speed", 20.0, 2.0, 80.0, 1.0)).withSuffix(" b/s");
   private final NumberSetting verticalSpeed = this.addSetting(
         new NumberSetting("Vertical Speed", "Climb speed while holding Jump and descent speed while holding Sprint", 10.0, 1.0, 40.0, 1.0)
      )
      .withSuffix(" b/s");
   private final NumberSetting fallSpeed = this.addSetting(
         new NumberSetting("Fall Speed", "Slow descent with no vertical input; 0 hovers in place", 0.0, 0.0, 10.0, 0.1)
      )
      .withSuffix(" b/s");
   private final NumberSetting smoothing = this.addSetting(
      new NumberSetting("Smoothing", "Ticks to reach full speed or come to a stop; 0 is instant", 3.0, 0.0, 20.0, 1.0)
   );
   private final BooleanSetting antiKick = this.addSetting(
      new BooleanSetting("Anti Kick", "Dip slightly every 2 seconds in open air so a vanilla server does not kick you for floating", true)
   );
   private AbstractBoatEntity abstractBoatEntity;
   private BoatFlyController boatFlyController;
   private double doubleValue;
   private long longValue;
   private int intValue;
   private int intValue2;
   private String text = "Ride a boat";

   public BoatFly() {
      super("Boat Fly", "Fly the boat you steer where you look; Jump climbs, Sprint descends", Category.MOVEMENT, -1);
      boatFly = this;
   }

   public static BoatFly getBoatFly() {
      return boatFly;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      return this.isEnabled() ? this.text : "";
   }

   @Override
   public void onEnable() {
      this.setStatus(null);
      ClientLog.debug(
         "BoatFly",
         "Enabled: speed {} b/s, vertical {} b/s, fall {} b/s, smoothing {}, anti kick {}",
         this.speed.getValue(),
         this.verticalSpeed.getValue(),
         this.fallSpeed.getValue(),
         this.smoothing.getValue(),
         this.antiKick.getValue()
      );
   }

   @Override
   public void onTick() {
      if (this.abstractBoatEntity != null
         && (!this.isInGame() || mc.player.getVehicle() != this.abstractBoatEntity || this.abstractBoatEntity.getControllingPassenger() != mc.player)) {
         this.setStatus("Left the boat");
      }
   }

   @Override
   public void onDisable() {
      this.setStatus("Disabled");
   }

   public static boolean isFlying(AbstractBoatEntity abstractBoatEntity2) {
      if (boatFly != null && boatFly.isEnabled()) {
         BoatFly boatFly2 = boatFly;
         if (boatFly2 != null && boatFly2.isRuntimeActive() && abstractBoatEntity2 != null) {
            try {
               MinecraftClient client2 = getMc();
               if (client2.player != null && client2.player.isAlive() && abstractBoatEntity2.getEntityWorld() == client2.world && abstractBoatEntity2.getControllingPassenger() == client2.player) {
                  boatFly2.onBoatChanged(abstractBoatEntity2);
                  return true;
               } else {
                  return false;
               }
            } catch (RuntimeException e) {
               ClientLog.error("BoatFly", "Boat control failed; disabling and returning native boat steering", e);
               boatFly2.disable();
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void reset() {
      BoatFly boatFly3 = boatFly;
      if (boatFly3 != null && boatFly3.abstractBoatEntity != null && boatFly3.boatFlyController != null) {
         boatFly3.boatFlyController.resetVelocity();
         boatFly3.intValue++;
         boatFly3.intValue2 = 40;
         boatFly3.text = "Server corrected the boat; try a lower speed";
         if (boatFly3.intValue == 1 || boatFly3.intValue % 20 == 0) {
            ClientLog.warn("BoatFly", "Server corrected the boat position ({} so far, speed {} b/s)", boatFly3.intValue, boatFly3.speed.getValue());
         }
      }
   }

   private void onBoatChanged(AbstractBoatEntity abstractBoatEntity3) {
      if (abstractBoatEntity3 != this.abstractBoatEntity) {
         this.setStatus(this.abstractBoatEntity == null ? null : "Changed boats");
         this.abstractBoatEntity = abstractBoatEntity3;
         this.boatFlyController = new BoatFlyController();
         this.doubleValue = abstractBoatEntity3.getY();
         ClientLog.debug("BoatFly", "Flying {} at {}", abstractBoatEntity3.getName().getString(), abstractBoatEntity3.getBlockPos().toShortString());
      }

      this.longValue++;
      this.boatFlyController.tickGround(abstractBoatEntity3.getY() - this.doubleValue, abstractBoatEntity3.groundCollision || !this.isOverWater(abstractBoatEntity3));
      this.doubleValue = abstractBoatEntity3.getY();
      GameOptions gameOptions = mc.options;
      int i = mc.currentScreen == null && InputUtil.canControl() ? 1 : 0;
      Vec3d vec = i != 0 ? InputUtil.movementVector() : Vec3d.ZERO;
      int i2 = i == 0 ? 0 : (gameOptions.jumpKey.isPressed() ? 1 : 0) - (InputUtil.isKeyHeld(gameOptions.sprintKey) ? 1 : 0);
      int i3 = this.boatFlyController.getTicksAirborne();
      Vec3d vec2 = this.boatFlyController
         .steer(
            vec,
            this.speed.getValue() / 20.0,
            this.smoothing.getValue().intValue(),
            i2,
            this.verticalSpeed.getValue() / 20.0,
            this.fallSpeed.getValue() / 20.0,
            this.antiKick.getValue()
         );
      if (this.boatFlyController.getTicksAirborne() == 1 && i3 == 0) {
         ClientLog.debug("BoatFly", "Anti Kick dip after {} floating ticks; later dips are not logged", 40);
      }

      abstractBoatEntity3.setYaw(mc.player.getYaw());
      abstractBoatEntity3.setVelocity(vec2);
      int i4 = this.boatFlyController.getVelocity().lengthSquared() > 1.0E-4 ? 1 : 0;
      abstractBoatEntity3.setPaddlesMoving(i4 != 0, i4 != 0);
      if (this.intValue2 > 0) {
         this.intValue2--;
      } else if (this.boatFlyController.isActive()) {
         this.text = "Anti Kick dip";
      } else if (i4 == 0 && i2 == 0) {
         this.text = this.fallSpeed.getValue() > 0.0 ? "Gliding down" : "Hovering";
      } else {
         this.text = "Flying";
      }
   }

   private boolean isOverWater(AbstractBoatEntity abstractBoatEntity4) {
      return abstractBoatEntity4.getEntityWorld().getStatesInBox(abstractBoatEntity4.getBoundingBox().expand(0.0625).stretch(0.0, -0.55, 0.0)).allMatch(AbstractBlockState::isAir);
   }

   private void setStatus(String text2) {
      if (this.abstractBoatEntity != null && text2 != null) {
         ClientLog.debug(
            "BoatFly",
            "{} after {} ticks: {} anti kick dips, {} server corrections",
            text2,
            this.longValue,
            this.boatFlyController == null ? 0 : this.boatFlyController.getTicksAirborne(),
            this.intValue
         );
      }

      this.abstractBoatEntity = null;
      this.boatFlyController = null;
      this.longValue = 0L;
      this.intValue = 0;
      this.intValue2 = 0;
      this.text = "Ride a boat";
   }
}
