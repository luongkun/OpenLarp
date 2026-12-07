package com.larpclient.module;

public final class TextSetting extends Setting<String> {
   public static final int INT_VALUE = 128;
   private String text = "Menu title";

   public TextSetting(String text2, String text3, String text4) {
      super(text2, text3, sanitize(text4));
   }

   public TextSetting withHint(String text5) {
      this.text = text5;
      return this;
   }

   public String getText() {
      return this.text;
   }

   public static String sanitize(String text6) {
      if (text6 != null && text6.length() <= 128 && !text6.codePoints().anyMatch(Character::isISOControl)) {
         for (int i = 0; i < text6.length(); i++) {
            char c = text6.charAt(i);
            if (Character.isHighSurrogate(c)) {
               i++;
               if (i >= text6.length() || !Character.isLowSurrogate(text6.charAt(i))) {
                  throw new IllegalArgumentException("Incomplete text character");
               }
            } else if (Character.isLowSurrogate(c)) {
               throw new IllegalArgumentException("Incomplete text character");
            }
         }

         return text6;
      } else {
         throw new IllegalArgumentException("Expected plain text of at most 128 characters");
      }
   }

   public void setText(String text7) {
      super.setValue(sanitize(text7));
   }

   @Override
   public String getValueAsString() {
      return this.getValue();
   }
}
