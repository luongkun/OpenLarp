package com.larpclient;

import com.google.gson.JsonObject;

public record AppearanceCodec(String skin, String cape, boolean slim, boolean hideCape, String name, JsonObject cosmetics) {
   public static final AppearanceCodec EMPTY = new AppearanceCodec("", "", false, false, "", new JsonObject());

   public JsonObject json() {
      JsonObject json2 = new JsonObject();
      json2.addProperty("version", 1);
      json2.addProperty("skin", this.skin);
      json2.addProperty("cape", this.cape);
      json2.addProperty("slim", this.slim);
      json2.addProperty("hideCape", this.hideCape);
      json2.addProperty("name", this.name);
      json2.add("cosmetics", this.cosmetics.deepCopy());
      return json2;
   }

   public static AppearanceCodec parse(JsonObject json3) {
      if (json3.get("version").getAsInt() != 1) {
         throw new IllegalArgumentException("Unsupported appearance version");
      } else {
         String text = json3.get("name").getAsString();
         if (!text.isEmpty() && !text.matches("[A-Za-z0-9_]{1,16}")) {
            throw new IllegalArgumentException("Invalid cosmetic name");
         } else {
            String text2 = json3.get("skin").getAsString();
            String text3 = json3.get("cape").getAsString();
            if (text2.length() > 175000 || text3.length() > 175000) {
               throw new IllegalArgumentException("Image too large");
            } else if (!json3.getAsJsonPrimitive("slim").isBoolean()) {
               throw new IllegalArgumentException("Invalid skin model");
            } else if (json3.has("hideCape") && !json3.getAsJsonPrimitive("hideCape").isBoolean()) {
               throw new IllegalArgumentException("Invalid cape mode");
            } else {
               JsonObject json4 = ChinaHatCodec.normalize(json3.getAsJsonObject("cosmetics"));
               if (json4.toString().length() > 4096) {
                  throw new IllegalArgumentException("Cosmetics too large");
               } else {
                  return new AppearanceCodec(
                     text2, text3, json3.get("slim").getAsBoolean(), json3.has("hideCape") && json3.get("hideCape").getAsBoolean(), text, json4.deepCopy()
                  );
               }
            }
         }
      }
   }
}
