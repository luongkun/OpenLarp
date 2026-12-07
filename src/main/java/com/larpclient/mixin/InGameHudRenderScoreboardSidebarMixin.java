package com.larpclient.mixin;

import com.larpclient.module.Removals;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InGameHud.class})
public class InGameHudRenderScoreboardSidebarMixin {
   @Inject(
      method = {"renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderScoreboardSidebar(DrawContext context, RenderTickCounter renderTickCounter, CallbackInfo callbackInfo) {
      if (Removals.isHidden("scoreboard")) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"renderPortalOverlay(Lnet/minecraft/client/gui/DrawContext;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderPortalOverlay(DrawContext context2, float f, CallbackInfo callbackInfo2) {
      if (Removals.isHidden("portal")) {
         callbackInfo2.cancel();
      }
   }

   @Inject(
      method = {"renderNauseaOverlay(Lnet/minecraft/client/gui/DrawContext;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderNauseaOverlay(DrawContext context3, float f2, CallbackInfo callbackInfo3) {
      if (Removals.isHidden("nausea")) {
         callbackInfo3.cancel();
      }
   }

   @Inject(
      method = {"renderOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/util/Identifier;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderOverlay(DrawContext context4, Identifier id, float f3, CallbackInfo callbackInfo4) {
      if (Removals.isHidden("pumpkin") && id.equals(Identifier.ofVanilla("textures/misc/pumpkinblur.png"))) {
         callbackInfo4.cancel();
      }
   }
}
