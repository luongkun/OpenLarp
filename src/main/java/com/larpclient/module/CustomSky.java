package com.larpclient.module;

import com.larpclient.RenderClock;
import com.larpclient.SkyEffectManager;
import com.larpclient.ThemePreset;
import java.util.List;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.dimension.DimensionType.Skybox;

public class CustomSky extends Module {
   private static CustomSky customSky;
   private final ModeSetting skyStyle = this.addSetting(new ModeSetting("Sky Style", "World sky effect", "Nebula", "Nebula", "Ocean", "Israel Flag"));
   private final NumberSetting animationSpeed = this.addSetting(
      new NumberSetting("Animation Speed", "Effect motion speed; zero freezes it", 0.5, 0.0, 2.0, 0.1)
   );
   private final BooleanSetting stars = this.addSetting(new BooleanSetting("Stars", "Keep a star field visible in the custom sky", true));
   private final NumberSetting starBrightness = this.addSetting(new NumberSetting("Star Brightness", "Star field brightness", 0.65, 0.0, 1.0, 0.05));
   private final BooleanSetting clouds = this.addSetting(new BooleanSetting("Clouds", "Show vanilla clouds", false));
   private final BooleanSetting matchFog = this.addSetting(new BooleanSetting("Match Fog", "Blend atmospheric fog into the horizon", true));
   private final NumberSetting fogDistance = this.addSetting(
      new NumberSetting("Fog Distance", "Multiplier of vanilla atmospheric distance", 1.0, 0.1, 10.0, 0.1)
   );
   private final NumberSetting nebulaBrightness = this.addSetting(new NumberSetting("Nebula Brightness", "Overall nebula exposure", 1.0, 0.2, 2.0, 0.05));
   private final NumberSetting nebulaSaturation = this.addSetting(new NumberSetting("Nebula Saturation", "Nebula color richness", 0.9, 0.0, 1.5, 0.05));
   private final NumberSetting nebulaIntensity = this.addSetting(new NumberSetting("Nebula Intensity", "Cloud and highlight strength", 0.85, 0.0, 1.5, 0.05));
   private final NumberSetting nebulaAnimationSpeed = this.addSetting(
      new NumberSetting("Nebula Animation Speed", "Cloud motion multiplier; zero freezes cloud motion", 1.0, 0.0, 3.0, 0.1)
   );
   private final ModeSetting nebulaMotion = this.addSetting(
      new ModeSetting("Nebula Motion", "Flowing clouds or the original slow drift", "Flow", "Flow", "Classic")
   );
   private final NumberSetting nebulaFlowStrength = this.number("Nebula Flow Strength", "Cloud deformation", 0.35, 0.0, 1.0, 0.05);
   private final NumberSetting nebulaScale = this.number("Nebula Scale", "Cloud pattern scale", 1.0, 0.5, 2.0, 0.05);
   private final ColorSetting nebulaColor = this.addSetting(new ColorSetting("Nebula Color", "Cloud artwork tint", -1));
   private final NumberSetting starDensity = this.addSetting(new NumberSetting("Star Density", "Procedural star field density", 0.45, 0.0, 1.0, 0.05));
   private final NumberSetting nebulaRotationSpeed = this.addSetting(
      new NumberSetting("Nebula Rotation Speed", "Degrees per second; zero stops rotation", 0.02, 0.0, 0.15, 0.01)
   );
   private final BooleanSetting showVanillaSun = this.addSetting(new BooleanSetting("Show Vanilla Sun", "Show Minecraft's sun", false));
   private final BooleanSetting showVanillaMoon = this.addSetting(new BooleanSetting("Show Vanilla Moon", "Show Minecraft's moon", false));
   private final BooleanSetting horizonBlend = this.addSetting(new BooleanSetting("Horizon Blend", "Subtle fade into the fog palette", true));
   private final NumberSetting exposure = this.number("Exposure", "Sky brightness", 1.0, 0.25, 2.0, 0.05);
   private final NumberSetting rotationSpeed = this.number("Rotation Speed", "Degrees per second", 0.02, -0.2, 0.2, 0.01);
   private final ModeSetting skyQuality = this.addSetting(
      new ModeSetting("Sky Quality", "Procedural noise and caustic detail", "High", "Low", "Medium", "High", "Ultra")
   );
   private final NumberSetting causticScale = this.number("Caustic Scale", "Size of the fluid light cells", 5.0, 2.0, 10.0, 0.25);
   private final NumberSetting causticIntensity = this.number("Caustic Intensity", "Brightness of converging light", 0.65, 0.0, 1.5, 0.05);
   private final NumberSetting causticDistortion = this.number("Caustic Distortion", "Fluid warping strength", 0.8, 0.0, 2.0, 0.1);
   private final ColorSetting oceanBaseColor = this.addSetting(new ColorSetting("Ocean Base Color", "Deep water color", -16635057));
   private final ColorSetting oceanHighlightColor = this.addSetting(new ColorSetting("Ocean Highlight Color", "Caustic light color", -12133155));
   private ThemePreset y;

