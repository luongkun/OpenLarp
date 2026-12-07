package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.larpclient.module.Category;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class GuiWorkspace {
   public static long longValue;
   public static String text = "RENDER";
   public static final GuiWorkspace.Page PAGE = new GuiWorkspace.Page("Modules", "", "", 0, 0);
   public static GuiWorkspace.Page y = PAGE;
   public static GuiWorkspace.Snapshot snapshot = new GuiWorkspace.Snapshot(new GuiWorkspace.HudPosition(1.0, 0.05), false, true, false);
   public static final Map<String, GuiWorkspace.HudScale> HUD_SCALE_BY_STRING = new LinkedHashMap<>();
   public static final Map<String, GuiWorkspace.HudPosition> HUD_POSITION_BY_STRING = new LinkedHashMap<>();

   public static String normalizePage(String text2) {
      String text3 = switch (text2) {
         case "Modules", "Configs", "Settings" -> text2;
         case "Appearance", "Account", "HUD Editor" -> "Settings";
         case "Local", "Cloud", "Import", "Marketplace", "Experimental" -> "Configs";
         default -> "Modules";
      };
      if (!text3.equals(text2)) {
         ClientLog.info("GUI", "Restored obsolete destination {} as {}", text2, text3);
      }

      return text3;
   }

   public static JsonObject getJsonObject() {
      JsonObject json = new JsonObject();
      json.addProperty("category", text);
      json.add("clickGui", y.save());
      json.addProperty("accent", GuiTheme.intValue);
      json.addProperty("secondary", GuiTheme.intValue2);
      json.addProperty("bloom", BloomQuality.level.name());
      json.addProperty("blur", BloomQuality.level2.name());
      json.addProperty("bloomIntensity", BloomQuality.floatValue);
      json.addProperty("bloomRadius", BloomQuality.floatValue2);
      JsonObject json2 = new JsonObject();
      HUD_POSITION_BY_STRING.forEach((arg3, arg2) -> {
         JsonArray array = new JsonArray();
         array.add(arg2.x());
         array.add(arg2.y());
         json2.add(arg3, array);
      });
      json.add("hud", json2);
      JsonObject json3 = new JsonObject();
      HUD_SCALE_BY_STRING.forEach((arg, arg4) -> {
         JsonObject json5 = new JsonObject();
         json5.addProperty("scale", arg4.scale());
         json5.addProperty("hidden", arg4.hidden());
         json3.add(arg, json5);
      });
      json.add("hudStyles", json3);
      JsonObject json4 = new JsonObject();
      json4.addProperty("x", snapshot.panel().x());
      json4.addProperty("y", snapshot.panel().y());
      json4.addProperty("collapsed", snapshot.collapsed());
      json4.addProperty("snapping", snapshot.snapping());
      json4.addProperty("grid", snapshot.grid());
      json.add("hudEditor", json4);
      return json;
   }

   private static float readFloat(JsonElement json6, float f, float f2) {
      float f3 = json6.getAsFloat();
      if (!Float.isFinite(f3)) {
         throw new IllegalArgumentException("Nonfinite post setting");
      } else {
         return Math.clamp(f3, f, f2);
      }
   }

   public static void load(JsonObject json7) {
      longValue++;
      HUD_SCALE_BY_STRING.clear();
      HUD_POSITION_BY_STRING.clear();
      snapshot = new GuiWorkspace.Snapshot(new GuiWorkspace.HudPosition(1.0, 0.05), false, true, false);
      y = PAGE;

      for (Entry entry : json7.entrySet()) {
         try {
            JsonElement json8 = (JsonElement)entry.getValue();
            String text4 = (String)entry.getKey();
            switch (text4) {
               case "category":
                  text = json8.getAsString().equals("COSMETICS")
                     ? "COSMETICS"
                     : (
                        json8.getAsString().equals("BASE_FINDING")
                           ? "BASE_FINDING"
                           : (
                              json8.getAsString().equals("MISC")
                                 ? "MISC"
                                 : (json8.getAsString().equals("WORLD") ? "RENDER" : Category.valueOf(json8.getAsString()).name())
                           )
                     );
                  break;
               case "clickGui":
                  y = GuiWorkspace.Page.load(json8.getAsJsonObject());
                  break;
               case "accent":
                  GuiTheme.intValue = json8.getAsInt();
                  break;
               case "secondary":
                  GuiTheme.intValue2 = json8.getAsInt();
                  break;
               case "bloom":
                  BloomQuality.level = BloomQuality.Level.valueOf(json8.getAsString());
                  break;
               case "bloomIntensity":
                  BloomQuality.floatValue = readFloat(json8, 0.0F, 2.0F);
                  break;
               case "bloomRadius":
                  BloomQuality.floatValue2 = readFloat(json8, 0.5F, 3.0F);
                  break;
               case "blur":
                  BloomQuality.level2 = BloomQuality.Level.valueOf(json8.getAsString());
                  break;
               case "hudEditor":
                  JsonObject json9 = json8.getAsJsonObject();
                  snapshot = new GuiWorkspace.Snapshot(
                     new GuiWorkspace.HudPosition(json9.has("x") ? json9.get("x").getAsDouble() : 1.0, json9.has("y") ? json9.get("y").getAsDouble() : 0.05),
                     json9.has("collapsed") && json9.get("collapsed").getAsBoolean(),
                     !json9.has("snapping") || json9.get("snapping").getAsBoolean(),
                     json9.has("grid") && json9.get("grid").getAsBoolean()
                  );
                  break;
               case "hudStyles":
                  for (Entry entry3 : json8.getAsJsonObject().entrySet()) {
                     try {
                        JsonObject json10 = ((JsonElement)entry3.getValue()).getAsJsonObject();
                        HUD_SCALE_BY_STRING.put(
                           (String)entry3.getKey(),
                           new GuiWorkspace.HudScale(
                              json10.has("scale") ? json10.get("scale").getAsDouble() : 1.0, json10.has("hidden") && json10.get("hidden").getAsBoolean()
                           )
                        );
                     } catch (RuntimeException e3) {
                        ClientLog.warn("Config", "Invalid HUD style {} ignored", entry3.getKey());
                     }
                  }
                  break;
               case "hud":
                  for (Entry entry2 : json8.getAsJsonObject().entrySet()) {
                     try {
                        JsonArray array2 = ((JsonElement)entry2.getValue()).getAsJsonArray();
                        HUD_POSITION_BY_STRING.put((String)entry2.getKey(), new GuiWorkspace.HudPosition(array2.get(0).getAsDouble(), array2.get(1).getAsDouble()));
                     } catch (RuntimeException e) {
                        ClientLog.warn("Config", "Invalid HUD position {} ignored: {}", entry2.getKey(), e.toString());
                     }
                  }
                  break;
               default:
                  ClientLog.warn("Config", "Unknown UI setting {} ignored", entry.getKey());
            }
         } catch (RuntimeException e2) {
            ClientLog.warn("Config", "Invalid UI setting {} ignored: {}", entry.getKey(), e2.toString());
         }
      }
   }

   public record HudPosition(double x, double y) {
      public HudPosition(double x, double y) {
         if (Double.isFinite(x) && Double.isFinite(y)) {
            x = Math.clamp(x, 0.0, 1.0);
            y = Math.clamp(y, 0.0, 1.0);
            this.x = x;
            this.y = y;
         } else {
            throw new IllegalArgumentException("Nonfinite HUD position");
         }
      }
   }

   public record HudScale(double scale, boolean hidden) {
      public HudScale(double scale, boolean hidden) {
         if (!Double.isFinite(scale)) {
            throw new IllegalArgumentException("Nonfinite HUD scale");
         } else {
            scale = Math.clamp(scale, 0.5, 2.5);
            this.scale = scale;
            this.hidden = hidden;
         }
      }
   }

   public record Page(String page, String module, String query, int moduleScroll, int settingScroll) {
      public Page(String page, String module, String query, int moduleScroll, int settingScroll) {
         if (!Set.of("Modules", "Configs", "Settings").contains(page)) {
            throw new IllegalArgumentException("Unknown ClickGUI page");
         } else if (module != null && query != null && module.length() <= 128 && query.length() <= 256) {
            if (module.equals("Trails") || module.equals("BreadCrumbs")) {
               module = "Player Trail";
            }

            moduleScroll = Math.clamp((long)moduleScroll, 0, 100000);
            settingScroll = Math.clamp((long)settingScroll, 0, 100000);
            this.page = page;
            this.module = module;
            this.query = query;
            this.moduleScroll = moduleScroll;
            this.settingScroll = settingScroll;
         } else {
            throw new IllegalArgumentException("Invalid ClickGUI selection/search");
         }
      }

      public JsonObject save() {
         JsonObject json11 = new JsonObject();
         json11.addProperty("page", this.page);
         json11.addProperty("module", this.module);
         json11.addProperty("query", this.query);
         json11.addProperty("moduleScroll", this.moduleScroll);
         json11.addProperty("settingScroll", this.settingScroll);
         return json11;
      }

      public static GuiWorkspace.Page load(JsonObject json12) {
         return new GuiWorkspace.Page(
            GuiWorkspace.normalizePage(json12.has("page") ? json12.get("page").getAsString() : "Modules"),
            json12.has("module") ? json12.get("module").getAsString() : "",
            json12.has("query") ? json12.get("query").getAsString() : "",
            json12.has("moduleScroll") ? json12.get("moduleScroll").getAsInt() : 0,
            json12.has("settingScroll") ? json12.get("settingScroll").getAsInt() : 0
         );
      }
   }

   public record Snapshot(GuiWorkspace.HudPosition panel, boolean collapsed, boolean snapping, boolean grid) {
   }
}
