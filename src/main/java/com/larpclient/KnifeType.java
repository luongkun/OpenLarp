package com.larpclient;

public enum KnifeType {
   BAYONET("Bayonet", "bayonet", 1.0, 6.2, 0.85, 0.0F, 0.0F, 0.0F),
   STILETTO("Stiletto", "stiletto", 1.0, 3.933333333333333, 1.0, 0.0F, 0.0F, 0.0F),
   BUTTERFLY("Butterfly", "butterfly", 0.7666666666666667, 4.1, 1.0, -0.021F, 0.0F, 0.0F),
   WATCH("Luxury Watch", "dress_watch", 0.3, 5.2, 1.0, 0.0F, 0.0F, 0.0F),
   LEDGER("Ledger Nano S", "ledger_nano_s", 1.0, 1.0, 1.0, 0.0F, 0.0F, 0.0F);

   public final String text;
   public final String text2;
   public final double doubleValue;
   public final double doubleValue2;
   public final double doubleValue3;
   public final float floatValue;
   public final float floatValue2;
   public final float floatValue3;

   private KnifeType(String text3, String text4, double d, double d2, double d3, float f, float f2, float f3) {
      this.text = text3;
      this.text2 = text4;
      this.doubleValue = d;
      this.doubleValue2 = d2;
      this.doubleValue3 = d3;
      this.floatValue = f;
      this.floatValue2 = f2;
      this.floatValue3 = f3;
   }

   public static KnifeType fromName(String text5) {
      for (KnifeType knifeType : values()) {
         if (knifeType.text.equals(text5)) {
            return knifeType;
         }
      }

      return BAYONET;
   }

   public boolean isGadget() {
      return this == WATCH || this == LEDGER;
   }

   public boolean hasBlade() {
      return this != LEDGER;
   }
}
