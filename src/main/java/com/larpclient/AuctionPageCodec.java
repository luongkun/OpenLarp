package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

public record AuctionPageCodec(List<JsonObject> items, int total, int offset, int limit) {
   public static AuctionPageCodec validate(JsonObject json) {
      try {
         int i = json.get("total").getAsInt();
         int i2 = json.get("offset").getAsInt();
         int i3 = json.get("limit").getAsInt();
         if (i >= 0 && i2 >= 0 && i3 >= 1 && i3 <= 100) {
            JsonArray array = json.getAsJsonArray("items");
            if (array.size() > i3) {
               throw AuthException.getAuthException();
            } else {
               ArrayList list = new ArrayList();

               for (JsonElement json2 : array) {
                  JsonObject json3 = ProfileCodec.requireObject(json2).deepCopy();

                  for (String text : List.of("description", "author", "minecraftVersion", "larpVersion")) {
                     if (!json3.has(text) || json3.get(text).isJsonNull()) {
                        json3.addProperty(text, "");
                     }
                  }

                  ProfileShareCodec.requireId(json3, "id");
                  ProfileCodec.validateName(ProfileCodec.boundedString(json3, "name", 32));
                  ProfileShareCodec.shareCode(json3);
                  ProfileCodec.boundedString(json3, "description", 4000);
                  ProfileCodec.boundedString(json3, "author", 160);
                  ProfileCodec.boundedString(json3, "minecraftVersion", 40);
                  ProfileCodec.boundedString(json3, "larpVersion", 40);
                  list.add(json3.deepCopy());
               }

               return new AuctionPageCodec(List.copyOf(list), i, i2, i3);
            }
         } else {
            throw AuthException.getAuthException();
         }
      } catch (RuntimeException e) {
         throw AuthException.getAuthException();
      }
   }
}
