package com.larpclient;

import com.google.gson.JsonObject;
import java.util.UUID;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.Identifier;

public final class AppearanceOverrides {
   public static AppearanceOverrides.Appearance appearance;

   public static AppearanceOverrides.Appearance forPlayer(UUID uuid, UUID uuid2) {
      return uuid2.equals(uuid) ? appearance : null;
   }

   public static AppearanceOverrides.Appearance create(String text, AppearanceCodec appearanceCodec, NativeImage nativeImage, NativeImage nativeImage2) {
      return new AppearanceOverrides.Appearance(
         SkinImageValidation.register(text + "/skin", nativeImage),
         SkinImageValidation.register(text + "/cape", nativeImage2),
         appearanceCodec.slim(),
         appearanceCodec.hideCape(),
         appearanceCodec.name(),
         appearanceCodec.cosmetics()
      );
   }

   public static void clear() {
      if (appearance != null) {
         appearance.close();
      }

      appearance = null;
   }

   private AppearanceOverrides() {
   }

   public record Appearance(Identifier skin, Identifier cape, boolean slim, boolean hideCape, String name, JsonObject cosmetics) {
      void close() {
         SkinImageValidation.release(this.skin);
         SkinImageValidation.release(this.cape);
      }
   }
}
