package com.larpclient;

public final class FrameScheduler {
   private long longValue;
   private long longValue2;
   private long longValue3;
   private long longValue4 = -1L;
   private long longValue5 = -1L;
   private long longValue6 = -1L;
   private long longValue7 = -1L;

   public void nextFrame() {
      this.longValue++;
      this.longValue2 = this.longValue3 = 0L;
   }

   public void bumpHud() {
      this.longValue2++;
   }

   public void bumpWorld() {
      this.longValue3++;
   }

   public boolean isHudCurrent() {
      return this.longValue4 == this.longValue && this.longValue6 == this.longValue2;
   }

   public boolean isWorldCurrent() {
      return this.longValue5 == this.longValue && this.longValue7 == this.longValue3;
   }

   public void markHudDrawn() {
      this.longValue4 = this.longValue;
      this.longValue6 = this.longValue2;
   }

   public void markWorldDrawn() {
      this.longValue5 = this.longValue;
      this.longValue7 = this.longValue3;
   }

   public void invalidate() {
      this.longValue4 = this.longValue5 = -1L;
   }
}
