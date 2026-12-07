package com.larpclient;

import java.util.random.RandomGenerator;

public final class ShopMenuMacro {
   private ShopMenuMacro.Stage stage = ShopMenuMacro.Stage.IDLE;
   private int intValue;
   private int intValue2 = 1;

   public ShopMenuMacro.Stage getStage() {
      return this.stage;
   }

   public int getTicks() {
      return this.intValue;
   }

   public boolean isElapsed() {
      return this.intValue >= this.intValue2;
   }

   public boolean isTimedOut() {
      return this.intValue >= this.intValue2 + 20;
   }

   public void tick() {
      if (this.intValue < Integer.MAX_VALUE) {
         this.intValue++;
      }
   }

   public void enter(ShopMenuMacro.Stage stage2, int i) {
      this.stage = stage2;
      this.intValue2 = Math.max(0, i);
      this.intValue = 0;
   }

   public void reset() {
      this.enter(ShopMenuMacro.Stage.IDLE, 1);
   }

   public static int delay(int i2, int i3, boolean flag, RandomGenerator random2) {
      int i4 = Math.min(i2, i3);
      int i5 = Math.max(i2, i3);
      return Math.max(0, flag ? random2.nextInt(i4, i5 + 1) + random2.nextInt(-2, 3) : i4);
   }

   public static int jitter(int i6, boolean flag2, RandomGenerator random3) {
      return Math.max(0, i6 + (flag2 ? random3.nextInt(-1, 2) : 0));
   }

   public static boolean hasChanged(int i7, int i8, long l, long l2) {
      return i7 != i8 && l != l2;
   }

   public static boolean equalsTrimmed(String text, String text2) {
      return text != null && text2 != null && text.trim().equalsIgnoreCase(text2.trim());
   }

   public static boolean isConfirmPane(String text3) {
      return "lime_stained_glass_pane".equals(text3) || "green_stained_glass_pane".equals(text3);
   }

   public static boolean isEmptySlot(String text4) {
      if (text4 != null) {
         switch (text4) {
            case "air":
            case "lime_stained_glass_pane":
            case "green_stained_glass_pane":
            case "red_stained_glass_pane":
            case "black_stained_glass_pane":
            case "gray_stained_glass_pane":
               break;
            default:
               return true;
         }
      }

      return false;
   }

   public static final class Backoff {
      private long longValue;
      private int intValue;

      public void begin(int i9, long l3) {
         if (i9 >= 1 && i9 <= 5) {
            this.intValue = i9;
            this.longValue = l3;
         } else {
            throw new IllegalArgumentException("Home slot");
         }
      }

      public int nextDelay(long l4) {
         if (this.intValue != 0 && l4 - this.longValue >= 1000000000L) {
            int i10 = this.intValue;
            this.reset();
            return i10;
         } else {
            return 0;
         }
      }

      public void reset() {
         this.intValue = 0;
         this.longValue = 0L;
      }

      public boolean isReady() {
         return this.intValue != 0;
      }
   }

   public static enum Stage {
      IDLE,
      SEND_COMMAND,
      WAIT_MENU_OPEN,
      FILLING_ITEMS,
      POST_FILL_WAIT,
      CLICK_SELL,
      POST_SELL_WAIT,
      CLOSE_MENU,
      COOLDOWN,
      REOPEN_MENU;
   }
}
