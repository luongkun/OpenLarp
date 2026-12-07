package com.larpclient.module;

public class NoWeather extends Module {
   private static boolean flag = false;

   public NoWeather() {
      super("NoWeather", "Hide rain and snow", Category.RENDER, -1);
   }

   @Override
   public void onEnable() {
      flag = true;
   }

   @Override
   public void onDisable() {
      flag = false;
   }

   public static boolean isActive() {
      return flag;
   }
}
