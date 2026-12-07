package com.larpclient.module;

import com.larpclient.CinematicQuality;
import com.larpclient.ClientLog;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.HalloweenWorldEffects;
import com.larpclient.SharedRenderEffects;
import com.larpclient.SkyEffectManager;
import com.larpclient.WeaponTrailRenderer;
import com.larpclient.WorldEffect;
import java.util.List;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.world.dimension.DimensionType.Skybox;

public final class Halloween extends Module implements WorldEffect {
   private static Halloween halloween;
   private final ModeSetting intensity = this.addSetting(
      new ModeSetting("Intensity", "A coordinated After Dark preset", "Balanced", "Subtle", "Balanced", "Cinematic")
   );
   private final BooleanSetting harvestMoon = this.toggle("Harvest Moon", "Amber moon and midnight atmosphere");
   private final BooleanSetting cinderfall = this.toggle("Cinderfall", "Sparse drifting ash and embers outdoors");
   private final BooleanSetting hauntedCombat = this.toggle("Haunted Combat", "Spectral hit accents and native weapon trails");
   private final BooleanSetting soulHarvest = this.toggle("Soul Harvest", "An intact pumpkin flattens the defeated player and sends out a ground shockwave");
   private final BooleanSetting afterDarkMenu = this.addSetting(new BooleanSetting("After Dark Menu", "Use the Halloween logo in menus and ClickGUI", true) {
      @Override
      public String getDisplayName() {
         return "Menu Logo";
      }
   });
   private HalloweenWorldEffects halloweenWorldEffects;

   public Halloween() {
      super("Halloween", "After Dark: harvest moon, drifting cinders and spectral combat", Category.VISUALS, -1);
      halloween = this;
      this.intensity.onChanged(arg -> {
         this.clear();
         if (this.isRuntimeActive() && this.hauntedCombat.getValue()) {
            refreshTrails();
         }

         ClientLog.info("Halloween", "Intensity changed: {}", arg);
      });
      this.cinderfall.onChanged(arg -> {
         if (this.halloweenWorldEffects != null) {
            this.halloweenWorldEffects.clearCinders();
         }
      });
      this.hauntedCombat.onChanged(arg -> {
         if (this.halloweenWorldEffects != null) {
            this.halloweenWorldEffects.clearBurst();
         }

         if (this.isRuntimeActive()) {
            refreshTrails();
         }
      });
      this.soulHarvest.onChanged(arg -> {
         if (this.isRuntimeActive()) {
            refreshKillFx();
         }
      });
      this.harvestMoon.onChanged(arg -> {
         if (this.isRuntimeActive()) {
            SkyEffectManager.requestReload();
         }
      });
   }

   private BooleanSetting toggle(String text, String text2) {
      return this.addSetting(new BooleanSetting(text, text2, true));
   }

   public static Halloween getHalloween() {
      return halloween;
   }

   public CinematicQuality intensity() {
      return CinematicQuality.fromName(this.intensity.getValue());
   }

   public List<Setting<?>> getIntensity() {
      return List.of(this.intensity);
   }

   public List<Setting<?>> effectSettings() {
      return List.of(this.harvestMoon, this.cinderfall, this.hauntedCombat, this.soulHarvest, this.afterDarkMenu);
   }

   public static boolean isReady() {
      return halloween != null && halloween.isEnabled()
         ? halloween != null && halloween.isRuntimeActive() && halloween.hauntedCombat.getValue() && SharedRenderEffects.needsInit("Halloween")
         : false;
   }

   public static boolean isActive() {
      return halloween != null && halloween.isEnabled() ? halloween != null && halloween.isRuntimeActive() && halloween.soulHarvest.getValue() : false;
   }

   public static boolean isOperationalStatic() {
      return halloween != null && halloween.isEnabled() ? halloween != null && halloween.isOperational() && halloween.afterDarkMenu.getValue() : false;
   }

   public static boolean isHarvestMoonVisible() {
      if (halloween == null || !halloween.isEnabled()) {
         return false;
      } else if (halloween != null && halloween.isRuntimeActive() && halloween.harvestMoon.getValue()) {
         MinecraftClient client2 = getMc();
         return client2.world != null
            && client2.player != null
            && client2.world.getDimension().skybox() == Skybox.OVERWORLD
            && client2.gameRenderer.getCamera().getSubmersionType() == CameraSubmersionType.NONE;
      } else {
         return false;
      }
   }

   public void onEntityDamage(EntityDamageS2CPacket entityDamageS2CPacket) {
      if (this.isEnabled() && isReady()) {
         this.getHalloweenWorldEffects().onDamage(getMc(), entityDamageS2CPacket, this.intensity());
      }
   }

   private HalloweenWorldEffects getHalloweenWorldEffects() {
      if (this.halloweenWorldEffects == null) {
         this.halloweenWorldEffects = new HalloweenWorldEffects();
      }

      return this.halloweenWorldEffects;
   }

   @Override
   public String effectName() {
      return "Halloween";
   }

   @Override
   public void tick(MinecraftClient client3) {
      if (this.isEnabled()) {
         this.getHalloweenWorldEffects().spawnAmbient(client3, this.intensity(), this.cinderfall.getValue(), isReady());
      }
   }

   @Override
   public void prepare(float f, CameraRenderState cameraRenderState) {
      if (this.isEnabled() && this.halloweenWorldEffects != null) {
         this.halloweenWorldEffects.tick(f, cameraRenderState, this.cinderfall.getValue(), isReady());
      }
   }

   @Override
   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag) {
      if (this.isEnabled() && this.halloweenWorldEffects != null) {
         this.halloweenWorldEffects.render(effectGeometryRenderer, flag, this.cinderfall.getValue(), isReady());
      }
   }

   @Override
   public boolean glowing() {
      return this.isEnabled() ? this.halloweenWorldEffects != null && this.halloweenWorldEffects.hasContent(this.cinderfall.getValue(), isReady()) : false;
   }

   @Override
   public boolean soft() {
      return this.halloweenWorldEffects != null && this.halloweenWorldEffects.hasParticles(this.cinderfall.getValue(), isReady());
   }

   private static void refreshTrails() {
      WeaponTrailRenderer.reset();
   }

   private static void refreshKillFx() {
      KillFX killFX = KillFX.getX();
      if (killFX != null) {
         killFX.reset();
      }
   }

   @Override
   public void clear() {
      if (this.halloweenWorldEffects != null) {
         this.halloweenWorldEffects.reset();
      }
   }

   public void onToggle(boolean flag2) {
      this.clear();
      if (this.isRuntimeActive()) {
         this.refresh();
      }

      if (!flag2) {
         this.disable();

         for (Setting setting : this.getSettings()) {
            setting.reset();
         }

         this.setKeyBind(-1);
      }
   }

   @Override
   public void onEnable() {
      this.clear();
      this.refresh();
      ClientLog.info("Halloween", "After Dark enabled: {}; sky, hit and finisher ownership is temporary", this.intensity.getValue());
   }

   @Override
   public void onDisable() {
      this.clear();
      this.refresh();
      ClientLog.info("Halloween", "After Dark disabled; seasonal state cleared, saved cosmetics retained");
   }

   private void refresh() {
      if (this.soulHarvest.getValue()) {
         refreshKillFx();
      }

      if (this.hauntedCombat.getValue()) {
         refreshTrails();
      }

      if (this.harvestMoon.getValue()) {
         SkyEffectManager.requestReload();
      }
   }
}
