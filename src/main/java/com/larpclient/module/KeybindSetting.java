package com.larpclient.module;

import com.larpclient.KeybindNames;

public final class KeybindSetting extends Setting<Integer> {
   public KeybindSetting(String text, String text2, int i) {
      super(text, text2, i);
   }

   public void bind(Integer integer) {
      if (integer >= -1 && integer <= 348) {
         super.setValue(integer);
      } else {
         throw new IllegalArgumentException("Invalid key code");
      }
   }

   @Override
   public String getValueAsString() {
      if (KeybindNames.isMouseBinding(this.getValue())) {
         return KeybindNames.mouseName(this.getValue());
      } else {
         return this.getValue() < 0 ? "Unbound" : "Key " + this.getValue();
      }
   }
}
