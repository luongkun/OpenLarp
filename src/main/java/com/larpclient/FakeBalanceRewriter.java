package com.larpclient;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextVisitFactory;

public final class FakeBalanceRewriter {
   public static final BigDecimal BIG_DECIMAL = new BigDecimal("10000000000000");
   private static final Pattern PATTERN = Pattern.compile(
      "(?iu)^[^\\p{L}\\p{N}$]*?(?:money\\s*[:»|]?\\s*[$＄]?\\s*|[$＄]\\s*)([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kmbt]?)\\s*$"
   );
   private static final Pattern PATTERN2 = Pattern.compile("(?iu)^\\s*(?:money|balance|cash|[$＄])\\s*[:»|]?\\s*[$＄]?\\s*$");
   private static final Pattern PATTERN3 = Pattern.compile("(?iu)^\\s*([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kmbt]?)\\s*$");
   private static final Pattern PATTERN4 = Pattern.compile("(?i)(?:^|[^a-z])(money|balance|cash)(?:$|[^a-z])");
   private static final Pattern PATTERN5 = Pattern.compile("^[\\p{Co} ]+([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kKmMbBtT]?) *$");
   private static final Pattern PATTERN6 = Pattern.compile("^[\\p{Co} ]+$");
   private static final Pattern PATTERN7 = Pattern.compile("(?imu)^\\h*[$＄]\\h*([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kmbt]?)\\h*(?=$|[·•▪|⋅●])");
   private static final Pattern PATTERN8 = Pattern.compile("(?iu)^\\s*You\\h+have\\h+[$＄]\\h*([0-9]+(?:,[0-9]{3})*(?:\\.[0-9]+)?[kmbt]?)\\s*$");
   private BigDecimal bigDecimal = BigDecimal.ZERO;

   public void setBalance(BigDecimal bigDecimal2) {
      if (bigDecimal2.signum() < 0) {
         throw new IllegalArgumentException("Negative fake balance");
      } else {
         this.bigDecimal = bigDecimal2;
      }
   }

   public BigDecimal getBigDecimal() {
      return this.bigDecimal;
   }

   public boolean pay(BigDecimal bigDecimal3) {
      if (bigDecimal3.signum() <= 0) {
         throw new IllegalArgumentException("Non-positive payment");
      } else if (bigDecimal3.compareTo(this.bigDecimal) > 0) {
         return false;
      } else {
         this.bigDecimal = this.bigDecimal.subtract(bigDecimal3);
         return true;
      }
   }

   public static boolean isBalanceLabel(Text text2) {
      return PATTERN2.matcher(flatten(text2).text()).matches();
   }

   public static boolean isBalanceLine(Text text3, String text4, String text5) {
      String text6 = flatten(text3).text();
      return isBalanceLabel(text3) || PATTERN6.matcher(text6).matches() && (isBalanceContext(text4, text5) || hasMoneyColor(text3));
   }

   private static boolean isBalanceContext(String text7, String text8) {
      return PATTERN4.matcher(text7 + " " + text8).find();
   }

   public static BigDecimal parseBalance(String text9) {
      String text10 = text9 == null ? "" : text9.strip();
      if (text10.matches("\\$?0+(?:\\.0+)?[kKmMbBtT]?")) {
         return BigDecimal.ZERO;
      } else {
         PayCommandParser.PayRequest payRequest = PayCommandParser.parse("pay Local " + text10);
         if (!payRequest.valid()) {
            throw new IllegalArgumentException("Enter an amount from 0 to 10T, e.g. 10T, 1B or 61.4.");
         } else if (payRequest.amount().compareTo(BIG_DECIMAL) > 0) {
            throw new IllegalArgumentException("Fake balance must be between 0 and 10T.");
         } else {
            return payRequest.amount();
         }
      }
   }

   private static String plainText(Text text11) {
      StringBuilder builder = new StringBuilder();
      text11.visit((arg4, arg) -> {
         TextVisitFactory.visitFormatted(arg, arg4, (arg5, arg3, arg2) -> {
            builder.appendCodePoint(arg2);
            return true;
         });
         return Optional.empty();
      }, Style.EMPTY);
      return builder.toString();
   }

   public static Text rewriteBalanceMessage(Text text12, BigDecimal bigDecimal4) {
      if (text12 == null) {
         return null;
      } else {
         FakeBalanceRewriter.FlatText flatText = flatten(text12);
         Matcher matcher2 = PATTERN7.matcher(flatText.text());
         return (Text)(!matcher2.find()
            ? text12
            : replaceRange(text12, flatText.positions().get(matcher2.start(1)), flatText.positions().get(matcher2.end(1) - 1) + 1, PayCommandParser.formatAmount(bigDecimal4)));
      }
   }

   public static Text rewriteSidebarLine(Text text13, BigDecimal bigDecimal5) {
      if (text13 == null) {
         return null;
      } else {
         FakeBalanceRewriter.FlatText flatText2 = flatten(text13);
         Matcher matcher3 = PATTERN8.matcher(flatText2.text());
         return (Text)(!matcher3.matches()
            ? text13
            : replaceRange(text13, flatText2.positions().get(matcher3.start(1)), flatText2.positions().get(matcher3.end(1) - 1) + 1, PayCommandParser.formatAmount(bigDecimal5)));
      }
   }

   public static MutableText rewriteScoreboard(MutableText text14, BigDecimal bigDecimal6) {
      FakeBalanceRewriter.FlatText flatText3 = flatten(text14);
      Matcher matcher4 = PATTERN.matcher(flatText3.text());
      return !matcher4.matches()
         ? text14
         : replaceRange(text14, flatText3.positions().get(matcher4.start(1)), flatText3.positions().get(matcher4.end(1) - 1) + 1, PayCommandParser.formatAmount(bigDecimal6));
   }

