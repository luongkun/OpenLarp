package com.larpclient.module;

public class BooleanSetting extends Setting<Boolean> {
   public BooleanSetting(String text, String text2, boolean flag) {
      super(text, text2, flag);
   }

   public void toggle() {
      this.setValue(!this.getValue());
   }

   @Override
   public String getValueAsString() {
      return this.getValue() ? "ON" : "OFF";
   }
}
