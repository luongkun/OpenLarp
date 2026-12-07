package com.larpclient;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class AuctionSaleConfirmation {
   public static Map<AuctionSaleConfirmation.Key, Integer> withoutSlot(
      Map<AuctionSaleConfirmation.Key, Integer> map, AuctionSaleConfirmation.Key key2, int i
   ) {
      HashMap<AuctionSaleConfirmation.Key, Integer> map2 = new HashMap<>(map);
      int i2 = map2.getOrDefault(key2, 0) + i;
      if (i2 < 0) {
         return Map.of();
      } else {
         if (i2 == 0) {
            map2.remove(key2);
         } else {
            map2.put(key2, i2);
         }

         return Map.copyOf(map2);
      }
   }

   public static boolean isComplete(
      int i3,
      int i4,
      Map<AuctionSaleConfirmation.Key, Integer> map3,
      Map<AuctionSaleConfirmation.Key, Integer> map4,
      Map<AuctionSaleConfirmation.Key, Integer> map5
   ) {
      return i3 != i4 && map3.isEmpty() && map4.equals(map5);
   }

   public static AuctionSaleConfirmation.Decision decide(
      boolean flag, int i5, boolean flag2, Map<AuctionSaleConfirmation.Key, Integer> map6, Map<AuctionSaleConfirmation.Key, Integer> map7
   ) {
      if (flag && map6.equals(map7) && i5 < 100) {
         return flag2 && i5 >= 5 ? AuctionSaleConfirmation.Decision.CONTINUE : AuctionSaleConfirmation.Decision.WAIT;
      } else {
         return AuctionSaleConfirmation.Decision.STOP;
      }
   }

   public static boolean shouldContinue(boolean flag3, boolean flag4, boolean flag5, int i6, int i7) {
      return flag5 && i7 > 0 && (flag3 || flag4 && i6 < i7);
   }

   public static boolean isConfirmButton(String text, String text2, int i8, int i9) {
      if (i8 >= i9 - 9 && i8 < i9 && Set.of("minecraft:lime_stained_glass_pane", "minecraft:green_stained_glass_pane").contains(text)) {
         String text3 = text2.strip().toLowerCase(Locale.ROOT);
         return text3.equals("sell") || text3.equals("confirm") || text3.equals("confirm sale") || text3.startsWith("sell ") || text3.startsWith("confirm ");
      } else {
         return false;
      }
   }

   public static boolean isCancelButton(String text4, String text5, int i10, int i11) {
      if (i10 >= i11 - 9 && i10 < i11) {
         String text6 = text5.strip().toLowerCase(Locale.ROOT);
         return Set.of("minecraft:black_stained_glass_pane", "minecraft:gray_stained_glass_pane").contains(text4)
            ? text6.isEmpty()
            : text4.equals("minecraft:red_stained_glass_pane")
               && (text6.equals("cancel") || text6.equals("close") || text6.equals("back") || text6.startsWith("cancel ") || text6.startsWith("close "));
      } else {
         return false;
      }
   }

   private AuctionSaleConfirmation() {
   }

   public static enum Decision {
      WAIT,
      CONTINUE,
      STOP;
   }

   public record Key(String id, Object components) {
   }

   public record Snapshot(
      int revision,
      AuctionSaleConfirmation.Key key,
      int sourceCount,
      Map<AuctionSaleConfirmation.Key, Integer> input,
      Map<AuctionSaleConfirmation.Key, Integer> inventory
   ) {
      public Snapshot(
         int revision,
         AuctionSaleConfirmation.Key key,
         int sourceCount,
         Map<AuctionSaleConfirmation.Key, Integer> input,
         Map<AuctionSaleConfirmation.Key, Integer> inventory
      ) {
         input = Map.copyOf(input);
         inventory = Map.copyOf(inventory);
         this.revision = revision;
         this.key = key;
         this.sourceCount = sourceCount;
         this.input = input;
         this.inventory = inventory;
      }

      public int accepted(int i12, int i13, Map<AuctionSaleConfirmation.Key, Integer> map8, Map<AuctionSaleConfirmation.Key, Integer> map9) {
         if (this.revision != i12 && i13 >= 0 && i13 < this.sourceCount) {
            int i14 = this.sourceCount - i13;
            return AuctionSaleConfirmation.withoutSlot(this.input, this.key, i14).equals(map8)
                  && AuctionSaleConfirmation.withoutSlot(this.inventory, this.key, -i14).equals(map9)
               ? i14
               : 0;
         } else {
            return 0;
         }
      }
   }
}
