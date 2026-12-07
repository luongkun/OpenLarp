package com.larpclient.mixin;

import com.larpclient.AtmosphereScreen;
import com.larpclient.ClickGuiScreen;
import com.larpclient.ClientLog;
import com.larpclient.ClientPreferences;
import com.larpclient.ClientTitleScreen;
import com.larpclient.GuiTextureDrawing;
import com.larpclient.GuiTheme;
import com.larpclient.LarpClient;
import com.larpclient.MenuNebulaRenderer;
import com.larpclient.MenuPopupHost;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Screen.class})
public abstract class ScreenMixin {
   @Unique
   private boolean flag;

   @Redirect(
      method = {"renderWithTooltip(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screen/Screen;renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V"
      )}
   )
   private void redirectRenderWithTooltip(Screen screen2, DrawContext context, int i, int i2, float f) {
      boolean flag2 = screen2 instanceof LevelLoadingScreen;
      if ((MinecraftClient.getInstance().world == null || flag2) && !(screen2 instanceof ChatScreen) && isClientScreen(screen2)) {
         if (flag2 && !this.flag) {
            this.flag = true;
            ClientLog.debug("Menu", "Terrain loading uses the shared custom menu background");
         }

         boolean flag3 = screen2 instanceof MenuPopupHost menuPopupHost && menuPopupHost.larpDrawingMenuPopup();
         if (flag3) {
            context.getMatrices().pushMatrix();
            context.getMatrices().mul(MenuPopupHost.frameFor(screen2).matrix(screen2.width / 2.0, screen2.height / 2.0).invert());
         }

         try {
            ClientPreferences clientPreferences = LarpClient.getInstance().getProfileManager().getX();
            if (screen2 instanceof AtmosphereScreen atmosphereScreen) {
               MenuNebulaRenderer.render(context, screen2.width, screen2.height, atmosphereScreen.atmosphere(), atmosphereScreen.dimAtmosphere(), clientPreferences.flag);
            } else {
               MenuNebulaRenderer.render(context, screen2.width, screen2.height, clientPreferences.menuAtmosphere, screen2.deferSubtitles(), clientPreferences.flag);
            }

            MinecraftClient.getInstance().inGameHud.renderDeferredSubtitles();
         } finally {
            if (flag3) {
               context.getMatrices().popMatrix();
            }
         }
      } else {
         screen2.renderBackground(context, i, i2, f);
      }
   }

   @Unique
   private static boolean isClientScreen(Screen screen3) {
      return ClientTitleScreen.isIntroEnabled() ? true : screen3.getClass().getName().startsWith("com.larpclient.") && !(screen3 instanceof ClickGuiScreen);
   }

   @Inject(
      method = {"renderBackgroundTexture(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/util/Identifier;IIFFII)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onRenderBackgroundTexture(
      DrawContext context2, Identifier id, int i3, int i4, float f2, float f3, int i5, int i6, CallbackInfo callbackInfo
   ) {
      if (MinecraftClient.getInstance().world == null && ClientTitleScreen.isIntroEnabled()) {
         GuiTextureDrawing.fill(context2, i3, i4, i5, i6, GuiTheme.intValue9);
         callbackInfo.cancel();
      }
   }
}
