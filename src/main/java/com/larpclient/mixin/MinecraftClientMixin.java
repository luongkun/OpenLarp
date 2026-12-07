package com.larpclient.mixin;

import com.larpclient.ClickGuiScreen;
import com.larpclient.MenuPopupController;
import com.larpclient.MenuPopupHost;
import com.larpclient.module.WorldMenu;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MinecraftClient.class})
public abstract class MinecraftClientMixin {
   @Inject(
      method = {"setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"},
      at = {@At("HEAD")}
   )
   private void onSetScreen2(Screen screen2, CallbackInfo callbackInfo) {
      Screen screen3 = ((MinecraftClient)((MinecraftClient) (Object) this)).currentScreen;
      if (screen3 != screen2) {
         MenuPopupController menuPopupController = MenuPopupHost.controllerFor(screen3);
         if (menuPopupController != null) {
            menuPopupController.close();
         }
      }
   }

   @Inject(
      method = {"setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSetScreen(Screen screen4, CallbackInfo callbackInfo2) {
      if (screen4 instanceof ClickGuiScreen clickGuiScreen && WorldMenu.checkReplaced(clickGuiScreen)) {
         callbackInfo2.cancel();
         MinecraftClient client2 = (MinecraftClient)((MinecraftClient) (Object) this);
         if (client2.currentScreen != null) {
            client2.setScreen(null);
         }
      }
   }

   @Mixin({GameRenderer.class})
   public abstract static class GameRendererOverlayMixin {
      @Shadow
      @Final
      private MinecraftClient client;
      @Shadow
      @Final
      private GuiRenderState guiState;

      @Inject(
         method = {"render"},
         at = {@At(
            value = "INVOKE",
            shift = Shift.AFTER,
            target = "Lnet/minecraft/client/gui/render/state/GuiRenderState;clear()V"
         )}
      )
      private void onRender(RenderTickCounter renderTickCounter, boolean flag, CallbackInfo callbackInfo3) {
         WorldMenu.render(new DrawContext(this.client, this.guiState, -10000, -10000), renderTickCounter.getTickProgress(false));
      }

      @Inject(
         method = {"render"},
         at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V"
         )}
      )
      private void onRender2(RenderTickCounter renderTickCounter2, boolean flag2, CallbackInfo callbackInfo4) {
         if (ClickGuiScreen.isOpen()) {
            ClickGuiScreen.renderCloseEffect(new DrawContext(this.client, this.guiState, -10000, -10000), renderTickCounter2.getTickProgress(false));
         }
      }
   }
}
