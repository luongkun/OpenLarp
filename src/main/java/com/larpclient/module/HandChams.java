package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.GradientOutlineSettings;
import com.larpclient.HandChamsRenderer;

public final class HandChams extends Module {
   private static HandChams handChams;
   public final GradientOutlineSettings gradientOutlineSettings = new GradientOutlineSettings(var1 -> this.addSetting(var1));

   public HandChams() {
      super("Hand Chams", "Animated gradient outlines, fill and glow on your hands and held items", Category.RENDER, -1);
      handChams = this;
   }

   public static HandChams getHandChams() {
      return handChams;
   }

   @Override
   public void onEnable() {
      ClientLog.info("HandChams", "Echo gradient enabled for native hands and held items");
   }

   @Override
   public void onDisable() {
      HandChamsRenderer.close();
      this.gradientOutlineSettings.tick();
   }

   @Override
   public void onTick() {
      HandChamsRenderer.renderMask();
   }
}
