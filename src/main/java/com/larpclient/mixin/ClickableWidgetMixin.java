package com.larpclient.mixin;

import com.larpclient.MenuPopupAnimation;
import com.larpclient.MenuPopupHost;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ClickableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({ClickableWidget.class})
public abstract class ClickableWidgetMixin {
   @ModifyArgs(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/DrawContext;scissorContains(II)Z"
      )}
   )
   private void modifyArgsRender(Args args) {
      Screen screen2 = MinecraftClient.getInstance().currentScreen;
      if (screen2 instanceof MenuPopupHost menuPopupHost && menuPopupHost.larpDrawingMenuPopup()) {
         MenuPopupAnimation.PopupFrame popupFrame = MenuPopupHost.frameFor(screen2);
         args.set(0, (int)Math.round(popupFrame.screenX(((Integer)args.get(0)).intValue(), screen2.width / 2.0)));
         args.set(1, (int)Math.round(popupFrame.screenY(((Integer)args.get(1)).intValue(), screen2.height / 2.0)));
      }
   }
}
