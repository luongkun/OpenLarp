package com.larpclient.module;

import com.larpclient.GuiTheme;
import com.larpclient.HandEffectRenderer;
import com.larpclient.RenderClock;
import java.awt.Color;
import java.util.List;
import java.util.Locale;

public final class EchoHand extends Module {
   private static EchoHand echoHand;
   public final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "History material", "Echo Trail", "Echo Trail", "Flame"));
   public final BooleanSetting echoTrail = this.addSetting(new BooleanSetting("Echo Trail", "Enable the echo trail material", true));
   public final NumberSetting strength = this.materialSetting("Strength", 0.75, 0.05, 1.5, 0.05, false);
   public final NumberSetting radius = this.materialSetting("Radius", 11.0, 2.0, 28.0, 0.5, false);
   public final NumberSetting trail = this.materialSetting("Trail", 0.84, 0.55, 0.96, 0.01, false);
   public final NumberSetting lag = this.materialSetting("Lag", 1.15, 0.0, 3.0, 0.05, false);
   public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Echo color and opacity", -924394030));
   public final BooleanSetting outsideOnly = this.addSetting(new BooleanSetting("Outside Only", "Keep echoes outside the current hand silhouette", true));
   public final ModeSetting flameColor = this.addSetting(new ModeSetting("Flame Color", "Flame color source", "Custom", "Custom", "Client", "Rainbow"));
   public final ColorSetting flameColorValue = this.addSetting(new ColorSetting("Flame Color Value", "Flame color and opacity", -419430401));
   public final NumberSetting flameStrength = this.materialSetting("Flame Strength", 0.85, 0.0, 2.0, 0.05, true);
   public final NumberSetting riseSpeed = this.materialSetting("Rise Speed", 0.0, 0.0, 2.0, 0.05, true);
   public final NumberSetting wobble = this.materialSetting("Wobble", 0.65, 0.0, 2.0, 0.05, true);
   public final NumberSetting length = this.materialSetting("Length", 0.95, 0.1, 2.5, 0.05, true);
   public final NumberSetting flameBrightness = this.materialSetting("Flame Brightness", 0.9, 0.0, 2.0, 0.05, true);
   public final NumberSetting width = this.materialSetting("Width", 1.0, 0.1, 3.0, 0.05, true);
   public final NumberSetting y = this.materialSetting("Fire", 1.0, 0.0, 3.0, 0.05, true);
   public final NumberSetting turbulence = this.materialSetting("Turbulence", 1.0, 0.0, 3.0, 0.05, true);
   public final BooleanSetting onlyItems = this.addSetting(new BooleanSetting("Only Items", "Require an item in either hand for the flame material", false));

   public EchoHand() {
      super("EchoHand", "Colored motion history around first-person hands and items", Category.RENDER, -1);
      echoHand = this;
      this.echoTrail.visibleWhen(() -> !this.isFlame());

      for (Setting setting : List.of(this.strength, this.radius, this.trail, this.lag, this.color, this.outsideOnly)) {
         setting.visibleWhen(() -> !this.isFlame() && this.echoTrail.getValue());
      }

      this.flameColor.visibleWhen(this::isFlame);
      this.flameColorValue.visibleWhen(() -> this.isFlame() && this.flameColor.getValue().equals("Custom"));
      this.onlyItems.visibleWhen(this::isFlame);
      this.mode.onChanged(arg -> HandEffectRenderer.close());
      this.echoTrail.onChanged(arg -> HandEffectRenderer.close());
   }

   private NumberSetting materialSetting(String text, double d, double d2, double d3, double d4, boolean flag) {
      NumberSetting numberSetting = this.addSetting(new NumberSetting(text, text + " of the history material", d, d2, d3, d4) {
         @Override
         public String getValueAsString() {
            return String.format(Locale.ROOT, d4 >= 0.5 ? "%.1f" : "%.2f", this.getValue());
         }
      });
      numberSetting.visibleWhen(() -> this.isFlame() == flag);
      return numberSetting;
   }

   public boolean isFlame() {
      return this.mode.getValue().equals("Flame");
   }

   public List<Setting<?>> modeSettings() {
      return List.of(this.mode, this.echoTrail, this.onlyItems);
   }

   public List<Setting<?>> colorSettings() {
      return List.of(
         this.strength, this.color, this.outsideOnly, this.flameColor, this.flameColorValue, this.flameStrength, this.flameBrightness, this.length, this.width
      );
   }

   public List<Setting<?>> trailSettings() {
      return List.of(this.radius, this.trail, this.lag, this.riseSpeed, this.wobble, this.y, this.turbulence);
   }

   public static EchoHand getEchoHand() {
      return echoHand;
   }

   public int color() {
      if (!this.isFlame()) {
         return this.color.getValue();
      } else {
         String text2 = this.flameColor.getValue();

         return switch (text2) {
            case "Client" -> -436207616 | GuiTheme.intValue & 16777215;
            case "Rainbow" -> -436207616 | Color.HSBtoRGB((float)(RenderClock.getTime() / 4.0 % 1.0), 0.72F, 1.0F) & 16777215;
            default -> this.flameColorValue.getValue();
         };
      }
   }

   @Override
   public void onDisable() {
      HandEffectRenderer.close();
   }

   @Override
   public void onTick() {
      HandEffectRenderer.cleanup();
   }
}
