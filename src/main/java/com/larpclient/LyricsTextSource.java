package com.larpclient;

import java.util.List;
import java.util.random.RandomGenerator;

public final class LyricsTextSource implements TextSource {
   private List<String> strings = List.of();
   private String text = "";
   private String text2 = "";
   private LyricsResult lyricsResult;
   private MediaSessionMetadata mediaSessionMetadata;
   private String text3 = "";
   private int intValue = -1;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3 = 4.0;
   private boolean flag;

   public boolean tick(LyricsController.Snapshot snapshot, long l) {
      MediaSessionMetadata mediaSessionMetadata2 = snapshot.playback();
      LyricsResult lyricsResult2 = snapshot.lyrics();
      int i = mediaSessionMetadata2 != null && l - mediaSessionMetadata2.observedAt() > 4000000000L ? 1 : 0;
      if (mediaSessionMetadata2 != this.mediaSessionMetadata) {
         this.mediaSessionMetadata = mediaSessionMetadata2;
         this.text3 = mediaSessionMetadata2 == null ? "" : mediaSessionMetadata2.key();
      }

      String text4 = mediaSessionMetadata2 != null && i == 0 ? this.text3 : "";
      int i2 = -1;
      String text5 = "";
      double d = mediaSessionMetadata2 == null ? 0.0 : mediaSessionMetadata2.positionAt(l);
      this.doubleValue2 = 0.0;
      this.doubleValue3 = 4.0;
      if (!text4.isEmpty() && lyricsResult2 != null && lyricsResult2.timed() != null) {
         TimedLyricsParser timedLyricsParser = lyricsResult2.timed();
         i2 = timedLyricsParser.lineAt(d);
         text5 = timedLyricsParser.textAt(i2, d);
         if (i2 >= 0) {
            double d2 = timedLyricsParser.getSecondsTexts().get(i2).seconds();
            this.doubleValue2 = Math.max(0.0, d - d2);
            double d3 = i2 + 1 < timedLyricsParser.getSecondsTexts().size() ? timedLyricsParser.getSecondsTexts().get(i2 + 1).seconds() : mediaSessionMetadata2.duration();
            this.doubleValue3 = Math.clamp(d3 - d2, 0.2, 18.0);
         }
      }

      this.flag = !this.text.equals(text4)
         || this.lyricsResult != lyricsResult2
         || i2 < this.intValue
         || i2 > this.intValue + 1
         || Math.abs(d - this.doubleValue) > 1.25;
      this.doubleValue = d;
      if (this.text.equals(text4) && this.lyricsResult == lyricsResult2 && this.intValue == i2 && this.text2.equals(text5)) {
         return false;
      } else {
         this.text = text4;
         this.lyricsResult = lyricsResult2;
         this.intValue = i2;
         this.text2 = text5;
         if (text4.isEmpty() || lyricsResult2 == null) {
            this.strings = List.of();
         } else if (lyricsResult2.timed() == null) {
            this.strings = lyricsResult2.plain().stream().filter(arg -> !arg.isBlank()).limit(1L).toList();
         } else {
            this.strings = text5.isBlank() ? List.of() : List.of(text5);
         }

         return true;
      }
   }

   public double getProgress() {
      return this.doubleValue2;
   }

   public int getLineIndex() {
      return this.intValue;
   }

   public double getLineDuration() {
      return this.doubleValue3;
   }

   public boolean isPlaying() {
      return this.flag;
   }

   public boolean hasLyrics() {
      return this.lyricsResult != null && this.lyricsResult.timed() != null && !this.text2.isBlank();
   }

   @Override
   public String next(double d4, RandomGenerator random2) {
      return this.strings.isEmpty() ? null : this.strings.get(random2.nextInt(this.strings.size()));
   }

   public List<String> getStrings() {
      return this.strings;
   }

   public void reset() {
      this.strings = List.of();
      this.text = this.text2 = "";
      this.lyricsResult = null;
      this.intValue = -1;
      this.mediaSessionMetadata = null;
      this.text3 = "";
      this.doubleValue = this.doubleValue2 = 0.0;
      this.doubleValue3 = 4.0;
      this.flag = false;
   }
}
