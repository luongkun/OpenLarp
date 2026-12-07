package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class CustomSkySettings {
   public static void migrate(JsonObject json) {
      if (json.get("CustomSky") instanceof JsonObject json2 && json2.get("settings") instanceof JsonObject json3) {
         JsonElement json7 = json3.remove("Sun and Moon");
         if (json7 != null) {
            if (!json3.has("Show Vanilla Sun")) {
               json3.add("Show Vanilla Sun", json7.deepCopy());
            }

            if (!json3.has("Show Vanilla Moon")) {
               json3.add("Show Vanilla Moon", json7.deepCopy());
            }
         }
      }

      if (json.get("SelfVisuals") instanceof JsonObject json5
         && json5.get("settings") instanceof JsonObject json6
         && json6.get("Style") != null
         && json6.get("Style").isJsonPrimitive()
         && json6.get("Style").getAsString().equals("Theme Gradient")) {
         json6.addProperty("Style", "Rainbow Outline");
      }

      for (String text : new String[]{"Trails", "BreadCrumbs"}) {
         JsonElement json4 = json.remove(text);
         if (json4 != null && !json.has("Player Trail")) {
            json.add("Player Trail", json4);
         }
      }
   }

   private CustomSkySettings() {
   }
}
