package com.larpclient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.function.Consumer;

public final class PayCommandParser {
   private static final BigDecimal BIG_DECIMAL = new BigDecimal("9000000000000000");
   private static final String TEXT = "Usage: /pay <player> <amount>, e.g. /pay Alex 1.5m";
   public static boolean flag;

   private PayCommandParser() {
   }

   public static boolean isPayCommand(String text) {
      if (text == null) {
         return false;
      } else {
         String text2 = text.strip();
         if (text2.startsWith("/")) {
            text2 = text2.substring(1);
         }

         int i = 0;

         while (i < text2.length() && !Character.isWhitespace(text2.charAt(i))) {
            i++;
         }

         String text3 = text2.substring(0, i).toLowerCase(Locale.ROOT);
         return text3.equals("pay") || text3.matches("[a-z0-9_.-]+:pay");
      }
   }

   public static PayCommandParser.PayRequest parse(String text4) {
      if (text4 == null) {
         return new PayCommandParser.PayRequest(null, null, "Usage: /pay <player> <amount>, e.g. /pay Alex 1.5m");
      } else {
         String text5 = text4.strip();
         if (text5.startsWith("/")) {
            text5 = text5.substring(1);
         }

         String[] texts = text5.split("(?U)\\s+");
         if (texts.length == 3 && isPayCommand(text5)) {
            if (!texts[1].matches("[A-Za-z0-9_]{1,16}")) {
               return new PayCommandParser.PayRequest(null, null, "Use a Minecraft player name (1 to 16 letters, digits or underscores).");
            } else {
               String text6 = texts[2];
               if (text6.length() <= 40 && text6.matches("\\$?(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{3})+)(?:\\.[0-9]{1,6})?[kKmMbBtT]?")) {
                  String text7 = text6.replace("$", "").replace(",", "").toLowerCase(Locale.ROOT);

                  byte b2 = switch (text7.charAt(text7.length() + -1)) {
                     case 'b' -> 9;
                     case 'k' -> 3;
                     case 'm' -> 6;
                     case 't' -> 12;
                     default -> 0;
                  };
                  if (b2 != 0) {
                     text7 = text7.substring(0, text7.length() + -1);
                  }

                  BigDecimal bigDecimal = new BigDecimal(text7).scaleByPowerOfTen(b2).stripTrailingZeros();
                  return bigDecimal.signum() > 0 && bigDecimal.compareTo(BIG_DECIMAL) <= 0 && bigDecimal.scale() <= 2
                     ? new PayCommandParser.PayRequest(texts[1], bigDecimal, null)
                     : new PayCommandParser.PayRequest(
                        null, null, "Amount must be positive, at most 9 quadrillion, with at most two decimal places after expansion."
                     );
               } else {
                  return new PayCommandParser.PayRequest(null, null, "Use a positive amount with optional commas and k, m, b or t.");
               }
            }
         } else {
            return new PayCommandParser.PayRequest(null, null, "Usage: /pay <player> <amount>, e.g. /pay Alex 1.5m");
         }
      }
   }

   public static boolean intercept(boolean flag2, String text8, Consumer<PayCommandParser.PayRequest> consumer, Consumer<RuntimeException> consumer2) {
      if (flag2 && isPayCommand(text8)) {
         try {
            consumer.accept(parse(text8));
         } catch (RuntimeException e4) {
            RuntimeException e2 = e4;

            try {
               consumer2.accept(e2);
            } catch (RuntimeException e3) {
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static String formatAmount(BigDecimal bigDecimal2) {
      String text9 = "";
      boolean flag3 = flag;
      byte b3 = 0;
      if (bigDecimal2.compareTo(BigDecimal.valueOf(1000000000000L)) >= 0) {
         b3 = 12;
         text9 = "T";
         if (!flag3) {
            return bigDecimal2.scaleByPowerOfTen(-b3).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + text9;
         }

         int i2 = ProfileManager.intValue;
         ProfileManager.intValue = ++i2;
      }

      if (bigDecimal2.compareTo(BigDecimal.valueOf(1000000000L)) >= 0) {
         b3 = 9;
         text9 = "B";
         if (!flag3) {
            return bigDecimal2.scaleByPowerOfTen(-b3).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + text9;
         }
      }

      if (bigDecimal2.compareTo(BigDecimal.valueOf(1000000L)) >= 0) {
         b3 = 6;
         text9 = "M";
         if (!flag3) {
            return bigDecimal2.scaleByPowerOfTen(-b3).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + text9;
         }
      }

      if (bigDecimal2.compareTo(BigDecimal.valueOf(1000L)) >= 0) {
         b3 = 3;
         text9 = "k";
      }

      return bigDecimal2.scaleByPowerOfTen(-b3).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + text9;
   }

   public record PayRequest(String player, BigDecimal amount, String error) {
      public boolean valid() {
         return this.error == null;
      }
   }
}
