package com.larpclient.module;

import com.google.gson.JsonObject;
import com.larpclient.ClientLog;
import com.larpclient.FakeBalanceRewriter;
import com.larpclient.PacketDescriber;
import com.larpclient.PayCommandParser;
import java.math.BigDecimal;
import java.util.List;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.AllowChat;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.AllowCommand;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public final class FakePay extends Module {
   private static volatile FakePay fakePay;
   private volatile boolean flag;
   private final FakeBalanceRewriter fakeBalanceRewriter = new FakeBalanceRewriter();
   private Object z;
   private boolean flag2;
   private boolean flag3;
   private boolean flag4;
   private boolean flag5;
   private long longValue;
   private boolean flag6;
   private final BooleanSetting spoofMoney = this.addSetting(
      new BooleanSetting("Spoof Money", "Replace sidebar, tab and /bal displays with your local fake balance", false)
   );
   private final NumberSetting fakeBalance = this.addSetting(
      new NumberSetting("Fake Balance", "Starting fake money; click the value to enter an amount", 1000000.0, 0.0, 1.0E9, 0.01) {
         @Override
         public String getValueAsString() {
            return BigDecimal.valueOf(this.getValue()).stripTrailingZeros().toPlainString();
         }
      }
   );
   private final NumberSetting balanceBillions = this.addSetting(
      new NumberSetting("Balance Billions", "Whole billions in the submitted balance", 0.0, 0.0, 10000.0, 1.0)
   );
   private final BooleanSetting deductPayments = this.addSetting(
      new BooleanSetting("Deduct Payments", "Subtract successful fake payments and reject amounts above the fake balance", true)
   );
   private final BooleanSetting actionBar = this.addSetting(new BooleanSetting("Action Bar", "Also show the local payment above the hotbar", true));
   private final BooleanSetting sound = this.addSetting(new BooleanSetting("Sound", "Play a local payment confirmation ding", true));
   private final BooleanSetting hideErrors = this.addSetting(
      new BooleanSetting("Hide Errors", "Hide local feedback for invalid /pay attempts and insufficient fake funds", false)
   );

   public FakePay() {
      super("FakePay", "Show fake local /pay messages", Category.PLAYER, -1);
      fakePay = this;
      this.fakeBalance.visibleWhen(this.spoofMoney::getValue).onChanged(arg -> this.applyBalance());
      this.balanceBillions.visibleWhen(() -> false).onChanged(arg -> this.applyBalance());
      this.deductPayments.visibleWhen(this.spoofMoney::getValue);
      this.spoofMoney.onChanged(arg -> this.applyBalance());
      ClientSendMessageEvents.ALLOW_COMMAND.register((AllowCommand)arg -> !this.interceptCommand(arg));
      ClientSendMessageEvents.ALLOW_CHAT.register((AllowChat)arg -> !arg.strip().startsWith("/") || !this.interceptCommand(arg));
      ClientReceiveMessageEvents.MODIFY_GAME.register(FakePay::rewriteChat);
   }

   private boolean interceptCommand(String text2) {
      return PayCommandParser.intercept(this.flag, text2, this::simulatePayment, FakePay::logFailure);
   }

   @Override
   public void enable() {
      this.flag = true;
      super.enable();
      this.flag = this.isEnabled();
   }

   @Override
   public void disable() {
      this.flag = false;
      this.applyBalance();
      super.disable();
   }

   private static void logFailure(RuntimeException e) {
      ClientLog.error("FakePay", "Local simulation failed; payment remains blocked", e);
   }

   private void simulatePayment(PayCommandParser.PayRequest payRequest) {
      MinecraftClient client2 = getMc();
      if (client2 != null && client2.world != null && client2.player != null) {
         if (!payRequest.valid()) {
            Text text5 = this.prefixed(payRequest.error());
            if (text5 != null) {
               client2.getMessageHandler().onGameMessage(text5, false);
            }

            ClientLog.debug("FakePay", "Invalid payment attempt consumed locally");
         } else {
            if (this.spoofMoney.getValue() && this.deductPayments.getValue()) {
               this.sync(client2.world);
               if (!this.fakeBalanceRewriter.pay(payRequest.amount())) {
                  Text text4 = this.prefixed("Not enough fake money. Balance: $ " + PayCommandParser.formatAmount(this.fakeBalanceRewriter.getBigDecimal()));
                  if (text4 != null) {
                     client2.getMessageHandler().onGameMessage(text4, false);
                  }

                  ClientLog.debug("FakePay", "Payment rejected locally: insufficient fake balance");
                  return;
               }

               ClientLog.debug("FakePay", "Local fake balance after payment: {}", this.fakeBalanceRewriter.getBigDecimal());
            }

            Text text3 = paymentMessage(payRequest);
            client2.getMessageHandler().onGameMessage(text3, false);
            if (this.actionBar.getValue()) {
               client2.player.sendMessage(text3, true);
            }

            if (this.sound.getValue()) {
               client2.player.playSound(SoundEvents.ENTITY_ARROW_HIT_PLAYER, 1.0F, 1.0F);
            }

            ClientLog.debug("FakePay", "Simulated payment shown locally; nothing sent");
         }
      }
   }

   public static Text paymentMessage(PayCommandParser.PayRequest payRequest2) {
      if (!payRequest2.valid()) {
         throw new IllegalArgumentException("Invalid simulated payment");
      } else {
         return Text.literal("You paid " + payRequest2.player() + " ")
            .styled(arg2 -> arg2.withColor(16777215))
            .append(Text.literal("$").styled(arg2 -> arg2.withColor(64512)))
            .append(Text.literal(" " + PayCommandParser.formatAmount(payRequest2.amount())).styled(arg2 -> arg2.withColor(16777215)));
      }
   }

   private void applyBalance() {
      this.z = null;
      this.flag2 = false;
      this.flag3 = false;
      this.flag4 = false;
      this.flag5 = false;
      this.longValue = 0L;
      this.flag6 = false;
      this.fakeBalanceRewriter.setBalance(this.getBigDecimal());
   }

   private void sync(Object obj) {
      if (this.z != obj) {
         this.fakeBalanceRewriter.setBalance(this.getBigDecimal());
         this.z = obj;
         this.flag2 = false;
         this.flag3 = false;
         this.flag4 = false;
         this.flag5 = false;
         this.longValue = 0L;
         this.flag6 = false;
      }
   }

   public NumberSetting getFakeBalance() {
      return this.fakeBalance;
   }

   private BigDecimal getBigDecimal() {
      return BigDecimal.valueOf(this.balanceBillions.getValue())
         .scaleByPowerOfTen(9)
         .add(BigDecimal.valueOf(this.fakeBalance.getValue()))
         .min(FakeBalanceRewriter.BIG_DECIMAL);
   }

   public String balanceText() {
      return this.getBigDecimal().stripTrailingZeros().toPlainString();
   }

   public static void migrate(JsonObject json) {
      if (json.has("Fake Balance") && !json.has("Balance Billions")) {
         json.addProperty("Balance Billions", 0);
      }
   }

   public String setBalance(String text6) {
      try {
         BigDecimal bigDecimal = FakeBalanceRewriter.parseBalance(text6);
         BigDecimal bigDecimal2 = BigDecimal.valueOf(1000000000L);
         this.fakeBalance.setClampedValue(bigDecimal.remainder(bigDecimal2).doubleValue());
         this.balanceBillions.setClampedValue(bigDecimal.divideToIntegralValue(bigDecimal2).doubleValue());
         return "";
      } catch (IllegalArgumentException e2) {
         return e2.getMessage();
      }
   }

   public String statusText() {
      MinecraftClient client3 = getMc();
      if (this.flag && this.spoofMoney.getValue() && client3 != null && client3.world != null) {
         this.sync(client3.world);
      }

      return "Balance: $ " + PayCommandParser.formatAmount(this.z == null ? this.getBigDecimal() : this.fakeBalanceRewriter.getBigDecimal());
   }

   public Text prefixed(String text7) {
      return this.hideErrors.getValue() ? null : Text.literal("[Larp/FakePay] " + text7).styled(arg3 -> arg3.withColor(15834027));
   }

   public static MutableText rewriteScoreboardLine(MutableText text8, Text text9) {
      return fakePay != null && fakePay.isEnabled() ? rewriteLine(text8, text9, "", "") : text8;
   }

   public static MutableText rewriteLine(MutableText text10, Text text11, String text12, String text13) {
      if (fakePay != null && fakePay.isEnabled()) {
         FakePay fakePay2 = fakePay;
         MinecraftClient client4 = getMc();
         if (fakePay2 != null && fakePay2.flag && fakePay2.spoofMoney.getValue() && client4 != null && client4.world != null) {
            fakePay2.sync(client4.world);
            MutableText text14 = text11 == null
               ? FakeBalanceRewriter.rewriteLine(text10, fakePay2.fakeBalanceRewriter.getBigDecimal(), text12, text13)
               : (
                  FakeBalanceRewriter.isBalanceLine(text11, text12, text13)
                     ? FakeBalanceRewriter.rewriteChatBalance(text10, fakePay2.fakeBalanceRewriter.getBigDecimal())
                     : text10
               );
            if (text14 != text10 && !fakePay2.flag2) {
               fakePay2.flag2 = true;
               ClientLog.info("FakePay", "Money sidebar row matched; local display override active");
            }

            return text14;
         } else {
            return text10;
         }
      } else {
         return text10;
      }
   }

   public static Text rewriteMessage(Text text15) {
      if (fakePay != null && fakePay.isEnabled()) {
         FakePay fakePay3 = fakePay;
         MinecraftClient client5 = getMc();
         if (text15 != null && fakePay3 != null && fakePay3.flag && fakePay3.spoofMoney.getValue() && client5 != null && client5.world != null) {
            fakePay3.sync(client5.world);
            Text text16 = FakeBalanceRewriter.rewriteBalanceMessage(text15, fakePay3.fakeBalanceRewriter.getBigDecimal());
            if (text16 != text15 && !fakePay3.flag3) {
               fakePay3.flag3 = true;
               ClientLog.info("FakePay", "Tab footer money matched; shared local balance override active");
            }

            return text16;
         } else {
            return text15;
         }
      } else {
         return text15;
      }
   }

   public static Text rewriteChat(Text text17, boolean flag7) {
      if (fakePay != null && fakePay.isEnabled()) {
         FakePay fakePay4 = fakePay;
         MinecraftClient client6 = getMc();
         if (text17 != null && fakePay4 != null && fakePay4.flag && fakePay4.spoofMoney.getValue() && client6 != null && client6.world != null) {
            fakePay4.sync(client6.world);
            Text text18 = FakeBalanceRewriter.rewriteSidebarLine(text17, fakePay4.fakeBalanceRewriter.getBigDecimal());
            if (text18 != text17 && (flag7 ? !fakePay4.flag5 : !fakePay4.flag4)) {
               if (flag7) {
                  fakePay4.flag5 = true;
               } else {
                  fakePay4.flag4 = true;
               }

               ClientLog.info("FakePay", "Balance response matched in {}; shared local balance override active", flag7 ? "action bar" : "chat");
            }

            return text18;
         } else {
            return text17;
         }
      } else {
         return text17;
      }
   }

   public static void refreshScoreboard(ScoreboardObjective scoreboardObjective) {
      FakePay fakePay5 = fakePay;
      MinecraftClient client7 = getMc();
      if (fakePay5 != null && fakePay5.flag && fakePay5.spoofMoney.getValue() && client7 != null && client7.world != null) {
         fakePay5.sync(client7.world);
         if (!fakePay5.flag2 && !fakePay5.flag6) {
            long l = System.nanoTime();
            if (fakePay5.longValue == 0L) {
               fakePay5.longValue = l;
            } else if (l - fakePay5.longValue >= 3000000000L) {
               Scoreboard scoreboard2 = scoreboardObjective.getScoreboard();
               List list = scoreboard2.getScoreboardEntries(scoreboardObjective).stream().filter(arg4 -> !arg4.hidden()).limit(15L).toList();
               if (!list.isEmpty()) {
                  fakePay5.flag6 = true;
                  ClientLog.warn("FakePay", "No money row matched after 3 seconds; received sidebar snapshot follows");

                  for (ScoreboardEntry scoreboardEntry : (Iterable<ScoreboardEntry>) (Iterable<?>) list) {
                     Team team2 = scoreboard2.getScoreHolderTeam(scoreboardEntry.owner());
                     MutableText text19 = Team.decorateName(team2, scoreboardEntry.name());
                     MutableText text20 = scoreboardEntry.formatted(scoreboardObjective.getNumberFormatOr(StyledNumberFormat.RED));
                     ClientLog.info(
                        "FakePay",
                        "Sidebar owner={} team={} label={} value={}",
                        escape(scoreboardEntry.owner()),
                        escape(team2 == null ? "" : team2.getName()),
                        escape(text19.getString()),
                        escape(text20.getString())
                     );
                  }
               }
            }
         }
      }
   }

   private static String escape(String text21) {
      StringBuilder builder = new StringBuilder();
      text21.codePoints().limit(160L).forEach(arg5 -> {
         if (arg5 >= 32 && arg5 <= 126) {
            builder.appendCodePoint(arg5);
         } else {
            builder.append(String.format("\\u{%04x}", arg5));
         }
      });
      return builder.toString();
   }

   public static boolean interceptPacket(Packet<?> packet2) {
      FakePay fakePay6 = fakePay;
      if (fakePay6 != null && fakePay6.flag) {
         String text22 = PacketDescriber.describe(packet2);
         return text22 == null ? false : PayCommandParser.intercept(true, text22, arg6 -> {
            MinecraftClient client8 = getMc();
            if (client8 != null) {
               ClientWorld world2 = client8.world;
               ClientPlayerEntity player2 = client8.player;
               client8.execute(() -> {
                  if (world2 != null && client8.world == world2 && client8.player == player2 && fakePay6.flag) {
                     try {
                        fakePay6.simulatePayment(arg6);
                     } catch (RuntimeException e3) {
                        logFailure(e3);
                     }
                  }
               });
               ClientLog.debug("FakePay", "Final outgoing payment packet blocked");
            }
         }, FakePay::logFailure);
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      this.applyBalance();
      ClientLog.info("FakePay", "Local /pay simulation active; valid and invalid payment attempts are blocked");
   }

   @Override
   public void onDisable() {
      this.applyBalance();
      if (!this.isEnabled()) {
         this.flag = false;
      }

      ClientLog.debug("FakePay", "Runtime released; command guard follows enabled preference");
   }
}
