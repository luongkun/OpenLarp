package com.larpclient.module;

import com.larpclient.BloomQuality;
import com.larpclient.ClientLog;
import com.larpclient.GuiTheme;
import com.larpclient.RenderClock;
import com.larpclient.ShaderFileSkyEffect;
import com.larpclient.SkyRenderContext;
import com.larpclient.SkyShaderPreset;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.world.dimension.DimensionType.Skybox;

public final class SkyShader extends Module {
   private static SkyShader skyShader;
   private final ModeSetting mode = this.addSetting(
      new ModeSetting(
         "Mode",
         "Larp sky shader",
         "Core Caustic",
         "Water",
         "Caustic",
         "Nebula",
         "Aurora",
         "Starfall",
         "BlackHole",
         "Plasma",
         "Voronoi",
         "Core Caustic",
         "Core Nebula",
         "Sunset",
         "Thunderstorm"
      )
   );
   private final NumberSetting speed = this.number("Speed", "Animation speed", 1.2, 0.1, 5.0, 0.1);
   private final NumberSetting scale = this.number("Scale", "Pattern scale", 5.0, 1.0, 20.0, 0.5);
   private final NumberSetting intensity = this.number("Intensity", "Pattern intensity", 0.01, 0.001, 0.05, 0.001);
   private final NumberSetting alpha = this.number("Alpha", "Sky opacity", 1.0, 0.3, 1.0, 0.05);
   private final BooleanSetting themeColor = this.addSetting(new BooleanSetting("Theme Color", "Use the client accent", true));
   private final ColorSetting customColor = this.addSetting(new ColorSetting("Custom Color", "Sky tint", -1));
   private final NumberSetting lightningRate = this.number("Lightning Rate", "How often lightning strikes", 1.0, 0.25, 3.0, 0.05);
   private final SkyRenderContext skyRenderContext = new SkyRenderContext();
   private final HashMap<String, ShaderFileSkyEffect> shaderFileSkyEffectByString = new HashMap<>();
   private final HashSet<String> stringSet = new HashSet<>();
   private int intValue = -1;
   private Object lock;
   private double doubleValue = Double.NaN;
   private String text;
   private boolean flag;
   private boolean flag2;
   private String text2;
   private String text3;
   private int intValue2;
   private float floatValue;
   private int intValue3;

   public SkyShader() {
      super("Sky Shader", "Show animated sky effects", Category.VISUALS, -1);
      skyShader = this;
      this.customColor.visibleWhen(() -> !this.themeColor.getValue());
      this.scale.visibleWhen(() -> !this.isOpaque() && !this.mode.is("BlackHole"));
      this.intensity.visibleWhen(() -> !this.isOpaque());
      this.alpha.visibleWhen(() -> !this.isOpaque());
      this.lightningRate.visibleWhen(() -> this.mode.is("Thunderstorm"));
   }