   private NumberSetting number(String text, String text2, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text, text2, d, d2, d3, d4));
   }

   public ModeSetting getSkyStyle() {
      return this.skyStyle;
   }

   public List<Setting<?>> styleSettings() {
      String text3 = this.getStyle();

      return switch (text3) {
         case "Nebula" -> List.of(
            this.nebulaBrightness,
            this.nebulaSaturation,
            this.nebulaIntensity,
            this.nebulaMotion,
            this.nebulaAnimationSpeed,
            this.nebulaFlowStrength,
            this.nebulaScale,
            this.nebulaColor,
            this.nebulaRotationSpeed
         );
         case "Ocean" -> List.of(this.causticScale, this.causticIntensity, this.causticDistortion, this.oceanBaseColor, this.oceanHighlightColor);
         default -> List.of();
      };
   }

   public List<Setting<?>> nebulaSettings() {
      return List.of(
         this.nebulaBrightness,
         this.nebulaSaturation,
         this.nebulaIntensity,
         this.nebulaColor,
         this.causticIntensity,
         this.oceanBaseColor,
         this.oceanHighlightColor,
         this.exposure
      );
   }

   public List<Setting<?>> sunMoonSettings() {
      return List.of(this.animationSpeed, this.nebulaMotion, this.nebulaAnimationSpeed, this.nebulaRotationSpeed, this.rotationSpeed);
   }

   public List<Setting<?>> atmosphereSettings() {
      return List.of(
         this.stars,
         this.starBrightness,
         this.starDensity,
         this.clouds,
         this.showVanillaSun,
         this.showVanillaMoon,
         this.horizonBlend,
         this.matchFog,
         this.fogDistance
      );
   }

   public List<Setting<?>> motionSettings() {
      return List.of(this.nebulaFlowStrength, this.nebulaScale, this.causticScale, this.causticDistortion, this.skyQuality);
   }

   public String getStyle() {
      return this.skyStyle.getValue();
   }

   public float getAnimationSpeed() {
      return this.animationSpeed.getValue().floatValue();
   }

   public float getRotationSpeed() {
      return this.rotationSpeed.getValue().floatValue();
   }

   public float getExposure() {
      return this.exposure.getValue().floatValue();
   }

   public boolean isHorizonBlend() {
      return this.horizonBlend.getValue();
   }

   public float qualityLevel() {
      return this.skyQuality.getModes().indexOf(this.skyQuality.getValue());
   }

   public float getCausticScale() {
      return this.causticScale.getValue().floatValue();
   }

   public float getCausticIntensity() {
      return this.causticIntensity.getValue().floatValue();
   }

   public float getCausticDistortion() {
      return this.causticDistortion.getValue().floatValue();
   }

   public int getOceanBaseColor() {
      return this.oceanBaseColor.getValue();
   }

   public int getOceanHighlightColor() {
      return this.oceanHighlightColor.getValue();
   }

   public boolean isShowVanillaSun() {
      return this.showVanillaSun.getValue();
   }

   public boolean isShowVanillaMoon() {
      return this.showVanillaMoon.getValue();
   }

   public boolean hasSunMoon() {
      return !this.skyStyle.is("Israel Flag");
   }

   public boolean isSkyStyle() {
      return this.skyStyle.is("Nebula");
   }

   public float getNebulaBrightness() {
      return this.nebulaBrightness.getValue().floatValue();
   }

   public float getNebulaSaturation() {
      return this.nebulaSaturation.getValue().floatValue();
   }

   public float getNebulaIntensity() {
      return this.nebulaIntensity.getValue().floatValue();
   }

   public float getStarDensity() {
      return this.starDensity.getValue().floatValue();
   }

   public float getNebulaAnimationSpeed() {
      return this.nebulaAnimationSpeed.getValue().floatValue();
   }

   public float getNebulaRotationSpeed() {
      return this.nebulaRotationSpeed.getValue().floatValue();
   }

   public boolean isNebulaMotion() {
      return this.nebulaMotion.is("Flow");
   }

   public float getNebulaFlowStrength() {
      return this.nebulaFlowStrength.getValue().floatValue();
   }

   public float getNebulaScale() {
      return this.nebulaScale.getValue().floatValue();
   }

   public int getNebulaColor() {
      return this.nebulaColor.getValue();
   }

   public CustomSky() {
      super("CustomSky", "Use animated custom skies", Category.VISUALS, -1);
      customSky = this;

      for (Setting setting : new Setting[]{
         this.nebulaBrightness,
         this.nebulaSaturation,
         this.nebulaIntensity,
         this.nebulaAnimationSpeed,
         this.nebulaRotationSpeed,
         this.nebulaMotion,
         this.nebulaFlowStrength,
         this.nebulaScale,
         this.nebulaColor
      }) {
         setting.visibleWhen(this::isSkyStyle);
      }

      this.nebulaFlowStrength.visibleWhen(() -> this.isSkyStyle() && this.isNebulaMotion());

      for (Setting setting2 : new Setting[]{this.causticScale, this.causticIntensity, this.causticDistortion, this.oceanBaseColor, this.oceanHighlightColor}) {
         setting2.visibleWhen(() -> this.skyStyle.is("Ocean"));
      }

      this.animationSpeed.visibleWhen(() -> this.skyStyle.is("Ocean"));
      this.rotationSpeed.visibleWhen(() -> !this.isSkyStyle());
      this.exposure.visibleWhen(() -> !this.isSkyStyle());
      this.horizonBlend.visibleWhen(() -> !this.isSkyStyle());
      this.skyQuality.visibleWhen(() -> this.skyStyle.is("Ocean"));
      this.stars.visibleWhen(this::isSkyStyle);
      this.starBrightness.visibleWhen(() -> this.stars.isVisible() && this.stars.getValue());
      this.starDensity.visibleWhen(this.starBrightness::isVisible);
   }

   @Override
   public void onEnable() {
      SkyEffectManager.requestReload();
   }

   public static CustomSky getCustomSky() {
      return customSky;
   }

   public static boolean isActive() {
      if (customSky != null && customSky.isEnabled()) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         return customSky != null
            && customSky.isOperational()
            && SkyEffectManager.needsInit(customSky.getStyle())
            && client2.world != null
            && client2.world.getDimension().skybox() == Skybox.OVERWORLD
            && client2.gameRenderer.getCamera().getSubmersionType() == CameraSubmersionType.NONE;
      } else {
         return false;
      }
   }

   private ThemePreset preset(int i, int i2) {
      if (this.y == null || this.y.zenith() != i || this.y.horizon() != i2) {
         this.y = new ThemePreset(i, i2);
      }

      return this.y;
   }

   public ThemePreset getThemePreset() {
      if (this.skyStyle.is("Ocean")) {
         return this.preset(this.oceanBaseColor.getValue(), this.oceanBaseColor.getValue());
      } else {
         return this.skyStyle.is("Israel Flag") ? this.preset(-1, -1) : this.preset(this.tint(-16251885), this.tint(-15265755));
      }
   }

   private int tint(int i3) {
      float f = i3 >> 16 & 0xFF;
      float f2 = i3 >> 8 & 0xFF;
      float f3 = i3 & 0xFF;
      float f4 = f * 0.2126F + f2 * 0.7152F + f3 * 0.0722F;
      float f5 = this.getNebulaSaturation();
      float f6 = this.getNebulaBrightness();
      int i4 = (int)Math.clamp((f4 + (f - f4) * f5) * f6, 0.0F, 255.0F);
      int i5 = (int)Math.clamp((f4 + (f2 - f4) * f5) * f6, 0.0F, 255.0F);
      int i6 = (int)Math.clamp((f4 + (f3 - f4) * f5) * f6, 0.0F, 255.0F);
      return 0xFF000000 | i4 << 16 | i5 << 8 | i6;
   }

   public float animationTime() {
      return (float)(RenderClock.getTime() * this.animationSpeed.getValue());
   }

   public float flagBrightness() {
      return !this.skyStyle.is("Israel Flag") && this.stars.getValue() ? this.starBrightness.getValue().floatValue() : 0.0F;
   }

   public boolean isClouds() {
      return this.clouds.getValue();
   }

   public boolean isMatchFog() {
      return this.matchFog.getValue();
   }

   public float getFogDistance() {
      return this.fogDistance.getValue().floatValue();
   }
}
