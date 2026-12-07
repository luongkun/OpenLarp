package com.larpclient;

import java.util.List;

public record LyricsResult(TimedLyricsParser timed, List<String> plain, String status, long retryAfterSeconds) {
   public LyricsResult(TimedLyricsParser timed, List<String> plain, String status, long retryAfterSeconds) {
      plain = List.copyOf(plain);
      this.timed = timed;
      this.plain = plain;
      this.status = status;
      this.retryAfterSeconds = retryAfterSeconds;
   }

   public static LyricsResult unavailable(String text, long l) {
      return new LyricsResult(null, List.of(), text, l);
   }
}
