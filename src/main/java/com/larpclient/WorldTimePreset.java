package com.larpclient;

import java.util.Locale;

public final class WorldTimePreset {
   private WorldTimePreset() {
   }

   public static String displayName(Enum<?> enumValue) {
      String text = enumValue.name().toLowerCase(Locale.ROOT);
      return Character.toUpperCase(text.charAt(0)) + text.substring(1);
   }

   public static String timeOfDay(double d) {
      return d < 0.25 ? "Morning" : (d < 0.5 ? "Midday" : (d < 0.75 ? "Sunset" : "Night"));
   }

   public static enum Season {
      SPRING,
      SUMMER,
      AUTUMN,
      WINTER;
   }

   public static enum Speed {
      HIGH(160),
      MEDIUM(100),
      LOW(48),
      STATIC(0);

      public final int intValue;

      private Speed(int i) {
         this.intValue = i;
      }
   }
}
