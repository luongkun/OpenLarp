package com.larpclient.mixin;

import com.larpclient.ActivationScreen;
import com.larpclient.ClientTitleScreen;
import com.larpclient.LarpClient;
import com.larpclient.ModuleSearchPanel;
import com.larpclient.SessionManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({TitleScreen.class})
public abstract class TitleScreenMixin extends Screen {
   protected TitleScreenMixin(Text text2) {
      super(text2);
   }

   @Inject(
      method = {"init()V"},
      at = {@At("TAIL")}
   )
   private void onInit(CallbackInfo callbackInfo) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      LarpClient.flag = true;
      if (SessionManager.isAuthorized() && !ClientTitleScreen.isIntroEnabled()) {
         this.addDrawableChild(
            ButtonWidget.builder(Text.literal("Larp client"), arg -> client2.setScreen(ModuleSearchPanel.open(this))).dimensions(4, 4, 90, 20).build()
         );
      } else {
         client2.execute(() -> {
            if (client2.currentScreen instanceof TitleScreen) {
               if (!SessionManager.isAuthorized()) {
                  client2.setScreen(new ActivationScreen());
               } else if (ClientTitleScreen.isIntroEnabled()) {
                  client2.setScreen(new ClientTitleScreen());
               }
            }
         });
      }
   }
}
