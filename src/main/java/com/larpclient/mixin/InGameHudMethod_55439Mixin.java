package com.larpclient.mixin;

import com.larpclient.module.FakePay;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.text.MutableText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InGameHud.class})
public class InGameHudMethod_55439Mixin {
   @ModifyExpressionValue(
      method = {"method_55439(Lnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/number/NumberFormat;Lnet/minecraft/scoreboard/ScoreboardEntry;)Lnet/minecraft/client/gui/hud/InGameHud$SidebarEntry;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/scoreboard/Team;decorateName(Lnet/minecraft/scoreboard/AbstractTeam;Lnet/minecraft/text/Text;)Lnet/minecraft/text/MutableText;"
      )}
   )
   private MutableText modifyValueMethod_554392(MutableText text2, Scoreboard scoreboard2, NumberFormat numberFormat, ScoreboardEntry scoreboardEntry) {
      Team team = scoreboard2.getScoreHolderTeam(scoreboardEntry.owner());
      return FakePay.rewriteLine(text2, null, scoreboardEntry.owner(), team == null ? "" : team.getName());
   }

   @ModifyExpressionValue(
      method = {"method_55439(Lnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/number/NumberFormat;Lnet/minecraft/scoreboard/ScoreboardEntry;)Lnet/minecraft/client/gui/hud/InGameHud$SidebarEntry;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/scoreboard/ScoreboardEntry;formatted(Lnet/minecraft/scoreboard/number/NumberFormat;)Lnet/minecraft/text/MutableText;"
      )}
   )
   private MutableText modifyValueMethod_55439(MutableText text3, Scoreboard scoreboard3, NumberFormat numberFormat2, ScoreboardEntry scoreboardEntry2) {
      Team team2 = scoreboard3.getScoreHolderTeam(scoreboardEntry2.owner());
      return FakePay.rewriteLine(text3, Team.decorateName(team2, scoreboardEntry2.name()), scoreboardEntry2.owner(), team2 == null ? "" : team2.getName());
   }

   @Inject(
      method = {"renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = {@At("RETURN")}
   )
   private void onRenderScoreboardSidebar(DrawContext context, ScoreboardObjective scoreboardObjective, CallbackInfo callbackInfo) {
      FakePay.refreshScoreboard(scoreboardObjective);
   }
}
