package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.larpclient.module.Module;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Pattern;

public final class ProfileCodec {
   private static final Pattern PATTERN = Pattern.compile(
      "^(?:license[_ -]?key|(?:access|refresh|install|session)[_ -]?token|token|password|client[_ -]?secret|authorization|auth(?:\\.json)?|hwid)$", 2
   );
   private static final Pattern PATTERN2 = Pattern.compile("-----BEGIN .*PRIVATE KEY-----|\\bBearer\\s+\\S+", 2);

   public static String validateName(String text2) {
      if (text2 != null && text2.matches("[A-Za-z0-9 _-]{1,32}") && !text2.isBlank()) {
         return text2;
      } else {
         throw new IllegalArgumentException("Profile name must be 1–32 letters, digits, spaces, _ or -");
      }
   }

   public static JsonObject export(String text3, JsonObject json2, List<Module> list) {
      json2 = sanitizeStrict(json2);
      JsonObject json3 = new JsonObject();
      json3.addProperty("name", validateName(text3));
      json3.addProperty("description", "");
      json3.add("tags", new JsonArray());
      json3.addProperty("minecraftVersion", BuildMetadata.TEXT2);
      json3.addProperty("larpVersion", BuildMetadata.TEXT);
      json3.add("schemaVersion", json2.get("schema").deepCopy());
      JsonObject json4 = json2.deepCopy();
      if (json4.has("ui")) {
         JsonObject json5 = json4.getAsJsonObject("ui");
         if (json5.has("category") && json5.get("category").getAsString().equals("MISC")) {
            json5.addProperty("category", "PLAYER");
         }

         if (json5.has("category") && Set.of("BASE_FINDING", "COSMETICS").contains(json5.get("category").getAsString())) {
            json5.addProperty("category", "RENDER");
         }
      }

      if (json4.has("ui") && json4.getAsJsonObject("ui").has("clickGui")) {
         JsonObject json6 = json4.getAsJsonObject("ui").getAsJsonObject("clickGui");
         if (json6.has("page")) {
            String text4 = json6.get("page").getAsString();
            if (Set.of("Settings", "Appearance", "Account", "HUD Editor", "Local", "Cloud", "Import", "Marketplace", "Experimental").contains(text4)) {
               text4 = GuiWorkspace.normalizePage(text4);
            }

            json6.addProperty("page", text4.equals("Settings") ? "Appearance" : text4);
         }
      }

      json3.add("config", json4);
      return json3;
   }

   public static ProfileCodec.Snapshot header(JsonObject json7, List<Module> list2) {
      String text5 = validateName(boundedString(json7, "name", 32));
      String text6 = boundedString(json7, "larpVersion", 40);
      String text7 = boundedString(json7, "minecraftVersion", 40);

      for (String text8 : List.of(text6, text7)) {
         if (!text8.matches("[A-Za-z0-9][A-Za-z0-9._+-]{0,39}")) {
            throw new IllegalArgumentException("Invalid source version label");
         }
      }

      if (json7.has("schemaVersion")) {
         requireNumber(json7.get("schemaVersion"), 1.0, 2.147483647E9, true);
      }

      JsonObject json8 = sanitizeStrict(requireObject(json7.get("config")));
      if (!text6.equals(BuildMetadata.TEXT) || !text7.equals(BuildMetadata.TEXT2)) {
         ClientLog.info(
            "Config",
            "Accepted profile from Larp {} / Minecraft {} for Larp {} / Minecraft {}; unavailable settings stay saved",
            text6,
            text7,
            BuildMetadata.TEXT,
            BuildMetadata.TEXT2
         );
      }

      int i = 0;

      for (Entry entry : json8.getAsJsonObject("modules").entrySet()) {
         if (((JsonElement)entry.getValue()).getAsJsonObject().has("enabled") && ((JsonElement)entry.getValue()).getAsJsonObject().get("enabled").getAsBoolean()) {
            i++;
         }
      }

      return new ProfileCodec.Snapshot(text5, text6, text7, json8.getAsJsonObject("modules").size(), i, json8.deepCopy());
   }

   public static void validate(JsonObject json9, List<Module> list3) {
      sanitizeStrict(json9);
   }

   public static JsonObject sanitizeStrict(JsonObject json10) {
      return sanitizeWith(json10, true);
   }

   public static JsonObject sanitize(JsonObject json11) {
      return sanitizeWith(json11, false);
   }

