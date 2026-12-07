package com.larpclient.module;

import com.larpclient.InputUtil;
import java.util.Set;
import net.minecraft.util.math.Vec3d;

public class ElytraFly extends Module {
   private final NumberSetting speed = this.addSetting(new NumberSetting("Speed", "Target flight speed", 1.5, 0.5, 5.0, 0.1));
   private final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "Bounded elytra assistance", "Boost", "Boost", "Glide", "Control"));

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   public ElytraFly() {
      super("ElytraFly", "Control elytra speed and flight", Category.MOVEMENT, -1);
   }

   @Override
   public void onTick() {
      if (this.isInGame() && mc.player.isGliding() && InputUtil.canControl()) {
         Vec3d vec = mc.player.getVelocity();
         Vec3d vec2 = mc.player.getRotationVector().multiply(this.speed.getValue());
         if (this.mode.is("Glide")) {
            Vec3d vec3 = new Vec3d(vec.x, 0.0, vec.z);
            double d;
            if (((d = vec3.length() - this.speed.getValue()) == 0.0 ? 0 : (d < 0.0 ? -1 : 1)) > 0) {
               vec3 = vec3.normalize().multiply(this.speed.getValue());
            }

            vec2 = new Vec3d(vec3.x, Math.max(vec.y, -0.02), vec3.z);
         }

         mc.player.setVelocity(InputUtil.limitDistance(vec, vec2, this.mode.is("Boost") ? 0.04 : 0.08));
      }
   }
}
