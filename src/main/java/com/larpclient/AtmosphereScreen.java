package com.larpclient;

public interface AtmosphereScreen {
   default MenuAtmosphere atmosphere() {
      return LarpClient.getInstance().getProfileManager().getX().menuAtmosphere;
   }

   default boolean dimAtmosphere() {
      return false;
   }
}
