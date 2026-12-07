package com.larpclient;

public final class RenderPassFlag {
   private static boolean flag;

   private RenderPassFlag() {
   }

   public static void setActive(boolean flag2) {
      flag = flag2;
   }

   public static boolean isActive() {
      return flag;
   }
}