   private static JsonObject sanitizeWith(JsonObject json12, boolean flag) {
      validateSize(json12, flag);
      JsonObject json13 = json12.deepCopy();
      if (!json13.has("modules") && !json13.has("schema")) {
         JsonObject json14 = json13;
         json13 = new JsonObject();
         json13.add("modules", json14);
      }

      requireFields(json13, "schema", "ui", "modules");
      if (!json13.has("schema")) {
         json13.addProperty("schema", 2);
      }

      if (!json13.has("ui")) {
         json13.add("ui", new JsonObject());
      }

      requireNumber(json13.get("schema"), 1.0, 2.147483647E9, true);
      JsonObject json16 = requireObject(json13.get("modules"));
      if (json16.size() > 200) {
         throw new IllegalArgumentException("Too many modules");
      } else {
         for (Entry entry2 : json16.entrySet()) {
            JsonObject json15 = requireObject((JsonElement)entry2.getValue());
            requireFields(json15, "enabled", "keybind", "settings", "legacySettings");
            ModuleMigrationNames.migrateLegacySettings(json15);
            if (json15.has("enabled")) {
               requireBoolean(json15.get("enabled"));
            }

            if (json15.has("keybind")) {
               requireNumber(json15.get("keybind"), -1.0, 348.0, true);
            }

            if (json15.has("settings") && requireObject(json15.get("settings")).size() > 200) {
               throw new IllegalArgumentException("Too many settings");
            }
         }

         validateUi(requireObject(json13.get("ui")));
         json13 = ModuleMigrationNames.migrateFinders(json13);
         validateSize(json13, flag);
         return json13;
      }
   }

   public static void validateStrict(JsonElement json17) {
      validateSize(json17, true);
   }

   public static void validateSize(JsonElement json18, boolean flag2) {
      validateTree(json18, 0, new int[1], flag2);
      if (json18.toString().getBytes(StandardCharsets.UTF_8).length > 131072) {
         throw new IllegalArgumentException("Profile exceeds 128 KiB");
      }
   }

   private static void validateTree(JsonElement json19, int i2, int[] is2, boolean flag3) {
      if (++is2[0] <= 20000 && i2 <= 10) {
         if (json19 != null && !json19.isJsonNull()) {
            if (json19.isJsonObject()) {
               if (json19.getAsJsonObject().size() > 512) {
                  throw new IllegalArgumentException("Too many profile fields");
               }

               for (Entry entry3 : json19.getAsJsonObject().entrySet()) {
                  String text9 = (String)entry3.getKey();
                  if (text9.isEmpty() || text9.length() > 128 || text9.chars().anyMatch(Character::isISOControl)) {
                     throw new IllegalArgumentException("Invalid profile field name");
                  }

                  if (Set.of("__proto__", "constructor", "prototype").contains(text9) || PATTERN.matcher(text9).matches()) {
                     throw new IllegalArgumentException("Remove unsafe or authentication fields before sharing");
                  }

                  validateTree((JsonElement)entry3.getValue(), i2 + 1, is2, flag3);
               }
            } else if (json19.isJsonArray()) {
               if (json19.getAsJsonArray().size() > 512) {
                  throw new IllegalArgumentException("Too many profile entries");
               }

               for (JsonElement json20 : json19.getAsJsonArray()) {
                  validateTree(json20, i2 + 1, is2, flag3);
               }
            } else if (json19.getAsJsonPrimitive().isNumber()) {
               requireNumber(json19, -1.0E15, 1.0E15, false);
            } else if (json19.getAsJsonPrimitive().isString()) {
               String text10 = json19.getAsString();
               if (text10.length() > 8192 || text10.chars().anyMatch(arg -> Character.isISOControl(arg) && arg != 9 && arg != 10 && arg != 13)) {
                  throw new IllegalArgumentException("Invalid profile text");
               }

               if (flag3 && PATTERN2.matcher(text10).find()) {
                  throw new IllegalArgumentException(
                     "Text that looks like a credential, such as \"Bearer ...\", cannot be shared. Change it, then share again."
                  );
               }
            }
         }
      } else {
         throw new IllegalArgumentException("Profile data is too complex");
      }
   }

