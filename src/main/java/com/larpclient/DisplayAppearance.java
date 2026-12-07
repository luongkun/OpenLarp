package com.larpclient;

import com.larpclient.module.LARP;
import com.larpclient.module.NameChanger;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo.TextureAsset;
import net.minecraft.util.AssetInfo.TextureAssetInfo;

public final class DisplayAppearance {
   public static AppearanceOverrides.Appearance appearanceFor(UUID uuid) {
      LARP lARP = LARP.getLARP();
      return lARP != null && lARP.isOperational() ? AppearanceOverrides.forPlayer(uuid, MinecraftClient.getInstance().getSession().getUuidOrNull()) : null;
   }

   public static SkinTextures skinFor(UUID uuid2, SkinTextures skinTextures) {
      AppearanceOverrides.Appearance appearance = appearanceFor(uuid2);
      return appearance == null
         ? skinTextures
         : new SkinTextures(
            (TextureAsset)(appearance.skin() == null ? skinTextures.body() : new TextureAssetInfo(appearance.skin(), appearance.skin())),
            (TextureAsset)(appearance.hideCape() ? null : (appearance.cape() == null ? skinTextures.cape() : new TextureAssetInfo(appearance.cape(), appearance.cape()))),
            (TextureAsset)(appearance.hideCape() ? null : (appearance.cape() == null ? skinTextures.elytra() : new TextureAssetInfo(appearance.cape(), appearance.cape()))),
            appearance.skin() == null ? skinTextures.model() : (appearance.slim() ? PlayerSkinType.SLIM : PlayerSkinType.WIDE),
            skinTextures.secure()
         );
   }

   public static String displayNameOr(UUID uuid3, String text) {
      String text2 = displayNameOf(uuid3);
      return text2.isEmpty() ? text : text2;
   }

   public static String displayNameOf(UUID uuid4) {
      NameChanger nameChanger = NameChanger.getNameChanger();
      String text3 = nameChanger == null ? "" : nameChanger.customName();
      if (!text3.isEmpty()) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         if (uuid4.equals(client2.getSession().getUuidOrNull()) || client2.player != null && uuid4.equals(client2.player.getUuid())) {
            return text3;
         }
      }

      AppearanceOverrides.Appearance appearance2 = appearanceFor(uuid4);
      return appearance2 == null ? "" : appearance2.name();
   }

   public static boolean isActive() {
      LARP lARP2 = LARP.getLARP();
      NameChanger nameChanger2 = NameChanger.getNameChanger();
      return lARP2 != null && lARP2.isOperational() || nameChanger2 != null && nameChanger2.isOperational();
   }
}
