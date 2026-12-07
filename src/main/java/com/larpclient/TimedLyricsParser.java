package com.larpclient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimedLyricsParser {
   private static final Pattern PATTERN = Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?]");
   private static final Pattern PATTERN2 = Pattern.compile("(?im)^\\[offset:([+-]?\\d+)]\\s*$");
   private final List<TimedLyricsParser.SecondsText> secondsTexts;

   private TimedLyricsParser(List<TimedLyricsParser.SecondsText> list) {
      this.secondsTexts = List.copyOf(list);
   }

   public List<TimedLyricsParser.SecondsText> getSecondsTexts() {
      return this.secondsTexts;
   }

   public static TimedLyricsParser parse(String text2) {
      if (text2 != null && text2.length() <= 262144) {
         double d2 = 0.0;
         Matcher matcher2 = PATTERN2.matcher(text2);
         if (matcher2.find()) {
            d2 = Math.clamp(Double.parseDouble(matcher2.group(1)) / 1000.0, -60.0, 60.0);
         }

         ArrayList list2 = new ArrayList();

         for (String text3 : text2.split("\\R")) {
            Matcher matcher3 = PATTERN.matcher(text3);
            ArrayList list3 = new ArrayList();
            int i = 0;

            while (matcher3.find()) {
               if (Integer.parseInt(matcher3.group(2)) < 60) {
                  double d3 = matcher3.group(3) == null ? 0.0 : Double.parseDouble("0." + matcher3.group(3));
                  list3.add(Integer.parseInt(matcher3.group(1)) * 60 + Integer.parseInt(matcher3.group(2)) + d3);
                  i = matcher3.end();
               }
            }

            String text5 = text3.substring(i).replaceAll("<\\d{1,3}:\\d{2}(?:\\.\\d+)?>", "").replaceAll("[\\p{Cntrl}§]", "").strip();
            if (text5.codePointCount(0, text5.length()) > 240) {
               text5 = text5.substring(0, text5.offsetByCodePoints(0, 240));
            }

            for (double d4 : (Iterable<Double>) (Iterable<?>) list3) {
               if (list2.size() >= 4096) {
                  throw new IllegalArgumentException("Too many timed lyric cues");
               }

               list2.add(new TimedLyricsParser.SecondsText(Math.max(0.0, d4 - d2), text5));
            }
         }

         list2.sort(Comparator.comparingDouble(TimedLyricsParser.SecondsText::seconds));
         ArrayList list4 = new ArrayList();

         for (TimedLyricsParser.SecondsText secondsText : (Iterable<TimedLyricsParser.SecondsText>) (Iterable<?>) list2) {
            if (!list4.isEmpty() && ((TimedLyricsParser.SecondsText)list4.getLast()).seconds == secondsText.seconds) {
               TimedLyricsParser.SecondsText secondsText2 = (TimedLyricsParser.SecondsText)list4.removeLast();
               String text4 = secondsText2.text.isEmpty() ? secondsText.text : (secondsText.text.isEmpty() ? secondsText2.text : secondsText2.text + " / " + secondsText.text);
               if (text4.codePointCount(0, text4.length()) > 240) {
                  text4 = text4.substring(0, text4.offsetByCodePoints(0, 240));
               }

               list4.add(new TimedLyricsParser.SecondsText(secondsText.seconds, text4));
            } else {
               list4.add(secondsText);
            }
         }

         return new TimedLyricsParser(list4);
      } else {
         throw new IllegalArgumentException("Invalid timed lyrics size");
      }
   }

   public int lineAt(double d5) {
      int i2 = 0;
      int i3 = this.secondsTexts.size() - 1;
      int i4 = -1;

      while (i2 <= i3) {
         int i5 = i2 + i3 >>> 1;
         if (this.secondsTexts.get(i5).seconds <= d5) {
            i4 = i5;
            i2 = i5 + 1;
         } else {
            i3 = i5 - 1;
         }
      }

      return i4;
   }

   public String textAt(int i6, double d6) {
      if (i6 >= 0 && i6 < this.secondsTexts.size()) {
         return d6 - this.secondsTexts.get(i6).seconds > 18.0 ? "" : this.secondsTexts.get(i6).text;
      } else {
         return "";
      }
   }

   public record SecondsText(double seconds, String text) {
   }
}
