package com.larpclient;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;

public final class ServerBrandMatcher {
   private static final List<String> STRINGS = List.of("paper", "purpur", "folia", "pufferfish", "leaves", "gale", "leaf");

   public static boolean matches(String text) {
      if (text == null) {
         return false;
      } else {
         String text2 = text.toLowerCase(Locale.ROOT);

         for (String text3 : STRINGS) {
            if (text2.contains(text3)) {
               return true;
            }
         }

         return false;
      }
   }

   public static String brand() {
      ClientPlayNetworkHandler clientPlayNetworkHandler = MinecraftClient.getInstance().getNetworkHandler();
      return clientPlayNetworkHandler == null ? null : clientPlayNetworkHandler.getBrand();
   }

   public static boolean isTarget() {
      return matches(brand());
   }

   private ServerBrandMatcher() {
   }
}
