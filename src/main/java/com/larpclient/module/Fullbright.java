package com.larpclient.module;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Fullbright extends Module {
   private final ModeSetting x = this.addSetting(new ModeSetting("Mode", "Brightness method", "Gamma", "Gamma", "NightVision"));
   private static boolean flag = false;
   private double doubleValue = 1.0;
   private String text = null;

   public Fullbright() {
      super("Fullbright", "Brighten dark areas", Category.RENDER, -1);
   }

   @Override
   public void onEnable() {
      flag = true;
      this.text = null;
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         String text2 = this.x.getValue();
         if (!text2.equals(this.text)) {
            this.restore(this.text);
            this.apply(text2);
            this.text = text2;
         }

         if ("NightVision".equals(this.text)) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
         } else if ("Gamma".equals(this.text)) {
            this.setGamma(16.0);
         }
      }
   }

   @Override
   public void onDisable() {
      flag = false;
      if ("Gamma".equals(this.text)) {
         this.setGamma(this.doubleValue);
      } else if (this.isInGame()) {
         this.restore(this.text);
      }

      this.text = null;
   }

   private void apply(String text3) {
      if ("Gamma".equals(text3)) {
         this.doubleValue = mc.options.getGamma().getValue();
         this.setGamma(16.0);
      }
   }

   private void restore(String text4) {
      if (text4 != null) {
         if ("Gamma".equals(text4)) {
            this.setGamma(this.doubleValue);
         } else if ("NightVision".equals(text4)) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
         }
      }
   }

   private void setGamma(double d) {
      mc.options.getGamma().value = d;
   }

   public static boolean isEnabledStatic() {
      return flag;
   }
}
