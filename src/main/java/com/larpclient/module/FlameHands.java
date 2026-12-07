package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.FlameParticles;
import java.util.List;
import java.util.Locale;

public final class FlameHands extends Module {
   private static FlameHands x;
   public final ModeSetting hands = this.addSetting(new ModeSetting("Hands", "Hands that emit flames", "Both", "Both", "Main Only", "Off Only"));
   public final ModeSetting renderMode = this.addSetting(new ModeSetting("Render Mode", "Reference particle texture", "Bloom", "Bloom", "Glow"));
   public final ModeSetting colorMode = this.addSetting(new ModeSetting("Color Mode", "Particle color animation", "Static", "Static", "Gradient", "Rainbow"));
   public final ColorSetting primaryColor = this.addSetting(new ColorSetting("Primary Color", "Color at emission", -45036));
   public final ColorSetting secondaryColor = this.addSetting(new ColorSetting("Secondary Color", "Gradient destination", -14336));
   public final NumberSetting size = this.addSetting(numberSetting("Size", "Particle diameter", 0.25, 0.05, 0.8, 0.01));
   public final NumberSetting z = this.addSetting(numberSetting("Density", "Particles emitted per second per hand", 100.0, 10.0, 300.0, 5.0));
   public final NumberSetting lifetime = this.addSetting(numberSetting("Lifetime", "Particle life in seconds", 0.35, 0.1, 2.0, 0.05));
   public final NumberSetting buoyancy = this.addSetting(numberSetting("Buoyancy", "Upward acceleration", 0.5, 0.0, 2.0, 0.05));
   public final NumberSetting turbulence = this.addSetting(numberSetting("Turbulence", "Random swirling motion", 0.3, 0.0, 1.0, 0.05));
   public final NumberSetting inertiaLag = this.addSetting(numberSetting("Inertia Lag", "Response to camera and player movement", 0.5, 0.0, 1.0, 0.05));
   public final BooleanSetting onlyWhenHolding = this.addSetting(new BooleanSetting("Only When Holding", "Emit only from hands holding an item", false));

   private static NumberSetting numberSetting(String text, String text2, double d, double d2, double d3, double d4) {
      return new NumberSetting(text, text2, d, d2, d3, d4) {
         @Override
         public String getDisplayName() {
            return text.equals("Inertia Lag") ? "Inertia/Lag" : text;
         }

         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, d4 >= 1.0 ? "%.0f" : "%.2f", this.getValue());
         }
      };
   }

   public FlameHands() {
      super("Flame Hands", "Animated flames attached to first-person hands", Category.VISUALS, -1);
      x = this;
      this.primaryColor.visibleWhen(() -> !this.colorMode.is("Rainbow"));
      this.secondaryColor.visibleWhen(() -> this.colorMode.is("Gradient"));
      this.hands.onChanged(arg -> FlameParticles.reset());
      this.onlyWhenHolding.onChanged(arg -> FlameParticles.reset());
   }

   public static FlameHands getX() {
      return x;
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.hands, this.onlyWhenHolding, this.renderMode, this.size, this.z, this.lifetime);
   }

   public List<Setting<?>> paletteSettings() {
      return List.of(this.colorMode, this.primaryColor, this.secondaryColor);
   }

   public List<Setting<?>> motionSettings() {
      return List.of(this.buoyancy, this.turbulence, this.inertiaLag);
   }

   public boolean isHandEnabled(boolean flag, boolean flag2) {
      return this.isEnabled()
         ? (!this.onlyWhenHolding.getValue() || flag2) && (!this.hands.is("Main Only") || flag) && (!this.hands.is("Off Only") || !flag)
         : false;
   }

   public FlameParticles.Snapshot snapshot() {
      return new FlameParticles.Snapshot(
         this.size.getValue().floatValue(),
         this.z.getValue().floatValue(),
         this.lifetime.getValue().floatValue(),
         this.buoyancy.getValue().floatValue(),
         this.turbulence.getValue().floatValue(),
         this.inertiaLag.getValue().floatValue(),
         this.primaryColor.getValue(),
         this.secondaryColor.getValue(),
         this.colorMode.getValue()
      );
   }

   @Override
   public void onEnable() {
      FlameParticles.reset();
      ClientLog.debug("FlameHands", "Activated hand-attached reference particles");
   }

   @Override
   public void onDisable() {
      FlameParticles.reset();
      ClientLog.debug("FlameHands", "Cleared both hand particle histories");
   }

   @Override
   public void onTick() {
      FlameParticles.tick();
   }
}
