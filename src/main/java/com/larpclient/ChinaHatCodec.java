package com.larpclient;

import com.google.gson.JsonObject;

public final class ChinaHatCodec {
   public static JsonObject normalize(JsonObject json) {
      if (json != null && json.toString().length() <= 4096) {
         JsonObject json2 = new JsonObject();
         if (json.has("china_hat")) {
            JsonObject json3 = json.getAsJsonObject("china_hat");
            if (json3.get("version").getAsInt() != 1) {
               throw new IllegalArgumentException("Hat version");
            }

            JsonObject json4 = new JsonObject();
            json4.addProperty("version", 1);

            for (String text : new String[]{"enabled", "outline"}) {
               if (!json3.get(text).isJsonPrimitive() || !json3.getAsJsonPrimitive(text).isBoolean()) {
                  throw new IllegalArgumentException("Hat flag");
               }

               json4.add(text, json3.get(text));
            }

            for (String text2 : new String[]{"top", "rim"}) {
               double d = readNumber(json3, text2, -2.1474836E9F, 2.147483647E9);
               if (d != Math.rint(d)) {
                  throw new IllegalArgumentException("Hat color");
               }

               json4.addProperty(text2, (int)d);
            }

            json4.addProperty("radius", readNumber(json3, "radius", 0.25, 1.0));
            json4.addProperty("height", readNumber(json3, "height", 0.1, 0.7));
            json4.addProperty("offset", readNumber(json3, "offset", 0.0, 0.5));
            json4.addProperty("opacity", readNumber(json3, "opacity", 0.1, 1.0));
            json2.add("china_hat", json4);
         }

         return json2;
      } else {
         throw new IllegalArgumentException("Cosmetics too large");
      }
   }

   private static double readNumber(JsonObject json5, String text3, double d2, double d3) {
      if (json5.get(text3).isJsonPrimitive() && json5.getAsJsonPrimitive(text3).isNumber()) {
         double d4 = json5.get(text3).getAsDouble();
         if (Double.isFinite(d4) && !(d4 < d2) && !(d4 > d3)) {
            return d4;
         } else {
            throw new IllegalArgumentException("Hat range");
         }
      } else {
         throw new IllegalArgumentException("Hat number");
      }
   }
}