   public static MutableText rewriteLine(MutableText text15, BigDecimal bigDecimal7, String text16, String text17) {
      MutableText text18 = rewriteScoreboard(text15, bigDecimal7);
      if (text18 != text15) {
         return text18;
      } else {
         FakeBalanceRewriter.FlatText flatText4 = flatten(text15);
         boolean flag = isBalanceContext(text16, text17);
         if (flag && PATTERN3.matcher(flatText4.text()).matches()) {
            return rewriteChatBalance(text15, bigDecimal7);
         } else {
            Matcher matcher5 = PATTERN5.matcher(flatText4.text());
            if (!matcher5.matches()) {
               return text15;
            } else {
               return !flag && !hasMoneyColor(text15)
                  ? text15
                  : replaceRange(text15, flatText4.positions().get(matcher5.start(1)), flatText4.positions().get(matcher5.end(1) - 1) + 1, PayCommandParser.formatAmount(bigDecimal7));
            }
         }
      }
   }

   private static boolean hasMoneyColor(Text text19) {
      boolean[] flags = new boolean[]{false};
      text19.visit((arg9, arg6) -> {
         TextVisitFactory.visitFormatted(arg6, arg9, (arg10, arg8, arg7) -> {
            if (Character.getType(arg7) == 18 && arg8.getColor() != null) {
               int i2 = arg8.getColor().getRgb();
               int i3 = i2 >> 16 & 0xFF;
               int i4 = i2 >> 8 & 0xFF;
               int i5 = i2 & 0xFF;
               if (i4 >= 120 && i4 > i3 * 1.3 && i4 > i5 * 1.3) {
                  flags[0] = true;
               }
            }

            return true;
         });
         return Optional.empty();
      }, Style.EMPTY);
      return flags[0];
   }

   private static FakeBalanceRewriter.FlatText flatten(Text text20) {
      String text21 = plainText(text20);
      StringBuilder builder2 = new StringBuilder();
      ArrayList list = new ArrayList();

      for (int i6 = 0; i6 < text21.length(); i6++) {
         char c = text21.charAt(i6);
         if (Character.getType(c) != 16) {
            if (Character.isSpaceChar(c)) {
               c = ' ';
            }
            c = switch (c) {
               case 'ɴ' -> 'n';
               case 'ʏ' -> 'y';
               case 'ᴇ' -> 'e';
               case 'ᴍ' -> 'm';
               case 'ᴏ' -> 'o';
               default -> c;
            };
            builder2.append(c);
            list.add(i6);
         }
      }

      return new FakeBalanceRewriter.FlatText(builder2.toString(), list);
   }

   public static MutableText rewriteChatBalance(MutableText text22, BigDecimal bigDecimal8) {
      if (plainText(text22).isBlank()) {
         return text22;
      } else {
         MutableText text23 = rewriteScoreboard(text22, bigDecimal8);
         return text23 != text22 ? text23 : replaceRange(text22, 0, plainText(text22).length(), PayCommandParser.formatAmount(bigDecimal8));
      }
   }

   private static MutableText replaceRange(Text text24, int i7, int i8, String text25) {
      ArrayList list2 = new ArrayList();
      int[] is = new int[]{0};
      text24.visit((arg11, arg12) -> {
         StringBuilder builder3 = new StringBuilder();
         Style[] styles = new Style[]{arg11};
         TextVisitFactory.visitFormatted(arg12, arg11, (arg14, arg15, arg13) -> {
            if (!styles[0].equals(arg15)) {
               flushSpan(list2, is, builder3, styles[0]);
               styles[0] = arg15;
            }

            builder3.appendCodePoint(arg13);
            return true;
         });
         flushSpan(list2, is, builder3, styles[0]);
         return Optional.empty();
      }, Style.EMPTY);
      MutableText text26 = Text.empty();
      byte b = 0;

      for (FakeBalanceRewriter.StyledSpan styledSpan : (Iterable<FakeBalanceRewriter.StyledSpan>) (Iterable<?>) list2) {
         if (styledSpan.start() < i7) {
            appendRange(text26, styledSpan, styledSpan.start(), Math.min(i7, styledSpan.end()));
         }

         if (b == 0 && styledSpan.end() > i7) {
            text26.append(Text.literal(text25).setStyle(styledSpan.style()));
            b = 1;
         }

         if (styledSpan.end() > i8) {
            appendRange(text26, styledSpan, Math.max(i8, styledSpan.start()), styledSpan.end());
         }
      }

      return text26;
   }

   private static void appendRange(MutableText text27, FakeBalanceRewriter.StyledSpan styledSpan2, int i9, int i10) {
      if (i10 > i9) {
         text27.append(Text.literal(styledSpan2.text().substring(i9 - styledSpan2.start(), i10 - styledSpan2.start())).setStyle(styledSpan2.style()));
      }
   }

   private static void flushSpan(List<FakeBalanceRewriter.StyledSpan> list3, int[] is2, StringBuilder builder4, Style style2) {
      if (!builder4.isEmpty()) {
         list3.add(new FakeBalanceRewriter.StyledSpan(is2[0], is2[0] + builder4.length(), builder4.toString(), style2));
         is2[0] += builder4.length();
         builder4.setLength(0);
      }
   }

   private record FlatText(String text, List<Integer> positions) {
   }

   private record StyledSpan(int start, int end, String text, Style style) {
   }
}