   private static void validateUi(JsonObject json21) {
      for (String text11 : List.of("moduleFavorites", "favorites", "moduleFavoritesOpen")) {
         if (json21.has(text11)) {
            throw new IllegalArgumentException("Local preferences are not profile settings");
         }
      }

      for (Entry entry5 : json21.entrySet()) {
         JsonElement json22 = (JsonElement)entry5.getValue();
         String text12 = (String)entry5.getKey();
         switch (text12) {
            case "category":
               boundedString(json21, (String)entry5.getKey(), 128);
               break;
            case "accent":
            case "secondary":
               requireNumber(json22, -2.1474836E9F, 2.147483647E9, true);
               break;
            case "bloom":
            case "blur":
               boundedString(json21, (String)entry5.getKey(), 128);
               break;
            case "bloomIntensity":
               requireNumber(json22, 0.0, 2.0, false);
               break;
            case "bloomRadius":
               requireNumber(json22, 0.5, 3.0, false);
               break;
            case "hudEditor":
               JsonObject json27 = requireObject(json22);

               for (String text14 : List.of("x", "y")) {
                  if (json27.has(text14)) {
                     requireNumber(json27.get(text14), 0.0, 1.0, false);
                  }
               }

               for (String text15 : List.of("collapsed", "snapping", "grid")) {
                  if (json27.has(text15)) {
                     requireBoolean(json27.get(text15));
                  }
               }
               break;
            case "clickGui":
               JsonObject json26 = requireObject(json22);
               if (json26.has("page")) {
                  boundedString(json26, "page", 128);
               }

               if (json26.has("module")) {
                  boundedString(json26, "module", 128);
               }

               if (json26.has("query")) {
                  boundedString(json26, "query", 256);
               }

               for (String text13 : List.of("moduleScroll", "settingScroll")) {
                  if (json26.has(text13)) {
                     requireNumber(json26.get(text13), 0.0, 100000.0, true);
                  }
               }
               break;
            case "hud":
            case "hudStyles":
               JsonObject json23 = requireObject(json22);
               if (json23.size() > 100) {
                  throw new IllegalArgumentException("Too many HUD entries");
               }

               for (Entry entry4 : json23.entrySet()) {
                  if (((String)entry5.getKey()).equals("hud")) {
                     if (!((JsonElement)entry4.getValue()).isJsonArray() || ((JsonElement)entry4.getValue()).getAsJsonArray().size() != 2) {
                        throw new IllegalArgumentException("Invalid HUD position");
                     }

                     for (JsonElement json25 : ((JsonElement)entry4.getValue()).getAsJsonArray()) {
                        requireNumber(json25, 0.0, 1.0, false);
                     }
                  } else {
                     JsonObject json24 = requireObject((JsonElement)entry4.getValue());
                     if (json24.has("scale")) {
                        requireNumber(json24.get("scale"), 0.5, 2.5, false);
                     }

                     if (json24.has("hidden")) {
                        requireBoolean(json24.get("hidden"));
                     }
                  }
               }
         }
      }
   }

   public static JsonObject requireObject(JsonElement json28) {
      if (json28 != null && json28.isJsonObject()) {
         return json28.getAsJsonObject();
      } else {
         throw new IllegalArgumentException("Expected config object");
      }
   }

   public static void requireFields(JsonObject json29, String... var1) {
      Set set = Set.of(var1);
      if (!set.containsAll(json29.keySet())) {
         throw new IllegalArgumentException("Unsupported config fields");
      }
   }

   public static String boundedString(JsonObject json30, String text16, int i3) {
      JsonElement json31 = json30.get(text16);
      if (json31 != null
         && json31.isJsonPrimitive()
         && json31.getAsJsonPrimitive().isString()
         && json31.getAsString().length() <= i3
         && !json31.getAsString().chars().anyMatch(arg2 -> arg2 < 32 && arg2 != 10 && arg2 != 13 && arg2 != 9)) {
         return json31.getAsString().replace('§', ' ');
      } else {
         throw AuthException.getAuthException();
      }
   }

   public static void requireNumber(JsonElement json32, double d, double d2, boolean flag4) {
      if (json32 != null && json32.isJsonPrimitive() && json32.getAsJsonPrimitive().isNumber()) {
         double d3 = json32.getAsDouble();
         if (!Double.isFinite(d3) || d3 < d || d3 > d2 || flag4 && d3 != Math.rint(d3)) {
            throw new IllegalArgumentException("Number outside supported range");
         }
      } else {
         throw new IllegalArgumentException("Expected number");
      }
   }

   public static boolean requireBoolean(JsonElement json33) {
      if (json33 != null && json33.isJsonPrimitive() && json33.getAsJsonPrimitive().isBoolean()) {
         return json33.getAsBoolean();
      } else {
         throw new IllegalArgumentException("Expected boolean");
      }
   }

   public static String enumValue(JsonElement json34, String... var1) {
      if (json34 != null && json34.isJsonPrimitive() && json34.getAsJsonPrimitive().isString() && List.of(var1).contains(json34.getAsString())) {
         return json34.getAsString();
      } else {
         throw new IllegalArgumentException("Unsupported value");
      }
   }

   public record Snapshot(String name, String larpVersion, String minecraftVersion, int modules, int enabled, JsonObject config) {
   }
}
