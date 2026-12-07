package com.larpclient.module;

import com.larpclient.ClientLog;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.math.MathHelper;

public final class SpinBot extends Module {
   private static SpinBot spinBot;
   private final NumberSetting speed = this.addSetting(new NumberSetting("Speed", "Model spin speed in degrees per second", 360.0, 15.0, 1440.0, 15.0));
   private final ModeSetting direction = this.addSetting(new ModeSetting("Direction", "Model spin direction", "Clockwise", "Clockwise", "Counterclockwise"));
   private float floatValue;
   private float floatValue2;

   public SpinBot() {
      super("Spin Bot", "Spin your player model on your screen only; real facing and movement are unchanged", Category.COMBAT, -1);
      spinBot = this;
   }

   public static SpinBot getSpinBot() {
      return spinBot;
   }

   @Override
   public void onEnable() {
      getMc();
      this.floatValue = this.floatValue2 = mc.player == null ? 0.0F : mc.player.bodyYaw;
      ClientLog.info(this.getName(), "Enabled: client-side model spin at {} degrees/s, {}", this.speed.getValue(), this.direction.getValue());
   }

   @Override
   public void onDisable() {
      ClientLog.debug(this.getName(), "Disabled: native model facing restored");
   }

   @Override
   public void onTick() {
      this.floatValue2 = this.floatValue;
      this.floatValue = MathHelper.wrapDegrees(this.floatValue + this.speed.getValue().floatValue() / 20.0F * (this.direction.is("Clockwise") ? 1 : -1));
   }

   public float renderYaw(float f, float f2) {
      if (this.isEnabled()) {
         return this.isThirdPerson() ? MathHelper.wrapDegrees(MathHelper.lerpAngleDegrees(f2, this.floatValue2, this.floatValue)) : f;
      } else {
         return f;
      }
   }

   public float bodyYaw(float f3) {
      if (this.isEnabled()) {
         return this.isThirdPerson() ? 0.0F : f3;
      } else {
         return f3;
      }
   }

   private boolean isThirdPerson() {
      if (!this.isRuntimeActive() || mc == null || mc.player == null) {
         return false;
      } else if (mc.options != null && !mc.options.getPerspective().isFirstPerson()) {
         Screen screen2 = mc.currentScreen;
         return screen2 == null || screen2 instanceof ChatScreen;
      } else {
         return false;
      }
   }
}
