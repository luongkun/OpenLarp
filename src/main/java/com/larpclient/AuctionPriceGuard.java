package com.larpclient;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AuctionPriceGuard {
   private static final Pattern PATTERN = Pattern.compile(
      "(?i)(?:\\$\\s*|(?:worth|price|cost)\\s*[:~≈]?\\s*\\$?\\s*)([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*+([kmbt]?)(?![a-z0-9.,])"
   );
   private static final Pattern PATTERN2 = Pattern.compile("^[^\\p{L}\\p{N}]*([0-9][0-9,]*(?:\\.[0-9]+)?)\\s*([kmbt])(?:\\s*/\\s*[0-9]+)?\\s*$");

   public static int stackCount(int i2) {
      return i2 <= 0 ? 0 : 1 + (i2 - 1) / 64;
   }

   public static boolean isSafe(Iterable<String> iterable) {
      return classify(iterable) == AuctionPriceGuard.Verdict.SAFE;
   }

   public static AuctionPriceGuard.Verdict classify(Iterable<String> iterable2) {
      byte b2 = 0;
      byte b3 = 0;

      for (String text2 : iterable2) {
         String text3 = Normalizer.normalize(text2, Form.NFKC).replaceAll("§.", "").replaceAll("[\\p{Z}\\u200B\\uFEFF]", " ").toLowerCase(Locale.ROOT);
         Matcher matcher2 = PATTERN.matcher(text3);
         if (!matcher2.find()) {
            matcher2 = PATTERN2.matcher(text3);
         }

         matcher2.reset();

         while (matcher2.find()) {
            b2 = 1;
            String text4 = matcher2.group(2);

            byte b4 = switch (text4) {
               case "k" -> 3;
               case "m" -> 6;
               case "b" -> 9;
               case "t" -> 12;
               default -> 0;
            };
            BigDecimal bigDecimal = new BigDecimal(matcher2.group(1).replace(",", "")).scaleByPowerOfTen(b4);
            if (bigDecimal.compareTo(BigDecimal.valueOf(3000000L)) > 0) {
               return AuctionPriceGuard.Verdict.ABOVE_LIMIT;
            }
         }

         if ((text3.contains("worth") || text3.contains("price") || text3.contains("cost") || text3.contains("$"))
            && !PATTERN.matcher(text3).find()
            && !PATTERN2.matcher(text3).matches()) {
            b3 = 1;
         }
      }

      return b2 != 0 && b3 == 0 ? AuctionPriceGuard.Verdict.SAFE : AuctionPriceGuard.Verdict.UNREADABLE;
   }

   public static enum Verdict {
      SAFE,
      ABOVE_LIMIT,
      UNREADABLE;
   }
}
