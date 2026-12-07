package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class FakePaymentNotice {
   private static final long LONG_VALUE = 5000L;
   private static final long LONG_VALUE2 = 2000L;
   private static final long LONG_VALUE3 = 1500L;
   private static long longValue;
   private static long x;
   private static long longValue2;
   private static long longValue3;
   private static long y;
   private static Text text;

   private FakePaymentNotice() {
   }

   public static void schedule(long l) {
      text = Text.literal("$ ").formatted(Formatting.GREEN).append(Text.literal(" " + AuctionMenuText.formatPrice(l)).formatted(Formatting.WHITE));
      long l2 = System.currentTimeMillis();
      long l3 = DelayedTaskScheduler.randomDelay();
      x = l2 + 2000L;
      longValue = l2 + 5000L + l3;
      longValue3 = l2 + l3;
      y = 0L;
      DelayedTaskScheduler.schedule(l3, () -> {
         if (text != null && System.currentTimeMillis() < longValue) {
            resend();
            ClientPlayerEntity player2 = MinecraftClient.getInstance().player;
            if (player2 != null) {
               ChatMessages.show(text, false);
            }
         }
      });
   }

   public static void clear() {
      text = null;
      longValue2 = 0L;
      x = 0L;
      longValue = 0L;
   }

   public static void tick() {
      if (text == null || System.currentTimeMillis() >= longValue) {
         text = null;
      } else if (System.currentTimeMillis() >= longValue3 && System.currentTimeMillis() - y >= 1500L) {
         resend();
      }
   }

   public static void currentTimeMillis(long l4) {
      longValue2 = System.currentTimeMillis() + l4;
   }

   public static boolean isPending(Text text2, boolean flag) {
      return text != null && System.currentTimeMillis() < x || System.currentTimeMillis() < longValue2;
   }

   private static void resend() {
      ClientPlayerEntity player3 = MinecraftClient.getInstance().player;
      if (player3 != null && text != null) {
         ChatMessages.show(text, true);
         y = System.currentTimeMillis();
      }
   }
}
