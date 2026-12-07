package com.larpclient;

public final class FloatingTextSettings {
   public int intValue = 32;
   public double doubleValue = 4.0;
   public double doubleValue2 = 14.0;
   public double doubleValue3 = -2.0;
   public double doubleValue4 = 7.0;
   public double doubleValue5 = 1.8;
   public double doubleValue6 = 1.0;
   public double doubleValue7 = 0.3;
   public double doubleValue8 = 5.0;
   public double doubleValue9 = 0.1;
   public double doubleValue10 = 1.0;
   public double doubleValue11 = 3.0;
   public double doubleValue12 = 1.2;
   public double doubleValue13 = 1.2;
   public double doubleValue14 = 24.0;
   public double doubleValue15 = 18.0;
   public double doubleValue16 = 28.0;
   public double doubleValue17 = 0.9;
   public double doubleValue18 = 0.35;
   public boolean flag = true;
   public boolean flag2 = false;
   public boolean flag3 = true;
   public int x = -2109441;
   public int intValue2 = -7873035;
   public FloatingTextSettings.Space z = FloatingTextSettings.Space.WORLD;
   public FloatingTextSettings.Orientation orientation = FloatingTextSettings.Orientation.BILLBOARD;
   public FloatingTextSettings.Spacing spacing = FloatingTextSettings.Spacing.UNIFORM;
   public FloatingTextSettings.Mood mood = FloatingTextSettings.Mood.CALM;
   public FloatingTextSettings.Weight weight = FloatingTextSettings.Weight.NORMAL;
   public FloatingTextSettings.ColorMode colorMode = FloatingTextSettings.ColorMode.GRADIENT;

   public double minDistance() {
      return Math.min(this.doubleValue, this.doubleValue2);
   }

   public double maxDistance() {
      return Math.max(this.doubleValue, this.doubleValue2);
   }

   public double minScale() {
      return Math.min(this.doubleValue3, this.doubleValue4);
   }

   public double maxScale() {
      return Math.max(this.doubleValue3, this.doubleValue4);
   }

   public static enum ColorMode {
      STATIC,
      GRADIENT,
      RAINBOW;
   }

   public static enum Mood {
      CALM,
      FLOATING,
      DREAMY,
      CHAOTIC,
      STATIC;
   }

   public static enum Orientation {
      BILLBOARD,
      FIXED,
      Y_AXIS_BILLBOARD;
   }

   public static enum Space {
      WORLD,
      PLAYER;
   }

   public static enum Spacing {
      UNIFORM,
      MOVEMENT_DIRECTION,
      LOOK_DIRECTION;
   }

   public static enum Weight {
      NORMAL,
      THROUGH_WALLS,
      SOFT_OCCLUSION;
   }
}
