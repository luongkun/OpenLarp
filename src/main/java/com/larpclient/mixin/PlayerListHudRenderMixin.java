package com.larpclient.mixin;

import com.larpclient.module.GUIAnimation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerListHud.class})
public class PlayerListHudRenderMixin {
   @Unique
   private boolean flag;

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = {@At("HEAD")}
   )
   private void onRender(DrawContext context, int i, Scoreboard scoreboard2, ScoreboardObjective scoreboardObjective, CallbackInfo callbackInfo) {
      GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
      this.flag = gUIAnimation != null && gUIAnimation.animatesPlayerList();
      if (this.flag) {
         context.getMatrices().pushMatrix();
         context.getMatrices().translate(0.0F, -context.getScaledWindowHeight() * (1.0F - gUIAnimation.playerListProgress()));
      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"},
      at = {@At("RETURN")}
   )
   private void onRender2(DrawContext context2, int i2, Scoreboard scoreboard3, ScoreboardObjective scoreboardObjective2, CallbackInfo callbackInfo2) {
      if (this.flag) {
         context2.getMatrices().popMatrix();
         this.flag = false;
      }
   }
}
