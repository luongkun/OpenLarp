package com.larpclient.mixin;

import com.larpclient.DisplayAliasManager;
import com.larpclient.module.FakePay;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerListHud.class})
public class PlayerListHudMixin {
   @ModifyExpressionValue(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/gui/hud/PlayerListHud;footer:Lnet/minecraft/text/Text;"
      )}
   )
   private Text modifyValueRender(Text text2) {
      return FakePay.rewriteMessage(text2);
   }

   @Inject(
      method = {"getPlayerName(Lnet/minecraft/client/network/PlayerListEntry;)Lnet/minecraft/text/Text;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetPlayerName(PlayerListEntry playerListEntry, CallbackInfoReturnable<Text> callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(DisplayAliasManager.aliasFor(playerListEntry.getProfile().id(), playerListEntry.getProfile().name(), (Text)callbackInfoReturnable.getReturnValue()));
   }
}
