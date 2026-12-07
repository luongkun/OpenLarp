package com.larpclient;

import com.google.gson.JsonObject;

public record DiscordAvatarClient(String id, String name, String avatar, int fallbackAvatar) {
   private static final int FALLBACKS = 6;
   private static final int LEGACY_FALLBACKS = 5;
   private static final int MAX_NAME = 40;
   private static final int MAX_ID = 24;
   private static final int MAX_HASH = 40;

   public String avatarUrl(int i) {
      return this.avatar.isEmpty()
         ? "https://cdn.discordapp.com/embed/avatars/" + this.fallbackAvatar + ".png"
         : "https://cdn.discordapp.com/avatars/" + this.id + "/" + this.avatar + ".png?size=" + i;
   }

   static DiscordAvatarClient read(JsonObject json) {
      if (json == null) {
         return null;
      } else {
         String text = DiscordRpcManager.stringField(json, "id");
         if (!text.isEmpty() && text.length() <= 24 && text.chars().allMatch(Character::isDigit)) {
            String text2 = clean(DiscordRpcManager.stringField(json, "global_name"));
            if (text2.isEmpty()) {
               text2 = clean(DiscordRpcManager.stringField(json, "username"));
            }

            if (text2.isEmpty()) {
               return null;
            } else {
               String text3 = DiscordRpcManager.stringField(json, "avatar");
               if (text3.length() > 40 || !text3.chars().allMatch(arg -> arg == 95 || arg >= 48 && arg <= 57 || arg >= 97 && arg <= 102)) {
                  text3 = "";
               }

               return new DiscordAvatarClient(text, text2, text3, fallbackAvatar(text, DiscordRpcManager.stringField(json, "discriminator")));
            }
         } else {
            return null;
         }
      }
   }

   private static String clean(String text4) {
      StringBuilder builder = new StringBuilder(Math.min(text4.length(), 40));
      text4.codePoints().filter(arg2 -> arg2 == 32 || Character.getType(arg2) != 15).limit(40L).forEach(builder::appendCodePoint);
      return builder.toString().strip();
   }

   private static int fallbackAvatar(String text5, String text6) {
      try {
         return !text6.isEmpty() && !text6.equals("0") ? Integer.parseInt(text6) % 5 : (int)((Long.parseUnsignedLong(text5) >>> 22) % 6L);
      } catch (NumberFormatException numberFormatException) {
         return 0;
      }
   }
}
