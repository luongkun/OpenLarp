package com.larpclient.module;

public final class ColorSetting extends Setting<Integer> {
   public ColorSetting(String text, String text2, int i) {
      super(text, text2, i);
   }

   @Override
   public String getValueAsString() {
      return String.format("#%08X", this.getValue());
   }
}