   private NumberSetting number(String text4, String text5, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text4, text5, d, d2, d3, d4));
   }

   public static SkyShader getSkyShader() {
      return skyShader;
   }

   public ModeSetting getMode() {
      return this.mode;
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.themeColor, this.customColor, this.intensity, this.alpha);
   }

   public List<Setting<?>> motionSettings() {
      return List.of(this.speed, this.scale, this.lightningRate);
   }

   private boolean isOpaque() {
      return this.mode.is("Core Caustic") || this.mode.is("Core Nebula") || this.mode.is("Sunset") || this.mode.is("Thunderstorm");
   }

   public int baseColor() {
      return this.themeColor.getValue() ? GuiTheme.intValue : this.customColor.getValue();
   }

   public float getSpeed() {
      return this.speed.getValue().floatValue();
   }

   public float getScale() {
      return this.scale.getValue().floatValue();
   }

   public float getIntensity() {
      return this.intensity.getValue().floatValue();
   }

   public float getLightningRate() {
      return this.lightningRate.getValue().floatValue();
   }

   public float alpha() {
      return this.isOpaque() ? 1.0F : this.alpha.getValue().floatValue();
   }

   public int color() {
      String text6 = this.mode.getValue();
      int i = this.baseColor();
      float f = this.getIntensity();
      if (!text6.equals(this.text3) || i != this.intValue2 || f != this.floatValue) {
         this.text3 = text6;
         this.intValue2 = i;
         this.floatValue = f;
         this.intValue3 = SkyShaderPreset.color(text6, i, f);
      }

      return this.intValue3;
   }

   public boolean isVisible() {
      if (!this.isEnabled()) {
         return false;
      } else {
         CustomSky customSky = CustomSky.getCustomSky();
         return this.isRuntimeActive()
            && this.isInGame()
            && (customSky == null || !customSky.isOperational())
            && getMc().world.getDimension().skybox() == Skybox.OVERWORLD
            && getMc().gameRenderer.getCamera().getSubmersionType() == CameraSubmersionType.NONE
            && (this.intValue != BloomQuality.intValue || !this.stringSet.contains(this.mode.getValue()));
      }
   }

   public void clearDirty() {
      this.flag2 = false;
   }

   public boolean isActive() {
      return this.isEnabled() ? this.flag2 && this.isVisible() && this.mode.getValue().equals(this.text2) : false;
   }

   @Override
   public void onEnable() {
      this.reset();
      ClientLog.info("SkyShader", "Enabled; mode={}; CustomSky takes precedence when enabled", this.mode.getValue());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   @Override
   public void onTick() {
      if (this.lock != getMc().world) {
         this.reset();
         this.lock = getMc().world;
      }

      CustomSky customSky2 = CustomSky.getCustomSky();
      int i2 = customSky2 != null && customSky2.isOperational() ? 1 : 0;
      if (i2 != 0 && !this.flag) {
         ClientLog.info("SkyShader", "CustomSky is enabled; Larp sky is suspended without changing either preference");
      }

      this.flag = i2 != 0;
      if (i2 != 0) {
         this.close();
         this.doubleValue = Double.NaN;
      }
   }

   public boolean render(Framebuffer framebuffer2) {
      if (!this.isEnabled()) {
         return false;
      } else {
         this.flag2 = false;
         if (!this.isVisible()) {
            return false;
         } else {
            String text7 = this.mode.getValue();

            boolean flag3;
            try {
               if (this.intValue != BloomQuality.intValue) {
                  this.reset();
                  this.intValue = BloomQuality.intValue;
                  this.lock = getMc().world;
               }

               if (!text7.equals(this.text)) {
                  this.doubleValue = Double.NaN;
                  this.text = text7;
                  ClientLog.info(
                     "SkyShader", "Rendering Larp shader {}; full-screen coverage, vanilla celestial/dark-disc/cloud suppression after success", text7
                  );
               }
               String text8 = switch (text7) {
                  case "Core Caustic" -> "core_caustic";
                  case "Core Nebula" -> "core_nebula";
                  default -> text7.toLowerCase(Locale.ROOT);
               };
               ShaderFileSkyEffect shaderFileSkyEffect = this.shaderFileSkyEffectByString.computeIfAbsent(text7, arg -> new ShaderFileSkyEffect(text8, this));
               double d5 = RenderClock.getTime();
               this.skyRenderContext.doubleValue = Double.isNaN(this.doubleValue) ? 0.0 : Math.clamp(d5 - this.doubleValue, 0.0, 0.1);
               this.doubleValue = d5;
               this.skyRenderContext.framebuffer = framebuffer2;
               shaderFileSkyEffect.render(this.skyRenderContext);
               this.flag2 = true;
               this.text2 = text7;
               return true;
            } catch (IOException | RuntimeException e) {
               this.stringSet.add(text7);
               this.close();
               ClientLog.error("SkyShader", text7 + " failed; vanilla sky until resource reload or disable/enable", e);
               flag3 = false;
            } finally {
               this.skyRenderContext.framebuffer = null;
            }

            return flag3;
         }
      }
   }

   private void close() {
      for (ShaderFileSkyEffect shaderFileSkyEffect2 : this.shaderFileSkyEffectByString.values()) {
         shaderFileSkyEffect2.close();
      }

      this.skyRenderContext.skyPalette.close();
   }

   public void reset() {
      this.flag2 = false;
      this.text2 = null;
      this.close();
      this.shaderFileSkyEffectByString.clear();
      this.stringSet.clear();
      this.intValue = -1;
      this.lock = null;
      this.text = null;
      this.doubleValue = Double.NaN;
      this.flag = false;
   }
}
