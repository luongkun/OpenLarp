package com.larpclient.module;

import com.larpclient.AppearanceAssets;

public final class LARP extends Module {
   private static LARP lARP;
   public final BooleanSetting shareAppearance = this.addSetting(new BooleanSetting("Share Appearance", "Retired sharing preference", false));
   public final BooleanSetting receiveCosmetics = this.addSetting(new BooleanSetting("Receive Cosmetics", "Retired receive preference", true));

   public LARP() {
      super("LARP", "Copy a skin, cape and name locally", Category.PLAYER, -1);
      this.shareAppearance.visibleWhen(() -> false);
      this.receiveCosmetics.visibleWhen(() -> false);
      lARP = this;
   }

   public static LARP getLARP() {
      return lARP;
   }

   @Override
   public void onEnable() {
      AppearanceAssets.load();
   }

   @Override
   public void onDisable() {
      AppearanceAssets.clear();
   }

   @Override
   public String getStatus() {
      return (AppearanceAssets.text.isEmpty() ? "" : AppearanceAssets.text + " · ") + AppearanceAssets.y;
   }
}
