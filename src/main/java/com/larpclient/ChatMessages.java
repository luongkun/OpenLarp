package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public final class ChatMessages {
   private ChatMessages() {
   }

   public static void show(Text text2, boolean flag) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.player != null) {
         if (flag) {
            client2.inGameHud.setOverlayMessage(text2, false);
         } else {
            client2.getMessageHandler().onGameMessage(text2, false);
         }
      }
   }
}
