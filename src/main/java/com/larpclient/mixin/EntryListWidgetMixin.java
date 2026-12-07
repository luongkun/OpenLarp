package com.larpclient.mixin;

import com.larpclient.ClientTitleScreen;
import com.larpclient.GuiTextureDrawing;
import com.larpclient.GuiTheme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EntryListWidget.class})
public abstract class EntryListWidgetMixin {
   @Inject(
      method = {"drawMenuListBackground(Lnet/minecraft/client/gui/DrawContext;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onDrawMenuListBackground(DrawContext context, CallbackInfo callbackInfo) {
      if (MinecraftClient.getInstance().world == null && ClientTitleScreen.isIntroEnabled()) {
         EntryListWidget entryListWidget = (EntryListWidget)((EntryListWidget) (Object) this);
         GuiTextureDrawing.fill(context, entryListWidget.getX(), entryListWidget.getY(), entryListWidget.getWidth(), entryListWidget.getHeight(), GuiTheme.intValue9);
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"drawHeaderAndFooterSeparators(Lnet/minecraft/client/gui/DrawContext;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onDrawHeaderAndFooterSeparators(DrawContext context2, CallbackInfo callbackInfo2) {
      if (MinecraftClient.getInstance().world == null && ClientTitleScreen.isIntroEnabled()) {
         EntryListWidget entryListWidget2 = (EntryListWidget)((EntryListWidget) (Object) this);
         int i = GuiTheme.intValue8;
         GuiTextureDrawing.fill(context2, entryListWidget2.getX(), entryListWidget2.getY() - 1, entryListWidget2.getWidth(), 1, i);
         GuiTextureDrawing.fill(context2, entryListWidget2.getX(), entryListWidget2.getBottom(), entryListWidget2.getWidth(), 1, i);
         callbackInfo2.cancel();
      }
   }
}
