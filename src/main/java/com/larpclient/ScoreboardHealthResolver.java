package com.larpclient;

import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardCriterion.RenderType;
import net.minecraft.text.Text;

public final class ScoreboardHealthResolver {
   private static final Pattern x = Pattern.compile("\\bhp\\b");
   private static final ScoreboardHealthResolver.HealthParser HEALTH_PARSER = new ScoreboardHealthResolver.HealthParser();
   private static final ScoreboardHealthResolver.HealthParser y = new ScoreboardHealthResolver.HealthParser();
   private static boolean flag;

   private ScoreboardHealthResolver() {
   }

   public static float healthOf(LivingEntity living) {
      float f = living.getHealth();
      if (living instanceof PlayerEntity player2 && player2 != MinecraftClient.getInstance().player) {
         int i = scoreboardHealth(player2);
         if (i <= 0) {
            return f;
         } else {
            float f2 = Math.max(0.0F, living.getAbsorptionAmount());
            if (!(Math.abs(i - Math.ceil(f)) <= 1.0) && !(Math.abs(i - Math.ceil(f + f2)) <= 1.0)) {
               if (!flag) {
                  flag = true;
                  ClientLog.info("ESP", "Synced health {} disagrees with scoreboard health {}; using scoreboard", f, i);
               }

               return Math.min((float)i, Math.max(1.0F, living.getMaxHealth()));
            } else {
               return f;
            }
         }
      } else {
         return f;
      }
   }

   public static double healthFraction(LivingEntity living2) {
      return Math.clamp(healthOf(living2) / Math.max(1.0F, living2.getMaxHealth()), 0.0F, 1.0F);
   }

   private static int scoreboardHealth(PlayerEntity player3) {
      ClientWorld world2 = MinecraftClient.getInstance().world;
      if (world2 == null) {
         return -1;
      } else {
         Scoreboard scoreboard2 = world2.getScoreboard();
         int i2 = readScore(scoreboard2, scoreboard2.getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME), HEALTH_PARSER, player3);
         return i2 > 0 ? i2 : readScore(scoreboard2, scoreboard2.getObjectiveForSlot(ScoreboardDisplaySlot.LIST), y, player3);
      }
   }

   private static int readScore(Scoreboard scoreboard3, ScoreboardObjective scoreboardObjective2, ScoreboardHealthResolver.HealthParser healthParser, PlayerEntity player4) {
      if (scoreboardObjective2 != null && healthParser.isHealthObjective(scoreboardObjective2)) {
         ReadableScoreboardScore readableScoreboardScore = scoreboard3.getScore(player4, scoreboardObjective2);
         return readableScoreboardScore == null ? -1 : readableScoreboardScore.getScore();
      } else {
         return -1;
      }
   }

   private static final class HealthParser {
      private ScoreboardObjective scoreboardObjective;
      private Text text;
      private boolean flag;

      boolean isHealthObjective(ScoreboardObjective scoreboardObjective3) {
         if (scoreboardObjective3.getRenderType() == RenderType.HEARTS) {
            return true;
         } else {
            Text text2 = scoreboardObjective3.getDisplayName();
            if (scoreboardObjective3 == this.scoreboardObjective && text2 == this.text) {
               return this.flag;
            } else {
               String text3 = text2.getString().toLowerCase(Locale.ROOT);
               this.scoreboardObjective = scoreboardObjective3;
               this.text = text2;
               this.flag = text3.contains("❤") || text3.contains("♥") || text3.contains("health") || ScoreboardHealthResolver.x.matcher(text3).find();
               return this.flag;
            }
         }
      }
   }
}
