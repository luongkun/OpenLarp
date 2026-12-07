package com.larpclient;

import com.mojang.authlib.GameProfile;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.SkinTextures;

public final class AccountSkinPreview {
   private static final long LONG_VALUE = 10000000000L;
   private Supplier<SkinTextures> skinTexturesSupplier;
   private GameProfile gameProfile;
   private int intValue = -1;
   private SkinTextures skinTextures;
   private long longValue = -1L;

   public SkinTextures getSkinTextures() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      int i = BloomQuality.intValue;
      GameProfile gameProfile2 = client2.getGameProfile();
      if (this.skinTexturesSupplier == null || !gameProfile2.equals(this.gameProfile) || this.intValue != i) {
         if (this.gameProfile != null && !this.gameProfile.id().equals(gameProfile2.id())) {
            this.skinTextures = DefaultSkinHelper.getSkinTextures(gameProfile2);
            this.longValue = System.nanoTime();
            ClientLog.info("Accounts", "Game account changed; menu skin lookup restarted, native fallback shown until the texture loads");
         }

         this.gameProfile = gameProfile2;
         this.intValue = i;
         this.skinTexturesSupplier = client2.getSkinProvider().supplySkinTextures(this.gameProfile, false);
      }

      SkinTextures skinTextures2 = this.skinTexturesSupplier.get();
      if (this.longValue >= 0L) {
         this.onSkinReady(skinTextures2);
      }

      return skinTextures2;
   }

   private void onSkinReady(SkinTextures skinTextures3) {
      long l = System.nanoTime() - this.longValue;
      if (!skinTextures3.equals(this.skinTextures)) {
         ClientLog.info("Accounts", "Switched account skin ready after {} ms", l / 1000000L);
         this.longValue = -1L;
      } else if (l > 10000000000L) {
         ClientLog.warn(
            "Accounts",
            "Switched account still shows the default skin after {} s; it has no custom skin or the skin service is unavailable",
            l / 1000000000L
         );
         this.longValue = -1L;
      }
   }

   public void render(DrawContext context, int i2, int i3, int i4) {
      PlayerSkinDrawer.draw(context, this.getSkinTextures(), i2, i3, i4, GuiScaleScope.apply(-1));
   }
}
