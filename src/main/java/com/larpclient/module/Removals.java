package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.VanillaEffectFilters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class Removals extends Module {
   private static Removals removals;
   private final Map<String, BooleanSetting> booleanSettingByString = new LinkedHashMap<>();

   public Removals() {
      super("Removals", "Hide screen effects and mute ambient sounds", Category.VISUALS, -1);
      removals = this;
      this.addToggle("hurtCam", "Hurt Cam", "Hide hurt camera shake", true);
      this.addToggle("scoreboard", "Scoreboard", "Hide the sidebar scoreboard", false);
      this.addToggle("bossBar", "Boss Bar", "Hide boss health bars", false);
      this.addToggle("portal", "Portal", "Hide the portal screen overlay", false);
      this.addToggle("fire", "Fire", "Hide the first-person fire overlay", false);
      this.addToggle("clip", "Clip", "Hide the in-wall overlay and third-person camera collision", false);
      this.addToggle("water", "Water", "Hide the underwater overlay and water fog", false);
      this.addToggle("nausea", "Nausea", "Hide nausea distortion and status-effect fog", false);
      this.addToggle("blindness", "Blindness", "Hide status-effect fog and nausea distortion", false);
      this.addToggle("darkness", "Darkness", "Hide status-effect fog and nausea distortion", false);
      this.addToggle("pumpkin", "Pumpkin", "Hide the carved pumpkin overlay", false);
      this.addToggle("fov", "FOV", "Hide dynamic field-of-view changes", false);
      this.addToggle("breakParticles", "Break Particles", "Hide block breaking and hit particles", false);
      this.addToggle("weather", "Weather", "Hide precipitation and rain splash particles", false);
      this.addToggle("glowing", "Glowing", "Hide vanilla glowing outlines", false);
      this.addToggle("lava", "Lava", "Hide lava fog", false);
      this.addToggle("beacon", "Beacon", "Mute beacon sounds", false);
      this.addToggle("weatherSound", "Weather Sound", "Mute rain and thunder sounds", false);
      this.addToggle("phantoms", "Phantoms", "Mute phantom sounds and parrot phantom imitations", false);
      this.addToggle("waterSound", "Water Sound", "Mute ambient underwater sounds", false);
      this.addToggle("lavaSound", "Lava Sound", "Mute lava bubbling and popping", false);
   }

   private void addToggle(String text, String text2, String text3, boolean flag) {
      this.booleanSettingByString.put(text, this.addSetting(new BooleanSetting(text, text3, flag) {
         @Override
         public String getDisplayName() {
            return text2;
         }
      }));
   }

   public List<Setting<?>> overlaySettings() {
      return VanillaEffectFilters.STRINGS.stream().<Setting<?>>map(this.booleanSettingByString::get).toList();
   }

   public List<Setting<?>> soundSettings() {
      return VanillaEffectFilters.STRINGS2.stream().<Setting<?>>map(this.booleanSettingByString::get).toList();
   }

   public static Removals getRemovals() {
      return removals;
   }

   public static boolean isHidden(String text4) {
      if (removals == null || !removals.isEnabled()) {
         return false;
      } else if (removals != null && removals.isRuntimeActive()) {
         BooleanSetting booleanSetting = removals.booleanSettingByString.get(text4);
         return booleanSetting != null && booleanSetting.getValue();
      } else {
         return false;
      }
   }

   public static boolean hidesScreenOverlay() {
      return removals != null && removals.isEnabled() ? VanillaEffectFilters.hidesScreenOverlay(Removals::isHidden) : false;
   }

   public static boolean hidesOverlay() {
      return removals != null && removals.isEnabled() ? VanillaEffectFilters.hidesOverlay(Removals::isHidden) : false;
   }

   public static boolean isMuted(String text5) {
      return removals != null && removals.isEnabled() ? VanillaEffectFilters.isMuted(text5, Removals::isHidden) : false;
   }

   @Override
   public void onEnable() {
      ClientLog.info(
         "Removals",
         "Enabled; selected={}; existing camera and weather preferences retained",
         this.booleanSettingByString.entrySet().stream().filter(arg -> arg.getValue().getValue()).map(Entry::getKey).toList()
      );
   }

   @Override
   public void onDisable() {
      ClientLog.info("Removals", "Disabled; native visual and sound decisions restored");
   }
}
