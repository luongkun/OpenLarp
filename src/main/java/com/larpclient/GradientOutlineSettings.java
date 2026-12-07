package com.larpclient;

import com.larpclient.module.ColorSetting;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.util.List;
import java.util.function.Consumer;

public final class GradientOutlineSettings {
   public final ColorSetting z = new ColorSetting("Color 1", "First gradient color", -16738561);
   public final ColorSetting color2 = new ColorSetting("Color 2", "Second gradient color", -16111496);
   public final NumberSetting lineWidth = number("Line Width", "Outline radius in screen pixels", 2.0, 1.0, 8.0, 0.5);
   public final NumberSetting outlineOpacity = number("Outline Opacity", "Silhouette border opacity", 1.0, 0.0, 1.0, 0.05);
   public final NumberSetting fillOpacity = number("Fill Opacity", "Gradient inside the silhouette", 0.25, 0.0, 1.0, 0.05);
   public final NumberSetting glowRadius = number("Glow Radius", "Gaussian halo radius in pixels", 12.0, 0.0, 32.0, 1.0);
   public final NumberSetting y = number("Glow Intensity", "Soft halo strength", 0.75, 0.0, 1.0, 0.05);
   public final NumberSetting speed = number("Speed", "Gradient cycles per second", 0.5, 0.0, 3.0, 0.1);
   public final NumberSetting gradientScale = number("Gradient Scale", "Gradient repetitions across the screen", 1.0, 0.25, 4.0, 0.25);
   private final GradientOutlineSettings.GradientClock gradientClock = new GradientOutlineSettings.GradientClock();

   public GradientOutlineSettings(Consumer<Setting<?>> consumer) {
      for (Setting setting : List.of(
         this.z, this.color2, this.lineWidth, this.outlineOpacity, this.fillOpacity, this.glowRadius, this.y, this.speed, this.gradientScale
      )) {
         consumer.accept(setting);
      }

      this.glowRadius.visibleWhen(() -> this.y.getValue() > 0.0);
   }

   private static NumberSetting number(String text, String text2, double d, double d2, double d3, double d4) {
      return new NumberSetting(text, text2, d, d2, d3, d4);
   }

   public List<Setting<?>> getZ() {
      return List.of(this.z, this.color2);
   }

   public List<Setting<?>> outlineSettings() {
      return List.of(this.lineWidth, this.outlineOpacity, this.fillOpacity);
   }

   public List<Setting<?>> getGlowRadius() {
      return List.of(this.glowRadius, this.y);
   }

   public List<Setting<?>> getSpeed() {
      return List.of(this.speed, this.gradientScale);
   }

   public GradientOutlineSettings.Snapshot snapshot(boolean flag) {
      return new GradientOutlineSettings.Snapshot(
         this.z.getValue(),
         this.color2.getValue(),
         this.lineWidth.getValue().floatValue(),
         this.gradientScale.getValue().floatValue(),
         this.fillOpacity.getValue().floatValue(),
         this.outlineOpacity.getValue().floatValue(),
         this.glowRadius.getValue().floatValue(),
         this.y.getValue().floatValue(),
         this.gradientClock.phase(RenderClock.getTime(), this.speed.getValue()),
         flag
      );
   }

   public void tick() {
      this.gradientClock.tick();
   }

   public static final class GradientClock {
      private double doubleValue = Double.NaN;
      private double doubleValue2;

      public float phase(double d5, double d6) {
         if (Double.isFinite(d5) && Double.isFinite(d6)) {
            if (Double.isFinite(this.doubleValue) && d5 >= this.doubleValue) {
               this.doubleValue2 = (this.doubleValue2 + (d5 - this.doubleValue) * Math.max(0.0, d6)) % 1.0;
            }

            this.doubleValue = d5;
            return (float)this.doubleValue2;
         } else {
            return (float)this.doubleValue2;
         }
      }

      public void tick() {
         this.doubleValue = Double.NaN;
         this.doubleValue2 = 0.0;
      }
   }

   public record Snapshot(
      int color1, int color2, float lineWidth, float scale, float fill, float outline, float radius, float intensity, float phase, boolean entityColor
   ) {
      public boolean glowing() {
         return this.radius > 0.0F && this.intensity > 0.0F;
      }
   }
}
