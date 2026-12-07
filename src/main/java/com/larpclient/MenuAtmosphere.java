package com.larpclient;

public enum MenuAtmosphere {
   NEBULA("nebula", "Larp Nebula"),
   GOLDEN("golden-hour", "Golden Hour"),
   MIDNIGHT("midnight", "Midnight");

   public final String x;
   public final String text;

   private MenuAtmosphere(String text2, String text3) {
      this.x = text2;
      this.text = text3;
   }

   public static MenuAtmosphere fromName(String text4) {
      for (MenuAtmosphere menuAtmosphere : values()) {
         if (menuAtmosphere.x.equals(text4)) {
            return menuAtmosphere;
         }
      }

      return NEBULA;
   }
}
