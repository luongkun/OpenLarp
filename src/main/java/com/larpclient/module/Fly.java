package com.larpclient.module;

import com.larpclient.InputUtil;
import java.util.Set;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.util.math.Vec3d;

public class Fly extends Module {
   private final NumberSetting speed = this.addSetting(new NumberSetting("Speed", "Flight speed", 2.0, 0.5, 10.0, 0.1));
   private final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "Vanilla flight or gradual glide descent", "Vanilla", "Vanilla", "Glide"));
   private final NumberSetting glideSpeed = this.addSetting(new NumberSetting("Glide Speed", "Target descent speed", 0.02, 0.0, 0.1, 0.005));
   private static Fly fly;
   private ClientPlayerEntity clientPlayerEntity;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private float floatValue;
   private float floatValue2;

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   public Fly() {
      super("Fly", "Fly or glide slowly", Category.MOVEMENT, -1);
      fly = this;
      this.glideSpeed.visibleWhen(() -> this.mode.is("Glide"));
   }

   public static Fly getFly() {
      return fly;
   }

   public boolean isFlying() {
      return this.isEnabled() ? this.isRuntimeActive() && getMc().player != null && getMc().player.isAlive() : false;
   }

   @Override
   public String getStatus() {
      if (!this.isEnabled()) {
         return "Vanilla flight or gradual glide descent";
      } else {
         return this.isFlying() ? "Flight active" : "Waiting for player";
      }
   }

   @Override
   public void onTick() {
      if (!this.isInGame() || !this.isFlying() || !InputUtil.canControl()) {
         this.restoreAbilities();
      } else if (this.mode.is("Vanilla")) {
         PlayerAbilities playerAbilities = mc.player.getAbilities();
         if (this.clientPlayerEntity != mc.player) {
            this.restoreAbilities();
            this.clientPlayerEntity = mc.player;
            this.flag3 = playerAbilities.allowFlying;
            this.flag = playerAbilities.flying;
            this.floatValue = playerAbilities.flySpeed;
         }

         if (playerAbilities.flying != this.flag2) {
            this.flag = playerAbilities.flying;
         }

         if (playerAbilities.flySpeed != this.floatValue2) {
            this.floatValue = playerAbilities.flySpeed;
         }

         if (!playerAbilities.allowFlying) {
            this.flag3 = false;
         }

         int i = !playerAbilities.flying ? 1 : 0;
         playerAbilities.allowFlying = true;
         playerAbilities.flying = this.flag2 = true;
         playerAbilities.flySpeed = this.floatValue2 = this.speed.getValue().floatValue() * 0.05F;
         if (i != 0) {
            mc.player.sendAbilitiesUpdate();
         }
      } else {
         this.restoreAbilities();
         Vec3d vec2 = mc.player.getVelocity();
         if (!mc.player.isOnGround() && vec2.y < 0.0 && !mc.player.isTouchingWater() && !mc.player.isInLava()) {
            Vec3d vec3 = InputUtil.movementVector().multiply(this.speed.getValue() * 0.15);
            Vec3d vec = InputUtil.limitDistance(new Vec3d(vec2.x, 0.0, vec2.z), vec3, 0.04);
            mc.player.setVelocity(vec.x, Math.min(0.0, vec2.y + Math.min(0.08, -this.glideSpeed.getValue() - vec2.y)), vec.z);
         }
      }
   }

   private void restoreAbilities() {
      if (this.clientPlayerEntity != null) {
         PlayerAbilities playerAbilities2 = this.clientPlayerEntity.getAbilities();
         boolean flag4 = playerAbilities2.flying;
         if (playerAbilities2.allowFlying) {
            playerAbilities2.allowFlying = this.flag3;
         }

         if (playerAbilities2.flying == this.flag2) {
            playerAbilities2.flying = playerAbilities2.allowFlying && this.flag;
         }

         if (playerAbilities2.flySpeed == this.floatValue2) {
            playerAbilities2.flySpeed = this.floatValue;
         }

         if (flag4 != playerAbilities2.flying && this.clientPlayerEntity == getMc().player && this.clientPlayerEntity.isAlive()) {
            this.clientPlayerEntity.sendAbilitiesUpdate();
         }

         this.clientPlayerEntity = null;
      }
   }

   public void clearPlayer() {
      this.clientPlayerEntity = null;
   }

   @Override
   public void onDisable() {
      this.restoreAbilities();
   }
}
