package com.larpclient.module;

import com.larpclient.InputUtil;
import java.util.Set;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class EntitySpeed extends Module {
   private final NumberSetting speed = this.addSetting(new NumberSetting("Speed", "Entity speed multiplier", 2.0, 1.0, 5.0, 0.1));

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   public EntitySpeed() {
      super("EntitySpeed", "Ride entities faster", Category.MOVEMENT, -1);
   }

   @Override
   public void onTick() {
      if (this.isInGame() && InputUtil.canControl() && mc.player.hasVehicle()) {
         Entity entity2 = mc.player.getVehicle();
         if (entity2 != null) {
            float f = mc.player.getYaw();
            double d = Math.toRadians(f);
            double d2 = 0.0;
            double d3 = 0.0;
            if (mc.options.forwardKey.isPressed()) {
               d2++;
            }

            if (mc.options.backKey.isPressed()) {
               d2--;
            }

            if (mc.options.leftKey.isPressed()) {
               d3++;
            }

            if (mc.options.rightKey.isPressed()) {
               d3--;
            }

            double d9;
            if (((d9 = d2 - 0.0) == 0.0 ? 0 : (d9 < 0.0 ? -1 : 1)) != 0 || d3 != 0.0) {
               double d4 = this.speed.getValue() * 0.3;
               double d5 = -Math.sin(d) * d2 + Math.cos(d) * d3;
               double d6 = Math.cos(d) * d2 + Math.sin(d) * d3;
               double d7 = Math.sqrt(d5 * d5 + d6 * d6);
               double d8;
               if (((d8 = d7 - 0.0) == 0.0 ? 0 : (d8 < 0.0 ? -1 : 1)) > 0) {
                  d5 = d5 / d7 * d4;
                  d6 = d6 / d7 * d4;
               }

               Vec3d vec = entity2.getVelocity();
               entity2.setVelocity(d5, vec.y, d6);
            }
         }
      }
   }
}
