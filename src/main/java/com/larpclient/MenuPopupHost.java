package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

public interface MenuPopupHost {
   void larpOpenMenuPopup();

   MenuPopupController larpMenuPopup();

   boolean larpDrawingMenuPopup();

   static MenuPopupController controllerFor(Screen screen2) {
      return screen2 instanceof MenuPopupHost menuPopupHost ? menuPopupHost.larpMenuPopup() : null;
   }

   static MenuPopupAnimation.PopupFrame frameFor(Screen screen3) {
      if (MinecraftClient.getInstance().world != null) {
         return MenuPopupAnimation.PopupFrame.REST;
      } else {
         MenuPopupController menuPopupController = controllerFor(screen3);
         return menuPopupController == null ? MenuPopupAnimation.PopupFrame.REST : menuPopupController.getPopupFrame();
      }
   }

   static boolean isPanoramaEnabled() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      ClientPreferences clientPreferences = LarpClient.getInstance().getProfileManager().getX();
      return clientPreferences.flag && clientPreferences.speed != WorldTimePreset.Speed.STATIC && client2.options.getPanoramaSpeed().getValue() > 0.0;
   }
}
