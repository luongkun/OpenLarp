package com.larpclient.module;

import com.larpclient.AmbientEmitter;
import com.larpclient.ClientLog;
import com.larpclient.GuiTheme;

public final class AmbientParticles extends Module {
   private static AmbientParticles ambientParticles;
   public final ModeSetting style = this.addSetting(new ModeSetting("Style", "Flying world ambience", "Both", "Both", "Sparkles", "Comets"));
   public final NumberSetting radius = this.number("Radius", "Spawn region in blocks", 12.0, 4.0, 32.0, 1.0);
   public final NumberSetting x = this.number("Height", "Spawn region height in blocks", 10.0, 2.0, 24.0, 1.0);
   public final NumberSetting density = this.number("Density", "Sparkles per second; fills the region on enable", 160.0, 0.0, 512.0, 1.0);
   public final NumberSetting lifetime = this.number("Lifetime", "Sparkle lifetime in seconds", 5.0, 1.0, 8.0, 0.25);
   public final NumberSetting speed = this.number("Speed", "Motion multiplier; zero freezes flight", 1.5, 0.0, 6.0, 0.1);
   public final NumberSetting verticalTravel = this.number("Vertical Travel", "Peak-to-peak rise and fall in blocks", 3.0, 0.0, 8.0, 0.25);
   public final NumberSetting sidewaysTravel = this.number("Sideways Travel", "Peak-to-peak sideways motion in blocks", 2.5, 0.0, 8.0, 0.25);
   public final NumberSetting z = this.number("Motion Period", "Seconds per rise and fall at Speed 1", 5.0, 1.0, 12.0, 0.25);
   public final NumberSetting maximumParticles = this.number(
      "Maximum Particles", "Hard ambient sprite limit, independent of combat", 1536.0, 128.0, 2048.0, 64.0
   );
   public final NumberSetting size = this.number("Size", "Sparkle radius in blocks", 0.05, 0.015, 0.15, 0.005);
   public final NumberSetting cometCount = this.number("Comet Count", "Maximum simultaneous flying comets", 12.0, 0.0, 32.0, 1.0);
   public final NumberSetting trailLength = this.number("Trail Length", "Comet history in seconds", 0.8, 0.2, 2.0, 0.1);
   public final NumberSetting trailWidth = this.number("Trail Width", "Comet ribbon width in blocks", 0.025, 0.01, 0.08, 0.005);
   public final BooleanSetting themeColors = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme palette", true));
   public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Sparkles and comet heads", -1517057));
   public final ColorSetting tailColor = this.addSetting(new ColorSetting("Tail Color", "Custom comet tails and sparkle fade", -6794006));
   public final NumberSetting opacity = this.number("Opacity", "Ambient effect strength", 0.7, 0.1, 1.0, 0.05);
   public final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Shared world glow", true));
   private final AmbientEmitter ambientEmitter = new AmbientEmitter();

   private NumberSetting number(String text, String text2, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text, text2, d, d2, d3, d4));
   }

   public AmbientParticles() {
      super("Ambient Particles", "Add sparkles and comets around you", Category.VISUALS, -1);
      ambientParticles = this;
      this.density.visibleWhen(() -> !this.style.is("Comets"));
      this.lifetime.visibleWhen(() -> !this.style.is("Comets"));

      for (Setting setting : new Setting[]{this.cometCount, this.trailLength, this.trailWidth}) {
         setting.visibleWhen(() -> !this.style.is("Sparkles"));
      }

      this.z.visibleWhen(() -> this.verticalTravel.getValue() > 0.0 || this.sidewaysTravel.getValue() > 0.0);
      this.color.visibleWhen(() -> !this.themeColors.getValue());
      this.tailColor.visibleWhen(() -> !this.themeColors.getValue());
      this.themeColors.onChanged(arg -> ClientLog.info("Ambient Particles", "Theme colors: {}", arg));
      this.style.onChanged(arg2 -> this.clear());
   }

   public AmbientEmitter.Config getConfig() {
      return new AmbientEmitter.Config(
         !this.style.is("Comets"),
         !this.style.is("Sparkles"),
         this.radius.getValue(),
         this.x.getValue(),
         this.density.getValue(),
         this.lifetime.getValue(),
         this.speed.getValue(),
         this.size.getValue(),
         this.cometCount.getValue().intValue(),
         this.trailLength.getValue(),
         this.trailWidth.getValue(),
         this.themeColors.getValue() ? GuiTheme.intValue : this.color.getValue(),
         this.themeColors.getValue() ? GuiTheme.intValue2 : this.tailColor.getValue(),
         this.opacity.getValue(),
         this.bloom.getValue(),
         this.verticalTravel.getValue(),
         this.sidewaysTravel.getValue(),
         this.z.getValue(),
         this.maximumParticles.getValue().intValue()
      );
   }

   public static AmbientParticles getAmbientParticles() {
      return ambientParticles;
   }

   public AmbientEmitter getAmbientEmitter() {
      return this.ambientEmitter;
   }

   public void clear() {
      this.ambientEmitter.clear();
   }

   @Override
   public void onTick() {
      if (this.isInGame() && !mc.isPaused()) {
         this.ambientEmitter.spawn(mc.gameRenderer.getCamera().getCameraPos(), this.getConfig());
      }
   }

   @Override
   public void onEnable() {
      this.clear();
      ClientLog.info(
         "Ambient Particles",
         "Enabled {}; density={}/s; sprite limit={}; comets={}; vertical travel={} blocks",
         this.style.getValue(),
         this.density.getValue(),
         this.maximumParticles.getValue(),
         this.cometCount.getValue(),
         this.verticalTravel.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.clear();
   }
}
