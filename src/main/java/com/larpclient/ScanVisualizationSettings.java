package com.larpclient;

import com.google.gson.JsonObject;
import java.util.Set;

public final class ScanVisualizationSettings {
   private static final Set<String> STRING_SET = Set.of(
      "Text List",
      "Count",
      "Minimum Radius",
      "Maximum Radius",
      "Minimum Height",
      "Maximum Height",
      "Minimum Spacing",
      "Base Scale",
      "Scale Variation",
      "Follow Speed",
      "Field Orientation",
      "Text Orientation",
      "Placement Bias",
      "Animation",
      "Float Speed",
      "Float Amount",
      "Rotation Amount",
      "Spawn Duration",
      "Fade Duration",
      "Lifetime",
      "Distance Fade",
      "Fade Start Distance",
      "Maximum Distance",
      "Depth Mode",
      "Opacity",
      "Color Mode",
      "Primary Color",
      "Secondary Color",
      "Shadow",
      "Glow Strength"
   );

   public static void migrate(JsonObject json) {
      if (json.get("WorldLyrics") instanceof JsonObject json2 && json2.get("settings") instanceof JsonObject json3) {
         copySetting(json3, "Count", "Density");
         copySetting(json3, "Base Scale", "Size");
         copySetting(json3, "Primary Color", "Color");
         if (!json3.has("Style") && json3.has("Animation") && json3.get("Animation").isJsonPrimitive()) {
            String text2 = json3.get("Animation").getAsString();
            json3.addProperty("Style", text2.equals("DREAMY") ? "Dreamy" : (text2.equals("FLOATING") ? "Floating" : "Calm"));
         }

         for (String text : STRING_SET) {
            if (json3.has(text)) {
               JsonObject json4 = json2.get("legacySettings") instanceof JsonObject json5 ? json5 : new JsonObject();
               json4.add(text, json3.remove(text));
               json2.add("legacySettings", json4);
            }
         }
      }
   }

   private static void copySetting(JsonObject json6, String text3, String text4) {
      if (!json6.has(text4) && json6.has(text3)) {
         json6.add(text4, json6.get(text3).deepCopy());
      }
   }

   private ScanVisualizationSettings() {
   }
}
